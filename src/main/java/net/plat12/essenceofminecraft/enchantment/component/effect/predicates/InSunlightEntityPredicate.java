package net.plat12.essenceofminecraft.enchantment.component.effect.predicates;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.util.ModUtils;
import org.jspecify.annotations.Nullable;


public record InSunlightEntityPredicate(boolean inverted) implements InvertibleEntitySubPredicate {

    public static final Codec<InSunlightEntityPredicate> CODEC = InvertibleEntitySubPredicate.invertibleCodec(InSunlightEntityPredicate::new);

    @Override
    public boolean test(Entity entity, ServerLevel serverLevel, @Nullable Vec3 vec3) {
        return ModUtils.isInSunlight(BlockPos.containing(entity.getEyePosition()), serverLevel);
    }
}