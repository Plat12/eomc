package net.plat12.essenceofminecraft.data.gen.tag;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagAppender;
import net.minecraft.references.BlockItemId;
import net.minecraft.references.BlockItemIds;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.plat12.essenceofminecraft.block.ModBlocks;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ModBlockTagProvider extends BlockTagsProvider {

    public ModBlockTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        List<DeferredBlock<?>> pickaxeBlocks = List.of(

                ModBlocks.BLAST_BRICKS,
                ModBlocks.NETHER_BLAST_BRICKS,
                ModBlocks.OBSIDIAN_BLAST_BRICKS,
                ModBlocks.RAW_HAMMERBLEND,
                ModBlocks.HAMMERBLEND,
                ModBlocks.HAMMERBLEND_DOOR,
                ModBlocks.HAMMERBLEND_TRAPDOOR,
                ModBlocks.ANCIENT_BRICKS,
                ModBlocks.CHISELED_ANCIENT_BRICKS,
                ModBlocks.ANCIENT_BRICK_STAIRS,
                ModBlocks.ANCIENT_BRICK_SLAB,
                ModBlocks.ANCIENT_BRICK_WALL,
                ModBlocks.ACCUMULATOR,
                ModBlocks.BROKEN_ACCUMULATOR,
                ModBlocks.SHATTERPLATE,
                ModBlocks.COPPER_CELL,
                ModBlocks.COPPER_EVALUATOR,
                ModBlocks.SMOKY_IRON_ORE,
                ModBlocks.SMOKY_IRON_BLOCK,
                ModBlocks.SNIFFER_FRESCO,
                ModBlocks.WARDEN_FRESCO,
                ModBlocks.CREAKING_FRESCO,
                ModBlocks.PORTAL_FRESCO,
                ModBlocks.SOULSTONE,
                ModBlocks.SOULSTONE_BRICKS,
                ModBlocks.CHISELED_SOULSTONE_BRICKS,
                ModBlocks.SOULSTONE_BRICK_STAIRS,
                ModBlocks.SOULSTONE_BRICK_SLAB,
                ModBlocks.SOULSTONE_BRICK_WALL,
                ModBlocks.FIREFLY_JAR,
                ModBlocks.COPPER_RANDOMIZER,
                ModBlocks.FLAGSTONE,
                ModBlocks.DEEPSLATE_FLAGSTONE,
                ModBlocks.SANDSTONE_FLAGSTONE,
                ModBlocks.RED_SANDSTONE_FLAGSTONE,
                ModBlocks.BLACKSTONE_FLAGSTONE,
                ModBlocks.NETHERRACK_FLAGSTONE,
                ModBlocks.SNAULT,
                ModBlocks.COPPER_RELAY,
                ModBlocks.BLAST_CORE,
                ModBlocks.BLAST_CRUCIBLE,
                ModBlocks.BLAST_BRICK_STAIRS,
                ModBlocks.BLAST_BRICK_SLAB,
                ModBlocks.BLAST_BRICK_WALL,
                ModBlocks.NETHER_BLAST_BRICK_STAIRS,
                ModBlocks.NETHER_BLAST_BRICK_SLAB,
                ModBlocks.NETHER_BLAST_BRICK_WALL,
                ModBlocks.OBSIDIAN_BLAST_BRICK_STAIRS,
                ModBlocks.OBSIDIAN_BLAST_BRICK_SLAB,
                ModBlocks.OBSIDIAN_BLAST_BRICK_WALL,
                ModBlocks.SIFTER, ModBlocks.REDSTONE_DIMMER,
                ModBlocks.END_RESCUER,
                ModBlocks.VOID_GLASS_BLOCK,
                ModBlocks.VOID_GLASS_ORE,
                ModBlocks.NATURAL_ANCIENT_DEBRIS,
                ModBlocks.TRANQUILGLASS,
                ModBlocks.FILTER,
                ModBlocks.SNAIL_SHELL,
                ModBlocks.EMPTY_FIREFLY_JAR,
                ModBlocks.RUNESTONE,
                ModBlocks.LUMINARY
        );

        TagAppender<Block> pickaxeTag = tag(BlockTags.MINEABLE_WITH_PICKAXE).replace(false);
        for (DeferredBlock<?> block : pickaxeBlocks) {
            pickaxeTag.add(block.key());
        }

        tag(BlockTags.MINEABLE_WITH_SHOVEL).replace(false)
                .add(ModBlocks.SOUL_POWDER.key())
                .add(ModBlocks.SAWDUST.key())
                .add(ModBlocks.TERMITE_MOUND.key())
                .add(ModBlocks.SALT_BLOCK.key())
                .add(ModBlocks.SALT_DUST.key());

        tag(BlockTags.MINEABLE_WITH_HOE).replace(false)
                .add(ModBlocks.COMPACTED_LEAF_LITTER.key());

        tag(BlockTags.SOUL_FIRE_BASE_BLOCKS).replace(false)
                .add(ModBlocks.SOULSTONE.key())
                .add(ModBlocks.SOUL_POWDER.key());

        List<DeferredBlock<?>> axeBlocks = List.of(
                ModBlocks.OAK_FLOORBOARDS,
                ModBlocks.SPRUCE_FLOORBOARDS,
                ModBlocks.BIRCH_FLOORBOARDS,
                ModBlocks.JUNGLE_FLOORBOARDS,
                ModBlocks.ACACIA_FLOORBOARDS,
                ModBlocks.CRIMSON_FLOORBOARDS,
                ModBlocks.WARPED_FLOORBOARDS,
                ModBlocks.BAMBOO_FLOORBOARDS,
                ModBlocks.DARK_OAK_FLOORBOARDS,
                ModBlocks.MANGROVE_FLOORBOARDS,
                ModBlocks.PALE_OAK_FLOORBOARDS,
                ModBlocks.CHERRY_FLOORBOARDS,
                ModBlocks.POPLAR_FLOORBOARDS,
                ModBlocks.CRIMSON_SHELF_FUNGUS,
                ModBlocks.WARPED_SHELF_FUNGUS,
                ModBlocks.RIDDLED_LOG,
                ModBlocks.RIDDLED_PLANKS,
                ModBlocks.WAXED_RIDDLED_LOG,
                ModBlocks.WAXED_RIDDLED_PLANKS,
                ModBlocks.POWDER_KEG, ModBlocks.RECORDING_JUKEBOX,
                ModBlocks.CASK,
                ModBlocks.WANDERVINE,
                ModBlocks.GRAPEVINE
        );

        TagAppender<Block> axeTag = tag(BlockTags.MINEABLE_WITH_AXE).replace(false);
        for (DeferredBlock<?> block : axeBlocks) {
            axeTag.add(block.key());
        }

        List<DeferredBlock<?>> diamondToolBlocks = List.of(
                ModBlocks.VOID_GLASS_ORE
        );

        TagAppender<Block> diamondTag = tag(BlockTags.NEEDS_DIAMOND_TOOL).replace(false);
        for (DeferredBlock<?> block : diamondToolBlocks) {
            diamondTag.add(block.key());
        }


        tag(BlockTags.REPLACEABLE).replace(false)
                .add(ModBlocks.CHALK_MARKING.key());

        tag(BlockTags.NEEDS_STONE_TOOL).replace(false)
                .add(ModBlocks.SMOKY_IRON_ORE.key());

        tag(BlockTags.HOGLIN_REPELLENTS).replace(false)
                .add(ModBlocks.WARPED_SHELF_FUNGUS.key());

        tag(BlockTags.CAULDRONS).replace(false)
                .add(ModBlocks.SALTY_CAULDRON.key())
                .add(ModBlocks.CHEESE_CAULDRON.key());

        tag(BlockTags.WALLS).replace(false)
                .add(ModBlocks.ANCIENT_BRICK_WALL.key())
                .add(ModBlocks.SOULSTONE_BRICK_WALL.key())
                .add(ModBlocks.BLAST_BRICK_WALL.key())
                .add(ModBlocks.NETHER_BLAST_BRICK_WALL.key())
                .add(ModBlocks.OBSIDIAN_BLAST_BRICK_WALL.key());


        tag(BlockTags.SLABS).replace(false)
                .add(ModBlocks.ANCIENT_BRICK_SLAB.key())
                .add(ModBlocks.SOULSTONE_BRICK_SLAB.key())
                .add(ModBlocks.BLAST_BRICK_SLAB.key())
                .add(ModBlocks.NETHER_BLAST_BRICK_SLAB.key())
                .add(ModBlocks.OBSIDIAN_BLAST_BRICK_SLAB.key());

        tag(BlockTags.STAIRS).replace(false)
                .add(ModBlocks.ANCIENT_BRICK_STAIRS.key())
                .add(ModBlocks.SOULSTONE_BRICK_STAIRS.key())
                .add(ModBlocks.BLAST_BRICK_STAIRS.key())
                .add(ModBlocks.NETHER_BLAST_BRICK_STAIRS.key())
                .add(ModBlocks.OBSIDIAN_BLAST_BRICK_STAIRS.key());

        List<DeferredBlock<?>> motionBlockingBlocks = List.of(
                ModBlocks.BLAST_BRICKS,
                ModBlocks.NETHER_BLAST_BRICKS,
                ModBlocks.OBSIDIAN_BLAST_BRICKS,
                ModBlocks.RAW_HAMMERBLEND,
                ModBlocks.HAMMERBLEND,
                ModBlocks.ANCIENT_BRICKS,
                ModBlocks.CHISELED_ANCIENT_BRICKS,
                ModBlocks.SOULSTONE,
                ModBlocks.SOULSTONE_BRICKS,
                ModBlocks.CHISELED_SOULSTONE_BRICKS,
                ModBlocks.SOUL_POWDER,
                ModBlocks.SMOKY_IRON_BLOCK,
                ModBlocks.NATURAL_ANCIENT_DEBRIS,
                ModBlocks.VOID_GLASS_BLOCK,
                ModBlocks.TRANQUILGLASS,
                ModBlocks.SALT_BLOCK,
                ModBlocks.SNAIL_SHELL,
                ModBlocks.TERMITE_MOUND,
                ModBlocks.CHEESE,
                ModBlocks.COMPACTED_LEAF_LITTER,
                ModBlocks.RUNESTONE,
                ModBlocks.ACCUMULATOR,
                ModBlocks.BROKEN_ACCUMULATOR,
                ModBlocks.SHATTERPLATE,
                ModBlocks.COPPER_CELL,
                ModBlocks.COPPER_EVALUATOR,
                ModBlocks.COPPER_RANDOMIZER,
                ModBlocks.REDSTONE_DIMMER,
                ModBlocks.END_RESCUER,
                ModBlocks.BLAST_CORE,
                ModBlocks.BLAST_CRUCIBLE,
                ModBlocks.FILTER,
                ModBlocks.SIFTER,
                ModBlocks.SNAULT,
                ModBlocks.CASK,
                ModBlocks.POWDER_KEG,
                ModBlocks.RECORDING_JUKEBOX,
                ModBlocks.FIREFLY_JAR,
                ModBlocks.EMPTY_FIREFLY_JAR,
                ModBlocks.CANVAS,
                ModBlocks.SNIFFER_FRESCO,
                ModBlocks.WARDEN_FRESCO,
                ModBlocks.CREAKING_FRESCO,
                ModBlocks.PORTAL_FRESCO,
                ModBlocks.FLAGSTONE,
                ModBlocks.SANDSTONE_FLAGSTONE,
                ModBlocks.RED_SANDSTONE_FLAGSTONE,
                ModBlocks.DEEPSLATE_FLAGSTONE,
                ModBlocks.NETHERRACK_FLAGSTONE,
                ModBlocks.BLACKSTONE_FLAGSTONE
        );

        TagAppender<Block> motionTag = tag(BlockTags.BLOCKS_MOTION_NO_LEAVES).replace(false);
        for (DeferredBlock<?> block : motionBlockingBlocks) {
            motionTag.add(block.key());
        }

        List<DeferredBlock<?>> cropBlocks = List.of(
                ModBlocks.TINCTORIA_PLANT_RED,
                ModBlocks.TINCTORIA_PLANT_ORANGE,
                ModBlocks.TINCTORIA_PLANT_YELLOW,
                ModBlocks.TINCTORIA_PLANT_LIME,
                ModBlocks.TINCTORIA_PLANT_GREEN,
                ModBlocks.TINCTORIA_PLANT_CYAN,
                ModBlocks.TINCTORIA_PLANT_BLUE,
                ModBlocks.TINCTORIA_PLANT_PURPLE,
                ModBlocks.TINCTORIA_PLANT_PINK,
                ModBlocks.TINCTORIA_PLANT_BROWN,
                ModBlocks.TINCTORIA_PLANT_BLACK,
                ModBlocks.TINCTORIA_PLANT_LIGHT_BLUE,
                ModBlocks.TINCTORIA_PLANT_LIGHT_GRAY,
                ModBlocks.TINCTORIA_PLANT_GRAY,
                ModBlocks.TINCTORIA_PLANT_MAGENTA,
                ModBlocks.TINCTORIA_PLANT_WHITE,
                ModBlocks.TINCTORIA_PLANT_RAINBOW
        );

        TagAppender<Block> cropTag = tag(BlockTags.CROPS).replace(false);
        for (DeferredBlock<?> block : cropBlocks) {
            cropTag.add(block.key());
        }

        List<DeferredBlock<?>> floorboards = List.of(
                ModBlocks.OAK_FLOORBOARDS,
                ModBlocks.SPRUCE_FLOORBOARDS,
                ModBlocks.BIRCH_FLOORBOARDS,
                ModBlocks.JUNGLE_FLOORBOARDS,
                ModBlocks.ACACIA_FLOORBOARDS,
                ModBlocks.DARK_OAK_FLOORBOARDS,
                ModBlocks.CRIMSON_FLOORBOARDS,
                ModBlocks.WARPED_FLOORBOARDS,
                ModBlocks.BAMBOO_FLOORBOARDS,
                ModBlocks.MANGROVE_FLOORBOARDS,
                ModBlocks.PALE_OAK_FLOORBOARDS,
                ModBlocks.CHERRY_FLOORBOARDS,
                ModBlocks.POPLAR_FLOORBOARDS
        );

        TagAppender<Block> insideStepSoundTag = tag(BlockTags.INSIDE_STEP_SOUND_BLOCKS).replace(false)
                .add(ModBlocks.WANDERVINE.key());
        for (DeferredBlock<?> block : floorboards) {
            insideStepSoundTag.add(block.key());
        }

        TagAppender<Block> washedAwayTag = tag(BlockTags.WASHED_AWAY_BY_FLUIDS).replace(false)
                .add(ModBlocks.GRAPEVINE.key())
                .add(ModBlocks.CRIMSON_SHELF_FUNGUS.key())
                .add(ModBlocks.WARPED_SHELF_FUNGUS.key())
                .add(ModBlocks.CHALK_MARKING.key())
                .add(ModBlocks.SALT_DUST.key())
                .add(ModBlocks.COPPER_ROUTER.key())
                .add(ModBlocks.COPPER_MODULATOR.key())
                .add(ModBlocks.COPPER_RELAY.key());
        for (DeferredBlock<?> block : cropBlocks) {
            washedAwayTag.add(block.key());
        }

        tag(BlockTags.COMBINATION_STEP_SOUND_BLOCKS).replace(false)
                .add(ModBlocks.SAWDUST.key());

        tag(BlockTags.DOORS).replace(false)
                .add(ModBlocks.HAMMERBLEND_DOOR.key());

        tag(BlockTags.TRAPDOORS).replace(false)
                .add(ModBlocks.HAMMERBLEND_TRAPDOOR.key());

        tag(BlockTags.LOGS).replace(false)
                .add(ModBlocks.RIDDLED_LOG.key())
                .add(ModBlocks.WAXED_RIDDLED_LOG.key());

        tag(BlockTags.PLANKS).replace(false)
                .add(ModBlocks.RIDDLED_PLANKS.key())
                .add(ModBlocks.WAXED_RIDDLED_PLANKS.key());

        tag(BlockTags.IRON_ORES).replace(false)
                .add(ModBlocks.SMOKY_IRON_ORE.key());

        tag(BlockTags.ORES).replace(false)
                .add(ModBlocks.VOID_GLASS_ORE.key());

        tag(BlockTags.SOUL_SPEED_BLOCKS).replace(false)
                .add(ModBlocks.SOUL_POWDER.key())
                .add(ModBlocks.SOULSTONE.key());

        tag(BlockTags.IMPERMEABLE).replace(false)
                .add(ModBlocks.VOID_GLASS_BLOCK.key())
                .add(ModBlocks.TRANQUILGLASS.key());

        tag(BlockTags.DRAGON_IMMUNE).replace(false)
                .add(ModBlocks.OBSIDIAN_BLAST_BRICKS.key())
                .add(ModBlocks.OBSIDIAN_BLAST_BRICK_STAIRS.key())
                .add(ModBlocks.OBSIDIAN_BLAST_BRICK_SLAB.key())
                .add(ModBlocks.OBSIDIAN_BLAST_BRICK_WALL.key())
                .add(ModBlocks.VOID_GLASS_ORE.key());

        tag(BlockTags.REPLACEABLE_BY_TREES).replace(false)
                .add(ModBlocks.WANDERVINE.key())
                .add(ModBlocks.CRIMSON_SHELF_FUNGUS.key())
                .add(ModBlocks.WARPED_SHELF_FUNGUS.key());

        tag(BlockTags.SWORD_EFFICIENT).replace(false)
                .add(ModBlocks.WANDERVINE.key())
                .add(ModBlocks.GRAPEVINE.key());

        tag(BlockTags.SHEARS_MINOR_BREAKING_SPEED).replace(false)
                .add(ModBlocks.WANDERVINE.key());

        tag(Tags.BlockItems.ORES_NETHERITE_SCRAP.block()).replace(false)
                .add(ModBlocks.NATURAL_ANCIENT_DEBRIS.key());

        tag(Tags.BlockItems.GLASS_BLOCKS.block()).replace(false)
                .add(ModBlocks.VOID_GLASS_BLOCK.key())
                .add(ModBlocks.TRANQUILGLASS.key());

        tag(Tags.BlockItems.STORAGE_BLOCKS.block()).replace(false)
                .add(ModBlocks.SMOKY_IRON_BLOCK.key())
                .add(ModBlocks.SALT_BLOCK.key())
                .add(ModBlocks.CHEESE.key())
                .add(ModBlocks.COMPACTED_LEAF_LITTER.key());

        tag(Tags.BlockItems.STONES.block()).replace(false)
                .add(ModBlocks.SOULSTONE.key());

        tag(BlockTags.INCORRECT_FOR_GOLD_TOOL).replace(true)
                .addTag(BlockTags.NEEDS_DIAMOND_TOOL)
                .addTag(BlockTags.NEEDS_IRON_TOOL);

        tag(ModTags.Blocks.FLAGSTONES).add(ModBlocks.FLAGSTONE.key(), ModBlocks.SANDSTONE_FLAGSTONE.key(),
                ModBlocks.RED_SANDSTONE_FLAGSTONE.key(), ModBlocks.BLACKSTONE_FLAGSTONE.key(),
                ModBlocks.NETHERRACK_FLAGSTONE.key(), ModBlocks.DEEPSLATE_FLAGSTONE.key());

        tag(ModTags.Blocks.GRATES).addAll(BlockItemIds.COPPER_GRATE.map(BlockItemId::block).asList());

        tag(ModTags.Blocks.SALTY_BLOCKS).add(ModBlocks.SALT_BLOCK.key(), ModBlocks.SALT_DUST.key());

        tag(ModTags.Blocks.SALT_MELTABLES).add(BlockItemIds.SNOW.block(), BlockItemIds.SNOW_BLOCK.block(), BlockItemIds.POWDER_SNOW.block(), BlockItemIds.ICE.block());

        tag(ModTags.Blocks.AFFECTED_BY_CROP_GROWTH_MULTIPLIER)
                .addTag(BlockTags.CROPS)
                .add(BlockItemIds.COCOA_CROP.block(), BlockItemIds.NETHER_WART.block(), BlockItemIds.SWEET_BERRY_CROP.block(),
                        ModBlocks.GRAPEVINE.key(), ModBlocks.WANDERVINE.key());

        tag(ModTags.Blocks.SOUL_SAND_VALLEY_ORE_REPLACEABLES)
                .addTag(BlockTags.BASE_STONE_NETHER)
                .addTag(BlockTags.NYLIUM)
                .addTag(BlockTags.WART_BLOCKS)
                .add(BlockItemIds.SOUL_SAND.block(), BlockItemIds.SOUL_SOIL.block());

        tag(ModTags.Blocks.PARTIALLY_ALLOWED_BLAST_FURNACE_WALL_BLOCKS).add(
                ModBlocks.BLAST_BRICK_STAIRS.key(), ModBlocks.BLAST_BRICK_SLAB.key(), ModBlocks.BLAST_BRICK_WALL.key(),
                ModBlocks.NETHER_BLAST_BRICK_STAIRS.key(), ModBlocks.NETHER_BLAST_BRICK_SLAB.key(), ModBlocks.NETHER_BLAST_BRICK_WALL.key(),
                ModBlocks.OBSIDIAN_BLAST_BRICK_STAIRS.key(), ModBlocks.OBSIDIAN_BLAST_BRICK_SLAB.key(), ModBlocks.OBSIDIAN_BLAST_BRICK_WALL.key(),
                BlockItemIds.TINTED_GLASS.block(), BlockItemIds.HOPPER.block(), BlockItemIds.IRON_DOOR.block(), BlockItemIds.IRON_TRAPDOOR.block(), BlockItemIds.IRON_BARS.block(),
                ModBlocks.HAMMERBLEND_DOOR.key(), ModBlocks.HAMMERBLEND_TRAPDOOR.key());


    }
}
