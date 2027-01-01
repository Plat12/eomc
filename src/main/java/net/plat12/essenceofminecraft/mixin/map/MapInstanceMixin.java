package net.plat12.essenceofminecraft.mixin.map;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.util.map.ClientMapColors;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.resources.MapTextureManager$MapInstance")
public class MapInstanceMixin {

    @Shadow
    private MapItemSavedData data;

    @Shadow
    private boolean requiresUpload;

    @Unique
    private @Nullable BlockStateModelSet eomc$uploadedModels;

    @Inject(method = "updateTextureIfNeeded", at = @At("HEAD"))
    private void eomc$redrawAfterResourceReload(CallbackInfo ci) {
        BlockStateModelSet models = Minecraft.getInstance().getModelManager().getBlockStateModelSet();
        if (eomc$uploadedModels != models) {
            eomc$uploadedModels = models;
            ClientMapColors.clearCachedColors(data, models);
            requiresUpload = true;
        }
    }

    @WrapOperation(
            method = "updateTextureIfNeeded",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/NativeImage;setPixel(III)V")
    )
    private void eomc$drawRealBlockColor(NativeImage image, int x, int y, int mapColor, Operation<Void> original) {
        original.call(image, x, y, ModConfig.World.REAL_MAP_COLORS.getAsBoolean()
                ? ClientMapColors.getPixelColor(data, x, y, mapColor) : mapColor);
    }
}
