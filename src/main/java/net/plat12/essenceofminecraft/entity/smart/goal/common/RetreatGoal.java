package net.plat12.essenceofminecraft.entity.smart.goal.common;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.plat12.essenceofminecraft.data.attachment.attachments.Owner;
import net.plat12.essenceofminecraft.data.gen.tag.ModTags;
import net.plat12.essenceofminecraft.entity.smart.Lerpable;
import net.plat12.essenceofminecraft.entity.smart.SmartAi;
import net.plat12.essenceofminecraft.entity.smart.goal.SmartGoal;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

import static net.plat12.essenceofminecraft.util.ModUtils.secondsToTicks;

public class RetreatGoal extends SmartGoal {
    private static final double ALLY_RADIUS = 24;
    private static final double ALLY_DISTANCE = 3;

    private @Nullable LivingEntity threat;
    private @Nullable PathfinderMob ally;
    private long endTime;
    private long nextUse;

    public RetreatGoal(PathfinderMob mob, SmartAi ai) {
        super(mob, ai);
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    protected boolean canStart() {
        LivingEntity target = this.mob.getTarget();
        if (this.getGameTime() < this.nextUse || this.mob.getHealth() > this.mob.getMaxHealth() * this.scaleWithSmartness(new Lerpable(0.25, 0.4))
                || !this.isValidTarget(target) || Owner.of(this.mob) != null || !this.canSearch()) return false;
        this.threat = target;
        this.ally = findAlly();
        if (this.ally != null && this.planMove(this.ally.position())) return true;
        this.ally = null;
        return planEscape();
    }

    private @Nullable PathfinderMob findAlly() {
        if (this.ai.smartness() < 2) return null;
        return this.findAllies(ALLY_RADIUS, ModTags.Entities.CAN_RETREAT).stream()
                .filter(other -> !other.closerThan(this.mob, ALLY_DISTANCE)
                        && other.distanceToSqr(this.threat) > this.mob.distanceToSqr(this.threat))
                .findFirst().orElse(null);
    }

    private boolean planEscape() {
        return this.planAway(this.threat, 12);
    }

    private boolean hasReachedAlly() {
        return this.ally != null && this.ally.isAlive() && this.mob.closerThan(this.ally, ALLY_DISTANCE);
    }

    @Override
    public boolean canContinueToUse() {
        return this.getGameTime() < this.endTime && this.isValidTarget(this.threat) && !hasReachedAlly();
    }

    @Override
    public void start() {
        super.start();
        this.startPlannedMove();
        this.endTime = this.getGameTime() + this.getScaledTicks(new Lerpable(4, 7));
        this.mob.setAggressive(false);
    }

    @Override
    public void tick() {
        if (!this.canSearch()) return;
        if (this.ally != null && this.ally.isAlive()) {
            if (this.moveTo(this.ally.position())) return;
            this.ally = null;
        }
        if (this.mob.getNavigation().isDone() && planEscape()) {
            this.startPlannedMove();
        }
    }

    @Override
    public void stop() {
        this.nextUse = this.getGameTime() + secondsToTicks(30);
        this.mob.getNavigation().stop();
        if (this.isValidTarget(this.threat)) {
            if (hasReachedAlly() && this.ai.smartness() >= 3) {
                this.findAllies(ALLY_RADIUS, ModTags.Entities.CAN_RETREAT).stream()
                        .filter(other -> other.getTarget() == null && other.canAttack(this.threat))
                        .limit(3)
                        .forEach(other -> startAttacking(other, this.threat));
            }
            startAttacking(this.mob, this.threat);
        }
        this.threat = null;
        this.ally = null;
    }
}
