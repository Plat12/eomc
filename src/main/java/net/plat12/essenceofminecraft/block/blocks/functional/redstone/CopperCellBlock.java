package net.plat12.essenceofminecraft.block.blocks.functional.redstone;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;

import static net.plat12.essenceofminecraft.util.ModUtils.updateNeighborsBehindOutputs;

public class CopperCellBlock extends Block {

    public static final Property<Direction> FACING = BlockStateProperties.FACING;
    public static final Property<Boolean> POWERED = BlockStateProperties.POWERED;


    public CopperCellBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(POWERED, false));

    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide()) {
            boolean currentState = state.getValue(POWERED);
            level.setBlockAndUpdate(pos, state.setValue(POWERED, !currentState));
            if (currentState) {
                //Unpowering sound
                SoundHelper.sound(ModSounds.COPPER_COMPONENT_OFF).at(pos).withPitch(0.2f, 0.6f).play(level);

            } else {
                //Powering sound
                SoundHelper.sound(ModSounds.COPPER_COMPONENT_ON).at(pos).withPitch(0.6f, 1.0f).play(level);

            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING);
        builder.add(POWERED);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block blockIn, Orientation fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, blockIn, fromPos, isMoving);
        level.scheduleTick(pos, this, 1);


    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        Direction facing = state.getValue(FACING);
        BlockPos backPos = pos.relative(facing.getOpposite());
        BlockPos leftPos, rightPos;
        boolean hasResetSignal;


        if (facing == Direction.UP || facing == Direction.DOWN) {

            leftPos = pos.relative(Direction.EAST);
            rightPos = pos.relative(Direction.WEST);
            hasResetSignal = level.getSignal(leftPos, Direction.EAST) > 0 ||
                    level.getSignal(rightPos, Direction.WEST) > 0;
        } else {
            leftPos = pos.relative(facing.getCounterClockWise());
            rightPos = pos.relative(facing.getClockWise());
            hasResetSignal = level.getSignal(leftPos, facing.getCounterClockWise()) > 0 ||
                    level.getSignal(rightPos, facing.getClockWise()) > 0;
        }


        boolean hasSetSignal = level.getSignal(backPos, facing.getOpposite()) > 0;
        boolean isPowered = state.getValue(POWERED);
        if (hasSetSignal) {
            if (!isPowered) {
                SoundHelper.sound(ModSounds.COPPER_COMPONENT_ON).at(pos).withPitch(0.6f, 1.0f).play(level);
            }
            level.setBlockAndUpdate(pos, state.setValue(POWERED, true));
        } else if (hasResetSignal) {
            if (isPowered) {
                SoundHelper.sound(ModSounds.COPPER_COMPONENT_OFF).at(pos).withPitch(0.2f, 0.6f).play(level);
            }
            level.setBlockAndUpdate(pos, state.setValue(POWERED, false));
        }

    }


    @Override
    public boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return (state.getValue(POWERED) && direction == state.getValue(FACING).getOpposite()) ? 15 : 0;
    }

    public BlockState getStateForPlacement(BlockPlaceContext context) {
        if (context.getPlayer() == null) return this.defaultBlockState();
        boolean isShifting = context.getPlayer().isShiftKeyDown();
        Direction facing = isShifting ? context.getNearestLookingDirection().getOpposite() : context.getNearestLookingDirection();
        return this.defaultBlockState().setValue(FACING, facing);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (!level.isClientSide()) {
            level.scheduleTick(pos, this, 1);
            updateNeighborsBehindOutputs(level, pos, this, state.getValue(FACING));
        }
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        updateNeighborsBehindOutputs(level, pos, this, state.getValue(FACING));
    }

    @Override
    public int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return getSignal(state, level, pos, direction);
    }
}
