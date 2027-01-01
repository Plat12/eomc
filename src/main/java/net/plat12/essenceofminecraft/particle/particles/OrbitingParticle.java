package net.plat12.essenceofminecraft.particle.particles;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.util.RandomSource;

import static net.plat12.essenceofminecraft.util.ModUtils.floatInRange;

public class OrbitingParticle extends SingleQuadParticle {

    private final double radius;
    private final double minSpeed;
    private final double maxSpeed;
    private final double centerX;
    private final double centerY;
    private final double centerZ;

    private final double[] uAxis = new double[3];
    private final double[] vAxis = new double[3];

    private double angle;
    private double angularSpeed;

    public OrbitingParticle(ClientLevel level, double x, double y, double z, TextureAtlasSprite sprite, ColorParticleOption option,
                            double radius, double minSpeed, double maxSpeed, RandomSource random) {
        super(level, x, y, z, sprite);
        this.rCol = option.getRed();
        this.gCol = option.getGreen();
        this.bCol = option.getBlue();
        this.alpha = option.getAlpha();
        this.radius = radius;
        this.minSpeed = minSpeed;
        this.maxSpeed = maxSpeed;
        centerX = x;
        centerY = y;
        centerZ = z;
        this.quadSize = floatInRange(0.23f, 0.29f, random);
        this.lifetime = random.nextIntBetweenInclusive(60, 120);


        RandomSource rng = level.getRandom();
        double[] u = randomUnitVector(rng);
        double[] v = perpendicularUnitVector(u, rng);
        System.arraycopy(u, 0, uAxis, 0, 3);
        System.arraycopy(v, 0, vAxis, 0, 3);

        angle = rng.nextDouble() * 2.0 * Math.PI;
        angularSpeed = minSpeed + rng.nextDouble() * (maxSpeed - minSpeed);

        this.gravity = 0;
        this.friction = 1.0f;
        this.hasPhysics = false;
        this.tick();
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
    }

    private static double[] randomUnitVector(RandomSource rng) {
        double x, y, z, len;
        do {
            x = rng.nextGaussian();
            y = rng.nextGaussian();
            z = rng.nextGaussian();
            len = Math.sqrt(x * x + y * y + z * z);
        } while (len < 1e-6);
        return new double[]{x / len, y / len, z / len};
    }

    private static double[] perpendicularUnitVector(double[] u, RandomSource rng) {
        double[] candidate;
        double dot;
        do {
            candidate = randomUnitVector(rng);
            dot = candidate[0] * u[0] + candidate[1] * u[1] + candidate[2] * u[2];
        } while (Math.abs(dot) > 0.99);

        double[] v = {
                candidate[0] - dot * u[0],
                candidate[1] - dot * u[1],
                candidate[2] - dot * u[2]
        };
        double len = Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
        return new double[]{v[0] / len, v[1] / len, v[2] / len};
    }

    @Override
    public void tick() {
        super.tick();
        double speedRange = maxSpeed - minSpeed;
        double time = (double) this.age / Math.max(this.lifetime, 1);
        angularSpeed = minSpeed + speedRange * (0.5 + 0.5 * Math.sin(time * Math.PI * 4.0));

        angle += angularSpeed;

        double cos = Math.cos(angle);
        double sin = Math.sin(angle);

        double newX = centerX + radius * (cos * uAxis[0] + sin * vAxis[0]);
        double newY = centerY + radius * (cos * uAxis[1] + sin * vAxis[1]);
        double newZ = centerZ + radius * (cos * uAxis[2] + sin * vAxis[2]);

        this.x = newX;
        this.y = newY;
        this.z = newZ;
    }

    @Override
    protected Layer getLayer() {
        return Layer.TRANSLUCENT;
    }

    public record Factory(SpriteSet sprites) implements ParticleProvider<ColorParticleOption> {
        @Override
        public Particle createParticle(ColorParticleOption options, ClientLevel level,
                                       double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, RandomSource randomSource) {
            return new OrbitingParticle(level, x, y, z, sprites().first(), options, xSpeed, ySpeed, zSpeed, randomSource);
        }
    }
}