package net.plat12.essenceofminecraft.gui.menu;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.plat12.essenceofminecraft.block.entity.entities.blast.BlastCrucibleBlockEntity;
import net.plat12.essenceofminecraft.gui.ModMenus;
import net.plat12.essenceofminecraft.gui.ui.ConfigurableSlot;
import net.plat12.essenceofminecraft.util.container.ItemStackContainer;

public class BlastCrucibleMenu extends AbstractBlockEntityMenu<BlastCrucibleBlockEntity> {


    public BlastCrucibleMenu(Inventory inventory, int containerId, BlastCrucibleBlockEntity blockEntity) {
        super(ModMenus.BLAST_CRUCIBLE_MENU.get(), containerId, blockEntity);
        buildSlots(inventory);
    }

    public BlastCrucibleMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buf) {
        this(playerInventory, containerId, (BlastCrucibleBlockEntity) blockEntityFromBuffer(buf));
    }

    private void buildSlots(Inventory inventory) {
        final BlastCrucibleBlockEntity crucible = blockEntity;
        final ItemStackContainer inputs = blockEntity.getInputs();
        final ItemStackContainer outputs = blockEntity.getOutputs();
        for (int side = 0; side < 2; side++) {
            boolean isInput = side == 0;
            final int startX = isInput ? 8 : 98;
            for (int row = 0; row < 3; row++) {
                final int y = 16 + row * 18;
                for (int col = 0; col < 4; col++) {
                    int idx = row * 4 + col;
                    int x = startX + col * 18;
                    if (isInput) {
                        this.addSlot(new ConfigurableSlot(inputs, (index, i, a) -> {
                            if (!inputs.getResource(index).equals(i)) {
                                crucible.resetTicksForSlot(index);
                            }
                            inputs.set(index, i, a);

                        }, idx, x, y,
                                ConfigurableSlot.NOOP_ON_TAKE,
                                ConfigurableSlot.ALWAYS_ALLOW_PICKUP, crucible::canInsertInput));
                    } else {
                        this.addSlot(ConfigurableSlot.outputSlot(outputs, outputs::set, idx, x, y));
                    }


                }
            }
        }

        addPlayerSlots(inventory, 84);
    }

    public double[] getSmeltProgress() {
        return blockEntity.getSmeltProgress();
    }


    @Override
    public void removed(Player player) {
        super.removed(player);
        blockEntity.closeMenu();
    }
}
