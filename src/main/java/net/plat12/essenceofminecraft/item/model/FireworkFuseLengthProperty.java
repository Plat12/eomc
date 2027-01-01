package net.plat12.essenceofminecraft.item.model;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Fireworks;
import org.jetbrains.annotations.Nullable;

public class FireworkFuseLengthProperty implements RangeSelectItemModelProperty {

    public static final MapCodec<FireworkFuseLengthProperty> MAP_CODEC = MapCodec.unit(new FireworkFuseLengthProperty());

    @Override
    public float get(ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        Fireworks fireworks = stack.get(DataComponents.FIREWORKS);
        return fireworks == null ? 0 : Math.clamp(fireworks.flightDuration() - 1, 0, 2);
    }

    @Override
    public MapCodec<? extends RangeSelectItemModelProperty> type() {
        return MAP_CODEC;
    }
}
