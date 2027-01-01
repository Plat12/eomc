package net.plat12.essenceofminecraft.mixin.level;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.golem.CopperGolem;
import net.minecraft.world.level.EntityGetter;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;
import java.util.function.Predicate;

@Mixin(EntityGetter.class)
public interface EntityGetterMixin {

    @WrapOperation(
            method = "getEntityCollisions",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/EntityGetter;getEntities(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;"
            )
    )
    private List<Entity> eomc$ignoreCopperGolemCollisions(
            EntityGetter instance,
            @Nullable Entity source,
            AABB area,
            Predicate<Entity> canCollide,
            Operation<List<Entity>> original
    ) {
        boolean isGolem = source instanceof CopperGolem;
        Predicate<Entity> copperGolemNoCollide = other ->
                !isGolem || !(other instanceof CopperGolem);

        return original.call(instance, source, area, canCollide.and(copperGolemNoCollide));
    }
}
