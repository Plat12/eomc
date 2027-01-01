package net.plat12.essenceofminecraft.mixin.entity;

import net.minecraft.core.Holder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.storage.ValueInput;
import net.plat12.essenceofminecraft.data.attachment.attachments.Owner;
import net.plat12.essenceofminecraft.entity.entities.projectile.FletchedArrowProjectile;
import net.plat12.essenceofminecraft.item.items.tools.ClimbingPickItem;
import net.plat12.essenceofminecraft.util.ModUtils;
import net.plat12.essenceofminecraft.util.misc.NaturalSize;
import net.plat12.essenceofminecraft.util.misc.SizeScaling;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin implements ModUtils.SizedHealthHolder {

    @Unique
    private float eomc$healthFactor = 1.0F;

    @Shadow
    public abstract float getScale();

    @Shadow
    public abstract AttributeMap getAttributes();

    @Unique
    @Override
    public void eomc$markHealthScaled() {
        this.eomc$healthFactor = SizeScaling.getHealthFactor(this.getAttributes());
    }

    @Inject(
            method = "readAdditionalSaveData",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;setHealth(F)V"
            )
    )
    private void eomc$loadSize(ValueInput input, CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (!entity.level().isClientSide()) {
            NaturalSize.upgradeOldSave(entity, input);
        }
        this.eomc$markHealthScaled();
    }

    @Inject(method = "onAttributeUpdated", at = @At("HEAD"))
    private void eomc$keepHealthPercentage(Holder<Attribute> attribute, CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (!attribute.is(Attributes.MAX_HEALTH) || entity.level().isClientSide()) return;
        float factor = SizeScaling.getHealthFactor(this.getAttributes());
        if (factor != this.eomc$healthFactor) {
            float previous = this.eomc$healthFactor;
            this.eomc$healthFactor = factor;
            entity.setHealth(entity.getHealth() * factor / previous);
        }
    }


    @Inject(method = "canAttack", at = @At("HEAD"), cancellable = true)
    private void eomc$neverAttackAllies(LivingEntity target, CallbackInfoReturnable<Boolean> cir) {
        if (Owner.areAllied((LivingEntity) (Object) this, target)) {
            cir.setReturnValue(false);
        }
    }


    @Inject(method = "onClimbable", at = @At("RETURN"), cancellable = true)
    private void eomc$climbWithPicks(CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue()) return;
        if (ClimbingPickItem.isClimbingWithPicks((LivingEntity) (Object) this)) {
            cir.setReturnValue(true);
        }
    }


    @Inject(method = "getVoicePitch", at = @At("RETURN"), cancellable = true)
    private void eomc$scaleVoicePitch(CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(cir.getReturnValueF() * (1.0f / this.getScale()));
    }

    @Inject(method = "resolveMobResponsibleForDamage", at = @At("HEAD"), cancellable = true)
    private void eomc$hideSilentArrowShooter(DamageSource source, CallbackInfo ci) {
        if (source.getDirectEntity() instanceof FletchedArrowProjectile arrow && arrow.isSilent()) {
            ci.cancel();
        }
    }
}
