package net.plat12.essenceofminecraft.mixin.block;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.EndPortalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.util.ModUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static net.plat12.essenceofminecraft.util.EndSpawnPlatformUtils.createCustomPlatform;

@Mixin(EndPortalBlock.class)
public abstract class EndPortalBlockMixin {


    @Inject(method = "animateTick", at = @At("HEAD"))
    protected void eomc$addPortalEffects(BlockState state, Level level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        ModUtils.endPortalAnimateTick(level, state, pos, random);
    }

    @ModifyExpressionValue(
            method = "getPortalDestination",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/server/level/ServerLevel;END_SPAWN_POINT:Lnet/minecraft/core/BlockPos;"
            )
    )
    private BlockPos eomc$moveEndSpawn(BlockPos original) {
        return ModConfig.Progression.End.getSpawn();
    }

    @WrapOperation(
            method = "getPortalDestination",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/levelgen/feature/EndPlatformFeature;createEndPlatform(Lnet/minecraft/world/level/ServerLevelAccessor;Lnet/minecraft/core/BlockPos;Z)V"
            )
    )
    private void eomc$createCustomEndPlatform(ServerLevelAccessor level, BlockPos pos, boolean dropBlocks, Operation<Void> original) {
        createCustomPlatform(level, pos, dropBlocks);
    }
}
