package net.plat12.essenceofminecraft.block.blocks.functional.redstone;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.misc.AutoStringRepresentable;

import java.util.function.Supplier;

import static net.plat12.essenceofminecraft.util.ModUtils.updateNeighborsBehindOutputs;

public class CopperRouterBlock extends Block {

    public static final EnumProperty<Mode> MODE = EnumProperty.create("mode", Mode.class);
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<DirectionalPower> DIRECTIONAL_POWER = EnumProperty.create("directional_power", DirectionalPower.class);
    public static final BooleanProperty FLIPPED = BooleanProperty.create("flipped");
    protected static final VoxelShape SHAPE = Block.box(0.0F, 0.0F, 0.0F, 16.0F, 2.0F, 16.0F);

    public CopperRouterBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(MODE, Mode.STRAIGHT)
                .setValue(DIRECTIONAL_POWER, DirectionalPower.NONE).setValue(FLIPPED, false));


    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(MODE, FACING, DIRECTIONAL_POWER, FLIPPED);

    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos blockpos = pos.below();
        return this.canSurviveOn(level, blockpos, level.getBlockState(blockpos));
    }

    public boolean canSurviveOn(LevelReader level, BlockPos pos, BlockState state) {
        return state.isFaceSturdy(level, pos, Direction.UP, SupportType.RIGID);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block blockIn, Orientation fromPos, boolean isMoving) {
        level.scheduleTick(pos, this, 1);
        super.neighborChanged(state, level, pos, blockIn, fromPos, isMoving);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        routingLogic(state, level, pos);
    }

    private void routingLogic(BlockState state, ServerLevel level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        Direction opposite = facing.getOpposite();
        Boolean isFlipped = state.getValue(FLIPPED);
        Direction inputFacingSide = isFlipped ? facing.getClockWise() : facing.getCounterClockWise();
        BlockPos inputPosSide = pos.relative(inputFacingSide);
        BlockPos inputPosBack = pos.relative(opposite);

        boolean hasInputSide = level.getSignal(inputPosSide, inputFacingSide) > 0;
        boolean hasInputBack = level.getSignal(inputPosBack, opposite) > 0;
        DirectionalPower newPower;

        DirectionalPower[][] powerMappings = {
                {DirectionalPower.NONE, DirectionalPower.FRONT, DirectionalPower.SIDE, DirectionalPower.BOTH}, // STRAIGHT
                {DirectionalPower.NONE, DirectionalPower.SIDE, DirectionalPower.FRONT, DirectionalPower.BOTH}  // CURVED
        };

        int signals = (hasInputBack ? 1 : 0) + (hasInputSide ? 2 : 0);
        Mode mode = state.getValue(MODE);
        newPower = powerMappings[mode.ordinal()][signals];
        DirectionalPower oldPower = state.getValue(DIRECTIONAL_POWER);


        if (oldPower != newPower) {
            level.setBlockAndUpdate(pos, state.setValue(DIRECTIONAL_POWER, newPower));
            Supplier<SoundEvent> sound = newPower.isGreaterThan(oldPower) ? ModSounds.COPPER_COMPONENT_ON : ModSounds.COPPER_COMPONENT_OFF;
            SoundHelper.sound(sound).at(pos).withPitch(0.6f, 1.0f).play(level);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide()) {
            if (!player.isShiftKeyDown()) {
                boolean isStraight = state.getValue(MODE) == Mode.STRAIGHT;
                Mode nextMode = isStraight ? Mode.CURVED : Mode.STRAIGHT;
                level.setBlockAndUpdate(pos, state.setValue(MODE, nextMode));
                level.scheduleTick(pos, this, 1);
                SoundHelper.sound(ModSounds.COPPER_COMPONENT_SWITCH).at(pos)
                        .withVolume(0.2f + level.getRandom().nextFloat() * 0.4f).withPitch(0.2f, 0.6f).play(level);
                return InteractionResult.SUCCESS;
            } else {
                boolean isFlipped = state.getValue(FLIPPED);
                level.setBlockAndUpdate(pos, state.setValue(FLIPPED, !isFlipped));
                level.scheduleTick(pos, this, 1);
                SoundHelper.sound(ModSounds.COPPER_COMPONENT_SWITCH).at(pos)
                        .withVolume(0.2f + level.getRandom().nextFloat() * 0.4f).withPitch(0.5f, 0.9f).play(level);
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (!level.isClientSide()) {
            level.scheduleTick(pos, this, 1);
            updateNeighborsBehindOutputs(level, pos, this, state.getValue(FACING), state.getValue(FACING).getClockWise(), state.getValue(FACING).getCounterClockWise());
        }
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        updateNeighborsBehindOutputs(level, pos, this, state.getValue(FACING), state.getValue(FACING).getClockWise(), state.getValue(FACING).getCounterClockWise());
    }

    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(DIRECTIONAL_POWER) != DirectionalPower.NONE) {
            Direction direction = state.getValue(FACING);
            double d0 = (double) pos.getX() + (double) 0.5F + (random.nextDouble() - (double) 0.5F) * 0.2;
            double d1 = (double) pos.getY() + 0.4 + (random.nextDouble() - (double) 0.5F) * 0.2;
            double d2 = (double) pos.getZ() + (double) 0.5F + (random.nextDouble() - (double) 0.5F) * 0.2;
            float f = -5.0F;
            if (random.nextBoolean()) {
                f = 3f;
            }

            f /= 16.0F;
            double d3 = f * (float) direction.getStepX();
            double d4 = f * (float) direction.getStepZ();
            level.addParticle(DustParticleOptions.REDSTONE,
                    d0 + d3, d1, d2 + d4, 0.0F, 0.0F, 0.0F);
        }

    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction dir, BlockPos pos2, BlockState state2, RandomSource random) {
        if (dir == Direction.DOWN && !canSurvive(state, level, pos))
            return Blocks.AIR.defaultBlockState();
        else
            return super.updateShape(state, level, ticks, pos, dir, pos2, state2, random);
    }

    @Override
    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        Direction facing = state.getValue(FACING);
        DirectionalPower power = state.getValue(DIRECTIONAL_POWER);
        Direction sideDirection = state.getValue(FLIPPED) ? facing.getClockWise() : facing.getCounterClockWise();
        boolean onSide = direction == sideDirection;
        boolean onFront = direction == facing.getOpposite();
        return switch (power) {
            case FRONT -> onFront ? 15 : 0;
            case SIDE -> onSide ? 15 : 0;
            case BOTH -> (onFront || onSide) ? 15 : 0;
            default -> 0;
        };
    }

    @Override
    public int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return getSignal(state, level, pos, direction);
    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return true;
    }

    public enum Mode implements AutoStringRepresentable {
        STRAIGHT,
        CURVED


    }

    public enum DirectionalPower implements AutoStringRepresentable {
        FRONT(2),
        SIDE(1),
        BOTH(1),
        NONE(0);

        private final int power;

        DirectionalPower(int power) {
            this.power = power;
        }

        public boolean isGreaterThan(DirectionalPower other) {
            return this.power > other.power;
        }
    }
}
