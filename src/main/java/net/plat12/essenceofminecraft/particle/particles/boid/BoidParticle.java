package net.plat12.essenceofminecraft.particle.particles.boid;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import static net.plat12.essenceofminecraft.util.ModUtils.PLAYER_WALKING_SPEED;

public abstract class BoidParticle<T extends BoidParticle<T>> extends SingleQuadParticle {

    public static final double PERCEPTION_RADIUS = 3;
    private static final double DRAG = 0.92;
    private static final double SEPARATION_RADIUS = 0.75;
    private static final double ALIGNMENT_STRENGTH = 0.04;
    private static final double COHESION_STRENGTH = 0.0015;

    private static final double BLOCK_AVOIDANCE_RADIUS = 2;
    private static final double BOUNCE = -0.3;

    private static final double ENTITY_AVOIDANCE_RADIUS = 4;

    protected final SpriteSet spriteSet;
    private final BlockPos.MutableBlockPos checkedPos = new BlockPos.MutableBlockPos();
    private Vec3 blockAvoidance = Vec3.ZERO;
    private double panic = 0;

    public BoidParticle(ClientLevel level, double x, double y, double z,
                        double xSpeed, double ySpeed, double zSpeed, SpriteSet spriteSet) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed, spriteSet.first());
        this.hasPhysics = false;
        this.spriteSet = spriteSet;

        this.xd = xSpeed * 0.1;
        this.yd = ySpeed * 0.1;
        this.zd = zSpeed * 0.1;
    }

    protected abstract Flock<T> getFlock();

    protected abstract T self();

    protected abstract int getCheckOffset();

    protected abstract boolean shouldRemove();

    protected abstract void performPeriodicChecks();

    protected abstract void applyMovementBehavior();

    protected abstract void performCustomTick();

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;

        if (shouldRemove()) {
            this.remove();
            return;
        }

        this.xd *= DRAG;
        this.yd *= DRAG;
        this.zd *= DRAG;

        performPeriodicChecks();
        applyMovementBehavior();
        if (isCheckTick(4)) {
            blockAvoidance = calculateBlockAvoidance();
        }
        addMovement(blockAvoidance.x, blockAvoidance.y, blockAvoidance.z);
        if (shouldAvoidEntities()) {
            applyEntityAvoidance();
        }
        limitSpeed();
        bounceOffBlocks();

        this.move(this.xd, this.yd, this.zd);
        performCustomTick();
        getFlock().add(self(), this.x, this.y, this.z);
    }

    protected boolean isCheckTick(int interval) {
        return (this.age + getCheckOffset()) % interval == 0;
    }

    protected void addMovement(double x, double y, double z) {
        this.xd += x;
        this.yd += y;
        this.zd += z;
    }

    protected void applyFlockingBehavior() {
        double separationX = 0, separationY = 0, separationZ = 0;
        double velocityX = 0, velocityY = 0, velocityZ = 0;
        double centerX = 0, centerY = 0, centerZ = 0;
        int neighbors = 0;

        Flock<T> flock = getFlock();
        int cellX = flock.toCell(this.x);
        int cellY = flock.toCell(this.y);
        int cellZ = flock.toCell(this.z);
        for (int cx = cellX - 1; cx <= cellX + 1; cx++) {
            for (int cy = cellY - 1; cy <= cellY + 1; cy++) {
                for (int cz = cellZ - 1; cz <= cellZ + 1; cz++) {
                    for (BoidParticle<?> other : flock.getCell(cx, cy, cz)) {
                        double dx = this.x - other.x;
                        double dy = this.y - other.y;
                        double dz = this.z - other.z;
                        double distSqr = dx * dx + dy * dy + dz * dz;
                        if (other == this || other.removed || distSqr > PERCEPTION_RADIUS * PERCEPTION_RADIUS) continue;

                        velocityX += other.xd;
                        velocityY += other.yd;
                        velocityZ += other.zd;
                        centerX -= dx;
                        centerY -= dy;
                        centerZ -= dz;
                        neighbors++;

                        if (distSqr < SEPARATION_RADIUS * SEPARATION_RADIUS && distSqr > 1.0E-6) {
                            double dist = Math.sqrt(distSqr);
                            double strength = 0.012 * (1 - dist / SEPARATION_RADIUS) / dist;
                            separationX += dx * strength;
                            separationY += dy * strength;
                            separationZ += dz * strength;
                        }
                    }
                }
            }
        }
        if (neighbors == 0) return;

        addMovement(separationX + (velocityX / neighbors - this.xd) * ALIGNMENT_STRENGTH
                        + centerX / neighbors * COHESION_STRENGTH,
                separationY + (velocityY / neighbors - this.yd) * ALIGNMENT_STRENGTH
                        + centerY / neighbors * COHESION_STRENGTH,
                separationZ + (velocityZ / neighbors - this.zd) * ALIGNMENT_STRENGTH
                        + centerZ / neighbors * COHESION_STRENGTH);
    }

    private Vec3 calculateBlockAvoidance() {
        double pushX = 0, pushY = 0, pushZ = 0;
        int blockX = Mth.floor(this.x);
        int blockY = Mth.floor(this.y);
        int blockZ = Mth.floor(this.z);
        int radius = Mth.ceil(BLOCK_AVOIDANCE_RADIUS);
        for (int bx = blockX - radius; bx <= blockX + radius; bx++) {
            for (int by = blockY - radius; by <= blockY + radius; by++) {
                for (int bz = blockZ - radius; bz <= blockZ + radius; bz++) {
                    double dx = this.x - (bx + 0.5);
                    double dy = this.y - (by + 0.5);
                    double dz = this.z - (bz + 0.5);
                    double distSqr = dx * dx + dy * dy + dz * dz;
                    if (distSqr >= BLOCK_AVOIDANCE_RADIUS * BLOCK_AVOIDANCE_RADIUS || distSqr < 1.0E-6
                            || !isObstacle(checkedPos.set(bx, by, bz))) continue;
                    double dist = Math.sqrt(distSqr);
                    double strength = 0.02 * (1 - dist / BLOCK_AVOIDANCE_RADIUS) / dist;
                    pushX += dx * strength;
                    pushY += dy * strength;
                    pushZ += dz * strength;
                }
            }
        }
        return new Vec3(pushX, pushY, pushZ);
    }

    private void bounceOffBlocks() {
        BlockPos nextPos = BlockPos.containing(this.x + this.xd, this.y + this.yd, this.z + this.zd);
        if (!isObstacle(nextPos)) return;
        if (isObstacle(blockPos())) {
            this.yd += 0.02;
        } else {
            this.xd *= BOUNCE;
            this.yd *= BOUNCE;
            this.zd *= BOUNCE;
        }
    }

    protected boolean isObstacle(BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return !state.isAir() && (!state.getFluidState().isEmpty() || !state.getCollisionShape(level, pos).isEmpty());
    }

    private void applyEntityAvoidance() {
        panic *= 0.95;
        for (Entity entity : getFlock().getMovingEntities()) {
            Vec3 away = position().subtract(entity.position());
            double dist = away.length();
            if (dist >= ENTITY_AVOIDANCE_RADIUS || dist < 1.0E-3 || !shouldAvoidEntity(entity)) continue;
            double entitySpeed = Flock.getMovement(entity).length() * 20 / PLAYER_WALKING_SPEED;
            double fear = Math.min(1, (1 - dist / ENTITY_AVOIDANCE_RADIUS) * entitySpeed);
            double strength = fear * 0.06;
            addMovement(away.x / dist * strength, (away.y / dist + 0.5) * strength, away.z / dist * strength);
            panic = Math.max(panic, fear);
        }
    }

    protected boolean shouldAvoidEntities() {
        return true;
    }

    protected boolean shouldAvoidEntity(Entity entity) {
        return true;
    }

    private void limitSpeed() {
        double speed = Math.sqrt(this.xd * this.xd + this.yd * this.yd + this.zd * this.zd);
        double speedLimit = 0.08 * (1 + panic);
        if (speed > speedLimit) {
            double scale = speedLimit / speed;
            this.xd *= scale;
            this.yd *= scale;
            this.zd *= scale;
        }
    }

    public Vec3 position() {
        return new Vec3(this.x, this.y, this.z);
    }

    public BlockPos blockPos() {
        return BlockPos.containing(this.x, this.y, this.z);
    }

    @Override
    protected Layer getLayer() {
        return Layer.TRANSLUCENT;
    }
}
