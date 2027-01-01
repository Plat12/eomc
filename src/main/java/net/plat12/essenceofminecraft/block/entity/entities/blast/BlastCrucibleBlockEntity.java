package net.plat12.essenceofminecraft.block.entity.entities.blast;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.transfer.CombinedResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.plat12.essenceofminecraft.block.entity.entityblocks.BlastCrucibleBlock;
import net.plat12.essenceofminecraft.gui.menu.BlastCrucibleMenu;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.util.container.ExtendedItemStackHandler;
import net.plat12.essenceofminecraft.util.container.ItemStackContainer;
import net.plat12.essenceofminecraft.util.container.RestrictedItemHandler;
import net.plat12.essenceofminecraft.util.payload.SyncedStorage;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;
import java.util.function.Predicate;

import static net.plat12.essenceofminecraft.block.entity.ModBlockEntities.BLAST_CRUCIBLE;
import static net.plat12.essenceofminecraft.util.ModUtils.menuProviderAt;


public class BlastCrucibleBlockEntity extends BlastFurnaceComponentBlockEntity {

    public static final int INPUT_SIZE = 12;
    private final ItemStackContainer inputs = createContainer();
    private final ItemStackContainer outputs = createContainer();
    private final ResourceHandler<ItemResource> itemHandler = new CombinedResourceHandler<>(
            new RestrictedItemHandler(inputs, r -> canInsertInput(r.toStack()), _ -> false),
            new RestrictedItemHandler(outputs, _ -> false, _ -> true));
    private final SmeltResult[] activeRecipes = new SmeltResult[INPUT_SIZE];
    private int[] smeltingTicks = new int[INPUT_SIZE];
    private BlockPos corePos;
    private double distanceFromCore = -1D;
    private boolean stayHot;


    public BlastCrucibleBlockEntity(BlockPos pos, BlockState state) {
        super(BLAST_CRUCIBLE.get(), pos, state);
    }

    private ItemStackContainer createContainer() {
        return new ItemStackContainer(INPUT_SIZE) {
            @Override
            protected void onContentsChanged(int index, ItemStack previousContents) {
                super.onContentsChanged(index, previousContents);
                setChangedNoBlockUpdate();
            }
        };
    }

    public static BlockEntityTicker<BlastCrucibleBlockEntity> getTicker() {
        return ((level, blockPos, blockState, be) -> {
            if (be.stayHot) {
                be.coolNonSmeltable();
            } else {
                be.coolAll();
            }
            long gameTime = level.getGameTime();
            if (!be.menuOpen && gameTime % 10 == 0 && blockState.getValue(BlastCrucibleBlock.OPEN)) {
                level.setBlockAndUpdate(blockPos, blockState.setValue(BlastCrucibleBlock.OPEN, false));
                be.playSound(ModSounds.CRUCIBLE_CLOSE);
            }
            if (gameTime % 5 == 0
                    && be.transferOutputs()
                    && level.getRandom().nextDouble() < 0.15) {
                be.playSound(ModSounds.CRUCIBLE_TRANSFER);
            }
        });
    }

    public boolean openMenu(Player player, BlockPos pos) {
        if (menuOpen) return false;
        OptionalInt openedMenu = player.openMenu(menuProviderAt(pos, Component.translatable("menu.essenceofminecraft.crucible"), (id, inventory, p) -> new BlastCrucibleMenu(inventory, id, this)));
        if (openedMenu.isEmpty() && !player.level().isClientSide()) return false;
        this.menuOpen = true;
        return true;
    }


    private boolean transferOutputs() {
        if (level == null
                || !(level.getBlockEntity(worldPosition.below()) instanceof BlastCrucibleBlockEntity other)
                || outputs.isEmpty())
            return false;

        Predicate<ItemStack> smeltable = this::isSmeltable;

        try (Transaction tx = Transaction.openRoot()) {
            ItemStack moved = this.outputs.moveFirstTo(other.inputs, smeltable, 64, tx);
            if (moved.isEmpty()) {
                moved = this.outputs.moveFirstTo(other.outputs, smeltable.negate(), 64, tx);
            }
            if (moved.isEmpty()) return false;

            tx.commit();
            return true;
        }
    }


    public boolean smeltSlot(int slot, SmeltResult recipe) {
        if (slot < 0 || slot > INPUT_SIZE - 1) return false;

        ItemStack inputStack = inputs.getStackInSlot(slot);
        if (inputStack.isEmpty()) return false;

        ItemStack resultStack = recipe.output();

        if (!resultStack.isEmpty()) {
            try (Transaction tx = Transaction.openRoot()) {
                ItemStack inserted = outputs.insertFirst(resultStack.copy(), tx);
                if (inserted.getCount() == resultStack.getCount()) {
                    inputStack.shrink(1);
                    inputs.setStackInSlot(slot, inputStack);
                    if (inputStack.isEmpty()) {
                        smeltingTicks[slot] = 0;
                        activeRecipes[slot] = null;
                    }
                    tx.commit();
                    return true;
                }
            }
            return false;
        }

        inputStack.shrink(1);
        inputs.setStackInSlot(slot, inputStack);
        if (inputStack.isEmpty()) {
            smeltingTicks[slot] = 0;
            activeRecipes[slot] = null;
        }
        return true;
    }

    public int processSlotTicks(int slot, int ticksToAdd, boolean doSplit) {
        ItemStack stack = inputs.getStackInSlot(slot);
        if (stack.isEmpty()) {
            smeltingTicks[slot] = 0;
            activeRecipes[slot] = null;
            return ticksToAdd;
        }

        int existingTicks = smeltingTicks[slot];

        if (doSplit && existingTicks == 0 && stack.getCount() > 1) {
            trySplitStackInHalf(slot);
            stack = inputs.getStackInSlot(slot);
        }


        SmeltResult recipe = activeRecipes[slot];
        if (recipe == null || existingTicks == 0 || recipe.sourceItem() != stack.getItem()
                || (recipe.superheated() && !isSuperheated())) {
            recipe = resolveSmelt(stack.copyWithCount(1));
        }


        if (recipe.output().isEmpty()) {
            activeRecipes[slot] = recipe;
            return ticksToAdd;
        }

        int ticksForFullSmelt = Math.max(1, recipe.ticks());
        int totalTicks = existingTicks + ticksToAdd;

        if (totalTicks < ticksForFullSmelt) {
            smeltingTicks[slot] = totalTicks;
            activeRecipes[slot] = recipe;
            return 0;
        }

        while (totalTicks >= ticksForFullSmelt) {
            if (!this.smeltSlot(slot, recipe)) {
                smeltingTicks[slot] = ticksForFullSmelt;
                activeRecipes[slot] = recipe;
                return Math.min(ticksToAdd, totalTicks - ticksForFullSmelt);
            }

            totalTicks -= ticksForFullSmelt;

            stack = inputs.getStackInSlot(slot);
            if (stack.isEmpty()) {
                smeltingTicks[slot] = 0;
                activeRecipes[slot] = null;
                return totalTicks;
            }

            recipe = resolveSmelt(stack.copyWithCount(1));
            if (recipe.output().isEmpty()) {
                smeltingTicks[slot] = 0;
                activeRecipes[slot] = recipe;
                return totalTicks;
            }
            ticksForFullSmelt = Math.max(1, recipe.ticks());
        }

        smeltingTicks[slot] = totalTicks;
        activeRecipes[slot] = recipe;
        return 0;
    }

    private void trySplitStackInHalf(int slot) {
        ItemStack stack = inputs.getStackInSlot(slot);
        if (stack.isEmpty() || stack.getCount() <= 1) {
            return;
        }

        int halfCount = stack.getCount() / 2;

        ItemStack stackToMove = stack.copyWithCount(halfCount);

        for (int i = 0; i < INPUT_SIZE; i++) {
            if (i == slot) continue;
            if (inputs.isEmpty(i)) {
                inputs.setStackInSlot(i, stackToMove);
                stack.shrink(halfCount);
                inputs.setStackInSlot(slot, stack);
                smeltingTicks[i] = 0;
                return;
            }
        }


    }

    public void coolAll() {
        for (int i = 0; i < INPUT_SIZE; i++) {
            if (smeltingTicks[i] > 0) {
                smeltingTicks[i]--;
                if (smeltingTicks[i] == 0) {
                    activeRecipes[i] = null;
                }
            }
        }
    }


    public List<Integer> getSmeltableSlots(boolean canBeSuperheated) {
        List<Integer> result = new ArrayList<>();
        for (int slot : inputs.getNonEmptySlots()) {
            ItemStack stack = inputs.getStackInSlot(slot);
            if (isSmeltable(stack) || (canBeSuperheated && SyncedStorage.isSuperheatedSmeltable(stack, level))) {
                result.add(slot);
            }
        }
        return result;
    }

    public void coolNonSmeltable() {
        for (int slot = 0; slot < INPUT_SIZE; slot++) {
            if (smeltingTicks[slot] <= 0) continue;
            ItemStack stack = inputs.getStackInSlot(slot);
            if (stack.isEmpty()) {
                smeltingTicks[slot] = 0;
                activeRecipes[slot] = null;
            } else if (!isSmeltable(stack)) {
                smeltingTicks[slot]--;
                if (smeltingTicks[slot] == 0) {
                    activeRecipes[slot] = null;
                }
            }
        }
    }


    public boolean hasAnyInputAndCanSmelt(boolean canSuperheat) {
        return !this.isRemoved() && inputs.streamNonEmpty().anyMatch(stack -> {
            try (Transaction tx = Transaction.openRoot()) {
                ItemStack normalResult = SyncedStorage.getSmelted(stack, level);
                if (!normalResult.isEmpty() && !outputs.insertFirst(normalResult, tx).isEmpty()) {
                    return true;
                }
                if (canSuperheat && SyncedStorage.isSuperheatedSmeltable(stack, level)) {
                    ItemStack superheatResult = SyncedStorage.getSuperheatedSmelted(stack, level);
                    if (!superheatResult.isEmpty() && !outputs.insertFirst(superheatResult, tx).isEmpty()) {
                        return true;
                    }
                }
            }
            return false;
        });
    }


    public boolean canInsertInput(ItemStack inputStack) {
        return this.getCore() == null || isSmeltable(inputStack)
                || SyncedStorage.isSuperheatedSmeltable(inputStack, level);
    }

    public BlastCoreBlockEntity getCore() {
        return level != null && corePos != null
                && level.getBlockEntity(corePos) instanceof BlastCoreBlockEntity core ? core : null;
    }

    public void setCore(BlastCoreBlockEntity core) {
        this.corePos = core.getBlockPos();
        this.distanceFromCore = Vec3.atCenterOf(corePos).distanceTo(Vec3.atCenterOf(this.getBlockPos()));
    }

    public void clearCore() {
        this.corePos = null;
        this.distanceFromCore = -1D;
        this.cool();
    }

    public boolean isCore(BlastCoreBlockEntity core) {
        BlastCoreBlockEntity thisCore = getCore();
        return thisCore != null && thisCore.getBlockPos().equals(core.getBlockPos());
    }


    public List<Integer> getNonEmptySlots() {
        return inputs.getNonEmptySlots();
    }

    public boolean shouldStayHot() {
        return stayHot;
    }

    public double getDistanceFromCore() {
        return distanceFromCore;
    }

    public void setStayHot(boolean stayHot) {
        boolean oldHot = this.stayHot;
        this.stayHot = stayHot;
        if (!oldHot && stayHot && level != null) {
            level.setBlockAndUpdate(getBlockPos(), level.getBlockState(getBlockPos()).setValue(BlastCrucibleBlock.HOT, true));
        }
    }

    public void heat() {
        setStayHot(true);
    }

    public void cool() {
        setStayHot(false);
    }


    public double getSmeltProgress(int slot) {
        if (slot < 0 || slot > INPUT_SIZE - 1) return -1;
        ItemStack stack = inputs.getStackInSlot(slot);
        if (stack.isEmpty()) return -1;

        SmeltResult recipe = activeRecipes[slot];
        if (recipe == null || recipe.sourceItem() != stack.getItem()) {
            recipe = resolveSmelt(stack.copyWithCount(1));
        }
        return (double) smeltingTicks[slot] / Math.max(1, recipe.ticks());
    }

    public double[] getSmeltProgress() {
        double[] progress = new double[INPUT_SIZE];
        for (int i = 0; i < INPUT_SIZE; i++) {
            progress[i] = getSmeltProgress(i);
        }
        return progress;
    }

    public List<ItemStack> getInputStacks() {
        return inputs.getNonEmptyStacks();
    }

    public ResourceHandler<ItemResource> getItemHandler() {
        return itemHandler;
    }

    public ItemStackContainer getInputs() {
        return inputs;
    }

    public ItemStackContainer getOutputs() {
        return outputs;
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level != null) {
            inputs.dropAll(level, pos);
            outputs.dropAll(level, pos);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        inputs.serialize("inputs", output);
        outputs.serialize("outputs", output);
        output.putBoolean("stayHot", stayHot);
        output.storeNullable("corePos", BlockPos.CODEC, corePos);
        output.putDouble("distanceFromCore", distanceFromCore);
        output.putIntArray("smeltingTicks", smeltingTicks);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        inputs.deserialize("inputs", input);
        outputs.deserialize("outputs", input);
        this.stayHot = input.getBooleanOr("stayHot", false);
        this.corePos = input.read("corePos", BlockPos.CODEC).orElse(null);
        this.distanceFromCore = input.getDoubleOr("distanceFromCore", -1D);
        smeltingTicks = input.getIntArray("smeltingTicks").orElse(new int[INPUT_SIZE]);
    }

    public void resetTicksForSlot(int slot) {
        if (slot >= 0 && slot < INPUT_SIZE) {
            smeltingTicks[slot] = 0;
            activeRecipes[slot] = null;
        }
    }


    @Override
    public boolean isSuperheated() {
        BlastCoreBlockEntity core = getCore();
        return core != null && core.isSuperheated();
    }

    @Override
    public int comparatorOutput(BlockState state, Level level, BlockPos pos, Direction direction) {
        return ExtendedItemStackHandler.multiComparatorOutput(inputs, outputs);
    }
}