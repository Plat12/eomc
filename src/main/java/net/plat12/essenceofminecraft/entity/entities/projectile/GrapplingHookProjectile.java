package net.plat12.essenceofminecraft.entity.entities.projectile;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.enchantment.EnchantmentUtils;
import net.plat12.essenceofminecraft.enchantment.component.ModEnchantmentEffectComponents;
import net.plat12.essenceofminecraft.entity.ModEntities;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import org.jetbrains.annotations.NotNull;

public class GrapplingHookProjectile extends AbstractArrow {

    public static final float TOWING_CHAIN_MULTIPLIER = 0.25f;
    public static final float SEGMENT_LENGTH = 0.5f;
    public static final float CHAIN_WIDTH = 2 / 16f;
    private static final EntityDataAccessor<Float> MAX_CHAIN_LENGTH = SynchedEntityData.defineId(GrapplingHookProjectile.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> RETURN_SPEED = SynchedEntityData.defineId(GrapplingHookProjectile.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> CHAIN_LENGTH = SynchedEntityData.defineId(GrapplingHookProjectile.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> RETURNING = SynchedEntityData.defineId(GrapplingHookProjectile.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> TOWING = SynchedEntityData.defineId(GrapplingHookProjectile.class, EntityDataSerializers.BOOLEAN);
    private static final float DEFAULT_MAX_CHAIN_LENGTH = 15 * SEGMENT_LENGTH;
    private static final float DEFAULT_RETURN_SPEED = 0.45f;
    private static final float MIN_CHAIN_LENGTH = 2 * SEGMENT_LENGTH;


    public GrapplingHookProjectile(EntityType<? extends AbstractArrow> type, Level level) {
        super(type, level);
    }

    private GrapplingHookProjectile(Level level, ItemStack originItem) {
        super(ModEntities.GRAPPLING_HOOK.get(), level);
        ItemStack stackToStore = originItem.isEmpty() ? new ItemStack(Items.BARRIER) : originItem;

        Float extraMaxLength = EnchantmentUtils.getEnchantmentComponentValue(stackToStore,
                ModEnchantmentEffectComponents.EXTRA_GRAPPLING_CHAIN_LENGTH.get(), level);
        if (extraMaxLength != null) {
            this.entityData.set(MAX_CHAIN_LENGTH, Math.max(MIN_CHAIN_LENGTH,
                    this.getMaxChainLength() + extraMaxLength));
        }
        Float extraReturnSpeed = EnchantmentUtils.getEnchantmentComponentValue(stackToStore,
                ModEnchantmentEffectComponents.EXTRA_GRAPPLING_WINDING_SPEED.get(), level);
        if (extraReturnSpeed != null) {
            this.entityData.set(RETURN_SPEED, Math.max(0.1f, this.getReturnSpeed() + extraReturnSpeed));
        }

        if (EnchantmentHelper.has(stackToStore, ModEnchantmentEffectComponents.GRAPPLING_TOW.get())) {
            this.entityData.set(TOWING, true);
            this.entityData.set(MAX_CHAIN_LENGTH, this.getMaxChainLength() * TOWING_CHAIN_MULTIPLIER);
        } else {
            this.entityData.set(TOWING, false);
        }

        this.firedFromWeapon = stackToStore;
        this.setChainLength(this.getMaxChainLength());

    }

    public static GrapplingHookProjectile shoot(Level level, LivingEntity shooter, ItemStack originItem, float velocity) {
        GrapplingHookProjectile projectile = new GrapplingHookProjectile(level, originItem);
        projectile.setOwner(shooter);
        Vec3 spawnPos = shooter.getEyePosition().add(shooter.getLookAngle().scale(0.5)).subtract(0, 0.25, 0);
        projectile.setPos(spawnPos);
        Vec3 lookVector = shooter.getLookAngle();
        projectile.shoot(lookVector.x, lookVector.y, lookVector.z, velocity, 0.01f);
        level.addFreshEntity(projectile);
        SoundHelper.sound(SoundEvents.ARROW_SHOOT).at(shooter.position()).withSource(SoundSource.NEUTRAL)
                .withVolume(0.5f).withPitch(0.8f, 1.6f).serverOnly().play(level);
        return projectile;
    }


    @Override
    public void tick() {
        super.tick();
        if (shouldRemove()) {
            reelIn();
        }

        if (this.isReturning()) {
            this.returningTick();
        } else if (this.isInGround() || this.entityData.get(TOWING)) {
            this.hookedTick();
        } else {
            this.unhookedTick();
        }
    }

    private boolean shouldRemove() {
        if (!(this.getOwner() instanceof LivingEntity owner)) return true;
        ItemStack originStack = this.getWeaponItem();
        return !(owner.getMainHandItem().equals(originStack)
                || owner.getOffhandItem().equals(originStack));
    }

    private void unhookedTick() {
        Entity owner = this.getOwner();
        if (owner == null) return;

        Vec3 chainStart = this.getChainStart();
        Vec3 chainEnd = this.getChainEnd();
        float currentDistance = (float) chainStart.distanceTo(chainEnd);
        float maxDistance = this.getChainLength();

        if (currentDistance > maxDistance) {
            Vec3 direction = chainEnd.subtract(chainStart).normalize();

            Vec3 constrainedPos = chainStart.add(direction.scale(maxDistance));
            this.setPos(constrainedPos);

            Vec3 velocity = this.getDeltaMovement();

            double velocityAlongChain = velocity.dot(direction);

            if (velocityAlongChain > 0) {
                Vec3 velocityAlongChainVec = direction.scale(velocityAlongChain);
                Vec3 velocityPerpendicular = velocity.subtract(velocityAlongChainVec);

                Vec3 elasticForce = direction.scale(-velocityAlongChain * 0.3);

                velocityPerpendicular = velocityPerpendicular.scale(0.95);

                this.setDeltaMovement(velocityPerpendicular.add(elasticForce));
            }
        }
    }

    private void hookedTick() {
        Entity owner = this.getOwner();
        if (!(owner instanceof LivingEntity livingOwner)) return;

        Vec3 chainStart = this.getChainStart();
        Vec3 chainEnd = this.getChainEnd();
        float currentDistance = (float) chainStart.distanceTo(chainEnd);
        float maxDistance = this.getChainLength();

        if (currentDistance > maxDistance) {
            Vec3 direction = chainStart.subtract(chainEnd).normalize();

            Vec3 constrainedOrigin = chainEnd.add(direction.scale(maxDistance));
            Vec3 displacement = constrainedOrigin.subtract(chainStart);


            Vec3 pullForce = displacement.scale(0.08);

            Vec3 currentVelocity = livingOwner.getDeltaMovement();
            Vec3 dampedVelocity = currentVelocity.scale(0.98);

            Vec3 newVelocity = dampedVelocity.add(pullForce);

            double maxPullSpeed = 0.5;
            if (newVelocity.length() > maxPullSpeed) {
                newVelocity = newVelocity.normalize().scale(maxPullSpeed);
            }

            livingOwner.setDeltaMovement(newVelocity);

            if (displacement.y < 0 && Math.abs(displacement.horizontalDistance()) > 0.1) {
                Vec3 swingForce = new Vec3(0, 0.02, 0);
                livingOwner.setDeltaMovement(livingOwner.getDeltaMovement().add(swingForce));
            }

            Vec3 finalVelocity = livingOwner.getDeltaMovement();
            if (finalVelocity.y < -0.5) {
                livingOwner.setDeltaMovement(new Vec3(finalVelocity.x, -0.5, finalVelocity.z));
            }
            livingOwner.needsSync = true;
            livingOwner.syncVelocity = true;
        } else if (currentDistance > maxDistance * 0.8) {
            Vec3 chainDirection = chainStart.subtract(chainEnd).normalize();
            Vec3 ownerVelocity = livingOwner.getDeltaMovement();
            Vec3 perpendicularVelocity = ownerVelocity.subtract(chainDirection.scale(ownerVelocity.dot(chainDirection)));
            Vec3 centripetalForce = chainDirection.scale(perpendicularVelocity.lengthSqr() * 0.01);
            livingOwner.setDeltaMovement(ownerVelocity.add(centripetalForce));
        }
    }

    private void returningTick() {
        Entity owner = this.getOwner();
        if (owner == null) return;
        if (this.getBoundingBox().intersects(owner.getBoundingBox())) {
            this.fancyDiscard();
            return;
        }
        Vec3 direction = this.getChainStart().subtract(this.getChainEnd()).normalize();
        this.addDeltaMovement(direction.scale(this.getReturnSpeed()));
    }

    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(MAX_CHAIN_LENGTH, DEFAULT_MAX_CHAIN_LENGTH);
        builder.define(CHAIN_LENGTH, DEFAULT_MAX_CHAIN_LENGTH);
        builder.define(RETURNING, false);
        builder.define(RETURN_SPEED, DEFAULT_RETURN_SPEED);
        builder.define(TOWING, false);

    }

    public boolean reelIn() {
        if (isReturning()) return false;
        this.startReturning();
        return true;
    }

    public int getSegmentCount() {
        return (int) Math.floor(getChainLength() / SEGMENT_LENGTH);
    }

    public boolean changeChainLength(float amount) {
        float oldLength = this.getChainLength();
        this.setChainLength(oldLength + amount);
        return this.getChainLength() != oldLength;
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        this.deflect(ProjectileDeflection.REVERSE, result.getEntity(), EntityReference.of(this.getOwner()), false, 1.0);
        this.setDeltaMovement(this.getDeltaMovement().scale(0.2));
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(Items.IRON_INGOT);
    }

    @Override
    protected void tickDespawn() {
        if (this.getOwner() instanceof LivingEntity owner
                && (owner.isDeadOrDying() || !owner.level().equals(this.level()))) {
            this.discard();
        }
    }

    public boolean isReturning() {
        return this.entityData.get(RETURNING);
    }

    public void startReturning() {
        this.entityData.set(RETURNING, true);
        this.setNoPhysics(true);
        this.setNoGravity(true);
        this.setInGround(false);
    }

    public float getChainLength() {
        return this.entityData.get(CHAIN_LENGTH);
    }

    public void setChainLength(float newLength) {
        this.entityData.set(CHAIN_LENGTH, Math.clamp(newLength, MIN_CHAIN_LENGTH, getMaxChainLength()));
    }

    public float getMaxChainLength() {
        return this.entityData.get(MAX_CHAIN_LENGTH);
    }

    public float getReturnSpeed() {
        return this.entityData.get(RETURN_SPEED);
    }

    @NotNull
    public Vec3 getChainEnd() {
        return this.getBoundingBox().getCenter().add(this.getLookAngle().normalize().reverse().scale(0.3));
    }

    public Vec3 getChainStart() {
        Entity owner = this.getOwner();
        if (owner == null) return this.getChainEnd();
        return owner.getBoundingBox().getCenter();
    }

    @Override
    protected ItemStack getPickupItem() {
        return new ItemStack(Items.IRON_INGOT);
    }

    public void fancyDiscard() {
        this.discard();
    }

    @Override
    public boolean shouldRender(double x, double y, double z) {
        return true;
    }

    @Override
    protected boolean tryPickup(Player player) {
        return false;
    }
}
