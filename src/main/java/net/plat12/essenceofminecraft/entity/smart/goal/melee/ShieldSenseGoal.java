package net.plat12.essenceofminecraft.entity.smart.goal.melee;

import net.minecraft.world.entity.PathfinderMob;
import net.plat12.essenceofminecraft.entity.smart.SmartAi;
import net.plat12.essenceofminecraft.entity.smart.goal.ShieldGoal;

public class ShieldSenseGoal extends ShieldGoal {
    private static final double DISTANCE = 3;

    public ShieldSenseGoal(PathfinderMob mob, SmartAi ai) {
        super(mob, ai);
    }

    @Override
    protected double getStartDistance() {
        return 5;
    }

    @Override
    protected boolean canStart() {
        return this.mob.getSecondsToDisableBlocking() <= 0 && super.canStart();
    }

    @Override
    public void tick() {
        this.lookAt(this.prey);
        if (!this.canSearch()) return;
        if (this.canCircle()) {
            this.circleAroundPrey(DISTANCE);
        } else if (this.mob.closerThan(this.prey, DISTANCE) && this.planAway(this.prey, DISTANCE)) {
            this.startPlannedMove();
        }
    }

    @Override
    public void stop() {
        this.resumeAttack(this.prey);
        super.stop();
    }
}
