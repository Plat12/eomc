package net.plat12.essenceofminecraft.entity.smart.goal.melee;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.entity.smart.Lerpable;
import net.plat12.essenceofminecraft.entity.smart.SmartAi;
import net.plat12.essenceofminecraft.entity.smart.goal.SmartGoal;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

import static net.plat12.essenceofminecraft.util.ModUtils.secondsToTicks;

public class CutOffGoal extends SmartGoal {

    private @Nullable LivingEntity prey;
    private Vec3 movement = Vec3.ZERO;
    private Vec3 lastPosition = Vec3.ZERO;
    private long lastFleeing;
    private long endTime;
    private long nextUse;

    public CutOffGoal(PathfinderMob mob, SmartAi ai) {
        super(mob, ai);
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    protected boolean canStart() {
        LivingEntity target = this.mob.getTarget();
        if (this.getGameTime() < this.nextUse || !this.isValidTarget(target) || !isInRange(target) || !isFleeing(target)
                || !this.mob.getSensing().hasLineOfSight(target) || !this.canSearch()) return false;
        this.prey = target;
        this.movement = target.getKnownMovement().horizontal();
        this.lastPosition = this.mob.position();
        return this.planMove(getInterception(0));
    }

    private boolean isInRange(LivingEntity target) {
        return !this.mob.closerThan(target, 3)
                && this.mob.closerThan(target, 24);
    }

    private boolean isFleeing(LivingEntity target) {
        Vec3 targetMovement = target.getKnownMovement().horizontal();
        return targetMovement.length() * secondsToTicks(1) >= 3
                && targetMovement.dot(target.position().subtract(this.mob.position())) > 0;
    }

    private Vec3 getInterception(double ownSpeed) {
        int ticks = this.getScaledTicks(new Lerpable(1, 3));
        if (this.ai.smartness() >= 3 && ownSpeed > 0) {
            for (int i = 1; i <= ticks; i++) {
                Vec3 pos = this.prey.position().add(this.movement.scale(i));
                if (pos.distanceTo(this.mob.position()) <= ownSpeed * i) return pos;
            }
        }
        return this.prey.position().add(this.movement.scale(ticks));
    }

    @Override
    public boolean canContinueToUse() {
        return this.getGameTime() < this.endTime && this.isValidTarget(this.prey) && isInRange(this.prey)
                && this.getGameTime() - this.lastFleeing <= secondsToTicks(0.5);
    }

    @Override
    public void start() {
        super.start();
        this.startPlannedMove();
        this.lastFleeing = this.getGameTime();
        this.endTime = this.getGameTime() + secondsToTicks(8);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        this.lookAt(this.prey);
        double ownSpeed = this.mob.position().subtract(this.lastPosition).horizontalDistance();
        this.lastPosition = this.mob.position();
        if (isFleeing(this.prey)) {
            this.lastFleeing = this.getGameTime();
            this.movement = this.prey.getKnownMovement().horizontal();
        }
        if (this.canSearch() && !this.moveTo(getInterception(ownSpeed))) {
            this.endTime = this.getGameTime();
        }
    }

    @Override
    public void stop() {
        this.nextUse = this.getGameTime() + secondsToTicks(1);
        this.resumeAttack(this.prey);
        this.prey = null;
    }
}
