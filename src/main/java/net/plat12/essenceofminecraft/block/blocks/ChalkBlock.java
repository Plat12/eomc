package net.plat12.essenceofminecraft.block.blocks;


import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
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
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.plat12.essenceofminecraft.item.ModItems;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;

import static net.plat12.essenceofminecraft.item.items.tools.ChalkItem.getRotation;

public class ChalkBlock extends Block {

    public static final IntegerProperty ROTATION7 = IntegerProperty.create("rotation", 0, 7);
    public static final BooleanProperty GLOWING = BooleanProperty.create("glowing");
    public static final IntegerProperty ROTATION = ROTATION7;
    public static final Property<Direction> FACING = BlockStateProperties.FACING;


    private static final VoxelShape UP_AABB = Block.box(0.0, 15.0, 0.0, 16.0, 16.0, 16.0);
    private static final VoxelShape DOWN_AABB = Block.box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0);
    private static final VoxelShape WEST_AABB = Block.box(0.0, 0.0, 0.0, 1.0, 16.0, 16.0);
    private static final VoxelShape EAST_AABB = Block.box(15.0, 0.0, 0.0, 16.0, 16.0, 16.0);
    private static final VoxelShape NORTH_AABB = Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 1.0);
    private static final VoxelShape SOUTH_AABB = Block.box(0.0, 0.0, 15.0, 16.0, 16.0, 16.0);


    public ChalkBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(GLOWING, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ROTATION);
        builder.add(FACING);
        builder.add(GLOWING);
    }

    public Item getChalkItem(BlockState state) {
        return state.getValue(GLOWING) ? ModItems.GLOWCHALK.get() : ModItems.CHALK.get();
    }


    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (stack.getItem() == getChalkItem(state)) {
            int rotation = getRotation(hitResult.getLocation(), pos, hitResult.getDirection());
            if (rotation != state.getValue(ROTATION)) {
                level.setBlock(pos, state.setValue(ROTATION, rotation), 2);
                SoundHelper.sound(ModSounds.CHALK_CHANGE).at(pos).withPitch(0.8f, 1.2f).serverOnly().play(level);
                stack.hurtAndBreak(1, player, hand);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(GLOWING)) {
            Direction facing = state.getValue(FACING);
            double x = pos.getX(), y = pos.getY(), z = pos.getZ();
            float spacing = 0.4f;
            switch (facing) {
                case DOWN:
                    y -= spacing;
                    break;
                case UP:
                    y += spacing;
                    break;
                case SOUTH:
                    z += spacing;
                    break;
                case NORTH:
                    z -= spacing;
                    break;
                case WEST:
                    x -= spacing;
                    break;
                case EAST:
                    x += spacing;
                    break;
            }

            x += random.nextDouble();
            y += random.nextDouble();
            z += random.nextDouble();

            if (random.nextInt(3) == 0) {
                level.addParticle(ParticleTypes.GLOW,
                        x + (random.nextDouble() - 0.5) * 0.2,
                        y + (random.nextDouble() - 0.5) * 0.2,
                        z + (random.nextDouble() - 0.5) * 0.2,
                        0.0, 0.0, 0.0);
            }

            if (random.nextInt(10) == 0) {
                SoundHelper.sound(ModSounds.CHALK_GLIMMER).at(pos).withVolume(0.8f)
                        .withPitch(2.6f + (random.nextFloat() - random.nextFloat()) * 0.8f).play(level);

            }
        }
    }


    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return state.getValue(GLOWING);
    }

    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction direction = context.getClickedFace();
        BlockState blockstate = context.getLevel().getBlockState(context.getClickedPos().relative(direction.getOpposite()));
        return blockstate.is(this) && blockstate.getValue(FACING) == direction
                ? this.defaultBlockState().setValue(FACING, direction)
                : this.defaultBlockState().setValue(FACING, direction.getOpposite());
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
        if (facing == dir && !canSurvive(state, level, pos))
            return Blocks.AIR.defaultBlockState();
        else
            return super.updateShape(state, level, ticks, pos, dir, pos2, state2, random);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos pos2 = pos.relative(state.getValue(FACING));
        return level.getBlockState(pos2).isFaceSturdy(level, pos2, state.getValue(FACING).getOpposite(), SupportType.FULL);
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean flag, Player player) {
        Item chalkItem = getChalkItem(state);
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(chalkItem)) {
                return stack;
            }
        }
        if (player.isCreative()) {
            return new ItemStack(chalkItem);
        }
        return ItemStack.EMPTY;
    }

    @Override
    protected boolean canBeReplaced(BlockState pState, BlockPlaceContext pUseContext) {
        return true;
    }


    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext pContext) {
        return Shapes.empty();
    }

}
