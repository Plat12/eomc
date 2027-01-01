package net.plat12.essenceofminecraft.entity.smart.goal;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlocksAttacks;
import net.plat12.essenceofminecraft.entity.smart.Lerpable;
import net.plat12.essenceofminecraft.entity.smart.SmartAi;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

import static net.plat12.essenceofminecraft.util.ModUtils.secondsToTicks;

public abstract class ShieldGoal extends SmartGoal {

    protected @Nullable LivingEntity prey;
    private int side;
    private long reactTime;
    private long endTime;
    private long nextUse;

    protected ShieldGoal(PathfinderMob mob, SmartAi ai) {
        super(mob, ai);
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    protected abstract double getStartDistance();

    @Override
    protected boolean canStart() {
        LivingEntity target = this.mob.getTarget();
        if (this.getGameTime() < this.nextUse || !this.isValidTarget(target) || this.mob.hurtTime > 0
                || !this.mob.closerThan(target, getStartDistance()) || !isCovered(target)) return false;
        this.prey = target;
        return true;
    }

    private boolean isCovered(LivingEntity target) {
        ItemStack shield = target.getItemBlockingWith();
        BlocksAttacks blocking = shield == null ? null : shield.get(DataComponents.BLOCKS_ATTACKS);
        if (blocking == null) return false;
        double angle = Math.abs(this.getAngleAroundTarget(target));
        return blocking.damageReductions().stream().anyMatch(reduction -> angle <= reduction.horizontalBlockingAngle());
    }

    @Override
    public boolean canContinueToUse() {
        if (this.getGameTime() >= this.endTime || !this.isValidTarget(this.prey) || this.mob.hurtTime > 0) return false;
        if (this.prey.isBlocking()) {
            this.reactTime = 0;
            return isCovered(this.prey);
        }
        if (this.reactTime == 0) {
            this.reactTime = this.getGameTime() + this.getScaledTicks(new Lerpable(0.75, 0));
        }
        return this.getGameTime() < this.reactTime;
    }

    @Override
    public void start() {
        super.start();
        this.mob.getNavigation().stop();
        this.side = this.getSideOfTarget(this.prey);
        this.reactTime = 0;
        this.endTime = this.getGameTime() + this.getScaledTicks(new Lerpable(3, 5));
    }

    protected boolean canCircle() {
        return this.ai.smartness() >= 2;
    }

    protected void circleAroundPrey(double distance) {
        if (!this.moveTo(getPointAroundTarget(this.prey, this.getAngleAroundTarget(this.prey) + this.side * 60.0, distance))) {
            this.side = -this.side;
        }
    }

    @Override
    public void stop() {
        this.nextUse = this.getGameTime() + secondsToTicks(4);
        this.prey = null;
    }
}
