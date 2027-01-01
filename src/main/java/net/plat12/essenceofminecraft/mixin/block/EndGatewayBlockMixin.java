package net.plat12.essenceofminecraft.mixin.block;


import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EndGatewayBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.plat12.essenceofminecraft.util.ModUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EndGatewayBlock.class)
public abstract class EndGatewayBlockMixin {


    @Inject(method = "animateTick", at = @At("HEAD"))
    protected void eomc$addPortalEffects(BlockState state, Level level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        ModUtils.endPortalAnimateTick(level, state, pos, random);
    }


}

