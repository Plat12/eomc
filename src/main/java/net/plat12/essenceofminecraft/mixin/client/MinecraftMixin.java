package net.plat12.essenceofminecraft.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.util.ClientUtils;
import net.plat12.essenceofminecraft.util.ModUtils;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

@Mixin(Minecraft.class)
public class MinecraftMixin {

    @Shadow
    public @Nullable LocalPlayer player;

    @Unique
    private final List<CompletableFuture<Void>> eomc$panoramaSaves = new ArrayList<>();

    @ModifyReturnValue(method = "showOnlyReducedInfo", at = @At("RETURN"))
    private boolean eomc$hideDebugInfoInSurvival(boolean original) {
        return original || this.player != null && ModConfig.World.HIDE_DEBUG_INFO.getAsBoolean()
                && !this.player.isCreative() && !this.player.isSpectator();
    }

    @Inject(method = "disconnectFromWorld", at = @At("HEAD"))
    private void eomc$takePanorama(CallbackInfo ci) {
        this.eomc$panoramaSaves.clear();
        ClientUtils.takePanorama();
    }

    @WrapOperation(method = "grabPanoramixScreenshot", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Screenshot;grab(Ljava/io/File;Ljava/lang/String;Lcom/mojang/blaze3d/pipeline/RenderTarget;ILjava/util/function/Consumer;)V"))
    private void eomc$submitEachPanoramaSide(File folder, String fileName, RenderTarget target, int downscaleFactor, Consumer<Component> callback, Operation<Void> original) {
        CompletableFuture<Void> save = new CompletableFuture<>();
        this.eomc$panoramaSaves.add(save);
        Consumer<Component> trackedCallback = message -> {
            callback.accept(message);
            save.complete(null);
        };
        original.call(folder, fileName, target, downscaleFactor, trackedCallback);
        RenderSystem.getDevice().createCommandEncoder().submit();
    }

    @Inject(method = "disconnectFromWorld", at = @At("TAIL"))
    private void eomc$reloadPanorama(CallbackInfo ci) {
        CompletableFuture.allOf(this.eomc$panoramaSaves.toArray(CompletableFuture[]::new))
                .completeOnTimeout(null, 5, TimeUnit.SECONDS)
                .join();
        ((ModUtils.CubeMapAccessor) Minecraft.getInstance().gameRenderer.guiRenderer.cubeMap)
                .eomc$reloadCustomTextures(Minecraft.getInstance().getTextureManager());
    }
}
