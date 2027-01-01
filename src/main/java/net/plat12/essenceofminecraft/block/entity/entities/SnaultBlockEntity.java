package net.plat12.essenceofminecraft.block.entity.entities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.plat12.essenceofminecraft.block.entity.ModBlockEntities;
import net.plat12.essenceofminecraft.block.entity.entities.abstracts.ExtendedBlockEntity;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.item.ModItems;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.container.PiggyBankItemHandler;

import static net.minecraft.world.level.block.Block.popResource;
import static net.plat12.essenceofminecraft.util.ModUtils.redstoneSignal;


public class SnaultBlockEntity extends ExtendedBlockEntity {
    public static final int CAPACITY = 4096;

    private final PiggyBankItemHandler contents = new PiggyBankItemHandler(CAPACITY) {
        @Override
        protected void onContentsChanged() {
            setChangedNoBlockUpdate();
            if (getItemCount() >= CAPACITY) {
                grantCriteriaInRange(16, "fill_snault");
            }
        }
    };
    private long lastInsertionTime;
    private boolean pickedUp;

    public SnaultBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.SNAULT.get(), pos, blockState);
    }

    public int insertByHand(ItemStack stack, int amount) {
        try (Transaction transaction = Transaction.openRoot()) {
            int inserted = contents.insert(ItemResource.of(stack), amount, transaction);
            transaction.commit();
            if (inserted > 0) {
                lastInsertionTime = level.getGameTime();
            }
            return inserted;
        }
    }

    public PiggyBankItemHandler getContents() {
        return contents;
    }

    public long getLastInsertionTime() {
        return lastInsertionTime;
    }

    public void pickUp() {
        ItemStack stack = new ItemStack(getBlockState().getBlock());
        stack.applyComponents(collectComponents());
        pickedUp = true;
        level.removeBlock(worldPosition, false);
        Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), stack);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (pickedUp) {
            return;
        }
        contents.dropAll(level, pos);
        int shardCount = level.getRandom().nextIntBetweenInclusive(4, 8);
        for (int i = 0; i < shardCount; i++) {
            popResource(level, pos, new ItemStack(ModItems.SNAIL_SHELL_SHARD.get()));
        }
        SoundHelper.sound(ModSounds.SNAULT_SHATTER).at(pos).withPitch(0.4F, 0.8F).play(level);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putLong("LastInsertionTime", lastInsertionTime);
        output.store("contents", PiggyBankItemHandler.CODEC, contents);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        lastInsertionTime = input.getLongOr("LastInsertionTime", 0L);
        input.read("contents", PiggyBankItemHandler.CODEC).ifPresentOrElse(contents::copyFrom, contents::clear);
    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        return new CompoundTag();
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter input) {
        super.applyImplicitComponents(input);
        PiggyBankItemHandler storedContents = input.get(ModDataComponents.PIGGY_BANK_DATA.get());
        if (storedContents != null) {
            contents.copyFrom(storedContents);
        }
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (!contents.isEmpty()) {
            components.set(ModDataComponents.PIGGY_BANK_DATA.get(), contents.copy());
        }
    }

    @SuppressWarnings("deprecation")
    @Override
    public void removeComponentsFromTag(ValueOutput output) {
        super.removeComponentsFromTag(output);
        output.discard("contents");
    }

    @Override
    public int comparatorOutput(BlockState state, Level level, BlockPos pos, Direction direction) {
        return redstoneSignal(contents.getFillPercentage());
    }
}
