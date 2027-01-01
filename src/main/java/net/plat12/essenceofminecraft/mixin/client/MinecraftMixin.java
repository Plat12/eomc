package net.plat12.essenceofminecraft.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.util.ClientUtils;
import net.plat12.essenceofminecraft.util.ModUtils;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftMixin {

    @Shadow
    public @Nullable LocalPlayer player;

    @ModifyReturnValue(method = "showOnlyReducedInfo", at = @At("RETURN"))
    private boolean eomc$hideDebugInfoInSurvival(boolean original) {
        return original || this.player != null && ModConfig.World.HIDE_DEBUG_INFO.getAsBoolean()
                && !this.player.isCreative() && !this.player.isSpectator();
    }

    @Inject(method = "disconnectFromWorld", at = @At("HEAD"))
    private void eomc$takePanorama(CallbackInfo ci) {
        ClientUtils.takePanorama();
    }

    @Inject(method = "disconnectFromWorld", at = @At("TAIL"))
    private void eomc$reloadPanorama(CallbackInfo ci) {
        try {
            Thread.sleep(100L);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            ((ModUtils.CubeMapAccessor) Minecraft.getInstance().gameRenderer.guiRenderer.cubeMap)
                    .eomc$reloadCustomTextures(Minecraft.getInstance().getTextureManager());
        }
    }
}
