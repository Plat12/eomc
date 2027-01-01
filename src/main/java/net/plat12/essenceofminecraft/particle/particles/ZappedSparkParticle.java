package net.plat12.essenceofminecraft.particle.particles;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;


public class ZappedSparkParticle extends SingleQuadParticle {
    public static final int FRAME_COUNT = 6;
    public static final int FRAMETIME_TICKS = 2;
    private final SpriteSet sprites;
    private int frameIndex;
    private int ticksSinceLastFrame;

    public ZappedSparkParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, SpriteSet sprites) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed, sprites.first());
        this.sprites = sprites;


        this.frameIndex = level.getRandom().nextInt(FRAME_COUNT);
        this.ticksSinceLastFrame = 0;

        this.setSprite(sprites.get(frameIndex, FRAME_COUNT - 1));

        this.setColor(1.0F, 1.0F, 1.0F);


        this.hasPhysics = false;

    }

    @Override
    protected Layer getLayer() {
        return Layer.TRANSLUCENT;
    }

    @Override
    public void tick() {
        super.tick();
        this.xd = 0;
        this.yd = 0;
        this.zd = 0;


        ticksSinceLastFrame++;

        if (ticksSinceLastFrame >= FRAMETIME_TICKS) {
            ticksSinceLastFrame = 0;
            frameIndex = (frameIndex + 1) % FRAME_COUNT;
            this.setSprite(sprites.get(frameIndex, FRAME_COUNT - 1));
        }
    }

    @Override
    public int getLightCoords(float partialTick) {
        float f = ((float) this.age + partialTick) / (float) this.lifetime;
        f = Math.clamp(f, 0.0F, 1.0F);
        int i = super.getLightCoords(partialTick);
        int j = i & 255;
        int k = i >> 16 & 255;
        j += (int) (f * 15.0F * 16.0F);
        if (j > 240) {
            j = 240;
        }
        return j | k << 16;
    }


    public record Factory(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level,
                                       double x, double y, double z,
                                       double xSpeed, double ySpeed, double zSpeed, RandomSource randomSource) {
            return new ZappedSparkParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, sprites);
        }
    }
}
