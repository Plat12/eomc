package net.plat12.essenceofminecraft.gui.menu;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.plat12.essenceofminecraft.block.entity.entities.abstracts.ExtendedBlockEntity;
import net.plat12.essenceofminecraft.util.ModUtils;

public abstract class AbstractBlockEntityMenu<T extends BlockEntity> extends ExtendedContainerMenu {
    protected final T blockEntity;

    protected AbstractBlockEntityMenu(MenuType<?> menuType, int containerId, T blockEntity) {
        super(menuType, containerId);
        this.blockEntity = blockEntity;
    }

    protected static BlockEntity blockEntityFromBuffer(RegistryFriendlyByteBuf buf) {
        return ModUtils.MC.getLevel().getBlockEntity(buf.readBlockPos());
    }

    public T getBlockEntity() {
        return blockEntity;
    }

    @Override
    public boolean stillValid(Player player) {
        return !blockEntity.isRemoved() && player.isWithinBlockInteractionRange(blockEntity.getBlockPos(), 4.0);
    }


    public void playSound(SoundEvent soundEvent) {
        ExtendedBlockEntity.playSound(blockEntity, soundEvent);
    }


}