package net.plat12.essenceofminecraft.block.blocks.functional.redstone;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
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
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.misc.AutoStringRepresentable;

import java.util.function.Supplier;

import static net.plat12.essenceofminecraft.util.ModUtils.updateNeighborsBehindOutputs;

public class CopperEvaluatorBlock extends Block {
    public static final Property<Direction> FACING = BlockStateProperties.FACING;
    public static final Property<Boolean> POWERED = BlockStateProperties.POWERED;
    public static final EnumProperty<GateType> GATE_TYPE = EnumProperty.create("gate_type", GateType.class);

    public CopperEvaluatorBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(POWERED, false).setValue(GATE_TYPE, GateType.AND));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED, GATE_TYPE);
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
    public int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return getSignal(state, level, pos, direction);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block blockIn, Orientation fromPos, boolean isMoving) {
        level.scheduleTick(pos, this, 1);
        super.neighborChanged(state, level, pos, blockIn, fromPos, isMoving);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        Direction facing = state.getValue(FACING);
        Direction opposite = facing.getOpposite();
        GateType gateType = state.getValue(GATE_TYPE);

        Direction inputFacingRight = facing.getAxis().isVertical() ? Direction.EAST : facing.getCounterClockWise();
        Direction inputFacingLeft = facing.getAxis().isVertical() ? Direction.WEST : facing.getClockWise();

        BlockPos inputPosRight = pos.relative(inputFacingRight);
        BlockPos inputPosLeft = pos.relative(inputFacingLeft);
        BlockPos inputPosBack = pos.relative(opposite);

        boolean hasInputRight = level.getSignal(inputPosRight, inputFacingRight) > 0;
        boolean hasInputLeft = level.getSignal(inputPosLeft, inputFacingLeft) > 0;
        boolean hasInputBack = level.getSignal(inputPosBack, opposite) > 0;


        boolean powered = switch (gateType) {
            case AND -> hasInputRight && hasInputLeft;
            case OR -> hasInputRight || hasInputLeft;
            case XOR -> hasInputRight != hasInputLeft;
            case NOT -> !hasInputBack;
        };

        if (state.getValue(POWERED) != powered) {
            level.setBlockAndUpdate(pos, state.setValue(POWERED, powered));
            float basePitch = powered ? 0.6F : 0.2F;
            if (level.getRandom().nextFloat() < 0.001f) {
                SoundHelper.sound(ModSounds.COPPER_EVALUATOR_HMM).at(pos)
                        .withVolume(0.2f + level.getRandom().nextFloat() * 0.4f)
                        .withPitch(basePitch + 0.3f, basePitch + 0.7f).play(level);

            } else {
                Supplier<SoundEvent> sound = powered ? ModSounds.COPPER_COMPONENT_ON : ModSounds.COPPER_COMPONENT_OFF;
                SoundHelper.sound(sound).at(pos).withPitch(basePitch, basePitch + 0.4f).play(level);
            }
        }

    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide()) {
            level.setBlockAndUpdate(pos, state.setValue(GATE_TYPE, state.getValue(GATE_TYPE).next()));
            level.scheduleTick(pos, this, 1);
            SoundHelper.sound(ModSounds.COPPER_COMPONENT_SWITCH).at(pos).withVolume(
                            0.2f + level.getRandom().nextFloat() * 0.4f)
                    .withPitch(0.2f, 0.6f).play(level);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.SUCCESS;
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

    public enum GateType implements AutoStringRepresentable {
        AND, OR, XOR, NOT;


        public GateType next() {
            return values()[(this.ordinal() + 1) % values().length];
        }
    }
}

