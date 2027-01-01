package net.plat12.essenceofminecraft.mixin.entity.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.plat12.essenceofminecraft.util.RenderingUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ArrowRenderer.class)
public abstract class ArrowRendererMixin {

    @Inject(
            method = "submit(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void eomc$submitItemModel(
            EntityRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState par4, CallbackInfo ci
    ) {
        if (!(state instanceof ArrowRenderState s)) return;
        ItemStackRenderState itemState = s.getRenderData(RenderingUtils.ARROW_ITEM);
        if (itemState == null || itemState.isEmpty()) return;

        pose.pushPose();

        pose.rotateDegrees(Axis.YP, s.yRot - 90.0F);
        pose.rotateDegrees(Axis.ZP, s.xRot);

        pose.rotateDegrees(Axis.ZP, 225);
        pose.rotateDegrees(Axis.XP, 180);
        pose.rotateDegrees(Axis.ZP, 90);


        itemState.submit(
                pose,
                collector,
                state.lightCoords,
                OverlayTexture.NO_OVERLAY,
                state.outlineColor
        );

        pose.popPose();
        ci.cancel();
    }
}
