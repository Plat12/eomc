package net.plat12.essenceofminecraft.block.blocks.functional.redstone;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.block.blocks.OrientableBlock;
import net.plat12.essenceofminecraft.data.gen.advancement.ModAdvancements;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

import static net.plat12.essenceofminecraft.util.ModUtils.redstoneSignal;

public class ShatterplateBlock extends OrientableBlock {

    private static final int CRUSH_STEPS = 10;
    public static final int MAX_PROGRESS = CRUSH_STEPS - 1;
    public static final IntegerProperty PROGRESS = IntegerProperty.create("progress", 0, MAX_PROGRESS);
    private static final int IDLE_CHECK_TICKS = 3;

    public ShatterplateBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(PROGRESS, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(PROGRESS);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide() && !oldState.is(this)) {
            level.scheduleTick(pos, this, IDLE_CHECK_TICKS);
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, @Nullable Orientation orientation, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, orientation, movedByPiston);
        if (!level.isClientSide()) {
            level.scheduleTick(pos, this, IDLE_CHECK_TICKS);
            if (hasPistonBehind(state, level, pos)) {
                level.neighborChanged(getPistonPos(state, pos), this, null);
            }
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockPos target = pos.relative(state.getValue(FACING));
        if (!isPressing(state, level, pos) || !isCrushable(level, target)) {
            level.scheduleTick(pos, this, IDLE_CHECK_TICKS);
            setProgress(state, level, pos, 0);
            return;
        }

        level.scheduleTick(pos, this, 1);
        int progress = state.getValue(PROGRESS);
        if (level.getGameTime() % getTicksPerStep(level, target) == 0) {
            progress++;
        }
        if (progress > MAX_PROGRESS) {
            setProgress(state, level, pos, 0);
            crushBlock(level, pos, target);
            return;
        }

        setProgress(state, level, pos, progress);
        if (level.getGameTime() % 4 == 0) {
            playCrackEffects(level, target, state.getValue(FACING).getAxis());
        }
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
        return redstoneSignal((double) state.getValue(PROGRESS) / MAX_PROGRESS);
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
        Containers.updateNeighboursAfterDestroy(state, level, pos);
        if (state.getValue(PROGRESS) > 0) {
            showCracks(state, level, pos, 0);
        }
    }

    private static BlockPos getPistonPos(BlockState state, BlockPos pos) {
        return pos.relative(state.getValue(FACING).getOpposite());
    }

    private static boolean hasPistonBehind(BlockState state, Level level, BlockPos pos) {
        BlockState piston = level.getBlockState(getPistonPos(state, pos));
        return piston.getBlock() instanceof PistonBaseBlock && piston.getValue(FACING) == state.getValue(FACING);
    }

    private boolean isPressing(BlockState state, ServerLevel level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        BlockState oppositePlate = level.getBlockState(pos.relative(facing, 2));
        return hasPistonBehind(state, level, pos)
                && oppositePlate.getBlock() instanceof ShatterplateBlock
                && oppositePlate.getValue(FACING) == facing.getOpposite()
                && getNeighborSignal(level, getPistonPos(state, pos), facing);
    }

    private static boolean isCrushable(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return !state.isAir() && !(state.getBlock() instanceof LiquidBlock) && state.getDestroySpeed(level, pos) >= 0;
    }

    private static int getTicksPerStep(ServerLevel level, BlockPos target) {
        float hardness = level.getBlockState(target).getDestroySpeed(level, target);
        double ticks = hardness * 2f / CRUSH_STEPS / ModConfig.Machines.SHATTERPLATE_SPEED.getAsDouble();
        return Math.clamp(Math.round(ticks), 1, 200);
    }

    private void setProgress(BlockState state, ServerLevel level, BlockPos pos, int progress) {
        if (state.getValue(PROGRESS) == progress) return;
        level.setBlock(pos, state.setValue(PROGRESS, progress), Block.UPDATE_CLIENTS);
        level.updateNeighbourForOutputSignal(pos, this);
        showCracks(state, level, pos, progress);
    }

    private static void showCracks(BlockState state, ServerLevel level, BlockPos pos, int progress) {
        int breakerId = pos.hashCode() | Integer.MIN_VALUE;
        level.destroyBlockProgress(breakerId, pos.relative(state.getValue(FACING)), progress - 1);
    }

    private static void playCrackEffects(ServerLevel level, BlockPos target, Direction.Axis pressAxis) {
        BlockState state = level.getBlockState(target);
        BlockSoundSet soundSet = state.getSounds(level, target, null);
        SoundHelper.sound(soundSet.hitSound()).at(target).withVolume((soundSet.volume() + 1) / 2)
                .withPitch(soundSet.pitch() * 0.5f).play(level);

        BlockParticleOption particle = new BlockParticleOption(ParticleTypes.BLOCK, state);
        for (Direction side : Direction.values()) {
            if (side.getAxis() == pressAxis) continue;
            Vec3 origin = Vec3.atCenterOf(target).relative(side, 0.55);
            level.sendParticles(particle, origin.x, origin.y, origin.z, 6,
                    side.getStepX() == 0 ? 0.25 : 0, side.getStepY() == 0 ? 0.25 : 0, side.getStepZ() == 0 ? 0.25 : 0, 0.05);
        }
    }

    private void crushBlock(ServerLevel level, BlockPos pos, BlockPos target) {
        List<BlockParticleOption> particles = new ArrayList<>();
        particles.add(new BlockParticleOption(ParticleTypes.BLOCK, ModBlocks.HAMMERBLEND.get().defaultBlockState()));
        particles.add(new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(target)));
        for (BlockParticleOption particle : particles) {
            for (int i = 0; i < 35; i++) {
                double offsetX = level.getRandom().nextGaussian() * 0.2;
                double offsetY = level.getRandom().nextGaussian() * 0.2;
                double offsetZ = level.getRandom().nextGaussian() * 0.2;
                level.sendParticles(particle,
                        target.getX() + offsetX + 0.5,
                        target.getY() + offsetY + 0.5,
                        target.getZ() + offsetZ + 0.5, 5, 0, 0, 0, 0.2);
            }
        }

        level.destroyBlock(target, true);
        ModAdvancements.grantCriteriaInRange(target, level, 16, "use_shatterplate");
        SoundHelper.sound(ModSounds.SHATTERPLATE_SMASH).at(target)
                .withVolume(0.6f + level.getRandom().nextFloat() * 0.4f).withPitch(0.4f, 0.8f).play(level);
        level.updateNeighborsAt(pos, this);
    }

    private boolean getNeighborSignal(Level level, BlockPos pos, Direction p_direction) {
        Direction[] directions = Direction.values();
        for (Direction direction : directions) {
            if (direction != p_direction && level.hasSignal(pos.relative(direction), direction)) {
                return true;
            }
        }
        return level.hasSignal(pos, Direction.DOWN) || level.hasSignal(pos.above(), Direction.UP);
    }


}
