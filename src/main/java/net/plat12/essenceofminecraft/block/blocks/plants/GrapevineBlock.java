package net.plat12.essenceofminecraft.block.blocks.plants;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.plat12.essenceofminecraft.item.ModItems;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import org.jetbrains.annotations.Nullable;

public class GrapevineBlock extends Block implements BonemealableBlock {

    public static final VoxelShape SHAPE_0 = Shapes.box(0.3125, 0.5625, 0.3125, 0.6875, 1, 0.6875);
    public static final VoxelShape SHAPE_1 = Shapes.box(0.25, 0.25, 0.25, 0.75, 1, 0.75);
    public static final VoxelShape SHAPE_2 = Shapes.box(0.1875, 0.375, 0.1875, 0.8125, 1, 0.8125);
    public static final VoxelShape SHAPE_3 = Shapes.box(0.1875, 0.125, 0.1875, 0.8125, 1, 0.8125);
    public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
    public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
    public static final BooleanProperty EAST = BlockStateProperties.EAST;
    public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
    public static final BooleanProperty WEST = BlockStateProperties.WEST;

    public GrapevineBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(AGE, 0)
                .setValue(NORTH, false).setValue(EAST, false).setValue(SOUTH, false).setValue(WEST, false));
    }

    private static void updateSideVines(BlockState state, Level level, BlockPos pos) {
        BlockState newState = state;

        BlockPos northPos = pos.north();
        boolean hasNorthGrapevine = level.getBlockState(northPos).getBlock() instanceof GrapevineBlock;
        newState = newState.setValue(NORTH, hasNorthGrapevine);

        BlockPos eastPos = pos.east();
        boolean hasEastGrapevine = level.getBlockState(eastPos).getBlock() instanceof GrapevineBlock;
        newState = newState.setValue(EAST, hasEastGrapevine);

        BlockPos southPos = pos.south();
        boolean hasSouthGrapevine = level.getBlockState(southPos).getBlock() instanceof GrapevineBlock;
        newState = newState.setValue(SOUTH, hasSouthGrapevine);

        BlockPos westPos = pos.west();
        boolean hasWestGrapevine = level.getBlockState(westPos).getBlock() instanceof GrapevineBlock;
        newState = newState.setValue(WEST, hasWestGrapevine);

        if (!newState.equals(state)) {
            level.setBlock(pos, newState, 2);
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(AGE, NORTH, EAST, SOUTH, WEST));
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (state.getValue(AGE) == 3) {
            popResource(level, pos, new ItemStack(ModItems.GRAPES.get(), level.getRandom().nextIntBetweenInclusive(1, 3)));
            SoundHelper.sound(SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES).at(pos).withPitch(0.8f, 1.2f).serverOnly()
                    .play(level);
            level.setBlock(pos, state.setValue(AGE, 0), 2);
            return InteractionResult.SUCCESS;
        }

        return super.useWithoutItem(state, level, pos, player, hitResult);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        updateSideVines(state, level, pos);
        level.updateNeighborsAt(pos, this);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, orientation, isMoving);
        updateSideVines(state, level, pos);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.above()).getBlock() instanceof FenceBlock;
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction dir, BlockPos pos2, BlockState state2, RandomSource random) {
        if (dir == Direction.UP && !canSurvive(state, level, pos))
            return Blocks.AIR.defaultBlockState();
        else
            return super.updateShape(state, level, ticks, pos, dir, pos2, state2, random);
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader levelReader, BlockPos blockPos, BlockState blockState, BonemealSource source) {
        return blockState.getValue(AGE) < 3;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource randomSource, BlockPos blockPos, BlockState blockState, BonemealSource source) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        int age = Math.min(3, state.getValue(AGE) + 1);
        level.setBlock(pos, state.setValue(AGE, age), 2);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int age = state.getValue(AGE);
        if (age < 3 && level.getRawBrightness(pos.above(), 0) >= 9 && random.nextInt(5) == 0) {
            level.setBlock(pos, state.setValue(AGE, age + 1), 2);
        }
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(AGE)) {
            case 0 -> SHAPE_0;
            case 1 -> SHAPE_1;
            case 2 -> SHAPE_2;
            default -> SHAPE_3;
        };
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return state.getValue(AGE) < 3;
    }
}
