package net.plat12.essenceofminecraft.data.gen.villager;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.*;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.npc.villager.VillagerType;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Bees;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.item.trading.TradeSets;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.storage.loot.functions.SetInstrumentFunction;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.neoforged.neoforge.common.Tags;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.block.tile.TileDefinition;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.data.gen.tag.ModTags;
import net.plat12.essenceofminecraft.enchantment.ModEnchantments;
import net.plat12.essenceofminecraft.item.ModItems;
import net.plat12.essenceofminecraft.loot.condition.LostItemsExistCondition;
import net.plat12.essenceofminecraft.loot.function.*;
import net.plat12.essenceofminecraft.registry.HolderHelper;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static net.minecraft.world.entity.npc.villager.VillagerProfession.*;
import static net.minecraft.world.entity.npc.villager.VillagerType.*;
import static net.plat12.essenceofminecraft.data.gen.villager.VillagerTradeBuilder.TraderLevel.*;
import static net.plat12.essenceofminecraft.util.ModUtils.getNamespaceLessItemName;

public final class ModVillagerTrades {
    public static final List<ResourceKey<VillagerProfession>> TRADER_PROFESSIONS = List.of(
            ARMORER, BUTCHER, CARTOGRAPHER, CLERIC, FARMER, FISHERMAN, FLETCHER, LEATHERWORKER,
            LIBRARIAN, MASON, SHEPHERD, TOOLSMITH, WEAPONSMITH);
    public static final List<ResourceKey<VillagerType>> SPECIAL_VILLAGER_TYPES = List.of(JUNGLE, SWAMP);
    public static final List<ResourceKey<VillagerType>> NORMAL_VILLAGER_TYPES = List.of(JUNGLE, SWAMP, PLAINS, TAIGA, SAVANNA, SNOW, DESERT);
    public static final int NORMAL_VILLAGER_TYPE_COUNT = NORMAL_VILLAGER_TYPES.size();
    public static final int SPECIAL_VILLAGER_TYPE_COUNT = SPECIAL_VILLAGER_TYPES.size();
    public static final int VILLAGER_TYPE_COUNT = NORMAL_VILLAGER_TYPE_COUNT + SPECIAL_VILLAGER_TYPE_COUNT;


    public static final Map<ResourceKey<VillagerProfession>, int[]> SPECIAL_TRADE_COUNTS = new HashMap<>();
    public static final int DEFAULT_TRADE_COUNT = 3;
    public static final int[] DEFAULT_COUNTS = {DEFAULT_TRADE_COUNT, DEFAULT_TRADE_COUNT, DEFAULT_TRADE_COUNT, DEFAULT_TRADE_COUNT, DEFAULT_TRADE_COUNT};
    public static final Map<ResourceKey<VillagerProfession>, List<Set<Holder<VillagerTrade>>>> TRADE_MAP = createTradeMap();
    public static final Set<Holder<VillagerTrade>> WANDERING_TRADER_BUYING_TRADES = new HashSet<>();
    public static final Set<Holder<VillagerTrade>> WANDERING_TRADER_COMMON_TRADES = new HashSet<>();
    public static final Set<Holder<VillagerTrade>> WANDERING_TRADER_UNCOMMON_TRADES = new HashSet<>();
    private final HolderHelper helper;

    private ModVillagerTrades(HolderHelper helper) {
        this.helper = helper;
    }

    public static void bootstrapTrades(BootstrapContext<VillagerTrade> ctx) {
        new ModVillagerTrades(HolderHelper.create(ctx)).generate(ctx);
    }

    public static void bootstrapTradeSets(BootstrapContext<TradeSet> ctx) {
        TRADER_PROFESSIONS.forEach(p -> registerTradeSetsForProfession(ctx, p));
        registerTradeSet(ctx, WANDERING_TRADER_BUYING_TRADES, TradeSets.WANDERING_TRADER_BUYING, 4);
        registerTradeSet(ctx, WANDERING_TRADER_COMMON_TRADES, TradeSets.WANDERING_TRADER_COMMON, 7);
        registerTradeSet(ctx, WANDERING_TRADER_UNCOMMON_TRADES, TradeSets.WANDERING_TRADER_UNCOMMON, 3);
    }

    private static Map<ResourceKey<VillagerProfession>, List<Set<Holder<VillagerTrade>>>> createTradeMap() {
        Map<ResourceKey<VillagerProfession>, List<Set<Holder<VillagerTrade>>>> result = new HashMap<>();
        TRADER_PROFESSIONS.forEach(p ->
                result.put(p, List.of(new HashSet<>(), new HashSet<>(), new HashSet<>(), new HashSet<>(), new HashSet<>()))
        );
        return result;
    }

    private static void registerTradeSetsForProfession(
            BootstrapContext<TradeSet> context,
            ResourceKey<VillagerProfession> profession) {

        List<Set<Holder<VillagerTrade>>> trades = TRADE_MAP.get(profession);

        int[] counts = SPECIAL_TRADE_COUNTS.getOrDefault(profession, DEFAULT_COUNTS);

        for (int i = 0; i < 5; i++) {
            ResourceKey<TradeSet> setId = ResourceKey.create(Registries.TRADE_SET,
                    profession.identifier().withSuffix("/level_" + (i + 1)));
            registerTradeSet(context, trades.get(i), setId, counts[i]);
        }
    }

    private static void registerTradeSet(BootstrapContext<TradeSet> context,
                                         Set<Holder<VillagerTrade>> trades,
                                         ResourceKey<TradeSet> setId,
                                         int generatedCount) {
        if (trades.isEmpty()) return;
        HolderGetter<VillagerTrade> tradeLookup = context.lookup(Registries.VILLAGER_TRADE);
        context.register(setId,
                new TradeSet(HolderSet.direct(trades.stream().map(Holder::key).distinct().map(tradeLookup::getOrThrow).toList()),
                        ContextIntProviders.exactly(generatedCount), false,
                        Optional.of(setId.identifier().withPrefix("trade_set/"))));

    }


    private static void tradeSetCount(ResourceKey<VillagerProfession> profession, VillagerTradeBuilder.TraderLevel level, int count) {
        SPECIAL_TRADE_COUNTS.computeIfAbsent(profession, k -> DEFAULT_COUNTS.clone())[level.ordinal()] = count;
    }

    public void generate(BootstrapContext<VillagerTrade> context) {
        HolderSet<Enchantment> nonTreasure = holderSet(ModTags.Enchantments.TRADABLE_NON_TREASURE);
        HolderSet<Enchantment> anyEnchantment = holderSet(EnchantmentTags.TRADEABLE);
        Set<Item> dyes = new HashSet<>(List.of(
                Items.DYE.pick(DyeColor.WHITE), Items.DYE.pick(DyeColor.ORANGE), Items.DYE.pick(DyeColor.MAGENTA), Items.DYE.pick(DyeColor.LIGHT_BLUE),
                Items.DYE.pick(DyeColor.YELLOW), Items.DYE.pick(DyeColor.LIME), Items.DYE.pick(DyeColor.PINK), Items.DYE.pick(DyeColor.GRAY),
                Items.DYE.pick(DyeColor.LIGHT_GRAY), Items.DYE.pick(DyeColor.CYAN), Items.DYE.pick(DyeColor.PURPLE), Items.DYE.pick(DyeColor.BLUE),
                Items.DYE.pick(DyeColor.BROWN), Items.DYE.pick(DyeColor.GREEN), Items.DYE.pick(DyeColor.RED), Items.DYE.pick(DyeColor.BLACK)
        ));

        // WANDERING TRADER

        // buying, pays good money for uncommon-to-rare items
        trade(Items.RESIN_CLUMP)
                .wanderingTraderBuying()
                .givesEmeraldsFor(Items.RESIN_CLUMP, 16, 1)
                .maxUses(16)
                .build(context);

        trade(Items.RESIN_BLOCK)
                .wanderingTraderBuying()
                .givesEmeraldsFor(Items.RESIN_BLOCK, 3, 2)
                .maxUses(16)
                .build(context);

        trade(Items.SLIME_BALL)
                .wanderingTraderBuying()
                .givesEmeraldsFor(Items.SLIME_BALL, 16, 1)
                .maxUses(16)
                .build(context);


        trade(Items.SLIME_BLOCK)
                .wanderingTraderBuying()
                .givesEmeraldsFor(Items.SLIME_BLOCK, 3, 2)
                .maxUses(16)
                .build(context);

        trade(Items.VERDANT_FROGLIGHT)
                .wanderingTraderBuying()
                .givesEmeraldsFor(Items.VERDANT_FROGLIGHT, 1, 16)
                .maxUses(8)
                .build(context);

        trade(Items.PEARLESCENT_FROGLIGHT)
                .wanderingTraderBuying()
                .givesEmeraldsFor(Items.PEARLESCENT_FROGLIGHT, 1, 16)
                .maxUses(8)
                .build(context);

        trade(Items.OCHRE_FROGLIGHT)
                .wanderingTraderBuying()
                .givesEmeraldsFor(Items.OCHRE_FROGLIGHT, 1, 16)
                .maxUses(8)
                .build(context);

        trade(Items.HONEYCOMB)
                .wanderingTraderBuying()
                .givesEmeraldsFor(Items.HONEYCOMB, 1, 2)
                .maxUses(8)
                .build(context);

        trade(Items.HONEYCOMB_BLOCK)
                .wanderingTraderBuying()
                .givesEmeraldsFor(Items.HONEYCOMB_BLOCK, 1, 10)
                .maxUses(4)
                .build(context);

        trade(Items.AMETHYST_CLUSTER)
                .wanderingTraderBuying()
                .costs(Items.AMETHYST_CLUSTER)
                .givesEmeralds(4)
                .maxUses(4)
                .build(context);

        trade(Items.ECHO_SHARD)
                .wanderingTraderBuying()
                .givesEmeraldsFor(Items.ECHO_SHARD, 1, 16)
                .maxUses(4)
                .build(context);

        trade(Items.SPONGE)
                .wanderingTraderBuying()
                .givesEmeraldsFor(Items.SPONGE, 1, 6)
                .maxUses(8)
                .build(context);

        trade(Items.DRAGON_BREATH)
                .wanderingTraderBuying()
                .givesEmeraldsFor(Items.DRAGON_BREATH, 1, 8)
                .maxUses(4)
                .build(context);

        trade(Items.CHORUS_FRUIT)
                .wanderingTraderBuying()
                .givesEmeraldsFor(Items.CHORUS_FRUIT, 8, 4)
                .maxUses(8)
                .build(context);

        trade(ModItems.FIREFLY_JAR_SCULK)
                .wanderingTraderBuying()
                .givesEmeraldsFor(ModItems.FIREFLY_JAR_SCULK, 1, 8)
                .maxUses(4)
                .build(context);

        trade(ModItems.FIREFLY_JAR_END)
                .wanderingTraderBuying()
                .givesEmeraldsFor(ModItems.FIREFLY_JAR_END, 1, 8)
                .maxUses(4)
                .build(context);

        trade(ModItems.FIREFLY_JAR_SOUL)
                .wanderingTraderBuying()
                .givesEmeraldsFor(ModItems.FIREFLY_JAR_SOUL, 1, 8)
                .maxUses(4)
                .build(context);

        trade(ModItems.TINCTORIA_BULB_RAINBOW)
                .wanderingTraderBuying()
                .givesEmeraldsFor(ModItems.TINCTORIA_BULB_RAINBOW, 1, 12)
                .maxUses(4)
                .build(context);


        // selling common
        // biome-matched saplings
        trade(Items.OAK_SAPLING)
                .wanderingTraderCommon()
                .outsideOfBiome(helper.<Biome>setBuilder().add(Biomes.BAMBOO_JUNGLE, Biomes.COLD_OCEAN, Biomes.DARK_FOREST,
                                Biomes.DEEP_COLD_OCEAN, Biomes.DEEP_FROZEN_OCEAN, Biomes.DEEP_LUKEWARM_OCEAN, Biomes.DEEP_OCEAN,
                                Biomes.FLOWER_FOREST, Biomes.FOREST, Biomes.FROZEN_OCEAN, Biomes.FROZEN_RIVER, Biomes.JUNGLE,
                                Biomes.LUKEWARM_OCEAN, Biomes.OCEAN, Biomes.MEADOW, Biomes.PLAINS, Biomes.RIVER, Biomes.SAVANNA,
                                Biomes.SAVANNA_PLATEAU, Biomes.SPARSE_JUNGLE, Biomes.SUNFLOWER_PLAINS, Biomes.SWAMP,
                                Biomes.WARM_OCEAN, Biomes.WINDSWEPT_FOREST, Biomes.WINDSWEPT_SAVANNA, Biomes.WOODED_BADLANDS)
                        .add(Tags.Biomes.PRIMARY_WOOD_TYPE_OAK))
                .gives(Items.OAK_SAPLING)
                .costsEmeralds(1)
                .maxUses(12)
                .build(context);

        trade(Items.SPRUCE_SAPLING)
                .wanderingTraderCommon()
                .outsideOfBiome(helper.<Biome>setBuilder().add(Biomes.GROVE, Biomes.OLD_GROWTH_PINE_TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA,
                                Biomes.SNOWY_PLAINS, Biomes.SNOWY_TAIGA, Biomes.TAIGA, Biomes.WINDSWEPT_FOREST,
                                Biomes.WINDSWEPT_HILLS)
                        .add(Tags.Biomes.PRIMARY_WOOD_TYPE_SPRUCE, Tags.Biomes.IS_CONIFEROUS_TREE, Tags.Biomes.IS_TAIGA, BiomeTags.IS_TAIGA))
                .gives(Items.SPRUCE_SAPLING)
                .costsEmeralds(1)
                .maxUses(12)
                .build(context);

        trade(Items.BIRCH_SAPLING)
                .wanderingTraderCommon()
                .outsideOfBiome(helper.<Biome>setBuilder().add(Biomes.DARK_FOREST, Biomes.FOREST, Biomes.BIRCH_FOREST, Biomes.MEADOW,
                        Biomes.OLD_GROWTH_BIRCH_FOREST).add(Tags.Biomes.IS_BIRCH_FOREST, Tags.Biomes.PRIMARY_WOOD_TYPE_BIRCH))
                .gives(Items.BIRCH_SAPLING)
                .costsEmeralds(1)
                .maxUses(12)
                .build(context);

        trade(Items.JUNGLE_SAPLING)
                .wanderingTraderCommon()
                .outsideOfBiome(helper.<Biome>setBuilder().add(Biomes.BAMBOO_JUNGLE, Biomes.JUNGLE, Biomes.SPARSE_JUNGLE)
                        .add(Tags.Biomes.PRIMARY_WOOD_TYPE_JUNGLE, Tags.Biomes.IS_JUNGLE, Tags.Biomes.IS_JUNGLE_TREE, BiomeTags.IS_JUNGLE))
                .gives(Items.JUNGLE_SAPLING)
                .costsEmeralds(1)
                .maxUses(12)
                .build(context);

        trade(Items.ACACIA_SAPLING)
                .wanderingTraderCommon()
                .outsideOfBiome(helper.<Biome>setBuilder().add(Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU, Biomes.WINDSWEPT_SAVANNA)
                        .add(BiomeTags.IS_SAVANNA, Tags.Biomes.IS_SAVANNA, Tags.Biomes.IS_SAVANNA_TREE, Tags.Biomes.PRIMARY_WOOD_TYPE_ACACIA))
                .gives(Items.ACACIA_SAPLING)
                .costsEmeralds(1)
                .maxUses(12)
                .build(context);

        trade(Items.DARK_OAK_SAPLING)
                .wanderingTraderCommon()
                .outsideOfBiome(helper.<Biome>setBuilder().add(Biomes.DARK_FOREST).add(Tags.Biomes.PRIMARY_WOOD_TYPE_DARK_OAK, Tags.Biomes.IS_DARK_FOREST))
                .gives(Items.DARK_OAK_SAPLING)
                .costsEmeralds(1)
                .maxUses(12)
                .build(context);

        trade(Items.PALE_OAK_SAPLING)
                .wanderingTraderCommon()
                .outsideOfBiome(helper.<Biome>setBuilder().add(Biomes.PALE_GARDEN).add(Tags.Biomes.PRIMARY_WOOD_TYPE_PALE_OAK))
                .gives(Items.PALE_OAK_SAPLING)
                .costsEmeralds(1)
                .maxUses(12)
                .build(context);

        trade(Items.AZALEA)
                .wanderingTraderCommon()
                .givesOneOf(Items.AZALEA, Items.FLOWERING_AZALEA)
                .costsEmeralds(1)
                .maxUses(12)
                .build(context);

        trade(Items.MANGROVE_PROPAGULE)
                .wanderingTraderCommon()
                .outsideOfBiome(helper.<Biome>setBuilder().add(Biomes.MANGROVE_SWAMP).add(Tags.Biomes.PRIMARY_WOOD_TYPE_MANGROVE))
                .gives(Items.MANGROVE_PROPAGULE)
                .costsEmeralds(1)
                .maxUses(12)
                .build(context);

        trade(Items.CHERRY_SAPLING)
                .wanderingTraderCommon()
                .outsideOfBiome(helper.<Biome>setBuilder().add(Biomes.CHERRY_GROVE).add(Tags.Biomes.PRIMARY_WOOD_TYPE_CHERRY))
                .gives(Items.CHERRY_SAPLING)
                .costsEmeralds(1)
                .maxUses(12)
                .build(context);


        trade("flowers")
                .wanderingTraderCommon()
                .givesOneOf(Items.ALLIUM, Items.AZURE_BLUET, Items.BLUE_ORCHID, Items.CORNFLOWER, Items.DANDELION,
                        Items.CLOSED_EYEBLOSSOM, Items.LILY_OF_THE_VALLEY, Items.OXEYE_DAISY, Items.POPPY,
                        Items.ORANGE_TULIP, Items.PINK_TULIP, Items.RED_TULIP, Items.WHITE_TULIP, Items.LILAC,
                        Items.PEONY, Items.ROSE_BUSH, Items.SUNFLOWER, Items.PINK_PETALS, Items.SPORE_BLOSSOM,
                        Items.WILDFLOWERS, Items.CACTUS_FLOWER, Items.GOLDEN_DANDELION)
                .costsEmeralds(1)
                .givenCount(8)
                .maxUses(12)
                .build(context);

        trade(Items.GRASS_BLOCK)
                .wanderingTraderCommon()
                .gives(Items.GRASS_BLOCK)
                .insideOfBiome(helper.<Biome>setBuilder().add(BiomeTags.IS_OCEAN, BiomeTags.IS_DEEP_OCEAN)
                        .add(Biomes.DESERT, Biomes.BADLANDS, Biomes.ERODED_BADLANDS))
                .costsEmeralds(2)
                .maxUses(16)
                .build(context);

        trade(Items.SLIME_BALL)
                .wanderingTraderCommon()
                .gives(Items.SLIME_BALL, 8)
                .outsideOfBiome(BiomeTags.ALLOWS_SURFACE_SLIME_SPAWNS)
                .costsEmeralds(1)
                .maxUses(8)
                .build(context);

        trade(Items.RESIN_CLUMP)
                .wanderingTraderCommon()
                .gives(Items.RESIN_CLUMP, 8)
                .outsideOfBiome(Biomes.PALE_GARDEN)
                .costsEmeralds(1)
                .maxUses(8)
                .build(context);


        trade(Items.RED_SAND)
                .wanderingTraderCommon()
                .gives(Items.RED_SAND, 16)
                .outsideOfBiome(BiomeTags.IS_BADLANDS)
                .costsEmeralds(1)
                .maxUses(8)
                .build(context);

        trade(ModItems.ENGRAVABLE_DISC)
                .wanderingTraderCommon()
                .gives(ModItems.ENGRAVABLE_DISC, 2)
                .costsEmeralds(3)
                .maxUses(8)
                .build(context);

        trade("copper_golem")
                .wanderingTraderCommon()
                .givesOneOf(Items.COPPER_GOLEM_STATUE.weathering().unaffected(), Items.COPPER_GOLEM_STATUE.weathering().exposed(),
                        Items.COPPER_GOLEM_STATUE.weathering().weathered(), Items.COPPER_GOLEM_STATUE.weathering().oxidized())
                .costsEmeralds(2)
                .maxUses(4)
                .build(context);

        trade("coral")
                .wanderingTraderCommon()
                .givesOneOf(Items.BRAIN_CORAL_BLOCK, Items.BRAIN_CORAL, Items.BRAIN_CORAL_FAN,
                        Items.TUBE_CORAL_BLOCK, Items.TUBE_CORAL, Items.TUBE_CORAL_FAN,
                        Items.BUBBLE_CORAL_BLOCK, Items.BUBBLE_CORAL, Items.BUBBLE_CORAL_FAN,
                        Items.FIRE_CORAL_BLOCK, Items.FIRE_CORAL, Items.FIRE_CORAL_FAN,
                        Items.HORN_CORAL_BLOCK, Items.HORN_CORAL, Items.HORN_CORAL_FAN)
                .givenCount(8)
                .outsideOfBiome(helper.<Biome>setBuilder().add(BiomeTags.PRODUCES_CORALS_FROM_BONEMEAL, BiomeTags.SPAWNS_CORAL_VARIANT_ZOMBIE_NAUTILUS))
                .costsEmeralds(1)
                .maxUses(8)
                .build(context);

        trade(Items.BEEHIVE)
                .wanderingTraderCommon()
                .gives(Items.BEEHIVE)
                .componentOnResult(DataComponents.BEES,
                        new Bees(List.of(
                                BeehiveBlockEntity.Occupant.create(500),
                                BeehiveBlockEntity.Occupant.create(300),
                                BeehiveBlockEntity.Occupant.create(200))))
                .costsEmeralds(2)
                .maxUses(2)
                .build(context);


        trade("bulk_dye")
                .wanderingTraderCommon()
                .givesOneOf(dyes.toArray(new Item[16]))
                .givenCount(32)
                .costsEmeralds(4)
                .maxUses(6)
                .build(context);

        trade("bulk_redstone_component")
                .wanderingTraderCommon()
                .givesOneOf(Items.DISPENSER, Items.PISTON, Items.STICKY_PISTON, Items.REPEATER, Items.COMPARATOR,
                        Items.DROPPER, Items.HOPPER, Items.CRAFTER, ModBlocks.COPPER_CELL, ModBlocks.COPPER_EVALUATOR,
                        ModBlocks.COPPER_MODULATOR, ModBlocks.COPPER_RANDOMIZER, ModBlocks.COPPER_RELAY, ModBlocks.COPPER_ROUTER,
                        ModBlocks.REDSTONE_DIMMER, Items.DAYLIGHT_DETECTOR, Items.REDSTONE_LAMP, Items.OBSERVER)
                .givenCount(32)
                .costsEmeralds(12)
                .maxUses(4)
                .build(context);

        trade(Items.AXOLOTL_BUCKET)
                .wanderingTraderCommon()
                .gives(Items.AXOLOTL_BUCKET)
                .alsoCosts(Items.BUCKET)
                .costsEmeralds(12)
                .resultModifier(SetAxolotlVariantFunction.builder().build())
                .singleUse()
                .build(context);


        trade("dripleaves")
                .wanderingTraderCommon()
                .givesOneOf(Items.BIG_DRIPLEAF, Items.SMALL_DRIPLEAF)
                .givenCount(8)
                .outsideOfBiome(Biomes.LUSH_CAVES)
                .costsEmeralds(2)
                .maxUses(16)
                .build(context);


        trade(ModItems.PAINT)
                .wanderingTraderCommon()
                .gives(ModItems.PAINT)
                .resultModifier(SetPaintFunction.builder().build())
                .costsEmeralds(4)
                .maxUses(4)
                .build(context);

        trade(ModItems.FIREFLY_JAR)
                .wanderingTraderCommon()
                .givesOneOf(ModItems.FIREFLY_JAR, ModItems.FIREFLY_JAR_LUSH,
                        ModItems.FIREFLY_JAR_PALE, ModItems.FIREFLY_JAR_MUSHROOM)
                .costsEmeralds(6)
                .maxUses(4)
                .build(context);

        trade("plz_dont_kill_me")
                .wanderingTraderCommon()
                .gives(Items.LEAD, 2)
                .costsEmeralds(2)
                .maxUses(8)
                .build(context);

        trade("moss")
                .wanderingTraderCommon()
                .givesOneOf(Items.MOSS_BLOCK, Items.PALE_MOSS_BLOCK)
                .givenCount(16)
                .outsideOfBiome(Biomes.LUSH_CAVES, Biomes.PALE_GARDEN)
                .costsEmeralds(2)
                .maxUses(8)
                .build(context);

        trade("podzol_or_mycelium")
                .wanderingTraderCommon()
                .givesOneOf(Items.PODZOL, Items.MYCELIUM)
                .givenCount(8)
                .costsEmeralds(3)
                .maxUses(8)
                .build(context);

        trade(Items.POINTED_DRIPSTONE)
                .wanderingTraderCommon()
                .gives(Items.POINTED_DRIPSTONE, 8)
                .costsEmeralds(2)
                .maxUses(8)
                .build(context);

        trade(Items.FROGSPAWN)
                .wanderingTraderCommon()
                .gives(Items.FROGSPAWN, 4)
                .outsideOfBiome(Biomes.SWAMP, Biomes.MANGROVE_SWAMP)
                .costsEmeralds(4)
                .maxUses(4)
                .build(context);

        // selling uncommon
        trade("powerful_enchanted_item")
                .wanderingTraderUncommon()
                .givesOneOf(Items.SHIELD, Items.TRIDENT, Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS,
                        Items.IRON_SHOVEL, Items.IRON_SWORD, Items.IRON_AXE, Items.IRON_PICKAXE, Items.IRON_SPEAR,
                        Items.CHAINMAIL_HELMET, Items.CHAINMAIL_CHESTPLATE, Items.CHAINMAIL_LEGGINGS, Items.CHAINMAIL_BOOTS,
                        Items.GOLDEN_HELMET, Items.GOLDEN_CHESTPLATE, Items.GOLDEN_LEGGINGS, Items.GOLDEN_BOOTS,
                        Items.GOLDEN_SHOVEL, Items.GOLDEN_SWORD, Items.GOLDEN_AXE, Items.GOLDEN_PICKAXE, Items.GOLDEN_SPEAR,
                        Items.COPPER_HELMET, Items.COPPER_CHESTPLATE, Items.COPPER_LEGGINGS, Items.COPPER_BOOTS,
                        Items.COPPER_SHOVEL, Items.COPPER_SWORD, Items.COPPER_AXE, Items.COPPER_PICKAXE, Items.COPPER_SPEAR,
                        Items.LEATHER_HELMET, Items.LEATHER_CHESTPLATE, Items.LEATHER_LEGGINGS, Items.LEATHER_BOOTS,
                        Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS,
                        Items.DIAMOND_SHOVEL, Items.DIAMOND_SWORD, Items.DIAMOND_AXE, Items.DIAMOND_PICKAXE, Items.DIAMOND_SPEAR)
                .enchantedItem(true, 4)
                .costsEmeraldBlocks(4, 12)
                .singleUse()
                .build(context);
        trade(ModItems.WANDERING_WINE_BOTTLE)
                .wanderingTraderUncommon()
                .gives(ModItems.WANDERING_WINE_BOTTLE)
                .resultModifier(SetWineDataFunction.create())
                .costsEmeralds(16, 24)
                .maxUses(6)
                .build(context);


        trade("music_disc")
                .wanderingTraderUncommon()
                .givesOneOf(ItemTags.CREEPER_DROP_MUSIC_DISCS)
                .costsEmeralds(8)
                .maxUses(2)
                .build(context);


        trade(Items.TURTLE_EGG)
                .wanderingTraderUncommon()
                .gives(Items.TURTLE_EGG)
                .costsEmeralds(4)
                .maxUses(4)
                .build(context);

        trade(Items.OMINOUS_BOTTLE)
                .wanderingTraderUncommon()
                .gives(Items.OMINOUS_BOTTLE)
                .alsoCosts(Items.GLASS_BOTTLE)
                .costsEmeralds(6)
                .maxUses(4)
                .build(context);

        trade("potion")
                .wanderingTraderUncommon()
                .givesOneOf(Items.POTION, Items.SPLASH_POTION)
                .resultModifier(SetPotionContentsFunction.builder().build())
                .costsEmeralds(8)
                .maxUses(4)
                .build(context);

        trade(Items.BLUE_ICE)
                .wanderingTraderUncommon()
                .gives(Items.BLUE_ICE, 12)
                .costsEmeralds(8)
                .maxUses(4)
                .build(context);


        trade(Items.BUDDING_AMETHYST)
                .wanderingTraderUncommon()
                .gives(Items.BUDDING_AMETHYST, 1)
                .costsEmeraldBlocks(12)
                .singleUse()
                .build(context);


        trade(ModItems.NIGHT_ESSENCE_MUSIC_DISC)
                .wanderingTraderUncommon()
                .gives(ModItems.NIGHT_ESSENCE_MUSIC_DISC)
                .costsEmeralds(16)
                .singleUse()
                .build(context);

        trade(Items.SNIFFER_EGG)
                .wanderingTraderUncommon()
                .gives(Items.SNIFFER_EGG)
                .costsEmeraldBlocks(8)
                .singleUse()
                .build(context);

        trade("armor_trim")
                .wanderingTraderUncommon()
                .givesOneOf(Items.BOLT_ARMOR_TRIM_SMITHING_TEMPLATE, Items.COAST_ARMOR_TRIM_SMITHING_TEMPLATE,
                        Items.DUNE_ARMOR_TRIM_SMITHING_TEMPLATE, Items.EYE_ARMOR_TRIM_SMITHING_TEMPLATE,
                        Items.FLOW_ARMOR_TRIM_SMITHING_TEMPLATE, Items.HOST_ARMOR_TRIM_SMITHING_TEMPLATE,
                        Items.RAISER_ARMOR_TRIM_SMITHING_TEMPLATE, Items.RIB_ARMOR_TRIM_SMITHING_TEMPLATE,
                        Items.SENTRY_ARMOR_TRIM_SMITHING_TEMPLATE, Items.SHAPER_ARMOR_TRIM_SMITHING_TEMPLATE,
                        Items.SILENCE_ARMOR_TRIM_SMITHING_TEMPLATE, Items.SNOUT_ARMOR_TRIM_SMITHING_TEMPLATE,
                        Items.SPIRE_ARMOR_TRIM_SMITHING_TEMPLATE, Items.TIDE_ARMOR_TRIM_SMITHING_TEMPLATE,
                        Items.VEX_ARMOR_TRIM_SMITHING_TEMPLATE, Items.WARD_ARMOR_TRIM_SMITHING_TEMPLATE,
                        Items.WAYFINDER_ARMOR_TRIM_SMITHING_TEMPLATE, Items.WILD_ARMOR_TRIM_SMITHING_TEMPLATE)
                .costsEmeraldBlocks(4)
                .singleUse()
                .build(context);

        trade(ModItems.LOST_BUNDLE)
                .wanderingTraderUncommon()
                .gives(ModItems.LOST_BUNDLE, 1)
                .merchantCondition(new LostItemsExistCondition())
                .costsEmeralds(8, 32)
                .singleUse()
                .build(context);


        // ARMORER
        // novice, buys materials. THESE TRADES ARE COMMON TO ALL SMITH TYPES
        // 3 TRADES
        Stream.of(trade(Items.COAL, "buy")
                        .givesEmeralds(1)
                        .costs(Items.COAL, 16),

                trade(Items.COPPER_INGOT, "buy")
                        .givesEmeralds(1)
                        .costs(Items.COPPER_INGOT, 12),

                trade(Items.GOLD_INGOT, "buy")
                        .givesEmeralds(1)
                        .costs(Items.GOLD_INGOT, 8),

                trade(Items.IRON_INGOT, "buy")
                        .givesEmeralds(1)
                        .costs(Items.IRON_INGOT, 8),

                trade(Items.DIAMOND, "buy")
                        .givesEmeralds(16, 24)
                        .costs(Items.DIAMOND, 1)
        ).forEach(b -> {
            b // ALL SMITHS GET THESE
                    .profession(ARMORER)
                    .novice()
                    .maxUses(16)
                    .alsoFor(TOOLSMITH, NOVICE)
                    .alsoFor(WEAPONSMITH, NOVICE)
                    .build(context);
        });


        // apprentice, sells chainmail
        // 2 TRADES
        tradeSetCount(ARMORER, APPRENTICE, 2);
        trade("chainmail_small")
                .costsEmeralds(10, 16)
                .givesOneOf(Items.CHAINMAIL_HELMET, Items.CHAINMAIL_BOOTS)
                .apprentice()
                .profession(ARMORER)
                .maxUses(4)
                .build(context);

        trade("chainmail_large")
                .costsEmeralds(16, 24)
                .givesOneOf(Items.CHAINMAIL_CHESTPLATE, Items.CHAINMAIL_LEGGINGS)
                .apprentice()
                .profession(ARMORER)
                .maxUses(4)
                .build(context);


        // journeyman, enchants iron/chainmail/gold
        // 3 TRADES
        Stream.of(Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS,
                Items.CHAINMAIL_HELMET, Items.CHAINMAIL_CHESTPLATE, Items.CHAINMAIL_LEGGINGS, Items.CHAINMAIL_BOOTS).forEach(item -> {
            trade(item)
                    .enchantsItem(item, false)
                    .costsEmeralds(12, 18)
                    .journeyman()
                    .profession(ARMORER)
                    .singleUse()
                    .build(context);
        });

        Stream.of(Items.GOLDEN_HELMET, Items.GOLDEN_CHESTPLATE, Items.GOLDEN_LEGGINGS, Items.GOLDEN_BOOTS).forEach(item -> {
            trade(item)
                    .enchantsItem(item, false, 2)
                    .costsEmeralds(12, 18)
                    .journeyman()
                    .profession(ARMORER)
                    .singleUse()
                    .build(context);
        });


        // expert, sells hammerblend and one random piece of enchanted iron/chainmail armor with 3/2 enchants
        // 3 TRADES
        trade(ModBlocks.HAMMERBLEND)
                .costsEmeralds(24, 48)
                .gives(ModBlocks.HAMMERBLEND, 2)
                .expert()
                .profession(ARMORER)
                .maxUses(6)
                .build(context);


        trade("enchanted_armor_3")
                .costsEmeralds(32, 64)
                .givesOneOf(Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS,
                        Items.CHAINMAIL_HELMET, Items.CHAINMAIL_CHESTPLATE, Items.CHAINMAIL_LEGGINGS, Items.CHAINMAIL_BOOTS)
                .enchantedItem(true, 3)
                .expert()
                .profession(ARMORER)
                .maxUses(4)
                .build(context);


        trade("enchanted_armor_2")
                .costsEmeralds(24, 48)
                .givesOneOf(Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS,
                        Items.CHAINMAIL_HELMET, Items.CHAINMAIL_CHESTPLATE, Items.CHAINMAIL_LEGGINGS, Items.CHAINMAIL_BOOTS)
                .enchantedItem(false, 2)
                .expert()
                .profession(ARMORER)
                .maxUses(4)
                .build(context);

        // master sells a random piece of 3-enchanted diamond armor.
        // 1 TRADE
        tradeSetCount(ARMORER, MASTER, 1);

        trade("enchanted_diamond_3")
                .costsEmeralds(48, 64)
                .givesOneOf(Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS)
                .enchantedItem(true, 3)
                .master()
                .profession(ARMORER)
                .singleUse()
                .build(context);


        // BUTCHER

        // novice, buys and sells raw meat
        // 3 TRADES
        Stream.of(Items.BEEF, Items.MUTTON, Items.RABBIT, Items.CHICKEN, Items.PORKCHOP, ModItems.RAW_CHEVON.asItem()).forEach(item -> {
            trade(item, "sell")
                    .gives(item)
                    .costsEmeralds(3)
                    .profession(BUTCHER)
                    .novice()
                    .maxUses(16)
                    .build(context);
            trade(item, "buy")
                    .givesEmeralds(2)
                    .costs(item)
                    .profession(BUTCHER)
                    .novice()
                    .maxUses(16)
                    .build(context);
        });

        trade(ModBlocks.SALT_DUST, "buy")
                .givesEmeralds(2)
                .costs(ModBlocks.SALT_DUST, 4)
                .profession(BUTCHER)
                .novice()
                .maxUses(16)
                .build(context);

        trade(ModItems.HOGLIN_SHANK, "buy")
                .givesEmeralds(4)
                .costs(ModItems.HOGLIN_SHANK)
                .profession(BUTCHER)
                .novice()
                .maxUses(16)
                .build(context);

        // apprentice, sells cooked salted meat and meat-crafted foods
        // 3 TRADES
        Stream.of(Items.COOKED_BEEF, Items.COOKED_MUTTON, Items.COOKED_RABBIT, Items.COOKED_CHICKEN, Items.COOKED_PORKCHOP,
                ModItems.COOKED_CHEVON.asItem()).forEach(item -> {
            trade(item)
                    .gives(item, 3, 4)
                    .componentOnResult(ModDataComponents.SALTED.get())
                    .costsEmeralds(4, 7)
                    .profession(BUTCHER)
                    .apprentice()
                    .maxUses(8)
                    .build(context);

        });

        trade(Items.RABBIT_STEW)
                .gives(Items.RABBIT_STEW)
                .alsoCosts(Items.BOWL)
                .costsEmeralds(4, 7)
                .profession(BUTCHER)
                .apprentice()
                .maxUses(8)
                .build(context);

        // journeyman, sells non-meat animal resources with biome-specific variants
        // 3 TRADES
        trade(Items.EGG)
                .gives(Items.EGG, 4, 12)
                .costsEmeralds(1, 3)
                .profession(BUTCHER)
                .journeyman()
                .maxUses(8)
                .biome(PLAINS, SWAMP)
                .build(context);

        trade(Items.BROWN_EGG)
                .gives(Items.BROWN_EGG, 4, 12)
                .costsEmeralds(1, 3)
                .profession(BUTCHER)
                .journeyman()
                .maxUses(8)
                .biome(DESERT, SAVANNA, JUNGLE)
                .build(context);


        trade(Items.BLUE_EGG)
                .gives(Items.BLUE_EGG, 4, 12)
                .costsEmeralds(1, 3)
                .profession(BUTCHER)
                .journeyman()
                .maxUses(8)
                .biome(SNOW, TAIGA)
                .build(context);

        trade(Items.MILK_BUCKET)
                .gives(Items.MILK_BUCKET)
                .costsEmeralds(1)
                .alsoCosts(Items.BUCKET)
                .profession(BUTCHER)
                .journeyman()
                .maxUses(16)
                .build(context);


        trade(Items.FEATHER)
                .gives(Items.FEATHER, 1, 6)
                .costsEmeralds(1, 3)
                .profession(BUTCHER)
                .journeyman()
                .maxUses(16)
                .build(context);

        trade(Items.BONE)
                .gives(Items.BONE, 1, 4)
                .costsEmeralds(2, 4)
                .profession(BUTCHER)
                .journeyman()
                .maxUses(16)
                .build(context);


        trade(ModItems.CHEESE_SLICE)
                .gives(ModItems.CHEESE_SLICE, 4)
                .costsEmeralds(3)
                .profession(BUTCHER)
                .journeyman()
                .maxUses(8)
                .build(context);

        // expert, sells salt and goat horns
        // 2 TRADES
        tradeSetCount(BUTCHER, EXPERT, 2);
        trade(ModBlocks.SALT_BLOCK)
                .gives(ModBlocks.SALT_BLOCK, 2)
                .costsEmeralds(16, 32)
                .profession(BUTCHER)
                .expert()
                .maxUses(8)
                .build(context);


        trade(Items.GOAT_HORN)
                .gives(Items.GOAT_HORN)
                .resultModifier(SetInstrumentFunction.setInstrumentOptions(holderSet(InstrumentTags.GOAT_HORNS)).build())
                .costsEmeralds(12, 24)
                .profession(BUTCHER)
                .expert()
                .maxUses(8)
                .build(context);


        // master, rabbit's foot and nothing else
        // 1 TRADE
        tradeSetCount(BUTCHER, MASTER, 1);
        trade(Items.RABBIT_FOOT)
                .gives(Items.RABBIT_FOOT)
                .costsEmeralds(16, 32)
                .profession(BUTCHER)
                .master()
                .maxUses(4)
                .build(context);


        // CARTOGRAPHER

        // novice, buy map materials and sell compasses
        // 3 TRADES
        trade(Items.PAPER)
                .givesEmeralds(1, 2)
                .costs(Items.PAPER, 16, 24)
                .profession(CARTOGRAPHER)
                .novice()
                .maxUses(16)
                .build(context);

        trade(Items.GLASS_PANE)
                .givesEmeralds(1, 2)
                .costs(Items.GLASS_PANE, 10, 16)
                .profession(CARTOGRAPHER)
                .novice()
                .maxUses(16)
                .build(context);


        trade(Items.COMPASS)
                .gives(Items.COMPASS)
                .costsEmeralds(4, 8)
                .profession(CARTOGRAPHER)
                .novice()
                .maxUses(8)
                .build(context);

        // apprentice, sell empty maps, lodestones and item frames
        // 3 TRADES
        trade(Items.MAP)
                .gives(Items.MAP)
                .costsEmeralds(8, 12)
                .profession(CARTOGRAPHER)
                .apprentice()
                .maxUses(8)
                .build(context);

        trade(Items.LODESTONE)
                .gives(Items.LODESTONE)
                .costsEmeralds(8, 12)
                .profession(CARTOGRAPHER)
                .apprentice()
                .maxUses(8)
                .build(context);

        trade(Items.ITEM_FRAME)
                .gives(Items.ITEM_FRAME, 1, 3)
                .costsEmeralds(8, 16)
                .profession(CARTOGRAPHER)
                .apprentice()
                .maxUses(8)
                .build(context);

        trade(Items.GLOW_ITEM_FRAME)
                .gives(Items.GLOW_ITEM_FRAME, 1, 3)
                .costsEmeralds(8, 16)
                .profession(CARTOGRAPHER)
                .apprentice()
                .maxUses(8)
                .build(context);


        trade(Items.SPYGLASS)
                .gives(Items.SPYGLASS)
                .costsEmeralds(8)
                .profession(CARTOGRAPHER)
                .apprentice()
                .maxUses(4)
                .build(context);

        // journeyman, sell chalk, buy calcite
        // 3 TRADES
        trade(ModItems.CHALK)
                .gives(ModItems.CHALK)
                .costsEmeralds(4, 8)
                .profession(CARTOGRAPHER)
                .journeyman()
                .maxUses(8)
                .build(context);

        trade(ModItems.GLOWCHALK)
                .gives(ModItems.GLOWCHALK)
                .costsEmeralds(8, 16)
                .profession(CARTOGRAPHER)
                .journeyman()
                .maxUses(8)
                .build(context);

        trade(Items.CALCITE)
                .costs(Items.CALCITE, 32)
                .givesEmeralds(8, 16)
                .profession(CARTOGRAPHER)
                .journeyman()
                .maxUses(16)
                .build(context);

        // expert, sell any craftable banner pattern, two trades selling distinct ones
        // 2 TRADES
        tradeSetCount(CARTOGRAPHER, EXPERT, 2);
        trade("banner_patterns_cheap")
                .givesOneOf(Items.FIELD_MASONED_BANNER_PATTERN, Items.BORDURE_INDENTED_BANNER_PATTERN,
                        Items.FLOWER_BANNER_PATTERN)
                .costsEmeralds(16, 24)
                .profession(CARTOGRAPHER)
                .expert()
                .maxUses(4)
                .build(context);
        trade("banner_patterns_expensive")
                .givesOneOf(Items.CREEPER_BANNER_PATTERN, Items.SKULL_BANNER_PATTERN, Items.MOJANG_BANNER_PATTERN)
                .costsEmeralds(24, 32)
                .profession(CARTOGRAPHER)
                .expert()
                .maxUses(4)
                .build(context);

        // master, sell explorer maps
        // 3 TRADES
        trade("village_explorer_map_taiga")
                .givesExplorerMap("village_taiga", StructureTags.ON_TAIGA_VILLAGE_MAPS, MapDecorationTypes.TAIGA_VILLAGE)
                .costsEmeralds(32, 64)
                .profession(CARTOGRAPHER)
                .biome(SWAMP, SNOW, PLAINS)
                .master()
                .maxUses(4)
                .build(context);

        trade("witch_hut_explorer_map")
                .givesExplorerMap("explorer_swamp", StructureTags.ON_SWAMP_HUT_MAPS, MapDecorationTypes.SWAMP_HUT)
                .costsEmeralds(32, 64)
                .profession(CARTOGRAPHER)
                .biome(TAIGA, SNOW, JUNGLE)
                .master()
                .maxUses(4)
                .build(context);


        trade("village_explorer_map_snow")
                .givesExplorerMap("village_snowy", StructureTags.ON_SNOWY_VILLAGE_MAPS, MapDecorationTypes.SNOWY_VILLAGE)
                .costsEmeralds(32, 64)
                .profession(CARTOGRAPHER)
                .biome(TAIGA, SWAMP)
                .master()
                .maxUses(4)
                .build(context);

        trade("village_explorer_map_savanna")
                .givesExplorerMap("village_savanna", StructureTags.ON_SAVANNA_VILLAGE_MAPS, MapDecorationTypes.SAVANNA_VILLAGE)
                .costsEmeralds(32, 64)
                .profession(CARTOGRAPHER)
                .biome(PLAINS, JUNGLE, DESERT)
                .master()
                .maxUses(4)
                .build(context);

        trade("village_explorer_map_plains")
                .givesExplorerMap("village_plains", StructureTags.ON_PLAINS_VILLAGE_MAPS, MapDecorationTypes.PLAINS_VILLAGE)
                .costsEmeralds(32, 64)
                .profession(CARTOGRAPHER)
                .biome(TAIGA, SNOW, SAVANNA, DESERT)
                .master()
                .maxUses(4)
                .build(context);

        trade("jungle_temple_explorer_map")
                .givesExplorerMap("explorer_jungle", StructureTags.ON_JUNGLE_PYRAMID_MAPS, MapDecorationTypes.JUNGLE_TEMPLE)
                .costsEmeralds(32, 64)
                .profession(CARTOGRAPHER)
                .biome(SWAMP, SAVANNA, DESERT)
                .master()
                .maxUses(4)
                .build(context);


        trade("village_explorer_map_desert")
                .givesExplorerMap("village_desert", StructureTags.ON_DESERT_VILLAGE_MAPS, MapDecorationTypes.DESERT_VILLAGE)
                .costsEmeralds(32, 64)
                .profession(CARTOGRAPHER)
                .biome(SAVANNA, JUNGLE)
                .master()
                .maxUses(4)
                .build(context);

        trade("trial_chambers_explorer_map")
                .givesExplorerMap("trial_chambers", StructureTags.ON_BURIED_TRIAL_CHAMBERS_MAPS, MapDecorationTypes.TRIAL_CHAMBERS)
                .costsEmeralds(32, 64)
                .profession(CARTOGRAPHER)
                .master()
                .maxUses(4)
                .build(context);

        trade("ocean_monument_explorer_map")
                .givesExplorerMap("monument", StructureTags.ON_OCEAN_MONUMENT_MAPS, MapDecorationTypes.OCEAN_MONUMENT)
                .costsEmeralds(32, 64)
                .profession(CARTOGRAPHER)
                .master()
                .maxUses(4)
                .build(context);


        trade("woodland_mansion_explorer_map")
                .givesExplorerMap("mansion", StructureTags.ON_WOODLAND_MANSION_MAPS, MapDecorationTypes.WOODLAND_MANSION)
                .costsEmeralds(32, 64)
                .profession(CARTOGRAPHER)
                .master()
                .maxUses(4)
                .build(context);


        Set<Item> untradable = Set.of(
                Items.ENCHANTED_GOLDEN_APPLE, Items.CAKE, Items.POPPED_CHORUS_FRUIT,
                ModItems.POWDERED_SHULKER_SHELL.get(), Items.ENDER_PEARL);
        Set<Item> potionIngredients = Stream.of(
                Items.SUGAR,
                Items.RABBIT_FOOT,
                Items.GLISTERING_MELON_SLICE,
                Items.SPIDER_EYE,
                Items.BLAZE_POWDER,
                Items.GOLDEN_CARROT,
                Items.GHAST_TEAR,
                Items.PUFFERFISH,
                Items.MAGMA_CREAM,
                Items.PHANTOM_MEMBRANE,
                Items.BREEZE_ROD,
                Items.STONE,
                Items.COBWEB,
                Items.SLIME_BLOCK,
                Items.COOKIE,
                Items.ENCHANTED_GOLDEN_APPLE,
                Items.GLOW_INK_SAC,
                Items.BROWN_MUSHROOM,
                Items.RED_MUSHROOM,
                Items.CAKE,
                Items.GOLDEN_APPLE,
                Items.ROTTEN_FLESH,
                Items.POPPED_CHORUS_FRUIT,
                Items.ARMADILLO_SCUTE,
                Items.NAUTILUS_SHELL,
                Items.CACTUS,
                Items.ENDER_PEARL,
                Items.TWISTING_VINES,
                Items.GOLDEN_DANDELION,
                ModItems.FOUR_LEAF_CLOVER,
                ModItems.POWDERED_SHULKER_SHELL,
                ModItems.RAISER_CORTEX
        ).map(ItemLike::asItem).collect(Collectors.toSet());
        potionIngredients.removeAll(untradable);


        Set<Item> positive = Set.of(
                Items.SUGAR, Items.RABBIT_FOOT, Items.GLISTERING_MELON_SLICE, Items.BLAZE_POWDER,
                Items.GOLDEN_CARROT, Items.GHAST_TEAR, Items.PUFFERFISH, Items.MAGMA_CREAM,
                Items.PHANTOM_MEMBRANE, Items.COOKIE, Items.BROWN_MUSHROOM,
                Items.ARMADILLO_SCUTE, Items.NAUTILUS_SHELL, Items.CACTUS, Items.TWISTING_VINES,
                ModItems.FOUR_LEAF_CLOVER.get(), Items.GOLDEN_APPLE);

        Set<Item> weak = Set.of(
                Items.RABBIT_FOOT, Items.GOLDEN_CARROT, Items.PUFFERFISH, Items.PHANTOM_MEMBRANE,
                Items.SPIDER_EYE, Items.BREEZE_ROD, Items.SLIME_BLOCK, Items.ROTTEN_FLESH, Items.ARMADILLO_SCUTE, Items.GOLDEN_DANDELION);


        HolderSet<Item> weakPositive = holderSet(potionIngredients, i -> weak.contains(i) && positive.contains(i));
        HolderSet<Item> weakNegative = holderSet(potionIngredients, i -> weak.contains(i) && !positive.contains(i));
        HolderSet<Item> strongPositive = holderSet(potionIngredients, i -> !weak.contains(i) && positive.contains(i));
        HolderSet<Item> strongNegative = holderSet(potionIngredients, i -> !weak.contains(i) && !positive.contains(i));

        // CLERIC

        // novice, sells weak positive potion ingredients, buys mob drops
        // 3 TRADES
        trade("weak_positive_potion_ingredients")
                .givesOneOf(weakPositive)
                .givenCount(1, 4)
                .costsEmeralds(8, 12)
                .profession(CLERIC)
                .novice()
                .maxUses(8)
                .build(context);

        Stream.of(Items.ROTTEN_FLESH, Items.SPIDER_EYE, Items.GUNPOWDER, Items.BONE).forEach(item -> {
            trade(item, "buy")
                    .givesEmeralds(3)
                    .costs(item, 3, 7)
                    .profession(CLERIC)
                    .novice()
                    .maxUses(16)
                    .build(context);
        });


        // apprentice, sells any vanilla candle and weak negative potion ingredients
        // 2 TRADES
        tradeSetCount(CLERIC, APPRENTICE, 2);
        trade("candles")
                .givesOneOf(ItemTags.CANDLES)
                .givenCount(4, 8)
                .costsEmeralds(12, 16)
                .profession(CLERIC)
                .apprentice()
                .maxUses(12)
                .build(context);


        trade("weak_negative_potion_ingredients")
                .givesOneOf(weakNegative)
                .givenCount(1, 4)
                .costsEmeralds(12, 16)
                .profession(CLERIC)
                .apprentice()
                .maxUses(8)
                .build(context);

        // journeyman, sells strong positive potion ingredients
        // 1 TRADE
        tradeSetCount(CLERIC, JOURNEYMAN, 1);
        trade("strong_positive_potion_ingredients")
                .givesOneOf(strongPositive)
                .givenCount(1, 4)
                .costsEmeralds(16, 24)
                .profession(CLERIC)
                .journeyman()
                .maxUses(8)
                .build(context);


        // expert, sells strong negative potion ingredients and enderpearls
        // 2 TRADES
        tradeSetCount(CLERIC, EXPERT, 2);
        trade(Items.ENDER_PEARL)
                .gives(Items.ENDER_PEARL, 2)
                .costsEmeralds(24)
                .profession(CLERIC)
                .expert()
                .maxUses(4)
                .build(context);

        trade("strong_negative_potion_ingredients")
                .givesOneOf(strongNegative)
                .givenCount(1, 4)
                .costsEmeralds(24, 32)
                .profession(CLERIC)
                .expert()
                .maxUses(8)
                .build(context);

        // master, sells mystic bottles and a random potion
        // 3 TRADES
        trade("mystic_bottle_cheap")
                .gives(Items.EXPERIENCE_BOTTLE)
                .resultModifier(SetStoredEssenceFunction.builder(32, 64).build())
                .costsEmeralds(8, 16)
                .profession(CLERIC)
                .master()
                .maxUses(3)
                .build(context);


        trade("mystic_bottle_expensive")
                .gives(Items.EXPERIENCE_BOTTLE)
                .resultModifier(SetStoredEssenceFunction.builder(64, 128).build())
                .costsEmeralds(24, 48)
                .profession(CLERIC)
                .master()
                .maxUses(3)
                .build(context);

        trade(Items.POTION)
                .gives(Items.POTION)
                .resultModifier(SetPotionContentsFunction.builder().build())
                .costsEmeralds(24, 48)
                .profession(CLERIC)
                .master()
                .maxUses(8)
                .build(context);


        // FARMER

        // novice, sells and buys seeds and produce
        // 3 TRADES
        Stream.of(Items.BEETROOT_SEEDS, Items.WHEAT_SEEDS,
                Items.PUMPKIN_SEEDS, ModBlocks.GRAPEVINE).forEach(item -> {
            trade(item, "sell")
                    .gives(item, 4)
                    .costsEmeralds(2)
                    .profession(FARMER)
                    .novice()
                    .maxUses(16)
                    .build(context);
            trade(item, "buy")
                    .givesEmeralds(1)
                    .costs(item, 8, 12)
                    .profession(FARMER)
                    .novice()
                    .maxUses(16)
                    .build(context);
        });

        Stream.of(Items.BEETROOT, Items.POTATO, Items.CARROT, Items.WHEAT,
                Items.PUMPKIN, Items.APPLE, ModItems.GRAPES).forEach(item -> {
            trade(item, "sell")
                    .gives(item, 2, 4)
                    .costsEmeralds(2, 3)
                    .profession(FARMER)
                    .novice()
                    .maxUses(16)
                    .build(context);
            trade(item, "buy")
                    .givesEmeralds(1)
                    .costs(item, 2, 4)
                    .profession(FARMER)
                    .novice()
                    .maxUses(16)
                    .build(context);
        });

        // apprentice, sells  products
        // 3 TRADES
        Stream.of(Items.BREAD, Items.PUMPKIN_PIE, Items.BEETROOT_SOUP, Items.BAKED_POTATO).forEach(item -> {
            trade(item)
                    .gives(item, 2, 4)
                    .costsEmeralds(6, 12)
                    .profession(FARMER)
                    .apprentice()
                    .maxUses(8)
                    .build(context);
        });


        // journeyman, sells and buys advanced products
        // 3 TRADES
        Stream.of(Items.COOKIE, Items.HONEY_BOTTLE, Items.HONEYCOMB).forEach(item -> {
            trade(item, "sell")
                    .gives(item, 1, 2)
                    .costsEmeralds(8, 12)
                    .profession(FARMER)
                    .journeyman()
                    .maxUses(8)
                    .build(context);
            trade(item, "buy")
                    .givesEmeralds(item == Items.COOKIE ? 1 : 2)
                    .costs(item, item == Items.COOKIE ? 8 : 1)
                    .profession(FARMER)
                    .journeyman()
                    .maxUses(8)
                    .build(context);
        });

        trade(Items.CAKE, "sell")
                .gives(Items.CAKE)
                .costsEmeralds(12)
                .profession(FARMER)
                .journeyman()
                .maxUses(4)
                .build(context);


        trade(Items.BEEHIVE)
                .costsEmeralds(12, 16)
                .gives(Items.BEEHIVE)
                .profession(FARMER)
                .journeyman()
                .maxUses(2)
                .build(context);


        trade(ModBlocks.CASK)
                .gives(ModBlocks.CASK)
                .costsEmeralds(8)
                .profession(FARMER)
                .journeyman()
                .maxUses(4)
                .build(context);

        // expert, sells wine
        // 2 TRADES
        tradeSetCount(FARMER, EXPERT, 2);
        Stream.of(ModItems.RED_WINE_BOTTLE, ModItems.BURGUNDY_WINE_BOTTLE,
                ModItems.BERYL_WINE_BOTTLE, ModItems.GLOWING_WINE_BOTTLE, ModItems.CIDER_BOTTLE,
                ModItems.MEAD_BOTTLE).forEach(item -> {
            trade(item)
                    .gives(item)
                    .costsEmeralds(14, 20)
                    .profession(FARMER)
                    .expert()
                    .resultModifier(SetWineDataFunction.create())
                    .build(context);

        });

        // master, sells golden items
        // 2 TRADES
        tradeSetCount(FARMER, MASTER, 2);
        trade(ModItems.GLIMMERING_CIDER_BOTTLE)
                .gives(ModItems.GLIMMERING_CIDER_BOTTLE)
                .costsEmeralds(16, 24)
                .profession(FARMER)
                .master()
                .resultModifier(SetWineDataFunction.create())
                .build(context);


        Stream.of(Items.GOLDEN_CARROT, Items.GLISTERING_MELON_SLICE, Items.GOLDEN_APPLE).forEach(item -> {
            trade(item)
                    .gives(item)
                    .costsEmeralds(16, 24)
                    .profession(FARMER)
                    .master()
                    .build(context);
        });


        // biome-specific
        //JUNGLE
        Stream.of(Items.COCOA_BEANS, Items.MELON_SEEDS, Items.BAMBOO).forEach(item -> {
            trade(item, "sell")
                    .gives(item, 4)
                    .costsEmeralds(2)
                    .profession(FARMER).biome(JUNGLE)
                    .novice()
                    .maxUses(16)
                    .build(context);
            trade(item, "buy")
                    .givesEmeralds(1)
                    .costs(item, 8, 12)
                    .profession(FARMER).biome(JUNGLE)
                    .novice()
                    .maxUses(16)
                    .build(context);
        });
        // DESERT
        Stream.of(Items.CACTUS_FLOWER, Items.CACTUS).forEach(item -> {
            trade(item, "sell")
                    .gives(item, 4)
                    .costsEmeralds(2)
                    .profession(FARMER).biome(DESERT)
                    .novice()
                    .maxUses(16)
                    .build(context);
            trade(item, "buy")
                    .givesEmeralds(1)
                    .costs(item, 8, 12)
                    .profession(FARMER).biome(DESERT)
                    .novice()
                    .maxUses(16)
                    .build(context);
        });
        // COLD
        Stream.of(Items.SWEET_BERRIES).forEach(item -> {
            trade(item, "sell")
                    .gives(item, 4)
                    .costsEmeralds(2)
                    .profession(FARMER).coldBiomes()
                    .novice()
                    .maxUses(16)
                    .build(context);
            trade(item, "buy")
                    .givesEmeralds(1)
                    .costs(item, 8, 12)
                    .profession(FARMER).coldBiomes()
                    .novice()
                    .maxUses(16)
                    .build(context);
        });

        // SWAMP
        Stream.of(Items.FIREFLY_BUSH, Items.BIG_DRIPLEAF, Items.SMALL_DRIPLEAF, Items.LILY_PAD, Items.SUGAR_CANE).forEach(item -> {
            trade(item, "sell")
                    .gives(item, 4)
                    .costsEmeralds(2)
                    .profession(FARMER).biome(SWAMP)
                    .novice()
                    .maxUses(16)
                    .build(context);
            trade(item, "buy")
                    .givesEmeralds(1)
                    .costs(item, 8, 12)
                    .profession(FARMER).biome(SWAMP)
                    .novice()
                    .maxUses(16)
                    .build(context);
        });


        // FISHERMAN
        // novice, buys raw fish and raw kelp
        // 3 TRADES
        Stream.of(Items.COD, Items.SALMON, Items.TROPICAL_FISH, Items.PUFFERFISH, Items.KELP).forEach(item -> {
            trade(item)
                    .givesEmeralds(3)
                    .costs(item, 8, 12)
                    .profession(FISHERMAN)
                    .novice()
                    .maxUses(16)
                    .build(context);
        });

        // apprentice, sells cooked salted fish, salted dried kelp and ink sacs
        // 3 TRADES
        Stream.of(Items.COOKED_COD, Items.COOKED_SALMON).forEach(item -> {
            trade(item)
                    .gives(item, 4)
                    .componentOnResult(ModDataComponents.SALTED.get())
                    .costsEmeralds(8, 12)
                    .profession(FISHERMAN)
                    .apprentice()
                    .maxUses(16)
                    .build(context);
        });

        trade(Items.DRIED_KELP)
                .gives(Items.DRIED_KELP, 16)
                .componentOnResult(ModDataComponents.SALTED.get())
                .costsEmeralds(2)
                .profession(FISHERMAN)
                .apprentice()
                .maxUses(16)
                .build(context);

        trade(Items.INK_SAC)
                .gives(Items.INK_SAC, 6)
                .costsEmeralds(8, 16)
                .profession(FISHERMAN)
                .apprentice()
                .maxUses(16)
                .build(context);


        // journeyman, sells pufferfish, dried kelp blocks, glow ink sacs.
        // 3 TRADES
        Stream.of(Items.PUFFERFISH, Items.DRIED_KELP_BLOCK, Items.GLOW_INK_SAC).forEach(item -> {
            trade(item)
                    .gives(item, 4)
                    .costsEmeralds(8, 16)
                    .profession(FISHERMAN)
                    .journeyman()
                    .maxUses(8)
                    .build(context);
        });


        trade(Items.SEA_PICKLE)
                .gives(Items.SEA_PICKLE, 4)
                .costsEmeralds(4)
                .profession(FISHERMAN)
                .journeyman()
                .maxUses(8)
                .build(context);

        trade(Items.PRISMARINE)
                .gives(Items.PRISMARINE, 8)
                .costsEmeralds(4)
                .profession(FISHERMAN)
                .journeyman()
                .maxUses(8)
                .build(context);

        // expert, sells buried treasure maps, nautilus shells axolotl buckets and tropical fish buckets
        // 3 TRADES
        trade(Items.NAUTILUS_SHELL)
                .gives(Items.NAUTILUS_SHELL)
                .costsEmeralds(8, 16)
                .profession(FISHERMAN)
                .expert()
                .maxUses(4)
                .build(context);

        trade(Items.AXOLOTL_BUCKET)
                .gives(Items.AXOLOTL_BUCKET)
                .alsoCosts(Items.BUCKET)
                .costsEmeralds(8, 16)
                .resultModifier(SetAxolotlVariantFunction.builder().build())
                .profession(FISHERMAN)
                .expert()
                .maxUses(6)
                .build(context);

        trade(Items.TROPICAL_FISH_BUCKET)
                .gives(Items.TROPICAL_FISH_BUCKET)
                .alsoCosts(Items.BUCKET)
                .costsEmeralds(4, 8)
                .resultModifier(SetTropicalFishVariantFunction.builder().build())
                .profession(FISHERMAN)
                .expert()
                .maxUses(6)
                .build(context);

        trade("buried_treasure_map")
                .givesBuriedTreasureMap()
                .costsEmeralds(24, 48)
                .profession(FISHERMAN)
                .expert()
                .singleUse()
                .build(context);


        // master, enchants fishing rods with 2 or 3 enchants
        // 2 TRADES
        tradeSetCount(FISHERMAN, MASTER, 2);
        trade("fishing_rod_enchants_2")
                .enchantsItem(Items.FISHING_ROD, false, 2)
                .costsEmeralds(24, 48)
                .profession(FISHERMAN)
                .master()
                .maxUses(4)
                .build(context);

        trade("fishing_rod_enchants_3")
                .enchantsItem(Items.FISHING_ROD, true, 3)
                .costsEmeralds(32, 64)
                .profession(FISHERMAN)
                .master()
                .maxUses(4)
                .build(context);


        // FLETCHER

        // novice, buys basic arrow materials
        // 3 TRADES
        trade(Items.FLINT, "buy")
                .givesEmeralds(1, 3)
                .costs(Items.FLINT, 32)
                .profession(FLETCHER)
                .novice()
                .maxUses(16)
                .build(context);

        trade(Items.STICK)
                .givesEmeralds(1)
                .costs(Items.STICK, 64)
                .profession(FLETCHER)
                .novice()
                .maxUses(16)
                .build(context);

        trade(Items.FEATHER)
                .givesEmeralds(1, 2)
                .costs(Items.FEATHER, 32)
                .profession(FLETCHER)
                .novice()
                .maxUses(16)
                .build(context);

        // apprentice, extracts flint from gravel, sells basic arrows, buys bow materials
        // 3 TRADES
        trade(Items.FLINT, "sell")
                .gives(Items.FLINT, 16)
                .costsEmeralds(2)
                .alsoCosts(Items.GRAVEL, 16)
                .profession(FLETCHER)
                .apprentice()
                .maxUses(12)
                .build(context);


        trade(Items.ARROW)
                .gives(Items.ARROW, 32)
                .costsEmeralds(8)
                .profession(FLETCHER)
                .apprentice()
                .maxUses(8)
                .build(context);

        trade(Items.STRING)
                .givesEmeralds(1, 2)
                .costs(Items.STRING, 24)
                .profession(FLETCHER)
                .apprentice()
                .maxUses(16)
                .build(context);

        // journeyman, sells a random fletched arrow, enchants bows, buys crossbow materials
        // 3 TRADES
        trade(Items.BOW, "single_enchant")
                .enchantsItem(Items.BOW, false)
                .costsEmeralds(12, 24)
                .profession(FLETCHER)
                .journeyman()
                .maxUses(4)
                .build(context);

        trade(ModItems.FLETCHED_ARROW)
                .gives(ModItems.FLETCHED_ARROW, 16)
                .costsEmeralds(12, 24)
                .resultModifier(SetArrowPartsFunction.builder().build())
                .profession(FLETCHER)
                .journeyman()
                .maxUses(8)
                .build(context);

        trade(Items.TRIPWIRE_HOOK)
                .givesEmeralds(1)
                .costs(Items.TRIPWIRE_HOOK, 12)
                .profession(FLETCHER)
                .journeyman()
                .maxUses(16)
                .build(context);

        trade(Items.SPECTRAL_ARROW)
                .gives(Items.SPECTRAL_ARROW, 16)
                .costsEmeralds(8, 12)
                .profession(FLETCHER)
                .journeyman()
                .maxUses(8)
                .build(context);

        // expert, enchants crossbows, sells a random tipped arrow
        // 2 TRADES
        tradeSetCount(FLETCHER, EXPERT, 2);

        trade(Items.CROSSBOW, "single_enchant")
                .enchantsItem(Items.CROSSBOW, false)
                .costsEmeralds(16, 32)
                .profession(FLETCHER)
                .expert()
                .maxUses(4)
                .build(context);

        trade(Items.TIPPED_ARROW)
                .gives(Items.TIPPED_ARROW, 16)
                .costsEmeralds(12, 24)
                .resultModifier(SetPotionContentsFunction.builder().build())
                .profession(FLETCHER)
                .expert()
                .maxUses(8)
                .build(context);

        // master, double/triple enchants bows and crossbows
        // 3 TRADES
        trade(Items.CROSSBOW, "double_enchant")
                .enchantsItem(Items.CROSSBOW, false, 2)
                .costsEmeralds(24, 48)
                .profession(FLETCHER)
                .master()
                .maxUses(4)
                .build(context);

        trade(Items.CROSSBOW, "triple_enchant")
                .enchantsItem(Items.CROSSBOW, true, 3)
                .costsEmeralds(32, 64)
                .profession(FLETCHER)
                .master()
                .maxUses(4)
                .build(context);

        trade(Items.BOW, "double_enchant")
                .enchantsItem(Items.BOW, false, 2)
                .costsEmeralds(24, 48)
                .profession(FLETCHER)
                .master()
                .maxUses(4)
                .build(context);

        trade(Items.BOW, "triple_enchant")
                .enchantsItem(Items.BOW, true, 3)
                .costsEmeralds(32, 64)
                .profession(FLETCHER)
                .master()
                .maxUses(4)
                .build(context);


        // LEATHERWORKER
        // novice, buys leather and rabbit hide
        // 2 TRADES
        tradeSetCount(LEATHERWORKER, NOVICE, 2);
        trade(Items.LEATHER, "buy")
                .givesEmeralds(2)
                .costs(Items.LEATHER, 16)
                .profession(LEATHERWORKER)
                .novice()
                .maxUses(16)
                .build(context);

        trade(Items.RABBIT_HIDE, "buy")
                .givesEmeralds(1)
                .costs(Items.RABBIT_HIDE, 12)
                .profession(LEATHERWORKER)
                .novice()
                .maxUses(16)
                .build(context);

        // apprentice, sells leather, rabbit hide, saddles, bundles and leather horse armor
        // 3 TRADES
        HolderSet<Item> bundles = holderSet(ItemTags.BUNDLES);
        trade(Items.LEATHER, "sell")
                .gives(Items.LEATHER, 8)
                .costsEmeralds(2)
                .profession(LEATHERWORKER)
                .apprentice()
                .maxUses(16)
                .build(context);

        trade(Items.RABBIT_HIDE, "sell")
                .gives(Items.RABBIT_HIDE, 4)
                .costsEmeralds(2)
                .profession(LEATHERWORKER)
                .apprentice()
                .maxUses(16)
                .build(context);

        trade(Items.SADDLE)
                .gives(Items.SADDLE)
                .costsEmeralds(8)
                .profession(LEATHERWORKER)
                .apprentice()
                .maxUses(8)
                .build(context);

        trade(Items.LEATHER_HORSE_ARMOR)
                .gives(Items.LEATHER_HORSE_ARMOR)
                .costsEmeralds(8)
                .profession(LEATHERWORKER)
                .apprentice()
                .maxUses(8)
                .build(context);

        trade("unenchanted_bundle")
                .givesOneOf(bundles)
                .costsEmeralds(4)
                .profession(LEATHERWORKER)
                .apprentice()
                .maxUses(12)
                .build(context);

        // journeyman, sells a random piece of enchanted leather armor, turtle scutes OR armadillo scutes
        // 2 TRADES
        tradeSetCount(LEATHERWORKER, JOURNEYMAN, 2);
        trade("enchanted_leather_armor")
                .givesOneOf(Items.LEATHER_HELMET, Items.LEATHER_CHESTPLATE, Items.LEATHER_LEGGINGS, Items.LEATHER_BOOTS)
                .enchantedItem(false, 1)
                .costsEmeralds(12, 24)
                .profession(LEATHERWORKER)
                .journeyman()
                .maxUses(4)
                .build(context);

        trade("scute")
                .givesOneOf(Items.TURTLE_SCUTE, Items.ARMADILLO_SCUTE)
                .givenCount(6)
                .costsEmeralds(12)
                .profession(LEATHERWORKER)
                .journeyman()
                .maxUses(12)
                .build(context);

        // expert, sells harnesses and capacity 1 enchanted bundles
        // 2 TRADES
        tradeSetCount(LEATHERWORKER, EXPERT, 2);

        trade("harness")
                .givesOneOf(holderSet(ItemTags.HARNESSES))
                .costsEmeralds(12)
                .profession(LEATHERWORKER)
                .expert()
                .maxUses(8)
                .build(context);

        trade("capacity_1_bundle")
                .givesOneOf(bundles)
                .enchantedItem(ModEnchantments.CAPACITY, 1)
                .costsEmeralds(16)
                .profession(LEATHERWORKER)
                .expert()
                .maxUses(8)
                .build(context);


        // master, sells capacity 2 and 3 enchanted bundles
        // 2 TRADES
        tradeSetCount(LEATHERWORKER, MASTER, 2);
        trade("capacity_2_bundle")
                .givesOneOf(bundles)
                .enchantedItem(ModEnchantments.CAPACITY, 2)
                .costsEmeralds(32)
                .profession(LEATHERWORKER)
                .master()
                .maxUses(8)
                .build(context);

        trade("capacity_3_bundle")
                .givesOneOf(bundles)
                .enchantedItem(ModEnchantments.CAPACITY, 3)
                .costsEmeralds(48)
                .profession(LEATHERWORKER)
                .master()
                .maxUses(4)
                .build(context);


        // LIBRARIAN

        // novice, buys books, ink sacs and paper
        // 3 TRADES
        trade(Items.BOOK, "buy")
                .costs(Items.BOOK)
                .givesEmeralds(2)
                .profession(LIBRARIAN)
                .novice()
                .maxUses(16)
                .build(context);

        trade(Items.INK_SAC)
                .costs(Items.INK_SAC, 8)
                .givesEmeralds(2)
                .profession(LIBRARIAN)
                .novice()
                .maxUses(16)
                .build(context);

        trade(Items.PAPER)
                .costs(Items.PAPER, 32)
                .givesEmeralds(1)
                .profession(LIBRARIAN)
                .novice()
                .maxUses(16)
                .build(context);


        // apprentice, sells books, bookshelves, chiseled bookshelves, and book-and-quills
        // 3 TRADES
        trade(Items.BOOK, "sell")
                .gives(Items.BOOK, 3)
                .costsEmeralds(8)
                .profession(LIBRARIAN)
                .apprentice()
                .maxUses(8)
                .build(context);

        trade(Items.BOOKSHELF)
                .gives(Items.BOOKSHELF)
                .costsEmeralds(9)
                .profession(LIBRARIAN)
                .apprentice()
                .maxUses(12)
                .build(context);

        trade(Items.CHISELED_BOOKSHELF)
                .gives(Items.CHISELED_BOOKSHELF, 4)
                .costsEmeralds(2)
                .profession(LIBRARIAN)
                .apprentice()
                .maxUses(12)
                .build(context);

        trade(Items.WRITABLE_BOOK)
                .gives(Items.WRITABLE_BOOK)
                .costsEmeralds(2)
                .profession(LIBRARIAN)
                .apprentice()
                .maxUses(8)
                .build(context);


        // journeyman,  enchants two books with low book power.
        // 2 TRADES
        tradeSetCount(LIBRARIAN, JOURNEYMAN, 2);
        trade("weak_enchanted_book_a")
                .enchantsBook(nonTreasure, 1D / 6, 1D / 4)
                .costsEmeralds(24, 32)
                .profession(LIBRARIAN)
                .journeyman()
                .singleUse()
                .build(context);

        trade("weak_enchanted_book_b")
                .enchantsBook(nonTreasure, 1D / 6, 1D / 4)
                .costsEmeralds(24, 32)
                .profession(LIBRARIAN)
                .journeyman()
                .singleUse()
                .build(context);
        // expert, enchants two books with normal book power.
        // 2 TRADES
        tradeSetCount(LIBRARIAN, EXPERT, 2);
        trade("regular_enchanted_book_a")
                .enchantsBook(nonTreasure, 1D / 4, 1D / 2)
                .costsEmeralds(32, 48)
                .profession(LIBRARIAN)
                .expert()
                .singleUse()
                .build(context);

        trade("regular_enchanted_book_b")
                .enchantsBook(nonTreasure, 1D / 4, 1D / 2)
                .costsEmeralds(32, 48)
                .profession(LIBRARIAN)
                .expert()
                .singleUse()
                .build(context);


        // master, enchants a single enchanted book with high book power, can contain treasure enchantments.
        // 1 TRADE
        tradeSetCount(LIBRARIAN, MASTER, 1);
        trade("strong_enchanted_book")
                .enchantsBook(anyEnchantment, 1D / 2, 1D)
                .costsEmeralds(48, 64)
                .profession(LIBRARIAN)
                .master()
                .singleUse()
                .build(context);


        // MASON
        // novice, buys bricks, stone and clay
        // 3 TRADES
        trade(Items.BRICK, "buy")
                .givesEmeralds(2)
                .costs(Items.BRICK, 16)
                .profession(MASON)
                .novice()
                .maxUses(16)
                .build(context);

        trade(Items.STONE, "buy")
                .givesEmeralds(1)
                .costs(Items.STONE, 32)
                .profession(MASON)
                .novice()
                .maxUses(16)
                .build(context);

        trade(Items.CLAY_BALL, "buy")
                .givesEmeralds(1)
                .costs(Items.CLAY_BALL, 16)
                .profession(MASON)
                .novice()
                .maxUses(16)
                .build(context);


        // apprentice, sells bricks, brick blocks, and buys special stone types (diorite/andesite/tuff/granite) in bulk
        // 3 TRADES
        Stream.of(Items.DIORITE, Items.ANDESITE, Items.GRANITE, Items.TUFF).forEach(item -> {
            trade(item, "buy")
                    .givesEmeralds(4)
                    .costs(item, 64)
                    .profession(MASON)
                    .apprentice()
                    .maxUses(16)
                    .build(context);
        });


        trade(Items.BRICK, "sell")
                .gives(Items.BRICK, 6)
                .costsEmeralds(1)
                .profession(MASON)
                .apprentice()
                .maxUses(12)
                .build(context);


        trade(Items.BRICKS)
                .gives(Items.BRICKS, 4)
                .costsEmeralds(6)
                .profession(MASON)
                .apprentice()
                .maxUses(12)
                .build(context);

        trade("tiles")
                .givesOneOf(Stream.concat(Stream.of(ModItems.TILE, ModItems.STONE_TILE, ModItems.DIORITE_TILE,
                        ModItems.TUFF_TILE, ModItems.ANDESITE_TILE, ModItems.GRANITE_TILE,
                        ModItems.DEEPSLATE_TILE, ModItems.QUARTZ_TILE, ModItems.BLACKSTONE_TILE,
                        ModItems.SANDSTONE_TILE, ModItems.RED_SANDSTONE_TILE, ModItems.TERRACOTTA_TILE,
                        ModItems.WHITE_TERRACOTTA_TILE, ModItems.LIGHT_GRAY_TERRACOTTA_TILE, ModItems.GRAY_TERRACOTTA_TILE,
                        ModItems.BLACK_TERRACOTTA_TILE, ModItems.BROWN_TERRACOTTA_TILE, ModItems.RED_TERRACOTTA_TILE,
                        ModItems.ORANGE_TERRACOTTA_TILE, ModItems.YELLOW_TERRACOTTA_TILE, ModItems.LIME_TERRACOTTA_TILE,
                        ModItems.GREEN_TERRACOTTA_TILE, ModItems.CYAN_TERRACOTTA_TILE, ModItems.LIGHT_BLUE_TERRACOTTA_TILE,
                        ModItems.BLUE_TERRACOTTA_TILE, ModItems.PURPLE_TERRACOTTA_TILE, ModItems.MAGENTA_TERRACOTTA_TILE,
                                ModItems.PINK_TERRACOTTA_TILE),
                        TileDefinition.ALL.stream().filter(TileDefinition::isSoldByMasons).map(TileDefinition::getItem)).toArray(ItemLike[]::new))
                .givenCount(16)
                .costsEmeralds(2)
                .profession(MASON)
                .apprentice()
                .maxUses(12)
                .build(context);

        // journeyman, sells a random terracotta and  a random stained terracotta
        // 2 TRADES
        tradeSetCount(MASON, JOURNEYMAN, 2);

        trade("terracotta")
                .givesOneOf(ItemTags.TERRACOTTA)
                .givenCount(8)
                .costsEmeralds(2)
                .profession(MASON)
                .journeyman()
                .maxUses(12)
                .build(context);

        trade("glazed_terracotta")
                .givesOneOf(Items.GLAZED_TERRACOTTA.pick(DyeColor.WHITE), Items.GLAZED_TERRACOTTA.pick(DyeColor.ORANGE),
                        Items.GLAZED_TERRACOTTA.pick(DyeColor.MAGENTA), Items.GLAZED_TERRACOTTA.pick(DyeColor.LIGHT_BLUE),
                        Items.GLAZED_TERRACOTTA.pick(DyeColor.YELLOW), Items.GLAZED_TERRACOTTA.pick(DyeColor.LIME),
                        Items.GLAZED_TERRACOTTA.pick(DyeColor.PINK), Items.GLAZED_TERRACOTTA.pick(DyeColor.GRAY),
                        Items.GLAZED_TERRACOTTA.pick(DyeColor.LIGHT_GRAY), Items.GLAZED_TERRACOTTA.pick(DyeColor.CYAN),
                        Items.GLAZED_TERRACOTTA.pick(DyeColor.PURPLE), Items.GLAZED_TERRACOTTA.pick(DyeColor.BLUE),
                        Items.GLAZED_TERRACOTTA.pick(DyeColor.BROWN), Items.GLAZED_TERRACOTTA.pick(DyeColor.GREEN),
                        Items.GLAZED_TERRACOTTA.pick(DyeColor.RED), Items.GLAZED_TERRACOTTA.pick(DyeColor.BLACK))
                .givenCount(6)
                .costsEmeralds(2)
                .profession(MASON)
                .journeyman()
                .maxUses(12)
                .build(context);

        trade("flagstones")
                .givesOneOf(ModBlocks.FLAGSTONE, ModBlocks.SANDSTONE_FLAGSTONE,
                        ModBlocks.RED_SANDSTONE_FLAGSTONE, ModBlocks.DEEPSLATE_FLAGSTONE,
                        ModBlocks.NETHERRACK_FLAGSTONE, ModBlocks.BLACKSTONE_FLAGSTONE)
                .givenCount(16)
                .costsEmeralds(2)
                .profession(MASON)
                .journeyman()
                .maxUses(12)
                .build(context);

        // expert, sells blocks of quartz, and blast bricks (items, not the block)
        // 2 TRADES
        tradeSetCount(MASON, EXPERT, 2);
        trade(Items.QUARTZ_BLOCK)
                .gives(Items.QUARTZ_BLOCK, 4)
                .costsEmeralds(4)
                .profession(MASON)
                .expert()
                .maxUses(12)
                .build(context);

        trade(ModItems.BLAST_BRICK)
                .gives(ModItems.BLAST_BRICK, 8)
                .costsEmeralds(4)
                .profession(MASON)
                .expert()
                .maxUses(12)
                .build(context);


        // master, sells either obsidian OR nether blast bricks, and a random concrete block
        // 2 TRADES
        tradeSetCount(MASON, MASTER, 2);

        trade("concrete")
                .givesOneOf(Items.CONCRETE.pick(DyeColor.WHITE), Items.CONCRETE.pick(DyeColor.ORANGE),
                        Items.CONCRETE.pick(DyeColor.MAGENTA), Items.CONCRETE.pick(DyeColor.LIGHT_BLUE),
                        Items.CONCRETE.pick(DyeColor.YELLOW), Items.CONCRETE.pick(DyeColor.LIME),
                        Items.CONCRETE.pick(DyeColor.PINK), Items.CONCRETE.pick(DyeColor.GRAY),
                        Items.CONCRETE.pick(DyeColor.LIGHT_GRAY), Items.CONCRETE.pick(DyeColor.CYAN),
                        Items.CONCRETE.pick(DyeColor.PURPLE), Items.CONCRETE.pick(DyeColor.BLUE),
                        Items.CONCRETE.pick(DyeColor.BROWN), Items.CONCRETE.pick(DyeColor.GREEN),
                        Items.CONCRETE.pick(DyeColor.RED), Items.CONCRETE.pick(DyeColor.BLACK))
                .givenCount(12)
                .costsEmeralds(3)
                .profession(MASON)
                .master()
                .maxUses(8)
                .build(context);

        trade("special_blast_bricks")
                .givesOneOf(ModBlocks.NETHER_BLAST_BRICKS, ModBlocks.OBSIDIAN_BLAST_BRICKS)
                .givenCount(2)
                .costsEmeralds(8)
                .profession(MASON)
                .master()
                .maxUses(16)
                .build(context);


        // SHEPHERD

        // novice, buys any natural wool (white/black/brown/gray) and any dye
        // 3 TRADES
        dyes.forEach(dye -> {
            trade(dye, "buy")
                    .givesEmeralds(2)
                    .costs(dye, 16)
                    .profession(SHEPHERD)
                    .novice()
                    .maxUses(16)
                    .build(context);
        });

        Set.of(Items.WOOL.pick(DyeColor.WHITE), Items.WOOL.pick(DyeColor.BLACK), Items.WOOL.pick(DyeColor.BROWN), Items.WOOL.pick(DyeColor.GRAY)).forEach(item -> {
            trade(item, "buy")
                    .givesEmeralds(1)
                    .costs(item, 24)
                    .profession(SHEPHERD)
                    .novice()
                    .maxUses(16)
                    .build(context);
        });

        // apprentice, sells enchanted shears, a random wool color, a random carpet color.
        // 3 TRADES
        trade(Items.SHEARS)
                .gives(Items.SHEARS)
                .enchantedItem(false, 1)
                .costsEmeralds(12)
                .profession(SHEPHERD)
                .apprentice()
                .maxUses(8)
                .build(context);

        trade("wool")
                .givesOneOf(ItemTags.WOOL)
                .givenCount(8)
                .costsEmeralds(4)
                .profession(SHEPHERD)
                .apprentice()
                .maxUses(12)
                .build(context);

        trade("carpet")
                .givesOneOf(ItemTags.WOOL_CARPETS)
                .givenCount(24)
                .costsEmeralds(6)
                .profession(SHEPHERD)
                .apprentice()
                .maxUses(12)
                .build(context);

        // journeyman, sells a random dye (more "boring" colors only), and a random bed color
        // 2 TRADES
        tradeSetCount(SHEPHERD, JOURNEYMAN, 2);

        List<Item> boringDyes = List.of(Items.DYE.pick(DyeColor.WHITE), Items.DYE.pick(DyeColor.GRAY), Items.DYE.pick(DyeColor.LIGHT_GRAY), Items.DYE.pick(DyeColor.BLACK), Items.DYE.pick(DyeColor.BROWN));
        trade("boring_dye")
                .givesOneOf(boringDyes.toArray(new Item[5]))
                .givenCount(6)
                .costsEmeralds(2)
                .profession(SHEPHERD)
                .journeyman()
                .maxUses(16)
                .build(context);
        boringDyes.forEach(dyes::remove);

        trade("bed")
                .givesOneOf(ItemTags.BEDS)
                .costsEmeralds(8, 12)
                .profession(SHEPHERD)
                .journeyman()
                .maxUses(8)
                .build(context);
        // expert, sells paintings, more dyes, and unpacks 1 wool into string for a price
        // 3 TRADES
        trade(Items.PAINTING)
                .gives(Items.PAINTING)
                .givenCount(6)
                .costsEmeralds(3)
                .profession(SHEPHERD)
                .expert()
                .maxUses(16)
                .build(context);

        trade("string_extraction_from_wool")
                .gives(Items.STRING, 4, 8)
                .costsEmeralds(1)
                .alsoCosts(Items.WOOL.pick(DyeColor.WHITE))
                .profession(SHEPHERD)
                .expert()
                .maxUses(16)
                .build(context);

        trade(ModBlocks.CANVAS)
                .gives(ModBlocks.CANVAS, 4)
                .costsEmeralds(3)
                .profession(SHEPHERD)
                .expert()
                .maxUses(16)
                .build(context);

        List<Item> coolDyes = List.of(Items.DYE.pick(DyeColor.RED), Items.DYE.pick(DyeColor.ORANGE), Items.DYE.pick(DyeColor.YELLOW), Items.DYE.pick(DyeColor.LIME), Items.DYE.pick(DyeColor.GREEN));
        trade("cool_dye")
                .givesOneOf(coolDyes.toArray(new Item[5]))
                .givenCount(6)
                .costsEmeralds(3)
                .profession(SHEPHERD)
                .expert()
                .maxUses(16)
                .build(context);
        coolDyes.forEach(dyes::remove);

        // master, sells a random banner color and a third random dye
        // 2 TRADES
        tradeSetCount(SHEPHERD, MASTER, 2);

        trade("banner")
                .givesOneOf(ItemTags.BANNERS)
                .costsEmeralds(8, 12)
                .profession(SHEPHERD)
                .master()
                .maxUses(12)
                .build(context);

        trade("amazing_dye")
                .givesOneOf(dyes.toArray(new Item[6]))
                .givenCount(6)
                .costsEmeralds(4)
                .profession(SHEPHERD)
                .master()
                .maxUses(12)
                .build(context);

        // TOOLSMITH

        // novice trades are the same as the other smith trades, buys materials

        // apprentice, sells wrenches and a random enchanted copper tool, excluding hoes
        // 2 TRADES
        tradeSetCount(TOOLSMITH, APPRENTICE, 2);
        trade(ModItems.WRENCH)
                .gives(ModItems.WRENCH)
                .costsEmeralds(4)
                .profession(TOOLSMITH)
                .apprentice()
                .maxUses(8)
                .build(context);

        trade("enchanted_copper_tool")
                .givesOneOf(Items.COPPER_AXE, Items.COPPER_PICKAXE, Items.COPPER_SHOVEL)
                .enchantedItem(false, 2)
                .costsEmeralds(8, 12)
                .profession(TOOLSMITH)
                .apprentice()
                .maxUses(4)
                .build(context);

        // journeyman, sells depth sensors, and enchants iron tools, excluding hoes
        // 2 TRADES
        tradeSetCount(TOOLSMITH, JOURNEYMAN, 2);

        trade(ModItems.DEPTH_SENSOR)
                .gives(ModItems.DEPTH_SENSOR)
                .costsEmeralds(8)
                .profession(TOOLSMITH)
                .journeyman()
                .maxUses(8)
                .build(context);

        Stream.of(Items.IRON_PICKAXE, Items.IRON_AXE, Items.IRON_SHOVEL).forEach(t -> {
            trade(t, "enchanted")
                    .enchantsItem(t, false)
                    .costsEmeralds(12, 16)
                    .profession(TOOLSMITH)
                    .journeyman()
                    .maxUses(4)
                    .build(context);
        });

        trade(ModItems.MAGNET)
                .gives(ModItems.MAGNET)
                .costsEmeralds(12)
                .profession(TOOLSMITH)
                .journeyman()
                .maxUses(4)
                .build(context);

        // expert, enchants either a diamond axe or a diamond shovel, two enchants
        // 1 TRADE
        tradeSetCount(TOOLSMITH, EXPERT, 1);

        Stream.of(Items.DIAMOND_AXE, Items.DIAMOND_SHOVEL).forEach(t -> {
            trade(t, "enchanted")
                    .enchantsItem(t, false, 2)
                    .costsEmeralds(24, 32)
                    .profession(TOOLSMITH)
                    .expert()
                    .maxUses(2)
                    .build(context);
        });

        // master, enchants a diamond pickaxe with 3 enchants, treasure allowed
        // 1 TRADE
        tradeSetCount(TOOLSMITH, MASTER, 1);
        trade(Items.DIAMOND_PICKAXE, "enchanted")
                .enchantsItem(Items.DIAMOND_PICKAXE, true, 3)
                .costsEmeralds(32, 64)
                .profession(TOOLSMITH)
                .master()
                .maxUses(2)
                .build(context);


        // WEAPONSMITH

        // novice buys materials via common trades

        // apprentice, sells enchanted shields and enchanted copper swords and spears
        // 2 TRADES
        tradeSetCount(WEAPONSMITH, APPRENTICE, 2);

        trade(Items.SHIELD)
                .givesEnchantedItem(Items.SHIELD, false)
                .costsEmeralds(8, 12)
                .apprentice()
                .profession(WEAPONSMITH)
                .maxUses(4)
                .build(context);

        trade("enchanted_copper_weapon")
                .givesOneOf(Items.COPPER_SWORD, Items.COPPER_SPEAR)
                .enchantedItem(false, 2)
                .costsEmeralds(12, 16)
                .apprentice()
                .profession(WEAPONSMITH)
                .maxUses(4)
                .build(context);


        // journeyman, enchants iron swords, axes and spears
        // 3 TRADES
        Stream.of(Items.IRON_SWORD, Items.IRON_AXE, Items.IRON_SPEAR).forEach(item -> {
            trade(item, "enchanted")
                    .enchantsItem(item, false, 2)
                    .costsEmeralds(16, 32)
                    .journeyman()
                    .profession(WEAPONSMITH)
                    .maxUses(4)
                    .build(context);
        });

        trade(ModBlocks.POWDER_KEG)
                .gives(ModBlocks.POWDER_KEG)
                .costsEmeralds(4)
                .profession(WEAPONSMITH)
                .journeyman()
                .maxUses(8)
                .build(context);

        // expert, enchants diamond spears, axes, swords
        // 3 TRADES
        Stream.of(Items.DIAMOND_SWORD, Items.DIAMOND_AXE, Items.DIAMOND_SPEAR).forEach(item -> {
            trade(item, "enchanted")
                    .enchantsItem(item, true, 3)
                    .costsEmeralds(32, 64)
                    .expert()
                    .profession(WEAPONSMITH)
                    .maxUses(4)
                    .build(context);
        });

        // master, enchants tridents and maces
        // 2 TRADES
        tradeSetCount(WEAPONSMITH, MASTER, 2);

        Stream.of(Items.TRIDENT, Items.MACE).forEach(item -> {
            trade(item, "enchanted")
                    .enchantsItem(item, true, 3)
                    .costsEmeralds(48, 64)
                    .master()
                    .profession(WEAPONSMITH)
                    .maxUses(4)
                    .build(context);
        });


    }

    private HolderSet<Item> holderSet(Set<Item> source, Predicate<Item> filter) {
        return HolderHelper.holderSet(source.stream().filter(filter).toArray(Item[]::new));
    }

    private VillagerTradeBuilder trade(String id) {
        return VillagerTradeBuilder.create(id, helper);
    }

    private VillagerTradeBuilder trade(ItemLike item) {
        return trade(getNamespaceLessItemName(item.asItem()));
    }

    private VillagerTradeBuilder trade(ItemLike item, String suffix) {
        return trade(getNamespaceLessItemName(item.asItem()) + "_" + suffix);
    }

    private <T> HolderSet<T> holderSet(TagKey<T> tag) {
        return helper.holderSet(tag);
    }

    private <T> Holder<T> holder(ResourceKey<T> key) {
        return helper.toHolder(key);
    }

    private <T> HolderHelper.HolderSetBuilder<T> setBuilder() {
        return helper.setBuilder();
    }

    private HolderSet<Enchantment> negate(HolderSet<Enchantment> set) {
        return helper.negate(set);
    }

    private <T> HolderSet<T> subtract(HolderSet<T> a, HolderSet<T> b, ResourceKey<Registry<T>> registry) {
        return helper.subtract(a, b, registry);
    }

    private HolderSet<Enchantment> subtract(HolderSet<Enchantment> a, HolderSet<Enchantment> b) {
        return helper.subtract(a, b);
    }

    private <T> HolderSet<T> mixedHolderSet(List<ResourceKey<T>> singletons, List<TagKey<T>> tags, List<HolderSet<T>> holderSets) {
        return helper.mixedHolderSet(singletons, tags, holderSets);
    }

    private <T> HolderSet<T> negate(HolderSet<T> set, ResourceKey<Registry<T>> registry) {
        return helper.negate(set, registry);
    }

    @SafeVarargs
    private <T> HolderSet<T> holderSet(ResourceKey<T>... keys) {
        return helper.holderSet(keys);
    }


}
