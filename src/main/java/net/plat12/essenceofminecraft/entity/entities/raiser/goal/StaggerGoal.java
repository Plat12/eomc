package net.plat12.essenceofminecraft.entity.entities.raiser.goal;

import net.minecraft.world.entity.ai.goal.Goal;
import net.plat12.essenceofminecraft.entity.entities.raiser.RaiserEntity;

import java.util.EnumSet;

public class StaggerGoal extends Goal {
    private final RaiserEntity raiser;

    public StaggerGoal(RaiserEntity raiser) {
        this.raiser = raiser;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        return this.raiser.isStaggered();
    }

    @Override
    public boolean isInterruptable() {
        return false;
    }

    @Override
    public void start() {
        raiser.getNavigation().stop();
    }
}
