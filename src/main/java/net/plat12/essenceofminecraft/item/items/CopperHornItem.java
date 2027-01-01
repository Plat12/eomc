package net.plat12.essenceofminecraft.item.items;

import net.minecraft.world.item.ItemUseAnimation;
import net.plat12.essenceofminecraft.sound.ModSounds;

public class CopperHornItem extends InstrumentItem {

    public CopperHornItem(Properties properties) {
        super(properties, ItemUseAnimation.TOOT_HORN,
                new int[][]{
                        {0, 4, 7, 6, 4, 2},
                        {-5, 2, 0, 6, 4, 4},
                        {7, 3, 4, 1, 0, 4, 2, 4},
                        {0, 3, 0, 1, 4, 4, 0, 4},
                        {4, 2, 5, 2, 7, 4, 4, 4},
                        {7, 6, 9, 2, 7, 4},
                        {0, 2, 2, 2, 4, 2, 2, 2, 0, 4},
                        {-5, 4, -3, 4, 0, 4},
                        {9, 4, 7, 2, 4, 2, 2, 4},
                        {0, 3, 4, 1, 7, 3, 4, 1, 0, 4},
                        {4, 6, 2, 2, -3, 4},
                        {7, 4, 0, 4, 5, 4}
                },
                new InstrumentSound(ModSounds.COPPER_HORN_MID.get(), 0, 0),
                new InstrumentSound(ModSounds.COPPER_HORN_HIGH.get(), 15, 12),
                new InstrumentSound(ModSounds.COPPER_HORN_LOW.get(), -12.7, -12));
    }
}
