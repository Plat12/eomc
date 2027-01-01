package net.plat12.essenceofminecraft.util;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.datafixers.util.Pair;
import com.mojang.math.Axis;
import com.mojang.renderpearl.api.pipeline.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.rendertype.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.plat12.essenceofminecraft.effect.effects.ZappedEffect;
import net.plat12.essenceofminecraft.enchantment.EnchantmentUtils;
import org.joml.Matrix4f;

import java.util.Optional;
import java.util.function.Consumer;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;

public class RenderingUtils {
    public static final RenderPipeline COLORED_STARS = RenderPipeline
            .builder(RenderPipelines.GLOBALS_SNIPPET)
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withLocation("pipeline/colored_stars")
            .withVertexShader("core/position_color")
            .withFragmentShader("core/position_color")
            .withColorTargetState(new ColorTargetState(Optional.of(BlendFunction.OVERLAY), ColorTargetState.WRITE_ALL))
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .build();
    public static final RenderPipeline FRACTURE_GLINT_PIPELINE = RenderPipeline
            .builder(RenderPipelines.MATRICES_FOG_SNIPPET)
            .withLocation("pipeline/fracture_glint")
            .withVertexShader("core/glint")
            .withFragmentShader("core/glint")
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withCull(false)
            .withColorTargetState(new ColorTargetState(BlendFunction.GLINT))
            .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
            .build();


    private static final TextureTransform FRACTURE_GLINT_TEXTURING = new TextureTransform(
            "fracture_glint_texturing",
            () -> {
                long millis = (long) (Util.getMillis()
                        * ModUtils.MC.get().gameRenderer.gameRenderState().optionsRenderState.glintSpeed
                        * 8.0);
                float offset0 = (float) (millis % 110000L) / 110000.0F;
                float offset1 = (float) (millis % 30000L) / 30000.0F;
                Matrix4f matrix = new Matrix4f().translation(-offset0, offset1, 0.0F);
                matrix.rotateZ(0.17453292F).scale(48F);
                return matrix;
            }
    );
    public static final RenderType FRACTURE_GLINT = RenderType.create(
            "fracture_glint",
            RenderSetup.nonOitBuilder(FRACTURE_GLINT_PIPELINE)
                    .withTexture("Sampler0", ItemFeatureRenderer.ENCHANTED_GLINT_ITEM)
                    .setTextureTransform(FRACTURE_GLINT_TEXTURING)
                    .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
                    .createRenderSetup()
    );
    public static final ContextKey<Integer> TINT_COLOR = contextKey("tint_color");
    public static final ContextKey<ItemStackRenderState> ARROW_ITEM = contextKey("arrow_item");



    public static void poseAction(PoseStack pose, Consumer<PoseStack> action) {
        pose.pushPose();
        action.accept(pose);
        pose.popPose();
    }


    public static void setupPose(PoseStack pose, Vec3 pos, Vec3 rot) {
        pose.translate(pos);
        pose.rotateDegrees(Axis.XP, (float) rot.x);
        pose.rotateDegrees(Axis.YP, (float) rot.y);
        pose.rotateDegrees(Axis.ZP, (float) rot.z);
    }



    public static <T> ContextKey<T> contextKey(String name) {
        return new ContextKey<>(modIdentifier(name));
    }

    public static void renderFracture(SubmitCustomGeometryEvent event) {
        Minecraft mc = ModUtils.MC.get();
        if (!(mc.hitResult instanceof BlockHitResult result)) return;
        Player player = mc.player;
        if (player == null) return;
        Level level = mc.level;
        Direction face = result.getDirection();
        Optional<Pair<Vec3, Vec3>> fractureOpt = EnchantmentUtils.getFractureArea(level, result.getBlockPos(), face,
                player.getItemInHand(InteractionHand.MAIN_HAND), player);
        if (fractureOpt.isEmpty()) return;
        Pair<Vec3, Vec3> fracture = fractureOpt.get();
        Vec3 lowerCorner = fracture.getFirst();
        Vec3 upperCorner = fracture.getSecond();

        Vec3 camPos = event.getLevelRenderState().cameraRenderState.pos;

        double x0 = lowerCorner.x - camPos.x;
        double y0 = lowerCorner.y - camPos.y;
        double z0 = lowerCorner.z - camPos.z;
        double x1 = upperCorner.x - camPos.x;
        double y1 = upperCorner.y - camPos.y;
        double z1 = upperCorner.z - camPos.z;

        Direction.Axis axis = face.getAxis();
        event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), FRACTURE_GLINT, (pose, consumer) -> {
            for (float[] v : buildQuadVerts(axis, (float) x0, (float) y0, (float) z0, (float) x1, (float) y1, (float) z1)) {
                addVertex(consumer, pose.pose(), v, axis);
            }
        });
    }

    private static void addVertex(VertexConsumer consumer, Matrix4f mat, float[] v, Direction.Axis axis) {
        float u, w;
        switch (axis) {
            case X -> {
                u = v[1] * 0.0078125f;
                w = v[2] * 0.0078125f;
            }
            case Y -> {
                u = v[0] * 0.0078125f;
                w = v[2] * 0.0078125f;
            }
            case Z -> {
                u = v[0] * 0.0078125f;
                w = v[1] * 0.0078125f;
            }
            default -> {
                u = 0;
                w = 0;
            }
        }
        consumer.addVertex(mat, v[0], v[1], v[2])
                .setColor(1f, 1f, 1f, 1f)
                .setUv(u, w);
    }

    private static float[][] buildQuadVerts(Direction.Axis axis,
                                            float x0, float y0, float z0,
                                            float x1, float y1, float z1) {
        return switch (axis) {
            case X -> new float[][]{
                    {x0, y0, z0},
                    {x0, y0, z1},
                    {x0, y1, z1},
                    {x0, y1, z0}
            };
            case Y -> new float[][]{
                    {x0, y0, z0},
                    {x1, y0, z0},
                    {x1, y0, z1},
                    {x0, y0, z1}
            };
            case Z -> new float[][]{
                    {x0, y0, z0},
                    {x1, y0, z0},
                    {x1, y1, z0},
                    {x0, y1, z0}
            };
        };
    }

    public static void renderZappedLine(ZappedEffect.ZappedLine line, SubmitCustomGeometryEvent event) {
        if (!line.isValid()) return;

        PoseStack poseStack = event.getPoseStack();
        Vec3 cameraPos = event.getLevelRenderState().cameraRenderState.pos;

        float partialTick = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true);
        Vec3 start = line.start(partialTick).subtract(cameraPos);
        Vec3 end = line.end(partialTick).subtract(cameraPos);


        Vec3 beamVector = end.subtract(start);
        float beamLength = (float) beamVector.length();

        if (beamLength < 0.01f) return;

        poseStack.pushPose();


        poseStack.translate(start.x, start.y, start.z);


        Vec3 normalizedBeam = beamVector.normalize();
        float f1 = (float) Math.acos(normalizedBeam.y);
        float f2 = ((float) Math.PI / 2F) - (float) Math.atan2(normalizedBeam.z, normalizedBeam.x);
        poseStack.rotateDegrees(Axis.YP, f2 * (180F / (float) Math.PI));
        poseStack.rotateDegrees(Axis.XP, f1 * (180F / (float) Math.PI));


        int renderTick = Minecraft.getInstance().gui.hud.getGuiTicks();
        event.getSubmitNodeCollector().submitCustomGeometry(poseStack,
                RenderTypes.entityCutout(modIdentifier("textures/entity/zapped_beam.png")),
                (pose, consumer) -> renderZappedBeam(pose, consumer, beamLength, partialTick, renderTick));

        poseStack.popPose();
    }

    private static void renderZappedBeam(PoseStack.Pose pose, VertexConsumer vertexConsumer, float length, float partialTicks, int renderTick) {
        float gameTime = (renderTick + partialTicks);
        float animationTime = gameTime * 0.05f * -1.5f;

        float innerRadius = 0.2f;
        float outerRadius = 0.282f;

        float angle1 = animationTime + 2.3561945f;
        float angle2 = animationTime + ((float) Math.PI / 4f);
        float angle3 = animationTime + 3.926991f;
        float angle4 = animationTime + 5.4977875f;

        float x1 = Mth.cos(angle1) * outerRadius;
        float z1 = Mth.sin(angle1) * outerRadius;
        float x2 = Mth.cos(angle2) * outerRadius;
        float z2 = Mth.sin(angle2) * outerRadius;
        float x3 = Mth.cos(angle3) * outerRadius;
        float z3 = Mth.sin(angle3) * outerRadius;
        float x4 = Mth.cos(angle4) * outerRadius;
        float z4 = Mth.sin(angle4) * outerRadius;

        float ix1 = Mth.cos(animationTime + (float) Math.PI) * innerRadius;
        float iz1 = Mth.sin(animationTime + (float) Math.PI) * innerRadius;
        float ix2 = Mth.cos(animationTime + 0.0f) * innerRadius;
        float iz2 = Mth.sin(animationTime + 0.0f) * innerRadius;
        float ix3 = Mth.cos(animationTime + ((float) Math.PI / 2f)) * innerRadius;
        float iz3 = Mth.sin(animationTime + ((float) Math.PI / 2f)) * innerRadius;
        float ix4 = Mth.cos(animationTime + ((float) Math.PI * 1.5f)) * innerRadius;
        float iz4 = Mth.sin(animationTime + ((float) Math.PI * 1.5f)) * innerRadius;

        float scrollOffset = (gameTime * 0.5f) % 1.0f;
        float v1 = -1.0f + scrollOffset;
        float v2 = v1 + length * 2.5f;

        int red = 255, green = 255, blue = 255;

        addBeamVertex(vertexConsumer, pose, ix1, length, iz1, red, green, blue, 0.4999f, v2);
        addBeamVertex(vertexConsumer, pose, ix1, 0.0f, iz1, red, green, blue, 0.4999f, v1);
        addBeamVertex(vertexConsumer, pose, ix2, 0.0f, iz2, red, green, blue, 0.0f, v1);
        addBeamVertex(vertexConsumer, pose, ix2, length, iz2, red, green, blue, 0.0f, v2);

        addBeamVertex(vertexConsumer, pose, ix3, length, iz3, red, green, blue, 0.4999f, v2);
        addBeamVertex(vertexConsumer, pose, ix3, 0.0f, iz3, red, green, blue, 0.4999f, v1);
        addBeamVertex(vertexConsumer, pose, ix4, 0.0f, iz4, red, green, blue, 0.0f, v1);
        addBeamVertex(vertexConsumer, pose, ix4, length, iz4, red, green, blue, 0.0f, v2);

        float outerV = (Mth.floor(gameTime) % 2 == 0) ? 0.5f : 0.0f;
        addBeamVertex(vertexConsumer, pose, x1, length, z1, red, green, blue, 0.5f, outerV + 0.5f);
        addBeamVertex(vertexConsumer, pose, x2, length, z2, red, green, blue, 1.0f, outerV + 0.5f);
        addBeamVertex(vertexConsumer, pose, x4, length, z4, red, green, blue, 1.0f, outerV);
        addBeamVertex(vertexConsumer, pose, x3, length, z3, red, green, blue, 0.5f, outerV);
    }

    private static void addBeamVertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float z,
                                      int red, int green, int blue, float u, float v) {
        consumer.addVertex(pose, x, y, z)
                .setColor(red, green, blue, 255)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(15728880)
                .setNormal(pose, 0.0F, 1.0F, 0.0F);
    }
}
