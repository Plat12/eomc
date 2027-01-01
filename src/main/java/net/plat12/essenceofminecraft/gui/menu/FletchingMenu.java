package net.plat12.essenceofminecraft.gui.menu;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.data.gen.advancement.ModAdvancements;
import net.plat12.essenceofminecraft.gui.ModMenus;
import net.plat12.essenceofminecraft.gui.ui.ConfigurableSlot;
import net.plat12.essenceofminecraft.item.ModItems;
import net.plat12.essenceofminecraft.registry.arrow.ArrowPartRegistry;
import net.plat12.essenceofminecraft.registry.arrow.ArrowParts;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.ModUtils;
import net.plat12.essenceofminecraft.util.container.ItemStackContainer;

public class FletchingMenu extends ExtendedContainerMenu {

    public static final int FIN_SLOT = 0;
    public static final int SHAFT_SLOT = 1;
    public static final int HEAD_SLOT = 2;
    public static final int ARROWS_PER_CRAFT = 8;
    private final ItemStackContainer contents = new ItemStackContainer(3);
    private final ItemStackContainer resultSlot = new ItemStackContainer(1);
    private final ContainerLevelAccess access;


    public FletchingMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, ContainerLevelAccess.NULL);
    }

    public FletchingMenu(int containerId, Inventory inventory, ContainerLevelAccess access) {
        super(ModMenus.FLETCHING_MENU.get(), containerId);
        this.access = access;
        setupSlots(inventory);
    }

    public static void openMenu(Player player, Level level, BlockPos pos) {
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new FletchingMenu(id, inventory, ContainerLevelAccess.create(level, pos)),
                Component.translatable("menu.essenceofminecraft.fletching.title")));
    }


    private void setupSlots(Inventory inventory) {
        this.addSlot(new ConfigurableSlot(contents, contents::set, FIN_SLOT, 26, 54,
                ConfigurableSlot.NOOP_ON_TAKE,
                ConfigurableSlot.ALWAYS_ALLOW_PICKUP,
                ArrowPartRegistry::isFin));

        this.addSlot(new ConfigurableSlot(contents, contents::set, SHAFT_SLOT, 44, 36,
                ConfigurableSlot.NOOP_ON_TAKE,
                ConfigurableSlot.ALWAYS_ALLOW_PICKUP,
                ArrowPartRegistry::isShaft));

        this.addSlot(new ConfigurableSlot(contents, contents::set, HEAD_SLOT, 62, 18,
                ConfigurableSlot.NOOP_ON_TAKE,
                ConfigurableSlot.ALWAYS_ALLOW_PICKUP,
                ArrowPartRegistry::isHead));


        this.addSlot(ConfigurableSlot.resultSlot(resultSlot, resultSlot::set, 0, 134, 36,
                this::onTakeResult, ConfigurableSlot.ALWAYS_ALLOW_PICKUP));

        addPlayerSlots(inventory, 84);
    }

    private void onTakeResult(Player player, ItemStack stack) {
        if (stack.isEmpty()) return;
        consumeIngredients();
        SoundHelper.sound(ModSounds.FLETCHING_TABLE_USE).playVoice(player);
        if (player instanceof ServerPlayer serverPlayer) {
            ModAdvancements.grantCriterion(serverPlayer, "use_fletching_table");
        }
    }

    private void refreshResult() {
        resultSlot.setStackInSlot(0, createResult());
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        refreshResult();
    }

    private void consumeIngredients() {
        for (int slot = FIN_SLOT; slot <= HEAD_SLOT; slot++) {
            contents.shrink(slot, 1);
        }
    }

    private ArrowParts createParts() {
        for (int i = FIN_SLOT; i <= HEAD_SLOT; i++) {
            if (contents.isEmpty(i)) {
                return null;
            }
        }
        return ArrowParts.of(
                contents.getStackInSlot(FIN_SLOT).getItem(),
                contents.getStackInSlot(SHAFT_SLOT).getItem(),
                contents.getStackInSlot(HEAD_SLOT).getItem());
    }


    private ItemStack createResult() {
        ArrowParts parts = createParts();
        if (parts == null) return ItemStack.EMPTY;

        boolean isDefaultArrow = parts.equals(ArrowParts.getDefault());

        Item arrowType = isDefaultArrow ? Items.ARROW : ModItems.FLETCHED_ARROW.get();

        ItemStack result = new ItemStack(arrowType, ARROWS_PER_CRAFT);

        if (!isDefaultArrow) {
            result.set(ModDataComponents.ARROW_PARTS, parts);
        }
        return result;
    }


    @Override
    public void removed(Player player) {
        super.removed(player);
        ModUtils.giveOrDrop(player, contents.getStacks());
    }


    @Override
    public boolean stillValid(Player player) {
        return stillValid(this.access, player, Blocks.FLETCHING_TABLE);
    }

    @Override
    protected boolean dropsLeftoverResult(Slot slot) {
        return slot.index == 3;
    }
}
