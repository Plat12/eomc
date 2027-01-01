package net.plat12.essenceofminecraft.mixin.entity;


import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import net.plat12.essenceofminecraft.item.items.tools.ClimbingPickItem;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


@Mixin(GroundPathNavigation.class)
public abstract class GroundPathNavigationMixin extends PathNavigation {

    @Unique
    private @Nullable BlockPos eomc$climbTarget;

    protected GroundPathNavigationMixin(Mob mob, Level level) {
        super(mob, level);
    }


    @Inject(
            method = "createPath(Lnet/minecraft/core/BlockPos;I)Lnet/minecraft/world/level/pathfinder/Path;",
            at = @At("HEAD")
    )
    private void eomc$rememberClimbTarget(BlockPos pos, int reachRange, CallbackInfoReturnable<Path> cir) {
        if (ClimbingPickItem.hasClimbingPicks(this.mob)) {
            this.eomc$climbTarget = pos;
        }
    }

    @Override
    public boolean moveTo(Entity target, double speedModifier) {
        if (!ClimbingPickItem.hasClimbingPicks(this.mob)) {
            this.eomc$climbTarget = null;
            return super.moveTo(target, speedModifier);
        }

        Path newPath = this.createPath(target, 0);
        if (newPath != null) {
            return this.moveTo(newPath, speedModifier);
        } else {
            this.eomc$climbTarget = target.blockPosition();
            this.speedModifier = speedModifier;
            return true;
        }
    }

    @Override
    public void tick() {
        if (!ClimbingPickItem.hasClimbingPicks(this.mob)) {
            this.eomc$climbTarget = null;
            super.tick();
            return;
        }

        if (!this.isDone()) {
            super.tick();
        } else if (this.eomc$climbTarget != null) {
            double reach = Math.max(this.mob.getBbWidth(), 1.0D);

            if (eomc$climbTarget.closerToCenterThan(mob.position(), reach)
                    || (mob.getY() > eomc$climbTarget.getY()
                    && BlockPos.containing(eomc$climbTarget.getX(), mob.getY(), eomc$climbTarget.getZ())
                    .closerToCenterThan(mob.position(), reach))) {
                this.eomc$climbTarget = null;
            } else {
                this.mob.getMoveControl().setWantedPosition(
                        eomc$climbTarget.getX(), eomc$climbTarget.getY(), eomc$climbTarget.getZ(), speedModifier);
            }
        }
    }
}
