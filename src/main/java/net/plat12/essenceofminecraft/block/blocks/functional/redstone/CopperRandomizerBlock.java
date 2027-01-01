package net.plat12.essenceofminecraft.block.blocks.functional.redstone;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.redstone.Orientation;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.misc.AutoStringRepresentable;

import java.util.function.Supplier;

import static net.plat12.essenceofminecraft.util.ModUtils.updateNeighborsBehindOutputs;

public class CopperRandomizerBlock extends Block {
    public static final Property<Direction> FACING = BlockStateProperties.FACING;
    public static final EnumProperty<OutputDirection> OUTPUT = EnumProperty.create("output", OutputDirection.class);

    public CopperRandomizerBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(OUTPUT, OutputDirection.NONE));
    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        boolean isVertical = state.getValue(FACING).getAxis().isVertical();
        Direction left = isVertical ? Direction.WEST : state.getValue(FACING).getClockWise();
        Direction right = isVertical ? Direction.EAST : state.getValue(FACING).getCounterClockWise();
        return switch (state.getValue(OUTPUT)) {
            case FRONT -> direction == state.getValue(FACING).getOpposite() ? 15 : 0;
            case LEFT -> direction == left ? 15 : 0;
            case RIGHT -> direction == right ? 15 : 0;
            default -> 0;
        };
    }

    @Override
    public int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return getSignal(state, level, pos, direction);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block blockIn, Orientation orientation, boolean isMoving) {
        level.scheduleTick(pos, this, 1);
        super.neighborChanged(state, level, pos, blockIn, orientation, isMoving);
    }

    private static Direction[] getOutputDirections(BlockState state) {
        Direction facing = state.getValue(FACING);
        return facing.getAxis().isVertical()
                ? new Direction[]{facing, Direction.WEST, Direction.EAST}
                : new Direction[]{facing, facing.getClockWise(), facing.getCounterClockWise()};
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (!level.isClientSide()) {
            level.scheduleTick(pos, this, 1);
            updateNeighborsBehindOutputs(level, pos, this, getOutputDirections(state));
        }
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        updateNeighborsBehindOutputs(level, pos, this, getOutputDirections(state));
    }


    @Override
    public void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, OUTPUT);

    }

    public BlockState getStateForPlacement(BlockPlaceContext context) {
        if (context.getPlayer() == null) return this.defaultBlockState();
        boolean isShifting = context.getPlayer().isShiftKeyDown();
        Direction facing = isShifting ? context.getNearestLookingDirection().getOpposite() : context.getNearestLookingDirection();
        return this.defaultBlockState().setValue(FACING, facing);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        randomOutput(state, level, pos);
    }

    private void randomOutput(BlockState state, ServerLevel level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        Direction opposite = facing.getOpposite();
        boolean hasInput = level.getSignal(pos.relative(opposite), opposite) > 0;
        BlockState newState = state;
        if (hasInput && state.getValue(OUTPUT) == OutputDirection.NONE) {
            newState = newState.setValue(OUTPUT, OutputDirection.fromInt(level.getRandom().nextInt(3)));
        } else if (!hasInput) {
            newState = newState.setValue(OUTPUT, OutputDirection.NONE);
        }
        if (!newState.equals(state)) {
            level.setBlockAndUpdate(pos, newState);
            Supplier<SoundEvent> sound = newState.getValue(OUTPUT)
                    == OutputDirection.NONE ? ModSounds.COPPER_COMPONENT_OFF : ModSounds.COPPER_COMPONENT_ON;
            SoundHelper.sound(sound).at(pos).withPitch(0.6f, 1.0f).play(level);
        }

    }

    public enum OutputDirection implements AutoStringRepresentable {
        FRONT,
        LEFT,
        RIGHT,
        NONE;

        public static OutputDirection fromInt(int value) {
            return switch (value) {
                case 0 -> FRONT;
                case 1 -> LEFT;
                case 2 -> RIGHT;
                default -> throw new IllegalArgumentException("Value must be between 0 and 2.");
            };
        }
    }


}
