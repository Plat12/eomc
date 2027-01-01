package net.plat12.essenceofminecraft.mixin.client;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.plat12.essenceofminecraft.util.ModUtils;
import net.plat12.essenceofminecraft.util.RenderingUtils;
import net.plat12.essenceofminecraft.util.payload.ClientStorage;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix3f;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static net.plat12.essenceofminecraft.util.ModUtils.floatInRange;


@Mixin(SkyRenderer.class)
public class SkyRendererMixin {
    private static final float[][] BASE_COLORS = {
            {1.0f, 1.0f, 1.0f},
            {0.651f, 0.749f, 0.961f},
            {0.906f, 0.298f, 0.235f},
            {0.973f, 0.882f, 0.639f},
            {1.0f, 0.498f, 0.196f}
    };
    private static final int BASE_WORLD_SIZE = 25000;
    @Unique
    private long eomc$starSeed;
    @Unique
    private double eomc$starObserverX;
    @Unique
    private double eomc$starObserverZ;
    @Mutable
    @Shadow
    private int starIndexCount;

    @Mutable
    @Shadow
    private GpuBuffer starBuffer;

    private static float eomc$varyColor(float baseValue, RandomSource random) {
        float variation = (random.nextFloat() - 0.5f) * 0.1f;
        return Math.clamp(baseValue + variation, 0.0f, 1.0f);
    }

    private static float[] eomc$getRandomStarColor(RandomSource random) {
        float rand = random.nextFloat();
        float[] baseColor;
        if (rand < 0.494f) {
            baseColor = BASE_COLORS[0];
        } else if (rand < 0.735f) {
            baseColor = BASE_COLORS[1];
        } else if (rand < 0.838f) {
            baseColor = BASE_COLORS[2];
        } else if (rand < 0.931f) {
            baseColor = BASE_COLORS[3];
        } else {
            baseColor = BASE_COLORS[4];
        }
        return new float[]{
                eomc$varyColor(baseColor[0], random),
                eomc$varyColor(baseColor[1], random),
                eomc$varyColor(baseColor[2], random)
        };
    }

    private GpuBuffer eomc$createStarGpuBuffer(long seed, double playerX, double playerZ) {
        this.eomc$starSeed = seed;
        this.eomc$starObserverX = playerX;
        this.eomc$starObserverZ = playerZ;

        GpuBuffer gpuBuffer;
        try (ByteBufferBuilder bytebufferbuilder = new ByteBufferBuilder(
                DefaultVertexFormat.POSITION_COLOR.getVertexSize() * 1500 * 4)) {
            BufferBuilder bufferbuilder = new BufferBuilder(bytebufferbuilder, PrimitiveTopology.QUADS, DefaultVertexFormat.POSITION_COLOR);
            eomc$generateStarVertices(bufferbuilder, seed, playerX, playerZ);

            try (MeshData meshdata = bufferbuilder.buildOrThrow()) {
                this.starIndexCount = meshdata.drawState().indexCount();
                gpuBuffer = RenderSystem.getDevice().createBuffer(
                        () -> "Stars vertex buffer",
                        GpuBuffer.USAGE_VERTEX,
                        meshdata.vertexBuffer()
                );
            }
        }

        return gpuBuffer;
    }

    private void eomc$generateStarVertices(VertexConsumer consumer, long seed, double observerX, double observerZ) {
        RandomSource random = RandomSource.create(seed);
        int worldSizeOffset = BASE_WORLD_SIZE / 3;
        int starCount = random.nextIntBetweenInclusive(800, 2000);
        int worldSize = random.nextIntBetweenInclusive(
                BASE_WORLD_SIZE - worldSizeOffset, BASE_WORLD_SIZE + worldSizeOffset);
        Matrix3f rotation = eomc$computeSkyRotationMatrix(observerX, observerZ, worldSize);

        for (int starIndex = 0; starIndex < starCount; ++starIndex) {
            float dirX = random.nextFloat() * 2.0F - 1.0F;
            float dirY = random.nextFloat() * 2.0F - 1.0F;
            float dirZ = random.nextFloat() * 2.0F - 1.0F;
            float starSize = 0.15F + random.nextFloat() * 0.1F;
            float dirLengthSquared = Mth.lengthSquared(dirX, dirY, dirZ);
            if (!(dirLengthSquared <= 0.010000001F) && !(dirLengthSquared >= 1.0F)) {

                Vector3f starDirection = new Vector3f(dirX, dirY, dirZ).normalize(100.0F);
                starDirection.mul(rotation);

                float rotationAngle = (float) (random.nextDouble() * Math.PI * 2.0);
                Matrix3f orientationMatrix = new Matrix3f()
                        .rotateTowards(new Vector3f(starDirection).negate(), new Vector3f(0.0F, 1.0F, 0.0F))
                        .rotateZ(-rotationAngle);

                float[] starColor = eomc$getRandomStarColor(random);
                float starBrightness = floatInRange(0.95F, 1.0F, random);
                starColor[0] *= starBrightness;
                starColor[1] *= starBrightness;
                starColor[2] *= starBrightness;

                if (consumer instanceof BufferBuilder bufferBuilder) {
                    bufferBuilder.addVertex((new Vector3f(starSize, -starSize, 0.0F)).mul(orientationMatrix).add(starDirection))
                            .setColor(starColor[0], starColor[1], starColor[2], starBrightness);
                    bufferBuilder.addVertex((new Vector3f(starSize, starSize, 0.0F)).mul(orientationMatrix).add(starDirection))
                            .setColor(starColor[0], starColor[1], starColor[2], starBrightness);
                    bufferBuilder.addVertex((new Vector3f(-starSize, starSize, 0.0F)).mul(orientationMatrix).add(starDirection))
                            .setColor(starColor[0], starColor[1], starColor[2], starBrightness);
                    bufferBuilder.addVertex((new Vector3f(-starSize, -starSize, 0.0F)).mul(orientationMatrix).add(starDirection))
                            .setColor(starColor[0], starColor[1], starColor[2], starBrightness);
                }
            }
        }
    }

    private @NotNull Matrix3f eomc$computeSkyRotationMatrix(double observerX, double observerZ,
                                                       int worldSize) {
        Matrix3f rotation = new Matrix3f();

        float longitudeRotation = (float) Math.toRadians((observerX / worldSize) * 360.0);
        float latitudeRotation = (float) Math.toRadians((-observerZ / ((double) worldSize / 2)) * 90.0);

        rotation.rotationY(longitudeRotation);
        rotation.rotateX(latitudeRotation);
        return rotation;
    }

    @Redirect(
            method = "<init>",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/SkyRenderer;buildStars()Lcom/mojang/renderpearl/api/buffers/GpuBuffer;"
            )
    )
    private GpuBuffer eomc$buildCustomStars(SkyRenderer instance) {
        return this.eomc$createStarGpuBuffer(ClientStorage.FALLBACK_SEED, 0, 0);
    }


    @Redirect(
            method = "renderStars",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/pipeline/RenderPipelines;sky(Lnet/minecraft/client/renderer/pipeline/RenderPipelines$SkyParameters;)Lcom/mojang/blaze3d/pipeline/RenderPipeline;"
            )
    )
    private RenderPipeline eomc$useColoredStarsPipeline(RenderPipelines.SkyParameters parameters) {
        return RenderingUtils.COLORED_STARS;
    }

    @Inject(
            method = "prepare",
            at = @At("HEAD")
    )
    private void eomc$rebuildStars(SkyRenderState state, CallbackInfo ci) {
        Player player = ModUtils.MC.getPlayer();
        if (player == null || state.starBrightness <= 0.0F) return;
        long currentSeed = ClientStorage.getSeed();
        if (currentSeed == this.eomc$starSeed
                && Mth.lengthSquared(player.getX() - this.eomc$starObserverX, player.getZ() - this.eomc$starObserverZ)
                < 4) return;

        GpuBuffer oldBuffer = this.starBuffer;
        this.starBuffer = this.eomc$createStarGpuBuffer(currentSeed, player.getX(), player.getZ());
        oldBuffer.close();
    }
}
