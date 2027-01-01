package net.plat12.essenceofminecraft.item.model;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.data.component.components.ArmorStandState;
import org.jetbrains.annotations.Nullable;

public class ArmorStandTypeProperty implements RangeSelectItemModelProperty {

    public static final MapCodec<ArmorStandTypeProperty> MAP_CODEC = MapCodec.unit(new ArmorStandTypeProperty());

    @Override
    public float get(ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        return stack.getOrDefault(ModDataComponents.ARMOR_STAND_STATE, ArmorStandState.DEFAULT).index();
    }

    @Override
    public MapCodec<? extends RangeSelectItemModelProperty> type() {
        return MAP_CODEC;
    }
}
