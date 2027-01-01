package net.plat12.essenceofminecraft.block.blocks.fresco;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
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
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.plat12.essenceofminecraft.data.gen.advancement.ModAdvancements;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import org.jspecify.annotations.Nullable;

public abstract class AbstractFrescoBlock extends Block {
    public static final IntegerProperty ROTATION4 = IntegerProperty.create("rotation", 0, 3);
    public static final Property<Direction> FACING = BlockStateProperties.FACING;
    private static final VoxelShape UP_AABB = Block.box(0.0, 15.0, 0.0, 16.0, 16.0, 16.0);
    private static final VoxelShape DOWN_AABB = Block.box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0);
    private static final VoxelShape WEST_AABB = Block.box(0.0, 0.0, 0.0, 1.0, 16.0, 16.0);
    private static final VoxelShape EAST_AABB = Block.box(15.0, 0.0, 0.0, 16.0, 16.0, 16.0);
    private static final VoxelShape NORTH_AABB = Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 1.0);
    private static final VoxelShape SOUTH_AABB = Block.box(0.0, 0.0, 15.0, 16.0, 16.0, 16.0);
    private final IntegerProperty pieceProperty;
    private final int columns;

    public AbstractFrescoBlock(Properties properties, IntegerProperty pieceProperty, int columns) {
        super(properties);
        this.pieceProperty = pieceProperty;
        this.columns = columns;
        this.registerDefaultState(this.defaultBlockState().setValue(ROTATION4, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ROTATION4);
        builder.add(FACING);
    }

    public void grantCriterionIfComplete(Level level, BlockPos pos, BlockState state, @Nullable Player player) {
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        Direction facing = state.getValue(FACING);
        Direction right;
        Direction down;
        if (facing.getAxis().isVertical()) {
            Direction rotated = Direction.from2DDataValue(state.getValue(ROTATION4) + 2);
            right = rotated.getClockWise();
            down = facing == Direction.DOWN ? rotated.getOpposite() : rotated;
        } else {
            right = facing.getClockWise();
            down = Direction.DOWN;
        }

        int placedPiece = state.getValue(pieceProperty);
        BlockPos topLeft = pos.relative(right, -(placedPiece % columns)).relative(down, -(placedPiece / columns));
        boolean isComplete = pieceProperty.getPossibleValues().stream()
                .allMatch(p -> level.getBlockState(topLeft.relative(right, p % columns).relative(down, p / columns))
                        == state.setValue(pieceProperty, p));
        if (isComplete) {
            ModAdvancements.grantCriterion(serverPlayer, getDescriptionId());
        }
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos pos2 = pos.relative(state.getValue(FACING));
        return level.getBlockState(pos2).isFaceSturdy(level, pos2, state.getValue(FACING).getOpposite(), SupportType.RIGID);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide() && state.getValue(FACING).getAxis().isVertical()) {
            BlockState rotatedState = state.cycle(ROTATION4);
            level.setBlockAndUpdate(pos, rotatedState);
            grantCriterionIfComplete(level, pos, rotatedState, player);
            SoundHelper.sound(ModSounds.FRESCO_ROTATE).at(pos).withPitch(0.8f, 1.2f).play(level);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case UP -> UP_AABB;
            case DOWN -> DOWN_AABB;
            case NORTH -> NORTH_AABB;
            case SOUTH -> SOUTH_AABB;
            case EAST -> EAST_AABB;
            case WEST -> WEST_AABB;
        };
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction dir, BlockPos pos2, BlockState state2, RandomSource random) {
        Direction facing = state.getValue(FACING);
        if (facing == dir && !canSurvive(state, level, pos)) {
            return Blocks.AIR.defaultBlockState();
        } else {
            return super.updateShape(state, level, ticks, pos, dir, pos2, state2, random);
        }
    }

}

