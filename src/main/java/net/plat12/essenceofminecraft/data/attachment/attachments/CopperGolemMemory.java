package net.plat12.essenceofminecraft.data.attachment.attachments;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Container;
import net.minecraft.world.entity.ai.behavior.TransportItemsBetweenContainers;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.golem.CopperGolem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.data.attachment.ModDataAttachments;
import net.plat12.essenceofminecraft.data.gen.advancement.ModAdvancements;
import net.plat12.essenceofminecraft.event.ModEvents;
import net.plat12.essenceofminecraft.particle.ModParticles;
import net.plat12.essenceofminecraft.util.ModUtils;

import java.util.*;
import java.util.function.Predicate;

import static net.plat12.essenceofminecraft.util.ModUtils.addServerParticle;

public final class CopperGolemMemory {

    public static final Codec<CopperGolemMemory> CODEC =
            ModUtils.mapCodec(BlockPos.CODEC, Snapshot.CODEC)
                    .xmap(CopperGolemMemory::new, m -> m.data);
    public static final StreamCodec<RegistryFriendlyByteBuf, CopperGolemMemory> STREAM_CODEC =
            ByteBufCodecs.<RegistryFriendlyByteBuf, BlockPos, Snapshot, Map<BlockPos, Snapshot>>map(
                    HashMap::new,
                    BlockPos.STREAM_CODEC,
                    Snapshot.STREAM_CODEC
            ).map(CopperGolemMemory::new, m -> m.data);
    private static final int MAX_ENTRIES = 256;
    public static final double TRANSMIT_RANGE = 32;
    private final Map<BlockPos, Snapshot> data;

    private CopperGolemMemory(Map<BlockPos, Snapshot> data) {
        this.data = data;
    }

    public static CopperGolemMemory create() {
        return new CopperGolemMemory(new HashMap<>());
    }

    public static boolean updateMemory(CopperGolem golem, Predicate<CopperGolemMemory> mutation) {
        CopperGolemMemory updated = golem.getData(ModDataAttachments.COPPER_GOLEM_MEMORY).copy();
        if (mutation.test(updated)) {
            golem.setData(ModDataAttachments.COPPER_GOLEM_MEMORY, updated);
            return true;
        }
        return false;
    }

    public static void forget(CopperGolem golem, Collection<BlockPos> positions) {
        if (positions.isEmpty()) return;

        if (golem.getData(ModDataAttachments.COPPER_GOLEM_MEMORY).containsAny(positions)) {
            updateMemory(golem, m -> m.forgetAll(positions));
        }
        transmit(golem, m -> m.containsAny(positions), m -> m.forgetAll(positions));
    }

    private static void transmit(CopperGolem golem,
                                 Predicate<CopperGolemMemory> informative,
                                 Predicate<CopperGolemMemory> mutation) {
        if (!(golem.level() instanceof ServerLevel serverLevel)) return;

        List<CopperGolem> others = serverLevel.getEntitiesOfClass(CopperGolem.class,
                golem.getBoundingBox().inflate(TRANSMIT_RANGE),
                g -> g != golem && g.isAlive());
        if (others.isEmpty()) return;

        boolean transmitted = false;
        for (CopperGolem other : others) {
            CopperGolemMemory oldMemory = other.getData(ModDataAttachments.COPPER_GOLEM_MEMORY);

            CopperGolemMemory newMemory = oldMemory.copy();
            if (!mutation.test(newMemory)) continue;

            other.setData(ModDataAttachments.COPPER_GOLEM_MEMORY, newMemory);
            if (informative.test(oldMemory)) {
                playTransmissionEffects(other, serverLevel, golem);
                transmitted = true;
            }
        }

        if (transmitted) {
            ModAdvancements.grantCriteriaInSight(golem.getEyePosition(), serverLevel, TRANSMIT_RANGE, "see_copper_golem_communicate");
            playTransmissionEffects(golem, serverLevel, null);
        }
    }

    private static Vec3 antennaPos(CopperGolem golem) {
        return golem.position().add(0, 1.501 * golem.getScale(), 0);
    }

    private static void playTransmissionEffects(CopperGolem golem, ServerLevel serverLevel, CopperGolem transmitter) {
        Vec3 antennaPos = antennaPos(golem);
        if (transmitter != null) {
            Vec3 from = antennaPos(transmitter);
            int ticks = ModUtils.intRound(antennaPos.distanceTo(from) / 0.6);
            TrailParticleOption particle = new TrailParticleOption(antennaPos, 0xffe53b, ticks);
            for (int i = 0; i < 16; i++) {
                ModEvents.scheduleAction(serverLevel, i,
                        () -> addServerParticle(serverLevel, particle, from.x, from.y, from.z, 0, 0, 0));
            }
        } else {
            serverLevel.sendParticles(ModParticles.ZAPPED_SPARK.get(), antennaPos.x, antennaPos.y, antennaPos.z, 8,
                    0.01, 0.01, 0.01, 0.02);
        }
    }

    private static boolean isDoubleChest(BlockState state) {
        return state.getValueOrElse(ChestBlock.TYPE, ChestType.SINGLE) != ChestType.SINGLE;
    }


    private static BlockPos canonicalPos(BlockPos pos, BlockState state) {
        if (!isDoubleChest(state)) return pos;
        BlockPos connected = ChestBlock.getConnectedBlockPos(pos, state);
        return connected.asLong() < pos.asLong() ? connected : pos;
    }

    private static boolean canReceive(Container container, ItemStack held) {
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack slot = container.getItem(i);
            if (slot.isEmpty()
                    || ItemStack.isSameItemSameComponents(slot, held) && slot.getCount() < slot.getMaxStackSize())
                return true;
        }
        return false;
    }

    private static boolean isVisitedOrUnreachable(ServerLevel level, BlockPos pos, BlockState state,
                                                  Set<GlobalPos> visited, Set<GlobalPos> unreachable) {
        if (visited.isEmpty() && unreachable.isEmpty()) return false;
        if (isMarked(level, pos, visited, unreachable)) return true;
        return isDoubleChest(state)
                && isMarked(level, ChestBlock.getConnectedBlockPos(pos, state), visited, unreachable);
    }

    private static boolean isMarked(ServerLevel level, BlockPos pos, Set<GlobalPos> visited, Set<GlobalPos> unreachable) {
        GlobalPos globalPos = new GlobalPos(level.dimension(), pos);
        return visited.contains(globalPos) || unreachable.contains(globalPos);
    }

    public CopperGolemMemory copy() {
        return new CopperGolemMemory(new HashMap<>(data));
    }

    public void reset() {
        data.clear();
    }


    public boolean memorize(BlockPos pos, BlockState state, Collection<ItemStack> stacks, long gameTime, CopperGolem golem) {
        BlockPos canonical = canonicalPos(pos, state);
        BlockPos sibling = null;
        if (isDoubleChest(state)) {
            sibling = canonical.equals(pos) ? ChestBlock.getConnectedBlockPos(pos, state) : pos;
        }

        Set<Item> items = new HashSet<>();
        for (ItemStack stack : stacks) {
            if (!stack.isEmpty()) items.add(stack.getItem());
        }
        Set<Item> immutableItems = Set.copyOf(items);

        final BlockPos fCanonical = canonical;
        final BlockPos fSibling = sibling;
        transmit(golem,
                m -> m.differsFrom(fCanonical, immutableItems),
                m -> m.finalizeMemorization(gameTime, fSibling, immutableItems, fCanonical));
        return finalizeMemorization(gameTime, sibling, immutableItems, canonical);
    }


    public Snapshot freshSnapshot(BlockPos pos, BlockState state, long now, long maxAge) {
        Snapshot snapshot = data.get(canonicalPos(pos, state));
        return snapshot != null && now - snapshot.timestamp() <= maxAge ? snapshot : null;
    }

    public boolean hasKnownHome(Item item) {
        for (Snapshot snapshot : data.values()) {
            if (snapshot.items().contains(item)) return true;
        }
        return false;
    }

    private boolean containsAny(Collection<BlockPos> positions) {
        for (BlockPos pos : positions) {
            if (data.containsKey(pos)) return true;
        }
        return false;
    }

    private boolean forgetAll(Collection<BlockPos> positions) {
        boolean changed = false;
        for (BlockPos pos : positions) {
            changed |= forget(pos);
        }
        return changed;
    }

    private boolean differsFrom(BlockPos canonical, Set<Item> items) {
        Snapshot known = data.get(canonical);
        return known == null || !known.items().equals(items);
    }

    private boolean finalizeMemorization(long gameTime, BlockPos sibling, Set<Item> items, BlockPos canonical) {
        boolean changed = sibling != null && forget(sibling);

        Snapshot next = new Snapshot(gameTime, items);
        changed |= !next.equals(data.put(canonical, next));

        forgetOldest(canonical);
        return changed;
    }

    public boolean forget(BlockPos pos) {
        return data.remove(pos) != null;
    }


    private void forgetOldest(BlockPos keep) {
        while (data.size() > MAX_ENTRIES) {
            BlockPos oldest = null;
            long oldestTime = Long.MAX_VALUE;
            for (Map.Entry<BlockPos, Snapshot> e : data.entrySet()) {
                BlockPos pos = e.getKey();
                if (pos.equals(keep)) continue;
                long time = e.getValue().timestamp();
                if (oldest == null || time < oldestTime
                        || (time == oldestTime && pos.asLong() < oldest.asLong())) {
                    oldest = pos;
                    oldestTime = time;
                }
            }
            if (oldest == null) return;
            data.remove(oldest);
        }
    }


    public Lookup get(ServerLevel level, CopperGolem golem, AABB searchArea, Predicate<BlockState> destinationBlock) {
        ItemStack heldStack = golem.getMainHandItem();
        if (heldStack.isEmpty() || data.isEmpty()) return Lookup.EMPTY;

        Item key = heldStack.getItem();
        BlockPos golemPos = golem.blockPosition();

        PriorityQueue<Candidate> holders = new PriorityQueue<>(Candidate.COMPARATOR);
        PriorityQueue<Candidate> empties = new PriorityQueue<>(Candidate.COMPARATOR);
        for (Map.Entry<BlockPos, Snapshot> e : data.entrySet()) {
            Set<Item> items = e.getValue().items();
            PriorityQueue<Candidate> queue = items.isEmpty() ? empties : items.contains(key) ? holders : null;
            if (queue != null) {
                BlockPos pos = e.getKey();
                queue.add(new Candidate(pos, pos.distSqr(golemPos)));
            }
        }
        if (holders.isEmpty() && empties.isEmpty()) return Lookup.EMPTY;

        Set<GlobalPos> visited = golem.getBrain()
                .getMemory(MemoryModuleType.VISITED_BLOCK_POSITIONS).orElse(Set.of());
        Set<GlobalPos> unreachable = golem.getBrain()
                .getMemory(MemoryModuleType.UNREACHABLE_TRANSPORT_BLOCK_POSITIONS).orElse(Set.of());

        List<BlockPos> stale = new ArrayList<>();
        BlockPos found = findViable(holders, level, heldStack, destinationBlock, searchArea,
                visited, unreachable, stale, false);
        if (found == null) {
            found = findViable(empties, level, heldStack, destinationBlock, searchArea,
                    visited, unreachable, stale, true);
        }
        return new Lookup(Optional.ofNullable(found), stale);
    }

    private BlockPos findViable(PriorityQueue<Candidate> queue, ServerLevel level, ItemStack held,
                                Predicate<BlockState> destinationBlock, AABB searchArea,
                                Set<GlobalPos> visited, Set<GlobalPos> unreachable,
                                List<BlockPos> stale, boolean needsEmpty) {
        Candidate candidate;
        while ((candidate = queue.poll()) != null) {
            BlockPos pos = candidate.pos();
            if (level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) == null) continue;

            BlockState state = level.getBlockState(pos);
            if (!destinationBlock.test(state)) {
                if (!state.is(BlockTags.COPPER_CHESTS)) stale.add(pos);
                continue;
            }

            TransportItemsBetweenContainers.TransportItemTarget target =
                    TransportItemsBetweenContainers.TransportItemTarget.tryCreatePossibleTarget(pos, level);
            if (target == null) {
                stale.add(pos);
                continue;
            }

            if (!searchArea.contains(pos.getX(), pos.getY(), pos.getZ())
                    || isVisitedOrUnreachable(level, pos, state, visited, unreachable)
                    || target.blockEntity() instanceof BaseContainerBlockEntity lockable && lockable.isLocked()
                    || ChestBlock.isChestBlockedAt(level, pos)) continue;

            Container container = target.getBlockEntityContainer(level);
            if (container == null || (needsEmpty ? !container.isEmpty() : !canReceive(container, held))) continue;

            return pos;
        }
        return null;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        return Objects.equals(this.data, ((CopperGolemMemory) obj).data);
    }

    @Override
    public int hashCode() {
        return Objects.hash(data);
    }

    @Override
    public String toString() {
        return "CopperGolemMemory[" + data + ']';
    }

    public record Snapshot(long timestamp, Set<Item> items) {
        public static final Codec<Snapshot> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.LONG.fieldOf("timestamp").forGetter(Snapshot::timestamp),
                ModUtils.setCodec(BuiltInRegistries.ITEM.byNameCodec()).fieldOf("items").forGetter(Snapshot::items)
        ).apply(i, Snapshot::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, Snapshot> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_LONG, Snapshot::timestamp,
                ByteBufCodecs.<RegistryFriendlyByteBuf, Item, Set<Item>>collection(
                        HashSet::new,
                        ByteBufCodecs.registry(Registries.ITEM)
                ), Snapshot::items,
                Snapshot::new
        );
    }

    public record Lookup(Optional<BlockPos> target, List<BlockPos> stale) {
        public static final Lookup EMPTY = new Lookup(Optional.empty(), List.of());
    }

    private record Candidate(BlockPos pos, double distSqr) {
        static final Comparator<Candidate> COMPARATOR = Comparator
                .comparingDouble(Candidate::distSqr)
                .thenComparingLong(c -> c.pos().asLong());
    }
}