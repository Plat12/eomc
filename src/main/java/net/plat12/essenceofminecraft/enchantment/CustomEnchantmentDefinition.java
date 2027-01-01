package net.plat12.essenceofminecraft.enchantment;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.ItemLike;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.registry.HolderHelper;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiFunction;

public record CustomEnchantmentDefinition(String id,
                                          ResourceKey<Enchantment> resourceKey,
                                          Set<Item> compatibleItems,
                                          Set<TagKey<Item>> compatibleTags,
                                          Set<Item> primaryItems,
                                          Set<TagKey<Item>> primaryTags,
                                          int weight,
                                          int maxLevel,
                                          int baseMinCost,
                                          int perLevelMinCost,
                                          int baseMaxCost,
                                          int perLevelMaxCost,
                                          int anvilCost,
                                          List<EquipmentSlotGroup> affectedSlots,
                                          Set<ResourceKey<Enchantment>> incompatibleEnchants,
                                          Set<TagKey<Enchantment>> incompatibleTags,
                                          BiFunction<Enchantment.Builder, HolderLookup.Provider, Enchantment.Builder> vanillaBuilderConfig) implements Comparable<CustomEnchantmentDefinition> {

    public void register(BootstrapContext<Enchantment> bootstrap) {
        HolderHelper helper = HolderHelper.create(bootstrap);

        HolderSet<Item> compatibleHolderSet = buildItemHolderSet(helper, compatibleItems, compatibleTags);
        Optional<HolderSet<Item>> primaryHolderSet = buildPrimaryItemHolderSet(helper, primaryItems, primaryTags);

        Enchantment.EnchantmentDefinition definition = new Enchantment.EnchantmentDefinition(
                compatibleHolderSet,
                primaryHolderSet,
                weight,
                maxLevel,
                Enchantment.dynamicCost(baseMinCost, perLevelMinCost),
                Enchantment.dynamicCost(baseMaxCost, perLevelMaxCost),
                anvilCost,
                affectedSlots
        );

        Enchantment.Builder vanillaBuilder = Enchantment.enchantment(definition);

        if (!incompatibleEnchants.isEmpty() || !incompatibleTags.isEmpty()) {
            HolderSet<Enchantment> incompatibleHolderSet = buildIncompatibleEnchantmentsHolderSet(helper, incompatibleEnchants, incompatibleTags);
            vanillaBuilder.exclusiveWith(incompatibleHolderSet);
        }

        vanillaBuilder = vanillaBuilderConfig.apply(vanillaBuilder, helper);

        Identifier location = EssenceOfMinecraft.modIdentifier(id);
        bootstrap.register(resourceKey, vanillaBuilder.build(location));
    }

    private HolderSet<Item> buildItemHolderSet(HolderHelper helper, Set<Item> items, Set<TagKey<Item>> tags) {
        HolderHelper.HolderSetBuilder<Item> builder = helper.<Item>setBuilder()
                .addTags(new ArrayList<>(tags));
        if (!items.isEmpty()) {
            builder.add(HolderHelper.holderSet(items.toArray(ItemLike[]::new)));
        }
        return builder.build();
    }

    private Optional<HolderSet<Item>> buildPrimaryItemHolderSet(HolderHelper helper, Set<Item> items, Set<TagKey<Item>> tags) {
        if (tags.isEmpty() && items.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(buildItemHolderSet(helper, items, tags));
    }

    private HolderSet<Enchantment> buildIncompatibleEnchantmentsHolderSet(
            HolderHelper helper, Set<ResourceKey<Enchantment>> enchantmentKeys, Set<TagKey<Enchantment>> enchantmentTags) {
        return helper.<Enchantment>setBuilder()
                .addTags(new ArrayList<>(enchantmentTags))
                .add(new ArrayList<>(enchantmentKeys))
                .build();
    }

    @Override
    public int compareTo(@NotNull CustomEnchantmentDefinition o) {
        return this.id.compareTo(o.id);
    }
}
