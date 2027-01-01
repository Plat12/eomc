package net.plat12.essenceofminecraft.item.model;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class EchoBellProperty implements ConditionalItemModelProperty {

    public static final MapCodec<EchoBellProperty> MAP_CODEC = MapCodec.unit(new EchoBellProperty());

    @Override
    public MapCodec<? extends ConditionalItemModelProperty> type() {
        return MAP_CODEC;
    }

    @Override   // return TRUE if we should be ringing
    public boolean get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed, ItemDisplayContext displayContext) {
        if (!(level != null && entity != null)) return false;
        return entity.getPersistentData().getLongOr("EchoBellRingStopTimeStamp", -1L) > level.getGameTime();
    }
}
