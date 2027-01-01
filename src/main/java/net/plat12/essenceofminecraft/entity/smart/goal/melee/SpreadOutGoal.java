package net.plat12.essenceofminecraft.entity.smart.goal.melee;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.entity.smart.SmartAi;
import net.plat12.essenceofminecraft.entity.smart.goal.SmartGoal;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

import static net.plat12.essenceofminecraft.util.ModUtils.secondsToTicks;

public class SpreadOutGoal extends SmartGoal {
    private static final double ATTACK_DISTANCE = 4;
    private static final double MAX_DISTANCE = 16;
    private static final double CROWD_DISTANCE = 2.5;
    private static final double CREEPER_DISTANCE = 6;

    private @Nullable LivingEntity prey;
    private boolean avoidingCreeper;
    private long endTime;
    private long nextUse;

    public SpreadOutGoal(PathfinderMob mob, SmartAi ai) {
        super(mob, ai);
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    protected boolean canStart() {
        LivingEntity target = this.mob.getTarget();
        if (!this.isValidTarget(target) || !this.canSearch()) return false;
        this.prey = target;
        this.avoidingCreeper = planCreeperEscape();
        if (this.avoidingCreeper) return true;
        return this.getGameTime() >= this.nextUse && this.mob.hurtTime == 0 && isApproaching() && planApproach();
    }

    private boolean isApproaching() {
        return !this.mob.closerThan(this.prey, ATTACK_DISTANCE) && this.mob.closerThan(this.prey, MAX_DISTANCE);
    }

    private boolean planCreeperEscape() {
        if (this.ai.smartness() < 3) return false;
        return this.mob.level().getEntitiesOfClass(Creeper.class, this.mob.getBoundingBox().inflate(CREEPER_DISTANCE),
                        creeper -> creeper != this.mob && creeper.isAlive() && creeper.closerThan(this.mob, CREEPER_DISTANCE)
                                && (creeper.isIgnited() || creeper.getSwellDir() > 0))
                .stream().min(Comparator.comparingDouble(this.mob::distanceToSqr))
                .filter(creeper -> this.planAway(creeper, CREEPER_DISTANCE)).isPresent();
    }

    private boolean planApproach() {
        List<Mob> others = this.mob.level().getEntitiesOfClass(Mob.class, this.prey.getBoundingBox().inflate(MAX_DISTANCE),
                other -> other != this.mob && other.isAlive() && other.getTarget() == this.prey);
        boolean picksSide = this.ai.smartness() >= 2;
        double angle = this.getAngleAroundTarget(this.prey);
        double separation = getSeparation(angle, others);
        boolean crowded = others.stream().anyMatch(other -> other.closerThan(this.mob, CROWD_DISTANCE));
        if (!crowded && !(picksSide && separation < 45)) return false;

        double distance = Math.max(ATTACK_DISTANCE, this.mob.distanceTo(this.prey) * 0.6);
        double step = 30.0 * this.getSideOfTarget(this.prey);
        Vec3 best = null;
        double bestSeparation = picksSide ? separation : 0;
        for (int i = 1; i <= 5; i++) {
            for (double candidate : new double[]{angle + step * i, angle - step * i}) {
                Vec3 pos = getPointAroundTarget(this.prey, candidate, distance);
                if (others.stream().anyMatch(other -> other.position().closerThan(pos, CROWD_DISTANCE))) continue;
                if (!picksSide) {
                    if (this.planMove(pos)) return true;
                    continue;
                }
                double candidateSeparation = getSeparation(candidate, others);
                if (candidateSeparation > bestSeparation) {
                    best = pos;
                    bestSeparation = candidateSeparation;
                }
            }
        }
        return best != null && this.planMove(best);
    }

    private double getSeparation(double angle, List<Mob> others) {
        return others.stream()
                .mapToDouble(other -> Math.abs(Mth.wrapDegrees(getAngleAroundTarget(this.prey, other.position()) - angle)))
                .min().orElse(Double.MAX_VALUE);
    }

    @Override
    public boolean canContinueToUse() {
        return this.getGameTime() < this.endTime && this.isValidTarget(this.prey) && !this.mob.getNavigation().isDone()
                && (this.avoidingCreeper || this.mob.hurtTime == 0 && isApproaching());
    }

    @Override
    public void start() {
        super.start();
        this.startPlannedMove();
        this.endTime = this.getGameTime() + secondsToTicks(4);
    }

    @Override
    public void tick() {
        this.lookAt(this.prey);
    }

    @Override
    public void stop() {
        if (!this.avoidingCreeper) {
            this.nextUse = this.getGameTime() + secondsToTicks(4);
        }
        this.resumeAttack(this.prey);
        this.prey = null;
    }
}
