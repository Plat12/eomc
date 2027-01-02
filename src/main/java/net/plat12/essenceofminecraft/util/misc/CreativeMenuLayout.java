package net.plat12.essenceofminecraft.util.misc;


import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.*;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.block.tile.TileDefinition;
import net.plat12.essenceofminecraft.item.ModItems;

import java.util.*;
import java.util.stream.Collectors;

public class CreativeMenuLayout {

    private static final Set<Item> EXCLUDED_ITEMS = new HashSet<>();

    private static final Map<ResourceKey<CreativeModeTab>, List<Map.Entry<Item, List<Item>>>> CHAINS = new LinkedHashMap<>();
    private static final Set<Item> CHAINED_ITEMS = new HashSet<>();

    static {
        exclude(ModItems.REVENANT_SCRAP, ModItems.FLETCHED_ARROW, ModItems.PAINT, ModItems.LOST_BUNDLE,
                ModItems.GRAPPLING_CROSSBOW);

        add(CreativeModeTabs.BUILDING_BLOCKS, Items.BRICK_WALL, ModItems.TILE);
        add(CreativeModeTabs.BUILDING_BLOCKS, Items.POLISHED_ANDESITE_SLAB, ModItems.ANDESITE_TILE);
        add(CreativeModeTabs.BUILDING_BLOCKS, Items.POLISHED_BLACKSTONE_BRICK_WALL, ModItems.BLACKSTONE_TILE);
        add(CreativeModeTabs.BUILDING_BLOCKS, Items.DEEPSLATE_TILE_WALL, ModItems.DEEPSLATE_TILE);
        add(CreativeModeTabs.BUILDING_BLOCKS, Items.POLISHED_DIORITE_SLAB, ModItems.DIORITE_TILE);
        add(CreativeModeTabs.BUILDING_BLOCKS, Items.POLISHED_GRANITE_SLAB, ModItems.GRANITE_TILE);
        add(CreativeModeTabs.BUILDING_BLOCKS, Items.SMOOTH_QUARTZ_SLAB, ModItems.QUARTZ_TILE);
        add(CreativeModeTabs.BUILDING_BLOCKS, Items.CUT_RED_SANDSTONE_SLAB, ModItems.RED_SANDSTONE_TILE);
        add(CreativeModeTabs.BUILDING_BLOCKS, Blocks.CUT_SANDSTONE_SLAB.asItem(), ModItems.SANDSTONE_TILE);
        add(CreativeModeTabs.BUILDING_BLOCKS, Blocks.SMOOTH_STONE_SLAB.asItem(), ModItems.STONE_TILE);
        add(CreativeModeTabs.BUILDING_BLOCKS, Blocks.CHISELED_TUFF_BRICKS.asItem(), ModItems.TUFF_TILE);

        add(CreativeModeTabs.BUILDING_BLOCKS, Items.OAK_PLANKS, ModBlocks.OAK_FLOORBOARDS);
        add(CreativeModeTabs.BUILDING_BLOCKS, Items.SPRUCE_PLANKS, ModBlocks.SPRUCE_FLOORBOARDS);
        add(CreativeModeTabs.BUILDING_BLOCKS, Items.BIRCH_PLANKS, ModBlocks.BIRCH_FLOORBOARDS);
        add(CreativeModeTabs.BUILDING_BLOCKS, Items.JUNGLE_PLANKS, ModBlocks.JUNGLE_FLOORBOARDS);
        add(CreativeModeTabs.BUILDING_BLOCKS, Items.ACACIA_PLANKS, ModBlocks.ACACIA_FLOORBOARDS);
        add(CreativeModeTabs.BUILDING_BLOCKS, Items.DARK_OAK_PLANKS, ModBlocks.DARK_OAK_FLOORBOARDS);
        add(CreativeModeTabs.BUILDING_BLOCKS, Items.MANGROVE_PLANKS, ModBlocks.MANGROVE_FLOORBOARDS);
        add(CreativeModeTabs.BUILDING_BLOCKS, Items.CHERRY_PLANKS, ModBlocks.CHERRY_FLOORBOARDS);
        add(CreativeModeTabs.BUILDING_BLOCKS, Items.PALE_OAK_PLANKS, ModBlocks.PALE_OAK_FLOORBOARDS);
        add(CreativeModeTabs.BUILDING_BLOCKS, Items.POPLAR_PLANKS, ModBlocks.POPLAR_FLOORBOARDS);
        add(CreativeModeTabs.BUILDING_BLOCKS, Items.BAMBOO_MOSAIC, ModBlocks.BAMBOO_FLOORBOARDS);
        add(CreativeModeTabs.BUILDING_BLOCKS, Items.CRIMSON_PLANKS, ModBlocks.CRIMSON_FLOORBOARDS);
        add(CreativeModeTabs.BUILDING_BLOCKS, Items.WARPED_PLANKS, ModBlocks.WARPED_FLOORBOARDS);

        add(CreativeModeTabs.BUILDING_BLOCKS, Items.WARPED_BUTTON, ModBlocks.RIDDLED_LOG, ModBlocks.RIDDLED_PLANKS,
                ModBlocks.WAXED_RIDDLED_LOG, ModBlocks.WAXED_RIDDLED_PLANKS);
        add(CreativeModeTabs.BUILDING_BLOCKS, Items.COBBLESTONE_WALL, ModBlocks.FLAGSTONE);
        add(CreativeModeTabs.BUILDING_BLOCKS, Items.COBBLED_DEEPSLATE_WALL, ModBlocks.DEEPSLATE_FLAGSTONE);
        add(CreativeModeTabs.BUILDING_BLOCKS, Items.SANDSTONE_WALL, ModBlocks.SANDSTONE_FLAGSTONE);
        add(CreativeModeTabs.BUILDING_BLOCKS, Items.RED_SANDSTONE_WALL, ModBlocks.RED_SANDSTONE_FLAGSTONE);
        add(CreativeModeTabs.BUILDING_BLOCKS, Items.NETHERRACK, ModBlocks.NETHERRACK_FLAGSTONE);
        add(CreativeModeTabs.BUILDING_BLOCKS, Items.BLACKSTONE_WALL, ModBlocks.BLACKSTONE_FLAGSTONE);
        add(CreativeModeTabs.BUILDING_BLOCKS, Items.MUD_BRICK_WALL, ModBlocks.ANCIENT_BRICKS,
                ModBlocks.ANCIENT_BRICK_STAIRS, ModBlocks.ANCIENT_BRICK_SLAB, ModBlocks.ANCIENT_BRICK_WALL,
                ModBlocks.CHISELED_ANCIENT_BRICKS);
        add(CreativeModeTabs.BUILDING_BLOCKS, Items.RED_NETHER_BRICK_WALL, ModBlocks.BLAST_BRICKS,
                ModBlocks.BLAST_BRICK_STAIRS, ModBlocks.BLAST_BRICK_SLAB, ModBlocks.BLAST_BRICK_WALL,
                ModBlocks.NETHER_BLAST_BRICKS, ModBlocks.NETHER_BLAST_BRICK_STAIRS,
                ModBlocks.NETHER_BLAST_BRICK_SLAB, ModBlocks.NETHER_BLAST_BRICK_WALL,
                ModBlocks.OBSIDIAN_BLAST_BRICKS, ModBlocks.OBSIDIAN_BLAST_BRICK_STAIRS,
                ModBlocks.OBSIDIAN_BLAST_BRICK_SLAB, ModBlocks.OBSIDIAN_BLAST_BRICK_WALL);
        add(CreativeModeTabs.BUILDING_BLOCKS, Items.POLISHED_BASALT, ModBlocks.SOULSTONE,
                ModBlocks.SOULSTONE_BRICKS, ModBlocks.SOULSTONE_BRICK_STAIRS, ModBlocks.SOULSTONE_BRICK_SLAB,
                ModBlocks.SOULSTONE_BRICK_WALL, ModBlocks.CHISELED_SOULSTONE_BRICKS);
        add(CreativeModeTabs.BUILDING_BLOCKS, Items.IRON_CHAIN, ModBlocks.SMOKY_IRON_BLOCK,
                ModBlocks.RAW_HAMMERBLEND, ModBlocks.HAMMERBLEND, ModBlocks.HAMMERBLEND_DOOR,
                ModBlocks.HAMMERBLEND_TRAPDOOR);


        add(CreativeModeTabs.COLORED_BLOCKS, Blocks.DYED_TERRACOTTA.pick(DyeColor.PINK).asItem(),
                ModItems.TERRACOTTA_TILE, ModItems.WHITE_TERRACOTTA_TILE, ModItems.LIGHT_GRAY_TERRACOTTA_TILE,
                ModItems.GRAY_TERRACOTTA_TILE, ModItems.BLACK_TERRACOTTA_TILE, ModItems.BROWN_TERRACOTTA_TILE,
                ModItems.RED_TERRACOTTA_TILE, ModItems.ORANGE_TERRACOTTA_TILE, ModItems.YELLOW_TERRACOTTA_TILE,
                ModItems.LIME_TERRACOTTA_TILE, ModItems.GREEN_TERRACOTTA_TILE, ModItems.CYAN_TERRACOTTA_TILE,
                ModItems.LIGHT_BLUE_TERRACOTTA_TILE, ModItems.BLUE_TERRACOTTA_TILE, ModItems.PURPLE_TERRACOTTA_TILE,
                ModItems.MAGENTA_TERRACOTTA_TILE, ModItems.PINK_TERRACOTTA_TILE
        );
        add(CreativeModeTabs.COLORED_BLOCKS, Items.TINTED_GLASS, ModBlocks.TRANQUILGLASS,
                ModBlocks.VOID_GLASS_BLOCK);


        add(CreativeModeTabs.INGREDIENTS, Items.BRICK, ModItems.ANCIENT_BRICK);
        add(CreativeModeTabs.INGREDIENTS, Items.NETHER_BRICK, ModItems.BLAST_BRICK);
        add(CreativeModeTabs.INGREDIENTS, Items.SNORT_POTTERY_SHERD, ModItems.ANCIENT_FRAGMENT_PICKAXE,
                ModItems.ANCIENT_FRAGMENT_AXE, ModItems.ANCIENT_FRAGMENT_SHOVEL, ModItems.ANCIENT_FRAGMENT_HOE,
                ModItems.ANCIENT_FRAGMENT_ARMOR, ModItems.ANCIENT_FRAGMENT_HANDLE);
        add(CreativeModeTabs.INGREDIENTS, Items.IRON_NUGGET, ModItems.SMOKY_IRON_NUGGET);
        add(CreativeModeTabs.INGREDIENTS, Items.GLOWSTONE_DUST, ModItems.SOUL_POWDER_DUST, ModItems.SOUL_POWDER_CLUMP, ModItems.COPPER_TUBE);
        add(CreativeModeTabs.INGREDIENTS, Items.SHULKER_SHELL, ModItems.POWDERED_SHULKER_SHELL);
        add(CreativeModeTabs.INGREDIENTS, Items.AMETHYST_SHARD, ModItems.MYSTIC_ESSENCE);
        add(CreativeModeTabs.INGREDIENTS, Items.STICK, ModItems.SAWDUST);

        add(CreativeModeTabs.INGREDIENTS, Items.GOLD_NUGGET, ModItems.ORE_NODULE);

        add(CreativeModeTabs.INGREDIENTS, Items.SPIDER_EYE, ModItems.RAISER_CORTEX);
        add(CreativeModeTabs.INGREDIENTS, Items.SUGAR, ModItems.FOUR_LEAF_CLOVER);
        add(CreativeModeTabs.INGREDIENTS, Items.POPPED_CHORUS_FRUIT, ModItems.VOID_GLASS_SHARD);
        add(CreativeModeTabs.INGREDIENTS, Items.ARMADILLO_SCUTE, ModItems.SNAIL_SHELL_SHARD);
        add(CreativeModeTabs.INGREDIENTS, Items.GUNPOWDER, ModBlocks.SALT_DUST);


        add(CreativeModeTabs.INGREDIENTS, Items.DYE.pick(DyeColor.PINK), ModItems.TINCTORIA_BULB_RAINBOW);


        add(CreativeModeTabs.INGREDIENTS, Items.GUSTER_BANNER_PATTERN, ModItems.GLYPH_SHERD_BLANK,
                ModItems.GLYPH_SHERD_A, ModItems.GLYPH_SHERD_B, ModItems.GLYPH_SHERD_C, ModItems.GLYPH_SHERD_D,
                ModItems.GLYPH_SHERD_E, ModItems.GLYPH_SHERD_F, ModItems.GLYPH_SHERD_G, ModItems.GLYPH_SHERD_H,
                ModItems.GLYPH_SHERD_I, ModItems.GLYPH_SHERD_J, ModItems.GLYPH_SHERD_K, ModItems.GLYPH_SHERD_L,
                ModItems.GLYPH_SHERD_M, ModItems.GLYPH_SHERD_N, ModItems.GLYPH_SHERD_O, ModItems.GLYPH_SHERD_P,
                ModItems.GLYPH_SHERD_Q, ModItems.GLYPH_SHERD_R, ModItems.GLYPH_SHERD_S, ModItems.GLYPH_SHERD_T,
                ModItems.GLYPH_SHERD_U, ModItems.GLYPH_SHERD_V, ModItems.GLYPH_SHERD_W, ModItems.GLYPH_SHERD_X,
                ModItems.GLYPH_SHERD_Y, ModItems.GLYPH_SHERD_Z
        );


        add(CreativeModeTabs.TOOLS_AND_UTILITIES, Items.NETHERITE_HOE, ModItems.ANCIENT_AXEPICKAXE,
                ModItems.ANCIENT_PICKAXESHOVEL, ModItems.ANCIENT_PICKAXEHOE, ModItems.ANCIENT_SHOVELAXE,
                ModItems.ANCIENT_AXEHOE, ModItems.ANCIENT_SHOVELHOE, ModItems.CLIMBING_PICK);

        add(CreativeModeTabs.TOOLS_AND_UTILITIES, Items.COMPASS, ModItems.DEPTH_SENSOR);

        add(CreativeModeTabs.TOOLS_AND_UTILITIES, Items.FLINT_AND_STEEL, ModItems.CHALK, ModItems.GLOWCHALK);

        add(CreativeModeTabs.TOOLS_AND_UTILITIES, Items.FIRE_CHARGE, ModItems.SULFUR_BALL, ModItems.BOUNCING_BALL);

        add(CreativeModeTabs.TOOLS_AND_UTILITIES, Items.FISHING_ROD, ModItems.CROOK, ModItems.WRENCH, ModItems.SHAPER, ModItems.MAGNET);

        add(CreativeModeTabs.TOOLS_AND_UTILITIES, Items.RECOVERY_COMPASS, ModItems.ECHO_BELL);
        add(CreativeModeTabs.TOOLS_AND_UTILITIES, Items.TNT_MINECART, ModItems.COPPER_HORN, ModItems.COPPER_TRUMPET);

        add(CreativeModeTabs.TOOLS_AND_UTILITIES, Items.MUSIC_DISC_FLURRY, ModItems.NIGHT_ESSENCE_MUSIC_DISC, ModItems.ENGRAVABLE_DISC);

        add(CreativeModeTabs.NATURAL_BLOCKS, Items.PITCHER_POD, ModItems.WANDERVINE_SEEDS, ModItems.TINCTORIA_SEED_UNPRIMED,
                ModItems.TINCTORIA_SEED_WHITE, ModItems.TINCTORIA_SEED_LIGHT_GRAY, ModItems.TINCTORIA_SEED_GRAY,
                ModItems.TINCTORIA_SEED_BLACK, ModItems.TINCTORIA_SEED_BROWN, ModItems.TINCTORIA_SEED_RED,
                ModItems.TINCTORIA_SEED_ORANGE, ModItems.TINCTORIA_SEED_YELLOW, ModItems.TINCTORIA_SEED_LIME,
                ModItems.TINCTORIA_SEED_GREEN, ModItems.TINCTORIA_SEED_CYAN, ModItems.TINCTORIA_SEED_LIGHT_BLUE,
                ModItems.TINCTORIA_SEED_BLUE, ModItems.TINCTORIA_SEED_PURPLE, ModItems.TINCTORIA_SEED_MAGENTA,
                ModItems.TINCTORIA_SEED_PINK, ModItems.TINCTORIA_SEED_RAINBOW);


        add(CreativeModeTabs.NATURAL_BLOCKS, Items.CRIMSON_FUNGUS, ModItems.CRIMSON_SHELF_FUNGUS);
        add(CreativeModeTabs.NATURAL_BLOCKS, Items.WARPED_FUNGUS, ModItems.WARPED_SHELF_FUNGUS);
        add(CreativeModeTabs.NATURAL_BLOCKS, Items.BEETROOT_SEEDS, ModBlocks.GRAPEVINE);

        add(CreativeModeTabs.NATURAL_BLOCKS, Items.CALCITE, ModBlocks.SALT_BLOCK);
        add(CreativeModeTabs.NATURAL_BLOCKS, Items.SOUL_SOIL, ModBlocks.SOUL_POWDER);
        add(CreativeModeTabs.NATURAL_BLOCKS, Items.BONE_BLOCK, ModBlocks.SNAIL_SHELL);
        add(CreativeModeTabs.NATURAL_BLOCKS, Items.END_STONE, ModBlocks.VOID_GLASS_ORE);
        add(CreativeModeTabs.NATURAL_BLOCKS, Items.DEEPSLATE_IRON_ORE, ModBlocks.SMOKY_IRON_ORE);
        add(CreativeModeTabs.NATURAL_BLOCKS, Items.LEAF_LITTER, ModBlocks.COMPACTED_LEAF_LITTER);
        add(CreativeModeTabs.NATURAL_BLOCKS, Items.BEE_NEST, ModBlocks.TERMITE_MOUND);


        add(CreativeModeTabs.FOOD_AND_DRINKS, Items.GLOW_BERRIES, ModItems.WANDERBERRIES);


        add(CreativeModeTabs.FOOD_AND_DRINKS, Items.COOKED_PORKCHOP, ModItems.HOGLIN_SHANK, ModItems.COOKED_HOGLIN_SHANK);
        add(CreativeModeTabs.FOOD_AND_DRINKS, Items.ROTTEN_FLESH, ModItems.ZOGLIN_SHANK);
        add(CreativeModeTabs.FOOD_AND_DRINKS, Items.COOKED_MUTTON, ModItems.RAW_CHEVON, ModItems.COOKED_CHEVON);


        add(CreativeModeTabs.FOOD_AND_DRINKS, Items.MILK_BUCKET, ModBlocks.CHEESE, ModItems.CHEESE_SLICE);
        add(CreativeModeTabs.FOOD_AND_DRINKS, Items.SWEET_BERRIES, ModItems.GRAPES);
        add(CreativeModeTabs.FOOD_AND_DRINKS, Items.HONEY_BOTTLE, ModItems.RED_WINE_BOTTLE, ModItems.BURGUNDY_WINE_BOTTLE,
                ModItems.BERYL_WINE_BOTTLE, ModItems.MEAD_BOTTLE, ModItems.GLOWING_WINE_BOTTLE, ModItems.CIDER_BOTTLE,
                ModItems.WANDERING_WINE_BOTTLE, ModItems.GLIMMERING_CIDER_BOTTLE, ModItems.ENCHANTED_GLIMMERING_CIDER_BOTTLE);


        add(CreativeModeTabs.COMBAT, Items.ARROW, ModItems.ZAPPED_SPIKE, ModItems.ARROW_OF_PLENTY);
        add(CreativeModeTabs.COMBAT, Items.TOTEM_OF_UNDYING, ModItems.LICH_SKULL);
        add(CreativeModeTabs.COMBAT, Items.CHAINMAIL_BOOTS, ModItems.ANCIENT_HELMET, ModItems.ANCIENT_CHESTPLATE,
                ModItems.ANCIENT_LEGGINGS, ModItems.ANCIENT_BOOTS);


        add(CreativeModeTabs.FUNCTIONAL_BLOCKS, Items.DECORATED_POT, ModItems.SNIFFER_FRESCO_PIECE_0,
                ModItems.SNIFFER_FRESCO_PIECE_1, ModItems.SNIFFER_FRESCO_PIECE_2, ModItems.SNIFFER_FRESCO_PIECE_3,
                ModItems.SNIFFER_FRESCO_PIECE_4, ModItems.SNIFFER_FRESCO_PIECE_5, ModItems.SNIFFER_FRESCO_PIECE_6,
                ModItems.SNIFFER_FRESCO_PIECE_7, ModItems.PORTAL_FRESCO_PIECE_0, ModItems.PORTAL_FRESCO_PIECE_1,
                ModItems.PORTAL_FRESCO_PIECE_2, ModItems.PORTAL_FRESCO_PIECE_3, ModItems.PORTAL_FRESCO_PIECE_4,
                ModItems.PORTAL_FRESCO_PIECE_5, ModItems.PORTAL_FRESCO_PIECE_6, ModItems.PORTAL_FRESCO_PIECE_7,
                ModItems.PORTAL_FRESCO_PIECE_8, ModItems.WARDEN_FRESCO_PIECE_0, ModItems.WARDEN_FRESCO_PIECE_1,
                ModItems.WARDEN_FRESCO_PIECE_2, ModItems.WARDEN_FRESCO_PIECE_3, ModItems.WARDEN_FRESCO_PIECE_4,
                ModItems.WARDEN_FRESCO_PIECE_5, ModItems.WARDEN_FRESCO_PIECE_6, ModItems.WARDEN_FRESCO_PIECE_7,
                ModItems.WARDEN_FRESCO_PIECE_8, ModItems.WARDEN_FRESCO_PIECE_9, ModItems.WARDEN_FRESCO_PIECE_10,
                ModItems.WARDEN_FRESCO_PIECE_11, ModItems.CREAKING_FRESCO_PIECE_0, ModItems.CREAKING_FRESCO_PIECE_1,
                ModItems.CREAKING_FRESCO_PIECE_2, ModItems.CREAKING_FRESCO_PIECE_3, ModItems.CREAKING_FRESCO_PIECE_4,
                ModItems.CREAKING_FRESCO_PIECE_5, ModItems.CREAKING_FRESCO_PIECE_6, ModItems.CREAKING_FRESCO_PIECE_7,
                ModItems.CREAKING_FRESCO_PIECE_8, ModItems.CREAKING_FRESCO_PIECE_9, ModItems.CREAKING_FRESCO_PIECE_10,
                ModItems.CREAKING_FRESCO_PIECE_11, ModItems.CREAKING_FRESCO_PIECE_12, ModItems.CREAKING_FRESCO_PIECE_13,
                ModItems.CREAKING_FRESCO_PIECE_14, ModItems.CREAKING_FRESCO_PIECE_15
        );


        add(CreativeModeTabs.FUNCTIONAL_BLOCKS, Items.GLOW_LICHEN, ModBlocks.EMPTY_FIREFLY_JAR, ModItems.FIREFLY_JAR,
                ModItems.FIREFLY_JAR_LUSH, ModItems.FIREFLY_JAR_PALE, ModItems.FIREFLY_JAR_SCULK,
                ModItems.FIREFLY_JAR_MUSHROOM, ModItems.FIREFLY_JAR_CRIMSON, ModItems.FIREFLY_JAR_WARPED, ModItems.FIREFLY_JAR_SOUL,
                ModItems.FIREFLY_JAR_END
        );

        add(CreativeModeTabs.FUNCTIONAL_BLOCKS, Items.BLAST_FURNACE, ModBlocks.BLAST_CORE,
                ModBlocks.BLAST_CRUCIBLE);
        add(CreativeModeTabs.FUNCTIONAL_BLOCKS, Items.COMPOSTER, ModBlocks.SIFTER);
        add(CreativeModeTabs.FUNCTIONAL_BLOCKS, Items.BREWING_STAND, ModBlocks.CASK);
        add(CreativeModeTabs.FUNCTIONAL_BLOCKS, Items.LODESTONE, ModBlocks.RUNESTONE, ModBlocks.END_RESCUER,
                ModBlocks.LUMINARY);
        add(CreativeModeTabs.FUNCTIONAL_BLOCKS, Items.SCAFFOLDING, ModBlocks.FRAMING);
        add(CreativeModeTabs.FUNCTIONAL_BLOCKS, Items.GLOW_ITEM_FRAME, ModBlocks.CANVAS);
        add(CreativeModeTabs.FUNCTIONAL_BLOCKS, Items.ENDER_CHEST, ModBlocks.SNAULT);


        add(CreativeModeTabs.REDSTONE_BLOCKS, Items.COMPARATOR, ModBlocks.REDSTONE_DIMMER, ModBlocks.COPPER_CELL,
                ModBlocks.COPPER_RELAY, ModBlocks.COPPER_ROUTER, ModBlocks.COPPER_EVALUATOR,
                ModBlocks.COPPER_MODULATOR, ModBlocks.COPPER_RANDOMIZER, ModBlocks.ACCUMULATOR,
                ModBlocks.BROKEN_ACCUMULATOR);
        add(CreativeModeTabs.REDSTONE_BLOCKS, Items.STICKY_PISTON, ModBlocks.SHATTERPLATE);
        add(CreativeModeTabs.REDSTONE_BLOCKS, Items.HOPPER, ModBlocks.FILTER);
        add(CreativeModeTabs.REDSTONE_BLOCKS, Items.TNT, ModBlocks.POWDER_KEG);


        add(CreativeModeTabs.SPAWN_EGGS, Items.BEE_SPAWN_EGG, ModItems.FIREFLY_SPAWN_EGG);

        add(CreativeModeTabs.SPAWN_EGGS, Items.ZOMBIE_SPAWN_EGG, ModItems.RAISER_SPAWN_EGG);


        TileDefinition.ALL.stream()
                .collect(Collectors.groupingBy(t -> Map.entry(t.getCreativeTab(), t.getCreativeAnchor()), LinkedHashMap::new, Collectors.toList()))
                .forEach((k, v) -> add(k.getKey(), k.getValue(), v.stream().map(TileDefinition::getItem).toArray(ItemLike[]::new)));
    }

    public static void apply(BuildCreativeModeTabContentsEvent event) {
        ResourceKey<CreativeModeTab> eventTab = event.getTabKey();
        List<Map.Entry<Item, List<Item>>> chains = CHAINS.get(eventTab);
        if (chains != null) {
            for (Map.Entry<Item, List<Item>> entry : chains) {
                Item previous = entry.getKey();
                for (Item item : entry.getValue()) {
                    event.insertAfter(new ItemStack(previous), new ItemStack(item), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
                    previous = item;
                }
            }
        }
        if (!(eventTab == CreativeModeTabs.BUILDING_BLOCKS || eventTab == CreativeModeTabs.INGREDIENTS)) return;
        ModItems.ITEMS.getEntries().stream()
                .map(i -> i.get().asItem())
                .filter(i -> !EXCLUDED_ITEMS.contains(i) && !CHAINED_ITEMS.contains(i)
                        && getTab(i) == eventTab)
                .sorted(Comparator.comparing(Item::getDescriptionId))
                .forEach(event::accept);
    }

    public static void add(ResourceKey<CreativeModeTab> tab, Item anchor, ItemLike... itemsToAdd) {
        List<Item> items = Arrays.stream(itemsToAdd).map(ItemLike::asItem).toList();
        CHAINS.computeIfAbsent(tab, _ -> new ArrayList<>()).add(Map.entry(anchor, items));
        CHAINED_ITEMS.addAll(items);
    }


    public static void exclude(ItemLike... items) {
        for (ItemLike item : items) {
            EXCLUDED_ITEMS.add(item.asItem());
        }
    }

    private static ResourceKey<CreativeModeTab> getTab(Item item) {
        return item instanceof BlockItem ? CreativeModeTabs.BUILDING_BLOCKS : CreativeModeTabs.INGREDIENTS;
    }
}
