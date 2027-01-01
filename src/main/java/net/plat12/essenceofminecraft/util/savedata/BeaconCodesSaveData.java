package net.plat12.essenceofminecraft.util.savedata;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongRBTreeSet;
import it.unimi.dsi.fastutil.longs.LongSortedSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BeaconBeamOwner;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;

import java.util.*;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;
import static net.plat12.essenceofminecraft.util.ModUtils.*;

public class BeaconCodesSaveData extends SavedData {


    private static final Codec<LongSortedSet> POSITIONS_CODEC = BlockPos.CODEC.listOf().xmap(
            positions -> new LongRBTreeSet(positions.stream().mapToLong(BlockPos::asLong).toArray()),
            positions -> positions.longStream().mapToObj(BlockPos::of).toList());
    public static final SavedDataType<BeaconCodesSaveData> TYPE = new SavedDataType<>(
            modIdentifier("beacon_codes"),
            BeaconCodesSaveData::new,
            mapCodec(Codec.INT, POSITIONS_CODEC).xmap(BeaconCodesSaveData::new, data -> data.beacons));

    private final Int2ObjectMap<LongSortedSet> beacons = new Int2ObjectOpenHashMap<>();

    private BeaconCodesSaveData() {
    }

    private BeaconCodesSaveData(Map<Integer, LongSortedSet> beacons) {
        this.beacons.putAll(beacons);
    }

    public static BeaconCodesSaveData getOrCreate(ServerLevel level) {
        return getSavedData(TYPE, level);
    }


    private static OptionalInt getCode(List<BeaconBeamOwner.Section> sections) {
        return sections.size() > 1 ? OptionalInt.of(sections.getLast().getColor()) : OptionalInt.empty();
    }

    public static Either<String, GlobalPos> getTravelPos(ServerLevel level, BlockPos pos, BeaconBlockEntity beacon) {
        OptionalInt optionalCode = getCode(beacon.getBeamSections());
        if (optionalCode.isEmpty()) return Either.left("no_code");
        int code = optionalCode.getAsInt();

        GlobalPos origin = GlobalPos.of(level.dimension(), pos);
        List<Candidate> reachable = new ArrayList<>();
        List<Candidate> tooClose = new ArrayList<>();
        for (ServerLevel target : level.getServer().getAllLevels()) {
            LongSortedSet positions = getOrCreate(target).beacons.get(code);
            if (positions == null) continue;

            for (long key : positions.toLongArray()) {
                GlobalPos found = GlobalPos.of(target.dimension(), BlockPos.of(key));
                if (found.equals(origin)) continue;

                double distance = getCrossDimensionalDistance(level, origin, found);
                (distance >= ModConfig.Progression.End.BeaconTravel.MIN_DISTANCE.getAsInt() ? reachable : tooClose)
                        .add(new Candidate(target, found, distance));
            }
        }
        reachable.sort(Comparator.comparing((Candidate candidate) -> candidate.level != level)
                .thenComparing(Candidate.CLOSEST_FIRST));

        for (Candidate candidate : reachable) {
            if (candidate.validate()) return Either.right(candidate.pos);
        }
        return Either.left(tooClose.stream().anyMatch(Candidate::validate) ? "too_close" : "no_destination");
    }

    public void updateBeacon(BlockPos pos, List<BeaconBeamOwner.Section> sections) {
        OptionalInt optionalCode = getCode(sections);
        if (optionalCode.isEmpty()) {
            removeBeacon(pos);
            return;
        }

        int code = optionalCode.getAsInt();
        LongSortedSet positions = beacons.get(code);
        if (positions != null && positions.contains(pos.asLong())) return;

        removeBeacon(pos);
        beacons.computeIfAbsent(code, _ -> new LongRBTreeSet()).add(pos.asLong());
        setDirty();
    }

    public void removeBeacon(BlockPos pos) {
        Iterator<LongSortedSet> iterator = beacons.values().iterator();
        while (iterator.hasNext()) {
            LongSortedSet positions = iterator.next();
            if (!positions.remove(pos.asLong())) continue;

            if (positions.isEmpty()) iterator.remove();
            setDirty();
            return;
        }
    }

    private record Candidate(ServerLevel level, GlobalPos pos, double distance) {
        private static final Comparator<Candidate> CLOSEST_FIRST = Comparator.comparingDouble(Candidate::distance)
                .thenComparingLong(candidate -> candidate.pos.pos().asLong())
                .thenComparing(candidate -> candidate.pos.dimension().identifier().toString());

        private boolean validate() {
            if (level.getBlockState(pos.pos()).is(Blocks.BEACON)) return true;
            getOrCreate(level).removeBeacon(pos.pos());
            return false;
        }
    }
}
