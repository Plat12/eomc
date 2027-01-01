package net.plat12.essenceofminecraft.block.entity.entities.luminary;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.block.entity.ModBlockEntities;
import net.plat12.essenceofminecraft.block.entity.entities.abstracts.IdentifiableBlockEntity;
import net.plat12.essenceofminecraft.block.entity.entityblocks.LuminaryBlock;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.particle.ModParticles;
import net.plat12.essenceofminecraft.util.ModUtils;
import net.plat12.essenceofminecraft.util.payload.servertoclient.LuminaryFlightPacket;
import net.plat12.essenceofminecraft.util.savedata.LuminaryDeliveryManager;

import java.util.*;
import java.util.function.Predicate;

import static net.minecraft.world.level.block.Block.popResource;
import static net.plat12.essenceofminecraft.util.ModUtils.doubleInRange;
import static net.plat12.essenceofminecraft.util.ModUtils.redstoneSignal;

public class LuminaryBlockEntity extends IdentifiableBlockEntity {
    public static final double TICKS_PER_BLOCK = 2.5;
    private static final long GATHER_TRAVEL_TICKS = 10;
    public static final int ALLAY_COLOR = 0xfc4ce9ff;
    private static final int SCAN_INTERVAL = 100;
    public static final long MAX_STACK_HOLD_TIME = SCAN_INTERVAL * 5;
    private static final Codec<Map<UUID, List<TimestampedItemStack>>> RESERVED_CODEC =
            ModUtils.mapCodec(UUIDUtil.CODEC, TimestampedItemStack.LIST_CODEC);
    private final Map<UUID, List<TimestampedItemStack>> reservedBuffer = new HashMap<>();
    private final List<Long> returningAllays = new ArrayList<>();
    private final Set<InventoryWithLocation> inventories = new HashSet<>();
    private List<Component> allays = new ArrayList<>();
    private UUID ownerId = Util.NIL_UUID;
    private List<TimestampedItemStack> freeBuffer = new ArrayList<>();
    private long lastInventoryScan = -1L;
    private boolean dropsItem = true;

    public LuminaryBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.LUMINARY.get(), pos, blockState);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, LuminaryBlockEntity self) {
        if (level instanceof ServerLevel serverLevel) {
            serverTick(serverLevel, self);
            return;
        }
        if (!self.isActive() || self.random.nextFloat() > 0.05) return;
        ColorParticleOption particle = ColorParticleOption.create(ModParticles.ORBIT.get(), ALLAY_COLOR);
        Vec3 center = Vec3.atCenterOf(pos);
        int count = Mth.positiveCeilDiv(self.getAllayCount(), 2);
        RandomSource random = self.random;
        for (int i = 0; i < count; i++) {
            level.addParticle(particle, center.x, center.y, center.z, doubleInRange(0.8, 1.5, random),
                    doubleInRange(0.03, 0.05, random), doubleInRange(0.08, 0.1, random));
        }

    }

    public static void serverTick(ServerLevel serverLevel, LuminaryBlockEntity self) {
        int offset = Math.floorMod(self.worldPosition.hashCode(), SCAN_INTERVAL);
        if ((serverLevel.getGameTime() + offset) % SCAN_INTERVAL != 0
                || !self.isActive()) return;
        if (serverLevel.getServer().getPlayerList().getPlayer(self.ownerId) != null) {
            self.loadChunks(self.inventoryRadius());
        }
        LuminaryDeliveryManager.getOrCreate(serverLevel).onLuminaryTick(self);
        self.relinquishOldStacks(serverLevel);
    }

    private static int extractFromInventory(ResourceHandler<ItemResource> handler,
                                            ItemStack template, int count) {
        int extracted = 0;
        for (int i = 0; i < handler.size() && extracted < count; i++) {
            ItemStack slot = handler.getResource(i).toStack(handler.getAmountAsInt(i));
            if (!ItemStack.isSameItemSameComponents(slot, template)) continue;
            int take = Math.min(slot.getCount(), count - extracted);
            try (Transaction tx = Transaction.openRoot()) {
                int result = handler.extract(i, handler.getResource(i), take, tx);
                if (result > 0) {
                    extracted += result;
                    tx.commit();
                }
            }
        }
        return extracted;
    }

    private static void mergeIntoList(List<TimestampedItemStack> list, TimestampedItemStack incoming) {
        int remaining = incoming.getCount();
        for (TimestampedItemStack existing : list) {
            if (remaining <= 0) break;
            if (!existing.canMergeWith(incoming)) continue;
            int space = incoming.stack().getMaxStackSize() - existing.getCount();
            if (space <= 0) continue;
            int add = Math.min(space, remaining);
            existing.stack().grow(add);
            remaining -= add;
        }
        if (remaining > 0) {
            list.add(incoming.withStack(incoming.stack().copyWithCount(remaining)));
        }
    }

    private static int insertIntoInventory(ResourceHandler<ItemResource> handler,
                                           ItemStack template, int count) {
        int inserted = 0;
        for (int i = 0; i < handler.size() && inserted < count; i++) {
            ItemStack slot = handler.getResource(i).toStack(handler.getAmountAsInt(i));
            if (!slot.isEmpty() && !ItemStack.isSameItemSameComponents(slot, template)) continue;
            int space = template.getMaxStackSize() - slot.getCount();
            if (space <= 0) continue;
            int take = Math.min(space, count - inserted);
            try (Transaction tx = Transaction.openRoot()) {
                int result = handler.insert(i, ItemResource.of(template), take, tx);
                if (result > 0) {
                    inserted += result;
                    tx.commit();
                }
            }
        }
        return inserted;
    }


    public UUID getOwnerId() {
        return ownerId;
    }

    public int getAllayCount() {
        return allays.size();
    }

    public boolean isActive() {
        return !ownerId.equals(Util.NIL_UUID) && getAllayCount() > 0;
    }

    public int gatherItems(ServerLevel level, ItemStack template, int count) {
        int needed = count;

        int alreadyInBuffer = Math.min(getFreeBufferCount(template), needed);
        needed -= alreadyInBuffer;
        if (needed <= 0) return count;
        updateInventories(level);
        Vec3 thisCenter = Vec3.atCenterOf(worldPosition);
        long tick = level.getGameTime();
        for (InventoryWithLocation loc : inventories) {
            if (needed <= 0) break;
            int extracted = extractFromInventory(loc.inventory(), template, needed);
            if (extracted > 0) {
                ItemStack extractedStack = template.copyWithCount(extracted);
                mergeIntoList(freeBuffer, TimestampedItemStack.create(extractedStack, level, loc.toPair()));
                PacketDistributor.sendToPlayersInDimension(level, new LuminaryFlightPacket(Vec3.atCenterOf(loc.pos()), thisCenter, extractedStack, tick, GATHER_TRAVEL_TICKS));
                needed -= extracted;
                setChangedNoBlockUpdate();
            }
        }

        return count - needed;
    }

    public Optional<Player> getOwner() {
        return level == null ? Optional.empty() : Optional.ofNullable(level.getPlayerByUUID(ownerId));
    }

    public void setOwner(Player player) {
        this.ownerId = player.getUUID();
        setChanged();
    }

    public List<ItemStack> getStacksToReplenish() {
        return getOwner().map(player -> player.getInventory().getNonEquipmentItems().stream()
                .filter(s -> !s.isEmpty() && s.getCount() < s.getMaxStackSize())
                .map(ItemStack::copy)
                .sorted(Comparator.comparingDouble(s -> (double) s.getCount() / s.getMaxStackSize()))
                .toList()).orElseGet(List::of);
    }

    private void updateInventories(ServerLevel level) {
        long tick = level.getGameTime();
        if (lastInventoryScan == tick) return;
        lastInventoryScan = tick;
        inventories.clear();
        int radius = inventoryRadius();
        int minX = SectionPos.blockToSectionCoord(worldPosition.getX() - radius);
        int maxX = SectionPos.blockToSectionCoord(worldPosition.getX() + radius);
        int minZ = SectionPos.blockToSectionCoord(worldPosition.getZ() - radius);
        int maxZ = SectionPos.blockToSectionCoord(worldPosition.getZ() + radius);
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(x, z);
                if (chunk == null) continue;
                for (BlockPos pos : chunk.getBlockEntitiesPos()) {
                    if (pos.distChessboard(worldPosition) <= radius) {
                        inventories.addAll(InventoryWithLocation.create(level, pos));
                    }
                }
            }
        }
    }

    private double getFullness() {
        return Math.min(1.0D, (double) getAllayCount() / ModConfig.Machines.Luminary.MAX_ALLAYS.getAsInt());
    }

    public int inventoryRadius() {
        return Mth.ceil(getFullness() * ModConfig.Machines.Luminary.INVENTORY_RANGE.getAsInt());
    }

    public double playerRadiusSqr() {
        return getFullness() * Mth.square(ModConfig.Machines.Luminary.PLAYER_RANGE.getAsInt());
    }

    public int getBusyAllayCount(long currentTick) {
        returningAllays.removeIf(t -> t <= currentTick);
        return returningAllays.size();
    }

    public void onAllayReturn(long returnTick) {
        returningAllays.add(returnTick);
        setChangedNoBlockUpdate();
    }

    public int getFreeBufferCount(ItemStack template) {
        return freeBuffer.stream()
                .filter(s -> s.isSameItemSameComponents(template))
                .mapToInt(TimestampedItemStack::getCount)
                .sum();
    }

    public void earmarkFromBuffer(ItemStack template, int count, UUID sendId) {
        int toEarmark = count;
        freeBuffer.sort(Comparator.comparingLong(TimestampedItemStack::timestamp));

        for (TimestampedItemStack tStack : freeBuffer) {
            if (toEarmark <= 0) break;
            if (!tStack.isSameItemSameComponents(template)) continue;
            int take = Math.min(tStack.getCount(), toEarmark);
            tStack.stack().shrink(take);
            toEarmark -= take;
            mergeIntoList(
                    reservedBuffer.computeIfAbsent(sendId, k -> new ArrayList<>()),
                    tStack.withStack(template.copyWithCount(take))
            );
        }
        freeBuffer.removeIf(TimestampedItemStack::isEmpty);
        setChangedNoBlockUpdate();
    }

    public void releaseEarmark(UUID sendId) {
        List<TimestampedItemStack> earmarked = reservedBuffer.remove(sendId);
        if (earmarked == null) return;
        earmarked.forEach(tStack -> mergeIntoList(freeBuffer, tStack));
        setChangedNoBlockUpdate();
    }

    public void releaseOrphanedEarmarks(Set<UUID> activeDeliveries) {
        List.copyOf(reservedBuffer.keySet()).stream()
                .filter(id -> !activeDeliveries.contains(id))
                .forEach(this::releaseEarmark);
    }

    public ItemStack consumeEarmark(ItemStack template, int count, UUID sendId) {
        List<TimestampedItemStack> earmarked = reservedBuffer.get(sendId);
        if (earmarked == null) return ItemStack.EMPTY;
        ItemStack result = template.copyWithCount(0);
        int toTake = count;
        for (TimestampedItemStack tStack : earmarked) {
            if (toTake <= 0) break;
            if (!tStack.isSameItemSameComponents(template)) continue;
            int take = Math.min(tStack.getCount(), toTake);
            tStack.stack().shrink(take);
            result.grow(take);
            toTake -= take;
        }
        earmarked.removeIf(TimestampedItemStack::isEmpty);
        if (earmarked.isEmpty()) reservedBuffer.remove(sendId);
        setChangedNoBlockUpdate();
        return result;
    }

    public void relinquishOldStacks(ServerLevel level) {
        long tick = level.getGameTime();
        returnStacks(level, stack -> stack.hasExpired(tick, MAX_STACK_HOLD_TIME));
    }

    private void returnStacks(ServerLevel level, Predicate<TimestampedItemStack> filter) {
        List<TimestampedItemStack> toReturn = freeBuffer.stream().filter(filter).toList();
        if (toReturn.isEmpty()) return;
        toReturn.forEach(stack -> returnToSource(level, stack));
        freeBuffer.removeIf(TimestampedItemStack::isEmpty);
        setChangedNoBlockUpdate();
    }

    private void returnToSource(ServerLevel level, TimestampedItemStack tStack) {
        Pair<BlockPos, Direction> source = tStack.source().orElse(null);
        if (source != null
                && level.getChunkSource().getChunkNow(SectionPos.blockToSectionCoord(source.getFirst().getX()),
                SectionPos.blockToSectionCoord(source.getFirst().getZ())) == null) return;

        updateInventories(level);
        ItemResource resource = ItemResource.of(tStack.stack());
        List<InventoryWithLocation> targets = new ArrayList<>(inventories);
        targets.sort(Comparator.<InventoryWithLocation, Boolean>comparing(i -> ResourceHandlerUtil.contains(i.inventory(), resource))
                .thenComparing(i -> i.inventory().size()).reversed());
        if (source != null) {
            targets.removeIf(i -> i.pos().equals(source.getFirst()));
            InventoryWithLocation.fromPair(level, source).ifPresent(targets::addFirst);
        }
        for (InventoryWithLocation target : targets) {
            int inserted = insertIntoInventory(target.inventory(), tStack.stack(), tStack.getCount());
            if (inserted <= 0) continue;
            PacketDistributor.sendToPlayersInDimension(level, new LuminaryFlightPacket(
                    Vec3.atCenterOf(worldPosition), Vec3.atCenterOf(target.pos()),
                    tStack.stack().copyWithCount(inserted), level.getGameTime(), GATHER_TRAVEL_TICKS));
            tStack.stack().shrink(inserted);
            if (tStack.isEmpty()) return;
        }
        Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), tStack.stack().copy());
        tStack.stack().setCount(0);
    }

    private void dropBuffer(Level level, BlockPos pos) {
        Containers.dropContents(level, pos,
                NonNullList.copyOf(freeBuffer.stream().map(TimestampedItemStack::stack).toList()));
        freeBuffer.clear();
    }

    public void releaseAllays() {
        if (level == null) return;
        if (level instanceof ServerLevel serverLevel) {
            LuminaryDeliveryManager.getOrCreate(serverLevel).removeLuminary(this);
            releaseOrphanedEarmarks(Set.of());
            returnStacks(serverLevel, _ -> true);
            dropBuffer(serverLevel, worldPosition);
            returningAllays.clear();
        }
        level.setBlockAndUpdate(worldPosition, getBlockState().setValue(LuminaryBlock.HAS_ALLAYS, false));
        Vec3 center = Vec3.atCenterOf(worldPosition.below());
        allays.forEach(n -> {
            Allay allay = EntityTypes.ALLAY.create(level, EntitySpawnReason.SPAWNER);
            if (allay == null) return;
            double x = center.x + doubleInRange(-0.5, 0.5, random);
            double y = center.y + doubleInRange(-0.5, 0.5, random);
            double z = center.z + doubleInRange(-0.5, 0.5, random);
            if (!n.equals(Component.empty())) allay.setCustomName(n);
            allay.snapTo(x, y, z, random.nextFloat(), random.nextFloat());
            level.addFreshEntity(allay);
        });
        allays.clear();
        setChanged();
        this.playSound(SoundEvents.ALLAY_ITEM_TAKEN);
    }

    private void saveSynced(ValueOutput output) {
        super.saveAdditional(output);
        output.store("allays", ComponentSerialization.CODEC.listOf(), allays);
        output.store("ownerId", UUIDUtil.CODEC, ownerId);
    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
        saveSynced(output);
        return output.buildResult();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        saveSynced(output);
        output.store("freeBuffer", TimestampedItemStack.LIST_CODEC, freeBuffer);
        output.store("reservedBuffer", RESERVED_CODEC, reservedBuffer);
        output.store("returningAllays", Codec.LONG.listOf(), returningAllays);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        allays = new ArrayList<>(input.read("allays", ComponentSerialization.CODEC.listOf()).orElse(List.of()));
        ownerId = input.read("ownerId", UUIDUtil.CODEC).orElse(Util.NIL_UUID);
        freeBuffer = new ArrayList<>(input.read("freeBuffer", TimestampedItemStack.LIST_CODEC).orElse(List.of()));
        reservedBuffer.clear();
        input.read("reservedBuffer", RESERVED_CODEC).orElse(Map.of())
                .forEach((sendId, stacks) -> reservedBuffer.put(sendId, new ArrayList<>(stacks)));
        returningAllays.clear();
        returningAllays.addAll(input.read("returningAllays", Codec.LONG.listOf()).orElse(List.of()));
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level == null) return;
        if (level instanceof ServerLevel serverLevel) {
            LuminaryDeliveryManager.getOrCreate(serverLevel).removeLuminary(this);
        }
        releaseOrphanedEarmarks(Set.of());
        dropBuffer(level, pos);
        if (!dropsItem) return;
        ItemStack luminary = new ItemStack(ModBlocks.LUMINARY);
        if (!allays.isEmpty()) {
            luminary.set(ModDataComponents.STORED_ALLAYS, allays);
        }
        popResource(level, worldPosition, luminary);
    }

    public void onCreativeBreak() {
        dropsItem = !allays.isEmpty();
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter componentGetter) {
        super.applyImplicitComponents(componentGetter);
        List<Component> allays = componentGetter.get(ModDataComponents.STORED_ALLAYS);
        if (allays == null) return;
        this.allays = new ArrayList<>(allays);
    }

    @Override
    public int comparatorOutput(BlockState state, Level level, BlockPos pos, Direction direction) {
        return redstoneSignal(getFullness());
    }
}
