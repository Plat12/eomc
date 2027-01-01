package net.plat12.essenceofminecraft.block.entity.entityblocks;


import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.block.entity.entities.blast.BlastCoreBlockEntity;
import net.plat12.essenceofminecraft.particle.ModParticles;
import net.plat12.essenceofminecraft.util.misc.AutoStringRepresentable;
import org.jetbrains.annotations.Nullable;

import static net.plat12.essenceofminecraft.util.ModUtils.doubleInRange;

public class BlastCoreBlock extends ExtendedEntityBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<BlastCoreState> STATE = EnumProperty.create("state", BlastCoreState.class);
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    public BlastCoreBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(STATE, BlastCoreState.INACTIVE).setValue(POWERED, false));
    }

    public static void emitSmoke(int smokeAmount, Level level, BlockPos pos, RandomSource random) {
        Vec3 center = Vec3.atCenterOf(pos);
        int amount = smokeAmount * 6;
        for (int i = 0; i < amount; i++) {
            int face = random.nextInt(6);
            double offset = doubleInRange(0.52, 0.55, random);
            double u = doubleInRange(-0.5, 0.5, random);
            double v = doubleInRange(-0.5, 0.5, random);

            double x, y, z;
            switch (face) {
                case 0:
                    x = center.x + offset;
                    y = center.y + u;
                    z = center.z + v;
                    break;
                case 1:
                    x = center.x - offset;
                    y = center.y + u;
                    z = center.z + v;
                    break;
                case 2:
                    x = center.x + u;
                    y = center.y + offset;
                    z = center.z + v;
                    break;
                case 3:
                    x = center.x + u;
                    y = center.y - offset;
                    z = center.z + v;
                    break;
                case 4:
                    x = center.x + u;
                    y = center.y + v;
                    z = center.z + offset;
                    break;
                default:
                    x = center.x + u;
                    y = center.y + v;
                    z = center.z - offset;
                    break;
            }

            level.addParticle(ParticleTypes.SMOKE, true, true, x, y, z, 0, doubleInRange(0.01, 0.03, random), 0);
        }
    }

    public static void emitSmokeFromTop(int smokeAmount, Level level, BlockPos pos, RandomSource random, double speed) {
        Vec3 origin = Vec3.atBottomCenterOf(pos).add(0, 1.1, 0);
        double variance = speed * 0.25;
        double minSpeed = speed - variance;
        double maxSpeed = speed + variance;
        double minHorizontalSpeed = -minSpeed * 0.8;
        double maxHorizontalSpeed = maxSpeed * 0.8;
        for (int i = 0; i < smokeAmount; i++) {
            double x = origin.x + doubleInRange(-1, 1, random);
            double z = origin.z + doubleInRange(-1, 1, random);
            ParticleOptions particle = ModParticles.CUBIC_SMOKE.get();
            level.addParticle(particle, true, true,
                    x, origin.y, z, doubleInRange(minHorizontalSpeed, maxHorizontalSpeed, random),
                    doubleInRange(minSpeed, maxSpeed, random),
                    doubleInRange(minHorizontalSpeed, maxHorizontalSpeed, random));
        }
    }

    public static void emitCoreFire(int fireAmount, ParticleOptions particle, Level level, BlockPos pos, BlockState state, RandomSource random) {
        Direction face = state.getValue(FACING);

        Vec3 faceCenter = Vec3.atCenterOf(pos).add(face.getUnitVec3().scale(0.5));

        double width = 2 / 16.0;
        double height = 5 / 16.0;

        double offset = 1.0 / 16.0;

        for (int i = 0; i < fireAmount; i++) {
            double localX = (random.nextDouble() - 0.5) * width;
            double localY = (random.nextDouble() - 0.5) * height;

            Vec3 particlePos = switch (face) {
                case NORTH -> faceCenter.add(localX, localY, -offset);
                case SOUTH -> faceCenter.add(-localX, localY, offset);
                case WEST -> faceCenter.add(-offset, localY, -localX);
                case EAST -> faceCenter.add(offset, localY, localX);
                default -> faceCenter;
            };

            level.addParticle(particle, true, true,
                    particlePos.x, particlePos.y, particlePos.z, 0.0, 0.0, 0.0);
        }
    }

    public static int lightLevel(BlockState state) {
        return switch (state.getValue(STATE)) {
            case INACTIVE -> 0;
            case COOLING -> 6;
            case ACTIVE_FIRE -> 12;
        };
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING, STATE, POWERED));
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof BlastCoreBlockEntity be && be.shouldCoolDown()) {
            level.setBlockAndUpdate(pos, level.getBlockState(pos).setValue(STATE, BlastCoreState.INACTIVE));
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, @Nullable Orientation orientation, boolean movedByPiston) {
        boolean isPowered = level.hasNeighborSignal(pos);
        if (isPowered == state.getValue(POWERED)) return;
        level.setBlock(pos, state.setValue(POWERED, isPowered), Block.UPDATE_CLIENTS);
        if (isPowered && level.getBlockEntity(pos) instanceof BlastCoreBlockEntity be) {
            BlastCoreBlockEntity.BlastingState beState = be.getState();
            if (beState == BlastCoreBlockEntity.BlastingState.IDLE) {
                be.startBootup();
            } else {
                be.abort();
            }
        }
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return state.getValue(STATE) == BlastCoreState.COOLING;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BlastCoreBlockEntity(pos, state);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        switch (state.getValue(STATE)) {
            case COOLING ->
                    emitCoreFire(random.nextIntBetweenInclusive(2, 4), ParticleTypes.SMOKE, level, pos, state, random);
            case ACTIVE_FIRE ->
                    emitCoreFire(random.nextIntBetweenInclusive(1, 3), ParticleTypes.FLAME, level, pos, state, random);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        return !(level.getBlockEntity(pos) instanceof BlastCoreBlockEntity be)
                ? InteractionResult.CONSUME : be.openMenu(player, pos)
                ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
    }

    public BlockState getStateForPlacement(BlockPlaceContext context) {
        boolean isShifting = context.getPlayer() != null && context.getPlayer().isShiftKeyDown();
        Direction facing = isShifting ? context.getHorizontalDirection() : context.getHorizontalDirection().getOpposite();
        return this.defaultBlockState().setValue(FACING, facing)
                .setValue(POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    @SuppressWarnings("unchecked")
    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        return (BlockEntityTicker<T>) BlastCoreBlockEntity.getTicker();
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        if (state.getValue(STATE).isActive()) {
            entity.hurt(level.damageSources().hotFloor(), 1.0F);
        }
    }

    public enum BlastCoreState implements AutoStringRepresentable {
        INACTIVE,
        COOLING,
        ACTIVE_FIRE;

        public boolean isActive() {
            return this != INACTIVE;
        }
    }
}
