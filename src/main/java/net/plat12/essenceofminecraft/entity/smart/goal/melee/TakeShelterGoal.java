package net.plat12.essenceofminecraft.entity.smart.goal.melee;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.entity.smart.Lerpable;
import net.plat12.essenceofminecraft.entity.smart.SmartAi;
import net.plat12.essenceofminecraft.entity.smart.goal.SmartGoal;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.EnumSet;

import static net.plat12.essenceofminecraft.util.ModUtils.secondsToTicks;

public class TakeShelterGoal extends SmartGoal {

    private @Nullable LivingEntity prey;
    private boolean reachable;
    private long unreachableSince = -1;
    private long nextSwitch;
    private long endTime;
    private long nextUse;

    public TakeShelterGoal(PathfinderMob mob, SmartAi ai) {
        super(mob, ai);
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    protected boolean canStart() {
        LivingEntity target = this.mob.getTarget();
        if (this.getGameTime() < this.nextUse || !this.isValidTarget(target) || !this.mob.closerThan(target, 24)
                || !target.onGround() && !target.onClimbable()) {
            this.unreachableSince = -1;
            return false;
        }
        if (!this.canSearch()) return false;
        if (canReach(target)) {
            this.unreachableSince = -1;
            return false;
        }
        if (this.unreachableSince < 0) {
            this.unreachableSince = this.getGameTime();
        }
        if (this.getGameTime() - this.unreachableSince < secondsToTicks(1.5)
                || !planShelter(target)) return false;
        this.prey = target;
        return true;
    }

    private boolean canReach(LivingEntity target) {
        if (this.mob.isWithinMeleeAttackRange(target)) return true;
        Path path = this.mob.getNavigation().createPath(target, 0);
        return path != null && path.canReach();
    }

    private boolean planShelter(LivingEntity target) {
        Comparator<Vec3> preference = this.ai.smartness() >= 2
                ? Comparator.comparingDouble(pos -> pos.subtract(target.position()).horizontalDistanceSqr())
                : Comparator.comparingDouble(this.mob::distanceToSqr);
        Vec3 shelter = this.findHiddenPosition(target, 16,
                () -> LandRandomPos.getPos(this.mob, 12, SEARCH_HEIGHT),
                preference);
        if (shelter != null && this.planMove(shelter)) return true;
        double missing = 16.0 - this.mob.distanceTo(target);
        return missing > 0 && this.planAway(target, missing);
    }

    @Override
    public boolean canContinueToUse() {
        return !this.reachable && this.getGameTime() < this.endTime && this.isValidTarget(this.prey);
    }

    @Override
    public void start() {
        super.start();
        this.startPlannedMove();
        this.reachable = false;
        this.unreachableSince = -1;
        this.endTime = this.getGameTime() + this.getScaledTicks(new Lerpable(10, 25));
        scheduleSwitch();
    }

    private void scheduleSwitch() {
        this.nextSwitch = this.getGameTime() + secondsToTicks(4);
    }

    @Override
    public void tick() {
        this.lookAt(this.prey);
        if (!this.canSearch()) return;
        this.reachable = canReach(this.prey);
        if (this.reachable || !this.mob.getNavigation().isDone()) return;
        boolean wantsSwitch = this.ai.smartness() >= 3 && this.getGameTime() >= this.nextSwitch;
        if ((wantsSwitch || this.prey.hasLineOfSight(this.mob)) && planShelter(this.prey)) {
            this.startPlannedMove();
            scheduleSwitch();
        }
    }

    @Override
    public void stop() {
        this.nextUse = this.getGameTime() + secondsToTicks(4);
        this.resumeAttack(this.prey);
        this.prey = null;
    }
}
