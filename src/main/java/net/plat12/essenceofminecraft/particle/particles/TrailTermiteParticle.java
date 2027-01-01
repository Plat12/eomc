package net.plat12.essenceofminecraft.particle.particles;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.particle.particles.options.TermiteParticleOption;

public class TrailTermiteParticle extends TermiteParticle {
    private final Vec3 startPos;
    private Vec3 currentTarget;
    private boolean reachedFirstTarget = false;

    public TrailTermiteParticle(ClientLevel level, double x, double y, double z, Vec3 target, int direction, TextureAtlasSprite sprite) {
        super(level, x, y, z, direction, sprite);
        this.startPos = new Vec3(x, y, z);
        this.currentTarget = target;
    }

    public static void spawnTrailTermite(Level level, Vec3 startPos, Vec3 targetPos, Direction surfaceDirection) {
        if (!level.isClientSide()) return;

        TermiteParticleOption options = new TermiteParticleOption(
                surfaceDirection,
                targetPos,
                TermiteType.TARGETED
        );

        level.addParticle(options, startPos.x, startPos.y, startPos.z, 0, 0, 0);
    }

    @Override
    public void tick() {
        super.tick();

        Vec3 currentPos = new Vec3(x, y, z);
        double distanceSqr = currentPos.distanceToSqr(currentTarget);

        if (distanceSqr < 0.3 * 0.3) {
            if (!reachedFirstTarget) {
                reachedFirstTarget = true;
                currentTarget = startPos;
            } else {
                this.remove();
            }
        }
    }

    @Override
    protected void updateMovementVector() {
        adjustRollTowardsTarget();
        super.updateMovementVector();
    }

    private void adjustRollTowardsTarget() {
        Vec3 currentPos = new Vec3(x, y, z);
        Vec3 toTarget = currentTarget.subtract(currentPos);
        if (toTarget.lengthSqr() < 1e-7) return;

        toTarget = toTarget.normalize();
        Vec3 normal = new Vec3(direction.step());
        double dot = toTarget.dot(normal);
        Vec3 projected = toTarget.subtract(normal.scale(dot));

        if (projected.lengthSqr() < 1e-7) return;
        projected = projected.normalize();

        double desiredRoll = computeDesiredRoll(projected);
        this.roll = Mth.rotLerp(0.1f, this.roll, (float) desiredRoll);
    }

    private double computeDesiredRoll(Vec3 projected) {
        return switch (direction) {
            case UP -> Math.atan2(projected.x, -projected.z);
            case DOWN -> Math.atan2(projected.z, -projected.x);
            case NORTH -> Math.atan2(-projected.x, projected.y);
            case SOUTH -> Math.atan2(-projected.y, projected.x);
            case WEST -> Math.atan2(projected.y, -projected.z);
            case EAST -> Math.atan2(projected.z, -projected.y);
            default -> this.roll;
        };
    }


    public record Factory(SpriteSet spriteSet) implements ParticleProvider<TermiteParticleOption> {

        public Particle createParticle(TermiteParticleOption options, ClientLevel level, double x, double y, double z,
                                       double xSpeed, double ySpeed, double zSpeed, RandomSource randomSource) {
            TrailTermiteParticle particle = new TrailTermiteParticle(level, x, y, z,
                    options.target(), options.direction().get3DDataValue(), spriteSet.get(randomSource));
            return particle;
        }
    }
}