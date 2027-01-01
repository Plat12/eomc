package net.plat12.essenceofminecraft.mixin.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.golem.CopperGolem;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.util.ModUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static net.plat12.essenceofminecraft.util.ModUtils.getGravityMultiplier;

@Mixin(Entity.class)
public abstract class EntityMixin implements ModUtils.IOldPositionHandler {
    @Unique
    private Vec3 eomc$serverLastFramePos = Vec3.ZERO;
    @Unique
    private Vec3 eomc$serverCurrentFramePos = Vec3.ZERO;

    @Shadow
    private Vec3 position;

    @Shadow
    public abstract Level level();

    @Override
    public void eomc$updateOldPos() {
        eomc$serverLastFramePos = eomc$serverCurrentFramePos;
        eomc$serverCurrentFramePos = position;
    }

    @Override
    public Vec3 eomc$getOldPos() {
        return eomc$serverLastFramePos;
    }


    @Inject(method = "getGravity", at = @At("RETURN"), cancellable = true)
    private void eomc$scaleGravity(CallbackInfoReturnable<Double> cir) {
        cir.setReturnValue(cir.getReturnValue() * getGravityMultiplier(this.level()));
    }

    @Inject(method = "push(Lnet/minecraft/world/entity/Entity;)V", at = @At("HEAD"), cancellable = true)
    private void eomc$preventCopperGolemPushing(Entity entity, CallbackInfo ci) {
        if ((Object) this instanceof CopperGolem && entity instanceof CopperGolem) {
            ci.cancel();
        }
    }

}