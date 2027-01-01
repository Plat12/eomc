package net.plat12.essenceofminecraft.enchantment;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentTarget;
import net.minecraft.world.item.enchantment.TargetedConditionalEffect;
import net.minecraft.world.item.enchantment.effects.EnchantmentAttributeEffect;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.util.ModUtils;

import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.UnaryOperator;

import static net.plat12.essenceofminecraft.enchantment.EnchantmentUtils.ENCHANTMENT_COST_VARIANCE;

public class CustomEnchantmentBuilder {
    private final String id;
    private final Set<Item> compatibleItems = new HashSet<>();
    private final Set<TagKey<Item>> compatibleTags = new HashSet<>();
    private final Set<Item> primaryItems = new HashSet<>();
    private final Set<TagKey<Item>> primaryTags = new HashSet<>();
    private final Set<TagKey<Enchantment>> incompatibleTags = new HashSet<>();
    private boolean isTreasure = false;
    private boolean isLootable = true;
    private boolean isCurse = false;
    private boolean isTradable = true;
    private boolean isUnperfectable = false;
    private boolean isUnobtainable = false;
    private int maxLevel = 1;
    private Integer weight = null;
    private Integer baseMinCost = null;
    private Integer perLevelMinCost = null;
    private Integer baseMaxCost = null;
    private Integer perLevelMaxCost = null;
    private Integer anvilCost = null;
    private List<EquipmentSlotGroup> affectedSlots = null;
    private Set<ResourceKey<Enchantment>> incompatibleEnchants = Set.of();
    private BiFunction<Enchantment.Builder, HolderLookup.Provider, Enchantment.Builder> vanillaBuilderConfig = (b, h) -> b;

    private CustomEnchantmentBuilder(String id) {
        this.id = id;
    }

    public static CustomEnchantmentBuilder create(String id) {
        return new CustomEnchantmentBuilder(id);
    }

    private static BiFunction<Enchantment.Builder, HolderLookup.Provider, Enchantment.Builder> andThen(
            BiFunction<Enchantment.Builder, HolderLookup.Provider, Enchantment.Builder> first,
            BiFunction<Enchantment.Builder, HolderLookup.Provider, Enchantment.Builder> second) {
        return (builder, registries) -> second.apply(first.apply(builder, registries), registries);
    }

    public CustomEnchantmentBuilder compatibleWith(Item... items) {
        this.compatibleItems.addAll(Arrays.asList(items));
        return this;
    }

    public CustomEnchantmentBuilder curse() {
        this.isCurse = true;
        return this;
    }

    public CustomEnchantmentBuilder treasure() {
        this.isTreasure = true;
        return this;
    }

    public CustomEnchantmentBuilder unlootable() {
        this.isLootable = false;
        return this;
    }

    public CustomEnchantmentBuilder untradable() {
        this.isTradable = false;
        return this;
    }

    public CustomEnchantmentBuilder unperfectable() {
        this.isUnperfectable = true;
        return this;
    }

    public CustomEnchantmentBuilder unobtainable() {
        this.isUnobtainable = true;
        return unlootable().untradable();
    }

    public CustomEnchantmentBuilder compatibleWith(Set<Item> items) {
        this.compatibleItems.addAll(items);
        return this;
    }

    public CustomEnchantmentBuilder compatibleWith(TagKey<Item> tag) {
        this.compatibleTags.add(tag);
        return this;
    }

    @SafeVarargs
    public final CustomEnchantmentBuilder compatibleWith(TagKey<Item>... tags) {
        this.compatibleTags.addAll(Arrays.asList(tags));
        return this;
    }

    public CustomEnchantmentBuilder compatibleWithTags(Set<TagKey<Item>> tags) {
        this.compatibleTags.addAll(tags);
        return this;
    }

    public CustomEnchantmentBuilder primaryItems(Item... items) {
        this.primaryItems.addAll(Arrays.asList(items));
        return this;
    }

    public CustomEnchantmentBuilder primaryItems(Set<Item> items) {
        this.primaryItems.addAll(items);
        return this;
    }

    public CustomEnchantmentBuilder primaryItems(TagKey<Item> tag) {
        this.primaryTags.add(tag);
        return this;
    }

    @SafeVarargs
    public final CustomEnchantmentBuilder primaryItemTags(TagKey<Item>... tags) {
        this.primaryTags.addAll(Arrays.asList(tags));
        return this;
    }

    public CustomEnchantmentBuilder primaryItemTags(Set<TagKey<Item>> tags) {
        this.primaryTags.addAll(tags);
        return this;
    }

    public CustomEnchantmentBuilder weight(int weight) {
        this.weight = weight;
        return this;
    }

    public CustomEnchantmentBuilder maxLevel(int maxLevel) {
        this.maxLevel = maxLevel;
        return this;
    }

    public CustomEnchantmentBuilder minCost(int base, int perLevel) {
        this.baseMinCost = base;
        this.perLevelMinCost = perLevel;
        return this;
    }

    public CustomEnchantmentBuilder maxCost(int base, int perLevel) {
        this.baseMaxCost = base;
        this.perLevelMaxCost = perLevel;
        return this;
    }

    public CustomEnchantmentBuilder flatCost(int base, int perLevel) {
        int baseVariance = ModUtils.intRound(base * ENCHANTMENT_COST_VARIANCE);
        int perLevelVariance = ModUtils.intRound(perLevel * ENCHANTMENT_COST_VARIANCE);

        return minCost(base - baseVariance, perLevel - perLevelVariance)
                .maxCost(base + baseVariance, perLevel + perLevelVariance);
    }

    public CustomEnchantmentBuilder flatEssenceCost(int base, int perLevel) {
        return flatCost(Math.max(ModUtils.intRound(base / ModConfig.Crafting.Enchanting.LEVEL_TO_ESSENCE_MULT.getDefault()), 1),
                ModUtils.intRound(perLevel / ModConfig.Crafting.Enchanting.LEVEL_TO_ESSENCE_MULT.getDefault()));
    }

    public CustomEnchantmentBuilder flatEssenceCost(int base) {
        return flatEssenceCost(base, 0);
    }

    public CustomEnchantmentBuilder anvilCost(int anvilCost) {
        this.anvilCost = anvilCost;
        return this;
    }

    public CustomEnchantmentBuilder hammerblendCost(int hammerblendCost) {
        return anvilCost(Math.max(ModUtils.intRound(hammerblendCost / ModConfig.Crafting.Anvil.ANVIL_COST_TO_HAMMERBLEND.getDefault()), 1));
    }

    public CustomEnchantmentBuilder affectedSlots(EquipmentSlotGroup... slots) {
        this.affectedSlots = Arrays.asList(slots);
        return this;
    }

    public CustomEnchantmentBuilder affectedSlots(List<EquipmentSlotGroup> slots) {
        this.affectedSlots = slots;
        return this;
    }

    @SafeVarargs
    public final CustomEnchantmentBuilder incompatibleWith(ResourceKey<Enchantment>... enchantments) {
        this.incompatibleEnchants = new HashSet<>(Arrays.asList(enchantments));
        return this;
    }

    public CustomEnchantmentBuilder incompatibleWith(Set<ResourceKey<Enchantment>> enchantments) {
        this.incompatibleEnchants = enchantments;
        return this;
    }

    @SafeVarargs
    public final CustomEnchantmentBuilder incompatibleWith(TagKey<Enchantment>... tags) {
        this.incompatibleTags.addAll(Arrays.asList(tags));
        return this;
    }

    public CustomEnchantmentBuilder incompatibleWithTags(Set<TagKey<Enchantment>> tags) {
        this.incompatibleTags.addAll(tags);
        return this;
    }

    public <E> CustomEnchantmentBuilder withEffect(
            DataComponentType<List<ConditionalEffect<E>>> componentType,
            E effect,
            LootItemCondition.Builder requirements) {
        this.vanillaBuilderConfig = andThen(this.vanillaBuilderConfig, (builder, registries) ->
                builder.withEffect(componentType, effect, requirements));
        return this;
    }

    public <E> CustomEnchantmentBuilder withEffect(
            DataComponentType<List<ConditionalEffect<E>>> componentType,
            E effect,
            Function<HolderLookup.Provider, LootItemCondition.Builder> requirementsFactory) {
        this.vanillaBuilderConfig = andThen(this.vanillaBuilderConfig, (builder, registries) ->
                builder.withEffect(componentType, effect, requirementsFactory.apply(registries)));
        return this;
    }

    public <E> CustomEnchantmentBuilder withEffect(
            DataComponentType<List<ConditionalEffect<E>>> componentType,
            E effect) {
        this.vanillaBuilderConfig = andThen(this.vanillaBuilderConfig, (builder, registries) ->
                builder.withEffect(componentType, effect));
        return this;
    }

    public <E> CustomEnchantmentBuilder withEffect(
            DataComponentType<List<TargetedConditionalEffect<E>>> componentType,
            EnchantmentTarget enchanted, EnchantmentTarget affected, E effect,
            LootItemCondition.Builder requirements) {
        this.vanillaBuilderConfig = andThen(this.vanillaBuilderConfig, (builder, registries) ->
                builder.withEffect(componentType, enchanted, affected, effect, requirements));
        return this;
    }

    public <E> CustomEnchantmentBuilder withEffect(
            DataComponentType<List<TargetedConditionalEffect<E>>> componentType,
            EnchantmentTarget enchanted, EnchantmentTarget affected, E effect,
            Function<HolderLookup.Provider, LootItemCondition.Builder> requirementsFactory) {
        this.vanillaBuilderConfig = andThen(this.vanillaBuilderConfig, (builder, registries) ->
                builder.withEffect(componentType, enchanted, affected, effect, requirementsFactory.apply(registries)));
        return this;
    }

    public <E> CustomEnchantmentBuilder withEffect(
            DataComponentType<List<TargetedConditionalEffect<E>>> componentType,
            EnchantmentTarget enchanted, EnchantmentTarget affected, E effect) {
        this.vanillaBuilderConfig = andThen(this.vanillaBuilderConfig, (builder, registries) ->
                builder.withEffect(componentType, enchanted, affected, effect));
        return this;
    }

    public CustomEnchantmentBuilder withEffect(
            DataComponentType<List<EnchantmentAttributeEffect>> componentType,
            EnchantmentAttributeEffect effect) {
        this.vanillaBuilderConfig = andThen(this.vanillaBuilderConfig, (builder, registries) ->
                builder.withEffect(componentType, effect));
        return this;
    }

    public <E> CustomEnchantmentBuilder withSpecialEffect(DataComponentType<E> component, E value) {
        this.vanillaBuilderConfig = andThen(this.vanillaBuilderConfig, (builder, registries) ->
                builder.withSpecialEffect(component, value));
        return this;
    }

    public CustomEnchantmentBuilder withEffect(DataComponentType<Unit> componentType) {
        this.vanillaBuilderConfig = andThen(this.vanillaBuilderConfig, (builder, registries) ->
                builder.withEffect(componentType));
        return this;
    }

    public CustomEnchantmentBuilder withCustomName(UnaryOperator<MutableComponent> nameFactory) {
        this.vanillaBuilderConfig = andThen(this.vanillaBuilderConfig, (builder, registries) ->
                builder.withCustomName(nameFactory));
        return this;
    }

    public CustomEnchantmentBuilder exclusiveWith(HolderSet<Enchantment> exclusiveSet) {
        this.vanillaBuilderConfig = andThen(this.vanillaBuilderConfig, (builder, registries) ->
                builder.exclusiveWith(exclusiveSet));
        return this;
    }

    public CustomEnchantmentBuilder configureVanillaBuilder(
            BiFunction<Enchantment.Builder, HolderLookup.Provider, Enchantment.Builder> config) {
        this.vanillaBuilderConfig = andThen(this.vanillaBuilderConfig, config);
        return this;
    }

    public CustomEnchantmentBuilder configureVanillaBuilder(
            Function<Enchantment.Builder, Enchantment.Builder> config) {
        this.vanillaBuilderConfig = andThen(this.vanillaBuilderConfig, (builder, registries) ->
                config.apply(builder));
        return this;
    }

    public ResourceKey<Enchantment> register() {
        validateMandatoryFields();

        ResourceKey<Enchantment> resourceKey = ResourceKey.create(
                Registries.ENCHANTMENT,
                EssenceOfMinecraft.modIdentifier(id)
        );

        ModEnchantments.ENCHANTMENT_IDS.add(id);
        if (isUnobtainable) {
            ModEnchantments.UNOBTAINABLE_ENCHANTMENTS.add(resourceKey);
        } else if (isTreasure) {
            ModEnchantments.TREASURE_ENCHANTMENTS.add(resourceKey);
        } else {
            ModEnchantments.NON_TREASURE_ENCHANTMENTS.add(resourceKey);

        }

        if (this.isCurse) {
            ModEnchantments.CURSE_ENCHANTMENTS.add(resourceKey);
        }


        if (this.isTradable && !this.isCurse) {
            ModEnchantments.TRADABLE_ENCHANTMENTS.add(resourceKey);
        }

        if (this.isLootable) {
            ModEnchantments.LOOTABLE_ENCHANTMENTS.add(resourceKey);
        }

        if (isUnperfectable) {
            ModEnchantments.UNPERFECTABLE_ENCHANTMENTS.add(resourceKey);
        }

        CustomEnchantmentDefinition definition = new CustomEnchantmentDefinition(
                id, resourceKey, compatibleItems, compatibleTags, primaryItems, primaryTags,
                weight, maxLevel, baseMinCost, perLevelMinCost, baseMaxCost, perLevelMaxCost,
                anvilCost, affectedSlots, incompatibleEnchants, incompatibleTags, vanillaBuilderConfig
        );

        ModEnchantments.ENCHANTMENT_DEFINITIONS.add(definition);

        return resourceKey;
    }

    private void validateMandatoryFields() {
        List<String> missingFields = new ArrayList<>();

        if (compatibleItems.isEmpty() && compatibleTags.isEmpty()) {
            missingFields.add("compatible items or tags");
        }
        if (weight == null) {
            missingFields.add("weight");
        }
        if (baseMinCost == null) {
            missingFields.add("baseMinCost");
        }
        if (perLevelMinCost == null) {
            missingFields.add("perLevelMinCost");
        }
        if (baseMaxCost == null) {
            missingFields.add("baseMaxCost");
        }
        if (perLevelMaxCost == null) {
            missingFields.add("perLevelMaxCost");
        }
        if (anvilCost == null) {
            missingFields.add("anvilCost");
        }
        if (affectedSlots == null) {
            missingFields.add("affectedSlots");
        }

        if (!missingFields.isEmpty()) {
            throw new IllegalStateException(
                    "Cannot register enchantment '" + id + "'. Missing mandatory fields: " +
                            String.join(", ", missingFields)
            );
        }
    }

}
