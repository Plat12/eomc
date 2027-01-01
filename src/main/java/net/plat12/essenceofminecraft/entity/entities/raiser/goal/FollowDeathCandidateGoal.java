package net.plat12.essenceofminecraft.entity.entities.raiser.goal;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.entity.entities.raiser.RaiserEntity;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static net.plat12.essenceofminecraft.entity.entities.raiser.RaiserEntity.isDeathCandidate;

public class FollowDeathCandidateGoal extends Goal {
    private static final int SCAN_INTERVAL = 20;
    private static final int MAX_STUCK_TICKS = 100;
    private static final int MAX_NO_LOS_TICKS = 60;
    private final RaiserEntity raiser;
    private final double speedModifier;
    private final PathNavigation navigation;
    private final float stopDistance;
    private final float areaSize;
    @Nullable
    private Mob followingMob;
    private Vec3 pathedTargetPos = Vec3.ZERO;
    private long nextScanTime;
    private int timeToRecalcPath;
    private float oldWaterCost;
    private int stuckTicks;
    private int noLineOfSightTicks;

    public FollowDeathCandidateGoal(RaiserEntity raiser, double speedModifier, float stopDistance, float areaSize) {
        this.raiser = raiser;
        this.speedModifier = speedModifier;
        this.navigation = raiser.getNavigation();
        this.stopDistance = stopDistance;
        this.areaSize = areaSize;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        if (!(raiser.getNavigation() instanceof GroundPathNavigation)
                && !(raiser.getNavigation() instanceof FlyingPathNavigation)) {
            throw new IllegalArgumentException("Unsupported mob type");
        }
    }

    @Override
    public boolean canUse() {
        long time = this.raiser.level().getGameTime();
        if (time < this.nextScanTime) {
            return false;
        }
        this.nextScanTime = time + SCAN_INTERVAL + this.raiser.getRandom().nextInt(SCAN_INTERVAL / 2);

        List<Mob> candidates = this.raiser.level().getEntitiesOfClass(
                Mob.class,
                raiser.getBoundingBox().inflate(areaSize),
                mob -> isValidFollowCandidate(mob) && !mob.isInvisible() && isInArea(mob)
        );
        if (candidates.isEmpty()) {
            return false;
        }

        Set<Mob> alreadyFollowed = getMobsFollowedByOthers();
        candidates.sort(Comparator.comparingDouble(this.raiser::distanceToSqr));
        for (Mob candidate : candidates) {
            if (!alreadyFollowed.contains(candidate) && hasLineOfSight(candidate)) {
                this.followingMob = candidate;
                return true;
            }
        }

        return false;
    }

    private boolean hasLineOfSight(LivingEntity target) {
        return raiser.getSensing().hasLineOfSight(target);
    }

    private boolean isInArea(LivingEntity target) {
        return this.raiser.distanceToSqr(target) <= this.areaSize * this.areaSize;
    }

    private Set<Mob> getMobsFollowedByOthers() {
        return this.raiser.level().getEntitiesOfClass(
                        RaiserEntity.class,
                        this.raiser.getBoundingBox().inflate(this.areaSize * 2),
                        other -> other != this.raiser && other.getFollowedCandidate() != null
                ).stream()
                .map(RaiserEntity::getFollowedCandidate)
                .collect(Collectors.toSet());
    }

    @Override
    public boolean canContinueToUse() {
        if (this.followingMob == null || !this.followingMob.isAlive()) {
            return false;
        }

        if (!isValidFollowCandidate(followingMob) || this.followingMob.isInvisible()) {
            return false;
        }

        if (stuckTicks > MAX_STUCK_TICKS) {
            return false;
        }

        if (noLineOfSightTicks > MAX_NO_LOS_TICKS) {
            return false;
        }

        return isInArea(this.followingMob);
    }

    @Override
    public void start() {
        this.raiser.setFollowedCandidate(this.followingMob);
        this.timeToRecalcPath = 0;
        this.stuckTicks = 0;
        this.noLineOfSightTicks = 0;
        this.oldWaterCost = this.raiser.getPathfindingMalus(PathType.WATER);
        this.raiser.setPathfindingMalus(PathType.WATER, 0.0F);
    }

    @Override
    public void stop() {
        if (this.stuckTicks > MAX_STUCK_TICKS) {
            this.nextScanTime = this.raiser.level().getGameTime() + 200;
        }
        this.followingMob = null;
        this.raiser.setFollowedCandidate(null);
        this.navigation.stop();
        this.stuckTicks = 0;
        this.noLineOfSightTicks = 0;
        this.raiser.setPathfindingMalus(PathType.WATER, this.oldWaterCost);
    }

    @Override
    public void tick() {
        if (this.followingMob == null) {
            return;
        }

        if (hasLineOfSight(this.followingMob)) {
            noLineOfSightTicks = 0;
        } else {
            noLineOfSightTicks++;
        }

        double distanceSqr = this.raiser.distanceToSqr(this.followingMob);
        boolean isClose = distanceSqr <= this.stopDistance * this.stopDistance;

        Path path = this.navigation.getPath();
        if (isClose || (!this.navigation.isDone() && path != null && path.canReach())) {
            this.stuckTicks = 0;
        } else if (this.navigation.isDone()) {
            stuckTicks++;
        }

        if (this.raiser.isLeashed()) {
            return;
        }

        this.raiser.getLookControl().setLookAt(this.followingMob, 10.0F, this.raiser.getMaxHeadXRot());
        if (--this.timeToRecalcPath > 0) {
            return;
        }

        if (isClose) {
            this.timeToRecalcPath = this.adjustedTickDelay(10);
            keepDistance(distanceSqr);
        } else if (this.navigation.isDone()
                || this.followingMob.distanceToSqr(this.pathedTargetPos) >= 1.0
                || this.raiser.getRandom().nextFloat() < 0.05F) {
            recalculatePath(distanceSqr);
        }
    }

    private void recalculatePath(double distanceSqr) {
        this.pathedTargetPos = this.followingMob.position();
        int delay = 10;
        if (distanceSqr > 1024.0) {
            delay += 10;
        } else if (distanceSqr > 256.0) {
            delay += 5;
        }
        if (!this.navigation.moveTo(this.followingMob, this.speedModifier)) {
            delay += 15;
        }
        this.timeToRecalcPath = this.adjustedTickDelay(delay);
    }

    private void keepDistance(double distanceSqr) {
        this.navigation.stop();
        LookControl lookcontrol = this.followingMob.getLookControl();
        if (distanceSqr <= this.stopDistance
                || this.raiser.position().equals(lookcontrol.getWantedPosition())) {
            double d4 = this.followingMob.getX() - this.raiser.getX();
            double d5 = this.followingMob.getZ() - this.raiser.getZ();
            this.navigation.moveTo(
                    this.raiser.getX() - d4, this.raiser.getY(),
                    this.raiser.getZ() - d5, this.speedModifier);
        }
    }

    private boolean isValidFollowCandidate(LivingEntity entity) {
        return isDeathCandidate(entity) && !raiser.isThrall(entity);
    }
}