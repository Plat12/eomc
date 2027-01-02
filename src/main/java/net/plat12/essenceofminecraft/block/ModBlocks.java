package net.plat12.essenceofminecraft.block;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.block.blocks.*;
import net.plat12.essenceofminecraft.block.blocks.PathBlock;
import net.plat12.essenceofminecraft.block.blocks.fresco.CreakingFrescoBlock;
import net.plat12.essenceofminecraft.block.blocks.fresco.PortalFrescoBlock;
import net.plat12.essenceofminecraft.block.blocks.fresco.SnifferFrescoBlock;
import net.plat12.essenceofminecraft.block.blocks.fresco.WardenFrescoBlock;
import net.plat12.essenceofminecraft.block.blocks.functional.*;
import net.plat12.essenceofminecraft.block.blocks.functional.redstone.*;
import net.plat12.essenceofminecraft.block.blocks.fungi.CrimsonShelfFungusBlock;
import net.plat12.essenceofminecraft.block.blocks.fungi.WarpedShelfFungusBlock;
import net.plat12.essenceofminecraft.block.blocks.plants.GrapevineBlock;
import net.plat12.essenceofminecraft.block.blocks.plants.TinctoriaPlantBlock;
import net.plat12.essenceofminecraft.block.blocks.plants.WandervineBlock;
import net.plat12.essenceofminecraft.block.entity.entities.luminary.LuminaryBlockEntity;
import net.plat12.essenceofminecraft.block.entity.entityblocks.*;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.item.ModItems;
import net.plat12.essenceofminecraft.item.items.FloatingBlockItem;
import net.plat12.essenceofminecraft.sound.ModSounds;

import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(EssenceOfMinecraft.MOD_ID);
    public static final ResourceKey<ContextIntProvider> COMPACTED_LEAF_LITTER_BURN_TIME =
            ResourceKey.create(Registries.CONTEXT_INT_PROVIDER, modIdentifier("cooking/time_compacted_leaf_litter"));


    public static final DeferredBlock<Block> BLAST_BRICKS = registerBlock("blast_bricks",
            Block::new, BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_CYAN).strength(2f, 6f).requiresCorrectToolForDrops().sound(BlockSoundSets.BASALT));
    public static final DeferredBlock<Block> BLAST_BRICK_STAIRS = registerBlock("blast_brick_stairs",
            properties -> new StairBlock(BLAST_BRICKS.get().defaultBlockState(), properties),
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_CYAN).strength(2f, 6f).requiresCorrectToolForDrops().sound(BlockSoundSets.BASALT));
    public static final DeferredBlock<Block> RAW_HAMMERBLEND = registerBlock("raw_hammerblend",
            Block::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(5f, 6f).requiresCorrectToolForDrops().sound(BlockSoundSets.METAL));
    public static final DeferredBlock<Block> HAMMERBLEND = registerBlock("hammerblend",
            HammerblendBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(5f, 6f).sound(BlockSoundSets.HEAVY_CORE));

    public static final DeferredBlock<Block> NETHER_BLAST_BRICKS = registerBlock("nether_blast_bricks",
            Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_GRAY).strength(3f, 9f).requiresCorrectToolForDrops().sound(BlockSoundSets.NETHER_BRICKS));
    public static final DeferredBlock<Block> NETHER_BLAST_BRICK_STAIRS = registerBlock("nether_blast_brick_stairs",
            properties -> new StairBlock(NETHER_BLAST_BRICKS.get().defaultBlockState(), properties),
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_GRAY).strength(3f, 9f).requiresCorrectToolForDrops().sound(BlockSoundSets.NETHER_BRICKS));
    public static final DeferredBlock<Block> OBSIDIAN_BLAST_BRICKS = registerBlock("obsidian_blast_bricks",
            Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(10f, 1200f).requiresCorrectToolForDrops().sound(BlockSoundSets.POLISHED_DEEPSLATE));
    public static final DeferredBlock<Block> OBSIDIAN_BLAST_BRICK_STAIRS = registerBlock("obsidian_blast_brick_stairs",
            properties -> new StairBlock(OBSIDIAN_BLAST_BRICKS.get().defaultBlockState(), properties),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(10f, 1200f).requiresCorrectToolForDrops().sound(BlockSoundSets.POLISHED_DEEPSLATE));

    public static final DeferredBlock<Block> HAMMERBLEND_DOOR = registerBlock("hammerblend_door",
            properties -> new DoorBlock(BlockSetType.IRON, properties),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(5f, 6f).requiresCorrectToolForDrops().sound(BlockSoundSets.HEAVY_CORE).noOcclusion());
    public static final DeferredBlock<Block> HAMMERBLEND_TRAPDOOR = registerBlock("hammerblend_trapdoor",
            properties -> new TrapDoorBlock(BlockSetType.IRON, properties),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(5f, 6f).requiresCorrectToolForDrops().sound(BlockSoundSets.HEAVY_CORE).noOcclusion());
    public static final DeferredBlock<Block> FILTER = registerBlock("filter",
            FilterBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_MAGENTA).strength(3f, 6f).noOcclusion().sound(BlockSoundSets.COPPER));

    public static final DeferredBlock<Block> ANCIENT_BRICKS = registerBlock("ancient_bricks",
            Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).strength(1.5f, 6f).sound(BlockSoundSets.TUFF_BRICKS));
    public static final DeferredBlock<Block> ANCIENT_BRICK_STAIRS = registerBlock("ancient_bricks_stairs",
            properties -> new StairBlock(ANCIENT_BRICKS.get().defaultBlockState(), properties),
            BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).strength(1.5f, 6f).sound(BlockSoundSets.TUFF_BRICKS));
    public static final DeferredBlock<Block> ANCIENT_BRICK_SLAB = registerBlock("ancient_bricks_slab",
            SlabBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).strength(1.5f, 6f).sound(BlockSoundSets.TUFF_BRICKS));
    public static final DeferredBlock<Block> ANCIENT_BRICK_WALL = registerBlock("ancient_bricks_wall",
            WallBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).strength(1.5f, 6f).sound(BlockSoundSets.TUFF_BRICKS));
    public static final DeferredBlock<Block> CHISELED_ANCIENT_BRICKS = registerBlock("chiseled_ancient_bricks",
            Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).strength(1.5f, 6f).sound(BlockSoundSets.TUFF_BRICKS));

    public static final DeferredBlock<Block> TINCTORIA_PLANT_RED = registerTinctoriaPlant("tinctoria_plant_red", ModItems.TINCTORIA_SEED_RED, Items.DYE.pick(DyeColor.RED).builtInRegistryHolder());
    public static final DeferredBlock<Block> TINCTORIA_PLANT_ORANGE = registerTinctoriaPlant("tinctoria_plant_orange", ModItems.TINCTORIA_SEED_ORANGE, Items.DYE.pick(DyeColor.ORANGE).builtInRegistryHolder());
    public static final DeferredBlock<Block> TINCTORIA_PLANT_YELLOW = registerTinctoriaPlant("tinctoria_plant_yellow", ModItems.TINCTORIA_SEED_YELLOW, Items.DYE.pick(DyeColor.YELLOW).builtInRegistryHolder());
    public static final DeferredBlock<Block> TINCTORIA_PLANT_LIME = registerTinctoriaPlant("tinctoria_plant_lime", ModItems.TINCTORIA_SEED_LIME, Items.DYE.pick(DyeColor.LIME).builtInRegistryHolder());
    public static final DeferredBlock<Block> TINCTORIA_PLANT_GREEN = registerTinctoriaPlant("tinctoria_plant_green", ModItems.TINCTORIA_SEED_GREEN, Items.DYE.pick(DyeColor.GREEN).builtInRegistryHolder());
    public static final DeferredBlock<Block> TINCTORIA_PLANT_CYAN = registerTinctoriaPlant("tinctoria_plant_cyan", ModItems.TINCTORIA_SEED_CYAN, Items.DYE.pick(DyeColor.CYAN).builtInRegistryHolder());
    public static final DeferredBlock<Block> TINCTORIA_PLANT_BLUE = registerTinctoriaPlant("tinctoria_plant_blue", ModItems.TINCTORIA_SEED_BLUE, Items.DYE.pick(DyeColor.BLUE).builtInRegistryHolder());
    public static final DeferredBlock<Block> TINCTORIA_PLANT_PURPLE = registerTinctoriaPlant("tinctoria_plant_purple", ModItems.TINCTORIA_SEED_PURPLE, Items.DYE.pick(DyeColor.PURPLE).builtInRegistryHolder());
    public static final DeferredBlock<Block> TINCTORIA_PLANT_PINK = registerTinctoriaPlant("tinctoria_plant_pink", ModItems.TINCTORIA_SEED_PINK, Items.DYE.pick(DyeColor.PINK).builtInRegistryHolder());
    public static final DeferredBlock<Block> TINCTORIA_PLANT_BROWN = registerTinctoriaPlant("tinctoria_plant_brown", ModItems.TINCTORIA_SEED_BROWN, Items.DYE.pick(DyeColor.BROWN).builtInRegistryHolder());
    public static final DeferredBlock<Block> TINCTORIA_PLANT_BLACK = registerTinctoriaPlant("tinctoria_plant_black", ModItems.TINCTORIA_SEED_BLACK, Items.DYE.pick(DyeColor.BLACK).builtInRegistryHolder());
    public static final DeferredBlock<Block> TINCTORIA_PLANT_LIGHT_BLUE = registerTinctoriaPlant("tinctoria_plant_light_blue", ModItems.TINCTORIA_SEED_LIGHT_BLUE, Items.DYE.pick(DyeColor.LIGHT_BLUE).builtInRegistryHolder());
    public static final DeferredBlock<Block> TINCTORIA_PLANT_LIGHT_GRAY = registerTinctoriaPlant("tinctoria_plant_light_gray", ModItems.TINCTORIA_SEED_LIGHT_GRAY, Items.DYE.pick(DyeColor.LIGHT_GRAY).builtInRegistryHolder());
    public static final DeferredBlock<Block> TINCTORIA_PLANT_GRAY = registerTinctoriaPlant("tinctoria_plant_gray", ModItems.TINCTORIA_SEED_GRAY, Items.DYE.pick(DyeColor.GRAY).builtInRegistryHolder());
    public static final DeferredBlock<Block> TINCTORIA_PLANT_MAGENTA = registerTinctoriaPlant("tinctoria_plant_magenta", ModItems.TINCTORIA_SEED_MAGENTA, Items.DYE.pick(DyeColor.MAGENTA).builtInRegistryHolder());
    public static final DeferredBlock<Block> TINCTORIA_PLANT_WHITE = registerTinctoriaPlant("tinctoria_plant_white", ModItems.TINCTORIA_SEED_WHITE, Items.DYE.pick(DyeColor.WHITE).builtInRegistryHolder());
    public static final DeferredBlock<Block> TINCTORIA_PLANT_RAINBOW = registerTinctoriaPlant("tinctoria_plant_rainbow", ModItems.TINCTORIA_SEED_RAINBOW, ModItems.TINCTORIA_BULB_RAINBOW, 1);
    public static final DeferredBlock<Block> OAK_FLOORBOARDS = registerBlock("oak_floorboards",
            FloorboardsBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(0.5f).sound(BlockSoundSets.WOOD).noOcclusion()
                    .isValidSpawn(Blocks::never).pushReaction(PushReaction.POPPED));
    public static final DeferredBlock<Block> SPRUCE_FLOORBOARDS = registerBlock("spruce_floorboards",
            FloorboardsBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(0.5f).sound(BlockSoundSets.WOOD).noOcclusion()
                    .isValidSpawn(Blocks::never).pushReaction(PushReaction.POPPED));
    public static final DeferredBlock<Block> BIRCH_FLOORBOARDS = registerBlock("birch_floorboards",
            FloorboardsBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(0.5f).sound(BlockSoundSets.WOOD).noOcclusion()
                    .isValidSpawn(Blocks::never).pushReaction(PushReaction.POPPED));
    public static final DeferredBlock<Block> JUNGLE_FLOORBOARDS = registerBlock("jungle_floorboards",
            FloorboardsBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(0.5f).sound(BlockSoundSets.WOOD).noOcclusion()
                    .isValidSpawn(Blocks::never).pushReaction(PushReaction.POPPED));
    public static final DeferredBlock<Block> ACACIA_FLOORBOARDS = registerBlock("acacia_floorboards",
            FloorboardsBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(0.5f).sound(BlockSoundSets.WOOD).noOcclusion()
                    .isValidSpawn(Blocks::never).pushReaction(PushReaction.POPPED));
    public static final DeferredBlock<Block> DARK_OAK_FLOORBOARDS = registerBlock("dark_oak_floorboards",
            FloorboardsBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(0.5f).sound(BlockSoundSets.WOOD).noOcclusion()
                    .isValidSpawn(Blocks::never).pushReaction(PushReaction.POPPED));
    public static final DeferredBlock<Block> CRIMSON_FLOORBOARDS = registerBlock("crimson_floorboards",
            FloorboardsBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.CRIMSON_STEM).strength(0.5f).sound(BlockSoundSets.NETHER_WOOD).noOcclusion()
                    .isValidSpawn(Blocks::never).pushReaction(PushReaction.POPPED));
    public static final DeferredBlock<Block> WARPED_FLOORBOARDS = registerBlock("warped_floorboards",
            FloorboardsBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WARPED_STEM).strength(0.5f).sound(BlockSoundSets.NETHER_WOOD).noOcclusion()
                    .isValidSpawn(Blocks::never).pushReaction(PushReaction.POPPED));
    public static final DeferredBlock<Block> BAMBOO_FLOORBOARDS = registerBlock("bamboo_floorboards",
            FloorboardsBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(0.5f).sound(BlockSoundSets.BAMBOO_WOOD).noOcclusion()
                    .isValidSpawn(Blocks::never).pushReaction(PushReaction.POPPED));
    public static final DeferredBlock<Block> MANGROVE_FLOORBOARDS = registerBlock("mangrove_floorboards",
            FloorboardsBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(0.5f).sound(BlockSoundSets.WOOD).noOcclusion()
                    .isValidSpawn(Blocks::never).pushReaction(PushReaction.POPPED));
    public static final DeferredBlock<Block> PALE_OAK_FLOORBOARDS = registerBlock("pale_oak_floorboards",
            FloorboardsBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(0.5f).sound(BlockSoundSets.WOOD).noOcclusion()
                    .isValidSpawn(Blocks::never).pushReaction(PushReaction.POPPED));
    public static final DeferredBlock<Block> CHERRY_FLOORBOARDS = registerBlock("cherry_floorboards",
            FloorboardsBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(0.5f).sound(BlockSoundSets.CHERRY_WOOD).noOcclusion()
                    .isValidSpawn(Blocks::never).pushReaction(PushReaction.POPPED));
    public static final DeferredBlock<Block> POPLAR_FLOORBOARDS = registerBlock("poplar_floorboards",
            FloorboardsBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(0.5f).sound(BlockSoundSets.WOOD).noOcclusion()
                    .isValidSpawn(Blocks::never).pushReaction(PushReaction.POPPED));
    public static final DeferredBlock<Block> ACCUMULATOR = registerBlock("accumulator",
            AccumulatorBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WARPED_STEM).strength(3f, 6f).sound(BlockSoundSets.COPPER).pushReaction(PushReaction.IMMOVEABLE)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> BROKEN_ACCUMULATOR = registerBlock("broken_accumulator",
            BrokenAccumulatorBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WARPED_STEM).strength(3f, 6f).sound(BlockSoundSets.COPPER).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> WANDERVINE = registerBlock("wandervine",
            WandervineBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).strength(0.2f).sound(BlockSoundSets.VINE).noOcclusion()
                    .isValidSpawn(Blocks::never).pushReaction(PushReaction.POPPED).noLootTable());
    public static final DeferredBlock<Block> CHALK_MARKING = registerBlock("chalk_marking",
            ChalkBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(0f).sound(ModSounds.CHALK).noOcclusion().noCollision()
                    .isValidSpawn(Blocks::never).pushReaction(PushReaction.POPPED).noLootTable()
                    .lightLevel(state -> state.getValue(ChalkBlock.GLOWING) ? 5 : 0)
                    .randomTicks());
    public static final DeferredBlock<Block> SHATTERPLATE = registerBlock("shatterplate",
            ShatterplateBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(5f, 6f).sound(BlockSoundSets.HEAVY_CORE).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> BLAST_CORE = registerBlock("blast_core",
            BlastCoreBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(5f, 6f).requiresCorrectToolForDrops().sound(BlockSoundSets.IRON).lightLevel(BlastCoreBlock::lightLevel));
    public static final DeferredBlock<Block> COPPER_CELL = registerBlock("copper_cell",
            CopperCellBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(3f, 6f).sound(BlockSoundSets.COPPER_BULB)
                    .lightLevel(state -> state.getValue(CopperCellBlock.POWERED) ? 15 : 0)
                    .isRedstoneConductor((state, world, pos) -> false));
    public static final DeferredBlock<Block> COPPER_EVALUATOR = registerBlock("copper_evaluator",
            CopperEvaluatorBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(3f, 6f).sound(BlockSoundSets.COPPER_BULB)
                    .lightLevel(state -> state.getValue(CopperEvaluatorBlock.POWERED) ? 15 : 0)
                    .isRedstoneConductor((state, world, pos) -> false));
    public static final DeferredBlock<Block> SMOKY_IRON_ORE = registerBlock("smoky_iron_ore",
            Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WARPED_HYPHAE).strength(3f).requiresCorrectToolForDrops().sound(BlockSoundSets.GILDED_BLACKSTONE));
    public static final DeferredBlock<Block> SMOKY_IRON_BLOCK = registerBlock("smoky_iron_block",
            Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_PURPLE).strength(5f, 6f).sound(BlockSoundSets.GILDED_BLACKSTONE));
    public static final DeferredBlock<Block> COPPER_ROUTER = registerBlock("copper_router",
            CopperRouterBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).sound(BlockSoundSets.COPPER_BULB)
                    .instabreak().pushReaction(PushReaction.POPPED)
                    .lightLevel(state -> switch (state.getValue(CopperRouterBlock.DIRECTIONAL_POWER)) {
                        case BOTH -> 15;
                        case NONE -> 0;
                        default -> 7;
                    }));
    public static final DeferredBlock<Block> COPPER_MODULATOR = registerBlock("copper_modulator",
            CopperModulatorBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).sound(BlockSoundSets.COPPER_BULB)
                    .instabreak().pushReaction(PushReaction.POPPED)
                    .lightLevel(state -> state.getValue(CopperModulatorBlock.POWER) / 3));

    public static final DeferredBlock<Block> SNIFFER_FRESCO = registerBlock("sniffer_fresco",
            SnifferFrescoBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).strength(0.5f).sound(BlockSoundSets.DECORATED_POT).noOcclusion()
                    .isValidSpawn(Blocks::never).pushReaction(PushReaction.POPPED));
    public static final DeferredBlock<Block> WARDEN_FRESCO = registerBlock("warden_fresco",
            WardenFrescoBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).strength(0.5f).sound(BlockSoundSets.DECORATED_POT).noOcclusion()
                    .isValidSpawn(Blocks::never).pushReaction(PushReaction.POPPED));
    public static final DeferredBlock<Block> CREAKING_FRESCO = registerBlock("creaking_fresco",
            CreakingFrescoBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).strength(0.5f).sound(BlockSoundSets.DECORATED_POT).noOcclusion()
                    .isValidSpawn(Blocks::never).pushReaction(PushReaction.POPPED));
    public static final DeferredBlock<Block> PORTAL_FRESCO = registerBlock("portal_fresco",
            PortalFrescoBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).strength(0.5f).sound(BlockSoundSets.DECORATED_POT).noOcclusion()
                    .isValidSpawn(Blocks::never).pushReaction(PushReaction.POPPED));
    public static final DeferredBlock<Block> SOUL_POWDER = registerBlock("soul_powder",
            SoulPowderBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_GRAY).strength(0.5f).sound(BlockSoundSets.SOUL_SOIL));
    public static final DeferredBlock<Block> SOULSTONE = registerBlock("soulstone",
            SoulstoneBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_GRAY).strength(1.5f, 6f).requiresCorrectToolForDrops().sound(BlockSoundSets.NETHERRACK)
                    .lightLevel(state -> state.getValue(SoulstoneBlock.ACTIVE) ? 10 : 0));
    public static final DeferredBlock<Block> SOULSTONE_BRICKS = registerBlock("soulstone_bricks",
            Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_GRAY).strength(1.5f, 6f).sound(BlockSoundSets.NETHER_BRICKS));
    public static final DeferredBlock<Block> SOULSTONE_BRICK_STAIRS = registerBlock("soulstone_bricks_stairs",
            properties -> new StairBlock(SOULSTONE_BRICKS.get().defaultBlockState(), properties),
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_GRAY).strength(1.5f, 6f).sound(BlockSoundSets.NETHER_BRICKS));
    public static final DeferredBlock<Block> SOULSTONE_BRICK_SLAB = registerBlock("soulstone_bricks_slab",
            SlabBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_GRAY).strength(1.5f, 6f).sound(BlockSoundSets.NETHER_BRICKS));
    public static final DeferredBlock<Block> SOULSTONE_BRICK_WALL = registerBlock("soulstone_bricks_wall",
            WallBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_GRAY).strength(1.5f, 6f).sound(BlockSoundSets.NETHER_BRICKS));
    public static final DeferredBlock<Block> CHISELED_SOULSTONE_BRICKS = registerBlock("chiseled_soulstone_bricks",
            Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_GRAY).strength(1.5f, 6f).sound(BlockSoundSets.NETHER_BRICKS));
    public static final DeferredBlock<Block> FIREFLY_JAR = registerBlock("firefly_jar",
            FireflyJarBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOL).strength(0.3f).sound(BlockSoundSets.GLASS).noOcclusion()
                    .lightLevel(state -> 8));
    public static final DeferredBlock<Block> EMPTY_FIREFLY_JAR = registerBlock("empty_firefly_jar",
            EmptyFireflyJarBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOL).strength(0.3f).sound(BlockSoundSets.GLASS).noOcclusion()
                    .lightLevel(state -> 4));

    public static final DeferredBlock<Block> COPPER_RANDOMIZER = registerBlock("copper_randomizer",
            CopperRandomizerBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(3f, 6f).sound(BlockSoundSets.COPPER_BULB)
                    .lightLevel(state ->
                            state.getValue(CopperRandomizerBlock.OUTPUT)
                                    != CopperRandomizerBlock.OutputDirection.NONE ? 15 : 0)
                    .isRedstoneConductor((state, world, pos) -> false));
    public static final DeferredBlock<Block> FLAGSTONE = registerBlock("flagstone",
            properties -> new PathBlock(properties, Blocks.COBBLESTONE),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(2f, 6f).sound(BlockSoundSets.STONE));
    public static final DeferredBlock<Block> SANDSTONE_FLAGSTONE = registerBlock("sandstone_flagstone",
            properties -> new PathBlock(properties, Blocks.SANDSTONE),
            BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.8f).sound(BlockSoundSets.STONE));
    public static final DeferredBlock<Block> RED_SANDSTONE_FLAGSTONE = registerBlock("red_sandstone_flagstone",
            properties -> new PathBlock(properties, Blocks.RED_SANDSTONE),
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_YELLOW).strength(0.8f).sound(BlockSoundSets.STONE));
    public static final DeferredBlock<Block> DEEPSLATE_FLAGSTONE = registerBlock("deepslate_flagstone",
            properties -> new PathBlock(properties, Blocks.COBBLED_DEEPSLATE),
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_CYAN).strength(3.5f, 6f).sound(BlockSoundSets.DEEPSLATE));
    public static final DeferredBlock<Block> NETHERRACK_FLAGSTONE = registerBlock("netherrack_flagstone",
            properties -> new PathBlock(properties, Blocks.NETHERRACK),
            BlockBehaviour.Properties.of().mapColor(MapColor.WARPED_HYPHAE).strength(0.4f).sound(BlockSoundSets.NETHERRACK));
    public static final DeferredBlock<Block> BLACKSTONE_FLAGSTONE = registerBlock("blackstone_flagstone",
            properties -> new PathBlock(properties, Blocks.BLACKSTONE),
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_GRAY).strength(1.5f, 6f).sound(BlockSoundSets.STONE));
    public static final DeferredBlock<Block> SNAULT = registerBlock("snault",
            SnaultBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(2.5f).sound(BlockSoundSets.DECORATED_POT).noLootTable().pushReaction(PushReaction.IMMOVEABLE));

    public static final DeferredBlock<Block> SNAIL_SHELL = registerBlock("snail_shell",
            GlazedTerracottaBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(2f).sound(BlockSoundSets.DECORATED_POT));
    public static final DeferredBlock<Block> GLOW_GOOP = BLOCKS.registerBlock("glow_goop",
            GlowGoopBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.WOOL).instabreak().sound(BlockSoundSets.HONEY_BLOCK).pushReaction(PushReaction.POPPED)
                    .noOcclusion().noCollision().noLootTable().randomTicks().lightLevel(state -> 10));
    public static final DeferredBlock<Block> TILES = registerBlock("tiles",
            TilesBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_PINK).strength(0.1f).sound(BlockSoundSets.STONE).noOcclusion().dynamicShape()
                    .randomTicks().pushReaction(PushReaction.POPPED).noLootTable());

    public static final DeferredBlock<Block> CRIMSON_SHELF_FUNGUS = registerBlock("crimson_shelf_fungus",
            CrimsonShelfFungusBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE));
    public static final DeferredBlock<Block> WARPED_SHELF_FUNGUS = registerBlock("warped_shelf_fungus",
            WarpedShelfFungusBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD));
    public static final DeferredBlock<Block> CASK = registerBlock("cask",
            CaskBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(2.5f).sound(BlockSoundSets.WOOD).pushReaction(PushReaction.IMMOVEABLE).noLootTable());
    public static final DeferredBlock<Block> GRAPEVINE = registerBlock("grapevine",
            GrapevineBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).strength(0.2f).sound(BlockSoundSets.SWEET_BERRY_BUSH).pushReaction(PushReaction.POPPED)
                    .noCollision().noOcclusion().isValidSpawn(Blocks::never));
    public static final DeferredBlock<Block> COPPER_RELAY = registerBlock("copper_relay",
            CopperRelayBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).instabreak().sound(BlockSoundSets.COPPER_BULB).pushReaction(PushReaction.POPPED)
                    .lightLevel(CopperRelayBlock::getLightLevel).isRedstoneConductor((a, b, c) -> false));
    public static final DeferredBlock<Block> SAWDUST = registerBlock("sawdust",
            SawdustBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(0.5f).sound(BlockSoundSets.SAND));
    public static final DeferredBlock<Block> TERMITE_MOUND = registerBlock("termite_mound",
            TermiteMoundBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).strength(0.6f).sound(BlockSoundSets.ROOTED_DIRT));
    public static final DeferredBlock<Block> RIDDLED_LOG = registerBlock("riddled_log",
            properties -> new RiddledLogBlock(properties, false),
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BROWN).strength(0.5f).sound(BlockSoundSets.WOOD));
    public static final DeferredBlock<Block> RIDDLED_PLANKS = registerBlock("riddled_planks",
            properties -> new RiddledBlock(properties, false),
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BROWN).strength(0.5f).sound(BlockSoundSets.WOOD));
    public static final DeferredBlock<Block> WAXED_RIDDLED_LOG = registerBlock("waxed_riddled_log",
            properties -> new RiddledLogBlock(properties, true),
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BROWN).strength(0.5f).sound(BlockSoundSets.WOOD));
    public static final DeferredBlock<Block> WAXED_RIDDLED_PLANKS = registerBlock("waxed_riddled_planks",
            properties -> new RiddledBlock(properties, true),
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BROWN).strength(0.5f).sound(BlockSoundSets.WOOD));
    public static final DeferredBlock<Block> SALT_BLOCK = registerBlock("salt_block",
            SaltBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOL).strength(0.5f).sound(BlockSoundSets.GRAVEL));
    public static final DeferredBlock<Block> SALTY_CAULDRON = BLOCKS.registerBlock("salty_cauldron",
            SaltyCauldronBlock::new,
            () -> BlockBehaviour.Properties.ofLegacyCopy(Blocks.CAULDRON));
    public static final DeferredBlock<Block> CHEESE_CAULDRON = BLOCKS.registerBlock("cheese_cauldron",
            CheeseCauldronBlock::new,
            () -> BlockBehaviour.Properties.ofLegacyCopy(Blocks.CAULDRON).randomTicks());
    public static final DeferredBlock<Block> SALT_DUST = registerBlock("salt_dust",
            SaltDustBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOL).instabreak().sound(BlockSoundSets.GRAVEL).noOcclusion().noCollision());
    public static final DeferredBlock<Block> POWDER_KEG = registerBlock("powder_keg",
            PowderKegBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BROWN).strength(2.5f, 0.5f).sound(BlockSoundSets.WOOD));
    public static final DeferredBlock<Block> BLAST_CRUCIBLE = registerBlock("blast_crucible",
            BlastCrucibleBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).strength(3.5f, 6f).sound(BlockSoundSets.DEEPSLATE_BRICKS)
                    .lightLevel(s -> s.getValue(BlastCrucibleBlock.HOT) ? 7 : 0));
    public static final DeferredBlock<Block> BLAST_BRICK_SLAB = registerBlock("blast_brick_slab",
            SlabBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_CYAN).strength(2f, 6f).requiresCorrectToolForDrops().sound(BlockSoundSets.BASALT));
    public static final DeferredBlock<Block> BLAST_BRICK_WALL = registerBlock("blast_brick_wall",
            WallBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_CYAN).strength(2f, 6f).requiresCorrectToolForDrops().sound(BlockSoundSets.BASALT));
    public static final DeferredBlock<Block> NETHER_BLAST_BRICK_SLAB = registerBlock("nether_blast_brick_slab",
            SlabBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_GRAY).strength(3f, 9f).requiresCorrectToolForDrops().sound(BlockSoundSets.NETHER_BRICKS));
    public static final DeferredBlock<Block> NETHER_BLAST_BRICK_WALL = registerBlock("nether_blast_brick_wall",
            WallBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_GRAY).strength(3f, 9f).requiresCorrectToolForDrops().sound(BlockSoundSets.NETHER_BRICKS));
    public static final DeferredBlock<Block> OBSIDIAN_BLAST_BRICK_SLAB = registerBlock("obsidian_blast_brick_slab",
            SlabBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(10f, 1200f).requiresCorrectToolForDrops().sound(BlockSoundSets.POLISHED_DEEPSLATE));

    public static final DeferredBlock<Block> OBSIDIAN_BLAST_BRICK_WALL = registerBlock("obsidian_blast_brick_wall",
            WallBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(10f, 1200f).requiresCorrectToolForDrops().sound(BlockSoundSets.POLISHED_DEEPSLATE));


    public static final DeferredBlock<Block> SIFTER = registerBlock("sifter",
            SifterBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.5f, 6f).requiresCorrectToolForDrops().sound(BlockSoundSets.DEEPSLATE));


    public static final DeferredBlock<Block> LUMINARY = registerBlock("luminary",
            LuminaryBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_CYAN).strength(0.3f).sound(BlockSoundSets.CHAIN).noLootTable());


    public static final DeferredBlock<Block> RECORDING_JUKEBOX = registerBlock("recording_jukebox",
            RecordingJukeboxBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).instrument(NoteBlockInstrument.BASS).strength(2.0F, 6.0F).sound(BlockSoundSets.WOOD).ignitedByLava());

    public static final DeferredBlock<Block> REDSTONE_DIMMER = registerBlock("redstone_dimmer",
            RedstoneDimmerBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.CRIMSON_HYPHAE).strength(0.3F).sound(BlockSoundSets.GLASS).isValidSpawn(Blocks::always)
                    .lightLevel(s -> s.getValue(RedstoneDimmerBlock.POWER)));

    public static final DeferredBlock<Block> CANVAS = registerBlock("canvas",
            CanvasBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instabreak().sound(ModSounds.CANVAS).noOcclusion().noLootTable());


    public static final DeferredBlock<Block> END_RESCUER = registerBlock("end_rescuer",
            EndRescuerBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).strength(3f, 9f).sound(ModSounds.MOONSTONE)
                    .lightLevel(EndRescuerBlock::getLightLevel));


    public static final DeferredBlock<Block> VOID_GLASS_BLOCK = registerBlock("void_glass_block",
            VoidGlassBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.GLOW_LICHEN).strength(1f).sound(ModSounds.VOID_GLASS)
                    .lightLevel(VoidGlassBlock::getLightLevel)
                    .emissiveRendering(s -> VoidGlassBlock.getLightLevel(s) > 0)
                    .isValidSpawn(Blocks::never)
                    .isRedstoneConductor((a, b, c) -> false)
                    .isSuffocating((a, b, c) -> false)
                    .isViewBlocking((a, b, c, d) -> false).noOcclusion());


    public static final DeferredBlock<Block> VOID_GLASS_ORE = registerBlock("void_glass_ore",
            VoidGlassOreBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).strength(3f, 9f).sound(ModSounds.MOONSTONE)
                    .requiresCorrectToolForDrops());


    public static final DeferredBlock<Block> NATURAL_ANCIENT_DEBRIS = registerBlock("natural_ancient_debris",
            NaturalAncientDebrisBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).noLootTable()
                    .strength(1.25F, 4.2F).sound(BlockSoundSets.BASALT).pushReaction(PushReaction.IMMOVEABLE));


    public static final DeferredBlock<Block> TRANQUILGLASS = registerBlock("tranquilglass",
            TranquilglassBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(1f).sound(BlockSoundSets.GLASS).randomTicks()
                    .lightLevel(_ -> 7)
                    .emissiveRendering(s -> true)
                    .isValidSpawn(Blocks::never)
                    .isRedstoneConductor((a, b, c) -> false)
                    .isSuffocating((a, b, c) -> false)
                    .isViewBlocking((a, b, c, d) -> false).noOcclusion());

    public static final DeferredBlock<Block> CHEESE = registerBlock("cheese",
            Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(0.5f).sound(BlockSoundSets.CORAL_BLOCK));

    public static final DeferredBlock<Block> FRAMING = registerBlock("framing",
            FramingBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_YELLOW).instabreak().noOcclusion().sound(BlockSoundSets.SCAFFOLDING));

    public static final DeferredBlock<Block> RUNESTONE = registerBlock("runestone",
            RunestoneBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).sound(ModSounds.MOONSTONE).strength(3f, 9f));

    public static final DeferredBlock<Block> COMPACTED_LEAF_LITTER = registerBlock("compacted_leaf_litter",
            Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(0.5f).sound(BlockSoundSets.LEAF_LITTER).ignitedByLava());

    private static DeferredBlock<Block> registerBlock(String name, Function<BlockBehaviour.Properties, ? extends Block> func, BlockBehaviour.Properties properties) {
        DeferredBlock<Block> block = BLOCKS.registerBlock(name, func, () -> properties);
        registerBlockItem(name, block);
        return block;
    }

    private static DeferredBlock<Block> registerTinctoriaPlant(String name, Holder<Item> seed, Holder<Item> product, int... count) {
        int productCount = count == null || count.length < 1 ? 16 : count[0];
        return registerBlock(name, properties -> new TinctoriaPlantBlock(properties, seed, product, productCount),
                BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).sound(BlockSoundSets.GRASS).noOcclusion().dynamicShape()
                        .isValidSpawn(Blocks::never).pushReaction(PushReaction.POPPED).noCollision());
    }


    private static <T extends Block> void registerBlockItem(String name, DeferredBlock<T> block) {
        Set<String> nonItemBlocks = Set.of(
                "wandervine", "chalk_marking", "firefly_jar",
                "desire_path", "tiles", "sawdust", "recording_jukebox",
                "natural_ancient_debris"
        );

        if (name.startsWith("tinctoria_plant") ||
                name.contains("fresco") ||
                name.contains("shelf_fungus") ||
                nonItemBlocks.contains(name)) {
            return;
        }

        if (name.equals("chorus_scaffolding")) {
            ModItems.ITEMS.registerItem(name, properties ->
                    new ScaffoldingBlockItem(block.get(), properties));
        } else if (name.equals("snault")) {
            ModItems.ITEMS.registerItem(name, properties ->
                    new BlockItem(block.get(), properties) {
                        @Override
                        public void appendHoverText(ItemStack stack, Item.TooltipContext context,
                                                    TooltipDisplay display, Consumer<Component> tooltipComponents,
                                                    TooltipFlag tooltipFlag) {
                            super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
                            SnaultBlock.appendHoverText(stack, tooltipComponents);
                        }
                    });
        } else if (name.equals("cask")) {
            ModItems.ITEMS.registerItem(name, properties ->
                    new BlockItem(block.get(), properties) {
                        @Override
                        public void appendHoverText(ItemStack stack, Item.TooltipContext context,
                                                    TooltipDisplay display, Consumer<Component> tooltipComponents,
                                                    TooltipFlag tooltipFlag) {
                            super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
                            CaskBlock.appendHoverText(stack, tooltipComponents);
                        }
                    });

        } else if (name.equals("compacted_leaf_litter")) {
            ModItems.ITEMS.registerItem(name, properties ->
                    new BlockItem(block.get(), properties.cookingFuel(COMPACTED_LEAF_LITTER_BURN_TIME)));
        } else if (name.contains("mystic")) {
            ModItems.ITEMS.registerItem(name, properties ->
                    new FloatingBlockItem(block.get(), properties));
        } else if (name.equals("luminary")) {
            ModItems.ITEMS.registerItem(name, properties ->
                    new BlockItem(block.get(), properties) {
                        @Override
                        public Component getName(ItemStack stack) {
                            return stack.has(ModDataComponents.STORED_ALLAYS) ? super.getName(stack) : Component.translatable("item.essenceofminecraft.empty_luminary");
                        }

                        @Override
                        public InteractionResult place(BlockPlaceContext context) {
                            InteractionResult result = super.place(context);
                            if (result == InteractionResult.SUCCESS && context.getPlayer() instanceof Player player &&
                                    context.getLevel().getBlockEntity(context.getClickedPos()) instanceof LuminaryBlockEntity luminary) {
                                luminary.setOwner(player);
                            }
                            return result;
                        }
                    });

        } else {
            ModItems.ITEMS.registerItem(name, properties ->
                    new BlockItem(block.get(), properties));
        }
    }


    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}


