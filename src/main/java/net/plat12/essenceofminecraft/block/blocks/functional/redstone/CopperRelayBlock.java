package net.plat12.essenceofminecraft.block.blocks.functional.redstone;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SupportType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;

import java.util.HashSet;
import java.util.Set;

import static net.plat12.essenceofminecraft.util.ModUtils.updateNeighborsBehindOutputs;

public class CopperRelayBlock extends Block {

    public static final BooleanProperty STRAIGHT = BooleanProperty.create("straight");
    public static final BooleanProperty LEFT_POWER = BooleanProperty.create("left_power");
    public static final BooleanProperty RIGHT_POWER = BooleanProperty.create("right_power");
    public static final BooleanProperty CENTER_POWER = BooleanProperty.create("center_power");
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    protected static final VoxelShape SHAPE = Block.box(0.0F, 0.0F, 0.0F, 16.0F, 2.0F, 16.0F);
    private static final ThreadLocal<Set<BlockPos>> PROCESSING_BLOCKS = ThreadLocal.withInitial(HashSet::new);

    public CopperRelayBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(STRAIGHT, false)
                .setValue(LEFT_POWER, false).setValue(RIGHT_POWER, false).setValue(CENTER_POWER, false)
                .setValue(FACING, Direction.NORTH));
    }

    public static int getLightLevel(BlockState state) {
        return (state.getValue(LEFT_POWER) ? 5 : 0) +
                (state.getValue(RIGHT_POWER) ? 5 : 0) +
                (state.getValue(CENTER_POWER) ? 5 : 0);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STRAIGHT, LEFT_POWER, RIGHT_POWER, CENTER_POWER, FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos blockpos = pos.below();
        return canSurviveOn(level, blockpos, level.getBlockState(blockpos));
    }

    public boolean canSurviveOn(LevelReader level, BlockPos pos, BlockState state) {
        return state.isFaceSturdy(level, pos, Direction.UP, SupportType.RIGID);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block blockIn, Orientation fromPos, boolean isMoving) {
        if (!level.isClientSide()) {
            updateCableMode(state, level, pos);
            level.scheduleTick(pos, this, 1);
        }
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (!level.isClientSide()) {
            updateCableMode(state, level, pos);
            level.scheduleTick(pos, this, 1);
            updateNeighborsBehindOutputs(level, pos, this, state.getValue(FACING).getOpposite(), state.getValue(FACING).getClockWise(), state.getValue(FACING).getCounterClockWise());
        }
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        updateNeighborsBehindOutputs(level, pos, this, state.getValue(FACING).getOpposite(), state.getValue(FACING).getClockWise(), state.getValue(FACING).getCounterClockWise());
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        Set<BlockPos> processingBlocks = PROCESSING_BLOCKS.get();
        if (processingBlocks.contains(pos)) return;

        try {
            processingBlocks.add(pos);
            updatePowerState(level, pos);
        } finally {
            processingBlocks.remove(pos);
        }
    }

    private void updateCableMode(BlockState state, Level level, BlockPos pos) {
        Direction currentFacing = state.getValue(FACING);
        Direction newFacing = currentFacing;
        boolean shouldBeStraight = false;

        BlockPos backPos = pos.relative(currentFacing.getOpposite());
        BlockState backState = level.getBlockState(backPos);

        boolean hasBackConnection = false;

        if (backState.is(this)) {
            Direction backFacing = backState.getValue(FACING);

            if (backFacing == currentFacing) {
                hasBackConnection = true;
            } else if (backFacing == currentFacing.getOpposite()) {
                newFacing = backFacing.getOpposite();
                hasBackConnection = true;
            }
        }

        if (hasBackConnection) {
            BlockPos frontPos = pos.relative(newFacing);
            BlockState frontState = level.getBlockState(frontPos);

            shouldBeStraight = true;

            if (frontState.is(this)) {
                Direction frontFacing = frontState.getValue(FACING);
                shouldBeStraight = (frontFacing == newFacing || frontFacing == newFacing.getOpposite());
            }
        }

        boolean isFacingChanged = (newFacing != currentFacing);
        boolean isStraightChanged = (shouldBeStraight != state.getValue(STRAIGHT));

        if (isFacingChanged || isStraightChanged) {
            BlockState newState = state.setValue(FACING, newFacing)
                    .setValue(STRAIGHT, shouldBeStraight);

            if (isStraightChanged) {
                newState = newState.setValue(LEFT_POWER, false)
                        .setValue(RIGHT_POWER, false)
                        .setValue(CENTER_POWER, false);
            }

            level.setBlockAndUpdate(pos, newState);
            scheduleUpdateForNeighbors(level, pos);
        }
    }

    private void updatePowerState(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        boolean isStraight = state.getValue(STRAIGHT);
        Direction facing = state.getValue(FACING);

        boolean centerPower = false;
        boolean leftPower = false;
        boolean rightPower = false;

        if (isStraight) {
            BlockPos backPos = pos.relative(facing.getOpposite());
            BlockState backState = level.getBlockState(backPos);

            if (backState.is(this)) {
                if (backState.getValue(FACING) == facing) {
                    centerPower = backState.getValue(CENTER_POWER);
                    leftPower = backState.getValue(LEFT_POWER);
                    rightPower = backState.getValue(RIGHT_POWER);
                }
            }
        } else {
            BlockPos frontPos = pos.relative(facing);
            BlockState frontState = level.getBlockState(frontPos);

            if (frontState.is(this)) {
                Direction frontFacing = frontState.getValue(FACING);

                if (frontFacing == facing.getOpposite()) {
                    centerPower = frontState.getValue(CENTER_POWER);
                    leftPower = frontState.getValue(RIGHT_POWER);
                    rightPower = frontState.getValue(LEFT_POWER);
                } else if (frontFacing == facing) {
                    Direction left = facing.getCounterClockWise();
                    Direction right = facing.getClockWise();
                    Direction back = facing.getOpposite();

                    centerPower = level.getSignal(pos.relative(back), back) > 0;
                    leftPower = level.getSignal(pos.relative(left), left) > 0;
                    rightPower = level.getSignal(pos.relative(right), right) > 0;
                }
            } else {
                Direction left = facing.getCounterClockWise();
                Direction right = facing.getClockWise();
                Direction back = facing.getOpposite();

                centerPower = level.getSignal(pos.relative(back), back) > 0;
                leftPower = level.getSignal(pos.relative(left), left) > 0;
                rightPower = level.getSignal(pos.relative(right), right) > 0;
            }
        }

        BlockState newState = state.setValue(CENTER_POWER, centerPower)
                .setValue(LEFT_POWER, leftPower)
                .setValue(RIGHT_POWER, rightPower);

        if (!newState.equals(state)) {
            updateStateWithSound(state, newState, level, pos);
            scheduleUpdateForNeighbors(level, pos);
        }
    }

    private void updateStateWithSound(BlockState oldState, BlockState newState, ServerLevel level, BlockPos pos) {
        level.setBlockAndUpdate(pos, newState);

        int oldPower = getLightLevel(oldState);
        int newPower = getLightLevel(newState);

        if (newPower > oldPower) {
            SoundHelper.sound(ModSounds.COPPER_COMPONENT_ON).at(pos).withVolume(0.5f).withPitch(0.6f, 1.0f)
                    .play(level);
        } else if (newPower < oldPower) {
            SoundHelper.sound(ModSounds.COPPER_COMPONENT_OFF).at(pos).withVolume(0.5f).withPitch(0.6f, 1.0f)
                    .play(level);
        }
    }

    private void scheduleUpdateForNeighbors(Level level, BlockPos pos) {
        for (Direction dir : Direction.values()) {
            BlockPos neighborPos = pos.relative(dir);
            if (level.getBlockState(neighborPos).is(this)) {
                level.scheduleTick(neighborPos, this, 1);
            }
        }
    }

    @Override
    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        if (state.getValue(STRAIGHT)) return 0;

        Direction facing = state.getValue(FACING);

        BlockPos frontPos = pos.relative(facing);
        BlockState frontState = level.getBlockState(frontPos);

        if (!frontState.is(this) || frontState.getValue(FACING) != facing.getOpposite()) {
            return 0;
        }

        Direction left = facing.getCounterClockWise();
        Direction right = facing.getClockWise();

        if (direction == facing && state.getValue(CENTER_POWER)) return 15;
        if (direction == right && state.getValue(LEFT_POWER)) return 15;
        if (direction == left && state.getValue(RIGHT_POWER)) return 15;

        return 0;
    }

    @Override
    public int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return getSignal(state, level, pos, direction);
    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return !state.getValue(STRAIGHT);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(CENTER_POWER) || state.getValue(LEFT_POWER) || state.getValue(RIGHT_POWER)) {
            double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.2;
            double y = pos.getY() + 0.2 + (random.nextDouble() - 0.5) * 0.1;
            double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.2;
            level.addParticle(DustParticleOptions.REDSTONE, x, y, z, 0.0, 0.0, 0.0);
        }
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction dir, BlockPos pos2, BlockState state2, RandomSource random) {
        if (dir == Direction.DOWN && !state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, level, ticks, pos, dir, pos2, state2, random);
    }
}