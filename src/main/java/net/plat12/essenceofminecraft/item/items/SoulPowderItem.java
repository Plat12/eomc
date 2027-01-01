package net.plat12.essenceofminecraft.item.items;

import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.plat12.essenceofminecraft.block.ModBlocks;


public class SoulPowderItem extends DustItem {

    public SoulPowderItem(Properties properties, int amount) {
        super(properties, amount);
    }

    @Override
    protected Block getDustBlock() {
        return ModBlocks.SOUL_POWDER.get();
    }

    @Override
    protected SoundEvent getPlaceSound() {
        return SoundEvents.SOUL_SOIL.placeSound().orElseThrow().value();
    }

    @Override
    protected boolean canPlaceOnFace(Direction face) {
        return face == Direction.UP;
    }
}