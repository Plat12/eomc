package net.plat12.essenceofminecraft.entity.smart.goal.ranged;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.entity.smart.Lerpable;
import net.plat12.essenceofminecraft.entity.smart.SmartAi;
import net.plat12.essenceofminecraft.entity.smart.goal.SmartGoal;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

import static net.plat12.essenceofminecraft.util.ModUtils.secondsToTicks;

public class ClearShotGoal extends SmartGoal {

    private @Nullable LivingEntity prey;
    private boolean climbing;
    private long nextClimb;
    private long endTime;
    private long nextUse;

    public ClearShotGoal(PathfinderMob mob, SmartAi ai) {
        super(mob, ai);
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    protected boolean canStart() {
        LivingEntity target = this.mob.getTarget();
        if (this.getGameTime() < this.nextUse || !this.isValidTarget(target) || this.mob.isOnFire() || !this.ai.behaviour().canBeUsedBy(this.mob)
                || !this.mob.getSensing().hasLineOfSight(target) || !this.canSearch()) return false;
        this.prey = target;
        this.climbing = planClimb();
        return this.climbing || !isLineClear(this.mob.getEyePosition()) && planSidestep();
    }

    private boolean isLineClear(Vec3 from) {
        Vec3 to = this.prey.getEyePosition();
        double margin = 0.3;
        return this.mob.level().getEntitiesOfClass(Mob.class, new AABB(from, to).inflate(margin), other -> other != this.mob && other != this.prey
                && other.isAlive() && other.getBoundingBox().inflate(margin).clip(from, to).isPresent()).isEmpty();
    }

    private boolean isGoodSpot(Vec3 pos) {
        return !this.isHiddenFrom(this.prey, pos) && isLineClear(pos.add(0, this.mob.getEyeHeight(), 0));
    }

    private boolean planClimb() {
        if (this.ai.smartness() < 2 || this.getGameTime() < this.nextClimb) return false;
        this.nextClimb = this.getGameTime() + secondsToTicks(10);
        Vec3 best = null;
        for (int i = 0; i < 16; i++) {
            Vec3 pos = LandRandomPos.getPos(this.mob, 12, SEARCH_HEIGHT);
            if (pos == null || pos.y < this.mob.getY() + 2 || best != null && pos.y <= best.y
                    || this.prey.position().closerThan(pos, 6)
                    || !this.prey.position().closerThan(pos, 14) || !isGoodSpot(pos)) continue;
            best = pos;
        }
        return best != null && this.planMove(best);
    }

    private boolean planSidestep() {
        double angle = this.getAngleAroundTarget(this.prey);
        double step = 15.0 * this.getSideOfTarget(this.prey);
        double distance = this.mob.position().subtract(this.prey.position()).horizontalDistance();
        for (int i = 1; i <= 4; i++) {
            Vec3 pos = getPointAroundTarget(this.prey, angle + step * i, distance);
            if (isGoodSpot(pos) && this.planMove(pos)) return true;
            pos = getPointAroundTarget(this.prey, angle - step * i, distance);
            if (isGoodSpot(pos) && this.planMove(pos)) return true;
        }
        return false;
    }

    @Override
    public boolean canContinueToUse() {
        return this.getGameTime() < this.endTime && this.isValidTarget(this.prey) && !this.mob.isOnFire() && !this.mob.getNavigation().isDone()
                && (this.climbing || !isLineClear(this.mob.getEyePosition()));
    }

    @Override
    public void start() {
        super.start();
        this.startPlannedMove();
        this.endTime = this.getGameTime() + this.getScaledTicks(new Lerpable(2, 4));
    }

    @Override
    public void tick() {
        this.lookAt(this.prey);
    }

    @Override
    public void stop() {
        this.nextUse = this.getGameTime() + secondsToTicks(2);
        this.mob.getNavigation().stop();
        if (this.isValidTarget(this.prey)) {
            startAttacking(this.mob, this.prey);
        }
        this.prey = null;
    }
}
