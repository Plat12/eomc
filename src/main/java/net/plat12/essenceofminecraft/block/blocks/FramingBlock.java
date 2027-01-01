package net.plat12.essenceofminecraft.block.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.ModUtils;

import static net.plat12.essenceofminecraft.util.ModUtils.throughHit;

public class FramingBlock extends Block implements SimpleWaterloggedBlock {
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    private static final VoxelShape SHAPE = Shapes.or(
            Shapes.box(0, 0, 0, 1, 0.125, 0.125),
            Shapes.box(0, 0.875, 0, 1, 1, 0.125),
            Shapes.box(0, 0.125, 0, 0.125, 0.875, 0.125),
            Shapes.box(0.875, 0.125, 0, 1, 0.875, 0.125),
            Shapes.box(0, 0, 0.875, 1, 0.125, 1),
            Shapes.box(0, 0.875, 0.875, 1, 1, 1),
            Shapes.box(0, 0.125, 0.875, 0.125, 0.875, 1),
            Shapes.box(0.875, 0.125, 0.875, 1, 0.875, 1),
            Shapes.box(0, 0, 0.125, 0.125, 0.125, 0.875),
            Shapes.box(0.875, 0, 0.125, 1, 0.125, 0.875),
            Shapes.box(0, 0.875, 0.125, 0.125, 1, 0.875),
            Shapes.box(0.875, 0.875, 0.125, 1, 1, 0.875)
    );

    public FramingBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(WATERLOGGED));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(WATERLOGGED,
                context.getLevel().getFluidState(context.getClickedPos()).is(Fluids.WATER));
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource() : super.getFluidState(state);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
    }


    @Override
    protected InteractionResult useItemOn(ItemStack itemStack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (!(itemStack.getItem() instanceof BlockItem blockItem
                && blockItem.getBlock() != ModBlocks.FRAMING.get())) return InteractionResult.TRY_WITH_EMPTY_HAND;
        ModUtils.setBlockNoUpdate(level, pos, state.getFluidState().createLegacyBlock());
        if (blockItem.place(new BlockPlaceContext(player, hand, itemStack, throughHit(hitResult, pos, player))).consumesAction()) {
            if (!level.isClientSide()) {
                ItemStack framing = new ItemStack(ModBlocks.FRAMING.asItem());
                if (!player.addItem(framing)) {
                    popResource(level, pos, framing);
                }
                SoundHelper.sound(SoundEvents.SCAFFOLDING.placeSound().orElseThrow().value()).withVolume(0.5f).withPitch(0.8f, 1.5f).at(pos).play(level);
            }
            return InteractionResult.SUCCESS;
        }
        ModUtils.setBlockNoUpdate(level, pos, state);
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }


}
