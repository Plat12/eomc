package net.plat12.essenceofminecraft.entity.smart.goal.ranged;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.entity.smart.Lerpable;
import net.plat12.essenceofminecraft.entity.smart.SmartAi;
import net.plat12.essenceofminecraft.entity.smart.goal.SmartGoal;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.EnumSet;

import static net.plat12.essenceofminecraft.util.ModUtils.secondsToTicks;

public class KeepDistanceGoal extends SmartGoal {
    private static final Lerpable MIN_DISTANCE = new Lerpable(5, 8);
    private static final Lerpable SAFE_DISTANCE = new Lerpable(10, 14);

    private @Nullable LivingEntity threat;
    private boolean inCover;
    private long coverEnd;
    private long endTime;
    private long nextUse;

    public KeepDistanceGoal(PathfinderMob mob, SmartAi ai) {
        super(mob, ai);
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    protected boolean canStart() {
        LivingEntity target = this.mob.getTarget();
        if (this.getGameTime() < this.nextUse || !this.isValidTarget(target) || this.mob.isOnFire() || !this.ai.behaviour().canBeUsedBy(this.mob)
                || !this.mob.closerThan(target, this.scaleWithSmartness(MIN_DISTANCE))
                || !this.mob.getSensing().hasLineOfSight(target) || !this.canSearch()) return false;
        this.threat = target;
        if (planMoveToCover()) return true;
        double missingDistance = this.scaleWithSmartness(SAFE_DISTANCE) - this.mob.distanceTo(this.threat);
        return missingDistance > 0 && this.planAway(this.threat, missingDistance);
    }

    private boolean planMoveToCover() {
        this.inCover = false;
        if (this.ai.smartness() < 2) return false;
        Vec3 cover = this.findHiddenPosition(this.threat, 16,
                () -> LandRandomPos.getPosAway(this.mob, 10,
                        SEARCH_HEIGHT, this.threat.position()),
                Comparator.comparingDouble(this.mob::distanceToSqr));
        this.inCover = cover != null && this.planMove(cover);
        return this.inCover;
    }

    @Override
    public boolean canContinueToUse() {
        if (this.getGameTime() >= this.endTime || !this.isValidTarget(this.threat) || this.mob.isOnFire()) return false;
        if (this.inCover) return this.coverEnd == 0 || this.getGameTime() < this.coverEnd;
        return this.mob.closerThan(this.threat, this.scaleWithSmartness(SAFE_DISTANCE)) && !this.mob.getNavigation().isDone();
    }

    @Override
    public void start() {
        super.start();
        this.startPlannedMove();
        this.coverEnd = 0;
        this.endTime = this.getGameTime() + secondsToTicks(4);
    }

    @Override
    public void tick() {
        if (!this.mob.getNavigation().isDone()) return;
        this.lookAt(this.threat);
        if (this.inCover && this.coverEnd == 0) {
            this.coverEnd = this.getGameTime() + secondsToTicks(1.5);
            this.endTime = Math.max(this.endTime, this.coverEnd);
        } else if (this.inCover && this.mob.closerThan(this.threat, this.scaleWithSmartness(MIN_DISTANCE))
                && this.mob.getSensing().hasLineOfSight(this.threat)) {
            this.coverEnd = this.getGameTime();
        }
    }

    @Override
    public void stop() {
        this.nextUse = this.getGameTime() + secondsToTicks(3);
        this.mob.getNavigation().stop();
        if (this.mob.getTarget() == null && this.isValidTarget(this.threat)) {
            startAttacking(this.mob, this.threat);
        }
        this.threat = null;
    }
}
