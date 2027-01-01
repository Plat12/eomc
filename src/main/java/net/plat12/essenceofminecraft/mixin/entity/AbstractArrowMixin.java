package net.plat12.essenceofminecraft.mixin.entity;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.data.attachment.ModDataAttachments;
import net.plat12.essenceofminecraft.enchantment.EnchantmentUtils;
import net.plat12.essenceofminecraft.entity.entities.projectile.FletchedArrowProjectile;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

import static net.plat12.essenceofminecraft.enchantment.EnchantmentUtils.*;

@Mixin(AbstractArrow.class)
public abstract class AbstractArrowMixin {
    @Unique
    private static final int RETURNAL_DELAY_TICKS = 40;


    @Shadow
    protected int inGroundTime;
    @Unique
    private int eomc$returnalTicks = -1;
    @Unique
    private boolean eomc$returning = false;
    @Unique
    private int eomc$returnTickCount;
    @Unique
    private boolean eomc$canReturn = false;
    @Unique
    private Entity eomc$homingTarget = null;
    @Unique
    private boolean eomc$hasAdjusted = false;

    @Shadow
    protected abstract boolean isInGround();

    @Shadow
    protected abstract ItemStack getPickupItem();


    @Inject(method = "tick", at = @At("HEAD"))
    public void eomc$tickArrowEffects(CallbackInfo ci) {
        AbstractArrow arrow = (AbstractArrow) (Object) this;
        eomc$tickReturnal(arrow);
        eomc$tickHoming(arrow);
    }

    private void eomc$tickReturnal(AbstractArrow arrow) {
        if (!arrow.hasData(ModDataAttachments.ARROW_RETURN_ACCELERATION)) return;

        float returnalAcceleration = arrow.getData(ModDataAttachments.ARROW_RETURN_ACCELERATION);

        if (returnalAcceleration <= 0) return;

        if (this.inGroundTime > 4) {
            this.eomc$canReturn = true;
        }

        if (this.eomc$returning) {
            Entity owner = arrow.getOwner();

            if (owner == null || !this.eomc$isAcceptableReturnOwner(arrow)) {
                if (!arrow.level().isClientSide() && arrow.pickup == AbstractArrow.Pickup.ALLOWED) {
                    arrow.spawnAtLocation((ServerLevel) arrow.level(), this.getPickupItem(), 0.1F);
                }
                arrow.discard();
                return;
            }

            if (!(owner instanceof Player)
                    && arrow.position().distanceTo(owner.getEyePosition()) < owner.getBbWidth() + 1.0) {
                arrow.discard();
                return;
            }

            arrow.setNoPhysics(true);
            Vec3 toOwner = owner.getEyePosition().subtract(arrow.position());

            arrow.setPosRaw(
                    arrow.getX(),
                    arrow.getY() + toOwner.y * 0.015 * returnalAcceleration,
                    arrow.getZ()
            );

            double speed = 0.05 * returnalAcceleration;
            arrow.setDeltaMovement(
                    arrow.getDeltaMovement().scale(0.95).add(toOwner.normalize().scale(speed))
            );
            arrow.needsSync = true;

            if (this.eomc$returnTickCount == 0) {
                SoundHelper.sound(ModSounds.ARROW_RETURN).withVolume(10.0f).withPitch(0.8f, 1.7f).playFrom(arrow);
            }

            this.eomc$returnTickCount++;
        }
    }

    @Unique
    private void eomc$tickHoming(AbstractArrow arrow) {
        if (this.eomc$returning || this.isInGround() || arrow.tickCount <= 2) return;

        if (!arrow.hasData(ModDataAttachments.ARROW_HOMING_POWER)) return;

        float homingPower = arrow.getData(ModDataAttachments.ARROW_HOMING_POWER);
        if (homingPower <= 0) return;

        if (this.eomc$hasAdjusted && arrow.level() instanceof ServerLevel level) {
            Vec3 pos = arrow.position();
            Vec3 movement = arrow.getDeltaMovement();
            int particleCount = 4;
            for (int i = 0; i < particleCount; ++i) {
                double interpolationFactor = (double) i / particleCount;
                double particleX = pos.x + movement.x * interpolationFactor;
                double particleY = pos.y + movement.y * interpolationFactor;
                double particleZ = pos.z + movement.z * interpolationFactor;

                level.sendParticles(
                        ParticleTypes.ENCHANTED_HIT,
                        particleX, particleY, particleZ, 1,
                        0, 0, 0, 0.1
                );
            }
            return;
        }

        int radius = HOMING_BASE_RADIUS + (int) (HOMING_RADIUS_PER_LEVEL * (homingPower - 1));

        List<LivingEntity> nearbyEntities = arrow.level().getEntitiesOfClass(
                LivingEntity.class,
                arrow.getBoundingBox().inflate(radius)
        );

        Entity newTarget = EnchantmentUtils.getHomingTarget(nearbyEntities, arrow);

        if (newTarget != null && newTarget.isAlive() && !this.eomc$hasAdjusted) {
            this.eomc$homingTarget = newTarget;

            SoundHelper.sound(ModSounds.ARROW_HOMING).withVolume(5.0f).withPitch(0.8f, 1.2f).playFrom(arrow);

            double accuracy = HOMING_BASE_ACCURACY + (HOMING_ACCURACY_PER_LEVEL * (homingPower - 1));

            if (accuracy > 0.1) {
                Vec3 arrowPos = arrow.position();
                Vec3 currentVelocity = arrow.getDeltaMovement();
                double currentSpeed = currentVelocity.length();

                Vec3 targetPos = eomc$predictTargetPosition(arrowPos, currentSpeed, this.eomc$homingTarget);

                Vec3 toTarget = targetPos.subtract(arrowPos);

                if (toTarget.lengthSqr() > 0.2) {
                    Vec3 currentDirection = currentVelocity.normalize();
                    Vec3 targetDirection = toTarget.normalize();

                    double deviationFactor = 1.0 - accuracy;
                    if (deviationFactor > 0) {
                        RandomSource random = arrow.getRandom();
                        double deviationX = (random.nextDouble() - 0.5) * deviationFactor * 2.0;
                        double deviationY = (random.nextDouble() - 0.5) * deviationFactor * 2.0;
                        double deviationZ = (random.nextDouble() - 0.5) * deviationFactor * 2.0;

                        targetDirection = targetDirection.add(deviationX, deviationY, deviationZ).normalize();
                    }

                    Vec3 desiredDirection = currentDirection.lerp(targetDirection, accuracy).normalize();
                    Vec3 desiredVelocity = desiredDirection.scale(currentSpeed);
                    Vec3 homingAdjustment = desiredVelocity.subtract(currentVelocity);

                    homingAdjustment = homingAdjustment.scale(accuracy);

                    arrow.setDeltaMovement(currentVelocity.add(homingAdjustment));
                    arrow.needsSync = true;

                    eomc$updateArrowRotation(arrow);
                    this.eomc$hasAdjusted = true;
                }
            }
        }
    }


    @Unique
    private Vec3 eomc$predictTargetPosition(Vec3 arrowPos, double arrowSpeed, Entity target) {
        Vec3 targetPos = target.getEyePosition();
        Vec3 targetVelocity = target.getDeltaMovement();

        if (targetVelocity.lengthSqr() < 0.01) {
            return targetPos;
        }

        double distance = arrowPos.distanceTo(targetPos);
        double timeToTarget = distance / arrowSpeed;

        Vec3 predictedPos = targetPos.add(targetVelocity.scale(timeToTarget));

        if (target instanceof LivingEntity) {
            double gravity = 0.08;
            double verticalAdjustment = -0.5 * gravity * timeToTarget * timeToTarget;
            predictedPos = predictedPos.add(0, verticalAdjustment, 0);
        }

        return predictedPos;
    }

    @Unique
    private void eomc$updateArrowRotation(AbstractArrow arrow) {
        Vec3 velocity = arrow.getDeltaMovement();
        double horizontalDistance = velocity.horizontalDistance();

        float yaw = (float) (Mth.atan2(velocity.x, velocity.z) * (180F / Math.PI));
        float pitch = (float) (Mth.atan2(velocity.y, horizontalDistance) * (180F / Math.PI));

        arrow.setYRot(yaw);
        arrow.setXRot(pitch);
        arrow.yRotO = yaw;
        arrow.xRotO = pitch;
    }

    @Inject(method = "tick", at = @At("TAIL"))
    public void eomc$tickReturnalStart(CallbackInfo ci) {
        AbstractArrow arrow = (AbstractArrow) (Object) this;
        eomc$startReturnalAfterDelay(arrow);
    }


    private void eomc$startReturnalAfterDelay(AbstractArrow arrow) {
        if (!arrow.hasData(ModDataAttachments.ARROW_RETURN_ACCELERATION)) return;

        float returnalAcceleration = arrow.getData(ModDataAttachments.ARROW_RETURN_ACCELERATION);

        if (returnalAcceleration <= 0 || this.eomc$returning) return;

        if (this.isInGround()) {
            if (this.eomc$returnalTicks < 0) this.eomc$returnalTicks = 0;
            else this.eomc$returnalTicks++;
        }

        if (this.eomc$returnalTicks >= RETURNAL_DELAY_TICKS) {
            this.eomc$returning = true;
            arrow.setNoPhysics(true);
            this.eomc$returnTickCount = 0;
        }
    }

    @Unique
    private boolean eomc$isAcceptableReturnOwner(AbstractArrow arrow) {
        Entity entity = arrow.getOwner();
        if (entity == null || !entity.isAlive()) {
            return false;
        }
        return !(entity instanceof ServerPlayer) || !entity.isSpectator();
    }

    @Inject(method = "onHitEntity", at = @At("HEAD"))
    public void eomc$updateStateOnEntityHit(EntityHitResult result, CallbackInfo ci) {
        AbstractArrow arrow = (AbstractArrow) (Object) this;

        if (arrow.hasData(ModDataAttachments.ARROW_RETURN_ACCELERATION)) {
            this.eomc$canReturn = true;
        }
        this.eomc$homingTarget = null;
    }

    @Inject(method = "applyInertia", at = @At("HEAD"), cancellable = true)
    public void eomc$skipInertiaWithoutGravity(float inertia, CallbackInfo ci) {
        AbstractArrow arrow = (AbstractArrow) (Object) this;
        if (arrow.isNoGravity() && !arrow.isInWater()) {
            ci.cancel();
        }
    }

    @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;isAir()Z"))
    private boolean eomc$ignoreBlockInside(boolean isAir) {
        return isAir || eomc$passesThroughBlocks();
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;clipIncludingBorder(Lnet/minecraft/world/level/ClipContext;)Lnet/minecraft/world/phys/BlockHitResult;"))
    private BlockHitResult eomc$ignoreBlocksInPath(Level level, ClipContext context, Operation<BlockHitResult> original) {
        BlockHitResult result = original.call(level, context);
        if (!eomc$passesThroughBlocks() || result.isWorldBorderHit()) return result;
        return BlockHitResult.miss(context.getTo(), result.getDirection(), BlockPos.containing(context.getTo()));
    }

    @Unique
    private boolean eomc$passesThroughBlocks() {
        return (Object) this instanceof FletchedArrowProjectile arrow && arrow.passesThroughBlocks();
    }

    @Inject(method = "onHitBlock", at = @At("HEAD"))
    public void eomc$updateStateOnBlockHit(BlockHitResult result, CallbackInfo ci) {
        this.eomc$homingTarget = null;
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    public void eomc$loadReturnal(ValueInput input, CallbackInfo ci) {
        AbstractArrow arrow = (AbstractArrow) (Object) this;

        if (this.eomc$returning && arrow.getOwner() == null) {
            this.eomc$returning = false;
            arrow.setNoPhysics(false);
        }


        this.eomc$canReturn = input.getBooleanOr("canReturn", false);

        this.eomc$homingTarget = null;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    public void eomc$saveReturnal(ValueOutput output, CallbackInfo ci) {
        if (this.eomc$canReturn) {
            output.putBoolean("canReturn", true);
        }

    }

    @Redirect(
            method = "onHitEntity",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/projectile/arrow/AbstractArrow;deflect(Lnet/minecraft/world/entity/projectile/ProjectileDeflection;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/EntityReference;ZD)Z")
    )
    private boolean eomc$useCustomDeflection(AbstractArrow instance, ProjectileDeflection projectileDeflection, Entity entity, EntityReference<Entity> entityReference, boolean byAttack, double power) {
        ProjectileDeflection deflection = EnchantmentUtils.getDeflection(entity);
        boolean isRicochet = deflection != ProjectileDeflection.REVERSE && instance.getOwner() != null;
        EntityReference<Entity> newOwner = isRicochet ? EntityReference.of(entity) : entityReference;
        return instance.deflect(deflection, entity, newOwner, byAttack, power);
    }
}
