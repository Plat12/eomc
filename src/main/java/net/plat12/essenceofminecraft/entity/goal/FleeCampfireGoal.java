package net.plat12.essenceofminecraft.entity.goal;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class FleeCampfireGoal extends Goal {
    private final PathfinderMob mob;
    private Vec3 firePos;
    private long scaredUntil;
    private long nextSearch;

    public FleeCampfireGoal(PathfinderMob mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    public static void scare(PathfinderMob mob, Vec3 firePos) {
        FleeCampfireGoal fleeGoal = mob.goalSelector.getAvailableGoals().stream()
                .map(WrappedGoal::getGoal)
                .filter(FleeCampfireGoal.class::isInstance)
                .map(FleeCampfireGoal.class::cast)
                .findFirst().orElse(null);
        if (fleeGoal == null) {
            fleeGoal = new FleeCampfireGoal(mob);
            mob.goalSelector.addGoal(0, fleeGoal);
        }
        fleeGoal.firePos = firePos;
        fleeGoal.scaredUntil = mob.level().getGameTime() + 20;
    }

    public static boolean isFleeing(Mob mob) {
        return mob.goalSelector.getAvailableGoals().stream()
                .anyMatch(goal -> goal.isRunning() && goal.getGoal() instanceof FleeCampfireGoal);
    }

    @Override
    public boolean canUse() {
        return this.mob.level().getGameTime() < this.scaredUntil;
    }

    @Override
    public boolean canContinueToUse() {
        return this.canUse() || !this.mob.getNavigation().isDone();
    }

    @Override
    public void start() {
        this.mob.getNavigation().stop();
        this.nextSearch = 0;
    }

    @Override
    public void tick() {
        long gameTime = this.mob.level().getGameTime();
        if (!this.mob.getNavigation().isDone() || gameTime < this.nextSearch) return;
        this.nextSearch = gameTime + 10;
        Vec3 fleePos = DefaultRandomPos.getPosAway(this.mob, 16, 7, this.firePos);
        if (fleePos != null) {
            this.mob.getNavigation().moveTo(fleePos.x, fleePos.y, fleePos.z, 1.5);
        }
    }

    @Override
    public void stop() {
        this.mob.getNavigation().stop();
    }
}
