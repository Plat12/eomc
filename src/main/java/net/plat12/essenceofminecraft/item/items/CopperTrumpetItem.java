package net.plat12.essenceofminecraft.item.items;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemUseAnimation;
import net.plat12.essenceofminecraft.sound.ModSounds;

public class CopperTrumpetItem extends InstrumentItem {

    public CopperTrumpetItem(Properties properties) {
        super(properties, ItemUseAnimation.TOOT_HORN,
                new int[][]{
                        {0, 1, 0, 1, 0, 2, 4, 1, 4, 1, 4, 2, 7, 4},
                        {-5, 1, 0, 1, 4, 1, 7, 1, 12, 4, 7, 1, 12, 3},
                        {7, 2, 7, 1, 7, 1, 12, 3, 7, 1, 4, 2, 7, 2},
                        {12, 3, 12, 1, 12, 2, 14, 2, 16, 4},
                        {0, 3, 4, 1, 7, 2, 4, 1, 7, 1, 12, 4},
                        {7, 1, 7, 1, 7, 1, 7, 1, 12, 2, 7, 2, 16, 2, 12, 2},
                        {16, 2, 14, 1, 12, 1, 14, 2, 7, 2, 12, 1, 14, 1, 16, 2},
                        {0, 2, -5, 1, 0, 1, 4, 2, 0, 1, 4, 1, 7, 2, 4, 2},
                        {12, 1, 11, 1, 12, 1, 14, 1, 12, 2, 7, 2, 9, 1, 11, 1, 12, 2},
                        {4, 1, 5, 1, 7, 2, 12, 2, 7, 1, 9, 1, 7, 2, 12, 2},
                        {12, 1, 12, 1, 12, 1, 7, 1, 4, 2, 7, 1, 7, 1, 7, 1, 4, 1, 0, 2},
                        {0, 1, 4, 1, 7, 1, 4, 1, 7, 1, 12, 1, 7, 1, 12, 1, 16, 4}
                },
                new InstrumentSound(ModSounds.COPPER_TRUMPET.get(), 5, 0),
                new InstrumentSound(ModSounds.COPPER_TRUMPET_EXPOSED.get(), 5, 0),
                new InstrumentSound(ModSounds.COPPER_TRUMPET_WEATHERED.get(), 5, 0),
                new InstrumentSound(ModSounds.COPPER_TRUMPET_OXIDIZED.get(), 5, 0));
    }

    @Override
    protected int getAimedSemitone(Player player) {
        return (int) Math.round(player.getLookAngle().y * 12) + 5;
    }
}
