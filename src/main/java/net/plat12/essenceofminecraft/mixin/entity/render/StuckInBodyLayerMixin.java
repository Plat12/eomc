package net.plat12.essenceofminecraft.mixin.entity.render;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.ArrowLayer;
import net.minecraft.client.renderer.entity.layers.StuckInBodyLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.plat12.essenceofminecraft.util.RenderingUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(StuckInBodyLayer.class)
public abstract class StuckInBodyLayerMixin {

    @WrapOperation(
            method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/AvatarRenderState;FF)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/layers/StuckInBodyLayer;submitStuckItem(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;IFFFI)V"
            )
    )
    private void eomc$submitItemModel(
            StuckInBodyLayer<?, ?> instance, PoseStack poseStack, SubmitNodeCollector nodeCollector, int packedLight,
            float x, float y, float z, int outlineColor, Operation<Void> original,
            @Local(argsOnly = true) AvatarRenderState state
    ) {
        ItemStackRenderState itemState = state.getRenderData(RenderingUtils.ARROW_ITEM);
        if (!(instance instanceof ArrowLayer) || itemState == null) {
            original.call(instance, poseStack, nodeCollector, packedLight, x, y, z, outlineColor);
            return;
        }

        float distance = Mth.sqrt(x * x + z * z);
        float yRotation = (float) (Math.atan2(x, z) * 180.0F / Math.PI);
        float xRotation = (float) (Math.atan2(y, distance) * 180.0F / Math.PI);

        poseStack.rotateDegrees(Axis.YP, yRotation - 90.0F);
        poseStack.rotateDegrees(Axis.ZP, xRotation);
        poseStack.rotateDegrees(Axis.ZP, 225);

        itemState.submit(poseStack, nodeCollector, packedLight, OverlayTexture.NO_OVERLAY, outlineColor);
    }
}
