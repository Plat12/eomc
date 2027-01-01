package net.plat12.essenceofminecraft.block.blocks;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.RedstoneSide;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.plat12.essenceofminecraft.block.blocks.interfaces.ISaltBlock;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.function.Function;

public class SaltDustBlock extends Block implements ISaltBlock {
    public static final EnumProperty<RedstoneSide> NORTH = BlockStateProperties.NORTH_REDSTONE;
    public static final EnumProperty<RedstoneSide> EAST = BlockStateProperties.EAST_REDSTONE;
    public static final EnumProperty<RedstoneSide> SOUTH = BlockStateProperties.SOUTH_REDSTONE;
    public static final EnumProperty<RedstoneSide> WEST = BlockStateProperties.WEST_REDSTONE;
    public static final Map<Direction, EnumProperty<RedstoneSide>> PROPERTY_BY_DIRECTION = ImmutableMap.copyOf(Maps.newEnumMap(Map.of(Direction.NORTH, NORTH, Direction.EAST, EAST, Direction.SOUTH, SOUTH, Direction.WEST, WEST)));
    private final Function<BlockState, VoxelShape> shapes;
    private final BlockState crossState;

    public SaltDustBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(NORTH, RedstoneSide.NONE)
                .setValue(EAST, RedstoneSide.NONE)
                .setValue(SOUTH, RedstoneSide.NONE)
                .setValue(WEST, RedstoneSide.NONE));
        this.shapes = this.makeShapes();
        this.crossState = this.defaultBlockState()
                .setValue(NORTH, RedstoneSide.SIDE)
                .setValue(EAST, RedstoneSide.SIDE)
                .setValue(SOUTH, RedstoneSide.SIDE)
                .setValue(WEST, RedstoneSide.SIDE);
    }

    private static boolean isCross(BlockState state) {
        return state.getValue(NORTH).isConnected() && state.getValue(SOUTH).isConnected()
                && state.getValue(EAST).isConnected() && state.getValue(WEST).isConnected();
    }

    private static boolean isDot(BlockState state) {
        return !state.getValue(NORTH).isConnected() && !state.getValue(SOUTH).isConnected()
                && !state.getValue(EAST).isConnected() && !state.getValue(WEST).isConnected();
    }

    private Function<BlockState, VoxelShape> makeShapes() {
        VoxelShape centerShape = Block.column(10.0F, 0.0F, 1.0F);
        Map<Direction, VoxelShape> sideShapes = Shapes.rotateHorizontal(Block.boxZ(10.0F, 0.0F, 1.0F, 0.0F, 8.0F));
        Map<Direction, VoxelShape> upShapes = Shapes.rotateHorizontal(Block.boxZ(10.0F, 16.0F, 0.0F, 1.0F));

        return this.getShapeForEachState(blockState -> {
            VoxelShape combinedShape = centerShape;

            for (Map.Entry<Direction, EnumProperty<RedstoneSide>> entry : PROPERTY_BY_DIRECTION.entrySet()) {
                VoxelShape newShape;
                switch (blockState.getValue(entry.getValue())) {
                    case UP ->
                            newShape = Shapes.or(combinedShape, sideShapes.get(entry.getKey()), upShapes.get(entry.getKey()));
                    case SIDE -> newShape = Shapes.or(combinedShape, sideShapes.get(entry.getKey()));
                    case NONE -> newShape = combinedShape;
                    default -> throw new MatchException(null, null);
                }
                combinedShape = newShape;
            }

            return combinedShape;
        });
    }

    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.shapes.apply(state);
    }

    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.getConnectionState(context.getLevel(), this.crossState, context.getClickedPos());
    }

    private BlockState getConnectionState(BlockGetter level, BlockState state, BlockPos pos) {
        boolean wasInitiallyDot = isDot(state);
        state = this.getMissingConnections(level, this.defaultBlockState(), pos);

        if (!wasInitiallyDot || !isDot(state)) {
            boolean hasNorthConnection = state.getValue(NORTH).isConnected();
            boolean hasSouthConnection = state.getValue(SOUTH).isConnected();
            boolean hasEastConnection = state.getValue(EAST).isConnected();
            boolean hasWestConnection = state.getValue(WEST).isConnected();
            boolean hasNoNorthSouthConnections = !hasNorthConnection && !hasSouthConnection;
            boolean hasNoEastWestConnections = !hasEastConnection && !hasWestConnection;

            if (!hasWestConnection && hasNoNorthSouthConnections) {
                state = state.setValue(WEST, RedstoneSide.SIDE);
            }

            if (!hasEastConnection && hasNoNorthSouthConnections) {
                state = state.setValue(EAST, RedstoneSide.SIDE);
            }

            if (!hasNorthConnection && hasNoEastWestConnections) {
                state = state.setValue(NORTH, RedstoneSide.SIDE);
            }

            if (!hasSouthConnection && hasNoEastWestConnections) {
                state = state.setValue(SOUTH, RedstoneSide.SIDE);
            }

        }
        return state;
    }

    private BlockState getMissingConnections(BlockGetter level, BlockState state, BlockPos pos) {
        boolean canConnectAbove = !level.getBlockState(pos.above()).isRedstoneConductor(level, pos);

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (!state.getValue(PROPERTY_BY_DIRECTION.get(direction)).isConnected()) {
                RedstoneSide connectionSide = this.getConnectingSide(level, pos, direction, canConnectAbove);
                state = state.setValue(PROPERTY_BY_DIRECTION.get(direction), connectionSide);
            }
        }

        return state;
    }

    protected BlockState updateShape(BlockState state, LevelReader levelReader, ScheduledTickAccess tickAccess, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (direction == Direction.DOWN) {
            return !this.canSurviveOn(levelReader, neighborPos, neighborState) ? Blocks.AIR.defaultBlockState() : state;
        } else if (direction == Direction.UP) {
            return this.getConnectionState(levelReader, state, pos);
        } else {
            RedstoneSide connectionSide = this.getConnectingSide(levelReader, pos, direction);
            return connectionSide.isConnected() == state.getValue(PROPERTY_BY_DIRECTION.get(direction)).isConnected()
                    && !isCross(state)
                    ? state.setValue(PROPERTY_BY_DIRECTION.get(direction), connectionSide)
                    : this.getConnectionState(levelReader, this.crossState.setValue(PROPERTY_BY_DIRECTION.get(direction), connectionSide), pos);
        }
    }

    private RedstoneSide getConnectingSide(BlockGetter level, BlockPos pos, Direction face) {
        return this.getConnectingSide(level, pos, face, !level.getBlockState(pos.above()).isRedstoneConductor(level, pos));
    }

    private RedstoneSide getConnectingSide(BlockGetter level, BlockPos pos, Direction direction, boolean canConnectAbove) {
        BlockPos neighborPos = pos.relative(direction);
        BlockState neighborState = level.getBlockState(neighborPos);

        if (canConnectAbove) {
            boolean canSupportConnection = neighborState.getBlock() instanceof TrapDoorBlock
                    || this.canSurviveOn(level, neighborPos, neighborState);
            if (canSupportConnection && this.shouldConnectTo(level.getBlockState(neighborPos.above()))) {
                if (neighborState.isFaceSturdy(level, neighborPos, direction.getOpposite())) {
                    return RedstoneSide.UP;
                }
                return RedstoneSide.SIDE;
            }
        }

        if (this.shouldConnectTo(neighborState)) {
            return RedstoneSide.SIDE;
        } else if (neighborState.isRedstoneConductor(level, neighborPos)) {
            return RedstoneSide.NONE;
        } else {
            BlockPos belowNeighborPos = neighborPos.below();
            return this.shouldConnectTo(level.getBlockState(belowNeighborPos)) ? RedstoneSide.SIDE : RedstoneSide.NONE;
        }
    }

    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos belowPos = pos.below();
        BlockState belowState = level.getBlockState(belowPos);
        return this.canSurviveOn(level, belowPos, belowState);
    }

    private boolean canSurviveOn(BlockGetter level, BlockPos pos, BlockState state) {
        return state.isFaceSturdy(level, pos, Direction.UP) || state.is(Blocks.HOPPER);
    }

    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (!oldState.is(state.getBlock()) && !level.isClientSide()) {
            for (Direction direction : Direction.Plane.VERTICAL) {
                level.updateNeighborsAt(pos.relative(direction), this);
            }
            this.updateNeighborsOfNeighboringSalt(level, pos);
        }
    }

    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean isMoving) {
        if (!isMoving) {
            for (Direction direction : Direction.values()) {
                level.updateNeighborsAt(pos.relative(direction), this);
            }
            this.updateNeighborsOfNeighboringSalt(level, pos);
        }
    }

    private void updateNeighborsOfNeighboringSalt(Level level, BlockPos pos) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            this.checkCornerChangeAt(level, pos.relative(direction));
        }

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos neighborPos = pos.relative(direction);
            if (level.getBlockState(neighborPos).isRedstoneConductor(level, neighborPos)) {
                this.checkCornerChangeAt(level, neighborPos.above());
            } else {
                this.checkCornerChangeAt(level, neighborPos.below());
            }
        }
    }

    private void checkCornerChangeAt(Level level, BlockPos pos) {
        if (level.getBlockState(pos).is(this)) {
            level.updateNeighborsAt(pos, this);

            for (Direction direction : Direction.values()) {
                level.updateNeighborsAt(pos.relative(direction), this);
            }
        }
    }

    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean notify) {
        if (!level.isClientSide()) {
            if (state.canSurvive(level, pos)) {
                BlockState newState = this.getConnectionState(level, state, pos);
                if (newState != state) {
                    level.setBlockAndUpdate(pos, newState);
                }
            } else {
                dropResources(state, level, pos);
                level.removeBlock(pos, false);
            }
        }
    }

    protected boolean shouldConnectTo(BlockState state) {
        return state.is(this);
    }

    protected BlockState rotate(BlockState state, Rotation rotation) {
        switch (rotation) {
            case CLOCKWISE_180 -> {
                return state.setValue(NORTH, state.getValue(SOUTH))
                        .setValue(EAST, state.getValue(WEST))
                        .setValue(SOUTH, state.getValue(NORTH))
                        .setValue(WEST, state.getValue(EAST));
            }
            case COUNTERCLOCKWISE_90 -> {
                return state.setValue(NORTH, state.getValue(EAST))
                        .setValue(EAST, state.getValue(SOUTH))
                        .setValue(SOUTH, state.getValue(WEST))
                        .setValue(WEST, state.getValue(NORTH));
            }
            case CLOCKWISE_90 -> {
                return state.setValue(NORTH, state.getValue(WEST))
                        .setValue(EAST, state.getValue(NORTH))
                        .setValue(SOUTH, state.getValue(EAST))
                        .setValue(WEST, state.getValue(SOUTH));
            }
            default -> {
                return state;
            }
        }
    }

    protected BlockState mirror(BlockState state, Mirror mirror) {
        switch (mirror) {
            case LEFT_RIGHT -> {
                return state.setValue(NORTH, state.getValue(SOUTH))
                        .setValue(SOUTH, state.getValue(NORTH));
            }
            case FRONT_BACK -> {
                return state.setValue(EAST, state.getValue(WEST))
                        .setValue(WEST, state.getValue(EAST));
            }
            default -> {
                return super.mirror(state, mirror);
            }
        }
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST);
    }

    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (player.getAbilities().mayBuild) {
            if (isCross(state) || isDot(state)) {
                BlockState newState = isCross(state) ? this.defaultBlockState() : this.crossState;
                newState = this.getConnectionState(level, newState, pos);
                if (newState != state) {
                    level.setBlockAndUpdate(pos, newState);
                    return InteractionResult.SUCCESS;
                }
            }
        }
        return InteractionResult.PASS;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier p_405359_, boolean bool) {
        IHurtEntities(level, pos, state, entity);
    }

    @Override
    protected VoxelShape getEntityInsideCollisionShape(BlockState p_371936_, BlockGetter p_399929_, BlockPos p_371292_, Entity p_399852_) {
        return this.getShape(p_371936_, p_399929_, p_371292_, CollisionContext.empty());
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        IRandomTick(state, level, pos, random);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return true;
    }
}