package net.plat12.essenceofminecraft.gui.menu;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringUtil;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.data.gen.advancement.ModAdvancements;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.enchantment.AnvilUtils;
import net.plat12.essenceofminecraft.enchantment.EnchantmentUtils;
import net.plat12.essenceofminecraft.gui.ModMenus;
import net.plat12.essenceofminecraft.gui.ui.ConfigurableSlot;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.ModUtils;
import net.plat12.essenceofminecraft.util.container.ItemStackContainer;
import net.plat12.essenceofminecraft.util.payload.servertoclient.BulkParticlePacket;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static net.plat12.essenceofminecraft.util.ModUtils.menuProviderAt;
import static net.plat12.essenceofminecraft.util.ModUtils.streamBlocks;

public class CustomAnvilMenu extends ExtendedContainerMenu {


    public static final Component TITLE = Component.translatable("menu.essenceofminecraft.anvil.title");
    private static final int HAMMERBLEND_UPDATE_INTERVAL = 3 * 20;
    private static final int INPUT_SLOT_1_X = 43;
    private static final int INPUT_SLOT_Y = 45;
    private static final int INPUT_SLOT_2_X = 117;
    private static final int RESULT_SLOT_X = 80;
    private static final int RESULT_SLOT_Y = 79;
    private static final int PARTICLE_COLOR_1 = 0x666060;
    private static final int PARTICLE_COLOR_2 = 0x2a2a2d;
    public static final int BONUS_NONE = 0;
    public static final int BONUS_MAX_DAMAGE = 1;
    public static final int BONUS_HONING = 1 << 1;






    private final List<BlockPos> hammerblendPositions = new ArrayList<>();
    private final BlockPos pos;
    private final Level level;
    private final ItemStackContainer inputSlots;
    private final ItemStackContainer resultSlot;
    private int tooltipBonuses = BONUS_NONE;

    private final DataSlot hammerblendData = new DataSlot() {
        private int value;

        @Override
        public int get() {
            return value;
        }

        @Override
        public void set(int newValue) {
            boolean changed = value != newValue;
            value = newValue;
            if (changed && CustomAnvilMenu.this.level.isClientSide()) {
                CustomAnvilMenu.this.onInputsChanged();
            }
        }
    };

    private String itemName = "";
    private int currentCost;
    private boolean perfectingDisabled = false;
    private List<Holder<Enchantment>> perfectableEnchantments = List.of();
    private Holder<Enchantment> selectedPerfectableEnchantment;
    private ItemStack remainder;
    private boolean canExecute;
    private boolean isDirty = false;
    private boolean inputsDirty = false;

    public CustomAnvilMenu(int containerId, Inventory inventory, BlockPos pos, Level level) {
        super(ModMenus.CUSTOM_ANVIL_MENU.get(), containerId);
        this.pos = pos;
        this.level = level;
        this.inputSlots = new ItemStackContainer(2) {
            @Override
            protected void onContentsChanged(int index, ItemStack previousContents) {
                super.onContentsChanged(index, previousContents);
                CustomAnvilMenu.this.onInputsChanged();
                CustomAnvilMenu.this.setInputsDirty();
            }
        };
        this.resultSlot = new ItemStackContainer(1) {
            @Override
            protected void onContentsChanged(int index, ItemStack previousContents) {
                super.onContentsChanged(index, previousContents);
                CustomAnvilMenu.this.setDirty();
            }
        };
        this.remainder = ItemStack.EMPTY;
        this.currentCost = 0;

        this.addDataSlot(hammerblendData);
        setupSlots(inventory);
        updateHammerblendPositions();
    }

    public CustomAnvilMenu(int containerId, Inventory inventory, BlockPos pos) {
        this(containerId, inventory, pos, inventory.player.level());
    }

    public CustomAnvilMenu(int id, Inventory inventory, RegistryFriendlyByteBuf data) {
        this(id, inventory, data.readBlockPos());
    }

    public static MenuProvider createAnvilMenu(Level level, BlockPos pos) {
        if (level instanceof ServerLevel serverLevel) {
            return menuProviderAt(pos, TITLE, (id, inventory, player) -> new CustomAnvilMenu(id, inventory, pos, serverLevel));
        }
        return menuProviderAt(pos, TITLE, (id, inventory, player) -> new CustomAnvilMenu(id, inventory, pos));
    }

    public static void openMenu(Player player, Level level, BlockPos pos) {
        player.openMenu(createAnvilMenu(level, pos));
    }

    private void setupSlots(Inventory playerInventory) {
        this.addSlot(new ResourceHandlerSlot(inputSlots, inputSlots::set, 0, INPUT_SLOT_1_X, INPUT_SLOT_Y, Slot.Section.INPUT));
        this.addSlot(new ResourceHandlerSlot(inputSlots, inputSlots::set, 1, INPUT_SLOT_2_X, INPUT_SLOT_Y, Slot.Section.SECOND_INPUT));

        this.addSlot(ConfigurableSlot.resultSlot(
                resultSlot,
                resultSlot::set,
                0,
                RESULT_SLOT_X,
                RESULT_SLOT_Y,
                this::onTakeResult,
                _ -> this.hasEnoughHammerblend()
        ));

        addPlayerSlots(playerInventory, 111);
    }






    public ItemStack getFirstItem() {
        return inputSlots.getStackInSlot(0);
    }

    public ItemStack getSecondItem() {
        return inputSlots.getStackInSlot(1);
    }


    public ItemStack getNonEmptyItem() {
        return inputSlots.isEmpty(0) ? getSecondItem() : getFirstItem();
    }


    public boolean hasOnlyOneItem() {
        return inputSlots.isEmpty(0) != inputSlots.isEmpty(1);
    }

    public boolean hasAnyItem() {
        return !inputSlots.isEmpty();
    }


    public int getHammerblendCount() {
        return hammerblendData.get();
    }

    public boolean hasEnoughHammerblend() {
        return currentCost <= getHammerblendCount();
    }

    public void updateHammerblendPositions() {
        if (!(level instanceof ServerLevel)) return;

        hammerblendPositions.clear();

        streamBlocks(this.level, this.pos, ModConfig.Crafting.Anvil.HAMMERBLEND_RADIUS.getAsInt(),
                s -> s.is(ModBlocks.HAMMERBLEND.get())).forEach(hammerblendPositions::add);

        hammerblendData.set(hammerblendPositions.size());
    }

    public void setPerfectSelection(Optional<Holder<Enchantment>> selection) {
        this.perfectingDisabled = selection.isEmpty();
        selection.ifPresent(h -> this.selectedPerfectableEnchantment = h);
        this.onInputsChanged();
    }

    public void consumeHammerblend(ServerLevel level, int cost) {
        updateHammerblendPositions();
        if (!hasEnoughHammerblend() || cost <= 0) {
            return;
        }

        int toRemove = Math.min(cost, hammerblendPositions.size());
        final int x = pos.getX();
        final int z = pos.getZ();
        hammerblendPositions.sort(
                Comparator.<BlockPos>comparingInt(Vec3i::getY)
                        .thenComparingInt(p -> Math.max(
                                Math.abs(p.getX() - x),
                                Math.abs(p.getZ() - z)))
                        .thenComparingDouble(p -> Math.atan2(
                                p.getZ() - z,
                                p.getX() - x))
                        .thenComparingLong(BlockPos::asLong)
        );

        for (int i = 0; i < toRemove; i++) {
            level.destroyBlock(hammerblendPositions.get(i), false);
        }

        sendHammerblendParticles(level, hammerblendPositions.subList(0, toRemove));
        hammerblendPositions.subList(0, toRemove).clear();
        hammerblendData.set(hammerblendPositions.size());
    }

    private void sendHammerblendParticles(ServerLevel level, List<BlockPos> positions) {
        RandomSource random = level.getRandom();
        Vec3 baseTarget = Vec3.atBottomCenterOf(pos).add(0, 1.0625, 0);
        boolean shortSideIsX = level.getBlockState(pos).getValue(BlockStateProperties.HORIZONTAL_FACING)
                .getAxis() == Direction.Axis.Z;
        int xTargetRange = shortSideIsX ? 3 : 7;
        int zTargetRange = shortSideIsX ? 7 : 3;
        BulkParticlePacket particles = BulkParticlePacket.create(8 * positions.size());
        for (BlockPos startPos : positions) {
            int count = 2 * random.nextIntBetweenInclusive(4, 8);
            int halfCount = count / 2;
            Vec3 origin = Vec3.atLowerCornerOf(startPos);
            for (int i = 0; i < count; i++) {
                int color = i < halfCount ? PARTICLE_COLOR_1 : PARTICLE_COLOR_2;
                Vec3 target = baseTarget.add(
                        0.0625 * random.nextIntBetweenInclusive(-xTargetRange, xTargetRange),
                        0D,
                        0.0625 * random.nextIntBetweenInclusive(-zTargetRange, zTargetRange)
                );
                TrailParticleOption particle = new TrailParticleOption(target, color, random.nextIntBetweenInclusive(80, 200));
                double x = origin.x() + random.nextDouble();
                double y = origin.y() + random.nextDouble();
                double z = origin.z() + random.nextDouble();
                particles.add(particle, x, y, z, 0, 0, 0);
            }
        }
        particles.submit(level, baseTarget);
    }


    private boolean applyItemName(ItemStack result) {
        if (result.isEmpty() || itemName == null) return false;
        String name = StringUtil.filterText(itemName);
        if (name.isBlank()) return result.remove(DataComponents.CUSTOM_NAME) != null;
        if (name.length() > 50 || name.equals(result.getHoverName().getString())) return false;
        result.set(DataComponents.CUSTOM_NAME, Component.literal(name));
        return true;
    }

    private void onInputsChanged() {
        updateHammerblendPositions();
        remainder = ItemStack.EMPTY;
        perfectableEnchantments = hasOnlyOneItem() ? AnvilUtils.getPerfectables(getNonEmptyItem()) : List.of();
        if (perfectableEnchantments.isEmpty()) {
            selectedPerfectableEnchantment = null;
            perfectingDisabled = false;
        }
        setCurrentCost(0);
        tooltipBonuses = BONUS_NONE;
        if (perfectingDisabled && hasOnlyOneItem()) {
            ItemStack result = getNonEmptyItem().copy();
            canExecute = applyItemName(result);
            resultSlot.setStackInSlot(0, canExecute ? result : ItemStack.EMPTY);
            return;
        }
        AnvilUtils.AnvilResult anvilResult = AnvilUtils.getResult(this);
        if (anvilResult.isSuccess()) {
            ItemStack result = anvilResult.result();
            boolean nameChanged = applyItemName(result);

            if (anvilResult.isNoop() && !nameChanged) {
                canExecute = false;
                resultSlot.setStackInSlot(0, ItemStack.EMPTY);
                return;
            }

            canExecute = true;
            resultSlot.setStackInSlot(0, result);
            setCurrentCost(anvilResult.cost());
            tooltipBonuses = computeTooltipBonuses(result);
        } else {
            canExecute = false;
            resultSlot.setStackInSlot(0, ItemStack.EMPTY);
        }
    }


    private int computeTooltipBonuses(ItemStack result) {
        if (result.isEmpty()) return BONUS_NONE;
        ItemStack progenitor = findProgenitor();
        if (progenitor.isEmpty()) return BONUS_NONE;

        int flags = BONUS_NONE;
        if (result.getMaxDamage() > progenitor.getMaxDamage()) flags |= BONUS_MAX_DAMAGE;
        if (AnvilUtils.getHoning(result) > AnvilUtils.getHoning(progenitor)
                || EnchantmentUtils.getItemEnchantability(result) > EnchantmentUtils.getItemEnchantability(progenitor)) flags |= BONUS_HONING;
        return flags;
    }


    public boolean hasMaxDamageBonus() {
        return (tooltipBonuses & BONUS_MAX_DAMAGE) != 0;
    }

    public boolean hasHoningBonus() {
        return (tooltipBonuses & BONUS_HONING) != 0;
    }

    public boolean hasNoBonus() {
        return tooltipBonuses == 0;
    }


    private void onTakeResult(Player player, ItemStack result) {
        int cost = currentCost;
        boolean canPerfect = hasOnlyOneItem();
        ItemStack progenitor = canPerfect ? getNonEmptyItem() : null;
        ItemStack leftover = remainder.copy();
        remainder = ItemStack.EMPTY;

        inputSlots.clear();
        inputSlots.setStackInSlot(1, leftover);

        if (level instanceof ServerLevel s) {
            consumeHammerblend(s, cost);
            boolean wasDestroyed = 3D * cost / ModConfig.Crafting.Anvil.COST_FOR_BREAKING.getAsInt() > level.getRandom().nextDouble() && damageAnvil();
            playSound(wasDestroyed ? SoundEvents.ANVIL_DESTROY : SoundEvents.ANVIL_USE);
            if (wasDestroyed) {
                level.destroyBlock(pos, false);
            }
        }

        if (canPerfect && player instanceof ServerPlayer p && AnvilUtils.isPerfected(result, progenitor)) {
            ModAdvancements.grantCriterion(p, "perfect_enchantment");
        }
        updateHammerblendPositions();
    }

    public void setDirty() {
        this.isDirty = true;
    }

    public void setInputsDirty() {
        setDirty();
        this.inputsDirty = true;
    }

    public boolean isDirty() {
        return this.isDirty || this.inputsDirty;
    }

    public boolean isInputsDirty() {
        return this.inputsDirty;
    }

    public void clearDirty() {
        this.isDirty = false;
    }

    public void clearInputsDirty() {
        this.inputsDirty = false;
    }


    @Override
    public boolean stillValid(Player player) {
        return level.getBlockState(pos).getBlock() instanceof AnvilBlock
                && player.isWithinBlockInteractionRange(pos, 4.0);
    }

    @Override
    protected boolean dropsLeftoverResult(Slot slot) {
        return slot.index == 2;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        ModUtils.giveOrDrop(player, inputSlots.getNonEmptyStacks());
    }

    @Override
    public void broadcastChanges() {
        tryRefreshHammerblend();
        super.broadcastChanges();
    }


    public void tryRefreshHammerblend() {
        if (this.level.getGameTime() % HAMMERBLEND_UPDATE_INTERVAL == 0) {
            updateHammerblendPositions();
        }
    }

    public boolean canExecute() {
        return canExecute;
    }

    public void setItemName(String name) {
        this.itemName = name;
        this.onInputsChanged();
    }

    public int getCurrentCost() {
        return currentCost;
    }

    public void setCurrentCost(int cost) {
        int diameter = ModConfig.Crafting.Anvil.HAMMERBLEND_RADIUS.getAsInt() * 2 + 1;
        this.currentCost = Math.clamp(cost, 0, Math.max(0, diameter * diameter * diameter - 3));
    }

    public Holder<Enchantment> getSelectedPerfectableEnchantment() {
        return selectedPerfectableEnchantment;
    }

    public void setSelectedPerfectableEnchantment(Holder<Enchantment> enchantment) {
        this.selectedPerfectableEnchantment = enchantment;
        this.onInputsChanged();
    }

    public boolean canPerfect() {
        return hasOnlyOneItem() && AnvilUtils.canBePerfected(getNonEmptyItem());
    }


    private ItemStack findProgenitor() {
        if (!hasAnyItem()) return ItemStack.EMPTY;
        ItemStack first = getFirstItem();
        ItemStack second = getSecondItem();
        if (first.isEmpty() != second.isEmpty()) return getNonEmptyItem();
        if (AnvilUtils.tryFuse(first, second) != null) return AnvilUtils.getFuseProgenitor(first, second);
        if (AnvilUtils.tryTransfer(first, second) != null) return second;
        if (AnvilUtils.canRepair(first, second)) return first;
        return ItemStack.EMPTY;
    }

    public String getBaseResultName() {
        ItemStack progenitor = findProgenitor();
        return progenitor.isEmpty() ? "" : progenitor.getHoverName().getString();
    }

    public void setRemainder(ItemStack stack) {
        remainder = stack;
    }


    public boolean damageAnvil() {
        BlockState newState = AnvilBlock.damage(level.getBlockState(pos));
        if (newState == null) {
            return true;
        } else {
            level.setBlockAndUpdate(pos, newState);
            return false;
        }
    }

    public void playSound(SoundEvent sound) {
        SoundHelper.sound(sound).at(pos).withDefaultPitch().play(level);
    }

    public List<Holder<Enchantment>> getPerfectableEnchantments() {
        return perfectableEnchantments;
    }

    public BlockPos getBlockPos() {
        return pos;
    }

    public boolean isResult(ItemStack itemStack) {
        return ItemStack.matches(resultSlot.getStackInSlot(0), itemStack);
    }
}