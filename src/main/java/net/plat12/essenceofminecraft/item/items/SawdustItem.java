package net.plat12.essenceofminecraft.item.items;

import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.plat12.essenceofminecraft.block.ModBlocks;

public class SawdustItem extends DustItem {

    public SawdustItem(Properties properties, int amount) {
        super(properties, amount);
    }

    @Override
    protected Block getDustBlock() {
        return ModBlocks.SAWDUST.get();
    }

    @Override
    protected SoundEvent getPlaceSound() {
        return SoundEvents.SAND.placeSound().orElseThrow().value();
    }

    @Override
    protected boolean canPlaceOnFace(Direction face) {
        return face == Direction.UP;
    }
}
