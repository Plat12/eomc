package net.plat12.essenceofminecraft.particle.particles.cube;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public class CubicSmokeParticle extends CubeParticle {
    private static final float MIN_START_SIZE = 0.05f;
    private static final float START_SIZE_RANGE = 0.05f;
    private static final float MIN_END_SIZE = 0.5f;
    private static final float END_SIZE_RANGE = 1f;

    private static final float MIN_START_ALPHA = 0.4f;
    private static final float START_ALPHA_RANGE = 0.3f;
    private static final float END_ALPHA = 0.0f;

    private static final float MIN_START_BRIGHTNESS = 0.65f;
    private static final float START_BRIGHTNESS_RANGE = 0.25f;
    private static final float MIN_END_BRIGHTNESS = 0.06f;
    private static final float END_BRIGHTNESS_RANGE = 0.03f;

    private static final int MIN_LIFETIME = 20 * 16;
    private static final int LIFETIME_RANGE = 20 * 20;

    private static final float MIN_GRAVITY = -0.003f;
    private static final float GRAVITY_RANGE = 0.001f;
    private static final float FRICTION = 0.96f;


    private static final float SPEED_VARIATION = 0.01f;
    private static final float TURBULENCE_STRENGTH = 0.005f;
    private static final int TURBULENCE_INTERVAL = 3;

    private static final float SIZE_EASE_POWER = 2.0f;
    private static final float ALPHA_EASE_POWER = 1.5f;

    private final float startSize;
    private final float endSize;
    private final float startAlpha;
    private final float endAlpha;
    private final float startBrightness;
    private final float endBrightness;


    public CubicSmokeParticle(ClientLevel level, double x, double y, double z,
                              double xSpeed, double ySpeed, double zSpeed, TextureAtlasSprite sprite) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed, sprite);

        this.hasPhysics = true;

        this.startSize = MIN_START_SIZE + this.random.nextFloat() * START_SIZE_RANGE;
        this.endSize = MIN_END_SIZE + this.random.nextFloat() * END_SIZE_RANGE;
        this.quadSize = this.startSize;

        this.startAlpha = MIN_START_ALPHA + this.random.nextFloat() * START_ALPHA_RANGE;
        this.endAlpha = END_ALPHA;
        this.alpha = this.startAlpha;

        this.startBrightness = MIN_START_BRIGHTNESS + this.random.nextFloat() * START_BRIGHTNESS_RANGE;
        this.endBrightness = MIN_END_BRIGHTNESS + this.random.nextFloat() * END_BRIGHTNESS_RANGE;
        this.rCol = this.startBrightness;
        this.gCol = this.startBrightness;
        this.bCol = this.startBrightness;

        this.lifetime = MIN_LIFETIME + this.random.nextInt(LIFETIME_RANGE);

        this.gravity = MIN_GRAVITY - this.random.nextFloat() * GRAVITY_RANGE;
        this.friction = FRICTION;


        this.xd = xSpeed + (this.random.nextFloat() - 0.5f) * SPEED_VARIATION;
        this.yd = ySpeed + (this.random.nextFloat() - 0.5f) * SPEED_VARIATION;
        this.zd = zSpeed + (this.random.nextFloat() - 0.5f) * SPEED_VARIATION;
    }


    @Override
    public void tick() {

        quadSizeo = quadSize;
        alphao = alpha;
        rColo = rCol;
        bColo = bCol;
        gColo = gCol;
        float ageProgress = (float) this.age / (float) this.lifetime;

        float easeProgress = (float) (1.0f - Math.pow(1.0f - ageProgress, SIZE_EASE_POWER));

        this.quadSize = Mth.lerp(easeProgress, this.startSize, this.endSize);

        float alphaProgress = (float) Math.pow(ageProgress, ALPHA_EASE_POWER);
        this.alpha = Mth.lerp(alphaProgress, this.startAlpha, this.endAlpha);

        float brightness = Mth.lerp(ageProgress, this.startBrightness, this.endBrightness);
        this.rCol = brightness;
        this.gCol = brightness;
        this.bCol = brightness;

        if (this.age % TURBULENCE_INTERVAL == 0) {
            this.xd += (this.random.nextFloat() - 0.5f) * TURBULENCE_STRENGTH;
            this.zd += (this.random.nextFloat() - 0.5f) * TURBULENCE_STRENGTH;
        }


        if (this.alpha <= 0.001f) {
            this.remove();
            return;
        }
        super.tick();
    }

    public record Factory(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level,
                                       double x, double y, double z,
                                       double xSpeed, double ySpeed, double zSpeed, RandomSource random) {
            return new CubicSmokeParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, sprites.first());
        }


    }


}
