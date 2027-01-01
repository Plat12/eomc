package net.plat12.essenceofminecraft.data.gen.datamap;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.DataMapProvider;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.block.entity.entities.blast.BlastCoreBlockEntity;
import net.plat12.essenceofminecraft.effect.ModEffects;
import net.plat12.essenceofminecraft.item.ModItems;

import java.util.Arrays;
import java.util.concurrent.CompletableFuture;

import static net.plat12.essenceofminecraft.data.gen.datamap.ModDataMaps.EffectPotionData.create;

public class ModDataMapProvider extends DataMapProvider {
    public static final int DURATION_BASE = 3600;
    public static final int DURATION_HIGH = DURATION_BASE * 2;
    public static final int DURATION_LOW = DURATION_BASE / 2;

    public ModDataMapProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(packOutput, lookupProvider);
    }

    @Override
    protected void gather(HolderLookup.Provider provider) {


        this.builder(ModDataMaps.POTION_INGREDIENTS)
                .add(Items.SUGAR.builtInRegistryHolder(), MobEffects.SPEED, false)
                .add(Items.RABBIT_FOOT.builtInRegistryHolder(), MobEffects.JUMP_BOOST, false)
                .add(Items.GLISTERING_MELON_SLICE.builtInRegistryHolder(), MobEffects.INSTANT_HEALTH, false)
                .add(Items.SPIDER_EYE.builtInRegistryHolder(), MobEffects.POISON, false)
                .add(Items.BLAZE_POWDER.builtInRegistryHolder(), MobEffects.STRENGTH, false)
                .add(Items.GOLDEN_CARROT.builtInRegistryHolder(), MobEffects.NIGHT_VISION, false)
                .add(Items.GHAST_TEAR.builtInRegistryHolder(), MobEffects.REGENERATION, false)
                .add(Items.PUFFERFISH.builtInRegistryHolder(), MobEffects.WATER_BREATHING, false)
                .add(Items.MAGMA_CREAM.builtInRegistryHolder(), MobEffects.FIRE_RESISTANCE, false)
                .add(Items.TURTLE_HELMET.builtInRegistryHolder(), MobEffects.RESISTANCE, false)
                .add(Items.PHANTOM_MEMBRANE.builtInRegistryHolder(), MobEffects.SLOW_FALLING, false)
                .add(Items.BREEZE_ROD.builtInRegistryHolder(), MobEffects.WIND_CHARGED, false)
                .add(Items.STONE.builtInRegistryHolder(), MobEffects.INFESTED, false)
                .add(Items.COBWEB.builtInRegistryHolder(), MobEffects.WEAVING, false)
                .add(Items.SLIME_BLOCK.builtInRegistryHolder(), MobEffects.OOZING, false)
                .add(Items.COOKIE.builtInRegistryHolder(), MobEffects.HASTE, false)
                .add(Items.ENCHANTED_GOLDEN_APPLE.builtInRegistryHolder(), MobEffects.HEALTH_BOOST, false)
                .add(ModItems.FOUR_LEAF_CLOVER.getId(), MobEffects.LUCK, false)
                .add(Items.GLOW_INK_SAC.builtInRegistryHolder(), MobEffects.GLOWING, false)
                .add(Items.BROWN_MUSHROOM.builtInRegistryHolder(), MobEffects.INVISIBILITY, false)
                .add(Items.RED_MUSHROOM.builtInRegistryHolder(), MobEffects.POISON, false)
                .add(Items.CAKE.builtInRegistryHolder(), MobEffects.SATURATION, false)
                .add(ModItems.POWDERED_SHULKER_SHELL.getId(), MobEffects.LEVITATION, false)
                .add(Items.GOLDEN_APPLE.builtInRegistryHolder(), MobEffects.ABSORPTION, false)
                .add(Items.POTENT_SULFUR.builtInRegistryHolder(), MobEffects.NAUSEA, false)
                .add(Items.ARMADILLO_SCUTE.builtInRegistryHolder(), ModEffects.STEADFAST, false)
                .add(Items.NAUTILUS_SHELL.builtInRegistryHolder(), ModEffects.AMPHIBIOUS, false)
                .add(ModItems.RAISER_CORTEX.getId(), ModEffects.UNDEAD, false)
                .add(Items.CACTUS.builtInRegistryHolder(), ModEffects.SPIKY, false)
                .add(Items.TWISTING_VINES.builtInRegistryHolder(), ModEffects.REACH, false)
                .add(Items.GOLDEN_DANDELION.builtInRegistryHolder(), ModEffects.SHRINKING, false)
                .add(Items.ICE_BALL.builtInRegistryHolder(), MobEffects.FREEZING, false)



        ;


        this.builder(ModDataMaps.EFFECT_POTION_DATA)
                .add(MobEffects.SPEED, create(MobEffects.SLOWNESS, DURATION_BASE), false)
                .add(MobEffects.SLOWNESS, create(DURATION_BASE), false)
                .add(MobEffects.JUMP_BOOST, create(DURATION_BASE), false)
                .add(MobEffects.POISON, create(DURATION_BASE), false)
                .add(MobEffects.INSTANT_HEALTH, create(MobEffects.INSTANT_DAMAGE), false)
                .add(MobEffects.INSTANT_DAMAGE, create(), false)
                .add(MobEffects.STRENGTH, create(MobEffects.WEAKNESS, DURATION_BASE), false)
                .add(MobEffects.WEAKNESS, create(DURATION_BASE), false)
                .add(MobEffects.NIGHT_VISION, create(MobEffects.BLINDNESS, DURATION_HIGH), false)
                .add(MobEffects.BLINDNESS, create(DURATION_BASE), false)
                .add(MobEffects.REGENERATION, create(MobEffects.WITHER, DURATION_BASE), false)
                .add(MobEffects.WITHER, create(DURATION_BASE), false)
                .add(MobEffects.WATER_BREATHING, create(DURATION_HIGH), false)
                .add(MobEffects.FIRE_RESISTANCE, create(DURATION_HIGH), false)
                .add(MobEffects.RESISTANCE, create(ModEffects.FRAILTY, DURATION_LOW), false)
                .add(ModEffects.FRAILTY, create(DURATION_LOW), false)

                .add(MobEffects.SLOW_FALLING, create(DURATION_BASE), false)
                .add(MobEffects.WIND_CHARGED, create(DURATION_HIGH), false)
                .add(MobEffects.INFESTED, create(DURATION_BASE), false)
                .add(MobEffects.WEAVING, create(DURATION_BASE), false)
                .add(MobEffects.OOZING, create(DURATION_BASE), false)
                .add(MobEffects.HASTE, create(MobEffects.MINING_FATIGUE, DURATION_BASE), false)
                .add(MobEffects.MINING_FATIGUE, create(DURATION_BASE), false)
                .add(MobEffects.HEALTH_BOOST, create(DURATION_BASE), false)
                .add(MobEffects.LUCK, create(MobEffects.UNLUCK, DURATION_BASE), false)
                .add(MobEffects.UNLUCK, create(DURATION_BASE), false)
                .add(MobEffects.GLOWING, create(MobEffects.DARKNESS, DURATION_BASE), false)
                .add(MobEffects.DARKNESS, create(DURATION_BASE), false)
                .add(MobEffects.INVISIBILITY, create(DURATION_BASE), false)
                .add(MobEffects.SATURATION, create(MobEffects.HUNGER, DURATION_BASE), false)
                .add(MobEffects.HUNGER, create(DURATION_BASE), false)
                .add(MobEffects.LEVITATION, create(DURATION_BASE), false)
                .add(MobEffects.NAUSEA, create(DURATION_BASE), false)
                .add(ModEffects.STEADFAST, create(DURATION_BASE), false)
                .add(ModEffects.AMPHIBIOUS, create(DURATION_BASE), false)
                .add(ModEffects.UNDEAD, create(DURATION_BASE), false)
                .add(ModEffects.SPIKY, create(DURATION_BASE), false)
                .add(ModEffects.REACH, create(DURATION_BASE), false)
                .add(ModEffects.SHRINKING, create(ModEffects.GROWING, DURATION_BASE), false)
                .add(ModEffects.GROWING, create(DURATION_BASE), false)
                .add(MobEffects.ABSORPTION, create(DURATION_BASE), false)
                .add(ModEffects.PURITY, create(ModEffects.CORRUPTION, DURATION_LOW), false)
                .add(ModEffects.CORRUPTION, create(DURATION_BASE), false)
                .add(MobEffects.FREEZING, create(DURATION_BASE), false)




        ;

        this.builder(ModDataMaps.EFFECT_MIXES)
                .add(ModEffects.PURITY, Pair.of(MobEffects.ABSORPTION, MobEffects.RESISTANCE), false);


        sifter()
                .add(Items.CLAY_BALL, 200)
                .add(ItemTags.DIRT, ItemTags.SAND, Items.MUD, Items.CLAY, Tags.BlockItems.GRAVELS.item(), 180)
                .add(Items.RED_SANDSTONE, Items.SANDSTONE, Items.FLINT, Items.POINTED_DRIPSTONE, 150)
                .add(Items.DEEPSLATE, Items.COBBLED_DEEPSLATE, Items.BLACKSTONE, Items.DRIPSTONE_BLOCK, 120)
                .add(Items.GRANITE, Items.DIORITE, Items.ANDESITE, Items.TUFF, Items.CALCITE, 48)
                .add(Items.COAL, Items.COAL_ORE, Items.DEEPSLATE_COAL_ORE, 38)
                .add(Items.COPPER_ORE, Items.IRON_ORE, Items.QUARTZ, Items.RAW_COPPER, Items.RAW_IRON, Items.LAPIS_LAZULI, Items.REDSTONE, 28)
                .add(Items.DEEPSLATE_COPPER_ORE, Items.DEEPSLATE_IRON_ORE, 24)
                .add(Items.GOLD_ORE, Items.REDSTONE_ORE, Items.LAPIS_ORE, Items.RAW_GOLD, 18)
                .add(Items.DEEPSLATE_GOLD_ORE, Items.DEEPSLATE_REDSTONE_ORE, Items.DEEPSLATE_LAPIS_ORE, 16)
                .add(Items.DIAMOND_ORE, Items.EMERALD_ORE, Items.DEEPSLATE_DIAMOND_ORE, Items.DEEPSLATE_EMERALD_ORE,
                        Items.ANCIENT_DEBRIS, Items.NETHERITE_SCRAP, Items.DIAMOND, 14);


        this.builder(ModDataMaps.SUPERHEAT_TICKS)
                .add(Items.BLAZE_POWDER.builtInRegistryHolder(), BlastCoreBlockEntity.SUPERHEAT_UNIT, false)
                .add(Items.BLAZE_ROD.builtInRegistryHolder(), BlastCoreBlockEntity.SUPERHEAT_UNIT * 3, false);


        this.builder(ModDataMaps.GRAVITY_MULTIPLIERS)
                .add(BuiltinDimensionTypes.END, 2D / 3D, false);

        this.builder(ModDataMaps.SAPLINGS_FROM_LEAVES)
                .add(Blocks.OAK_LEAVES.builtInRegistryHolder(), Blocks.OAK_SAPLING.builtInRegistryHolder(), false)
                .add(Blocks.DARK_OAK_LEAVES.builtInRegistryHolder(), Blocks.DARK_OAK_SAPLING.builtInRegistryHolder(), false)
                .add(Blocks.BIRCH_LEAVES.builtInRegistryHolder(), Blocks.BIRCH_SAPLING.builtInRegistryHolder(), false)
                .add(Blocks.SPRUCE_LEAVES.builtInRegistryHolder(), Blocks.SPRUCE_SAPLING.builtInRegistryHolder(), false)
                .add(Blocks.JUNGLE_LEAVES.builtInRegistryHolder(), Blocks.JUNGLE_SAPLING.builtInRegistryHolder(), false)
                .add(Blocks.ACACIA_LEAVES.builtInRegistryHolder(), Blocks.ACACIA_SAPLING.builtInRegistryHolder(), false)
                .add(Blocks.CHERRY_LEAVES.builtInRegistryHolder(), Blocks.CHERRY_SAPLING.builtInRegistryHolder(), false)
                .add(Blocks.PALE_OAK_LEAVES.builtInRegistryHolder(), Blocks.PALE_OAK_SAPLING.builtInRegistryHolder(), false)
                .add(Blocks.MANGROVE_LEAVES.builtInRegistryHolder(), Blocks.MANGROVE_PROPAGULE.builtInRegistryHolder(), false)
                .add(Blocks.RED_POPLAR_LEAVES.builtInRegistryHolder(), Blocks.POPLAR_SAPLING.builtInRegistryHolder(), false)
                .add(Blocks.ORANGE_POPLAR_LEAVES.builtInRegistryHolder(), Blocks.POPLAR_SAPLING.builtInRegistryHolder(), false)
                .add(Blocks.YELLOW_POPLAR_LEAVES.builtInRegistryHolder(), Blocks.POPLAR_SAPLING.builtInRegistryHolder(), false);

        registerShaperConversions(Blocks.OAK_LOG, Blocks.OAK_WOOD, Blocks.STRIPPED_OAK_LOG, Blocks.STRIPPED_OAK_WOOD,
                Blocks.OAK_PLANKS, Blocks.OAK_STAIRS, Blocks.OAK_SLAB, Blocks.OAK_FENCE, Blocks.OAK_FENCE_GATE, Blocks.OAK_TRAPDOOR,
                ModBlocks.OAK_FLOORBOARDS.get(), Blocks.OAK_PRESSURE_PLATE, Blocks.OAK_BUTTON);

        registerShaperConversions(Blocks.SPRUCE_LOG, Blocks.SPRUCE_WOOD, Blocks.STRIPPED_SPRUCE_LOG, Blocks.STRIPPED_SPRUCE_WOOD,
                Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_STAIRS, Blocks.SPRUCE_SLAB, Blocks.SPRUCE_FENCE, Blocks.SPRUCE_FENCE_GATE, Blocks.SPRUCE_TRAPDOOR,
                ModBlocks.SPRUCE_FLOORBOARDS.get(), Blocks.SPRUCE_PRESSURE_PLATE, Blocks.SPRUCE_BUTTON);

        registerShaperConversions(Blocks.BIRCH_LOG, Blocks.BIRCH_WOOD, Blocks.STRIPPED_BIRCH_LOG, Blocks.STRIPPED_BIRCH_WOOD,
                Blocks.BIRCH_PLANKS, Blocks.BIRCH_STAIRS, Blocks.BIRCH_SLAB, Blocks.BIRCH_FENCE, Blocks.BIRCH_FENCE_GATE, Blocks.BIRCH_TRAPDOOR,
                ModBlocks.BIRCH_FLOORBOARDS.get(), Blocks.BIRCH_PRESSURE_PLATE, Blocks.BIRCH_BUTTON);

        registerShaperConversions(Blocks.JUNGLE_LOG, Blocks.JUNGLE_WOOD, Blocks.STRIPPED_JUNGLE_LOG, Blocks.STRIPPED_JUNGLE_WOOD,
                Blocks.JUNGLE_PLANKS, Blocks.JUNGLE_STAIRS, Blocks.JUNGLE_SLAB, Blocks.JUNGLE_FENCE, Blocks.JUNGLE_FENCE_GATE, Blocks.JUNGLE_TRAPDOOR,
                ModBlocks.JUNGLE_FLOORBOARDS.get(), Blocks.JUNGLE_PRESSURE_PLATE, Blocks.JUNGLE_BUTTON);

        registerShaperConversions(Blocks.ACACIA_LOG, Blocks.ACACIA_WOOD, Blocks.STRIPPED_ACACIA_LOG, Blocks.STRIPPED_ACACIA_WOOD,
                Blocks.ACACIA_PLANKS, Blocks.ACACIA_STAIRS, Blocks.ACACIA_SLAB, Blocks.ACACIA_FENCE, Blocks.ACACIA_FENCE_GATE, Blocks.ACACIA_TRAPDOOR,
                ModBlocks.ACACIA_FLOORBOARDS.get(), Blocks.ACACIA_PRESSURE_PLATE, Blocks.ACACIA_BUTTON);

        registerShaperConversions(Blocks.DARK_OAK_LOG, Blocks.DARK_OAK_WOOD, Blocks.STRIPPED_DARK_OAK_LOG, Blocks.STRIPPED_DARK_OAK_WOOD,
                Blocks.DARK_OAK_PLANKS, Blocks.DARK_OAK_STAIRS, Blocks.DARK_OAK_SLAB, Blocks.DARK_OAK_FENCE, Blocks.DARK_OAK_FENCE_GATE, Blocks.DARK_OAK_TRAPDOOR,
                ModBlocks.DARK_OAK_FLOORBOARDS.get(), Blocks.DARK_OAK_PRESSURE_PLATE, Blocks.DARK_OAK_BUTTON);

        registerShaperConversions(Blocks.MANGROVE_LOG, Blocks.MANGROVE_WOOD, Blocks.STRIPPED_MANGROVE_LOG, Blocks.STRIPPED_MANGROVE_WOOD,
                Blocks.MANGROVE_PLANKS, Blocks.MANGROVE_STAIRS, Blocks.MANGROVE_SLAB, Blocks.MANGROVE_FENCE, Blocks.MANGROVE_FENCE_GATE, Blocks.MANGROVE_TRAPDOOR,
                ModBlocks.MANGROVE_FLOORBOARDS.get(), Blocks.MANGROVE_PRESSURE_PLATE, Blocks.MANGROVE_BUTTON);

        registerShaperConversions(Blocks.CHERRY_LOG, Blocks.CHERRY_WOOD, Blocks.STRIPPED_CHERRY_LOG, Blocks.STRIPPED_CHERRY_WOOD,
                Blocks.CHERRY_PLANKS, Blocks.CHERRY_STAIRS, Blocks.CHERRY_SLAB, Blocks.CHERRY_FENCE, Blocks.CHERRY_FENCE_GATE, Blocks.CHERRY_TRAPDOOR,
                ModBlocks.CHERRY_FLOORBOARDS.get(), Blocks.CHERRY_PRESSURE_PLATE, Blocks.CHERRY_BUTTON);

        registerShaperConversions(Blocks.PALE_OAK_LOG, Blocks.PALE_OAK_WOOD, Blocks.STRIPPED_PALE_OAK_LOG, Blocks.STRIPPED_PALE_OAK_WOOD,
                Blocks.PALE_OAK_PLANKS, Blocks.PALE_OAK_STAIRS, Blocks.PALE_OAK_SLAB, Blocks.PALE_OAK_FENCE, Blocks.PALE_OAK_FENCE_GATE, Blocks.PALE_OAK_TRAPDOOR,
                ModBlocks.PALE_OAK_FLOORBOARDS.get(), Blocks.PALE_OAK_PRESSURE_PLATE, Blocks.PALE_OAK_BUTTON);

        registerShaperConversions(Blocks.POPLAR_LOG, Blocks.POPLAR_WOOD, Blocks.STRIPPED_POPLAR_LOG, Blocks.STRIPPED_POPLAR_WOOD,
                Blocks.POPLAR_PLANKS, Blocks.POPLAR_STAIRS, Blocks.POPLAR_SLAB, Blocks.POPLAR_FENCE, Blocks.POPLAR_FENCE_GATE, Blocks.POPLAR_TRAPDOOR,
                ModBlocks.POPLAR_FLOORBOARDS.get(), Blocks.POPLAR_PRESSURE_PLATE, Blocks.POPLAR_BUTTON);

        registerShaperConversions(Blocks.BAMBOO_BLOCK, Blocks.STRIPPED_BAMBOO_BLOCK, Blocks.BAMBOO_PLANKS,
                Blocks.BAMBOO_STAIRS, Blocks.BAMBOO_SLAB, Blocks.BAMBOO_FENCE, Blocks.BAMBOO_FENCE_GATE,
                Blocks.BAMBOO_TRAPDOOR, ModBlocks.BAMBOO_FLOORBOARDS.get(), Blocks.BAMBOO_PRESSURE_PLATE, Blocks.BAMBOO_BUTTON);

        registerShaperConversions(Blocks.BAMBOO_MOSAIC, Blocks.BAMBOO_MOSAIC_STAIRS, Blocks.BAMBOO_MOSAIC_SLAB);

        registerShaperConversions(Blocks.CRIMSON_STEM, Blocks.CRIMSON_HYPHAE, Blocks.STRIPPED_CRIMSON_HYPHAE, Blocks.STRIPPED_CRIMSON_STEM,
                Blocks.CRIMSON_PLANKS, Blocks.CRIMSON_STAIRS, Blocks.CRIMSON_SLAB, Blocks.CRIMSON_FENCE, Blocks.CRIMSON_FENCE_GATE, Blocks.CRIMSON_TRAPDOOR,
                ModBlocks.CRIMSON_FLOORBOARDS.get(), Blocks.CRIMSON_PRESSURE_PLATE, Blocks.CRIMSON_BUTTON);

        registerShaperConversions(Blocks.WARPED_STEM, Blocks.WARPED_HYPHAE, Blocks.STRIPPED_WARPED_HYPHAE, Blocks.STRIPPED_WARPED_STEM,
                Blocks.WARPED_PLANKS, Blocks.WARPED_STAIRS, Blocks.WARPED_SLAB, Blocks.WARPED_FENCE, Blocks.WARPED_FENCE_GATE, Blocks.WARPED_TRAPDOOR,
                ModBlocks.WARPED_FLOORBOARDS.get(), Blocks.WARPED_PRESSURE_PLATE, Blocks.WARPED_BUTTON);

        registerShaperConversions(Blocks.STONE, Blocks.STONE_STAIRS, Blocks.STONE_SLAB, Blocks.STONE_PRESSURE_PLATE, Blocks.STONE_BUTTON);

        registerShaperConversions(Blocks.COBBLESTONE, Blocks.COBBLESTONE_STAIRS, Blocks.COBBLESTONE_SLAB, Blocks.COBBLESTONE_WALL);

        registerShaperConversions(Blocks.MOSSY_COBBLESTONE, Blocks.MOSSY_COBBLESTONE_STAIRS, Blocks.MOSSY_COBBLESTONE_SLAB, Blocks.MOSSY_COBBLESTONE_WALL);

        registerShaperConversions(Blocks.SMOOTH_STONE, Blocks.SMOOTH_STONE_SLAB);

        registerShaperConversions(Blocks.STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS, Blocks.CHISELED_STONE_BRICKS, Blocks.STONE_BRICK_STAIRS, Blocks.STONE_BRICK_SLAB, Blocks.STONE_BRICK_WALL);

        registerShaperConversions(Blocks.MOSSY_STONE_BRICKS, Blocks.MOSSY_STONE_BRICK_STAIRS, Blocks.MOSSY_STONE_BRICK_SLAB, Blocks.MOSSY_STONE_BRICK_WALL);

        registerShaperConversions(Blocks.GRANITE, Blocks.GRANITE_STAIRS, Blocks.GRANITE_SLAB, Blocks.GRANITE_WALL);

        registerShaperConversions(Blocks.POLISHED_GRANITE, Blocks.POLISHED_GRANITE_STAIRS, Blocks.POLISHED_GRANITE_SLAB);

        registerShaperConversions(Blocks.DIORITE, Blocks.DIORITE_STAIRS, Blocks.DIORITE_SLAB, Blocks.DIORITE_WALL);

        registerShaperConversions(Blocks.POLISHED_DIORITE, Blocks.POLISHED_DIORITE_STAIRS, Blocks.POLISHED_DIORITE_SLAB);

        registerShaperConversions(Blocks.ANDESITE, Blocks.ANDESITE_STAIRS, Blocks.ANDESITE_SLAB, Blocks.ANDESITE_WALL);

        registerShaperConversions(Blocks.POLISHED_ANDESITE, Blocks.POLISHED_ANDESITE_STAIRS, Blocks.POLISHED_ANDESITE_SLAB);

        registerShaperConversions(Blocks.COBBLED_DEEPSLATE, Blocks.CHISELED_DEEPSLATE, Blocks.COBBLED_DEEPSLATE_STAIRS, Blocks.COBBLED_DEEPSLATE_SLAB, Blocks.COBBLED_DEEPSLATE_WALL);

        registerShaperConversions(Blocks.POLISHED_DEEPSLATE, Blocks.POLISHED_DEEPSLATE_STAIRS, Blocks.POLISHED_DEEPSLATE_SLAB, Blocks.POLISHED_DEEPSLATE_WALL);

        registerShaperConversions(Blocks.DEEPSLATE_BRICKS, Blocks.CRACKED_DEEPSLATE_BRICKS, Blocks.DEEPSLATE_BRICK_STAIRS, Blocks.DEEPSLATE_BRICK_SLAB, Blocks.DEEPSLATE_BRICK_WALL);

        registerShaperConversions(Blocks.DEEPSLATE_TILES, Blocks.CRACKED_DEEPSLATE_TILES, Blocks.DEEPSLATE_TILE_STAIRS, Blocks.DEEPSLATE_TILE_SLAB, Blocks.DEEPSLATE_TILE_WALL);

        registerShaperConversions(Blocks.TUFF, Blocks.CHISELED_TUFF, Blocks.TUFF_STAIRS, Blocks.TUFF_SLAB, Blocks.TUFF_WALL);

        registerShaperConversions(Blocks.POLISHED_TUFF, Blocks.POLISHED_TUFF_STAIRS, Blocks.POLISHED_TUFF_SLAB, Blocks.POLISHED_TUFF_WALL);

        registerShaperConversions(Blocks.TUFF_BRICKS, Blocks.CHISELED_TUFF_BRICKS, Blocks.TUFF_BRICK_STAIRS, Blocks.TUFF_BRICK_SLAB, Blocks.TUFF_BRICK_WALL);

        registerShaperConversions(Blocks.BRICKS, Blocks.BRICK_STAIRS, Blocks.BRICK_SLAB, Blocks.BRICK_WALL);

        registerShaperConversions(Blocks.MUD_BRICKS, Blocks.MUD_BRICK_STAIRS, Blocks.MUD_BRICK_SLAB, Blocks.MUD_BRICK_WALL);

        registerShaperConversions(Blocks.RESIN_BRICKS, Blocks.CHISELED_RESIN_BRICKS, Blocks.RESIN_BRICK_STAIRS, Blocks.RESIN_BRICK_SLAB, Blocks.RESIN_BRICK_WALL);

        registerShaperConversions(Blocks.SANDSTONE, Blocks.CHISELED_SANDSTONE, Blocks.SANDSTONE_STAIRS, Blocks.SANDSTONE_SLAB, Blocks.SANDSTONE_WALL);

        registerShaperConversions(Blocks.SMOOTH_SANDSTONE, Blocks.SMOOTH_SANDSTONE_STAIRS, Blocks.SMOOTH_SANDSTONE_SLAB);

        registerShaperConversions(Blocks.CUT_SANDSTONE, Blocks.CUT_SANDSTONE_SLAB);

        registerShaperConversions(Blocks.RED_SANDSTONE, Blocks.CHISELED_RED_SANDSTONE, Blocks.RED_SANDSTONE_STAIRS, Blocks.RED_SANDSTONE_SLAB, Blocks.RED_SANDSTONE_WALL);

        registerShaperConversions(Blocks.SMOOTH_RED_SANDSTONE, Blocks.SMOOTH_RED_SANDSTONE_STAIRS, Blocks.SMOOTH_RED_SANDSTONE_SLAB);

        registerShaperConversions(Blocks.CUT_RED_SANDSTONE, Blocks.CUT_RED_SANDSTONE_SLAB);

        registerShaperConversions(Blocks.PRISMARINE, Blocks.PRISMARINE_STAIRS, Blocks.PRISMARINE_SLAB, Blocks.PRISMARINE_WALL);

        registerShaperConversions(Blocks.PRISMARINE_BRICKS, Blocks.PRISMARINE_BRICK_STAIRS, Blocks.PRISMARINE_BRICK_SLAB);

        registerShaperConversions(Blocks.DARK_PRISMARINE, Blocks.DARK_PRISMARINE_STAIRS, Blocks.DARK_PRISMARINE_SLAB);

        registerShaperConversions(Blocks.NETHER_BRICKS, Blocks.CRACKED_NETHER_BRICKS, Blocks.CHISELED_NETHER_BRICKS,
                Blocks.NETHER_BRICK_STAIRS, Blocks.NETHER_BRICK_SLAB, Blocks.NETHER_BRICK_WALL, Blocks.NETHER_BRICK_FENCE);

        registerShaperConversions(Blocks.RED_NETHER_BRICKS, Blocks.RED_NETHER_BRICK_STAIRS, Blocks.RED_NETHER_BRICK_SLAB, Blocks.RED_NETHER_BRICK_WALL);

        registerShaperConversions(Blocks.BLACKSTONE, Blocks.BLACKSTONE_STAIRS, Blocks.BLACKSTONE_SLAB, Blocks.BLACKSTONE_WALL);

        registerShaperConversions(Blocks.POLISHED_BLACKSTONE, Blocks.CHISELED_POLISHED_BLACKSTONE, Blocks.POLISHED_BLACKSTONE_STAIRS,
                Blocks.POLISHED_BLACKSTONE_SLAB, Blocks.POLISHED_BLACKSTONE_WALL, Blocks.POLISHED_BLACKSTONE_PRESSURE_PLATE, Blocks.POLISHED_BLACKSTONE_BUTTON);

        registerShaperConversions(Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS, Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, Blocks.POLISHED_BLACKSTONE_BRICK_SLAB, Blocks.POLISHED_BLACKSTONE_BRICK_WALL);

        registerShaperConversions(Blocks.END_STONE_BRICKS, Blocks.END_STONE_BRICK_STAIRS, Blocks.END_STONE_BRICK_SLAB, Blocks.END_STONE_BRICK_WALL);

        registerShaperConversions(Blocks.PURPUR_BLOCK, Blocks.PURPUR_PILLAR, Blocks.PURPUR_STAIRS, Blocks.PURPUR_SLAB);

        registerShaperConversions(Blocks.CALCITE, Blocks.CALCITE_PILLAR, Blocks.CALCITE_STAIRS, Blocks.CALCITE_SLAB, Blocks.CALCITE_WALL);

        registerShaperConversions(Blocks.POLISHED_CALCITE, Blocks.POLISHED_CALCITE_STAIRS, Blocks.POLISHED_CALCITE_SLAB, Blocks.POLISHED_CALCITE_WALL);

        registerShaperConversions(Blocks.POLISHED_CALCITE_BRICKS, Blocks.POLISHED_CALCITE_BRICK_STAIRS, Blocks.POLISHED_CALCITE_BRICK_SLAB, Blocks.POLISHED_CALCITE_BRICK_WALL);

        registerShaperConversions(Blocks.SULFUR, Blocks.CHISELED_SULFUR, Blocks.SULFUR_STAIRS, Blocks.SULFUR_SLAB, Blocks.SULFUR_WALL);

        registerShaperConversions(Blocks.POLISHED_SULFUR, Blocks.POLISHED_SULFUR_STAIRS, Blocks.POLISHED_SULFUR_SLAB, Blocks.POLISHED_SULFUR_WALL);

        registerShaperConversions(Blocks.SULFUR_BRICKS, Blocks.SULFUR_BRICK_STAIRS, Blocks.SULFUR_BRICK_SLAB, Blocks.SULFUR_BRICK_WALL);

        registerShaperConversions(Blocks.CINNABAR, Blocks.CHISELED_CINNABAR, Blocks.CINNABAR_STAIRS, Blocks.CINNABAR_SLAB, Blocks.CINNABAR_WALL);

        registerShaperConversions(Blocks.POLISHED_CINNABAR, Blocks.POLISHED_CINNABAR_STAIRS, Blocks.POLISHED_CINNABAR_SLAB, Blocks.POLISHED_CINNABAR_WALL);

        registerShaperConversions(Blocks.CINNABAR_BRICKS, Blocks.CINNABAR_BRICK_STAIRS, Blocks.CINNABAR_BRICK_SLAB, Blocks.CINNABAR_BRICK_WALL);

        registerShaperConversions(Blocks.PACKED_ICE_BRICKS, Blocks.CHISELED_PACKED_ICE, Blocks.PACKED_ICE_BRICK_STAIRS, Blocks.PACKED_ICE_BRICK_SLAB, Blocks.PACKED_ICE_BRICK_WALL);

        registerShaperConversions(Blocks.SNOW_BRICKS, Blocks.SNOW_BRICK_STAIRS, Blocks.SNOW_BRICK_SLAB, Blocks.SNOW_BRICK_WALL);

        registerShaperConversions(Blocks.MOSS_BLOCK, Blocks.MOSS_CARPET);

        registerShaperConversions(Blocks.PALE_MOSS_BLOCK, Blocks.PALE_MOSS_CARPET);

        for (DyeColor color : DyeColor.values()) {
            registerShaperConversions(Blocks.WOOL.pick(color), Blocks.WOOL_STAIRS.pick(color), Blocks.WOOL_SLAB.pick(color), Blocks.CARPET.pick(color));
            registerShaperConversions(Blocks.CONCRETE.pick(color), Blocks.CONCRETE_STAIRS.pick(color), Blocks.CONCRETE_SLAB.pick(color));
        }

        registerShaperConversions(Blocks.IRON_BLOCK, Blocks.IRON_BARS, Blocks.IRON_CHAIN, Blocks.IRON_TRAPDOOR, Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE);

        registerShaperConversions(Blocks.GOLD_BLOCK, Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE);

        registerShaperConversions(Blocks.QUARTZ_BLOCK, Blocks.CHISELED_QUARTZ_BLOCK, Blocks.QUARTZ_BRICKS, Blocks.QUARTZ_PILLAR, Blocks.QUARTZ_STAIRS, Blocks.QUARTZ_SLAB);

        registerShaperConversions(Blocks.SMOOTH_QUARTZ, Blocks.SMOOTH_QUARTZ_STAIRS, Blocks.SMOOTH_QUARTZ_SLAB);

        registerShaperConversions(Blocks.COPPER_BLOCK.weathering().unaffected(), Blocks.CUT_COPPER.weathering().unaffected(), Blocks.CHISELED_COPPER.weathering().unaffected(), Blocks.COPPER_GRATE.weathering().unaffected(), Blocks.CUT_COPPER_STAIRS.weathering().unaffected(), Blocks.CUT_COPPER_SLAB.weathering().unaffected(), Blocks.COPPER_BARS.weathering().unaffected(), Blocks.COPPER_CHAIN.weathering().unaffected(), Blocks.COPPER_TRAPDOOR.weathering().unaffected());

        registerShaperConversions(Blocks.COPPER_BLOCK.weathering().exposed(), Blocks.CUT_COPPER.weathering().exposed(), Blocks.CHISELED_COPPER.weathering().exposed(), Blocks.COPPER_GRATE.weathering().exposed(), Blocks.CUT_COPPER_STAIRS.weathering().exposed(), Blocks.CUT_COPPER_SLAB.weathering().exposed(), Blocks.COPPER_BARS.weathering().exposed(),
                Blocks.COPPER_CHAIN.weathering().exposed(), Blocks.COPPER_TRAPDOOR.weathering().exposed());

        registerShaperConversions(Blocks.COPPER_BLOCK.weathering().weathered(), Blocks.CUT_COPPER.weathering().weathered(), Blocks.CHISELED_COPPER.weathering().weathered(),
                Blocks.COPPER_GRATE.weathering().weathered(), Blocks.CUT_COPPER_STAIRS.weathering().weathered(), Blocks.CUT_COPPER_SLAB.weathering().weathered(),
                Blocks.COPPER_BARS.weathering().weathered(), Blocks.COPPER_CHAIN.weathering().weathered(), Blocks.COPPER_TRAPDOOR.weathering().weathered());

        registerShaperConversions(Blocks.COPPER_BLOCK.weathering().oxidized(), Blocks.CUT_COPPER.weathering().oxidized(), Blocks.CHISELED_COPPER.weathering().oxidized(),
                Blocks.COPPER_GRATE.weathering().oxidized(), Blocks.CUT_COPPER_STAIRS.weathering().oxidized(), Blocks.CUT_COPPER_SLAB.weathering().oxidized(),
                Blocks.COPPER_BARS.weathering().oxidized(), Blocks.COPPER_CHAIN.weathering().oxidized(), Blocks.COPPER_TRAPDOOR.weathering().oxidized());

        registerShaperConversions(Blocks.COPPER_BLOCK.waxed().unaffected(), Blocks.CUT_COPPER.waxed().unaffected(), Blocks.CHISELED_COPPER.waxed().unaffected(), Blocks.COPPER_GRATE.waxed().unaffected(),
                Blocks.CUT_COPPER_STAIRS.waxed().unaffected(), Blocks.CUT_COPPER_SLAB.waxed().unaffected(), Blocks.COPPER_BARS.waxed().unaffected(),
                Blocks.COPPER_CHAIN.waxed().unaffected(), Blocks.COPPER_TRAPDOOR.waxed().unaffected());

        registerShaperConversions(Blocks.COPPER_BLOCK.waxed().exposed(), Blocks.CUT_COPPER.waxed().exposed(), Blocks.CHISELED_COPPER.waxed().exposed(),
                Blocks.COPPER_GRATE.waxed().exposed(), Blocks.CUT_COPPER_STAIRS.waxed().exposed(), Blocks.CUT_COPPER_SLAB.waxed().exposed(),
                Blocks.COPPER_BARS.waxed().exposed(), Blocks.COPPER_CHAIN.waxed().exposed(), Blocks.COPPER_TRAPDOOR.waxed().exposed());

        registerShaperConversions(Blocks.COPPER_BLOCK.waxed().weathered(), Blocks.CUT_COPPER.waxed().weathered(), Blocks.CHISELED_COPPER.waxed().weathered(),
                Blocks.COPPER_GRATE.waxed().weathered(), Blocks.CUT_COPPER_STAIRS.waxed().weathered(), Blocks.CUT_COPPER_SLAB.waxed().weathered(),
                Blocks.COPPER_BARS.waxed().weathered(), Blocks.COPPER_CHAIN.waxed().weathered(), Blocks.COPPER_TRAPDOOR.waxed().weathered());

        registerShaperConversions(Blocks.COPPER_BLOCK.waxed().oxidized(), Blocks.CUT_COPPER.waxed().oxidized(), Blocks.CHISELED_COPPER.waxed().oxidized(),
                Blocks.COPPER_GRATE.waxed().oxidized(), Blocks.CUT_COPPER_STAIRS.waxed().oxidized(), Blocks.CUT_COPPER_SLAB.waxed().oxidized(),
                Blocks.COPPER_BARS.waxed().oxidized(), Blocks.COPPER_CHAIN.waxed().oxidized(), Blocks.COPPER_TRAPDOOR.waxed().oxidized());


        registerShaperConversions(Blocks.GLASS, Blocks.GLASS_PANE);
        registerShaperConversions(Blocks.STAINED_GLASS.pick(DyeColor.WHITE), Blocks.STAINED_GLASS_PANE.pick(DyeColor.WHITE));
        registerShaperConversions(Blocks.STAINED_GLASS.pick(DyeColor.ORANGE), Blocks.STAINED_GLASS_PANE.pick(DyeColor.ORANGE));
        registerShaperConversions(Blocks.STAINED_GLASS.pick(DyeColor.MAGENTA), Blocks.STAINED_GLASS_PANE.pick(DyeColor.MAGENTA));
        registerShaperConversions(Blocks.STAINED_GLASS.pick(DyeColor.LIGHT_BLUE), Blocks.STAINED_GLASS_PANE.pick(DyeColor.LIGHT_BLUE));
        registerShaperConversions(Blocks.STAINED_GLASS.pick(DyeColor.YELLOW), Blocks.STAINED_GLASS_PANE.pick(DyeColor.YELLOW));
        registerShaperConversions(Blocks.STAINED_GLASS.pick(DyeColor.LIME), Blocks.STAINED_GLASS_PANE.pick(DyeColor.LIME));
        registerShaperConversions(Blocks.STAINED_GLASS.pick(DyeColor.PINK), Blocks.STAINED_GLASS_PANE.pick(DyeColor.PINK));
        registerShaperConversions(Blocks.STAINED_GLASS.pick(DyeColor.GRAY), Blocks.STAINED_GLASS_PANE.pick(DyeColor.GRAY));
        registerShaperConversions(Blocks.STAINED_GLASS.pick(DyeColor.LIGHT_GRAY), Blocks.STAINED_GLASS_PANE.pick(DyeColor.LIGHT_GRAY));
        registerShaperConversions(Blocks.STAINED_GLASS.pick(DyeColor.CYAN), Blocks.STAINED_GLASS_PANE.pick(DyeColor.CYAN));
        registerShaperConversions(Blocks.STAINED_GLASS.pick(DyeColor.PURPLE), Blocks.STAINED_GLASS_PANE.pick(DyeColor.PURPLE));
        registerShaperConversions(Blocks.STAINED_GLASS.pick(DyeColor.BLUE), Blocks.STAINED_GLASS_PANE.pick(DyeColor.BLUE));
        registerShaperConversions(Blocks.STAINED_GLASS.pick(DyeColor.BROWN), Blocks.STAINED_GLASS_PANE.pick(DyeColor.BROWN));
        registerShaperConversions(Blocks.STAINED_GLASS.pick(DyeColor.GREEN), Blocks.STAINED_GLASS_PANE.pick(DyeColor.GREEN));
        registerShaperConversions(Blocks.STAINED_GLASS.pick(DyeColor.RED), Blocks.STAINED_GLASS_PANE.pick(DyeColor.RED));
        registerShaperConversions(Blocks.STAINED_GLASS.pick(DyeColor.BLACK), Blocks.STAINED_GLASS_PANE.pick(DyeColor.BLACK));

        registerShaperConversions(ModBlocks.BLAST_BRICKS, ModBlocks.BLAST_BRICK_STAIRS, ModBlocks.BLAST_BRICK_SLAB, ModBlocks.BLAST_BRICK_WALL);

        registerShaperConversions(ModBlocks.NETHER_BLAST_BRICKS, ModBlocks.NETHER_BLAST_BRICK_STAIRS, ModBlocks.NETHER_BLAST_BRICK_SLAB, ModBlocks.NETHER_BLAST_BRICK_WALL);

        registerShaperConversions(ModBlocks.OBSIDIAN_BLAST_BRICKS, ModBlocks.OBSIDIAN_BLAST_BRICK_STAIRS, ModBlocks.OBSIDIAN_BLAST_BRICK_SLAB, ModBlocks.OBSIDIAN_BLAST_BRICK_WALL);

        registerShaperConversions(ModBlocks.CHISELED_ANCIENT_BRICKS, ModBlocks.ANCIENT_BRICKS, ModBlocks.ANCIENT_BRICK_STAIRS, ModBlocks.ANCIENT_BRICK_SLAB, ModBlocks.ANCIENT_BRICK_WALL);

        registerShaperConversions(ModBlocks.CHISELED_SOULSTONE_BRICKS, ModBlocks.SOULSTONE_BRICKS, ModBlocks.SOULSTONE_BRICK_STAIRS, ModBlocks.SOULSTONE_BRICK_SLAB, ModBlocks.SOULSTONE_BRICK_WALL);

        registerShaperConversions(ModBlocks.HAMMERBLEND, ModBlocks.HAMMERBLEND_TRAPDOOR);

        registerShaperConversions(ModBlocks.RIDDLED_LOG, ModBlocks.RIDDLED_PLANKS);

        registerShaperConversions(ModBlocks.WAXED_RIDDLED_LOG, ModBlocks.WAXED_RIDDLED_PLANKS);


    }

    @SafeVarargs
    private void registerShaperConversions(DeferredBlock<? extends Block>... blocks) {
        registerShaperConversions(Arrays.stream(blocks).map(DeferredHolder::get).toArray(Block[]::new));
    }


    private void registerShaperConversions(Block... blocks) {
        if (blocks == null || blocks.length < 2) return;
        Builder<Holder<Block>, Block> builder = this.builder(ModDataMaps.SHAPER_CONVERSIONS);
        Holder<Block> previous = blocks[0].builtInRegistryHolder();
        for (int i = 1; i < blocks.length; i++) {
            Holder<Block> current = blocks[i].builtInRegistryHolder();
            builder.add(previous, current, false);
            previous = current;
        }
    }


    private SifterRegistrationHelper sifter() {
        return new SifterRegistrationHelper(this.builder(ModDataMaps.SIFTER_FILL_CHANCES));
    }

    private record SifterRegistrationHelper(Builder<Double, Item> builder) {

        public SifterRegistrationHelper add(Object... targets) {
            if (targets.length < 2) {
                throw new IllegalArgumentException("Must provide at least one target and a chance value");
            }

            Object lastArg = targets[targets.length - 1];
            double expectedBlocks;

            if (lastArg instanceof Number num) {
                expectedBlocks = num.doubleValue();
            } else {
                throw new IllegalArgumentException("Last argument must be a number (chance percentage)");
            }

            double chance = Math.clamp(14D / expectedBlocks, 0D, 1D);

            for (int i = 0; i < targets.length - 1; i++) {
                Object target = targets[i];

                switch (target) {
                    case ItemLike itemLike -> builder.add(itemLike.asItem().builtInRegistryHolder(), chance, false);
                    case TagKey<?> tagKey -> {
                        @SuppressWarnings("unchecked")
                        TagKey<Item> itemTag = (TagKey<Item>) tagKey;
                        builder.add(itemTag, chance, false);
                    }
                    case Identifier rl -> builder.add(rl, chance, false);
                    case ResourceKey<?> rk -> {
                        @SuppressWarnings("unchecked")
                        ResourceKey<Item> itemKey = (ResourceKey<Item>) rk;
                        builder.add(itemKey, chance, false);
                    }
                    default -> throw new IllegalArgumentException("Unsupported target type: " + target.getClass());
                }
            }

            return this;
        }
    }

}