package net.plat12.essenceofminecraft.entity.smart.goal.melee;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.plat12.essenceofminecraft.entity.smart.Lerpable;
import net.plat12.essenceofminecraft.entity.smart.SmartAi;
import net.plat12.essenceofminecraft.entity.smart.goal.SmartGoal;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

import static net.plat12.essenceofminecraft.util.ModUtils.secondsToTicks;

public class OpportunistGoal extends SmartGoal {
    private static final double DISTANCE = 5;

    private @Nullable LivingEntity victim;
    private int side;
    private long endTime;
    private long nextUse;

    public OpportunistGoal(PathfinderMob mob, SmartAi ai) {
        super(mob, ai);
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    protected boolean canStart() {
        LivingEntity target = this.mob.getTarget();
        if (this.getGameTime() < this.nextUse || !this.isValidTarget(target) || !shouldWait(target)
                || !this.mob.closerThan(target, DISTANCE)
                || !this.mob.getSensing().hasLineOfSight(target)) return false;
        this.victim = target;
        return true;
    }

    private boolean shouldWait(LivingEntity target) {
        return this.mob.hurtTime == 0 && !this.mob.closerThan(target, 3) && !isVulnerable(target);
    }

    private boolean isVulnerable(LivingEntity target) {
        if (this.ai.smartness() >= 3 && !isFacing(target, this.mob.getEyePosition())) return true;
        if (!target.isUsingItem()) return false;
        return switch (target.getUseItem().getUseAnimation()) {
            case EAT, DRINK -> true;
            case BOW, CROSSBOW, TRIDENT, SPEAR -> this.ai.smartness() >= 2;
            default -> false;
        };
    }

    @Override
    public boolean canContinueToUse() {
        return this.getGameTime() < this.endTime && this.isValidTarget(this.victim) && shouldWait(this.victim);
    }

    @Override
    public void start() {
        super.start();
        this.mob.getNavigation().stop();
        this.side = this.getSideOfTarget(this.victim);
        this.endTime = this.getGameTime() + this.getScaledTicks(new Lerpable(2, 3.5));
    }

    @Override
    public void tick() {
        this.lookAt(this.victim);
        if (this.canSearch() && !this.moveTo(getPointAroundTarget(this.victim, this.getAngleAroundTarget(this.victim) + this.side * 40.0,
                DISTANCE))) {
            this.side = -this.side;
        }
    }

    @Override
    public void stop() {
        this.nextUse = this.getGameTime() + secondsToTicks(8);
        this.resumeAttack(this.victim);
        this.victim = null;
    }
}
