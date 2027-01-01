package net.plat12.essenceofminecraft.util.savedata;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.plat12.essenceofminecraft.block.entity.entities.luminary.LuminaryBlockEntity;
import net.plat12.essenceofminecraft.block.entity.entities.luminary.LuminaryData;
import net.plat12.essenceofminecraft.block.entity.entities.luminary.LuminaryDelivery;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.ModUtils;
import net.plat12.essenceofminecraft.util.payload.servertoclient.LuminaryDeliveryPacket;
import net.plat12.essenceofminecraft.util.payload.servertoclient.LuminaryFlightPacket;

import javax.annotation.Nullable;
import java.util.*;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;
import static net.plat12.essenceofminecraft.util.ModUtils.loadChunkAt;

public class LuminaryDeliveryManager extends SavedData {

    public static final SavedDataType<LuminaryDeliveryManager> TYPE = new SavedDataType<>(
            modIdentifier("luminary_deliveries"),
            LuminaryDeliveryManager::new,
            RecordCodecBuilder.create(instance -> instance.group(
                    Codec.unboundedMap(UUIDUtil.STRING_CODEC, LuminaryDelivery.CODEC)
                            .fieldOf("deliveries")
                            .orElse(Map.of())
                            .forGetter(data -> data.deliveries),
                    Codec.unboundedMap(UUIDUtil.STRING_CODEC, Codec.LONG)
                            .fieldOf("departureTicks")
                            .orElse(Map.of())
                            .forGetter(data -> data.departureTicks)
            ).apply(instance, LuminaryDeliveryManager::new)));

    private ServerLevel level;
    private final Map<UUID, LuminaryBlockEntity> luminaries = new HashMap<>();
    private final Map<UUID, LuminaryDelivery> deliveries = new HashMap<>();
    private final Map<UUID, Long> departureTicks = new HashMap<>();
    private final Set<UUID> pausedDeliveries = new HashSet<>();

    private final Map<UUID, List<ReplenishNeed>> pendingNeeds = new HashMap<>();

    private LuminaryDeliveryManager() {
        this(new HashMap<>(), new HashMap<>());
    }

    private LuminaryDeliveryManager(Map<UUID, LuminaryDelivery> deliveries, Map<UUID, Long> departureTicks) {
        this.deliveries.putAll(deliveries);
        this.departureTicks.putAll(departureTicks);
        this.pausedDeliveries.addAll(deliveries.keySet());
    }

    public static LuminaryDeliveryManager getOrCreate(ServerLevel level) {
        LuminaryDeliveryManager manager = ModUtils.getSavedData(TYPE, level);
        manager.level = level;
        return manager;
    }

    public static long computeTravelTicks(BlockPos from, Vec3 to) {
        return Math.round(Vec3.atCenterOf(from).distanceTo(to) * LuminaryBlockEntity.TICKS_PER_BLOCK);
    }

    public void onLuminaryTick(LuminaryBlockEntity luminary) {
        luminaries.put(luminary.getId(), luminary);
        luminary.releaseOrphanedEarmarks(deliveries.keySet());
        if (luminary.getOwner().isEmpty()) return;

        for (ItemStack need : luminary.getStacksToReplenish()) {
            pendingNeeds
                    .computeIfAbsent(luminary.getOwnerId(), k -> new ArrayList<>())
                    .add(new ReplenishNeed(luminary, need));
        }
    }

    private void planDeliveries(long tick) {
        for (var entry : pendingNeeds.entrySet()) {
            UUID ownerId = entry.getKey();

            List<LuminaryBlockEntity> owned = luminaries.values().stream()
                    .filter(l -> l.getOwnerId().equals(ownerId))
                    .toList();

            Map<ItemStack, ReplenishNeed> merged = new LinkedHashMap<>();
            for (ReplenishNeed rn : entry.getValue()) {
                ItemStack existing = merged.keySet().stream()
                        .filter(k -> ItemStack.isSameItemSameComponents(k, rn.need()))
                        .findFirst()
                        .orElse(null);
                if (existing != null) {
                    existing.grow(rn.need().getCount());
                } else {
                    merged.put(rn.need().copy(), rn);
                }
            }

            for (var mn : merged.entrySet()) {
                ItemStack need = mn.getKey();
                ReplenishNeed replenishNeed = mn.getValue();
                Player player = replenishNeed.requester().getOwner().orElse(null);
                if (player == null) continue;

                int totalHeld = player.getInventory().getNonEquipmentItems().stream()
                        .filter(s -> ItemStack.isSameItemSameComponents(s, need))
                        .mapToInt(ItemStack::getCount)
                        .sum();

                int deficit = need.getMaxStackSize() - totalHeld;
                int inFlight = getInFlightCount(ownerId, need);
                int remaining = deficit - inFlight;

                if (remaining <= 0) continue;

                planDelivery(owned, player, need, remaining, tick);
            }
        }
        pendingNeeds.clear();
    }

    private void planDelivery(List<LuminaryBlockEntity> owned, Player player,
                              ItemStack need, int count, long tick) {
        BlockPos playerPos = player.blockPosition();

        List<LuminaryBlockEntity> candidates = owned.stream()
                .filter(l -> !l.isRemoved()
                        && l.getBlockPos().distSqr(playerPos) <= l.playerRadiusSqr()
                        && l.getBusyAllayCount(tick) + getActiveDeliveryCount(l.getId()) < l.getAllayCount())
                .sorted(Comparator.comparingDouble(l -> l.getBlockPos().distSqr(playerPos)))
                .toList();

        for (LuminaryBlockEntity candidate : candidates) {
            int gathered = candidate.gatherItems(level, need, count);
            if (gathered > 0) {
                sendDelivery(candidate, player, need, gathered, tick);
                return;
            }
        }
    }

    private void sendDelivery(LuminaryBlockEntity sender, Player player, ItemStack need, int gathered, long tick) {
        UUID deliveryId = UUID.randomUUID();
        sender.earmarkFromBuffer(need, gathered, deliveryId);

        addDelivery(new LuminaryDelivery(
                deliveryId,
                player.getUUID(),
                LuminaryData.of(sender),
                need.copyWithCount(gathered)
        ), tick);
    }

    public void tick() {
        validateLuminaries();

        long tick = level.getGameTime();

        for (LuminaryDelivery delivery : List.copyOf(deliveries.values())) {
            if (level.getServer().getPlayerList().getPlayer(delivery.playerId()) == null || !isSenderLoaded(delivery)) {
                pausedDeliveries.add(delivery.id());
                departureTicks.merge(delivery.id(), 1L, Long::sum);
                setDirty();
                continue;
            }

            LuminaryBlockEntity sender = findSender(delivery);
            if (sender == null) {
                removeDelivery(delivery.id());
                continue;
            }

            int otherInFlight = getInFlightCountExcluding(delivery.playerId(), delivery.stack(), delivery.id());
            if (!delivery.isStillNeeded(level, otherInFlight)) {
                cancel(delivery, sender);
                continue;
            }

            Optional<Vec3> targetPos = delivery.targetPos(level);
            if (targetPos.isEmpty()) {
                cancel(delivery, sender);
                continue;
            }

            long departureTick = departureTicks.get(delivery.id());
            if (pausedDeliveries.remove(delivery.id())) {
                PacketDistributor.sendToPlayersInDimension(level, new LuminaryDeliveryPacket(delivery, departureTick));
            }
            long elapsed = tick - departureTick;
            long travelTicks = computeTravelTicks(delivery.senderData().position(), targetPos.get());

            if (elapsed >= travelTicks) {
                deliver(delivery, sender, tick);
            }
        }

        planDeliveries(tick);
    }

    private boolean isSenderLoaded(LuminaryDelivery delivery) {
        BlockPos pos = delivery.senderData().position();
        if (level.getChunkSource().getChunkNow(SectionPos.blockToSectionCoord(pos.getX()),
                SectionPos.blockToSectionCoord(pos.getZ())) != null) return true;
        loadChunkAt(level, pos);
        return false;
    }

    private @Nullable LuminaryBlockEntity findSender(LuminaryDelivery delivery) {
        LuminaryData data = delivery.senderData();
        LuminaryBlockEntity registered = luminaries.get(data.id());
        if (registered != null) return registered;
        if (level.getBlockEntity(data.position()) instanceof LuminaryBlockEntity luminary
                && luminary.getId().equals(data.id()) && luminary.isActive()) {
            luminaries.put(luminary.getId(), luminary);
            return luminary;
        }
        return null;
    }

    private void cancel(LuminaryDelivery delivery, LuminaryBlockEntity sender) {
        sender.releaseEarmark(delivery.id());
        removeDelivery(delivery.id());
    }

    private void deliver(LuminaryDelivery delivery, LuminaryBlockEntity sender, long tick) {
        ItemStack items = sender.consumeEarmark(delivery.stack(), delivery.stack().getCount(), delivery.id());
        if (items.isEmpty()) {
            removeDelivery(delivery.id());
            return;
        }

        delivery.withStack(items).deliver(level);

        Optional<Vec3> targetPos = delivery.targetPos(level);
        targetPos.ifPresent(pos -> {
            long returnTicks = computeTravelTicks(delivery.senderData().position(), pos);
            sender.onAllayReturn(tick + returnTicks);
            Vec3 senderPos = Vec3.atCenterOf(sender.getBlockPos());
            PacketDistributor.sendToPlayersInDimension(level, new LuminaryFlightPacket(pos, senderPos, ItemStack.EMPTY,
                    tick, returnTicks));
            SoundHelper.sound(SoundEvents.ALLAY_ITEM_GIVEN).at(pos).withSource(SoundSource.AMBIENT)
                    .withPitch(0.8f, 1.2f).play(level);

        });


        removeDelivery(delivery.id());
    }

    private void validateLuminaries() {
        luminaries.values().removeIf(l -> l.isRemoved() || !l.isActive());
    }

    public void removeLuminary(LuminaryBlockEntity luminary) {
        luminaries.remove(luminary.getId());
        deliveries.values().stream()
                .filter(d -> d.senderData().id().equals(luminary.getId()))
                .toList()
                .forEach(d -> cancel(d, luminary));
    }

    private void addDelivery(LuminaryDelivery delivery, long departureTick) {
        deliveries.put(delivery.id(), delivery);
        departureTicks.put(delivery.id(), departureTick);
        PacketDistributor.sendToPlayersInDimension(level, new LuminaryDeliveryPacket(delivery, departureTick));
        SoundHelper.sound(SoundEvents.ALLAY_ITEM_TAKEN).at(delivery.senderData().position())
                .withSource(SoundSource.AMBIENT).withPitch(0.8f, 1.2f).play(level);
        setDirty();
    }

    private void removeDelivery(UUID id) {
        LuminaryDelivery removed = deliveries.remove(id);
        if (removed != null) {
            PacketDistributor.sendToAllPlayers(LuminaryDeliveryPacket.removePacket(removed));
            SoundHelper.sound(SoundEvents.ALLAY_THROW).at(removed.senderData().position())
                    .withSource(SoundSource.AMBIENT).withPitch(0.8f, 1.2f).play(level);
        }
        departureTicks.remove(id);
        pausedDeliveries.remove(id);


        setDirty();
    }

    public int getActiveDeliveryCount(UUID luminaryId) {
        return (int) deliveries.values().stream()
                .filter(d -> d.senderData().id().equals(luminaryId))
                .count();
    }

    public int getInFlightCount(UUID playerId, ItemStack template) {
        return getInFlightCountExcluding(playerId, template, null);
    }

    private int getInFlightCountExcluding(UUID playerId, ItemStack template, @Nullable UUID excludeId) {
        return deliveries.values().stream()
                .filter(d -> d.playerId().equals(playerId)
                        && (!d.id().equals(excludeId))
                        && ItemStack.isSameItemSameComponents(d.stack(), template))
                .mapToInt(d -> d.stack().getCount())
                .sum();
    }

    private record ReplenishNeed(LuminaryBlockEntity requester, ItemStack need) {
    }
}