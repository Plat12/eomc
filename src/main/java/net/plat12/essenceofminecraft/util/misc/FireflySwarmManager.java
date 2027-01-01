package net.plat12.essenceofminecraft.util.misc;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.plat12.essenceofminecraft.block.blocks.functional.FireflyJarBlock.FireflyVariant;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.util.ModUtils;
import net.plat12.essenceofminecraft.util.payload.servertoclient.FireflySwarmPacket;
import net.plat12.essenceofminecraft.util.payload.servertoclient.FireflySwarmRemovalPacket;

import java.util.*;

import static net.plat12.essenceofminecraft.util.ModUtils.isFireflyLiked;

public class FireflySwarmManager {
    public static final double VIEW_RANGE = 48;
    public static final int MAX_FIREFLIES = 600;


    private static final double OTHER_BIOME_ABUNDANCE = 0.1;

    private static final Map<ResourceKey<Level>, List<TrackedSwarm>> SWARMS = new HashMap<>();
    private static int nextId = 0;

    public static void clear() {
        SWARMS.clear();
    }

    public static void tick(ServerLevel level) {
        if (level.getGameTime() % 20 != 0) return;
        updateSwarms(level);
        for (ServerPlayer player : level.players()) {
            if (!player.isSpectator()) {
                trySpawnAround(level, player);
            }
        }
    }

    public static void spawnSwarm(ServerLevel level, Vec3 home, FireflyVariant variant, int count, float spread, boolean leavesAtDawn) {
        FireflySwarm swarm = new FireflySwarm(nextId++, level.getRandom().nextLong(), home, variant, count, spread, level.getGameTime());
        TrackedSwarm tracked = new TrackedSwarm(swarm, leavesAtDawn && !livesInCaves(variant), new HashSet<>());
        SWARMS.computeIfAbsent(level.dimension(), _ -> new ArrayList<>()).add(tracked);
        tracked.updateViewers(level);
    }

    public static int countNear(ServerLevel level, Vec3 pos, double range) {
        return SWARMS.getOrDefault(level.dimension(), List.of()).stream()
                .map(TrackedSwarm::swarm)
                .filter(swarm -> swarm.home().closerThan(pos, range))
                .mapToInt(FireflySwarm::count).sum();
    }

    public static boolean livesInCaves(FireflyVariant variant) {
        return variant.getBiome() != null && ModUtils.FIREFLY_LIGHT_OVERRIDE_BIOMES.contains(variant.getBiome());
    }

    public static boolean isNightAndDry(Level level) {
        return (level.dimension() != Level.OVERWORLD || level.isDarkOutside()) && !level.isRaining();
    }

    public static boolean hasOpenSpace(Level level, BlockPos pos) {
        int openBlocks = 0;
        for (BlockPos nearby : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
            if (isOpenBlock(level, nearby) && ++openBlocks >= 13) return true;
        }
        return false;
    }

    private static boolean isOpenBlock(Level level, BlockPos pos) {
        return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty() && level.getFluidState(pos).isEmpty();
    }

    private static void updateSwarms(ServerLevel level) {
        List<TrackedSwarm> swarms = SWARMS.get(level.dimension());
        if (swarms == null) return;
        boolean nightAndDry = isNightAndDry(level);
        Iterator<TrackedSwarm> iterator = swarms.iterator();
        while (iterator.hasNext()) {
            TrackedSwarm tracked = iterator.next();
            if (level.getGameTime() - tracked.swarm.startTime() >= FireflySwarm.MAX_LIFETIME) {
                iterator.remove();
            } else if (tracked.leavesAtDawn && !nightAndDry) {
                tracked.viewers.forEach(player -> PacketDistributor.sendToPlayer(player, new FireflySwarmRemovalPacket(tracked.swarm.id())));
                iterator.remove();
            } else {
                tracked.updateViewers(level);
            }
        }
    }

    private static void trySpawnAround(ServerLevel level, ServerPlayer player) {
        if (!ModConfig.World.FIREFLIES.getAsBoolean()) return;
        int nearby = countNear(level, player.position(), VIEW_RANGE);
        if (nearby >= MAX_FIREFLIES) return;

        RandomSource random = level.getRandom();
        for (int i = 0; i < 8; i++) {
            BlockPos pos = findSpawnPos(level, player.blockPosition(), random);
            if (pos == null) continue;

            ResourceKey<Biome> biome = level.getBiome(pos).key();
            double abundance = getAbundance(level, pos, biome);
            double population = 160 * abundance;
            boolean plentiful = abundance > OTHER_BIOME_ABUNDANCE;
            int count = plentiful ? random.nextIntBetweenInclusive(6, 24) : random.nextIntBetweenInclusive(2, 6);
            double chance = 0.35 * (1 - nearby / population) * Math.min(1, population / count);
            if (population > 0 && random.nextDouble() < chance) {
                spawnSwarm(level, Vec3.atCenterOf(pos), FireflyVariant.byBiome(biome),
                        Math.min(count, MAX_FIREFLIES - nearby), 2.5f, true);
            }
            return;
        }
    }

    private static BlockPos findSpawnPos(ServerLevel level, BlockPos center, RandomSource random) {
        double angle = random.nextDouble() * Mth.TWO_PI;
        double distance = Mth.lerp(Math.sqrt(random.nextDouble()), 10, 40);
        int x = Mth.floor(center.getX() + 0.5 + Math.cos(angle) * distance);
        int z = Mth.floor(center.getZ() + 0.5 + Math.sin(angle) * distance);
        BlockPos pos = new BlockPos(x, center.getY() + random.nextIntBetweenInclusive(-8, 16), z);
        if (!level.isLoaded(pos)) return null;

        BlockPos spawnPos = isCaveBiome(level, pos) ? findCavePos(level, pos, random) : findSurfacePos(level, center, x, z, random);
        return spawnPos != null && hasOpenSpace(level, spawnPos) ? spawnPos : null;
    }

    private static BlockPos findCavePos(ServerLevel level, BlockPos pos, RandomSource random) {
        if (!isOpenBlock(level, pos)) return null;
        BlockPos.MutableBlockPos floor = pos.mutable();
        for (int i = 0; i < 12; i++) {
            floor.move(Direction.DOWN);
            if (!isOpenBlock(level, floor)) {
                return floor.above(Math.min(random.nextIntBetweenInclusive(1, 4), pos.getY() - floor.getY()));
            }
        }
        return null;
    }

    private static BlockPos findSurfacePos(ServerLevel level, BlockPos center, int x, int z, RandomSource random) {
        if (!level.isDarkOutside() || level.isRaining()) return null;
        int surface = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        if (Math.abs(surface - center.getY()) > 24) return null;
        BlockPos pos = new BlockPos(x, surface + random.nextIntBetweenInclusive(0, 3), z);
        return isCaveBiome(level, pos) || level.getBrightness(LightLayer.BLOCK, pos) > 5 ? null : pos;
    }

    private static boolean isCaveBiome(ServerLevel level, BlockPos pos) {
        return ModUtils.FIREFLY_LIGHT_OVERRIDE_BIOMES.contains(level.getBiome(pos).key());
    }

    private static double getAbundance(ServerLevel level, BlockPos pos, ResourceKey<Biome> biome) {
        if (ModUtils.FIREFLY_LIGHT_OVERRIDE_BIOMES.contains(biome)) return 0.7;
        double abundance = isFireflyLiked(level, biome) ? 1.0 : OTHER_BIOME_ABUNDANCE;
        double distanceFromMidnight = (level.getOverworldClockTime() % 24000 - 18000) / 2330D;
        double nightFactor = Math.exp(-(distanceFromMidnight * distanceFromMidnight) / 2);
        return abundance * nightFactor * getMoonFactor(level, pos);
    }

    private static double getMoonFactor(ServerLevel level, BlockPos pos) {
        return switch (level.environmentAttributes().getValue(EnvironmentAttributes.MOON_PHASE, pos).index()) {
            case 0 -> 1.2;
            case 2, 6 -> 0.8;
            case 3, 5 -> 0.4;
            case 4 -> 0.05;
            default -> 1;
        };
    }

    private record TrackedSwarm(FireflySwarm swarm, boolean leavesAtDawn, Set<ServerPlayer> viewers) {
        private void updateViewers(ServerLevel level) {
            viewers.removeIf(player -> player.isRemoved() || player.level() != level);
            for (ServerPlayer player : level.players()) {
                if (!viewers.contains(player) && player.position().closerThan(swarm.home(), VIEW_RANGE)) {
                    viewers.add(player);
                    PacketDistributor.sendToPlayer(player, new FireflySwarmPacket(swarm));
                } else if (viewers.contains(player) && !player.position().closerThan(swarm.home(), 56)) {
                    viewers.remove(player);
                    PacketDistributor.sendToPlayer(player, new FireflySwarmRemovalPacket(swarm.id()));
                }
            }
        }
    }
}
