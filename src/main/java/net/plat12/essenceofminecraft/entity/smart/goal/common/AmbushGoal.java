package net.plat12.essenceofminecraft.entity.smart.goal.common;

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

import static net.plat12.essenceofminecraft.util.ModUtils.intRound;
import static net.plat12.essenceofminecraft.util.ModUtils.secondsToTicks;

public class AmbushGoal extends SmartGoal {

    private @Nullable LivingEntity prey;
    private Vec3 lastSeen = Vec3.ZERO;
    private boolean attacking;
    private long endTime;
    private long nextUse;

    public AmbushGoal(PathfinderMob mob, SmartAi ai) {
        super(mob, ai);
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    protected boolean canStart() {
        LivingEntity target = this.mob.getTarget();
        if (this.getGameTime() < this.nextUse || !this.isValidTarget(target) || this.mob.closerThan(target, 6) || !this.mob.closerThan(target, 24)
                || this.mob.hurtTime > 0 || !this.canSearch()) return false;
        Vec3 hidingPlace = findHidingPlace(target);
        if (hidingPlace == null || !this.planMove(hidingPlace)) return false;
        this.prey = target;
        this.lastSeen = target.position();
        return true;
    }

    private @Nullable Vec3 findHidingPlace(LivingEntity target) {
        double distance = this.mob.distanceToSqr(target);
        return this.findHiddenPosition(target, 16,
                () -> {
                    Vec3 pos = LandRandomPos.getPos(this.mob, intRound(this.scaleWithSmartness(new Lerpable(8, 14))),
                            SEARCH_HEIGHT);
                    return pos == null || target.distanceToSqr(pos) > distance ? null : pos;
                },
                Comparator.comparingDouble(target::distanceToSqr));
    }

    @Override
    public boolean canContinueToUse() {
        return !this.attacking && this.getGameTime() < this.endTime && this.isValidTarget(this.prey);
    }

    @Override
    public void start() {
        super.start();
        this.attacking = false;
        this.endTime = this.getGameTime() + this.getScaledTicks(new Lerpable(6, 15));
        this.startPlannedMove();
    }

    @Override
    public void tick() {
        this.lookAt(this.prey);
        this.attacking = this.mob.hurtTime > 0
                || this.mob.closerThan(this.prey, 5)
                || this.mob.closerThan(this.prey, 10) && !isFacing(this.prey, this.mob.getEyePosition())
                || this.mob.getNavigation().isDone() && this.isWatchedBy(this.prey);
    }

    @Override
    public void stop() {
        this.nextUse = this.getGameTime() + secondsToTicks(10);
        if (!this.isValidTarget(this.prey)) {
            this.mob.getNavigation().stop();
        } else if (this.attacking) {
            startAttacking(this.mob, this.prey);
            this.mob.getNavigation().moveTo(this.prey, NORMAL_SPEED);
        } else {
            this.moveTo(this.lastSeen);
        }
        this.prey = null;
    }
}
