package net.plat12.essenceofminecraft.mixin.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DoublePlantBlock.class)
public class DoublePlantBlockMixin {

    @Inject(
            method = "updateShape",
            at = @At("HEAD"),
            cancellable = true
    )
    private void eomc$shrinkToShortPlant(BlockState state, LevelReader level, ScheduledTickAccess tickAccess,
                               BlockPos pos, Direction direction, BlockPos neighborPos,
                               BlockState neighborState, RandomSource random,
                               CallbackInfoReturnable<BlockState> cir) {

        Block block = state.getBlock();

        boolean isTallGrass = block == Blocks.TALL_GRASS;
        boolean isTallFern = block == Blocks.LARGE_FERN;

        if ((isTallGrass || isTallFern) && direction.getAxis() == Axis.Y) {
            DoubleBlockHalf half = state.getValue(DoublePlantBlock.HALF);

            if (half == DoubleBlockHalf.LOWER && direction == Direction.UP) {

                if (!neighborState.is(block)
                        || neighborState.getValue(DoublePlantBlock.HALF) != DoubleBlockHalf.UPPER) {
                    if (isTallGrass) {
                        cir.setReturnValue(Blocks.SHORT_GRASS.defaultBlockState());
                    } else {
                        cir.setReturnValue(Blocks.FERN.defaultBlockState());
                    }
                }
            }
        }
    }
}
