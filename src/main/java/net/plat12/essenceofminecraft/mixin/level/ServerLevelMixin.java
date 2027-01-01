package net.plat12.essenceofminecraft.mixin.level;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.data.gen.tag.ModTags;
import net.plat12.essenceofminecraft.util.map.MapBlocks;
import net.plat12.essenceofminecraft.util.misc.CustomDifficultyInstance;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {

    @Inject(
            method = "getCurrentDifficultyAt",
            at = @At("HEAD"),
            cancellable = true
    )
    private void eomc$useCustomDifficulty(BlockPos pos, CallbackInfoReturnable<DifficultyInstance> cir) {
        cir.setReturnValue(CustomDifficultyInstance.at((ServerLevel) (Object) this, pos, false));
    }

    @ModifyReturnValue(method = "getMapData", at = @At("RETURN"))
    private @Nullable MapItemSavedData eomc$loadMapBlocks(@Nullable MapItemSavedData data, MapId id) {
        if (data instanceof MapBlocks.Holder holder && holder.eomc$getMapBlocks() == null) {
            holder.eomc$setMapBlocks(((ServerLevel) (Object) this).getServer().getDataStorage().computeIfAbsent(MapBlocks.type(id)));
        }
        return data;
    }

    @Inject(method = "setMapData", at = @At("TAIL"))
    private void eomc$saveCopiedMapBlocks(MapId id, MapItemSavedData data, CallbackInfo ci) {
        if (((MapBlocks.Holder) data).eomc$getMapBlocks() instanceof MapBlocks blocks) {
            ((ServerLevel) (Object) this).getServer().getDataStorage().set(MapBlocks.type(id), blocks);
        }
    }

    @Inject(
            method = "playSeededSound(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/core/Holder;Lnet/minecraft/sounds/SoundSource;FFJ)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void eomc$playFakePlayerSoundAtPosition(@Nullable Entity except, Entity sourceEntity, Holder<SoundEvent> sound, SoundSource source,
                                                    float volume, float pitch, long seed, CallbackInfo ci) {
        if (sourceEntity instanceof FakePlayer) {
            ((ServerLevel) (Object) this).playSeededSound(except, sourceEntity.getX(), sourceEntity.getEyeY(), sourceEntity.getZ(),
                    sound, source, volume, pitch, seed);
            ci.cancel();
        }
    }

    @WrapOperation(
            method = "tickChunk",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockState;randomTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)V"
            )
    )
    private void eomc$scaleCropGrowth(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, Operation<Void> original) {
        if (!state.is(ModTags.Blocks.AFFECTED_BY_CROP_GROWTH_MULTIPLIER)) {
            original.call(state, level, pos, random);
            return;
        }
        double multiplier = ModConfig.Progression.Homesteading.CROP_GROWTH_MULTIPLIER.getAsDouble();
        int ticks = Mth.floor(multiplier);
        if (random.nextDouble() < multiplier - ticks) ticks++;
        BlockState current = state;
        for (int i = 0; i < ticks; i++) {
            if (!current.is(state.getBlock()) || !current.isRandomlyTicking()) return;
            original.call(current, level, pos, random);
            current = level.getBlockState(pos);
        }
    }
}
