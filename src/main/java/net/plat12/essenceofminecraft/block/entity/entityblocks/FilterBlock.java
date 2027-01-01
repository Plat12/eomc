package net.plat12.essenceofminecraft.block.entity.entityblocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.plat12.essenceofminecraft.block.entity.ModBlockEntities;
import net.plat12.essenceofminecraft.block.entity.entities.FilterBlockEntity;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import org.jspecify.annotations.Nullable;

public class FilterBlock extends ExtendedEntityBlock {

    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    public static final BooleanProperty INVERTED = BlockStateProperties.INVERTED;


    public FilterBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(OPEN, false).setValue(INVERTED, false));
    }

    private static void markFilterDirty(LevelReader level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof FilterBlockEntity filter) {
            filter.markDirty();
        }
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FilterBlockEntity(pos, state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(OPEN, INVERTED);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, ModBlockEntities.FILTER.get(), FilterBlockEntity.getTicker());
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block blockIn, Orientation fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, blockIn, fromPos, isMoving);
        markFilterDirty(level, pos);
    }

    @Override
    public boolean handlesAnalogSignal(BlockState state, LevelReader level, BlockPos pos, Direction side, boolean indirect) {
        return !indirect;
    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return true;
    }


    @Override
    public int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return getSignal(state, level, pos, direction);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide()) {
            boolean currentInvertedState = state.getValue(INVERTED);
            level.setBlockAndUpdate(pos, state.setValue(INVERTED, !currentInvertedState));
            SoundHelper.sound(ModSounds.FILTER_INVERT).at(pos).withPitch(0.8f, 1.2f).play(level);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public int getSignal(BlockState blockState, BlockGetter blockAccess, BlockPos pos, Direction side) {
        return blockState.getValue(OPEN) ? 15 : 0;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        if (!(context instanceof EntityCollisionContext entityContext
                && entityContext.getEntity() instanceof ItemEntity entity)) {
            return super.getCollisionShape(state, world, pos, context);
        }
        return world.getBlockEntity(pos) instanceof FilterBlockEntity filter && filter.canPassThrough(entity, state)
                ? Shapes.empty()
                : super.getCollisionShape(state, world, pos, context);


    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.getBlockEntity(pos);
    }
}
