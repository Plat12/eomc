package net.plat12.essenceofminecraft.mixin.entity;


import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.pathfinder.*;
import net.plat12.essenceofminecraft.data.gen.tag.ModTags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WalkNodeEvaluator.class)
public abstract class WalkNodeEvaluatorMixin extends NodeEvaluator {


    @Inject(method = "getPathTypeOfMob", at = @At("RETURN"), cancellable = true)
    private void eomc$blockSaltForMob(PathfindingContext context, int x, int y, int z, Mob mob, CallbackInfoReturnable<PathType> cir) {
        if (mob.is(ModTags.Entities.SALT_REPELLED)) {
            BlockPos pos = new BlockPos(x, y, z);

            if (context.level().getBlockState(pos).is(ModTags.Blocks.SALTY_BLOCKS)) {
                cir.setReturnValue(PathType.BLOCKED);
                return;
            }

            BlockPos belowPos = pos.below();
            if (context.level().getBlockState(belowPos).is(ModTags.Blocks.SALTY_BLOCKS)) {
                cir.setReturnValue(PathType.BLOCKED);
            }
        }
    }

    @Inject(method = "getPathType(Lnet/minecraft/world/level/pathfinder/PathfindingContext;III)Lnet/minecraft/world/level/pathfinder/PathType;",
            at = @At("RETURN"), cancellable = true)
    private void eomc$blockSalt(PathfindingContext context, int x, int y, int z, CallbackInfoReturnable<PathType> cir) {
        if (this.mob != null && this.mob.is(ModTags.Entities.SALT_REPELLED)) {
            BlockPos pos = new BlockPos(x, y, z);

            if (context.level().getBlockState(pos).is(ModTags.Blocks.SALTY_BLOCKS)) {
                cir.setReturnValue(PathType.BLOCKED);
                return;
            }

            BlockPos belowPos = pos.below();
            if (context.level().getBlockState(belowPos).is(ModTags.Blocks.SALTY_BLOCKS)) {
                cir.setReturnValue(PathType.BLOCKED);
            }
        }
    }

    @Inject(method = "getNeighbors", at = @At("RETURN"), cancellable = true)
    private void eomc$removeSaltNeighbors(Node[] outputArray, Node node, CallbackInfoReturnable<Integer> cir) {
        if (this.mob != null && this.mob.is(ModTags.Entities.SALT_REPELLED)) {
            int validNodes = cir.getReturnValue();
            int writeIndex = 0;

            for (int readIndex = 0; readIndex < validNodes; readIndex++) {
                Node neighborNode = outputArray[readIndex];
                boolean shouldBlock = false;

                if (neighborNode != null) {
                    BlockPos nodePos = new BlockPos(neighborNode.x, neighborNode.y, neighborNode.z);

                    if (this.currentContext.level().getBlockState(nodePos).is(ModTags.Blocks.SALTY_BLOCKS)) {
                        shouldBlock = true;
                    }

                    BlockPos belowPos = nodePos.below();
                    if (this.currentContext.level().getBlockState(belowPos).is(ModTags.Blocks.SALTY_BLOCKS)) {
                        shouldBlock = true;
                    }
                }

                if (!shouldBlock) {
                    if (writeIndex != readIndex) {
                        outputArray[writeIndex] = outputArray[readIndex];
                    }
                    writeIndex++;
                } else {
                    outputArray[readIndex] = null;
                }
            }

            for (int i = writeIndex; i < validNodes; i++) {
                outputArray[i] = null;
            }

            cir.setReturnValue(writeIndex);
        }
    }
}
