package net.plat12.essenceofminecraft.util.savedata;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.plat12.essenceofminecraft.data.gen.advancement.ModAdvancements;
import net.plat12.essenceofminecraft.data.gen.tag.ModTags;
import net.plat12.essenceofminecraft.util.ModUtils;

import java.util.*;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;

public class DiscoveredEnchantmentsSaveData extends SavedData {
    private static final Codec<PlayerEnchantmentEntry> ENTRY_CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    UUIDUtil.CODEC.fieldOf("playerId").forGetter(PlayerEnchantmentEntry::playerId),
                    Codec.list(ResourceKey.codec(Registries.ENCHANTMENT))
                            .xmap(LinkedList::new, ArrayList::new)
                            .fieldOf("enchantments")
                            .orElse(new LinkedList<>())
                            .forGetter(PlayerEnchantmentEntry::enchantments)
            ).apply(instance, PlayerEnchantmentEntry::new)
    );
    public static final SavedDataType<DiscoveredEnchantmentsSaveData> TYPE = new SavedDataType<>(
            modIdentifier("discovered_enchantments"),
            DiscoveredEnchantmentsSaveData::new,
            RecordCodecBuilder.create(instance -> instance.group(
                    Codec.list(ENTRY_CODEC)
                            .xmap(
                                    list -> {
                                        Map<UUID, LinkedList<ResourceKey<Enchantment>>> map = new HashMap<>();
                                        for (PlayerEnchantmentEntry entry : list) {
                                            map.put(entry.playerId(), entry.enchantments());
                                        }
                                        return map;
                                    },
                                    map -> map.entrySet().stream()
                                            .map(e -> new PlayerEnchantmentEntry(e.getKey(), e.getValue()))
                                            .toList()
                            )
                            .fieldOf("playerDiscoveredEnchantments")
                            .orElse(new HashMap<>())
                            .forGetter(data -> data.playerDiscoveredEnchantments)
            ).apply(instance, DiscoveredEnchantmentsSaveData::new)));
    private final Map<UUID, LinkedList<ResourceKey<Enchantment>>> playerDiscoveredEnchantments;


    private DiscoveredEnchantmentsSaveData() {
        this(new HashMap<>());
    }

    private DiscoveredEnchantmentsSaveData(Map<UUID, LinkedList<ResourceKey<Enchantment>>> playerDiscoveredEnchantments) {
        this.playerDiscoveredEnchantments = playerDiscoveredEnchantments;
    }

    public static DiscoveredEnchantmentsSaveData getOrCreate(ServerLevel world) {
        return ModUtils.getGlobalSavedData(TYPE, world);
    }

    public void discoverEnchantments(Player player, List<ResourceKey<Enchantment>> enchantments, ServerLevel serverLevel) {
        UUID playerId = player.getUUID();
        discoverEnchantments(playerId, enchantments);
        if (player instanceof ServerPlayer p) {
            ModAdvancements.grantCriterion(p, "discover_enchantment");
            if (serverLevel.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).listElements()
                    .filter(e -> !e.is(ModTags.Enchantments.UNOBTAINABLE))
                    .allMatch(e -> hasDiscoveredEnchantment(playerId, e.key()))) {
                ModAdvancements.grantCriterion(p, "discover_all_enchantments");
            }
        }
    }

    public void discoverEnchantment(UUID playerId, ResourceKey<Enchantment> enchantment) {
        LinkedList<ResourceKey<Enchantment>> enchantments = playerDiscoveredEnchantments.computeIfAbsent(playerId, k -> new LinkedList<>());
        if (!enchantments.contains(enchantment)) {
            enchantments.addFirst(enchantment);
            setDirty();
        }
    }

    public void discoverEnchantment(Player player, ResourceKey<Enchantment> enchantment) {
        discoverEnchantment(player.getUUID(), enchantment);
    }

    public void discoverEnchantments(UUID playerId, Collection<ResourceKey<Enchantment>> enchantments) {
        LinkedList<ResourceKey<Enchantment>> playerEnchantments = playerDiscoveredEnchantments.computeIfAbsent(playerId, k -> new LinkedList<>());
        boolean anyAdded = false;
        for (ResourceKey<Enchantment> enchantment : enchantments) {
            if (!playerEnchantments.contains(enchantment)) {
                playerEnchantments.addFirst(enchantment);
                anyAdded = true;
            }
        }
        if (anyAdded) {
            setDirty();
        }
    }

    public boolean hasDiscoveredEnchantment(UUID playerId, ResourceKey<Enchantment> enchantment) {
        LinkedList<ResourceKey<Enchantment>> enchantments = playerDiscoveredEnchantments.get(playerId);
        return enchantments != null && enchantments.contains(enchantment);
    }

    public boolean hasDiscoveredEnchantment(Player player, ResourceKey<Enchantment> enchantment) {
        return hasDiscoveredEnchantment(player.getUUID(), enchantment);
    }

    public List<ResourceKey<Enchantment>> getDiscoveredEnchantments(UUID playerId) {
        return playerDiscoveredEnchantments.getOrDefault(playerId, new LinkedList<>());
    }

    public List<ResourceKey<Enchantment>> getDiscoveredEnchantments(Player player) {
        return getDiscoveredEnchantments(player.getUUID());
    }

    record PlayerEnchantmentEntry(UUID playerId, LinkedList<ResourceKey<Enchantment>> enchantments) {
    }


}