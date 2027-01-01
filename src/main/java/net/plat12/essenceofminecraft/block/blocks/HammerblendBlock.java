package net.plat12.essenceofminecraft.block.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.payload.servertoclient.BulkParticlePacket;

public class HammerblendBlock extends FallingBlock {

    public static final int[] FULLY_OPEN = {0, 1, 2, 3};

    public HammerblendBlock(Properties p_53205_) {
        super(p_53205_);
    }

    private static final Direction[] DUST_SIDES = {
            Direction.NORTH,
            Direction.SOUTH,
            Direction.WEST,
            Direction.EAST
    };

    @Override
    protected void falling(FallingBlockEntity entity) {
        entity.setHurtsEntities(1.5F, 30);
    }

    @Override
    public DamageSource getFallDamageSource(Entity entity) {
        return entity.damageSources().anvil(entity);
    }


    @Override
    public void onLand(Level level, BlockPos pos, BlockState state, BlockState replaceableState, FallingBlockEntity fallingBlock) {
        super.onLand(level, pos, state, replaceableState, fallingBlock);

        if (level instanceof ServerLevel serverLevel) {
            SoundHelper.sound(ModSounds.HAMMERBLEND_SLAM).at(pos).withPitch(0.5f).play(level);
            SoundHelper.sound(ModSounds.HAMMERBLEND_CLANG).at(pos).withPitch(0.5f).play(level);

            int[] openSides = new int[4];
            int openCount = 0;
            for (int i = 0; i < DUST_SIDES.length; i++) {
                Direction dir = DUST_SIDES[i];
                BlockPos neighborPos = pos.relative(dir);
                BlockState neighbor = level.getBlockState(neighborPos);
                if (!neighbor.isFaceSturdy(level, neighborPos, dir.getOpposite())) {
                    openSides[openCount++] = i;
                }
            }

            final boolean enclosed = openCount == 0;
            if (enclosed) {
                openSides = FULLY_OPEN;
                openCount = 4;
            }

            RandomSource random = level.getRandom();
            final double bx = pos.getX();
            final double by = pos.getY();
            final double bz = pos.getZ();
            final double py = enclosed ? by + 1.0 : by;

            int baseCount = Mth.floor(Mth.lerp(Math.min(fallingBlock.time, 40) / 40f, 0, 96));
            int particleCount = baseCount + random.nextIntBetweenInclusive(-2, 2);
            particleCount = Math.max(1, particleCount);

            BulkParticlePacket particles = BulkParticlePacket.create(particleCount);
            for (int i = 0; i < particleCount; i++) {
                int side = openSides[random.nextInt(openCount)];
                double u = random.nextDouble();
                double face = side & 1;
                double dir = face == 0 ? -1.0 : 1.0;
                double outward = 0.03 + random.nextDouble() * 0.06;
                double vy = 0.05 + random.nextDouble() * 0.10;

                double px, pz, vx, vz;
                if (side < 2) {
                    px = bx + u;
                    pz = bz + face + dir * 0.05;
                    vx = 0;
                    vz = dir * outward;
                } else {
                    px = bx + face + dir * 0.05;
                    pz = bz + u;
                    vx = dir * outward;
                    vz = 0;
                }

                particles.add(ParticleTypes.DUST_PLUME, px, py, pz, vx, vy, vz);
            }
            particles.submit(serverLevel, Vec3.atCenterOf(pos));
        }
    }

    @Override
    public int getDustColor(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos) {
        return 0x666060;
    }
}
