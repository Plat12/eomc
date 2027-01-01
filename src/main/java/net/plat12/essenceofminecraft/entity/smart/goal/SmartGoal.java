package net.plat12.essenceofminecraft.entity.smart.goal;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.entity.smart.Lerpable;
import net.plat12.essenceofminecraft.entity.smart.SmartAi;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;
import java.util.function.Supplier;

import static net.plat12.essenceofminecraft.util.ModUtils.hasLineOfSight;
import static net.plat12.essenceofminecraft.util.ModUtils.secondsToTicks;

public abstract class SmartGoal extends Goal {
    protected static final double NORMAL_SPEED = 1.0;
    protected static final int SEARCH_HEIGHT = 5;

    protected final PathfinderMob mob;
    protected final SmartAi ai;
    private @Nullable Path plannedPath;
    private long nextSearch;

    protected SmartGoal(PathfinderMob mob, SmartAi ai) {
        this.mob = mob;
        this.ai = ai;
    }

    protected abstract boolean canStart();

    @Override
    public final boolean canUse() {
        return this.ai.behaviour().isEnabled() && !this.mob.isPassenger() && !this.mob.isVehicle()
                && !(this.mob instanceof Creeper creeper && creeper.getSwellDir() > 0)
                && canStart();
    }

    public static boolean isMoving(Mob mob) {
        return SmartAi.of(mob) != null && mob.goalSelector.getAvailableGoals().stream()
                .anyMatch(goal -> goal.isRunning() && goal.getGoal() instanceof SmartGoal
                        && goal.getFlags().contains(Flag.MOVE));
    }

    @Override
    @SuppressWarnings("unchecked")
    public void start() {
        if (this.getFlags().contains(Flag.MOVE) && this.mob.level() instanceof ServerLevel level) {
            ((Brain<PathfinderMob>) this.mob.getBrain()).stopAll(level, this.mob);
        }
    }

    protected static void startAttacking(PathfinderMob attacker, LivingEntity target) {
        attacker.setTarget(target);
        if (attacker.getBrain().checkMemory(MemoryModuleType.ATTACK_TARGET, MemoryStatus.REGISTERED)) {
            attacker.getBrain().setMemory(MemoryModuleType.ATTACK_TARGET, target);
        }
    }

    protected static void sendAllyTo(PathfinderMob ally, Vec3 pos) {
        if (ally.getBrain().checkMemory(MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED)) {
            ally.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(pos, (float) NORMAL_SPEED, 0));
        } else {
            ally.getNavigation().moveTo(pos.x, pos.y, pos.z, NORMAL_SPEED);
        }
    }

    protected long getGameTime() {
        return this.mob.level().getGameTime();
    }

    protected double scaleWithSmartness(Lerpable value) {
        return this.ai.scaleWithSmartness(value);
    }

    protected int getScaledTicks(Lerpable seconds) {
        return secondsToTicks(scaleWithSmartness(seconds));
    }

    protected boolean isValidTarget(@Nullable LivingEntity target) {
        return target != null && target.isAlive() && target.level() == this.mob.level() && this.mob.canAttack(target)
                && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(target);
    }

    protected boolean canSearch() {
        if (getGameTime() < this.nextSearch) return false;
        this.nextSearch = getGameTime() + secondsToTicks(0.5);
        return true;
    }

    protected boolean planMove(Vec3 pos) {
        Path path = this.mob.getNavigation().createPath(BlockPos.containing(pos), 0);
        this.plannedPath = path != null && path.canReach() ? path : null;
        return this.plannedPath != null;
    }

    protected void startPlannedMove() {
        this.mob.getNavigation().moveTo(this.plannedPath, NORMAL_SPEED);
        this.plannedPath = null;
    }

    protected boolean moveTo(Vec3 pos) {
        if (!planMove(pos)) return false;
        startPlannedMove();
        return true;
    }

    protected boolean planAway(LivingEntity threat, double distance) {
        Vec3 pos = LandRandomPos.getPosAway(this.mob, Math.max(1, (int) Math.ceil(distance)),
                SEARCH_HEIGHT, threat.position());
        return pos != null && threat.distanceToSqr(pos) > threat.distanceToSqr(this.mob) && planMove(pos);
    }

    protected void resumeAttack(@Nullable LivingEntity target) {
        if (isValidTarget(target)) {
            startAttacking(this.mob, target);
            this.mob.getNavigation().moveTo(target, NORMAL_SPEED);
        } else {
            this.mob.getNavigation().stop();
        }
    }

    protected double getAngleAroundTarget(LivingEntity target) {
        return getAngleAroundTarget(target, this.mob.position());
    }

    protected static double getAngleAroundTarget(LivingEntity target, Vec3 pos) {
        Vec3 offset = pos.subtract(target.position());
        double yaw = Math.toDegrees(Math.atan2(-offset.x, offset.z));
        return Mth.wrapDegrees(yaw - target.getYHeadRot());
    }

    protected int getSideOfTarget(LivingEntity target) {
        double angle = getAngleAroundTarget(target);
        return angle == 0 ? (this.mob.getRandom().nextBoolean() ? 1 : -1) : (int) Math.signum(angle);
    }

    protected static Vec3 getPointAroundTarget(LivingEntity target, double angle, double distance) {
        return target.position().add(Vec3.directionFromRotation(0, (float) (target.getYHeadRot() + angle)).scale(distance));
    }

    protected void lookAt(LivingEntity target) {
        this.mob.getLookControl().setLookAt(target, this.mob.getMaxHeadYRot(), this.mob.getMaxHeadXRot());
    }

    protected static boolean isFacing(LivingEntity target, Vec3 pos) {
        Vec3 direction = pos.subtract(target.getEyePosition()).normalize();
        double halfView = Math.toRadians(60.0 / 2);
        return target.getViewVector(1.0F).dot(direction) >= Math.cos(halfView);
    }

    protected boolean isWatchedBy(LivingEntity target) {
        return isFacing(target, this.mob.getEyePosition()) && target.hasLineOfSight(this.mob);
    }

    protected boolean isHiddenFrom(LivingEntity target, Vec3 pos) {
        return !hasLineOfSight(this.mob.level(), target, pos.add(0, this.mob.getEyeHeight(), 0));
    }

    protected @Nullable Vec3 findHiddenPosition(LivingEntity target, int attempts, Supplier<@Nullable Vec3> candidates, Comparator<Vec3> preference) {
        Vec3 best = null;
        for (int i = 0; i < attempts; i++) {
            Vec3 candidate = candidates.get();
            if (candidate == null || best != null && preference.compare(candidate, best) >= 0) continue;
            if (isHiddenFrom(target, candidate)) {
                best = candidate;
            }
        }
        return best;
    }

    protected List<PathfinderMob> findAllies(double radius, TagKey<EntityType<?>> tag) {
        return this.mob.level().getEntitiesOfClass(PathfinderMob.class, this.mob.getBoundingBox().inflate(radius),
                        ally -> ally != this.mob && ally instanceof Enemy && ally.isAlive() && ally.is(tag)
                                && ally.closerThan(this.mob, radius))
                .stream().sorted(Comparator.comparingDouble(this.mob::distanceToSqr)).toList();
    }
}
