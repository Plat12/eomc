package net.plat12.essenceofminecraft.data.gen.villager;

import net.minecraft.advancements.predicates.DataComponentMatchers;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.advancements.predicates.LocationPredicate;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.StructureTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.npc.villager.VillagerType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.trading.TradeCost;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.item.trading.VillagerTrades;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.storage.loot.functions.*;
import net.minecraft.world.level.storage.loot.predicates.AnyOfCondition;
import net.minecraft.world.level.storage.loot.predicates.ConditionUserBuilder;
import net.minecraft.world.level.storage.loot.predicates.LocationCheck;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.plat12.essenceofminecraft.loot.function.SetEnchantmentsFromSlotFractionFunction;
import net.plat12.essenceofminecraft.loot.function.SetItemFromHolderSetFunction;
import net.plat12.essenceofminecraft.loot.function.TraderEnchantRandomlyFunction;
import net.plat12.essenceofminecraft.registry.HolderHelper;

import java.util.*;

import static net.minecraft.world.entity.npc.villager.VillagerType.*;
import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;

public class VillagerTradeBuilder {
    private final HolderHelper helper;
    private final String id;
    private final List<Holder<LootItemCondition>> conditions = new ArrayList<>();
    private final List<LootItemFunction> resultModifiers = new ArrayList<>();
    private final List<Map.Entry<ResourceKey<VillagerProfession>, TraderLevel>> extraProfessions = new ArrayList<>();
    private ItemStackTemplate cost;
    private ItemStackTemplate additionalCost;
    private ItemStackTemplate result;
    private int maxUses = 4;
    private int xp = 1;
    private float reputationDiscount = 0.05f;
    private boolean anyPredicate = false;
    private ResourceKey<VillagerProfession> traderProfession;
    private TraderLevel minTraderLevel = TraderLevel.NOVICE;
    private TraderType traderType = TraderType.NORMAL;
    private Holder<ContextIntProvider> costCountProvider;
    private Holder<ContextIntProvider> additionalCostCountProvider;
    private ResourceKey<VillagerType> biome = null;

    public VillagerTradeBuilder(String id, HolderHelper helper) {
        this.id = id;
        this.helper = helper;
    }

    public static VillagerTradeBuilder create(String id, HolderHelper helper) {
        return new VillagerTradeBuilder(id.replaceAll("\\s+", "_"), helper);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static ItemStackTemplate withComponent(ItemStackTemplate template, DataComponentType type, Object value) {
        DataComponentPatch.Builder patchBuilder = DataComponentPatch.builder();
        template.components().keySet().forEach(t -> applyRawEntry(patchBuilder, template.components(), t));
        patchBuilder.set(type, value);
        return new ItemStackTemplate(template.item(), template.count(), patchBuilder.build());
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void applyRawEntry(DataComponentPatch.Builder builder, DataComponentPatch patch, DataComponentType type) {
        Object value = patch.getPatch(type);
        if (value != null) {
            builder.set(type, value);
        } else {
            builder.remove(type);
        }
    }


    public Holder.Reference<VillagerTrade> build(BootstrapContext<VillagerTrade> context) {
        TradeCost tradeCost = buildTradeCost(cost, costCountProvider);

        Optional<TradeCost> additionalTradeCost = additionalCost == null
                ? Optional.empty()
                : Optional.of(buildTradeCost(additionalCost, additionalCostCountProvider));

        Optional<Holder<LootItemCondition>> merchantPredicate;
        if (anyPredicate && conditions.size() > 1) {
            AnyOfCondition.Builder anyCondition = AnyOfCondition.anyOf();
            for (Holder<LootItemCondition> condition : conditions) {
                anyCondition.or(condition);
            }
            merchantPredicate = Optional.of(Holder.direct(anyCondition.build()));
        } else {
            merchantPredicate = ConditionUserBuilder.buildCondition(conditions);
        }


        String name;
        if (traderType == TraderType.NORMAL) {
            String biomePart = biome == null ? "" : biome.identifier().getPath() + "_";
            name = "%s/%s/%s%s".formatted(traderProfession.identifier().getPath(), minTraderLevel, biomePart, id);
        } else {
            String suffix = switch (traderType) {
                case WANDERING_BUYING -> "buying";
                case WANDERING_COMMON -> "common";
                default -> "uncommon";
            };
            name = "wandering_trader/" + suffix + "/" + id;
        }
        VillagerTrade.Builder tradeBuilder = new VillagerTrade.Builder(tradeCost, result, ContextIntProviders.exactly(maxUses),
                ContextIntProviders.exactly(xp), ContextFloatProviders.exactly(reputationDiscount))
                .addModifiers(resultModifiers.stream().map(Holder::direct).toList())
                .doubleTradePriceEnchantments(helper.holderSet(EnchantmentTags.TREASURE));
        additionalTradeCost.ifPresent(tradeBuilder::additionalWants);
        merchantPredicate.ifPresent(tradeBuilder::merchantPredicate);
        VillagerTrade villagerTrade = tradeBuilder.build();

        Holder.Reference<VillagerTrade> trade = VillagerTrades.register(context,
                ResourceKey.create(Registries.VILLAGER_TRADE, modIdentifier(name)),
                villagerTrade);

        switch (traderType) {
            case NORMAL -> ModVillagerTrades.TRADE_MAP.get(traderProfession).get(minTraderLevel.ordinal()).add(trade);
            case WANDERING_BUYING -> ModVillagerTrades.WANDERING_TRADER_BUYING_TRADES.add(trade);
            case WANDERING_COMMON -> ModVillagerTrades.WANDERING_TRADER_COMMON_TRADES.add(trade);
            case WANDERING_UNCOMMON -> ModVillagerTrades.WANDERING_TRADER_UNCOMMON_TRADES.add(trade);
        }

        for (Map.Entry<ResourceKey<VillagerProfession>, TraderLevel> extra : extraProfessions) {
            ResourceKey<VillagerProfession> extraProf = extra.getKey();
            TraderLevel extraTraderLevel = extra.getValue();
            int extraLevel = extraTraderLevel.ordinal();

            String extraName = "%s/%s/%s".formatted(
                    extraProf.identifier().getPath(),
                    extraTraderLevel,
                    id);

            Holder.Reference<VillagerTrade> extraTrade = VillagerTrades.register(context,
                    ResourceKey.create(Registries.VILLAGER_TRADE, modIdentifier(extraName)),
                    villagerTrade);

            ModVillagerTrades.TRADE_MAP.get(extraProf).get(extraLevel).add(extraTrade);
        }

        return trade;
    }

    private TradeCost buildTradeCost(ItemStackTemplate item, Holder<ContextIntProvider> countProvider) {
        Holder<ContextIntProvider> provider =
                countProvider != null ? countProvider : ContextIntProviders.exactly(item.count());
        return new TradeCost(item.item().value(), provider);
    }


    public VillagerTradeBuilder costCount(Holder<ContextIntProvider> provider) {
        costCountProvider = provider;
        return this;
    }

    public VillagerTradeBuilder additionalCostCount(Holder<ContextIntProvider> provider) {
        additionalCostCountProvider = provider;
        return this;
    }

    public VillagerTradeBuilder costCount(int min, int max) {
        return costCount(ContextIntProviders.between(Math.max(min, 1), Math.min(max, 64)));
    }

    public VillagerTradeBuilder additionalCostCount(int min, int max) {
        return additionalCostCount(ContextIntProviders.between(Math.max(min, 1), Math.min(max, 64)));
    }

    public VillagerTradeBuilder costs(ItemLike itemLike, int cost) {
        this.cost = new ItemStackTemplate(itemLike.asItem(), cost);
        return this;
    }

    public VillagerTradeBuilder costs(ItemLike itemLike) {
        return costs(itemLike, 1);
    }

    public VillagerTradeBuilder costs(ItemLike itemLike, int min, int max) {
        return costs(itemLike).costCount(min, max);
    }

    public VillagerTradeBuilder costsEmeralds(int cost) {
        return costs(Items.EMERALD, cost);
    }

    public VillagerTradeBuilder costsEmeraldBlocks(int cost) {
        return costs(Items.EMERALD_BLOCK, cost);
    }

    public VillagerTradeBuilder costsEmeraldBlocks(int min, int max) {
        return costs(Items.EMERALD_BLOCK).costCount(min, max);
    }

    public VillagerTradeBuilder costsEmeralds(int min, int max) {
        return costs(Items.EMERALD).costCount(min, max);
    }

    public VillagerTradeBuilder alsoCosts(ItemLike itemLike, int cost) {
        additionalCost = new ItemStackTemplate(itemLike.asItem(), cost);
        return this;
    }

    public VillagerTradeBuilder alsoCostsEmeralds(int cost) {
        return alsoCosts(Items.EMERALD, cost);
    }

    public VillagerTradeBuilder alsoCostsEmeralds(int min, int max) {
        return alsoCostsEmeralds(1).additionalCostCount(min, max);
    }

    public VillagerTradeBuilder alsoCosts(ItemLike itemLike) {
        return alsoCosts(itemLike, 1);
    }


    public VillagerTradeBuilder gives(ItemLike itemLike, int amount) {
        this.result = new ItemStackTemplate(itemLike.asItem(), amount);
        return this;
    }

    public VillagerTradeBuilder gives(ItemLike itemLike, int min, int max) {
        return gives(itemLike).givenCount(min, max);
    }

    public VillagerTradeBuilder gives(ItemLike itemLike) {
        return gives(itemLike, 1);
    }

    public VillagerTradeBuilder alsoFor(ResourceKey<VillagerProfession> profession, TraderLevel level) {
        extraProfessions.add(Map.entry(profession, level));
        return this;
    }

    public VillagerTradeBuilder givesEmeralds(int amount) {
        return gives(Items.EMERALD, amount);
    }

    public VillagerTradeBuilder givesEmeralds(int min, int max) {
        return gives(Items.EMERALD).givenCount(min, max);
    }

    public VillagerTradeBuilder givesForEmeralds(ItemLike given, int givenAmount, int emeraldCost) {
        return costsEmeralds(emeraldCost).gives(given, givenAmount);
    }

    public VillagerTradeBuilder givesEmeraldsFor(ItemLike wanted, int wantedAmount, int givenEmeralds) {
        return costs(wanted, wantedAmount).givesEmeralds(givenEmeralds);
    }

    public <T> VillagerTradeBuilder componentOnCost(DataComponentType<T> type, T value) {
        if (cost != null) {
            cost = withComponent(cost, type, value);
        }
        return this;
    }

    public <T> VillagerTradeBuilder componentOnAdditionalCost(DataComponentType<T> type, T value) {
        if (additionalCost != null) {
            additionalCost = withComponent(additionalCost, type, value);
        }
        return this;
    }

    public <T> VillagerTradeBuilder componentOnResult(DataComponentType<T> type, T value) {
        if (result != null) result = withComponent(result, type, value);
        return this;
    }

    public VillagerTradeBuilder componentOnResult(DataComponentType<Unit> type) {
        return componentOnResult(type, Unit.INSTANCE);
    }

    public VillagerTradeBuilder singleUse() {
        return maxUses(1);
    }

    public VillagerTradeBuilder maxUses(int uses) {
        maxUses = uses;
        return this;
    }

    public VillagerTradeBuilder villagerXp(int xp) {
        this.xp = xp;
        return this;
    }

    public VillagerTradeBuilder anyMerchantCondition() {
        anyPredicate = true;
        return this;
    }

    public VillagerTradeBuilder allMerchantConditions() {
        anyPredicate = false;
        return this;
    }

    public VillagerTradeBuilder reputationDiscount(float discount) {
        reputationDiscount = Math.clamp(discount, 0f, 1f);
        return this;
    }

    public VillagerTradeBuilder reputationDiscount(double discount) {
        return reputationDiscount((float) discount);
    }

    public VillagerTradeBuilder merchantCondition(List<LootItemCondition> conditions) {
        conditions.forEach(c -> this.conditions.add(Holder.direct(c)));
        return this;
    }

    @SafeVarargs
    public final VillagerTradeBuilder merchantCondition(Collection<LootItemCondition>... conditions) {
        return merchantCondition(Arrays.stream(conditions).flatMap(Collection::stream).toList());
    }

    public VillagerTradeBuilder merchantCondition(LootItemCondition... conditions) {
        return merchantCondition(List.of(conditions));
    }

    public VillagerTradeBuilder profession(ResourceKey<VillagerProfession> profession) {
        traderProfession = profession;
        return this;
    }

    public VillagerTradeBuilder minTraderLevel(TraderLevel level) {
        minTraderLevel = level;
        return this;
    }

    public VillagerTradeBuilder givesOneOf(ItemLike... items) {
        gives(items[0]);
        if (items.length == 1) return this;
        return resultModifier(SetItemFromHolderSetFunction.builder(HolderHelper.holderSet(items)).build());
    }

    public VillagerTradeBuilder givesExplorerMap(String key, TagKey<Structure> structure, Holder<MapDecorationType> decoration) {
        return gives(Items.MAP).alsoCosts(Items.MAP).resultModifier(
                ExplorationMapFunction.makeExplorationMap(helper.holderSet(structure))
                        .setMapDecoration(decoration)
                        .setSearchRadius(300)
                        .setSkipKnownStructures(true)
                        .build(),
                SetNameFunction.setName(Component.translatable(
                        "filled_map." + key), SetNameFunction.Target.ITEM_NAME).build(),
                FilteredFunction.filtered(
                                new ItemPredicate.Builder()
                                        .of(helper.registryLookup(Registries.ITEM), Items.FILLED_MAP)
                                        .withComponents(DataComponentMatchers.Builder.components().any(DataComponents.MAP_ID).build())
                                        .build()
                        )
                        .onFail(DiscardItem.discardItem().build())
                        .build()
        );
    }


    public VillagerTradeBuilder givesBuriedTreasureMap() {
        return gives(Items.MAP).resultModifier(
                ExplorationMapFunction.makeExplorationMap(helper.holderSet(StructureTags.ON_TREASURE_MAPS))
                        .setMapDecoration(MapDecorationTypes.RED_X)
                        .setZoom((byte) 1)
                        .setSkipKnownStructures(false).build(),
                SetNameFunction.setName(Component.translatable("filled_map.buried_treasure"), SetNameFunction.Target.ITEM_NAME).build()
        );
    }

    public VillagerTradeBuilder givesOneOf(TagKey<Item> items) {
        return givesOneOf(helper.holderSet(items));
    }

    public final VillagerTradeBuilder givesOneOf(HolderSet<Item> items) {
        return gives(Items.EMERALD).resultModifier(SetItemFromHolderSetFunction.builder(items).build());
    }

    public VillagerTradeBuilder givesOneOf(ResourceKey<CreativeModeTab> tab) {
        return givesOneOf(helper.holderSet(tab));
    }

    public VillagerTradeBuilder novice() {
        return minTraderLevel(TraderLevel.NOVICE).villagerXp(1);
    }

    public VillagerTradeBuilder apprentice() {
        return minTraderLevel(TraderLevel.APPRENTICE).villagerXp(5);
    }

    public VillagerTradeBuilder journeyman() {
        return minTraderLevel(TraderLevel.JOURNEYMAN).villagerXp(10);
    }

    public VillagerTradeBuilder expert() {
        return minTraderLevel(TraderLevel.EXPERT).villagerXp(15);
    }

    public VillagerTradeBuilder master() {
        return minTraderLevel(TraderLevel.MASTER).villagerXp(30);
    }

    public VillagerTradeBuilder traderType(TraderType traderType) {
        this.traderType = traderType;
        if (traderType != TraderType.NORMAL) {
            villagerXp(0);
        }
        return this;
    }

    public VillagerTradeBuilder wanderingTraderCommon() {
        return traderType(TraderType.WANDERING_COMMON);
    }

    public VillagerTradeBuilder wanderingTraderUncommon() {
        return traderType(TraderType.WANDERING_UNCOMMON);
    }

    public VillagerTradeBuilder wanderingTraderBuying() {
        return traderType(TraderType.WANDERING_BUYING);
    }

    public VillagerTradeBuilder checkBiomeAtLocation(boolean negate, HolderSet<Biome> biomes) {
        if (negate) {
            biomes = helper.negate(biomes, Registries.BIOME);
        }
        return merchantCondition(LocationCheck.checkLocation(LocationPredicate.Builder.location().setBiomes(biomes)).build());
    }

    public VillagerTradeBuilder insideOfBiome(HolderSet<Biome> biomes) {
        return checkBiomeAtLocation(false, biomes);
    }

    @SafeVarargs
    public final VillagerTradeBuilder insideOfBiome(ResourceKey<Biome>... biomes) {
        return insideOfBiome(helper.holderSet(biomes));
    }

    public VillagerTradeBuilder insideOfBiome(TagKey<Biome> biomes) {
        return insideOfBiome(helper.holderSet(biomes));
    }

    public VillagerTradeBuilder insideOfBiome(HolderHelper.HolderSetBuilder<Biome> biomes) {
        return insideOfBiome(biomes.build());
    }

    @SafeVarargs
    public final VillagerTradeBuilder outsideOfBiome(ResourceKey<Biome>... biomes) {
        return outsideOfBiome(helper.holderSet(biomes));
    }

    public VillagerTradeBuilder outsideOfBiome(TagKey<Biome> biomes) {
        return outsideOfBiome(helper.holderSet(biomes));
    }

    public VillagerTradeBuilder outsideOfBiome(HolderHelper.HolderSetBuilder<Biome> biomes) {
        return outsideOfBiome(biomes.build());
    }


    public VillagerTradeBuilder outsideOfBiome(HolderSet<Biome> biomes) {
        return checkBiomeAtLocation(true, biomes);
    }

    @SafeVarargs
    public final VillagerTradeBuilder biome(ResourceKey<VillagerType>... biomes) {
        return biome(false, biomes);
    }


    @SafeVarargs
    public final VillagerTradeBuilder exceptBiome(ResourceKey<VillagerType>... biomes) {
        return biome(true, biomes);
    }

    @SafeVarargs
    private VillagerTradeBuilder biome(boolean negate, ResourceKey<VillagerType>... biomes) {
        HolderSet<VillagerType> types = biomes.length == 1
                ? VillagerTrades.villagerTypeHolderSet(helper.registryLookup(Registries.VILLAGER_TYPE), biomes[0])
                : VillagerTrades.villagerTypeHolderSet(helper.registryLookup(Registries.VILLAGER_TYPE), List.of(biomes));
        if (!negate && biomes.length == 1 && biome == null) {
            biome = biomes[0];
        }
        HolderSet<VillagerType> resolved = negate ? helper.negate(types, Registries.VILLAGER_TYPE) : types;
        conditions.add(VillagerTrades.villagerTypeRestriction(resolved));
        return this;
    }

    public VillagerTradeBuilder warmBiomes() {
        return biome(DESERT, SAVANNA);
    }

    public VillagerTradeBuilder humidBiomes() {
        return biome(JUNGLE, SWAMP);
    }

    public VillagerTradeBuilder coldBiomes() {
        return biome(TAIGA, SNOW);
    }

    public VillagerTradeBuilder resultModifier(List<LootItemFunction> functions) {
        this.resultModifiers.addAll(functions);
        return this;
    }

    @SafeVarargs
    public final VillagerTradeBuilder resultModifier(Collection<LootItemFunction>... functions) {
        return resultModifier(Arrays.stream(functions).flatMap(Collection::stream).toList());
    }

    public VillagerTradeBuilder resultModifier(LootItemFunction... functions) {
        return resultModifier(List.of(functions));
    }

    public VillagerTradeBuilder givenCount(int min, int max) {
        return resultModifier(SetItemCountFunction.setCount(ContextIntProviders.between(min, max)).build());
    }

    public VillagerTradeBuilder givenCount(int count) {
        return resultModifier(SetItemCountFunction.setCount(ContextIntProviders.exactly(count)).build());
    }

    public VillagerTradeBuilder givesEnchantedBook(ResourceKey<Enchantment> enchantment, int level) {
        ItemEnchantments.Mutable enchants = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        enchants.set(holder(enchantment), level);
        return gives(Items.ENCHANTED_BOOK).componentOnResult(DataComponents.STORED_ENCHANTMENTS, enchants.toImmutable());
    }

    public VillagerTradeBuilder givesEnchantedItem(ItemLike enchantable, ResourceKey<Enchantment> enchantment, int level) {
        return gives(enchantable).enchantedItem(enchantment, level);
    }

    public VillagerTradeBuilder enchantedItem(ResourceKey<Enchantment> enchantment, int level) {
        ItemEnchantments.Mutable enchants = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        enchants.set(holder(enchantment), level);
        return componentOnResult(DataComponents.ENCHANTMENTS, enchants.toImmutable());
    }

    public VillagerTradeBuilder enchantsBook(ResourceKey<Enchantment> enchantment, int level) {
        return alsoCosts(Items.BOOK).givesEnchantedBook(enchantment, level);
    }

    public VillagerTradeBuilder enchantsItem(ItemLike enchantable, ResourceKey<Enchantment> enchantment, int level) {
        return alsoCosts(enchantable).givesEnchantedItem(enchantable, enchantment, level);
    }

    public VillagerTradeBuilder givesEnchantedItem(ItemLike item, ResourceKey<Enchantment> enchantment) {
        return gives(item).resultModifier(EnchantRandomlyFunction.randomEnchantment()
                .withEnchantment(holder(enchantment)).build());
    }

    public VillagerTradeBuilder enchantsItem(ItemLike item, ResourceKey<Enchantment> enchantment) {
        return alsoCosts(item).givesEnchantedItem(item, enchantment);
    }

    public VillagerTradeBuilder givesEnchantedItem(ItemLike item, boolean allowTreasure) {
        return givesEnchantedItem(item, allowTreasure, 1);
    }

    public VillagerTradeBuilder givesEnchantedItem(ItemLike item, boolean allowTreasure, int count) {
        return gives(item).enchantedItem(allowTreasure, count);
    }

    public VillagerTradeBuilder enchantedItem(boolean allowTreasure, int count) {
        return resultModifier(TraderEnchantRandomlyFunction.builder(allowTreasure, count).build());
    }

    public VillagerTradeBuilder enchantsItem(ItemLike item, boolean allowTreasure) {
        return alsoCosts(item).givesEnchantedItem(item, allowTreasure);
    }

    public VillagerTradeBuilder enchantsItem(ItemLike item, boolean allowTreasure, int count) {
        return alsoCosts(item).givesEnchantedItem(item, allowTreasure, count);
    }

    public VillagerTradeBuilder givesEnchantedBook(ResourceKey<Enchantment> enchantment) {
        return givesEnchantedItem(Items.ENCHANTED_BOOK, enchantment);
    }

    public VillagerTradeBuilder givesEnchantedBook(HolderSet<Enchantment> enchants, double minPower, double maxPower) {
        return gives(Items.ENCHANTED_BOOK).resultModifier(SetEnchantmentsFromSlotFractionFunction.builder(enchants, minPower, maxPower).build());
    }

    public VillagerTradeBuilder enchantsBook(HolderSet<Enchantment> enchants, double minPower, double maxPower) {
        return alsoCosts(Items.BOOK).givesEnchantedBook(enchants, minPower, maxPower);
    }

    public VillagerTradeBuilder givesEnchantedBook(boolean allowTreasure) {
        return givesEnchantedItem(Items.ENCHANTED_BOOK, allowTreasure);
    }

    public VillagerTradeBuilder enchantsBook(boolean allowTreasure) {
        return alsoCosts(Items.BOOK).givesEnchantedBook(allowTreasure);
    }

    public VillagerTradeBuilder givesEnchantedBook(boolean allowTreasure, int count) {
        return givesEnchantedItem(Items.ENCHANTED_BOOK, allowTreasure, count);
    }

    public VillagerTradeBuilder enchantsBook(boolean allowTreasure, int count) {
        return alsoCosts(Items.BOOK).givesEnchantedBook(allowTreasure, count);
    }

    public VillagerTradeBuilder enchantsBook(ResourceKey<Enchantment> enchantment) {
        return alsoCosts(Items.BOOK).givesEnchantedBook(enchantment);
    }

    private <T> Holder<T> holder(ResourceKey<T> key) {
        return helper.toHolder(key);
    }

    private <T> HolderSet<T> holderSet(TagKey<T> tag) {
        return helper.holderSet(tag);
    }


    public enum TraderType {
        NORMAL,
        WANDERING_BUYING,
        WANDERING_COMMON,
        WANDERING_UNCOMMON
    }

    public enum TraderLevel {
        NOVICE,
        APPRENTICE,
        JOURNEYMAN,
        EXPERT,
        MASTER;

        @Override
        public String toString() {
            return name().toLowerCase();
        }
    }
}