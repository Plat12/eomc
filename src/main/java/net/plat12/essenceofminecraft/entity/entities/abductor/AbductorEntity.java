package net.plat12.essenceofminecraft.entity.entities.abductor;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.ModUtils;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

import static net.plat12.essenceofminecraft.util.ModUtils.doubleInRange;

public class AbductorEntity extends Mob implements Enemy {

    public static final int ATTACK_ANIMATION_TICKS = 5;
    public static final EntityDataAccessor<Vector3fc> HOVER_POS = SynchedEntityData.defineId(AbductorEntity.class,
            EntityDataSerializers.VECTOR3);
    private static final double PUSH_STRENGTH = 2.5D;
    private static final double PULL_STRENGTH = -PUSH_STRENGTH;
    private static final double CLIP_MAX_TIME = 200;
    private static final double CLIP_STEP_SIZE = 1;
    private static final double SCORE_PER_FALLEN_BLOCK = 0.1;
    private static final double SCORE_PER_HOSTILE_MOB = 0.2;
    private static final double HOSTILE_MOB_CHECK_RANGE = 4;
    private static final double SCORE_FOR_LAVA = 2;
    private static final double SCORE_FOR_OTHER_HAZARDS = 1;
    private static final double MIN_ATTACK_DISTANCE = 6;
    private static final double MIN_ATTACK_DISTANCE_SQR = MIN_ATTACK_DISTANCE * MIN_ATTACK_DISTANCE;
    private static final double MAX_ATTACK_DISTANCE = 12;
    private static final double MAX_ATTACK_DISTANCE_SQR = MAX_ATTACK_DISTANCE * MAX_ATTACK_DISTANCE;
    private static final int VALID_ATTACK_POS_ATTEMPTS = 16;
    private static final int ATTACK_ATTEMPTS = 64;
    private static final double PLAYER_SIGHT_RADIUS = 64;
    private static final double PLAYER_SIGHT_RADIUS_SQR = PLAYER_SIGHT_RADIUS * PLAYER_SIGHT_RADIUS;
    private static final int HIDDEN_POS_ATTEMPTS = 64;
    private static final double HIDDEN_POS_SEARCH_RADIUS = 32;
    private static final int ATTACK_DELAY_TICKS = 10;
    private static final int ATTACK_ANIMATION_DELAY_TICKS = ATTACK_DELAY_TICKS - ATTACK_ANIMATION_TICKS;
    private static final double MAX_HOVER_DISTANCE_SQR = 0.75 * 0.75;
    private static final double HOVER_FORCE = 0.04;
    private static final double HOVER_PULLBACK = 0.08;
    private static final double HOVER_DAMPING = 0.85;
    // clientside
    public AbductorEntity.State clientPreviousState = null;
    public long clientTransitionStartMs = -1L;
    private State state = State.IDLE;

    protected AbductorEntity(EntityType<? extends Mob> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        super.tick();
        if (isAngered()) {
            // angered state management
        }

    }

    private Vec3 getHoverPos() {
        return new Vec3(entityData.get(HOVER_POS));
    }

    private void setHoverPos() {
        this.entityData.set(HOVER_POS, getBoundingBox().getCenter().toVector3f());
    }

    private void init() {
        setHoverPos();
    }

    private void hover() {
        Vec3 hoverPos = getHoverPos();
        Vec3 center = this.getBoundingBox().getCenter();
        Vec3 toHover = hoverPos.subtract(center);
        double distSqr = toHover.lengthSqr();

        Vec3 movement;

        if (distSqr > MAX_HOVER_DISTANCE_SQR) {
            movement = toHover.normalize().scale(HOVER_PULLBACK * (distSqr / MAX_HOVER_DISTANCE_SQR));
        } else {
            double biasFraction = distSqr / MAX_HOVER_DISTANCE_SQR;
            Vec3 randomDrift = new Vec3(
                    (this.random.nextDouble() - 0.5) * HOVER_FORCE,
                    (this.random.nextDouble() - 0.5) * HOVER_FORCE,
                    (this.random.nextDouble() - 0.5) * HOVER_FORCE
            );
            Vec3 pullBias = toHover.normalize().scale(HOVER_PULLBACK * biasFraction);
            movement = randomDrift.add(pullBias);
        }

        Vec3 newDelta = this.getDeltaMovement().add(movement).scale(HOVER_DAMPING);
        this.setDeltaMovement(newDelta);
    }

    private void applyImpulse(LivingEntity target) {
        SoundHelper.sound(state.getAttackSound()).sourceEntity(this).withDefaultPitch().play();
        target.addDeltaMovement(
                target.getBoundingBox().getCenter()
                        .subtract(this.getBoundingBox().getCenter())
                        .normalize().scale(state == State.PULLING ? PULL_STRENGTH : PUSH_STRENGTH));
        target.needsSync = true;
    }

    public void teleportTo(Vec3 pos) {
        SoundHelper.sound(ModSounds.ABDUCTOR_TELEPORT).playVoice(this);
        this.teleportTo(pos.x, pos.y, pos.z);
        SoundHelper.sound(ModSounds.ABDUCTOR_TELEPORT).playVoice(this);

        setHoverPos();
        // sfx, particles, etc.
    }

    private boolean canTeleportTo(Vec3 pos) {
        return level().noCollision(this, this.getBoundingBox().move(pos.subtract(this.position())), true);
    }

    private boolean canAttackFrom(Vec3 pos, LivingEntity target) {
        double distSqr = pos.distanceToSqr(target.position());
        return distSqr >= MIN_ATTACK_DISTANCE_SQR
                && distSqr <= MAX_ATTACK_DISTANCE_SQR
                && canTeleportTo(pos)
                && hasLineOfSight(target);
    }

    private boolean isBeingObserved() {
        Vec3 pos = position();
        return level().players().stream()
                .anyMatch(p ->
                        p.distanceToSqr(pos) <= PLAYER_SIGHT_RADIUS_SQR
                                && ModUtils.isBeingObserved(this, p, false));
    }

    private void tryTeleportToHiddenPos() {
        Vec3 hiddenPos = findHiddenPos();
        if (hiddenPos != null) {
            teleportTo(hiddenPos);
        }

    }

    private boolean isAngered() {
        return state.isAngered();
    }

    private boolean isAttacking() {
        return state.isAttacking();
    }

    public void startPerformingAttack(ScoredAttackPos attack) {
        teleportTo(attack.pos);
        // animation management, sfx, etc.
    }

    private Vec3 findHiddenPos() {
        if (!(level() instanceof ServerLevel level)) return position();
        List<ServerPlayer> players = level.players();
        LivingEntity target = getTarget();
        boolean hasTarget = target != null;
        Vec3 origin = hasTarget ? target.position() : position();

        Supplier<Vec3> candidateSupplier = hasTarget
                ? () -> origin.add(
                ModUtils.doubleInRing(MIN_ATTACK_DISTANCE, MAX_ATTACK_DISTANCE, random),
                ModUtils.doubleInRing(MIN_ATTACK_DISTANCE, MAX_ATTACK_DISTANCE, random),
                ModUtils.doubleInRing(MIN_ATTACK_DISTANCE, MAX_ATTACK_DISTANCE, random))
                : () -> origin.add(
                doubleInRange(-HIDDEN_POS_SEARCH_RADIUS, HIDDEN_POS_SEARCH_RADIUS, random),
                doubleInRange(-HIDDEN_POS_SEARCH_RADIUS, HIDDEN_POS_SEARCH_RADIUS, random),
                doubleInRange(-HIDDEN_POS_SEARCH_RADIUS, HIDDEN_POS_SEARCH_RADIUS, random));

        Predicate<Vec3> isValid = hasTarget
                ? candidate -> canAttackFrom(candidate, target)
                : this::canTeleportTo;

        if (players.isEmpty() && !hasTarget) {
            for (int attempts = HIDDEN_POS_ATTEMPTS; attempts > 0; attempts--) {
                Vec3 candidate = candidateSupplier.get();
                if (isValid.test(candidate)) return candidate;
            }
            return null;
        }

        List<Vec3> bestHiddenCandidates = new ArrayList<>();
        int bestHiddenObserverCount = Integer.MAX_VALUE;

        List<Vec3> bestVisibleCandidates = new ArrayList<>();
        int bestVisibleObserverCount = Integer.MAX_VALUE;

        for (int attempts = HIDDEN_POS_ATTEMPTS; attempts > 0; attempts--) {
            Vec3 candidate = candidateSupplier.get();
            if (!isValid.test(candidate)) continue;

            boolean seenByTarget = hasTarget
                    && target.distanceToSqr(candidate) <= PLAYER_SIGHT_RADIUS_SQR
                    && ModUtils.willBeObservedAt(this, target, candidate, false);

            int observerCount = 0;
            int currentBest = seenByTarget ? bestVisibleObserverCount : bestHiddenObserverCount;
            for (ServerPlayer p : players) {
                if (p.distanceToSqr(candidate) <= PLAYER_SIGHT_RADIUS_SQR
                        && ModUtils.willBeObservedAt(this, p, candidate, false)) {
                    if (++observerCount > currentBest) break;
                }
            }

            if (seenByTarget) {
                if (observerCount > bestVisibleObserverCount) continue;
                if (observerCount == 0 && bestHiddenCandidates.isEmpty()) return candidate;
                if (observerCount < bestVisibleObserverCount) {
                    bestVisibleObserverCount = observerCount;
                    bestVisibleCandidates.clear();
                }
                bestVisibleCandidates.add(candidate);
            } else {
                if (observerCount > bestHiddenObserverCount) continue;
                if (observerCount == 0) return candidate;
                if (observerCount < bestHiddenObserverCount) {
                    bestHiddenObserverCount = observerCount;
                    bestHiddenCandidates.clear();
                }
                bestHiddenCandidates.add(candidate);
            }
        }

        List<Vec3> best = bestHiddenCandidates.isEmpty() ? bestVisibleCandidates : bestHiddenCandidates;
        return best.isEmpty() ? null : best.get(random.nextInt(best.size()));
    }

    private ScoredAttackPos getBestAttack(LivingEntity target) {
        Vec3 targetPos = target.position();
        int attempts = ATTACK_ATTEMPTS;
        ScoredAttackPos bestAttack = null;
        boolean pulling = state == State.PULLING;
        while (attempts > 0) {
            Vec3 attackPos = null;
            int remainingPosAttempts = VALID_ATTACK_POS_ATTEMPTS;
            while (remainingPosAttempts > 0 && (attackPos == null || !canAttackFrom(attackPos, target))) {
                attackPos = targetPos.add(
                        ModUtils.doubleInRing(MIN_ATTACK_DISTANCE, MAX_ATTACK_DISTANCE, random),
                        ModUtils.doubleInRing(MIN_ATTACK_DISTANCE, MAX_ATTACK_DISTANCE, random),
                        ModUtils.doubleInRing(MIN_ATTACK_DISTANCE, MAX_ATTACK_DISTANCE, random));
                remainingPosAttempts--;
            }
            attempts--;
            if (!canAttackFrom(attackPos, target)) {
                continue;
            }
            ScoredAttackPos candidate = getScoredAttackPos(target, attackPos, pulling);
            if (candidate.isGreaterThan(bestAttack)) {
                bestAttack = candidate;
            }
        }
        return bestAttack;
    }

    @Override
    protected double getDefaultGravity() {
        return 0;
    }

    @Override
    protected double getEffectiveGravity() {
        return 0;
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    public void setNoGravity(boolean noGravity) {
    }

    @Override
    protected void applyGravity() {
    }

    private ScoredAttackPos getScoredAttackPos(LivingEntity target, Vec3 attackPos, boolean pulling) {
        Level level = level();
        AABB boundingBox = this.getBoundingBox();
        BlockPos hitPos = ModUtils.clipParabola(
                level,
                target,
                attackPos.add(boundingBox.getXsize() / 2, boundingBox.getYsize() / 2, boundingBox.getZsize() / 2),
                pulling ? PULL_STRENGTH : PUSH_STRENGTH,
                CLIP_MAX_TIME,
                CLIP_STEP_SIZE).getBlockPos();
        return ScoredAttackPos.create(attackPos, hitPos, target, level);
    }

    @Override
    public double getEyeY() {
        return isAngered() ? this.getBoundingBox().getCenter().y : super.getEyeY();
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.ABDUCTOR_HURT.get();
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return ModSounds.ABDUCTOR_DEATH.get();
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return isAngered() ? ModSounds.ABDUCTOR_ATTACKING_IDLE.get() : ModSounds.ABDUCTOR_IDLE.get();
    }

    private void makeChargeSound() {
        SoundHelper.sound(state.getChargeSound()).withDefaultPitch().sourceEntity(this).play();
    }

    public State getState() {
        return getTarget() == null ? State.IDLE : state;
    }

    public void setState(State state) {
        this.state = state;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        tryTeleportToHiddenPos();
        return super.hurtServer(level, source, damage);
    }

    public enum State {
        IDLE,
        ANGERED,
        CHARGING_PULL,
        CHARGING_PUSH,
        PULLING,
        PUSHING;

        public boolean isAngered() {
            return this != IDLE;
        }

        public boolean isAttacking() {
            return this == PULLING || this == PUSHING;
        }

        public SoundEvent getChargeSound() {
            return this == CHARGING_PUSH ? ModSounds.ABDUCTOR_PUSH_CHARGE.get() : ModSounds.ABDUCTOR_PULL_CHARGE.get();
        }

        public SoundEvent getAttackSound() {
            return this == PUSHING ? ModSounds.ABDUCTOR_PUSH.get() : ModSounds.ABDUCTOR_PULL.get();
        }
    }

    public record ScoredAttackPos(Vec3 pos, double score) implements Comparable<ScoredAttackPos> {

        public static ScoredAttackPos create(Vec3 attackPos, BlockPos hitPos, LivingEntity target, Level level) {
            double score = 0;
            double fallDistance =
                    (target.getY() - hitPos.getY()) - target.getAttributeValue(Attributes.SAFE_FALL_DISTANCE);
            BlockState hitState = level.getBlockState(hitPos);
            FluidState hitFluid = level.getFluidState(hitPos);
            BlockPos belowPos = hitPos.below();
            BlockState belowState = level.getBlockState(belowPos);
            FluidState belowFluid = level.getFluidState(belowPos);
            if (fallDistance > 0 && !isFallDampener(hitState, hitFluid) && !isFallDampener(belowState, belowFluid)) {
                score += fallDistance * SCORE_PER_FALLEN_BLOCK;
            }
            if (hitFluid.is(FluidTags.LAVA) || belowFluid.is(FluidTags.LAVA)) {
                score += SCORE_FOR_LAVA;
            }
            if (isHazardous(hitState) || isHazardous(belowState)) {
                score += SCORE_FOR_OTHER_HAZARDS;
            }
            score += level.getEntitiesOfClass(Mob.class,
                    new AABB(hitPos).inflate(HOSTILE_MOB_CHECK_RANGE,
                            HOSTILE_MOB_CHECK_RANGE / 2, HOSTILE_MOB_CHECK_RANGE),
                    e -> e instanceof Enemy).size() * SCORE_PER_HOSTILE_MOB;

            return new ScoredAttackPos(attackPos, score);
        }

        private static boolean isFallDampener(BlockState state, FluidState fluid) {
            return fluid.is(FluidTags.WATER) || state.is(Blocks.HAY_BLOCK) || state.is(BlockTags.BEDS);
        }

        private static boolean isHazardous(BlockState state) {
            Holder<Block> blockHolder = state.typeHolder();
            Block block = blockHolder.value();
            return blockHolder.is(BlockTags.FIRE) || block == Blocks.MAGMA_BLOCK
                    || blockHolder.is(BlockTags.CAMPFIRES) || block == Blocks.COBWEB
                    || block == Blocks.POWDER_SNOW || block == Blocks.POINTED_DRIPSTONE
                    || block == Blocks.CACTUS;
        }

        @Override
        public int compareTo(ScoredAttackPos other) {
            return Double.compare(this.score, other.score);
        }

        public boolean isGreaterThan(ScoredAttackPos other) {
            return other == null || this.compareTo(other) > 0;
        }

    }


}
