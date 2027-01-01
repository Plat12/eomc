package net.plat12.essenceofminecraft.particle.particles.boid.firefly;

import it.unimi.dsi.fastutil.HashCommon;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.block.blocks.functional.FireflyJarBlock.FireflyVariant;
import net.plat12.essenceofminecraft.particle.particles.boid.BoidParticle;
import net.plat12.essenceofminecraft.particle.particles.boid.Flock;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.misc.FireflySwarm;

import java.util.Collections;
import java.util.List;

public class FireflyParticle extends BoidParticle<FireflyParticle> {

    public static final Flock<FireflyParticle> FLOCK = new Flock<>(PERCEPTION_RADIUS);

    private static final float SIZE = 0.04f;
    private static final int FADE_OUT_TICKS = 40;

    private static final int FLASH_FRAMES = 20;

    private static final double WANDER_STRENGTH = 0.005;
    private static final double SWARM_RADIUS = 4;
    private static final int SWARM_DRIFT_DELAY = 200;
    private static final double HOMING_STRENGTH = 0.002;
    private static final double MAX_HOMING_STRENGTH = 0.01;


    private static final int HOVER_CHECK_INTERVAL = 40;
    private static final int HOVER_CHECK_RADIUS = 5;
    private static final double HOVER_STRENGTH = 0.01;

    private final double[] wanderPhases = new double[6];
    private final double[] driftPhases = new double[3];
    private Vec3 home;
    private long startTime;
    private int visibleTicks = 0;
    private int checkOffset;

    private int flashPeriod;
    private double flashOffset;
    private float glow = 0;
    private float previousGlow = 0;

    private double maxY = Double.MAX_VALUE;
    private Vec3 lightAvoidance = Vec3.ZERO;
    private BlockPos blockTarget = null;
    private Entity entityTarget = null;

    public FireflyParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, SpriteSet spriteSet) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed, spriteSet);
        joinSwarm(new FireflySwarm(0, this.random.nextLong(), new Vec3(x, y, z), FireflyVariant.NORMAL, 1, 0, level.getGameTime()), 0);
    }

    private static void randomizePhases(double[] phases, RandomSource random) {
        for (int i = 0; i < phases.length; i++) {
            phases[i] = random.nextDouble() * Mth.TWO_PI;
        }
    }

    public void joinSwarm(FireflySwarm swarm, int index) {
        RandomSource swarmRandom = RandomSource.create(HashCommon.mix(swarm.seed()));
        this.flashPeriod = swarmRandom.nextIntBetweenInclusive(45, 80);
        randomizePhases(driftPhases, swarmRandom);

        RandomSource ownRandom = RandomSource.create(HashCommon.mix(swarm.seed() + index + 1));
        randomizePhases(wanderPhases, ownRandom);
        this.flashOffset = ownRandom.nextDouble() - 0.5;
        this.checkOffset = ownRandom.nextInt(HOVER_CHECK_INTERVAL);
        this.quadSize = SIZE + ownRandom.nextFloat() * (SIZE / 2F);
        this.lifetime = ownRandom.nextIntBetweenInclusive(800, FireflySwarm.MAX_LIFETIME);

        this.home = swarm.home();
        this.startTime = swarm.startTime();
        this.age = (int) getSwarmAge();
        double spread = Mth.clampedLerp((double) this.age / SWARM_DRIFT_DELAY, swarm.spread(), SWARM_RADIUS);
        Vec3 offset = new Vec3(ownRandom.nextGaussian(), ownRandom.nextGaussian() * 0.5, ownRandom.nextGaussian())
                .normalize().scale(spread * ownRandom.nextDouble());
        Vec3 pos = getSwarmCenter().add(offset);
        if (isObstacle(BlockPos.containing(pos))) {
            pos = home;
        }
        this.setPos(pos.x, pos.y, pos.z);
        this.xo = pos.x;
        this.yo = pos.y;
        this.zo = pos.z;

        updateMaxHeight();
        updateFlash();
        this.previousGlow = this.glow;
        this.setAlpha(0);
    }

    public void leaveSwarm() {
        this.lifetime = Math.min(this.lifetime, this.age + FADE_OUT_TICKS + this.random.nextInt(100));
    }

    @Override
    protected Flock<FireflyParticle> getFlock() {
        return FLOCK;
    }

    @Override
    protected FireflyParticle self() {
        return this;
    }

    @Override
    protected int getCheckOffset() {
        return checkOffset;
    }

    protected List<Block> getLikedBlocks() {
        return List.of(Blocks.FIREFLY_BUSH);
    }

    protected List<EntityType<?>> getLikedEntities() {
        return Collections.emptyList();
    }

    protected boolean isAttractedTo(Entity entity) {
        return getLikedEntities().contains(entity.getType());
    }

    protected boolean avoidsBlockLight() {
        return true;
    }

    private long getSwarmAge() {
        return Math.max(0, level.getGameTime() - startTime);
    }

    private Vec3 getSwarmCenter() {
        double age = getSwarmAge();
        double drift = 3 * Math.min(1, age / SWARM_DRIFT_DELAY);
        return home.add(drift * Math.sin(age * 0.004 + driftPhases[0]),
                drift * 0.2 * Math.sin(age * 0.006 + driftPhases[1]),
                drift * Math.sin(age * 0.0037 + driftPhases[2]));
    }

    @Override
    protected boolean shouldRemove() {
        return this.age++ >= this.lifetime;
    }

    @Override
    protected void performPeriodicChecks() {
        if (isCheckTick(20)) {
            updateMaxHeight();
        }
        if (avoidsBlockLight() && isCheckTick(20)) {
            updateLightAvoidance();
        }
        if (isCheckTick(HOVER_CHECK_INTERVAL)) {
            updateHoverTarget();
        }
    }

    @Override
    protected void applyMovementBehavior() {
        double swarmAge = getSwarmAge();
        addMovement(WANDER_STRENGTH * (Math.sin(swarmAge * 0.047 + wanderPhases[0]) + 0.6 * Math.sin(
                        swarmAge * 0.113 + wanderPhases[1])),
                WANDER_STRENGTH * 0.7 * (Math.sin(swarmAge * 0.053 + wanderPhases[2]) + 0.6 * Math.sin(
                        swarmAge * 0.127 + wanderPhases[3])),
                WANDER_STRENGTH * (Math.sin(swarmAge * 0.043 + wanderPhases[4]) + 0.6 * Math.sin(
                        swarmAge * 0.109 + wanderPhases[5])));
        applyFlockingBehavior();
        if (!hoverAroundTarget()) {
            Vec3 toCenter = getSwarmCenter().subtract(position());
            pullTowards(toCenter, SWARM_RADIUS, HOMING_STRENGTH, MAX_HOMING_STRENGTH);
            addMovement(lightAvoidance.x, lightAvoidance.y, lightAvoidance.z);
        }
        if (this.y > maxY) {
            addMovement(0, -Math.min(MAX_HOMING_STRENGTH, (this.y - maxY) * HOMING_STRENGTH * 2), 0);
        }
    }

    private void pullTowards(Vec3 offset, double freeRadius, double strength, double maxStrength) {
        double dist = offset.length();
        if (dist <= freeRadius) return;
        double pull = Math.min(maxStrength, (dist - freeRadius) * strength) / dist;
        addMovement(offset.x * pull, offset.y * pull, offset.z * pull);
    }

    private boolean hoverAroundTarget() {
        if (entityTarget != null && entityTarget.isRemoved()) {
            entityTarget = null;
        }
        if (entityTarget == null && blockTarget == null) return false;
        Vec3 target = entityTarget != null ? entityTarget.getEyePosition() : Vec3.atCenterOf(blockTarget);
        Vec3 toTarget = target.subtract(position());
        if (toTarget.lengthSqr() > Mth.square(2 * HOVER_CHECK_RADIUS)) {
            entityTarget = null;
            blockTarget = null;
            return false;
        }
        pullTowards(toTarget, 1.5, HOVER_STRENGTH, HOVER_STRENGTH);
        return true;
    }

    @Override
    protected boolean shouldAvoidEntities() {
        return entityTarget == null;
    }

    @Override
    protected boolean shouldAvoidEntity(Entity entity) {
        return !isAttractedTo(entity);
    }

    private void updateMaxHeight() {
        BlockPos.MutableBlockPos pos = blockPos().mutable();
        for (int i = 0; i < 24; i++) {
            if (isObstacle(pos)) {
                maxY = pos.getY() + 1 + 6.0;
                return;
            }
            pos.move(Direction.DOWN);
        }
        maxY = Double.MAX_VALUE;
    }

    private void updateLightAvoidance() {
        lightAvoidance = Vec3.ZERO;
        BlockPos pos = blockPos();
        int light = level.getBrightness(LightLayer.BLOCK, pos);
        if (light <= 5) return;
        Vec3 direction = Vec3.ZERO;
        for (Direction side : Direction.values()) {
            BlockPos sidePos = pos.relative(side, 3);
            if (!isObstacle(sidePos)) {
                direction = direction.add(side.getUnitVec3().scale(
                        light - level.getBrightness(LightLayer.BLOCK, sidePos)));
            }
        }
        lightAvoidance = direction.normalize().scale(0.008);
    }

    private void updateHoverTarget() {
        blockTarget = findLikedBlock();
        entityTarget = null;
        double nearestDistSqr =
                blockTarget == null ? Double.MAX_VALUE : Vec3.atCenterOf(blockTarget).distanceToSqr(position());
        AABB searchBox = AABB.ofSize(position(),
                2 * HOVER_CHECK_RADIUS, 2 * HOVER_CHECK_RADIUS, 2 * HOVER_CHECK_RADIUS);
        for (Entity entity : level.getEntities((Entity) null, searchBox, this::isAttractedTo)) {
            double distSqr = entity.position().distanceToSqr(position());
            if (distSqr < nearestDistSqr) {
                nearestDistSqr = distSqr;
                entityTarget = entity;
            }
        }
    }

    private BlockPos findLikedBlock() {
        List<Block> likedBlocks = getLikedBlocks();
        if (likedBlocks.isEmpty()) return null;
        BlockPos center = blockPos();
        BlockPos min = center.offset(-HOVER_CHECK_RADIUS, -HOVER_CHECK_RADIUS, -HOVER_CHECK_RADIUS);
        BlockPos max = center.offset(HOVER_CHECK_RADIUS, HOVER_CHECK_RADIUS, HOVER_CHECK_RADIUS);
        BlockPos nearest = null;
        SectionPos minSection = SectionPos.of(min);
        SectionPos maxSection = SectionPos.of(max);
        for (SectionPos section : SectionPos.betweenClosedStream(minSection.x(), minSection.y(), minSection.z(),
                maxSection.x(), maxSection.y(), maxSection.z()).toList()) {
            if (!mayContainLikedBlock(section, likedBlocks)) continue;
            BlockPos from = BlockPos.max(min, section.origin());
            BlockPos to = BlockPos.min(max, section.origin().offset(15, 15, 15));
            for (BlockPos pos : BlockPos.betweenClosed(from, to)) {
                if ((nearest == null || pos.distSqr(center) < nearest.distSqr(center))
                        && likedBlocks.contains(level.getBlockState(pos).getBlock())) {
                    nearest = pos.immutable();
                }
            }
        }
        return nearest;
    }

    private boolean mayContainLikedBlock(SectionPos sectionPos, List<Block> blocks) {
        LevelChunk chunk = level.getChunk(sectionPos.x(), sectionPos.z());
        int index = chunk.getSectionIndexFromSectionY(sectionPos.y());
        if (index < 0 || index >= chunk.getSectionsCount()) return false;
        LevelChunkSection section = chunk.getSection(index);
        return !section.hasOnlyAir() && section.maybeHas(state -> blocks.contains(state.getBlock()));
    }

    @Override
    protected void performCustomTick() {
        visibleTicks++;
        float fadeIn = (float) visibleTicks / 20;
        float fadeOut = (float) (this.lifetime - this.age) / FADE_OUT_TICKS;
        this.setAlpha(Math.clamp(Math.min(fadeIn, fadeOut), 0, 1));
        updateFlash();
    }

    private void updateFlash() {
        this.previousGlow = this.glow;
        double age = getSwarmAge();
        double offset = flashOffset * Mth.lerp(Math.exp(-age / 400), 0.08, 1);
        double flashTicks = Mth.frac(age / flashPeriod + offset) * flashPeriod;
        boolean flashing = flashTicks < FLASH_FRAMES;
        this.glow = flashing ? (float) Math.sin(flashTicks / FLASH_FRAMES * Math.PI) : 0;
        this.setSprite(this.spriteSet.get(flashing ? (int) flashTicks : 0, FLASH_FRAMES - 1));
    }

    @Override
    public int getLightCoords(float partialTick) {
        int worldLight = super.getLightCoords(partialTick);
        int glowLight = (int) (240 * Mth.lerp(partialTick, previousGlow, glow));
        return worldLight & 0xFF0000 | Math.max(worldLight & 0xFF, glowLight);
    }

    void buzz() {
        SoundHelper.sound(SoundEvents.FIREFLY_BUSH_IDLE).at(this.x, this.y, this.z).withSource(SoundSource.AMBIENT)
                .withVolume(0.1f).withPitch(0.3f, 0.8f).play(level, this.random);
    }


    public record Factory(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level,
                                       double x, double y, double z,
                                       double xSpeed, double ySpeed, double zSpeed, RandomSource randomSource) {
            return new FireflyParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, sprites);
        }
    }
}
