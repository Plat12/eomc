package net.plat12.essenceofminecraft.mixin.block;

import com.google.common.collect.Lists;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.piston.PistonStructureResolver;
import net.minecraft.world.level.block.state.BlockState;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(PistonStructureResolver.class)
public class PistonStructureResolverMixin {

    @Shadow
    @Final
    private Level level;

    @Shadow
    @Final
    private Direction pushDirection;

    @Shadow
    @Final
    private List<BlockPos> toPush;

    @Inject(method = "resolve", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/piston/PistonStructureResolver;isSticky(Lnet/minecraft/world/level/block/state/BlockState;)Z", ordinal = 0), cancellable = true)
    private void eomc$pushChainedBlocks(CallbackInfoReturnable<Boolean> cir) {
        if (!ModConfig.World.STICKY_CHAINS.getAsBoolean()) return;
        List<BlockPos> toCheck = Lists.newArrayList(this.toPush);

        for (BlockPos blockpos : toCheck) {
            BlockState state = this.level.getBlockState(blockpos);

            if (state.getBlock() instanceof ChainBlock) {
                if (!this.eomc$addChainConnections(blockpos)) {
                    cir.setReturnValue(false);
                    return;
                }
            }
        }
    }

    private boolean eomc$addChainConnections(BlockPos chainPos) {
        BlockState chainState = this.level.getBlockState(chainPos);
        Direction.Axis chainAxis = chainState.getValue(ChainBlock.AXIS);

        for (Direction direction : Direction.values()) {

            if (direction.getAxis() != chainAxis) {
                continue;
            }

            BlockPos neighborPos = chainPos.relative(direction);
            BlockState neighborState = this.level.getBlockState(neighborPos);

            if (!neighborState.isAir()) {
                if (!this.addBlockLine(neighborPos, direction)) {
                    return false;
                }
            }
        }

        return true;
    }

    @Shadow
    private boolean addBlockLine(BlockPos originPos, Direction direction) {
        throw new AssertionError();
    }
}