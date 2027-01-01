package net.plat12.essenceofminecraft.mixin.entity;


import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import net.minecraft.world.level.pathfinder.SwimNodeEvaluator;
import net.plat12.essenceofminecraft.data.gen.tag.ModTags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SwimNodeEvaluator.class)
public abstract class SwimNodeEvaluatorMixin extends NodeEvaluator {

    @Inject(method = "getPathTypeOfMob", at = @At("RETURN"), cancellable = true)
    private void eomc$blockSaltForMob(PathfindingContext context, int x, int y, int z, Mob mob, CallbackInfoReturnable<PathType> cir) {
        PathType currentResult = cir.getReturnValue();
        if (currentResult != PathType.BLOCKED && mob.is(ModTags.Entities.SALT_REPELLED)) {
            if (eomc$isRepellentPosition(context, x, y, z)) {
                cir.setReturnValue(PathType.BLOCKED);
            }
        }
    }

    @Inject(method = "getPathType(Lnet/minecraft/world/level/pathfinder/PathfindingContext;III)Lnet/minecraft/world/level/pathfinder/PathType;",
            at = @At("RETURN"), cancellable = true)
    private void eomc$blockSalt(PathfindingContext context, int x, int y, int z, CallbackInfoReturnable<PathType> cir) {
        if (this.mob.is(ModTags.Entities.SALT_REPELLED)
                && eomc$isRepellentPosition(context, x, y, z)) {
            cir.setReturnValue(PathType.BLOCKED);
        }
    }

    private boolean eomc$isRepellentPosition(PathfindingContext context, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        if (context.level().getBlockState(pos).is(ModTags.Blocks.SALTY_BLOCKS)) {
            return true;
        }
        BlockPos belowPos = pos.below();
        return context.level().getBlockState(belowPos).is(ModTags.Blocks.SALTY_BLOCKS);
    }
}
