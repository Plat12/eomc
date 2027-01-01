package net.plat12.essenceofminecraft.entity.smart.goal.melee;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.entity.smart.Lerpable;
import net.plat12.essenceofminecraft.entity.smart.SmartAi;
import net.plat12.essenceofminecraft.entity.smart.goal.SmartGoal;

import java.util.EnumSet;

import static net.plat12.essenceofminecraft.util.ModUtils.secondsToTicks;

public class FlankGoal extends SmartGoal {
    private static final Lerpable ANGLE = new Lerpable(80, 160);

    private int side;
    private boolean switchedSide;
    private boolean blocked;
    private long endTime;
    private long nextUse;

    public FlankGoal(PathfinderMob mob, SmartAi ai) {
        super(mob, ai);
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    protected boolean canStart() {
        LivingEntity target = this.mob.getTarget();
        return this.getGameTime() >= this.nextUse && this.isValidTarget(target) && needsFlanking(target) && this.mob.getSensing().hasLineOfSight(target);
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity target = this.mob.getTarget();
        return !this.blocked && this.getGameTime() < this.endTime && this.isValidTarget(target) && needsFlanking(target);
    }

    private boolean needsFlanking(LivingEntity target) {
        return !this.mob.closerThan(target, 3.5)
                && Math.abs(this.getAngleAroundTarget(target)) < this.scaleWithSmartness(ANGLE);
    }

    @Override
    public void start() {
        super.start();
        this.side = this.getSideOfTarget(this.mob.getTarget());
        this.switchedSide = false;
        this.blocked = false;
        this.endTime = this.getGameTime() + this.getScaledTicks(new Lerpable(6, 12));
        this.mob.setAggressive(true);
    }

    @Override
    public void tick() {
        LivingEntity target = this.mob.getTarget();
        if (target == null) return;
        this.lookAt(target);
        if (!this.canSearch() || moveAroundTarget(target)) return;
        if (this.switchedSide) {
            this.blocked = true;
        } else {
            this.switchedSide = true;
            this.side = -this.side;
        }
    }

    private boolean moveAroundTarget(LivingEntity target) {
        double progress = this.getAngleAroundTarget(target) * this.side;
        double angle = Math.min(progress + 45, this.scaleWithSmartness(ANGLE)) * this.side;
        Vec3 near = getPointAroundTarget(target, angle, 7);
        if (this.ai.smartness() >= 2 && !this.isHiddenFrom(target, near)) {
            Vec3 wide = getPointAroundTarget(target, angle, 11);
            if ((this.isHiddenFrom(target, wide) || isFacing(target, near) && !isFacing(target, wide)) && this.moveTo(wide)) {
                return true;
            }
        }
        return this.moveTo(near);
    }

    @Override
    public void stop() {
        this.nextUse = this.getGameTime() + secondsToTicks(8);
        LivingEntity target = this.mob.getTarget();
        if (this.isValidTarget(target)) {
            this.mob.getNavigation().moveTo(target, NORMAL_SPEED);
        } else {
            this.mob.getNavigation().stop();
        }
    }
}
