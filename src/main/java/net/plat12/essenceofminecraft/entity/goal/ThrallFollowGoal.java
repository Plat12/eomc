package net.plat12.essenceofminecraft.entity.goal;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.plat12.essenceofminecraft.data.attachment.attachments.Owner;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class ThrallFollowGoal extends Goal {
    private static final double STOP_DISTANCE = 3;
    private static final int REPATH_INTERVAL = 10;
    private final Mob thrall;
    private final double speedModifier;
    private @Nullable LivingEntity owner;
    private int timeToRecalcPath;
    private float oldWaterCost;

    public ThrallFollowGoal(Mob thrall, double speedModifier) {
        this.thrall = thrall;
        this.speedModifier = speedModifier;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        this.owner = Owner.getOwner(this.thrall);
        return canFollow() && !this.thrall.closerThan(this.owner, 8);
    }

    @Override
    public boolean canContinueToUse() {
        this.owner = Owner.getOwner(this.thrall);
        return canFollow() && !this.thrall.closerThan(this.owner, STOP_DISTANCE);
    }

    private boolean canFollow() {
        return this.owner != null && !this.owner.isSpectator() && !this.thrall.isPassenger() && !this.thrall.mayBeLeashed()
                && this.thrall.getTarget() == null;
    }

    @Override
    public void start() {
        this.timeToRecalcPath = 0;
        this.oldWaterCost = this.thrall.getPathfindingMalus(PathType.WATER);
        this.thrall.setPathfindingMalus(PathType.WATER, 0.0F);
    }

    @Override
    public void stop() {
        this.owner = null;
        this.thrall.getNavigation().stop();
        this.thrall.setPathfindingMalus(PathType.WATER, this.oldWaterCost);
    }

    @Override
    public void tick() {
        if (this.owner == null) {
            return;
        }
        this.thrall.getLookControl().setLookAt(this.owner, 10.0F, this.thrall.getMaxHeadXRot());
        if (--this.timeToRecalcPath > 0) {
            return;
        }
        boolean moving = this.thrall.closerThan(this.owner, 12) ? walkToOwner() : teleportToOwner();
        this.timeToRecalcPath = this.adjustedTickDelay(moving ? REPATH_INTERVAL : REPATH_INTERVAL + 15);
    }

    private boolean walkToOwner() {
        if (this.thrall.getBrain().checkMemory(MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED)) {
            BehaviorUtils.setWalkAndLookTargetMemories(this.thrall, this.owner, (float) this.speedModifier, (int) STOP_DISTANCE - 1);
            return true;
        }
        return this.thrall.getNavigation().moveTo(this.owner, this.speedModifier);
    }

    private boolean teleportToOwner() {
        BlockPos center = this.owner.blockPosition();
        for (int attempt = 0; attempt < 10; attempt++) {
            int x = this.thrall.getRandom().nextIntBetweenInclusive(-3, 3);
            int z = this.thrall.getRandom().nextIntBetweenInclusive(-3, 3);
            if (Math.abs(x) < 2 && Math.abs(z) < 2) {
                continue;
            }
            BlockPos pos = center.offset(x, this.thrall.getRandom().nextIntBetweenInclusive(-1, 1), z);
            if (WalkNodeEvaluator.getPathTypeStatic(this.thrall, pos) == PathType.WALKABLE
                    && !(this.thrall.level().getBlockState(pos.below()).getBlock() instanceof LeavesBlock)
                    && this.thrall.level().noCollision(this.thrall, this.thrall.getBoundingBox().move(pos.subtract(this.thrall.blockPosition())))) {
                this.thrall.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, this.thrall.getYRot(), this.thrall.getXRot());
                this.thrall.getNavigation().stop();
                return true;
            }
        }
        return walkToOwner();
    }

}
