package net.plat12.essenceofminecraft.enchantment.component.effect.predicates;

import com.mojang.serialization.Codec;
import net.minecraft.advancements.predicates.entity.EntitySubPredicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.function.Function;

public interface InvertibleEntitySubPredicate extends EntitySubPredicate {

    static <T extends InvertibleEntitySubPredicate> Codec<T> invertibleCodec(Function<Boolean, T> factory) {
        return Codec.BOOL.xmap(factory, InvertibleEntitySubPredicate::inverted).fieldOf("inverted").codec();
    }

    boolean inverted();

    boolean test(Entity entity, ServerLevel serverLevel, @Nullable Vec3 vec3);

    @Override
    default boolean matches(Entity entity, ServerLevel serverLevel, @Nullable Vec3 vec3) {
        return inverted() != test(entity, serverLevel, vec3);
    }
}