package net.plat12.essenceofminecraft.particle.particles;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.DripParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.material.Fluids;
import net.plat12.essenceofminecraft.particle.particles.options.ColoredDripParticleOption;


public class ColoredDripParticle extends DripParticle {
    public static final float COLOR_RANDOMNESS = 0.05F;
    public static final float ALPHA_RANDOMNESS = 0.085F;
    protected final SpriteSet sprites;
    protected final int color;
    protected final float alpha;

    public ColoredDripParticle(ClientLevel level, double x, double y, double z,
                               int color, float alpha, SpriteSet sprites) {
        super(level, x, y, z, Fluids.EMPTY, sprites.first());
        this.sprites = sprites;
        this.color = color;
        this.alpha = alpha;
        this.quadSize *= 0.75F;
        this.setColorFromInt(color);
        this.setAlpha(applyRandomness(alpha, ALPHA_RANDOMNESS));
        this.setSpriteFromAge(sprites);
    }

    private void setColorFromInt(int color) {
        float r = ((color >> 16) & 0xFF) / 255f;
        float g = ((color >> 8) & 0xFF) / 255f;
        float b = (color & 0xFF) / 255f;
        r = applyRandomness(r, COLOR_RANDOMNESS);
        g = applyRandomness(g, COLOR_RANDOMNESS);
        b = applyRandomness(b, COLOR_RANDOMNESS);
        this.setColor(r, g, b);
    }

    private float applyRandomness(float value, float randomnessAmount) {
        return Math.max(0.0F, Math.min(1.0F,
                value + (randomnessAmount * (level.getRandom().nextFloat() * 2.0F - 1.0F))));
    }


    @Override
    public Layer getLayer() {
        return Layer.TRANSLUCENT;
    }

    @Override
    public void tick() {
        super.tick();
    }

    public static class Hanging extends ColoredDripParticle {
        public Hanging(ClientLevel level, double x, double y, double z,
                       int color, float alpha, SpriteSet sprites) {
            super(level, x, y, z, color, alpha, sprites);
            this.gravity *= 0.000001F;
            this.lifetime = 60;
        }

        @Override
        public void tick() {
            super.tick();
            if (this.age >= this.lifetime) {
                this.remove();
                level.addParticle(new ColoredDripParticleOption(color, alpha, ColoredDripParticleOption.DripState.FALLING),
                        x, y, z, xd, yd, zd);
            }
        }
    }

    public static class Falling extends ColoredDripParticle {
        public Falling(ClientLevel level, double x, double y, double z,
                       int color, float alpha, SpriteSet sprites) {
            super(level, x, y, z, color, alpha, sprites);
            this.gravity = 0.01F;
            this.lifetime = Integer.MAX_VALUE;
        }

        @Override
        public void tick() {
            super.tick();
            if (this.onGround) {
                this.remove();
                level.addParticle(new ColoredDripParticleOption(color, alpha, ColoredDripParticleOption.DripState.LANDING),
                        x, y, z, 0, 0, 0);
            }
        }
    }

    public static class Landing extends ColoredDripParticle {
        public Landing(ClientLevel level, double x, double y, double z,
                       int color, float alpha, SpriteSet sprites) {
            super(level, x, y, z, color, alpha, sprites);
            this.lifetime = (int) (16.0F / (Math.random() * 0.8 + 0.2));
        }
    }

    public record HangingFactory(SpriteSet sprites) implements ParticleProvider<ColoredDripParticleOption> {

        @Override
        public Particle createParticle(ColoredDripParticleOption options, ClientLevel level,
                                       double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, RandomSource randomSource) {
            return new Hanging(level, x, y, z, options.color(), options.alpha(), sprites);
        }

    }

    public record FallingFactory(SpriteSet sprites) implements ParticleProvider<ColoredDripParticleOption> {

        @Override
        public Particle createParticle(ColoredDripParticleOption options, ClientLevel level,
                                       double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, RandomSource randomSource) {
            return new Falling(level, x, y, z, options.color(), options.alpha(), sprites);
        }
    }

    public record LandingFactory(SpriteSet sprites) implements ParticleProvider<ColoredDripParticleOption> {

        @Override
        public Particle createParticle(ColoredDripParticleOption options, ClientLevel level,
                                       double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, RandomSource randomSource) {
            return new Landing(level, x, y, z, options.color(), options.alpha(), sprites);
        }
    }
}
