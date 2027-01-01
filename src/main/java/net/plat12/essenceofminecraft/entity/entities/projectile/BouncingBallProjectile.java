package net.plat12.essenceofminecraft.entity.entities.projectile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.entity.ModEntities;
import net.plat12.essenceofminecraft.item.ModItems;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;

import static net.minecraft.world.level.block.Block.popResource;
import static net.plat12.essenceofminecraft.util.ModUtils.getDirectionProperty;
import static net.plat12.essenceofminecraft.util.ModUtils.isMoving;

public class BouncingBallProjectile extends Projectile {
    private static final double BOUNCINESS = 0.9;

    public BouncingBallProjectile(EntityType<? extends BouncingBallProjectile> entityType, Level level) {
        super(entityType, level);
    }

    public static BouncingBallProjectile shoot(EntityType<BouncingBallProjectile> entityType, Level level, Entity shooter, float velocity) {
        BouncingBallProjectile projectile = new BouncingBallProjectile(entityType, level);

        projectile.setOwner(shooter);

        Vec3 lookVector = shooter.getLookAngle();
        projectile.setPos(shooter.getEyePosition().subtract(0, 0.25, 0));
        projectile.move(MoverType.SELF, lookVector.scale(0.5));
        projectile.setDeltaMovement(lookVector.scale(velocity));

        level.addFreshEntity(projectile);
        SoundHelper.sound(ModSounds.BALL_THROW).at(shooter.position()).withSource(SoundSource.NEUTRAL)
                .withVolume(0.5f).withPitch(0.4f / (level.getRandom().nextFloat() * 0.4f + 0.8f)).serverOnly()
                .play(level);
        return projectile;
    }


    public boolean isGlowball() {
        return this.getType() == ModEntities.BOUNCING_BALL.get();
    }

    private void placeGoop(Direction surfaceSide) {
        if (this.level().isClientSide() || !this.isGlowball()) return;

        BlockPos hitPos = BlockPos.containing(this.getBoundingBox().getCenter());
        if (!this.level().isInWorldBounds(hitPos)) return;

        BlockState hitState = this.level().getBlockState(hitPos);
        BlockState goopState = ModBlocks.GLOW_GOOP.get().defaultBlockState();
        BooleanProperty dirProperty = getDirectionProperty(surfaceSide);
        boolean doPlace = false;

        if (hitState.getBlock() == ModBlocks.GLOW_GOOP.get()
                && !hitState.getValue(dirProperty)) {
            goopState = hitState.setValue(dirProperty, true);
            doPlace = true;
        }
        else if ((hitState.canBeReplaced() || hitState.isEmpty()) && hitState.getFluidState().isEmpty()) {
            goopState = goopState.setValue(dirProperty, true);
            doPlace = true;
        }

        if (doPlace && goopState.canSurvive(this.level(), hitPos)) {
            this.level().setBlockAndUpdate(hitPos, goopState);
            SoundHelper.sound(SoundEvents.HONEY_BLOCK.placeSound().orElseThrow().value()).at(hitPos).withVolume(0.5f).withPitch(0.3f, 1.0f)
                    .serverOnly().play(this.level(), this.random);
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder entityData) {
    }

    @Override
    protected double getEntityBounciness() {
        return BOUNCINESS;
    }

    @Override
    protected double getDefaultGravity() {
        return 0.08;
    }

    @Override
    protected float getAirDrag() {
        return 0.9991F;
    }

    @Override
    protected Entity.MovementEmission getMovementEmission() {
        return Entity.MovementEmission.NONE;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.isAlive()) return;

        Vec3 velocity = this.getDeltaMovement();
        if (this.onGround() && velocity.horizontalDistanceSqr() < 1.0E-5 && Math.abs(velocity.y) <= this.getGravity()
                && (this.tickCount + this.getId()) % 4 != 0) {
            this.applyEffectsFromBlocksForLastMovements();
            return;
        }

        if (velocity.lengthSqr() > 0.04) {
            Vec3 center = this.getBoundingBox().getCenter();
            EntityHitResult hitResult = ProjectileUtil.getEntityHitResult(this.level(), this, center, center.add(velocity),
                    this.getBoundingBox().expandTowards(velocity).inflate(1), this::canHitEntity);
            if (hitResult != null && !EventHooks.onProjectileImpact(this, hitResult)) {
                this.hitTargetOrDeflectSelf(hitResult);
            }
        }

        float groundFriction = 1;
        if (this.onGround()) {
            BlockPos groundPos = this.getBlockPosBelowThatAffectsMyMovement();
            groundFriction =
                    1 - (1 - this.level().getBlockState(groundPos).getFriction(this.level(), groundPos, this)) * 0.3F;
        }

        Vec3 impactVelocity = this.getDeltaMovement();
        this.move(MoverType.SELF, impactVelocity);
        this.applyEffectsFromBlocks();
        if (this.horizontalCollision || this.verticalCollision) {
            this.splatOnHitSurfaces(impactVelocity);
        }

        if (this.isInWater()) {
            double immersion = Math.clamp(this.getFluidHeight(FluidTags.WATER) - this.getBbHeight() * 0.2, 0, 1);
            this.setDeltaMovement(this.getDeltaMovement().scale(0.8).add(0,
                    immersion * 0.04 - this.getGravity() / 16, 0));
        } else {
            this.applyGravity();
            float airDrag = this.getAirDrag();
            this.setDeltaMovement(this.getDeltaMovement().multiply(
                    groundFriction * airDrag, airDrag, groundFriction * airDrag));
        }

        if (this.level().isClientSide()) {
            if (this.isGlowball()) {
                this.spawnTrailParticles();
            }
        } else if (this.onGround() && this.getDeltaMovement().horizontalDistanceSqr() > 0.01
                && this.random.nextInt(20) == 0) {
            SoundHelper.sound(ModSounds.BALL_ROLL).at(this.blockPosition())
                    .withSource(SoundSource.NEUTRAL).withVolume(0.1f).withPitch(0.8f, 1.2f).serverOnly()
                    .play(this.level());
        }
    }

    private void splatOnHitSurfaces(Vec3 impactVelocity) {
        double hardestImpact = 0;
        for (Direction.Axis axis : Direction.Axis.values()) {
            double impactSpeed = impactVelocity.get(axis);
            if (Math.abs(impactSpeed) > 0.1 && impactSpeed * this.getDeltaMovement().get(axis) <= 0) {
                this.placeGoop(Direction.fromAxisAndDirection(axis,
                        impactSpeed > 0 ? Direction.AxisDirection.POSITIVE : Direction.AxisDirection.NEGATIVE));
                hardestImpact = Math.max(hardestImpact, Math.abs(impactSpeed));
            }
        }

        if (hardestImpact > 0) {
            SoundHelper.sound(ModSounds.BALL_BOUNCE)
                    .withVolume((float) Math.min(0.8, hardestImpact * 0.5)).withPitch(0.9f, 1.1f).playFrom(this);
        }
    }

    @Override
    public void playerTouch(Player player) {
        if (!this.canHitEntity(player)) return;

        Entity pusher = player.getRootVehicle();
        Vec3 pusherToBall = this.position().subtract(pusher.position());
        if (pusherToBall.horizontalDistance() < 1.3 && pusher.getY() <= this.getBoundingBox().maxY
                && pusher.getBoundingBox().maxY > this.getY()) {
            double pushSpeed = Math.min(player.getKnownSpeed().length() * (player.isPassenger() ? 0.32 : 0.6), 0.5) * 3;
            Vec3 pushDirection = pusherToBall.horizontal().normalize();
            this.addDeltaMovement(new Vec3(pushDirection.x, this.onGround() ? 0.3 : 0, pushDirection.z).scale(pushSpeed));
            this.needsSync = true;
        }
    }

    @Override
    public boolean isPushable() {
        return this.isAlive();
    }

    @Override
    public void push(Entity entity) {
        if (this.canHitEntity(entity)) {
            super.push(entity);
        }
    }

    private void spawnTrailParticles() {
        AABB boundingBox = this.getBoundingBox().inflate(0.1);
        Vec3 minPos = boundingBox.getMinPosition();
        Vec3 maxPos = boundingBox.getMaxPosition();

        int particleCount = 5;

        RandomSource random = this.random;

        for (int i = 0; i < particleCount; i++) {
            double particleX = minPos.x + (maxPos.x - minPos.x) * random.nextDouble();
            double particleY = minPos.y + (maxPos.y - minPos.y) * random.nextDouble();
            double particleZ = minPos.z + (maxPos.z - minPos.z) * random.nextDouble();

            this.level().addParticle(ParticleTypes.GLOW,
                    particleX, particleY, particleZ,
                    0.0, 0.0, 0.0);
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult entityHitResult) {
        Vec3 velocity = this.getDeltaMovement();
        double speed = velocity.length();
        Vec3 knockback = velocity.normalize().scale(0.1 + speed * 0.05);
        entityHitResult.getEntity().push(knockback.x, 0.1 + speed * 0.01, knockback.z);

        this.setDeltaMovement(velocity.scale(-BOUNCINESS));
        this.needsSync = true;
        SoundHelper.sound(ModSounds.BALL_BOUNCE).withVolume(0.5f).withPitch(1.0f, 1.2f).playFrom(this);
    }

    @Override
    public void checkDespawn() {
        super.checkDespawn();

        boolean shouldDiscard = false;
        SoundEvent sound = null;

        if (this.isOnFire()) {
            shouldDiscard = true;
            sound = SoundEvents.GENERIC_BURN;
        } else if (!isMoving(this, 0.00005) && this.tickCount > 200) {
            shouldDiscard = true;
            popResource(this.level(), this.blockPosition(), new ItemStack(this.isGlowball() ? ModItems.BOUNCING_BALL.get() : ModItems.SULFUR_BALL.get()));
            sound = SoundEvents.ITEM_PICKUP;
        }

        if (shouldDiscard) {
            this.discard();
            SoundHelper.sound(sound).at(this.blockPosition()).withSource(SoundSource.PLAYERS).withPitch(0.6f, 0.9f)
                    .play(this.level());
        }
    }
}
