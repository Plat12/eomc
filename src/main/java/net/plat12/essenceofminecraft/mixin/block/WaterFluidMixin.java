package net.plat12.essenceofminecraft.mixin.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.WaterFluid;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static net.plat12.essenceofminecraft.util.ModUtils.getHeat;

@Mixin(WaterFluid.class)
public class WaterFluidMixin {

    @Inject(method = "animateTick", at = @At("HEAD"))
    private void eomc$animateBoiling(Level level, BlockPos pos, FluidState state, RandomSource random, CallbackInfo ci) {
        BlockPos above = pos.above();
        BlockState aboveState = level.getBlockState(above);
        if (!aboveState.getFluidState().isEmpty() || aboveState.isCollisionShapeFullBlock(level, above)) return;

        int heat = eomc$getHeatAround(level, pos);
        if (heat <= 0) return;

        if (random.nextInt(20) == 0) {
            SoundHelper.sound(heat >= 8 ? ModSounds.COPPER_POT_BOIL_STRONG.get() : ModSounds.COPPER_POT_BOIL.get())
                    .at(pos).withVolume(0.6F).withPitch(0.8F, 1.2F).play(level);
        }

        double surfaceY = pos.getY() + state.getOwnHeight();
        eomc$addSurfaceParticles(level, pos, surfaceY, ParticleTypes.BUBBLE_POP, Math.min(1 + heat / 3, 8), 0, random);
        eomc$addSurfaceParticles(level, pos, surfaceY, ParticleTypes.WHITE_SMOKE, Math.min(heat / 2, 3), 0.02, random);
        if (heat >= 4 && random.nextInt(3) == 0) {
            ParticleOptions smoke = heat >= 20 ? ParticleTypes.CAMPFIRE_SIGNAL_SMOKE
                    : heat >= 14 ? ParticleTypes.CAMPFIRE_COSY_SMOKE
                    : heat >= 8 ? ParticleTypes.LARGE_SMOKE : ParticleTypes.SMOKE;
            eomc$addSurfaceParticles(level, pos, surfaceY, smoke, 1, 0.06, random);
        }
    }

    @Unique
    private static void eomc$addSurfaceParticles(Level level, BlockPos pos, double surfaceY, ParticleOptions particle,
                                                 int count, double upwardSpeed, RandomSource random) {
        for (int i = 0; i < count; i++) {
            level.addParticle(particle, pos.getX() + 0.05 + random.nextDouble() * 0.9, surfaceY,
                    pos.getZ() + 0.05 + random.nextDouble() * 0.9, 0, upwardSpeed * (0.8 + random.nextDouble() * 0.4), 0);
        }
    }

    @Unique
    private static int eomc$getHeatAround(Level level, BlockPos pos) {
        double heat = 0;
        for (BlockPos source : BlockPos.betweenClosed(pos.offset(-2, -2, -2), pos.offset(2, 1, 2))) {
            double distanceSquared = source.distSqr(pos);
            if (distanceSquared > 5) continue;
            int sourceHeat = getHeat(level.getBlockState(source));
            if (sourceHeat > 0) {
                heat += sourceHeat * (1 - Math.sqrt(distanceSquared) * 0.25);
            }
        }
        return (int) Math.ceil(heat);
    }
}
