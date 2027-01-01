package net.plat12.essenceofminecraft.block.blocks.functional.redstone;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.sounds.SoundEvent;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;

import java.util.function.Supplier;

public class CopperModulatorBlock extends Block {

    public static final IntegerProperty POWER = BlockStateProperties.POWER;
    protected static final VoxelShape SHAPE = Block.box(0.0F, 0.0F, 0.0F, 16.0F, 2.0F, 16.0F);

    public CopperModulatorBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(POWER, 0));
    }

    @Override
    public void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWER);

    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos blockpos = pos.below();
        return this.canSurviveOn(level, blockpos, level.getBlockState(blockpos));
    }

    public boolean canSurviveOn(LevelReader level, BlockPos pos, BlockState state) {
        return state.isFaceSturdy(level, pos, Direction.UP, SupportType.RIGID);
    }

    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(POWER) != 0) {
            int power = state.getValue(POWER);

            int particleCount = power / 5 + 1;
            for (int i = 0; i < particleCount; i++) {
                double d0 = (double) pos.getX() + random.nextDouble();
                double d1 = (double) pos.getY() + 0.4 + random.nextDouble() * 0.6;
                double d2 = (double) pos.getZ() + random.nextDouble();

                float f = power / 5f;
                if (random.nextBoolean()) {
                    f = -5.0F;
                }

                f /= 16.0F;

                double d3 = (random.nextDouble() - 0.5) * f;
                double d4 = (random.nextDouble() - 0.5) * f;

                level.addParticle(DustParticleOptions.REDSTONE, d0 + d3, d1 - 0.5, d2 + d4, 0.0F, 0.0F, 0.0F);
            }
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
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide()) {
            int power = state.getValue(POWER);
            Supplier<SoundEvent> sound;
            if (!player.isShiftKeyDown()) {
                power = (power + 1) % 16;
                sound = ModSounds.COPPER_COMPONENT_ON;
            } else {
                power = (power - 1 + 16) % 16;
                sound = ModSounds.COPPER_COMPONENT_OFF;
            }
            double minPitch = 0.3D;
            double maxPitch = 2D;
            double pitch = minPitch + (maxPitch - minPitch) * (double) power / 15.0D;
            level.setBlockAndUpdate(pos, state.setValue(POWER, power));
            SoundHelper.sound(sound).at(pos).withPitch((float) pitch).play(level);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(POWER);
    }
}
