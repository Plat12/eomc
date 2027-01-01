package net.plat12.essenceofminecraft.gui.menu;

import net.minecraft.util.Prediction;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.plat12.essenceofminecraft.gui.ModMenus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;


public abstract class ExtendedContainerMenu extends AbstractContainerMenu {
    protected ExtendedContainerMenu(@Nullable MenuType<?> menuType, int containerId) {
        super(menuType, containerId);
    }


    protected void addPlayerSlots(Inventory inventory, int inventoryY) {
        for (int row = 0; row < ModMenus.PLAYER_INVENTORY_ROW_COUNT; ++row) {
            for (int col = 0; col < ModMenus.PLAYER_INVENTORY_COLUMN_COUNT; ++col) {
                int slotIndex = col + row * ModMenus.PLAYER_INVENTORY_COLUMN_COUNT + ModMenus.HOTBAR_SLOT_COUNT;
                int xPos = 8 + col * 18;
                int yPos = inventoryY + row * 18;
                this.addSlot(new Slot(inventory, slotIndex, xPos, yPos, Slot.Section.INVENTORY));
            }
        }
        for (int slot = 0; slot < ModMenus.HOTBAR_SLOT_COUNT; ++slot) {
            int xPos = 8 + slot * 18;
            this.addSlot(new Slot(inventory, slot, xPos, inventoryY + 58, Slot.Section.HOTBAR));
        }
    }

    protected boolean dropsLeftoverResult(Slot slot) {
        return false;
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int slotIndex) {
        Slot slot = this.slots.get(slotIndex);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = slot.getItem();
        ItemStack stackCopy = stack.copy();

        int playerInventoryEnd = this.slots.size();
        int playerInventoryStart = playerInventoryEnd - ModMenus.VANILLA_SLOT_COUNT;


        int startIndex;
        int endIndex;

        if (slotIndex >= playerInventoryStart) {
            startIndex = 0;
            endIndex = playerInventoryStart;
        } else {
            startIndex = playerInventoryStart;
            endIndex = playerInventoryEnd;
        }

        if (!this.moveItemStackTo(stack, startIndex, endIndex, false)) {
            return ItemStack.EMPTY;
        }

        boolean dropLeftover = !stack.isEmpty() && this.dropsLeftoverResult(slot);
        if (stack.isEmpty() || dropLeftover) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }

        if (stack.getCount() == stackCopy.getCount()) {
            return ItemStack.EMPTY;
        }

        slot.onTake(player, stackCopy);
        if (dropLeftover) {
            player.drop(stack, false, Prediction.PREDICTED);
        }
        return stackCopy;
    }


}
