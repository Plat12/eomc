package net.plat12.essenceofminecraft.block.blocks.fungi;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SupportType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.PushReaction;

public abstract class AbstractShelfFungusBlock extends Block {

    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

    public AbstractShelfFungusBlock(Properties properties) {
        super(properties.pushReaction(PushReaction.POPPED).strength(0.1f).noOcclusion());
    }

    private static boolean canPlaceShelfFungus(BlockPos supportPos, LevelReader level, BlockState state) {
        Block block = state.getBlock();
        Direction facing = state.getValue(FACING);
        Block clockwiseBlock = level.getBlockState(supportPos.relative(facing.getClockWise())).getBlock();
        Block counterClockwiseBlock = level.getBlockState(supportPos.relative(facing.getCounterClockWise())).getBlock();
        boolean hasClockwise = clockwiseBlock instanceof AbstractShelfFungusBlock
                && clockwiseBlock != block;
        boolean hasCounterClockwise = counterClockwiseBlock instanceof AbstractShelfFungusBlock
                && counterClockwiseBlock != block;
        return !hasClockwise && !hasCounterClockwise;
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction dir, BlockPos pos2, BlockState state2, RandomSource random) {
        Direction facing = state.getValue(FACING);
        if (facing == dir.getOpposite() && !canSurvive(state, level, pos)) {
            return Blocks.AIR.defaultBlockState();
        } else {
            return super.updateShape(state, level, ticks, pos, dir, pos2, state2, random);
        }
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        BlockPos supportPos = pos.relative(facing.getOpposite());
        BlockState supportState = level.getBlockState(supportPos);
        return supportState.isFaceSturdy(level, supportPos, facing, SupportType.RIGID)
                && canPlaceShelfFungus(supportPos, level, state);
    }
}
