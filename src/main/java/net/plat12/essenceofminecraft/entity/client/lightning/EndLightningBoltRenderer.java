package net.plat12.essenceofminecraft.entity.client.lightning;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.entity.entities.EndLightningBoltEntity;
import org.joml.Matrix4fc;

import java.util.ArrayList;
import java.util.List;

public class EndLightningBoltRenderer extends EntityRenderer<EndLightningBoltEntity, EndLightningBoltRenderState> {

    public static final int BOLT_COLOR = 0x96D0A4;

    private static final double[] JOINT_DISTANCES = {1.0, 1.0, 0.68, 0.16, 0.0};
    private static final double[] JOINT_HEIGHTS = {0.0, 42.0, 80.0, 60.0, 0.0};
    private static final int BONES = JOINT_HEIGHTS.length - 1;
    private static final int SEGMENTS_PER_BONE = 14;
    private static final int RENDER_PASSES = 6;
    private static final float BASE_THICKNESS = 0.15F;
    private static final float OUTER_ALPHA = 0.2F;
    private static final float INNER_ALPHA = 0.3F;
    private static final int INNER_PASS_THRESHOLD = 3;

    public EndLightningBoltRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    private static List<Bolt> createBolts(EndLightningBoltRenderState state) {
        RandomSource random = RandomSource.createThreadLocalInstance(state.seed);
        Vec3 origin = state.voidOrigin;
        Vec3 side = new Vec3(-origin.z, 0, origin.x).normalize();

        Vec3[] joints = new Vec3[BONES + 1];
        for (int i = 0; i <= BONES; i++) {
            double height = i == 0 ? origin.y : JOINT_HEIGHTS[i];
            joints[i] = new Vec3(origin.x * JOINT_DISTANCES[i], height, origin.z * JOINT_DISTANCES[i]);
            if (i > 0 && i < BONES) {
                joints[i] = joints[i].add(randomOffset(random, 2.0));
            }
        }

        int segments = BONES * SEGMENTS_PER_BONE;
        List<Vec3> points = new ArrayList<>(segments + 1);
        float[] widths = new float[segments + 1];
        for (int i = 0; i <= segments; i++) {
            int bone = Math.min(i / SEGMENTS_PER_BONE, BONES - 1);
            float along = (i - bone * SEGMENTS_PER_BONE) / (float) SEGMENTS_PER_BONE;
            boolean atJoint = i % SEGMENTS_PER_BONE == 0;
            points.add(joints[bone].lerp(joints[bone + 1], along).add(randomOffset(random, atJoint ? 0.0 : 0.9)));
            widths[i] = getFingerWidth(bone, along, i / (float) segments);
        }

        float length = state.reach * segments;
        List<Bolt> bolts = new ArrayList<>();
        bolts.add(new Bolt(points, widths, length, side));
        for (int knuckle = 1; knuckle < BONES; knuckle++) {
            for (int i = 0; i < 3; i++) {
                bolts.add(createSpark(joints[knuckle], length - knuckle * SEGMENTS_PER_BONE, side, random));
            }
        }
        return bolts;
    }

    private static float getFingerWidth(int bone, float along, float progress) {
        float width = Mth.lerp(progress, 5.0F, 2.6F);
        boolean nearKnuckle = along < 0.5F ? bone > 0 : bone < BONES - 1;
        if (nearKnuckle) {
            float closeness = Math.abs(2.0F * along - 1.0F);
            width *= 1.0F + 0.6F * closeness * closeness * closeness * closeness;
        }
        if (bone == BONES - 1) {
            width *= 1.0F - 0.85F * along * along;
        }
        return width;
    }

    private static Bolt createSpark(Vec3 start, float length, Vec3 side, RandomSource random) {
        int segments = random.nextIntBetweenInclusive(2, 4);
        Vec3 direction = randomOffset(random, 1.0).normalize();
        List<Vec3> points = new ArrayList<>(segments + 1);
        float[] widths = new float[segments + 1];
        Vec3 point = start;
        for (int i = 0; i <= segments; i++) {
            points.add(point);
            widths[i] = 0.7F * (1.0F - i / (float) (segments + 1));
            point = point.add(direction.scale(3.5)).add(randomOffset(random, 1.5));
        }
        return new Bolt(points, widths, length, side);
    }

    private static Vec3 randomOffset(RandomSource random, double amount) {
        return new Vec3(
                (random.nextDouble() * 2.0 - 1.0) * amount,
                (random.nextDouble() * 2.0 - 1.0) * amount,
                (random.nextDouble() * 2.0 - 1.0) * amount);
    }

    private static void drawBolt(Matrix4fc pose, VertexConsumer buffer, Bolt bolt, float thickness, float alpha) {
        int segments = bolt.points.size() - 1;
        Vec3[] previousCorners = null;
        for (int i = 0; i <= segments; i++) {
            float excess = i - bolt.length;
            if (excess >= 1.0F) break;

            Vec3 point = bolt.points.get(i);
            Vec3 direction = bolt.points.get(Math.min(i + 1, segments)).subtract(bolt.points.get(Math.max(i - 1, 0)));
            if (excess > 0.0F && i > 0) {
                point = point.lerp(bolt.points.get(i - 1), excess);
            }
            Vec3[] corners = getCorners(point, direction, bolt.side, thickness * bolt.widths[i]);
            if (previousCorners != null) {
                for (int side = 0; side < 4; side++) {
                    int next = (side + 1) % 4;
                    addVertex(pose, buffer, previousCorners[side], alpha);
                    addVertex(pose, buffer, corners[side], alpha);
                    addVertex(pose, buffer, corners[next], alpha);
                    addVertex(pose, buffer, previousCorners[next], alpha);
                }
            }
            previousCorners = corners;
        }
    }

    private static Vec3[] getCorners(Vec3 point, Vec3 direction, Vec3 side, float width) {
        Vec3 u = side.scale(width);
        Vec3 v = direction.cross(side).normalize().scale(width);
        return new Vec3[]{point.add(u).add(v), point.subtract(u).add(v), point.subtract(u).subtract(v), point.add(u).subtract(v)};
    }

    private static void addVertex(Matrix4fc pose, VertexConsumer buffer, Vec3 position, float alpha) {
        buffer.addVertex(pose, (float) position.x, (float) position.y, (float) position.z)
                .setColor(
                        ((BOLT_COLOR >> 16) & 0xFF) / 255.0F,
                        ((BOLT_COLOR >> 8) & 0xFF) / 255.0F, (BOLT_COLOR & 0xFF) / 255.0F, alpha);
    }

    @Override
    public EndLightningBoltRenderState createRenderState() {
        return new EndLightningBoltRenderState();
    }

    @Override
    public void extractRenderState(EndLightningBoltEntity entity, EndLightningBoltRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.seed = entity.seed;
        state.voidOrigin = entity.getVoidOrigin().subtract(entity.position());
        state.reach = entity.getReach();
    }

    @Override
    protected boolean affectedByCulling(EndLightningBoltEntity entity) {
        return false;
    }

    @Override
    public void submit(EndLightningBoltRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        List<Bolt> bolts = createBolts(state);
        submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, buffer) -> {
            for (int pass = 0; pass < RENDER_PASSES; pass++) {
                float thickness = BASE_THICKNESS * (pass + 1);
                float alpha = pass < INNER_PASS_THRESHOLD ? OUTER_ALPHA : INNER_ALPHA;
                for (Bolt bolt : bolts) {
                    drawBolt(pose.pose(), buffer, bolt, thickness, alpha);
                }
            }
        });
    }

    private record Bolt(List<Vec3> points, float[] widths, float length, Vec3 side) {
    }
}
