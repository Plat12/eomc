package net.plat12.essenceofminecraft.particle.particles;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.particle.particles.options.SplineParticleOption;
import net.plat12.essenceofminecraft.util.spline.SplineGenerator;

import java.util.List;

public class SplineParticle extends SingleQuadParticle {

    public static final int CURSE = 0xfc5454;

    private static final int BASE_SPRITE_CHANGE_INTERVAL = 8;
    private final SplineGenerator splineGenerator;
    private final List<Vec3> path;
    private final int totalLifetime;
    private final SpriteSet sprites;
    protected int nextSpriteChange;
    protected int ticksSinceLastSpriteChange = 0;

    public SplineParticle(ClientLevel level, SpriteSet sprites, SplineGenerator splineGenerator, List<Vec3> path, double speed) {
        super(level, path.getFirst().x, path.getFirst().y, path.getFirst().z, sprites.get(level.getRandom()));
        this.sprites = sprites;
        this.splineGenerator = splineGenerator;
        this.totalLifetime = (int) Math.clamp(Math.ceil(SplineGenerator.getPathLength(path) / speed), 1, 1200);
        this.lifetime = totalLifetime;
        this.path = path;

        initializeSpriteAnimation(level.getRandom());

        initializeParticleProperties();
    }

    protected void initializeSpriteAnimation(RandomSource random) {
        int variance = BASE_SPRITE_CHANGE_INTERVAL / 2;
        this.nextSpriteChange = BASE_SPRITE_CHANGE_INTERVAL + random.nextInt(variance * 2 + 1) - variance;
        this.nextSpriteChange = Math.max(1, this.nextSpriteChange);
        this.ticksSinceLastSpriteChange = 0;
    }

    private void initializeParticleProperties() {
        this.setSize(0.1f, 0.1f);
        this.gravity = 0.0f;
        this.hasPhysics = false;

        this.quadSize = 0.1f;
        this.rCol = 1.0f;
        this.gCol = 1.0f;
        this.bCol = 1.0f;

        this.alpha = 0;
    }

    @Override
    public void tick() {
        updateSplineMovement();

        updateSpriteAnimation();

        updateVisualEffects();


        super.tick();
    }

    private void updateSpriteAnimation() {
        this.ticksSinceLastSpriteChange++;

        if (this.ticksSinceLastSpriteChange >= this.nextSpriteChange) {
            this.setSprite(this.sprites.get(this.level.getRandom()));

            this.ticksSinceLastSpriteChange = 0;

            int variance = BASE_SPRITE_CHANGE_INTERVAL / 2;
            this.nextSpriteChange = BASE_SPRITE_CHANGE_INTERVAL +
                    this.level.getRandom().nextInt(variance * 2 + 1) - variance;
            this.nextSpriteChange = Math.max(1, this.nextSpriteChange);
        }
    }

    private void updateSplineMovement() {
        if (path.size() < 2) {
            this.xd = 0;
            this.yd = 0;
            this.zd = 0;
            return;
        }

        Vec3 targetPosition;

        double nextProgress = Math.min(1.0, (double) (this.age + 1) / (double) this.totalLifetime);

        if (nextProgress >= 1.0) {
            targetPosition = path.getLast();
        } else {
            targetPosition = splineGenerator.interpolateSpline(path, nextProgress);
        }

        this.xd = targetPosition.x - this.x;
        this.yd = targetPosition.y - this.y;
        this.zd = targetPosition.z - this.z;
    }

    private void updateVisualEffects() {
        double progress = (double) this.age / (double) this.totalLifetime;

        float fadeTicks = Math.clamp(this.totalLifetime / 4, 1, 6);
        int ticksToNearestEnd = Math.min(this.age, this.totalLifetime - this.age);
        this.alpha = 0.8f * Math.min(1, ticksToNearestEnd / fadeTicks);

        float sizeMultiplier = 1.0f - (float) progress * 0.3f;
        this.quadSize = 0.1f * sizeMultiplier;
    }


    @Override
    protected Layer getLayer() {
        return Layer.TRANSLUCENT;
    }

    @Override
    protected int getLightCoords(float partialTick) {
        return 0xF000F0;
    }


    public record BasicFactory(SpriteSet sprites) implements ParticleProvider<SplineParticleOption> {

        @Override
        public Particle createParticle(SplineParticleOption option, ClientLevel clientLevel, double x, double y, double z,
                                       double dx, double dy, double dz, RandomSource randomSource) {
            return SplineEmitter.create(clientLevel, sprites, new Vec3(x, y, z), option, 0xffffff);
        }
    }


    public record CurseFactory(SpriteSet sprites) implements ParticleProvider<SplineParticleOption> {

        @Override
        public Particle createParticle(SplineParticleOption option, ClientLevel clientLevel, double x, double y, double z,
                                       double dx, double dy, double dz, RandomSource randomSource) {
            return SplineEmitter.create(clientLevel, sprites, new Vec3(x, y, z), option, CURSE);
        }
    }

}
