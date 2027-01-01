package net.plat12.essenceofminecraft.item.model;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class CopperTubeProperty implements RangeSelectItemModelProperty {

    public static final MapCodec<CopperTubeProperty> MAP_CODEC = MapCodec.unit(CopperTubeProperty::new);

    private static final String FLICKER_FRAMES = String.join("",
            "mmnmmommommnonmmonqnmmo",
            "abcdefghijklmnopqrstuvwxyzyxwvutsrqponmlkjihgfedcba",
            "mmmmmaaaaammmmmaaaaaabcdefgabcdefg",
            "mamamamamama",
            "jklmnopqrstuvwxyzyxwvutsrqponmlkj",
            "nmonqnmomnmomomno",
            "mmmaaaabcdefgmmmmaaaammmaamm",
            "mmmaaammmaaammmabcdefaaaammmmabcdefmmmaaaa",
            "aaaaaaaazzzzzzzz",
            "mmamammmmammamamaaamammma",
            "abcdefghijklmnopqrrqponmlkjihgfedcba"
    );

    public static float flickeringLight(long time) {
        return FLICKER_FRAMES.charAt((int) (time * 5 / 4 % FLICKER_FRAMES.length())) - 'a';
    }

    @Override
    public float get(ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        long time = level != null ? level.getGameTime() :
                owner != null ? owner.level().getGameTime() : System.currentTimeMillis() / 50;
        return flickeringLight(time + stack.getCount() * 1200L);


    }

    @Override
    public MapCodec<? extends RangeSelectItemModelProperty> type() {
        return MAP_CODEC;
    }

}
