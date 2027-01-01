package net.plat12.essenceofminecraft.mixin.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static net.plat12.essenceofminecraft.util.DynamicVegetationUtils.*;


@Mixin(LeavesBlock.class)
public class LeavesBlockMixin {

    @Inject(method = "isRandomlyTicking", at = @At("HEAD"), cancellable = true)
    private void eomc$removeDistanceCheck(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (!state.getValue(LeavesBlock.PERSISTENT)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "randomTick", at = @At("HEAD"))
    protected void eomc$growFromLeaves(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        if (ModConfig.World.Vegetation.SAPLINGS.getAsBoolean() && shouldGrowThisTick(level, pos, 0.01)) {
            tryPlantSaplingFromLeaf(level, pos, state);
        }
        if (ModConfig.World.Vegetation.LEAF_LITTER.getAsBoolean() && shouldGrowThisTick(level, pos, 0.08)) {
            tryPlaceLeafLitter(level, pos, state);
        }
    }
}
