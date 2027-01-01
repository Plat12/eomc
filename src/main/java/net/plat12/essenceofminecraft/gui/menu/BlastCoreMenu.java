package net.plat12.essenceofminecraft.gui.menu;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;
import net.plat12.essenceofminecraft.block.entity.entities.blast.BlastCoreBlockEntity;
import net.plat12.essenceofminecraft.block.entity.entities.blast.BlastCoreBlockEntity.BlastingState;
import net.plat12.essenceofminecraft.gui.ModMenus;
import net.plat12.essenceofminecraft.util.container.ItemStackContainer;

import java.util.Map;

public class BlastCoreMenu extends AbstractBlockEntityMenu<BlastCoreBlockEntity> {


    public BlastCoreMenu(int containerId, Inventory inventory, BlastCoreBlockEntity blockEntity) {
        super(ModMenus.BLAST_CORE_MENU.get(), containerId, blockEntity);
        this.buildSlots(inventory);
    }

    public BlastCoreMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(containerId, inventory, (BlastCoreBlockEntity) blockEntityFromBuffer(buf));
    }

    private void buildSlots(Inventory inventory) {
        ItemStackContainer fuelStorage = blockEntity.getFuelStorage();
        for (int i = 0; i < fuelStorage.size(); i++) {
            this.addSlot(new ResourceHandlerSlot(fuelStorage, fuelStorage::set, i,
                    8 + 18 * i, 108, Slot.Section.FUEL) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return blockEntity.isAcceptableFuel(stack);
                }
            });
        }
        addPlayerSlots(inventory, 140);
    }

    public double getBarProgress() {
        return blockEntity.getFuelProgress();
    }

    public double getSuperheatBarProgress() {
        return blockEntity.canBeSuperheated() ? blockEntity.getSuperheatProgress() : 0.0D;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (blockEntity.getState() == BlastingState.IDLE) {
            blockEntity.startBootup();
            if (blockEntity.getLevel() instanceof ServerLevel) {
                player.closeContainer();
            }
        } else {
            blockEntity.abort();
        }
        return true;
    }

    public BlastingState getBlastingState() {
        return blockEntity.getState();
    }

    public BlastCoreBlockEntity.ChamberError getChamberErrorState() {
        return blockEntity.getErrorState();
    }

    public BlastCoreBlockEntity.BlastingStartError getBlastStartErrorState() {
        return blockEntity.getBlastingStartError();
    }

    public int[] getWallBarsHeights() {
        return blockEntity.getWallBarsHeights();
    }

    public double[] getWallPercentages() {
        return blockEntity.getWallPercentages();
    }

    public Map<Item, Integer> getItemCounts() {
        return blockEntity.getItemCounts();
    }


    public double getSmeltingSpeed() {
        return blockEntity.getSmeltingSpeedDisplayPercentage();
    }

    public double getFuelEfficiency() {
        return blockEntity.getFuelEfficiencyDisplayPercentage();
    }

    public boolean hasHeavyCore() {
        return blockEntity.hasHeavyCore();
    }

    public int getConcurrentStacks() {
        return blockEntity.getStackCount();
    }

    public BlastCoreBlockEntity.SuperheatError getSuperheatError() {
        return blockEntity.getSuperheatError();
    }

    public int getChamberVolume() {
        return blockEntity.getChamberVolume();
    }


    @Override
    public void removed(Player player) {
        super.removed(player);
        blockEntity.closeMenu();
    }

    public boolean isSuperheated() {
        return blockEntity.isSuperheated();
    }
}
