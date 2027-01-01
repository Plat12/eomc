package net.plat12.essenceofminecraft.util.savedata;

import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.block.blocks.VoidGlassOreBlock;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;

import java.util.*;
import java.util.stream.Stream;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;
import static net.plat12.essenceofminecraft.util.ModUtils.doubleInRange;
import static net.plat12.essenceofminecraft.util.ModUtils.getSavedData;

public class ThinSpotManager extends SavedData {
    public static final SavedDataType<ThinSpotManager> TYPE = new SavedDataType<>(
            modIdentifier("thin_spots"),
            ThinSpotManager::new,
            Codec.LONG.listOf().fieldOf("closedRegions").codec()
                    .xmap(ThinSpotManager::new, m -> List.copyOf(m.closedRegions)));

    private static final double TEAR_RADIUS = 5;
    private static final int WISP_PARTICLES = 4;
    private static final double WISP_SPREAD = 0.06;

    private final LongSet closedRegions = new LongOpenHashSet();
    private final Long2ObjectMap<Optional<BlockPos>> spots = new Long2ObjectOpenHashMap<>();
    private final Map<ServerPlayer, Long> nextPulses = new WeakHashMap<>();

    private ThinSpotManager() {
    }

    private ThinSpotManager(List<Long> closedRegions) {
        this.closedRegions.addAll(closedRegions);
    }

    private static int getSpotSpacing() {
        return ModConfig.Progression.End.ThinSpots.SPACING.getAsInt();
    }

    private static Optional<ThinSpotManager> get(ServerLevel level) {
        return level.dimension().equals(Level.END) && ModConfig.Progression.End.SPAWN_VOID_FINGERS.get()
                ? Optional.of(getSavedData(TYPE, level)) : Optional.empty();
    }

    public static void senseThinSpots(ServerLevel level, ServerPlayer player) {
        get(level).ifPresent(manager -> manager.playSensingEffects(level, player));
    }

    public static boolean tearOpen(ServerLevel level, BlockPos pos, RandomSource random) {
        return get(level).map(manager -> manager.tearNearestSpot(level, pos, random)).orElse(false);
    }

    private void playSensingEffects(ServerLevel level, ServerPlayer player) {
        long currentTime = level.getGameTime();
        if (nextPulses.getOrDefault(player, 0L) > currentTime) return;

        Optional<BlockPos> spot = findNearestSpot(level, player.blockPosition());
        double distance = spot.map(pos -> getHorizontalDistance(pos, player.blockPosition())).orElse(Double.MAX_VALUE);
        double senseRadius = getSpotSpacing() * ModConfig.Progression.End.ThinSpots.SENSING_RANGE.getAsDouble();
        if (distance > senseRadius) {
            nextPulses.put(player, currentTime + 20);
            return;
        }

        boolean onSpot = distance <= TEAR_RADIUS;
        float closeness = onSpot ? 1.0f
                : 1.0f - (float) Math.sqrt((distance - TEAR_RADIUS) / (senseRadius - TEAR_RADIUS));
        if (ModConfig.Progression.End.ThinSpots.SENSING_SOUND.getAsBoolean()) {
            float pitch = onSpot ? 2.0f : Mth.lerp(closeness, 0.5f, 1.6f);
            SoundHelper.sound(ModSounds.VOID_GLASS_SENSE).boundTo(player).withSource(player.getSoundSource())
                    .withVolume(0.5f).withPitch(pitch).play(level);
        }
        if (ModConfig.Progression.End.ThinSpots.SENSING_WISP.getAsBoolean()) {
            spawnWisp(level, player, onSpot ? new Vec3(0, -1, 0) : getDirectionToSpot(spot.get(), player));
        }
        nextPulses.put(player, currentTime + Mth.lerpInt(closeness, 50, 6));
    }

    private static Vec3 getDirectionToSpot(BlockPos spot, ServerPlayer player) {
        return new Vec3(spot.getX() + 0.5 - player.getX(), 0, spot.getZ() + 0.5 - player.getZ()).normalize();
    }

    private static void spawnWisp(ServerLevel level, ServerPlayer player, Vec3 direction) {
        RandomSource random = level.getRandom();
        Vec3 start = player.getEyePosition().add(player.getLookAngle().scale(0.8)).add(0, -0.3, 0);
        for (int i = 0; i < WISP_PARTICLES; i++) {
            double speed = Mth.lerp(i / (double) (WISP_PARTICLES - 1), 0.06, 0.14);
            level.sendParticles(player, ParticleTypes.REVERSE_PORTAL, false, false,
                    start.x + doubleInRange(-WISP_SPREAD, WISP_SPREAD, random),
                    start.y + doubleInRange(-WISP_SPREAD, WISP_SPREAD, random),
                    start.z + doubleInRange(-WISP_SPREAD, WISP_SPREAD, random),
                    0, direction.x, direction.y, direction.z, speed);
        }
    }

    private boolean tearNearestSpot(ServerLevel level, BlockPos pos, RandomSource random) {
        Optional<BlockPos> spot = findNearestSpot(level, pos).filter(s -> getHorizontalDistance(s, pos) <= TEAR_RADIUS);
        if (spot.isEmpty() || !EndPhenomenaManager.tearOpen(level, pos, random)) return false;

        closedRegions.add(getRegionAt(spot.get()));
        setDirty();
        level.getPlayers(player -> EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(player)
                        && player.blockPosition().closerThan(pos, ModConfig.Progression.End.Endermen.ANGER_RADIUS.getAsInt()))
                .forEach(VoidGlassOreBlock::angerEndermen);
        return true;
    }

    private Optional<BlockPos> findNearestSpot(ServerLevel level, BlockPos pos) {
        int regionX = Math.floorDiv(pos.getX(), getSpotSpacing());
        int regionZ = Math.floorDiv(pos.getZ(), getSpotSpacing());
        int searchedRegions = Mth.ceil(ModConfig.Progression.End.ThinSpots.SENSING_RANGE.getAsDouble());
        Stream.Builder<BlockPos> nearby = Stream.builder();
        for (int x = regionX - searchedRegions; x <= regionX + searchedRegions; x++) {
            for (int z = regionZ - searchedRegions; z <= regionZ + searchedRegions; z++) {
                long region = ChunkPos.pack(x, z);
                if (!closedRegions.contains(region)) {
                    spots.computeIfAbsent(region, r -> generateSpot(level, r)).ifPresent(nearby);
                }
            }
        }
        return nearby.build().min(Comparator.comparingDouble(spot -> getHorizontalDistance(spot, pos)));
    }

    private static Optional<BlockPos> generateSpot(ServerLevel level, long region) {
        int regionX = ChunkPos.getX(region);
        int regionZ = ChunkPos.getZ(region);
        PositionalRandomFactory randomFactory = RandomSource.create(level.getSeed()).forkPositional();
        RandomSource random = randomFactory.at(regionX, 7919, regionZ);
        int spacing = getSpotSpacing();
        int minSeparation = spacing / 4;
        for (int i = 0; i < 8; i++) {
            int x = regionX * spacing + random.nextInt(spacing - minSeparation);
            int z = regionZ * spacing + random.nextInt(spacing - minSeparation);
            if (EndPhenomenaManager.isInOuterEnd(x, z)
                    && level.getChunkSource().getGenerator().getFirstFreeHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG,
                    level, level.getChunkSource().randomState()) > level.getMinY()) {
                return Optional.of(new BlockPos(x, 0, z));
            }
        }
        return Optional.empty();
    }

    private static long getRegionAt(BlockPos pos) {
        return ChunkPos.pack(Math.floorDiv(pos.getX(), getSpotSpacing()), Math.floorDiv(pos.getZ(), getSpotSpacing()));
    }

    private static double getHorizontalDistance(BlockPos a, BlockPos b) {
        return Math.hypot(a.getX() - b.getX(), a.getZ() - b.getZ());
    }
}
