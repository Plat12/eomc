package net.plat12.essenceofminecraft.mixin.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.NyliumBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static net.plat12.essenceofminecraft.util.DynamicVegetationUtils.tryGrowNylium;

@Mixin(NyliumBlock.class)
public class NyliumBlockMixin {

    @Inject(method = "randomTick", at = @At("TAIL"))
    private void eomc$growNylium(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        if (level.getBlockState(pos).is(state.getBlock())) {
            tryGrowNylium(level, pos, state);
        }
    }
}
