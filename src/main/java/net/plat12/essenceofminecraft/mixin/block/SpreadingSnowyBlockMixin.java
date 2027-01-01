package net.plat12.essenceofminecraft.mixin.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.GrassBlock;
import net.minecraft.world.level.block.SpreadingSnowyBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static net.plat12.essenceofminecraft.util.DynamicVegetationUtils.tryGrowVegetation;

@Mixin(SpreadingSnowyBlock.class)
public class SpreadingSnowyBlockMixin {

    @Inject(method = "randomTick", at = @At("HEAD"))
    protected void eomc$growVegetation(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        if (state.getBlock() instanceof GrassBlock) {
            tryGrowVegetation(level, pos);

        }
    }
}
