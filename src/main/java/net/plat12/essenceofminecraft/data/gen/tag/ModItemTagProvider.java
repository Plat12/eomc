package net.plat12.essenceofminecraft.data.gen.tag;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.references.BlockItemIds;
import net.minecraft.references.ItemIds;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ItemTagsProvider;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.item.ModItems;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

public class ModItemTagProvider extends ItemTagsProvider {
    public ModItemTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider);
    }

    private static Stream<ResourceKey<Item>> blockItemKeys(DeferredBlock<?>... blocks) {
        return Arrays.stream(blocks).map(b -> ResourceKey.create(Registries.ITEM, b.getId()));
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(ItemTags.MINING_ENCHANTABLE)
                .add(ModItems.ANCIENT_AXEHOE.key())
                .add(ModItems.ANCIENT_SHOVELHOE.key())
                .add(ModItems.ANCIENT_PICKAXEHOE.key())
                .add(ModItems.ANCIENT_AXEPICKAXE.key())
                .add(ModItems.ANCIENT_PICKAXESHOVEL.key())
                .add(ModItems.ANCIENT_SHOVELAXE.key())
                .add(ModItems.CROOK.key());

        tag(ItemTags.AXES)
                .add(ModItems.ANCIENT_AXEHOE.key(),
                        ModItems.ANCIENT_AXEPICKAXE.key(),
                        ModItems.ANCIENT_SHOVELAXE.key());

        tag(ItemTags.SHOVELS)
                .add(ModItems.ANCIENT_SHOVELHOE.key(),
                        ModItems.ANCIENT_PICKAXESHOVEL.key(),
                        ModItems.ANCIENT_SHOVELAXE.key());

        tag(ItemTags.HOES)
                .add(ModItems.ANCIENT_AXEHOE.key(),
                        ModItems.ANCIENT_SHOVELHOE.key(),
                        ModItems.ANCIENT_PICKAXEHOE.key());

        tag(ItemTags.PICKAXES)
                .add(ModItems.ANCIENT_PICKAXEHOE.key(),
                        ModItems.ANCIENT_AXEPICKAXE.key(),
                        ModItems.ANCIENT_PICKAXESHOVEL.key());

        tag(ItemTags.HEAD_ARMOR).add(ModItems.ANCIENT_HELMET.key());
        tag(ItemTags.CHEST_ARMOR).add(ModItems.ANCIENT_CHESTPLATE.key());
        tag(ItemTags.LEG_ARMOR).add(ModItems.ANCIENT_LEGGINGS.key());
        tag(ItemTags.FOOT_ARMOR).add(ModItems.ANCIENT_BOOTS.key());

        tag(ItemTags.DURABILITY_ENCHANTABLE)
                .add(ModItems.CROOK.key())
                .add(ModItems.GRAPPLING_CROSSBOW.key())
                .add(ModItems.WRENCH.key())
                .add(ModItems.CLIMBING_PICK.key());

        tag(Tags.Items.MUSIC_DISCS).add(ModItems.NIGHT_ESSENCE_MUSIC_DISC.key());

        tag(ItemTags.ARROWS).add(ModItems.FLETCHED_ARROW.key(), ModItems.ARROW_OF_PLENTY.key());
        tag(ModTags.Items.ANCIENT_FRAGMENTS).add(ModItems.ANCIENT_FRAGMENT_AXE.key(), ModItems.ANCIENT_FRAGMENT_PICKAXE.key(),
                ModItems.ANCIENT_FRAGMENT_HOE.key(), ModItems.ANCIENT_FRAGMENT_SHOVEL.key(),
                ModItems.ANCIENT_FRAGMENT_HANDLE.key(), ModItems.ANCIENT_FRAGMENT_ARMOR.key());

        tag(ModTags.Items.ENCHANTABLE_ARROW).addTag(ItemTags.BOW_ENCHANTABLE).addTag(ItemTags.CROSSBOW_ENCHANTABLE);
        tag(ModTags.Items.ENCHANTABLE_GRAPPLING).add(ModItems.GRAPPLING_CROSSBOW.key());
        tag(ModTags.Items.ENCHANTABLE_TOOLS_AND_WEAPONS).addTag(ItemTags.MINING_ENCHANTABLE).addTag(ItemTags.WEAPON_ENCHANTABLE);

        tag(ModTags.Items.SALTABLE_FOODS).add(ItemIds.COOKED_PORKCHOP, ItemIds.COOKED_BEEF, ItemIds.BEEF, ItemIds.DRIED_KELP, ItemIds.BEETROOT, ItemIds.POISONOUS_POTATO,
                ItemIds.BAKED_POTATO, BlockItemIds.POTATO_CROP.item(), BlockItemIds.CARROT_CROP.item(), ItemIds.GOLDEN_CARROT, ItemIds.COD, ItemIds.COOKED_COD,
                ItemIds.COOKED_RABBIT, ItemIds.RABBIT, ItemIds.COOKED_CHICKEN, ItemIds.CHICKEN, ItemIds.COOKED_MUTTON, ItemIds.MUTTON,
                ItemIds.PORKCHOP, ItemIds.SUSPICIOUS_STEW, ItemIds.BEETROOT_SOUP, ItemIds.MUSHROOM_STEW, ItemIds.RABBIT_STEW, ItemIds.BREAD,
                ItemIds.PUFFERFISH, ItemIds.TROPICAL_FISH, ItemIds.SALMON, ItemIds.COOKED_SALMON, ModItems.CHEESE_SLICE.key(), ModItems.HOGLIN_SHANK.key(),
                ModItems.COOKED_HOGLIN_SHANK.key(), ModItems.RAW_CHEVON.key(), ModItems.COOKED_CHEVON.key());

        tag(ModTags.Items.HAY_GOLEM_PLANTABLE).add(BlockItemIds.WHEAT_CROP.item(), BlockItemIds.MELON_CROP.item(), BlockItemIds.PUMPKIN_CROP.item(), BlockItemIds.BEETROOT_CROP.item(),
                BlockItemIds.TORCHFLOWER_CROP.item(), BlockItemIds.PITCHER_CROP.item(), BlockItemIds.COCOA_CROP.item(), BlockItemIds.CARROT_CROP.item(), BlockItemIds.POTATO_CROP.item(),
                BlockItemIds.NETHER_WART.item());


        tag(ModTags.Items.HAY_GOLEM_COLLECTABLE).addTags(ModTags.Items.HAY_GOLEM_PLANTABLE, ItemTags.DYES)
                .add(BlockItemIds.COCOA_CROP.item(), BlockItemIds.CARROT_CROP.item(), BlockItemIds.POTATO_CROP.item(), BlockItemIds.NETHER_WART.item(), ItemIds.WHEAT, BlockItemIds.MELON.item(), BlockItemIds.PUMPKIN.item(),
                        ItemIds.BEETROOT, BlockItemIds.TORCHFLOWER.item(), BlockItemIds.PITCHER_PLANT.item(), ItemIds.POISONOUS_POTATO, BlockItemIds.SWEET_BERRY_CROP.item(),
                        ModItems.WANDERBERRIES.key(), ModItems.TINCTORIA_BULB_RAINBOW.key(), BlockItemIds.GLOW_BERRY_CROP.item());

        tag(BlockItemTags.STAIRS.item()).addAll(blockItemKeys(ModBlocks.ANCIENT_BRICK_STAIRS, ModBlocks.SOULSTONE_BRICK_STAIRS, ModBlocks.BLAST_BRICK_STAIRS,
                ModBlocks.NETHER_BLAST_BRICK_STAIRS, ModBlocks.OBSIDIAN_BLAST_BRICK_STAIRS));
        tag(BlockItemTags.SLABS.item()).addAll(blockItemKeys(ModBlocks.ANCIENT_BRICK_SLAB, ModBlocks.SOULSTONE_BRICK_SLAB, ModBlocks.BLAST_BRICK_SLAB,
                ModBlocks.NETHER_BLAST_BRICK_SLAB, ModBlocks.OBSIDIAN_BLAST_BRICK_SLAB));
        tag(BlockItemTags.WALLS.item()).addAll(blockItemKeys(ModBlocks.ANCIENT_BRICK_WALL, ModBlocks.SOULSTONE_BRICK_WALL, ModBlocks.BLAST_BRICK_WALL,
                ModBlocks.NETHER_BLAST_BRICK_WALL, ModBlocks.OBSIDIAN_BLAST_BRICK_WALL));
        tag(BlockItemTags.DOORS.item()).addAll(blockItemKeys(ModBlocks.HAMMERBLEND_DOOR));
        tag(BlockItemTags.TRAPDOORS.item()).addAll(blockItemKeys(ModBlocks.HAMMERBLEND_TRAPDOOR));
        tag(BlockItemTags.LOGS.item()).addAll(blockItemKeys(ModBlocks.RIDDLED_LOG, ModBlocks.WAXED_RIDDLED_LOG));
        tag(BlockItemTags.PLANKS.item()).addAll(blockItemKeys(ModBlocks.RIDDLED_PLANKS, ModBlocks.WAXED_RIDDLED_PLANKS));
        tag(BlockItemTags.IRON_ORES.item()).addAll(blockItemKeys(ModBlocks.SMOKY_IRON_ORE));
        tag(BlockItemTags.ORES.item()).addAll(blockItemKeys(ModBlocks.VOID_GLASS_ORE));
        tag(Tags.BlockItems.GLASS_BLOCKS.item()).addAll(blockItemKeys(ModBlocks.VOID_GLASS_BLOCK, ModBlocks.TRANQUILGLASS));
        tag(Tags.BlockItems.STORAGE_BLOCKS.item()).addAll(blockItemKeys(ModBlocks.SMOKY_IRON_BLOCK, ModBlocks.SALT_BLOCK, ModBlocks.CHEESE,
                ModBlocks.COMPACTED_LEAF_LITTER));
        tag(Tags.BlockItems.STONES.item()).addAll(blockItemKeys(ModBlocks.SOULSTONE));

        tag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY).addAll(blockItemKeys(ModBlocks.BLAST_BRICKS, ModBlocks.NETHER_BLAST_BRICKS, ModBlocks.OBSIDIAN_BLAST_BRICKS,
                ModBlocks.ANCIENT_BRICKS, ModBlocks.CHISELED_ANCIENT_BRICKS, ModBlocks.SOULSTONE,
                ModBlocks.SOULSTONE_BRICKS, ModBlocks.CHISELED_SOULSTONE_BRICKS, ModBlocks.VOID_GLASS_ORE,
                ModBlocks.VOID_GLASS_BLOCK, ModBlocks.TRANQUILGLASS, ModBlocks.RUNESTONE,
                ModBlocks.BLAST_CRUCIBLE, ModBlocks.REDSTONE_DIMMER, ModBlocks.END_RESCUER));
        tag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_FLAT).addAll(blockItemKeys(ModBlocks.SMOKY_IRON_BLOCK, ModBlocks.RAW_HAMMERBLEND, ModBlocks.HAMMERBLEND,
                ModBlocks.COPPER_CELL, ModBlocks.COPPER_EVALUATOR, ModBlocks.COPPER_RANDOMIZER,
                ModBlocks.ACCUMULATOR, ModBlocks.BROKEN_ACCUMULATOR, ModBlocks.SHATTERPLATE,
                ModBlocks.BLAST_CORE, ModBlocks.FILTER));
        tag(ItemTags.SULFUR_CUBE_ARCHETYPE_FAST_FLAT).addAll(blockItemKeys(ModBlocks.CHEESE));
        tag(ItemTags.SULFUR_CUBE_ARCHETYPE_REGULAR).addAll(blockItemKeys(ModBlocks.TERMITE_MOUND, ModBlocks.SALT_BLOCK));
        tag(ItemTags.SULFUR_CUBE_ARCHETYPE_HIGH_RESISTANCE).addAll(blockItemKeys(ModBlocks.SOUL_POWDER));
        tag(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_SLIDING).addAll(blockItemKeys(ModBlocks.SNAIL_SHELL, ModBlocks.SNAULT));
        tag(ItemTags.SULFUR_CUBE_ARCHETYPE_EXPLOSIVE).addAll(blockItemKeys(ModBlocks.POWDER_KEG));

        tag(ItemTags.MEAT).add(ModItems.HOGLIN_SHANK.key(), ModItems.RAW_CHEVON.key(), ModItems.COOKED_HOGLIN_SHANK.key(),
                ModItems.COOKED_CHEVON.key(), ModItems.ZOGLIN_SHANK.key());
        tag(ItemTags.PIGLIN_FOOD).add(ModItems.HOGLIN_SHANK.key(), ModItems.COOKED_HOGLIN_SHANK.key());
        tag(ItemTags.FOX_FOOD).add(ModItems.WANDERBERRIES.key(), ModItems.GRAPES.key());
        tag(Tags.Items.FOODS).add(ModItems.CHEESE_SLICE.key());
        tag(Tags.Items.FOODS_RAW_MEAT).add(ModItems.HOGLIN_SHANK.key(), ModItems.RAW_CHEVON.key());
        tag(Tags.Items.FOODS_COOKED_MEAT).add(ModItems.COOKED_HOGLIN_SHANK.key(), ModItems.COOKED_CHEVON.key());
        tag(Tags.Items.FOODS_FOOD_POISONING).add(ModItems.ZOGLIN_SHANK.key());
        tag(Tags.Items.FOODS_BERRY).add(ModItems.WANDERBERRIES.key());
        tag(Tags.Items.FOODS_FRUIT).add(ModItems.GRAPES.key());
        tag(Tags.Items.CROPS).add(ModItems.GRAPES.key());

        List<DeferredItem<Item>> bottledDrinks = List.of(
                ModItems.RED_WINE_BOTTLE,
                ModItems.BURGUNDY_WINE_BOTTLE,
                ModItems.BERYL_WINE_BOTTLE,
                ModItems.GLOWING_WINE_BOTTLE,
                ModItems.CIDER_BOTTLE,
                ModItems.WANDERING_WINE_BOTTLE,
                ModItems.GLIMMERING_CIDER_BOTTLE,
                ModItems.ENCHANTED_GLIMMERING_CIDER_BOTTLE,
                ModItems.MEAD_BOTTLE
        );
        bottledDrinks.forEach(d -> tag(Tags.Items.DRINKS).add(d.key()));
        bottledDrinks.forEach(d -> tag(Tags.Items.DRINK_CONTAINING_BOTTLE).add(d.key()));

        List<DeferredItem<?>> seeds = List.of(
                ModItems.WANDERVINE_SEEDS,
                ModItems.TINCTORIA_SEED_RED,
                ModItems.TINCTORIA_SEED_ORANGE,
                ModItems.TINCTORIA_SEED_YELLOW,
                ModItems.TINCTORIA_SEED_LIME,
                ModItems.TINCTORIA_SEED_GREEN,
                ModItems.TINCTORIA_SEED_CYAN,
                ModItems.TINCTORIA_SEED_BLUE,
                ModItems.TINCTORIA_SEED_PURPLE,
                ModItems.TINCTORIA_SEED_PINK,
                ModItems.TINCTORIA_SEED_BROWN,
                ModItems.TINCTORIA_SEED_BLACK,
                ModItems.TINCTORIA_SEED_LIGHT_BLUE,
                ModItems.TINCTORIA_SEED_LIGHT_GRAY,
                ModItems.TINCTORIA_SEED_GRAY,
                ModItems.TINCTORIA_SEED_MAGENTA,
                ModItems.TINCTORIA_SEED_WHITE,
                ModItems.TINCTORIA_SEED_RAINBOW
        );
        seeds.forEach(s -> tag(Tags.Items.SEEDS).add(ResourceKey.create(Registries.ITEM, s.getId())));
        seeds.forEach(s -> tag(ItemTags.CHICKEN_FOOD).add(ResourceKey.create(Registries.ITEM, s.getId())));
        seeds.forEach(s -> tag(ItemTags.PARROT_FOOD).add(ResourceKey.create(Registries.ITEM, s.getId())));

        tag(ItemTags.TRIM_MATERIALS).add(ModItems.VOID_GLASS_SHARD.key(), ModItems.MYSTIC_ESSENCE.key(), ModItems.RAISER_CORTEX.key(),
                ModItems.SMOKY_IRON_NUGGET.key(), ModItems.SNAIL_SHELL_SHARD.key());
        tag(Tags.Items.NUGGETS).add(ModItems.SMOKY_IRON_NUGGET.key());
        tag(ItemTags.METAL_NUGGETS).add(ModItems.SMOKY_IRON_NUGGET.key());
        tag(Tags.Items.BRICKS).add(ModItems.BLAST_BRICK.key(), ModItems.ANCIENT_BRICK.key());
        tag(Tags.Items.DUSTS).add(ModItems.SOUL_POWDER_DUST.key(), ModItems.SAWDUST.key(), ModItems.POWDERED_SHULKER_SHELL.key())
                .addAll(blockItemKeys(ModBlocks.SALT_DUST));
        tag(Tags.Items.CLUMPS).add(ModItems.SOUL_POWDER_CLUMP.key());

        tag(Tags.Items.TOOLS).add(ModItems.CROOK.key(), ModItems.CLIMBING_PICK.key(), ModItems.GRAPPLING_CROSSBOW.key(),
                ModItems.MAGNET.key(), ModItems.SHAPER.key());
        tag(Tags.Items.TOOLS_WRENCH).add(ModItems.WRENCH.key());
        tag(Tags.Items.MINING_TOOL_TOOLS).add(ModItems.ANCIENT_PICKAXEHOE.key(), ModItems.ANCIENT_AXEPICKAXE.key(), ModItems.ANCIENT_PICKAXESHOVEL.key());
        tag(ItemTags.CLUSTER_MAX_HARVESTABLES).add(ModItems.ANCIENT_PICKAXEHOE.key(), ModItems.ANCIENT_AXEPICKAXE.key(), ModItems.ANCIENT_PICKAXESHOVEL.key());
        tag(Tags.Items.MELEE_WEAPON_TOOLS).add(ModItems.ANCIENT_AXEHOE.key(), ModItems.ANCIENT_AXEPICKAXE.key(), ModItems.ANCIENT_SHOVELAXE.key());

        for (DyeColor color : DyeColor.values()) {
            tag(Tags.BlockItems.DYED_COLORS.pick(color).item()).add(ModItems.CONCRETE_TILES.pick(color).key());
        }
        tag(Tags.BlockItems.DYED_WHITE.item()).add(ModItems.WHITE_TERRACOTTA_TILE.key());
        tag(Tags.BlockItems.DYED_LIGHT_GRAY.item()).add(ModItems.LIGHT_GRAY_TERRACOTTA_TILE.key());
        tag(Tags.BlockItems.DYED_GRAY.item()).add(ModItems.GRAY_TERRACOTTA_TILE.key());
        tag(Tags.BlockItems.DYED_BLACK.item()).add(ModItems.BLACK_TERRACOTTA_TILE.key());
        tag(Tags.BlockItems.DYED_BROWN.item()).add(ModItems.BROWN_TERRACOTTA_TILE.key());
        tag(Tags.BlockItems.DYED_RED.item()).add(ModItems.RED_TERRACOTTA_TILE.key());
        tag(Tags.BlockItems.DYED_ORANGE.item()).add(ModItems.ORANGE_TERRACOTTA_TILE.key());
        tag(Tags.BlockItems.DYED_YELLOW.item()).add(ModItems.YELLOW_TERRACOTTA_TILE.key());
        tag(Tags.BlockItems.DYED_LIME.item()).add(ModItems.LIME_TERRACOTTA_TILE.key());
        tag(Tags.BlockItems.DYED_GREEN.item()).add(ModItems.GREEN_TERRACOTTA_TILE.key());
        tag(Tags.BlockItems.DYED_CYAN.item()).add(ModItems.CYAN_TERRACOTTA_TILE.key());
        tag(Tags.BlockItems.DYED_LIGHT_BLUE.item()).add(ModItems.LIGHT_BLUE_TERRACOTTA_TILE.key());
        tag(Tags.BlockItems.DYED_BLUE.item()).add(ModItems.BLUE_TERRACOTTA_TILE.key());
        tag(Tags.BlockItems.DYED_PURPLE.item()).add(ModItems.PURPLE_TERRACOTTA_TILE.key());
        tag(Tags.BlockItems.DYED_MAGENTA.item()).add(ModItems.MAGENTA_TERRACOTTA_TILE.key());
        tag(Tags.BlockItems.DYED_PINK.item()).add(ModItems.PINK_TERRACOTTA_TILE.key());
    }
}
