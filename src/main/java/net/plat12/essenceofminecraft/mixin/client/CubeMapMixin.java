package net.plat12.essenceofminecraft.mixin.client;


import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.CubeMap;
import net.minecraft.client.renderer.texture.*;
import net.minecraft.resources.Identifier;
import net.plat12.essenceofminecraft.util.ModUtils;
import net.plat12.essenceofminecraft.util.payload.ClientStorage;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.nio.file.Files;
import java.nio.file.Path;


@Mixin(CubeMap.class)
public class CubeMapMixin implements ModUtils.CubeMapAccessor {
    private TextureResources eomc$customTexture = null;
    private boolean eomc$customTextureLoaded = false;
    private boolean eomc$lastUsingCustom = false;

    @Shadow
    @Final
    private Identifier location;

    @Inject(method = "registerTextures", at = @At("TAIL"))
    private void eomc$loadTextures(TextureManager textureManager, CallbackInfo ci) {
        eomc$loadCustomTexture();
    }

    @Redirect(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/texture/TextureManager;getTexture(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/texture/TextureHandle;"
            )
    )
    private TextureHandle eomc$useCustomTexture(TextureManager instance, Identifier id) {
        boolean usingCustom = ClientStorage.usingCustomPanorama();

        if (usingCustom && eomc$customTextureLoaded && eomc$customTexture != null) {
            return eomc$customTexture;
        }

        return instance.getTexture(id);
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void eomc$reloadOnSettingChange(float rotXInDegrees, float rotYInDegrees, CallbackInfo ci) {
        boolean currentUsingCustom = ClientStorage.usingCustomPanorama();
        if (currentUsingCustom != eomc$lastUsingCustom) {
            eomc$lastUsingCustom = currentUsingCustom;
            if (currentUsingCustom) {
                eomc$reloadCustomTextures(ModUtils.MC.get().getTextureManager());
            }
        }
    }

    private void eomc$loadCustomTexture() {
        eomc$cleanupCustomTexture();
        eomc$customTextureLoaded = false;

        boolean allSidesExist = true;
        for (int i = 0; i < 6; i++) {
            String fileName = "panorama_" + i + ".png";
            Path filePath = ModUtils.ACTUAL_DIRECTORY.resolve(fileName);
            if (!Files.exists(filePath)) {
                allSidesExist = false;
                break;
            }
        }

        if (!allSidesExist) {
            return;
        }

        try {
            NativeImage[] sides = new NativeImage[6];
            int width = -1;
            int height = -1;

            for (int i = 0; i < 6; i++) {
                String fileName = "panorama_" + i + ".png";
                Path filePath = ModUtils.ACTUAL_DIRECTORY.resolve(fileName);

                NativeImage image = NativeImage.read(Files.newInputStream(filePath));
                sides[i] = image;

                if (width == -1) {
                    width = image.getWidth();
                    height = image.getHeight();
                } else if (image.getWidth() != width || image.getHeight() != height) {
                    for (NativeImage side : sides) {
                        if (side != null) side.close();
                    }
                    return;
                }
            }

            NativeImage combinedImage = new NativeImage(width, height * 6, false);

            int[] sideOrder = {1, 3, 5, 4, 0, 2};
            for (int k = 0; k < 6; k++) {
                int sourceIndex = sideOrder[k];
                sides[sourceIndex].copyRect(combinedImage, 0, 0, 0, k * height, width, height, false, true);
            }

            for (NativeImage side : sides) {
                side.close();
            }

            try (TextureContents contents = new TextureContents(combinedImage, null)) {
                eomc$customTexture = new CubemapTextureProvider().createTexture(contents, this.location);
            }
            eomc$customTextureLoaded = true;

        } catch (Exception e) {
            eomc$customTextureLoaded = false;
            eomc$cleanupCustomTexture();
        }
    }

    private void eomc$cleanupCustomTexture() {
        if (eomc$customTexture != null) {
            try {
                eomc$customTexture.close();
            } catch (Exception e) {
            }
            eomc$customTexture = null;
        }
    }

    @Override
    public void eomc$reloadCustomTextures(TextureManager textureManager) {
        try {
            eomc$loadCustomTexture();
        } catch (Exception e) {
            eomc$customTextureLoaded = false;
            eomc$cleanupCustomTexture();
        }
    }

    @Override
    public boolean eomc$hasCustomTextures() {
        return eomc$customTextureLoaded && eomc$customTexture != null;
    }
}