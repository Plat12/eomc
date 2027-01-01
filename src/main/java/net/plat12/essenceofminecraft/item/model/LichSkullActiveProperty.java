package net.plat12.essenceofminecraft.item.model;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.entity.entities.raiser.util.DeathQueue;
import org.jetbrains.annotations.Nullable;

public class LichSkullActiveProperty implements ConditionalItemModelProperty {
    public static final MapCodec<LichSkullActiveProperty> MAP_CODEC = MapCodec.unit(new LichSkullActiveProperty());

    @Override
    public MapCodec<? extends ConditionalItemModelProperty> type() {
        return MAP_CODEC;
    }

    @Override
    public boolean get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed, ItemDisplayContext displayContext) {
        return !stack.getOrDefault(ModDataComponents.STORED_DEATHS, new DeathQueue(0)).isEmpty();
    }
}
