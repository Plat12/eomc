package net.plat12.essenceofminecraft.mixin.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.ParticleUtils;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.UntintedParticleLeavesBlock;
import net.plat12.essenceofminecraft.particle.ModParticles;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(UntintedParticleLeavesBlock.class)
public class UntintedParticleLeavesBlockMixin {


    @Inject(method = "spawnFallingLeavesParticle", at = @At("HEAD"), cancellable = true)
    private void eomc$replaceLeafParticle(Level level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        ci.cancel();
        Block block = level.getBlockState(pos).getBlock();
        ParticleOptions particle = ColorParticleOption.create(ModParticles.IMPROVED_TINTED_LEAVES.get(), -9399763);
        if (block == Blocks.CHERRY_LEAVES) {
            particle = ModParticles.IMPROVED_CHERRY_LEAVES.get();
        } else if (block == Blocks.PALE_OAK_LEAVES) {
            particle = ModParticles.IMPROVED_PALE_OAK_LEAVES.get();
        } else if (block == Blocks.AZALEA_LEAVES) {
            particle = ColorParticleOption.create(ModParticles.AZALEA_LEAVES.get(), -9399763);
        } else if (block == Blocks.FLOWERING_AZALEA_LEAVES) {
            particle = ModParticles.FLOWERING_AZALEA_LEAVES.get();
        } else if (block == Blocks.RED_POPLAR_LEAVES) {
            particle = ColorParticleOption.create(ModParticles.POPLAR_LEAVES.get(), 0xFFD43C2F);
        } else if (block == Blocks.ORANGE_POPLAR_LEAVES) {
            particle = ColorParticleOption.create(ModParticles.POPLAR_LEAVES.get(), 0xFFED7D1A);
        } else if (block == Blocks.YELLOW_POPLAR_LEAVES) {
            particle = ColorParticleOption.create(ModParticles.POPLAR_LEAVES.get(), 0xFFFFC424);
        }
        ParticleUtils.spawnParticleBelow(level, pos, random, particle);


    }

}
