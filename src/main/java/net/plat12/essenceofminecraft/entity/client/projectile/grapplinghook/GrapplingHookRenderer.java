package net.plat12.essenceofminecraft.entity.client.projectile.grapplinghook;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.entity.entities.projectile.GrapplingHookProjectile;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;

public class GrapplingHookRenderer extends EntityRenderer<GrapplingHookProjectile, GrapplingHookRenderState> {
    private static final Identifier TEXTURE_LOCATION = modIdentifier("textures/entity/grappling_hook.png");
    private static final Identifier CHAIN_TEXTURE = Identifier.withDefaultNamespace("textures/block/chain.png");
    private final GrapplingHookModel model;

    public GrapplingHookRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.model = new GrapplingHookModel(ctx.bakeLayer(GrapplingHookModel.LAYER_LOCATION));
    }

    @Override
    public void submit(GrapplingHookRenderState renderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState) {
        if (renderState.chainStart != null && renderState.chainEnd != null) {
            renderChain(renderState, poseStack, submitNodeCollector, cameraRenderState);
        }

        poseStack.pushPose();
        poseStack.rotateDegrees(Axis.YP, renderState.yRot - 90.0F);
        poseStack.rotateDegrees(Axis.ZP, renderState.xRot + 90.0F);

        this.model.setupAnim(renderState);
        submitNodeCollector.submitModel(
                this.model,
                renderState,
                poseStack,
                RenderTypes.entityCutout(TEXTURE_LOCATION),
                renderState.lightCoords,
                OverlayTexture.NO_OVERLAY,
                renderState.outlineColor
        );

        poseStack.popPose();

        super.submit(renderState, poseStack, submitNodeCollector, cameraRenderState);
    }

    private void renderChain(GrapplingHookRenderState renderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState) {
        Vec3 entityPos = new Vec3(renderState.x, renderState.y, renderState.z);
        Vec3 start = renderState.chainStart.subtract(entityPos);
        Vec3 end = renderState.chainEnd.subtract(entityPos);

        Vec3 delta = end.subtract(start);
        double length = delta.length();

        if (length < 0.01) return;

        Vec3 direction = delta.normalize();

        poseStack.pushPose();

        poseStack.translate(start.x, start.y, start.z);

        float yaw = (float) Math.toDegrees(Math.atan2(direction.x, direction.z));
        float pitch = (float) Math.toDegrees(Math.asin(-direction.y));

        poseStack.rotateDegrees(Axis.YP, -yaw);
        poseStack.rotateDegrees(Axis.XP, pitch);

        float chainRotation = (renderState.age + renderState.partialTick) * 0.1f;

        submitNodeCollector.submitCustomGeometry(poseStack,
                RenderTypes.entityCutout(CHAIN_TEXTURE),
                (vertexConsumer, pose) -> {
                    float chainWidth = 3.0f / 32.0f;
                    float texRepeat = (float) length;

                    float textureSize = 16.0f;

                    float firstQuadU1 = 0.0f / textureSize;
                    float firstQuadU2 = 2.0f / textureSize;
                    float firstQuadV1 = 0.0f / textureSize;
                    float firstQuadV2 = 15.0f / textureSize;

                    float secondQuadU1 = 3.0f / textureSize;
                    float secondQuadU2 = 5.0f / textureSize;
                    float secondQuadV1 = 0.0f / textureSize;
                    float secondQuadV2 = 15.0f / textureSize;

                    float cos1 = Mth.cos(chainRotation) * chainWidth;
                    float sin1 = Mth.sin(chainRotation) * chainWidth;

                    renderChainQuad(pose, vertexConsumer,
                            -cos1, 0, -sin1,
                            -cos1, (float) length, -sin1,
                            cos1, (float) length, sin1,
                            cos1, 0, sin1,
                            firstQuadU1, firstQuadV1, firstQuadU2, firstQuadV2, texRepeat,
                            0, 0, 1, renderState.lightCoords);

                    float cos2 = Mth.cos(chainRotation + (float) Math.PI / 2f) * chainWidth;
                    float sin2 = Mth.sin(chainRotation + (float) Math.PI / 2f) * chainWidth;

                    renderChainQuad(pose, vertexConsumer,
                            -cos2, 0, -sin2,
                            -cos2, (float) length, -sin2,
                            cos2, (float) length, sin2,
                            cos2, 0, sin2,
                            secondQuadU1, secondQuadV1, secondQuadU2, secondQuadV2, texRepeat,
                            1, 0, 0, renderState.lightCoords);
                }
        );

        poseStack.popPose();
    }

    private void renderChainQuad(VertexConsumer consumer, PoseStack.Pose pose,
                                 float x1, float y1, float z1,
                                 float x2, float y2, float z2,
                                 float x3, float y3, float z3,
                                 float x4, float y4, float z4,
                                 float u1, float v1, float u2, float v2, float texRepeat,
                                 float normalX, float normalY, float normalZ,
                                 int packedLight) {
        float scaledV2 = v1 + (v2 - v1) * texRepeat;

        addChainVertex(consumer, pose, x1, y1, z1, u1, v1, normalX, normalY, normalZ, packedLight);
        addChainVertex(consumer, pose, x2, y2, z2, u1, scaledV2, normalX, normalY, normalZ, packedLight);
        addChainVertex(consumer, pose, x3, y3, z3, u2, scaledV2, normalX, normalY, normalZ, packedLight);

        addChainVertex(consumer, pose, x3, y3, z3, u2, scaledV2, normalX, normalY, normalZ, packedLight);
        addChainVertex(consumer, pose, x4, y4, z4, u2, v1, normalX, normalY, normalZ, packedLight);
        addChainVertex(consumer, pose, x1, y1, z1, u1, v1, normalX, normalY, normalZ, packedLight);
    }

    private void addChainVertex(VertexConsumer consumer, PoseStack.Pose pose,
                                float x, float y, float z, float u, float v,
                                float normalX, float normalY, float normalZ,
                                int packedLight) {
        consumer.addVertex(pose, x, y, z)
                .setColor(255, 255, 255, 255)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(packedLight)
                .setNormal(pose, normalX, normalY, normalZ);
    }

    @Override
    public void extractRenderState(GrapplingHookProjectile entity, GrapplingHookRenderState renderState, float partialTick) {
        super.extractRenderState(entity, renderState, partialTick);
        renderState.xRot = entity.getXRot(partialTick);
        renderState.yRot = entity.getYRot(partialTick);
        renderState.shake = entity.shakeTime - partialTick;
        renderState.chainStart = entity.getChainStart();
        renderState.chainEnd = entity.getChainEnd();
        renderState.partialTick = partialTick;
        renderState.age = entity.tickCount;
    }

    @Override
    public GrapplingHookRenderState createRenderState() {
        return new GrapplingHookRenderState();
    }

}