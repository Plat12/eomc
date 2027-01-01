package net.plat12.essenceofminecraft.entity.client.projectile.bouncingball;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.entity.entities.projectile.BouncingBallProjectile;


public class BouncingBallRenderer extends EntityRenderer<BouncingBallProjectile, BouncingBallRenderState> {
    private final BouncingBallModel model;

    public BouncingBallRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new BouncingBallModel(context.bakeLayer(BouncingBallModel.LAYER_LOCATION));

    }


    @Override
    public void submit(BouncingBallRenderState renderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState) {
        poseStack.pushPose();

        poseStack.translate(0.0F, 0.5F, 0.0F);
        poseStack.scale(-0.5F, -0.5F, 0.5F);

        Identifier texture = EssenceOfMinecraft.modIdentifier(renderState.isGlowball
                ? "textures/entity/bouncing_ball_glowing.png" : "textures/entity/bouncing_ball.png");
        int lightToUse = renderState.isGlowball ? 15728880 : renderState.lightCoords;
        submitNodeCollector.submitModel(
                this.model,
                renderState,
                poseStack,
                RenderTypes.entityCutout(texture),
                lightToUse,
                OverlayTexture.NO_OVERLAY,
                renderState.outlineColor
        );

        poseStack.popPose();
        super.submit(renderState, poseStack, submitNodeCollector, cameraRenderState);
    }

    @Override
    public BouncingBallRenderState createRenderState() {
        return new BouncingBallRenderState();
    }

    @Override
    public void extractRenderState(BouncingBallProjectile entity, BouncingBallRenderState renderState, float partialTick) {
        super.extractRenderState(entity, renderState, partialTick);
        renderState.isGlowball = entity.isGlowball();
    }


}