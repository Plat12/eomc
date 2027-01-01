package net.plat12.essenceofminecraft.mixin.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.util.ParticleUtils;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TintedParticleLeavesBlock;
import net.plat12.essenceofminecraft.particle.ModParticles;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TintedParticleLeavesBlock.class)
public class TintedParticleLeavesBlockMixin {
    @Inject(method = "spawnFallingLeavesParticle", at = @At("HEAD"), cancellable = true)
    private void eomc$replaceLeafParticle(Level level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        ci.cancel();
        Block block = level.getBlockState(pos).getBlock();
        ParticleOptions particle;
        if (block == Blocks.BIRCH_LEAVES) {
            particle = ModParticles.BIRCH_LEAVES.get();
        } else {
            ParticleType<ColorParticleOption> type = ModParticles.IMPROVED_TINTED_LEAVES.get();
            if (block == Blocks.ACACIA_LEAVES) {
                type = ModParticles.ACACIA_LEAVES.get();
            } else if (block == Blocks.JUNGLE_LEAVES) {
                type = ModParticles.JUNGLE_LEAVES.get();
            } else if (block == Blocks.MANGROVE_LEAVES) {
                type = ModParticles.MANGROVE_LEAVES.get();
            } else if (block == Blocks.SPRUCE_LEAVES) {
                type = ModParticles.SPRUCE_LEAVES.get();
            }
            particle = ColorParticleOption.create(type, level.getClientLeafTintColor(pos));
        }
        ParticleUtils.spawnParticleBelow(level, pos, random, particle);


    }
}
