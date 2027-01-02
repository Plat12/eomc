package net.plat12.essenceofminecraft.util.savedata;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.network.PacketDistributor;
import net.plat12.essenceofminecraft.data.gen.advancement.ModAdvancements;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.entity.ModEntities;
import net.plat12.essenceofminecraft.entity.entities.EndLightningBoltEntity;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.ModUtils;
import net.plat12.essenceofminecraft.util.misc.NaturalSize;
import net.plat12.essenceofminecraft.util.payload.servertoclient.BulkParticlePacket;
import net.plat12.essenceofminecraft.util.payload.servertoclient.SkyFlashPacket;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;
import static net.plat12.essenceofminecraft.util.ModUtils.*;

public class EndPhenomenaManager extends SavedData {
    public static final SavedDataType<EndPhenomenaManager> TYPE = new SavedDataType<>(
            modIdentifier("end_phenomena"),
            EndPhenomenaManager::new,
            RecordCodecBuilder.create(
                    i -> i.group(
                            Codec.LONG.optionalFieldOf("nextStorm", -1L).forGetter(m -> m.nextStorm),
                            Codec.LONG.optionalFieldOf("buildupEnd", -1L).forGetter(m -> m.buildupEnd),
                            Codec.LONG.optionalFieldOf("nextStrike", -1L).forGetter(m -> m.nextStrike),
                            Codec.INT.optionalFieldOf("strikesLeft", 0).forGetter(m -> m.strikesLeft),
                            PendingStrike.CODEC.listOf().optionalFieldOf("pendingStrikes", List.of()).forGetter(m -> m.pendingStrikes),
                            Codec.LONG.fieldOf("nextPhantomSpawnAttempt").forGetter(m -> m.nextPhantomSpawnAttempt)
                    ).apply(i, EndPhenomenaManager::new)));
    private static final int BUILDUP_TICKS = 1200;
    private static final int ARC_POINTS_PER_SEGMENT = 4;
    private static final double ARC_SEGMENT_LENGTH = 0.5;
    private static final double ARC_JITTER = 0.35;
    private static final int RUMBLE_DISTANCE = 24;
    private static final int ATTEMPTS = 32;
    private static final int MAX_RADIUS = 128;
    private static final int VOID_RADIUS = 1024;
    private static final int VOID_RADIUS_SQR = VOID_RADIUS * VOID_RADIUS;
    private static final int END_ISLAND_RADIUS = 200;
    private static final int END_ISLAND_RADIUS_SQR = END_ISLAND_RADIUS * END_ISLAND_RADIUS;


    private static final double VOID_BELT_MIDDLE = (END_ISLAND_RADIUS + VOID_RADIUS) / 2.0;
    private static final double VOID_BELT_HALF_WIDTH = (VOID_RADIUS - END_ISLAND_RADIUS) / 2.0;

    private final List<PendingStrike> pendingStrikes = new ArrayList<>();
    private long nextStorm = -1;
    private long buildupEnd = -1;
    private long nextStrike = -1;
    private int strikesLeft = 0;
    private long nextPhantomSpawnAttempt = -1;
    private @Nullable UUID stormTarget;


    private EndPhenomenaManager(long nextStorm, long buildupEnd, long nextStrike, int strikesLeft, List<PendingStrike> pendingStrikes, long nextPhantomSpawnAttempt) {
        this.nextStorm = nextStorm;
        this.buildupEnd = buildupEnd;
        this.nextStrike = nextStrike;
        this.strikesLeft = strikesLeft;
        this.pendingStrikes.addAll(pendingStrikes);
        this.nextPhantomSpawnAttempt = nextPhantomSpawnAttempt;
    }

    private EndPhenomenaManager() {
    }

    public static EndPhenomenaManager getOrCreate(ServerLevel level) {
        return level.dimension().equals(Level.END) ? ModUtils.getSavedData(TYPE, level) : null;
    }


    public static void tick(ServerLevel level) {
        EndPhenomenaManager manager = getOrCreate(level);
        if (manager == null) return;
        long currentTime = level.getGameTime();
        RandomSource random = level.getRandom();

        if (ModConfig.Progression.End.SPAWN_VOID_FINGERS.getAsBoolean()) {
            manager.tickStorm(level, random, currentTime);
            manager.tickPendingStrikes(level, random, currentTime);
        }
        if (ModConfig.Progression.End.SPAWN_PHANTOMS.getAsBoolean()) {
            manager.tickPhantoms(level, random, currentTime);
        }
    }

    private static void trySpawnPhantoms(ServerLevel level, ServerPlayer player, RandomSource random) {
        BlockPos playerPos = player.blockPosition();
        double depth = getVoidBeltDepth(playerPos);
        if (random.nextDouble() >= Mth.lerp(depth, 0.2, 1.0)
                || level.getHeight(Heightmap.Types.MOTION_BLOCKING, playerPos.getX(), playerPos.getZ())
                > player.getEyeY()) return;

        int maxNearby = intRound(Mth.lerp(depth, 6, 36));
        int nearby = level.getEntitiesOfClass(Phantom.class, player.getBoundingBox().inflate(96)).size();
        int count = Math.min(random.nextIntBetweenInclusive(2, intRound(Mth.lerp(depth, 3, 12))), maxNearby - nearby);
        if (count <= 0) return;

        float yaw = player.getYRot() + (player.isFallFlying()
                ? Mth.randomBetween(random, -45, 45)
                : 180 + Mth.randomBetween(random, -90, 90));
        BlockPos flockPos = BlockPos.containing(player.position()
                .add(Vec3.directionFromRotation(0, yaw).scale(random.nextIntBetweenInclusive(40, 64))));
        if (!level.isPositionEntityTicking(flockPos)) return;
        flockPos = flockPos.atY(depth > 0
                ? Math.max(24, playerPos.getY() + random.nextIntBetweenInclusive(-24, 32))
                :
                Math.max(playerPos.getY(), level.getHeight(Heightmap.Types.MOTION_BLOCKING, flockPos.getX(), flockPos.getZ()))
                        + random.nextIntBetweenInclusive(12, 28));

        SpawnGroupData spawnGroupData = null;
        for (int i = 0; i < count; i++) {
            BlockPos spawnPos = flockPos.offset(random.nextIntBetweenInclusive(-6, 6),
                    random.nextIntBetweenInclusive(-3, 3), random.nextIntBetweenInclusive(-6, 6));
            if (!NaturalSpawner.isValidEmptySpawnBlock(level, spawnPos, level.getBlockState(spawnPos),
                    level.getFluidState(spawnPos), EntityTypes.PHANTOM)) continue;
            Phantom phantom = EntityTypes.PHANTOM.create(level, EntitySpawnReason.NATURAL);
            if (phantom == null) continue;
            phantom.snapTo(spawnPos, yaw + 180, 0.0F);
            spawnGroupData = EventHooks.finalizeMobSpawn(phantom, level, level.getCurrentDifficultyAt(spawnPos),
                    EntitySpawnReason.NATURAL, spawnGroupData);
            phantom.anchorPoint = playerPos.above(random.nextIntBetweenInclusive(20, 32));
            if (depth > 0) {
                NaturalSize.setNaturalSize(phantom, 1 + depth);
            }
            level.addFreshEntityWithPassengers(phantom);
        }
    }

    private static boolean isInOuterEnd(Entity entity) {
        return isInOuterEnd(entity.getX(), entity.getZ());
    }

    public static boolean isInOuterEnd(double x, double z) {
        return x * x + z * z > VOID_RADIUS_SQR;
    }

    private static void playRumbleEffects(ServerLevel level, Vec3 center, RandomSource random, float progress) {
        double angle = random.nextDouble() * Mth.TWO_PI;
        Vec3 source = center.add(Math.cos(angle) * RUMBLE_DISTANCE, RUMBLE_DISTANCE, Math.sin(angle) * RUMBLE_DISTANCE);
        SoundHelper.sound(ModSounds.END_LIGHTNING_THUNDER).at(source).withSource(SoundSource.WEATHER)
                .withVolume(Mth.lerp(progress, 3.0f, 8.0f)).withPitch(0.5f, 0.8f).play(level, random);
        PacketDistributor.sendToPlayersNear(level, null, center.x, center.y, center.z, MAX_RADIUS,
                new SkyFlashPacket(4));
    }

    public static boolean tearOpen(ServerLevel level, BlockPos center, RandomSource random) {
        EndPhenomenaManager manager = getOrCreate(level);
        if (manager == null) return false;

        long warningTime = level.getGameTime() + 20;
        int strikeCount = ModConfig.Progression.End.ThinSpots.STRIKES.getAsInt();
        List<PendingStrike> strikes = new ArrayList<>();
        for (int i = 0; i < strikeCount; i++) {
            Optional<BlockPos> pos = findStrikePos(level, center, random, 12);
            if (pos.isEmpty()) return false;
            strikes.add(PendingStrike.create(pos.get(), warningTime + (long) i * 60, random));
        }

        manager.pendingStrikes.addAll(strikes);
        manager.setDirty();
        playRumbleEffects(level, Vec3.atCenterOf(center), random, 1.0f);
        return true;
    }

    private static void warnOfStrike(ServerLevel level, PendingStrike strike, RandomSource random, long currentTime) {
        long elapsed = currentTime - strike.warningTime();
        float progress = elapsed / (float) (strike.strikeTime() - strike.warningTime());
        Vec3 center = Vec3.atBottomCenterOf(strike.pos().above());

        if (elapsed % 2 == 0) {
            BulkParticlePacket particles = BulkParticlePacket.create();
            for (int arc = 0; arc < 5; arc++) {
                double angle = random.nextDouble() * Mth.TWO_PI;
                Vec3 outward = new Vec3(Math.cos(angle), 0, Math.sin(angle));
                Vec3 sideways = new Vec3(-outward.z, 0, outward.x);
                double outerRadius = EndLightningBoltEntity.DAMAGE_RADIUS * doubleInRange(0.85, 1.15, random);
                double innerRadius = Math.max(0, outerRadius * (1.0 - Mth.lerp(progress, 0.25f, 1.0f)
                        * doubleInRange(0.7, 1.2, random)));

                Vec3 from = center.add(outward.scale(outerRadius));
                for (double radius = outerRadius - ARC_SEGMENT_LENGTH;
                     radius > innerRadius - ARC_SEGMENT_LENGTH; radius -= ARC_SEGMENT_LENGTH) {
                    Vec3 to = center.add(outward.scale(Math.max(radius, innerRadius)))
                            .add(sideways.scale(doubleInRange(-ARC_JITTER, ARC_JITTER, random)))
                            .add(0, random.nextDouble() * 0.5, 0);
                    for (int point = 0; point < ARC_POINTS_PER_SEGMENT; point++) {
                        Vec3 pos = from.lerp(to, point / (double) ARC_POINTS_PER_SEGMENT);
                        particles.add(ParticleTypes.ELECTRIC_SPARK, pos.x, pos.y, pos.z, 0, 0, 0);
                    }
                    from = to;
                }
            }
            particles.compress();
            PacketDistributor.sendToPlayersNear(level, null, center.x, center.y, center.z, MAX_RADIUS, particles);
            level.sendParticles(ParticleTypes.END_ROD, true, true,
                    center.x, center.y + 4, center.z, 2, 0.1, 2.5, 0.1, 0.01);
        }

        if (elapsed == 0) {
            SoundHelper.sound(ModSounds.END_LIGHTNING_CHARGE).at(center).withSource(SoundSource.WEATHER)
                    .withRange(64).withPitch(0.5f).play(level, random);
        }
    }

    private static Optional<BlockPos> findStrikePos(ServerLevel level, BlockPos center, RandomSource random, int nearRadius) {
        Optional<BlockPos> lightningRod = Util.getRandomSafe(
                getPoiInRange(level, PoiTypes.LIGHTNING_ROD.value(), center, MAX_RADIUS)
                        .filter(level::canSeeSky).toList(), random);
        return lightningRod
                .or(() -> findExposedEndStone(level, center, random, nearRadius))
                .or(() -> findExposedEndStone(level, center, random, MAX_RADIUS));
    }

    private static Optional<BlockPos> findExposedEndStone(ServerLevel level, BlockPos center, RandomSource random, int radius) {
        int maxY = level.getMaxY();
        int minY = level.getMinY();
        for (int i = 0; i < ATTEMPTS; i++) {
            BlockPos column = center.offset(
                    random.nextIntBetweenInclusive(-radius, radius),
                    0,
                    random.nextIntBetweenInclusive(-radius, radius));

            BlockHitResult hit = level.clip(new ClipContext(
                    Vec3.atCenterOf(column.atY(maxY)),
                    Vec3.atCenterOf(column.atY(minY)),
                    ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE,
                    CollisionContext.empty()
            ));

            if (hit.getType() != HitResult.Type.MISS && level.getBlockState(hit.getBlockPos()).is(Blocks.END_STONE)
                    && !level.isEmptyBlock(hit.getBlockPos().below())) {
                return Optional.of(hit.getBlockPos());
            }
        }
        return Optional.empty();
    }

    private void tickPhantoms(ServerLevel level, RandomSource random, long currentTime) {
        if (nextPhantomSpawnAttempt < 0) {
            setNextPhantomSpawnAttempt(random, currentTime);
        }
        if (nextPhantomSpawnAttempt <= currentTime) {
            if (level.isSpawningMonsters()) {
                level.players().stream().filter(p -> !p.isSpectator())
                        .forEach(p -> trySpawnPhantoms(level, p, random));
            }
            setNextPhantomSpawnAttempt(random, currentTime);
        }
    }

    private void tickStorm(ServerLevel level, RandomSource random, long currentTime) {
        if (nextStorm < 0) {
            setNextStorm(random, currentTime);
        }

        if (strikesLeft <= 0) {
            if (nextStorm <= currentTime) {
                startStorm(level, random, currentTime);
            }
            return;
        }

        Optional<ServerPlayer> target = getStormTarget(level, random);
        if (currentTime < buildupEnd) {
            float progress = 1.0f - (buildupEnd - currentTime) / (float) BUILDUP_TICKS;
            target.ifPresent(player -> {
                if (random.nextInt(Mth.lerpInt(progress, 160, 30)) == 0) {
                    playRumbleEffects(level, player.position(), random, progress);
                }
            });
        } else if (nextStrike <= currentTime) {
            target.flatMap(player -> findStrikePos(level, player.blockPosition(), random, 32))
                    .ifPresent(pos -> pendingStrikes.add(PendingStrike.create(pos, currentTime, random)));
            nextStrike = currentTime + random.nextIntBetweenInclusive(240, 480);
            strikesLeft--;
            if (strikesLeft <= 0) {
                stormTarget = null;
                setNextStorm(random, currentTime);
            }
            setDirty();
        }
    }

    private void startStorm(ServerLevel level, RandomSource random, long currentTime) {
        if (getStormTarget(level, random).isEmpty()) {
            nextStorm = currentTime + 2 * 1200;
        } else {
            strikesLeft = intInRange(ModConfig.Progression.End.Storms.MIN_STRIKES.getAsInt(),
                    ModConfig.Progression.End.Storms.MAX_STRIKES.getAsInt(), random);
            buildupEnd = currentTime + BUILDUP_TICKS;
            nextStrike = buildupEnd;
        }
        setDirty();
    }

    private Optional<ServerPlayer> getStormTarget(ServerLevel level, RandomSource random) {
        List<ServerPlayer> players = level.getPlayers(EndPhenomenaManager::isInOuterEnd);
        Optional<ServerPlayer> target = players.stream().filter(p -> p.getUUID().equals(stormTarget)).findFirst()
                .or(() -> Util.getRandomSafe(players, random));
        stormTarget = target.map(Entity::getUUID).orElse(null);
        return target;
    }

    private void tickPendingStrikes(ServerLevel level, RandomSource random, long currentTime) {
        boolean removed = pendingStrikes.removeIf(strike -> {
            if (!level.isLoaded(strike.pos())) return currentTime > strike.strikeTime() + 1200;
            if (currentTime < strike.warningTime()) return false;
            if (strike.strikeTime() <= currentTime) {
                summonLightning(level, strike.pos(), random);
                return true;
            }
            warnOfStrike(level, strike, random, currentTime);
            return false;
        });
        if (removed) {
            setDirty();
        }
    }

    public static void summonLightning(ServerLevel level, BlockPos pos, RandomSource random) {
        EndLightningBoltEntity bolt = ModEntities.END_LIGHTNING_BOLT.get().create(level, EntitySpawnReason.EVENT);
        if (bolt == null) return;
        bolt.snapTo(Vec3.atLowerCornerOf(pos.above()).add(random.nextDouble(), 0, random.nextDouble()), random.nextFloat(), random.nextFloat());
        level.addFreshEntity(bolt);
        ModAdvancements.grantCriteriaInSight(Vec3.atCenterOf(pos.above()), level, 256, "see_void_finger");
    }

    public static double getVoidBeltDepth(BlockPos pos) {
        long x = pos.getX();
        long z = pos.getZ();
        long originDistSqr = x * x + z * z;

        if (originDistSqr <= EndPhenomenaManager.END_ISLAND_RADIUS_SQR
                || originDistSqr >= EndPhenomenaManager.VOID_RADIUS_SQR) {
            return 0.0D;
        }

        double normalized = (Math.sqrt(originDistSqr) - EndPhenomenaManager.VOID_BELT_MIDDLE)
                / EndPhenomenaManager.VOID_BELT_HALF_WIDTH;
        return Math.clamp(1.0D - (normalized * normalized), 0.0D, 1.0D);
    }

    private void setNextPhantomSpawnAttempt(RandomSource random, long currentTime) {
        nextPhantomSpawnAttempt = currentTime + 20L * random.nextIntBetweenInclusive(10, 20);
        setDirty();
    }

    private void setNextStorm(RandomSource random, long currentTime) {
        nextStorm = currentTime + intInRange(
                1200 * ModConfig.Progression.End.Storms.MIN_MINUTES_BETWEEN_STORMS.getAsInt(),
                1200 * ModConfig.Progression.End.Storms.MAX_MINUTES_BETWEEN_STORMS.getAsInt(), random);
        setDirty();
    }

    private record PendingStrike(BlockPos pos, long warningTime, long strikeTime) {
        private static final Codec<PendingStrike> CODEC = RecordCodecBuilder.create(i -> i.group(
                BlockPos.CODEC.fieldOf("pos").forGetter(PendingStrike::pos),
                Codec.LONG.fieldOf("warningTime").forGetter(PendingStrike::warningTime),
                Codec.LONG.fieldOf("strikeTime").forGetter(PendingStrike::strikeTime)
        ).apply(i, PendingStrike::new));

        private static PendingStrike create(BlockPos pos, long warningTime, RandomSource random) {
            return new PendingStrike(pos, warningTime,
                    warningTime + random.nextIntBetweenInclusive(60, 100));
        }
    }
}
