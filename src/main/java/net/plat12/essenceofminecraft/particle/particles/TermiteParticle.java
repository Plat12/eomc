package net.plat12.essenceofminecraft.particle.particles;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.plat12.essenceofminecraft.particle.ModParticles;
import org.joml.Quaternionf;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class TermiteParticle extends SingleQuadParticle {
    protected static final double POSITION_TOLERANCE = 0.1;
    protected static final int POSITION_CHECK_INTERVAL = 40;
    protected static final double SURFACE_DETECTION_DISTANCE = 0.2;
    protected static final double LEDGE_DETECTION_DISTANCE = 0.5;
    protected static final float BASE_SIZE = 0.18f;
    protected static final float SIZE_VARIATION = BASE_SIZE * 0.1f;
    protected static final double SURFACE_OFFSET = 0.0001D;
    protected static final double HORIZONTAL_SPREAD = 0.5D;

    protected static final int MAX_SURFACE_SWITCHES = 5;
    protected static final int SURFACE_SWITCH_WINDOW = 10;
    protected static final int DIRECTION_CHANGE_INTERVAL = 60;
    protected static final float WANDER_STRENGTH = 0.15f;
    protected boolean clockwise;
    protected BlockPos blockPos;
    protected Direction direction;
    protected float speed;
    protected Vec3 oldPosition;
    protected float wanderOffset = 0f;
    protected int directionChangeTimer;
    protected int surfaceSwitchCount = 0;
    protected int surfaceSwitchWindowStart = 0;

    TermiteParticle(ClientLevel level, double x, double y, double z, int direction3DDataValue, TextureAtlasSprite sprite) {
        super(level, x, y, z, sprite);
        this.quadSize = (random.nextFloat() * SIZE_VARIATION) + BASE_SIZE;
        this.speed = quadSize / 2;
        this.roll = Mth.TWO_PI * random.nextFloat();
        this.lifetime = 500 + random.nextInt(50);
        this.clockwise = random.nextBoolean();
        this.blockPos = BlockPos.containing(x, y, z);
        this.direction = Direction.from3DDataValue(direction3DDataValue);
        this.oldPosition = new Vec3(x, y, z);
        this.hasPhysics = false;
        this.directionChangeTimer = DIRECTION_CHANGE_INTERVAL + random.nextInt(40);
        this.surfaceSwitchWindowStart = this.age;
    }

    public static void trySpawnWanderingTermite(Level level, BlockPos blockPos) {
        if (!level.isClientSide()) return;

        List<Direction> directions = Arrays.asList(Direction.values());
        Collections.shuffle(directions);

        for (Direction direction : directions) {
            BlockPos adjacentPos = blockPos.relative(direction);
            BlockState adjacentState = level.getBlockState(adjacentPos);

            if (adjacentState.isFaceSturdy(level, adjacentPos, direction.getOpposite())) {

                Vec3 surfaceCenter = Vec3.atCenterOf(adjacentPos);
                Vec3 surfaceOffset = new Vec3(direction.getOpposite().step())
                        .multiply(-0.5 - SURFACE_OFFSET, -0.5 - SURFACE_OFFSET, -0.5 - SURFACE_OFFSET);
                Vec3 baseSpawnPos = surfaceCenter.add(surfaceOffset);

                Direction randomOffset = Direction.Plane.HORIZONTAL.getRandomDirection(level.getRandom());
                Vec3 horizontalSpread = new Vec3(randomOffset.step()).multiply(HORIZONTAL_SPREAD, 0, HORIZONTAL_SPREAD);
                Vec3 finalSpawnPos = baseSpawnPos.add(horizontalSpread);

                BlockPos spawnBlockPos = BlockPos.containing(finalSpawnPos);
                if (level.getBlockState(spawnBlockPos).isAir()) {
                    level.addParticle(ModParticles.WANDERING_TERMITE.get(),
                            finalSpawnPos.x, finalSpawnPos.y, finalSpawnPos.z,
                            direction.getOpposite().get3DDataValue(), 0, 0);
                    return;
                }
            }
        }
    }

    @Override
    public void tick() {
        super.tick();

        Vec3 currentPosition = new Vec3(x, y, z);

        checkForStagnation(currentPosition);
        updateWandering();
        updateRotation();
        handleBlockTransition(currentPosition);
        handleSurfaceNavigation(currentPosition);
        updateMovementVector();

        checkSurfaceSwitchLimits();
    }

    protected void checkSurfaceSwitchLimits() {
        if (age - surfaceSwitchWindowStart >= SURFACE_SWITCH_WINDOW) {
            surfaceSwitchCount = 0;
            surfaceSwitchWindowStart = age;
        }

        if (surfaceSwitchCount > MAX_SURFACE_SWITCHES) {
            this.remove();
        }
    }

    protected void recordSurfaceSwitch() {
        if (surfaceSwitchCount == 0) {
            surfaceSwitchWindowStart = age;
        }
        surfaceSwitchCount++;
    }

    protected void updateWandering() {
        directionChangeTimer--;
        wanderOffset += (random.nextFloat() - 0.5f) * 0.02f;
        wanderOffset = Math.clamp(wanderOffset, -WANDER_STRENGTH, WANDER_STRENGTH);

        if (directionChangeTimer <= 0) {
            directionChangeTimer = DIRECTION_CHANGE_INTERVAL + random.nextInt(40);
            clockwise = random.nextBoolean();

            roll += (random.nextFloat() - 0.5f) * 0.5f;
        }
    }

    void checkForStagnation(Vec3 currentPosition) {
        if (age % POSITION_CHECK_INTERVAL == 0) {
            if (oldPosition.closerThan(currentPosition, POSITION_TOLERANCE)) {
                this.remove();
            } else {
                oldPosition = currentPosition;
            }
        }
    }

    protected void updateRotation() {
        oRoll = roll;
        float rotationSpeed = (clockwise ? speed : -speed) + wanderOffset;
        roll += rotationSpeed;
    }

    void handleBlockTransition(Vec3 currentPosition) {
        BlockPos currentBlockPos = BlockPos.containing(currentPosition);
        if (!blockPos.equals(currentBlockPos)) {
            if (!level.getFluidState(currentBlockPos).isEmpty()) {
                this.remove();
                return;
            }
            blockPos = currentBlockPos;
            clockwise = random.nextBoolean();
        }
    }

    void handleSurfaceNavigation(Vec3 currentPosition) {
        Vec3 forwardPosition = calculateForwardPosition(currentPosition);
        BlockHitResult hitResult = raycast(currentPosition, forwardPosition);

        if (hitResult.getType().equals(HitResult.Type.BLOCK)) {
            reorientToNewSurface(hitResult);
        } else {
            handleFloatingState(currentPosition);
        }
    }

    private Vec3 calculateForwardPosition(Vec3 from) {
        Vec3 normalizedDirection = new Vec3(xd, yd, zd).normalize();
        Vec3 offset = normalizedDirection.multiply(quadSize / 2, quadSize / 2, quadSize / 2);
        return from.add(offset);
    }

    BlockHitResult raycast(Vec3 from, Vec3 to) {
        ClipContext context = new ClipContext(from, to, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, CollisionContext.empty());
        return level.clip(context);
    }

    protected void reorientToNewSurface(BlockHitResult hitResult) {
        Direction oldDirection = direction;
        Direction newDirection = hitResult.getDirection().getOpposite();

        if (oldDirection != newDirection) {
            direction = newDirection;
            recordSurfaceSwitch();
            updateRollForSurfaceTransition(oldDirection, direction);
        }
    }

    private void handleFloatingState(Vec3 from) {
        Vec3 downwardPosition = from.add(new Vec3(direction.step()).multiply(SURFACE_DETECTION_DISTANCE, SURFACE_DETECTION_DISTANCE, SURFACE_DETECTION_DISTANCE));
        BlockHitResult hitResult = raycast(from, downwardPosition);

        if (hitResult.getType().equals(HitResult.Type.MISS)) {
            handleLedgeDetection(from);
        }
    }

    protected void handleLedgeDetection(Vec3 from) {
        Vec3 ledgePosition = calculateLedgeDetectionPosition(from);
        BlockHitResult hitResult = raycast(from, ledgePosition);

        if (hitResult.getType().equals(HitResult.Type.BLOCK)) {
            Direction newDirection = hitResult.getDirection().getOpposite();
            if (direction != newDirection) {
                Direction oldDirection = direction;
                direction = newDirection;
                recordSurfaceSwitch();
                updateRollForLedgeTransition(oldDirection, direction);
            }
        } else {
            this.remove();
        }
    }

    Vec3 calculateLedgeDetectionPosition(Vec3 from) {
        Vec3 directionStep = new Vec3(direction.step()).scale(LEDGE_DETECTION_DISTANCE);
        Vec3 backwardStep = new Vec3(-xd, -yd, -zd).normalize().scale(LEDGE_DETECTION_DISTANCE);
        return from.add(directionStep).add(backwardStep);
    }

    void updateRollForSurfaceTransition(Direction oldDirection, Direction newDirection) {
        if (oldDirection.getAxis() == Direction.Axis.Y) {
            handleYAxisToWallTransition(oldDirection, newDirection);
        } else if (oldDirection.getAxis() == Direction.Axis.X) {
            handleXAxisTransition(oldDirection, newDirection);
        } else if (oldDirection.getAxis() == Direction.Axis.Z) {
            handleZAxisTransition(oldDirection, newDirection);
        }
    }

    void updateRollForLedgeTransition(Direction oldDirection, Direction newDirection) {
        if (oldDirection.getAxis() == Direction.Axis.Y) {
            handleYAxisToWallLedgeTransition(oldDirection, newDirection);
        } else if (oldDirection.getAxis() == Direction.Axis.X) {
            handleXAxisLedgeTransition(oldDirection, newDirection);
        } else if (oldDirection.getAxis() == Direction.Axis.Z) {
            handleZAxisLedgeTransition(oldDirection, newDirection);
        }
    }

    private void handleYAxisToWallTransition(Direction oldDirection, Direction newDirection) {
        roll = calculateRollForWallDirection(newDirection);
        if (oldDirection.equals(Direction.UP)) {
            roll += Mth.PI;
        }
    }

    private void handleYAxisToWallLedgeTransition(Direction oldDirection, Direction newDirection) {
        roll = calculateRollForWallDirection(newDirection);
        if (oldDirection.equals(Direction.DOWN)) {
            roll += Mth.PI;
        }
    }

    private float calculateRollForWallDirection(Direction wallDirection) {
        return switch (wallDirection) {
            case SOUTH -> Mth.HALF_PI + Mth.PI;
            case EAST -> Mth.PI;
            case NORTH -> Mth.TWO_PI;
            case WEST -> Mth.HALF_PI;
            default -> roll;
        };
    }

    private void handleXAxisTransition(Direction oldDirection, Direction newDirection) {
        roll = calculateRollForXAxisTransition(newDirection);
        if (oldDirection.equals(Direction.WEST)) {
            roll += Mth.PI;
        }
    }

    private void handleXAxisLedgeTransition(Direction oldDirection, Direction newDirection) {
        roll = calculateRollForXAxisTransition(newDirection);
        if (oldDirection.equals(Direction.EAST)) {
            roll += Mth.PI;
        }
    }

    private float calculateRollForXAxisTransition(Direction newDirection) {
        return switch (newDirection) {
            case SOUTH -> Mth.PI;
            case UP -> Mth.HALF_PI + Mth.PI;
            case NORTH -> Mth.HALF_PI;
            case DOWN -> Mth.TWO_PI;
            default -> roll;
        };
    }

    private void handleZAxisTransition(Direction oldDirection, Direction newDirection) {
        roll = calculateRollForZAxisTransition(newDirection);
        if (oldDirection.equals(Direction.SOUTH)) {
            roll += Mth.PI;
        }
    }

    private void handleZAxisLedgeTransition(Direction oldDirection, Direction newDirection) {
        roll = calculateRollForZAxisTransition(newDirection);
        if (oldDirection.equals(Direction.NORTH)) {
            roll += Mth.PI;
        }
    }

    private float calculateRollForZAxisTransition(Direction newDirection) {
        return switch (newDirection) {
            case EAST, DOWN -> Mth.HALF_PI;
            case UP, WEST -> Mth.PI;
            default -> roll;
        };
    }

    protected void updateMovementVector() {
        switch (this.direction) {
            case DOWN -> {
                this.xd = Mth.cos(roll) * -speed;
                this.zd = Mth.sin(roll) * speed;
                this.yd = 0;
            }
            case UP -> {
                this.xd = Mth.sin(roll) * speed;
                this.zd = Mth.cos(roll) * -speed;
                this.yd = 0;
            }
            case NORTH -> {
                this.xd = Mth.sin(roll) * -speed;
                this.yd = Mth.cos(roll) * speed;
                this.zd = 0;
            }
            case SOUTH -> {
                this.xd = Mth.cos(roll) * speed;
                this.yd = Mth.sin(roll) * -speed;
                this.zd = 0;
            }
            case WEST -> {
                this.yd = Mth.sin(roll) * speed;
                this.zd = Mth.cos(roll) * -speed;
                this.xd = 0;
            }
            case EAST -> {
                this.yd = Mth.cos(roll) * -speed;
                this.zd = Mth.sin(roll) * speed;
                this.xd = 0;
            }
        }
    }


    private Quaternionf calculateOrientationQuaternion() {
        Quaternionf quaternionf = new Quaternionf();

        switch (direction) {
            case DOWN -> quaternionf.rotateX(-Mth.HALF_PI);
            case UP -> {
                quaternionf.rotateX(Mth.HALF_PI);
                quaternionf.rotateZ(Mth.HALF_PI);
            }
            case NORTH -> {
                quaternionf.rotateZ(-Mth.HALF_PI);
            }
            case SOUTH -> {
                quaternionf.rotateY(Mth.PI);
            }
            case WEST -> {
                quaternionf.rotateY(Mth.HALF_PI);
                quaternionf.rotateZ(Mth.PI);
            }
            case EAST -> {
                quaternionf.rotateY(-Mth.HALF_PI);
                quaternionf.rotateZ(Mth.HALF_PI);
            }
        }

        return quaternionf;
    }

    @Override
    protected Layer getLayer() {
        return Layer.TRANSLUCENT;
    }

    @Override
    public FacingCameraMode getFacingCameraMode() {
        return (quaternionf, camera, partialTicks) -> {
            Quaternionf newQuaternionf = calculateOrientationQuaternion();

            if (TermiteParticle.this.roll != 0.0F) {
                newQuaternionf.rotateZ(Mth.lerp(partialTicks, TermiteParticle.this.oRoll, TermiteParticle.this.roll));
            }
            quaternionf.set(newQuaternionf);
        };
    }

    public enum TermiteType {
        WANDERING,
        STATIONARY,
        TARGETED
    }


    public record Factory(SpriteSet spriteSet) implements ParticleProvider<SimpleParticleType> {

        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                                       double direction3DDataValue, double ySpeedUnused, double zSpeedUnused, RandomSource randomSource) {
            return new TermiteParticle(level, x, y, z, (int) direction3DDataValue, this.spriteSet.get(randomSource));
        }


    }
}