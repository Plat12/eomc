package net.plat12.essenceofminecraft.entity.smart.goal.melee;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.entity.smart.Lerpable;
import net.plat12.essenceofminecraft.entity.smart.SmartAi;
import net.plat12.essenceofminecraft.entity.smart.goal.SmartGoal;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

import static net.plat12.essenceofminecraft.util.ModUtils.secondsToTicks;

public class HazardSenseGoal extends SmartGoal {

    private @Nullable LivingEntity prey;
    private long endTime;
    private long nextUse;

    public HazardSenseGoal(PathfinderMob mob, SmartAi ai) {
        super(mob, ai);
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    protected boolean canStart() {
        LivingEntity target = this.mob.getTarget();
        if (this.getGameTime() < this.nextUse || !this.isValidTarget(target) || !target.onGround() || !this.mob.onGround()
                || !this.mob.closerThan(target, 6) || !this.canSearch()) return false;
        this.prey = target;
        Vec3 direction = this.mob.position().subtract(target.position()).horizontal().normalize();
        boolean canPush = this.ai.smartness() >= 2;
        boolean endangered = hasHazard(this.mob.position(), direction);
        if (canPush && !endangered && hasHazard(target.position(), direction.reverse())) return false;
        return canPush && planPosition(true) || endangered && planPosition(false);
    }

    private boolean planPosition(boolean push) {
        double angle = this.getAngleAroundTarget(this.prey);
        double step = 30.0 * this.getSideOfTarget(this.prey);
        for (int i = 1; i <= 5; i++) {
            if (planPosition(angle + step * i, push) || planPosition(angle - step * i, push)) return true;
        }
        return false;
    }

    private boolean planPosition(double angle, boolean push) {
        Vec3 pos = getPointAroundTarget(this.prey, angle, 2);
        Vec3 direction = pos.subtract(this.prey.position()).normalize();
        return !hasHazard(pos, direction) && (!push || hasHazard(this.prey.position(), direction.reverse())) && this.planMove(pos);
    }

    private boolean hasHazard(Vec3 start, Vec3 direction) {
        int range = (int) Math.round(this.scaleWithSmartness(new Lerpable(2, 4)));
        for (int i = 1; i <= range; i++) {
            BlockPos pos = BlockPos.containing(start.add(direction.scale(i)));
            PathType type = getPathTypeAt(pos);
            if (type == PathType.BLOCKED) return false;
            if (isHarmful(type) || isDangerousDrop(pos)) return true;
        }
        return false;
    }

    private boolean isDangerousDrop(BlockPos pos) {
        for (int i = 0; i < 5; i++) {
            PathType type = getPathTypeAt(pos.below(i));
            if (isHarmful(type)) return true;
            if (type != PathType.OPEN) return false;
        }
        return true;
    }

    private PathType getPathTypeAt(BlockPos pos) {
        return WalkNodeEvaluator.getPathTypeStatic(this.mob, pos);
    }

    private static boolean isHarmful(PathType type) {
        return type == PathType.LAVA || type == PathType.FIRE || type == PathType.DAMAGING;
    }

    @Override
    public boolean canContinueToUse() {
        return this.getGameTime() < this.endTime && this.isValidTarget(this.prey) && !this.mob.getNavigation().isDone();
    }

    @Override
    public void start() {
        super.start();
        this.startPlannedMove();
        this.endTime = this.getGameTime() + secondsToTicks(3);
    }

    @Override
    public void tick() {
        this.lookAt(this.prey);
    }

    @Override
    public void stop() {
        this.nextUse = this.getGameTime() + secondsToTicks(4);
        this.resumeAttack(this.prey);
        this.prey = null;
    }
}
