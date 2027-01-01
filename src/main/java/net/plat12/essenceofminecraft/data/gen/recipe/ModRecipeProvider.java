package net.plat12.essenceofminecraft.data.gen.recipe;

import com.mojang.serialization.MapCodec;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.SpecialRecipeBuilder;
import net.minecraft.data.recipes.packs.VanillaRecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.block.tile.TileDefinition;
import net.plat12.essenceofminecraft.crafting.recipe.*;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.data.component.components.ArmorStandState;
import net.plat12.essenceofminecraft.data.gen.tag.ModTags;
import net.plat12.essenceofminecraft.item.ModItems;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;
import static net.plat12.essenceofminecraft.block.entity.entities.blast.BlastCoreBlockEntity.SUPERHEAT_UNIT;

public class ModRecipeProvider extends VanillaRecipeProvider implements ICondition {
    private static final Map<Item, Criterion<InventoryChangeTrigger.TriggerInstance>> ITEM_CRITERIA = new HashMap<>();
    private static final Map<TagKey<Item>, Criterion<InventoryChangeTrigger.TriggerInstance>> TAG_CRITERIA = new HashMap<>();
    protected final HolderGetter<Item> items;


    public ModRecipeProvider(BootstrapContext<Recipe<?>> recipeOutput, BootstrapContext<Advancement> advancementOutput) {
        super(recipeOutput, advancementOutput);
        items = recipeOutput.lookup(Registries.ITEM);
    }

    @Override
    protected void buildRecipes() {
        special("salting", SaltingRecipe::new);
        special("revenant_repair", RevenantRepairRecipe::new);
        special("duplicate_disc", DuplicateDiscRecipe::new);
        special("album", AlbumRecipe::new);
        special("paint", PaintRecipe::new);
        special("universal_potion", UniversalPotionRecipe::new);


        stairBuilder(ModBlocks.ANCIENT_BRICK_STAIRS.get(), Ingredient.of(ModBlocks.ANCIENT_BRICKS.asItem()))
                .unlockedBy("has_ancientbricks", has(ModBlocks.ANCIENT_BRICKS.asItem()))
                .save(output);

        slab(RecipeCategory.BUILDING_BLOCKS, ModBlocks.ANCIENT_BRICK_SLAB.get(), ModBlocks.ANCIENT_BRICKS.asItem());


        wall(RecipeCategory.BUILDING_BLOCKS, ModBlocks.ANCIENT_BRICK_WALL.get(), ModBlocks.ANCIENT_BRICKS.asItem());

        stairBuilder(ModBlocks.SOULSTONE_BRICK_STAIRS.get(), Ingredient.of(ModBlocks.SOULSTONE_BRICKS.asItem()))
                .unlockedBy("has_soulstonebricks", has(ModBlocks.SOULSTONE_BRICKS.asItem()))
                .save(output);

        slab(RecipeCategory.BUILDING_BLOCKS, ModBlocks.SOULSTONE_BRICK_SLAB.get(), ModBlocks.SOULSTONE_BRICKS.asItem());


        wall(RecipeCategory.BUILDING_BLOCKS, ModBlocks.SOULSTONE_BRICK_WALL.get(), ModBlocks.SOULSTONE_BRICKS.asItem());

        stairBuilder(ModBlocks.BLAST_BRICK_STAIRS.get(), Ingredient.of(ModBlocks.BLAST_BRICKS.asItem()))
                .unlockedBy("has_blastbricks", has(ModBlocks.BLAST_BRICKS.asItem()))
                .save(output);

        slab(RecipeCategory.BUILDING_BLOCKS, ModBlocks.BLAST_BRICK_SLAB.get(), ModBlocks.BLAST_BRICKS.asItem());

        wall(RecipeCategory.BUILDING_BLOCKS, ModBlocks.BLAST_BRICK_WALL.get(), ModBlocks.BLAST_BRICKS.asItem());

        stairBuilder(ModBlocks.NETHER_BLAST_BRICK_STAIRS.get(), Ingredient.of(ModBlocks.NETHER_BLAST_BRICKS.asItem()))
                .unlockedBy("has_netherblastbricks", has(ModBlocks.NETHER_BLAST_BRICKS.asItem()))
                .save(output);

        slab(RecipeCategory.BUILDING_BLOCKS, ModBlocks.NETHER_BLAST_BRICK_SLAB.get(), ModBlocks.NETHER_BLAST_BRICKS.asItem());

        wall(RecipeCategory.BUILDING_BLOCKS, ModBlocks.NETHER_BLAST_BRICK_WALL.get(), ModBlocks.NETHER_BLAST_BRICKS.asItem());

        stairBuilder(ModBlocks.OBSIDIAN_BLAST_BRICK_STAIRS.get(), Ingredient.of(ModBlocks.OBSIDIAN_BLAST_BRICKS.asItem()))
                .unlockedBy("has_obsidianblastbricks", has(ModBlocks.OBSIDIAN_BLAST_BRICKS.asItem()))
                .save(output);

        slab(RecipeCategory.BUILDING_BLOCKS, ModBlocks.OBSIDIAN_BLAST_BRICK_SLAB.get(), ModBlocks.OBSIDIAN_BLAST_BRICKS.asItem());

        wall(RecipeCategory.BUILDING_BLOCKS, ModBlocks.OBSIDIAN_BLAST_BRICK_WALL.get(), ModBlocks.OBSIDIAN_BLAST_BRICKS.asItem());

        stonecutShapes(ModBlocks.ANCIENT_BRICKS, ModBlocks.ANCIENT_BRICK_STAIRS, ModBlocks.ANCIENT_BRICK_SLAB, ModBlocks.ANCIENT_BRICK_WALL);
        stonecutShapes(ModBlocks.SOULSTONE_BRICKS, ModBlocks.SOULSTONE_BRICK_STAIRS, ModBlocks.SOULSTONE_BRICK_SLAB, ModBlocks.SOULSTONE_BRICK_WALL);
        stonecutShapes(ModBlocks.BLAST_BRICKS, ModBlocks.BLAST_BRICK_STAIRS, ModBlocks.BLAST_BRICK_SLAB, ModBlocks.BLAST_BRICK_WALL);
        stonecutShapes(ModBlocks.NETHER_BLAST_BRICKS, ModBlocks.NETHER_BLAST_BRICK_STAIRS, ModBlocks.NETHER_BLAST_BRICK_SLAB, ModBlocks.NETHER_BLAST_BRICK_WALL);
        stonecutShapes(ModBlocks.OBSIDIAN_BLAST_BRICKS, ModBlocks.OBSIDIAN_BLAST_BRICK_STAIRS, ModBlocks.OBSIDIAN_BLAST_BRICK_SLAB, ModBlocks.OBSIDIAN_BLAST_BRICK_WALL);
        stonecutShapes(ModBlocks.SOULSTONE, ModBlocks.SOULSTONE_BRICK_STAIRS, ModBlocks.SOULSTONE_BRICK_SLAB, ModBlocks.SOULSTONE_BRICK_WALL);

        shaped()
                .pattern(" # ")
                .pattern(" RE")
                .pattern("R  ")
                .define('#', ModItems.ANCIENT_FRAGMENT_HOE)
                .define('E', ModItems.ANCIENT_FRAGMENT_AXE)
                .define('R', ModItems.ANCIENT_FRAGMENT_HANDLE)
                .result(ModItems.ANCIENT_AXEHOE)
                .unlockedBy(ModTags.Items.ANCIENT_FRAGMENTS)
                .category(RecipeCategory.TOOLS)
                .build();

        shaped()
                .pattern(" E ")
                .pattern(" R#")
                .pattern("R  ")
                .define('#', ModItems.ANCIENT_FRAGMENT_HOE)
                .define('E', ModItems.ANCIENT_FRAGMENT_AXE)
                .define('R', ModItems.ANCIENT_FRAGMENT_HANDLE)
                .result(ModItems.ANCIENT_AXEHOE)
                .unlockedBy(ModTags.Items.ANCIENT_FRAGMENTS)
                .category(RecipeCategory.TOOLS)
                .id("alt")
                .build();

        shaped()
                .category(RecipeCategory.TOOLS)
                .result(ModItems.ANCIENT_AXEPICKAXE)
                .pattern(" # ")
                .pattern(" OE")
                .pattern("O  ")
                .define('#', ModItems.ANCIENT_FRAGMENT_AXE)
                .define('E', ModItems.ANCIENT_FRAGMENT_PICKAXE)
                .define('O', ModItems.ANCIENT_FRAGMENT_HANDLE)
                .unlockedBy(ModTags.Items.ANCIENT_FRAGMENTS)
                .id("alt")
                .build();

        shaped()
                .category(RecipeCategory.TOOLS)
                .result(ModItems.ANCIENT_AXEPICKAXE)
                .pattern(" E ")
                .pattern(" O#")
                .pattern("O  ")
                .define('#', ModItems.ANCIENT_FRAGMENT_AXE)
                .define('E', ModItems.ANCIENT_FRAGMENT_PICKAXE)
                .define('O', ModItems.ANCIENT_FRAGMENT_HANDLE)
                .unlockedBy(ModTags.Items.ANCIENT_FRAGMENTS)
                .build();

        shaped()
                .category(RecipeCategory.COMBAT)
                .result(ModItems.ANCIENT_BOOTS)
                .pattern("# #")
                .pattern("# #")
                .define('#', ModItems.ANCIENT_FRAGMENT_ARMOR)
                .unlockedBy(ModItems.ANCIENT_FRAGMENT_ARMOR)
                .build();

        shaped()
                .result(ModBlocks.ANCIENT_BRICKS, 4)
                .pattern("##")
                .pattern("##")
                .define('#', ModItems.ANCIENT_BRICK)
                .unlockedBy(ModItems.ANCIENT_BRICK)
                .build();

        shaped()
                .category(RecipeCategory.COMBAT)
                .result(ModItems.ANCIENT_CHESTPLATE)
                .pattern("# #")
                .pattern("###")
                .pattern("###")
                .define('#', ModItems.ANCIENT_FRAGMENT_ARMOR)
                .unlockedBy(ModItems.ANCIENT_FRAGMENT_ARMOR)
                .build();

        shaped()
                .category(RecipeCategory.COMBAT)
                .result(ModItems.ANCIENT_HELMET)
                .pattern("###")
                .pattern("# #")
                .define('#', ModItems.ANCIENT_FRAGMENT_ARMOR)
                .unlockedBy(ModItems.ANCIENT_FRAGMENT_ARMOR)
                .build();

        shaped()
                .category(RecipeCategory.COMBAT)
                .result(ModItems.ANCIENT_LEGGINGS)
                .pattern("###")
                .pattern("# #")
                .pattern("# #")
                .define('#', ModItems.ANCIENT_FRAGMENT_ARMOR)
                .unlockedBy(ModItems.ANCIENT_FRAGMENT_ARMOR)
                .build();

        shaped()
                .category(RecipeCategory.TOOLS)
                .result(ModItems.ANCIENT_PICKAXEHOE)
                .pattern(" # ")
                .pattern(" VE")
                .pattern("V  ")
                .define('#', ModItems.ANCIENT_FRAGMENT_HOE)
                .define('E', ModItems.ANCIENT_FRAGMENT_PICKAXE)
                .define('V', ModItems.ANCIENT_FRAGMENT_HANDLE)
                .unlockedBy(ModTags.Items.ANCIENT_FRAGMENTS)
                .build();

        shaped()
                .category(RecipeCategory.TOOLS)
                .result(ModItems.ANCIENT_PICKAXEHOE)
                .pattern(" E ")
                .pattern(" V#")
                .pattern("V  ")
                .define('#', ModItems.ANCIENT_FRAGMENT_HOE)
                .define('E', ModItems.ANCIENT_FRAGMENT_PICKAXE)
                .define('V', ModItems.ANCIENT_FRAGMENT_HANDLE)
                .unlockedBy(ModTags.Items.ANCIENT_FRAGMENTS)
                .id("alt")
                .build();

        shaped()
                .category(RecipeCategory.TOOLS)
                .result(ModItems.ANCIENT_PICKAXESHOVEL)
                .pattern(" # ")
                .pattern(" IE")
                .pattern("I  ")
                .define('#', ModItems.ANCIENT_FRAGMENT_SHOVEL)
                .define('E', ModItems.ANCIENT_FRAGMENT_PICKAXE)
                .define('I', ModItems.ANCIENT_FRAGMENT_HANDLE)
                .unlockedBy(ModTags.Items.ANCIENT_FRAGMENTS)
                .id("alt")
                .build();

        shaped()
                .category(RecipeCategory.TOOLS)
                .result(ModItems.ANCIENT_PICKAXESHOVEL)
                .pattern(" E ")
                .pattern(" I#")
                .pattern("I  ")
                .define('#', ModItems.ANCIENT_FRAGMENT_SHOVEL)
                .define('E', ModItems.ANCIENT_FRAGMENT_PICKAXE)
                .define('I', ModItems.ANCIENT_FRAGMENT_HANDLE)
                .unlockedBy(ModTags.Items.ANCIENT_FRAGMENTS)
                .build();

        shaped()
                .category(RecipeCategory.TOOLS)
                .result(ModItems.ANCIENT_SHOVELAXE)
                .pattern(" # ")
                .pattern(" OE")
                .pattern("O  ")
                .define('#', ModItems.ANCIENT_FRAGMENT_SHOVEL)
                .define('E', ModItems.ANCIENT_FRAGMENT_AXE)
                .define('O', ModItems.ANCIENT_FRAGMENT_HANDLE)
                .unlockedBy(ModTags.Items.ANCIENT_FRAGMENTS)
                .id("alt")
                .build();

        shaped()
                .category(RecipeCategory.TOOLS)
                .result(ModItems.ANCIENT_SHOVELAXE)
                .pattern(" E ")
                .pattern(" O#")
                .pattern("O  ")
                .define('#', ModItems.ANCIENT_FRAGMENT_SHOVEL)
                .define('E', ModItems.ANCIENT_FRAGMENT_AXE)
                .define('O', ModItems.ANCIENT_FRAGMENT_HANDLE)
                .unlockedBy(ModTags.Items.ANCIENT_FRAGMENTS)
                .build();

        shaped()
                .category(RecipeCategory.TOOLS)
                .result(ModItems.ANCIENT_SHOVELHOE)
                .pattern(" # ")
                .pattern(" XE")
                .pattern("X  ")
                .define('#', ModItems.ANCIENT_FRAGMENT_HOE)
                .define('E', ModItems.ANCIENT_FRAGMENT_SHOVEL)
                .define('X', ModItems.ANCIENT_FRAGMENT_HANDLE)
                .unlockedBy(ModTags.Items.ANCIENT_FRAGMENTS)
                .id("alt")
                .build();

        shaped()
                .category(RecipeCategory.TOOLS)
                .result(ModItems.ANCIENT_SHOVELHOE)
                .pattern(" E ")
                .pattern(" X#")
                .pattern("X  ")
                .define('#', ModItems.ANCIENT_FRAGMENT_HOE)
                .define('E', ModItems.ANCIENT_FRAGMENT_SHOVEL)
                .define('X', ModItems.ANCIENT_FRAGMENT_HANDLE)
                .unlockedBy(ModTags.Items.ANCIENT_FRAGMENTS)
                .build();

        shaped().result(ModBlocks.BLAST_BRICKS)
                .pattern("##")
                .pattern("##")
                .define('#', ModItems.BLAST_BRICK)
                .build();


        shaped().category(RecipeCategory.TOOLS).result(ModItems.DEPTH_SENSOR)
                .pattern(" c ")
                .pattern("cRc")
                .pattern(" c ")
                .define('c', Items.COPPER_INGOT)
                .define('R', Items.REDSTONE)
                .build();

        shaped().category(RecipeCategory.COMBAT).result(Items.DIAMOND_HORSE_ARMOR)
                .pattern("# #")
                .pattern("#L#")
                .pattern("# #")
                .define('#', Items.DIAMOND)
                .define('L', Items.LEATHER)
                .build();


        shaped().category(RecipeCategory.REDSTONE)
                .result(ModBlocks.FILTER)
                .pattern("AWA")
                .pattern("ETE")
                .pattern("RWR")
                .define('A', Items.AMETHYST_SHARD)
                .define('E', Items.EMERALD)
                .define('W', Items.CHISELED_COPPER.weathering().unaffected())
                .define('T', Items.COPPER_GRATE.weathering().unaffected())
                .define('R', ModItems.COPPER_TUBE)
                .unlockedBy(ModItems.COPPER_TUBE)
                .build();

        shaped().category(RecipeCategory.COMBAT)
                .result(Items.GOLDEN_HORSE_ARMOR).
                pattern("g g")
                .pattern("gLg")
                .pattern("g g")
                .define('g', Items.GOLD_INGOT)
                .define('L', Items.LEATHER)
                .build();

        shaped()
                .category(RecipeCategory.COMBAT)
                .result(Items.IRON_HORSE_ARMOR, 1)
                .pattern("i i")
                .pattern("iLi")
                .pattern("i i")
                .define('i', Items.IRON_INGOT)
                .define('L', Items.LEATHER)
                .unlockedBy(Items.IRON_INGOT)
                .build();


        shaped()
                .category(RecipeCategory.MISC)
                .result(Items.SHULKER_SHELL, 4)
                .pattern("###")
                .pattern("#T#")
                .pattern("###")
                .define('#', Items.PURPUR_BLOCK)
                .define('T', Items.TURTLE_HELMET)
                .unlockedBy(Items.PURPUR_BLOCK)
                .build();

        shaped()
                .category(RecipeCategory.MISC)
                .result(ModItems.TINCTORIA_SEED_BLACK.asItem(), 1)
                .pattern("###")
                .pattern("#L#")
                .pattern("###")
                .define('#', Items.DYE.pick(DyeColor.BLACK))
                .define('L', ModItems.TINCTORIA_SEED_UNPRIMED.asItem())
                .unlockedBy(ModItems.TINCTORIA_SEED_UNPRIMED)
                .build();

        shaped()
                .category(RecipeCategory.MISC)
                .result(ModItems.TINCTORIA_SEED_BLUE.asItem(), 1)
                .pattern("###")
                .pattern("#L#")
                .pattern("###")
                .define('#', Items.DYE.pick(DyeColor.BLUE))
                .define('L', ModItems.TINCTORIA_SEED_UNPRIMED.asItem())
                .unlockedBy(ModItems.TINCTORIA_SEED_UNPRIMED)
                .build();

        shaped()
                .category(RecipeCategory.MISC)
                .result(ModItems.TINCTORIA_SEED_BROWN.asItem(), 1)
                .pattern("###")
                .pattern("#L#")
                .pattern("###")
                .define('#', Items.DYE.pick(DyeColor.BROWN))
                .define('L', ModItems.TINCTORIA_SEED_UNPRIMED.asItem())
                .unlockedBy(ModItems.TINCTORIA_SEED_UNPRIMED)
                .build();

        shaped()
                .category(RecipeCategory.MISC)
                .result(ModItems.TINCTORIA_SEED_CYAN.asItem(), 1)
                .pattern("###")
                .pattern("#L#")
                .pattern("###")
                .define('#', Items.DYE.pick(DyeColor.CYAN))
                .define('L', ModItems.TINCTORIA_SEED_UNPRIMED.asItem())
                .unlockedBy(ModItems.TINCTORIA_SEED_UNPRIMED)
                .build();

        shaped()
                .category(RecipeCategory.MISC)
                .result(ModItems.TINCTORIA_SEED_GRAY.asItem(), 1)
                .pattern("###")
                .pattern("#L#")
                .pattern("###")
                .define('#', Items.DYE.pick(DyeColor.GRAY))
                .define('L', ModItems.TINCTORIA_SEED_UNPRIMED.asItem())
                .unlockedBy(ModItems.TINCTORIA_SEED_UNPRIMED)
                .build();

        shaped()
                .category(RecipeCategory.MISC)
                .result(ModItems.TINCTORIA_SEED_GREEN.asItem(), 1)
                .pattern("###")
                .pattern("#L#")
                .pattern("###")
                .define('#', Items.DYE.pick(DyeColor.GREEN))
                .define('L', ModItems.TINCTORIA_SEED_UNPRIMED.asItem())
                .unlockedBy(ModItems.TINCTORIA_SEED_UNPRIMED)
                .build();

        shaped()
                .category(RecipeCategory.MISC)
                .result(ModItems.TINCTORIA_SEED_LIGHT_BLUE.asItem(), 1)
                .pattern("###")
                .pattern("#L#")
                .pattern("###")
                .define('#', Items.DYE.pick(DyeColor.LIGHT_BLUE))
                .define('L', ModItems.TINCTORIA_SEED_UNPRIMED.asItem())
                .unlockedBy(ModItems.TINCTORIA_SEED_UNPRIMED)
                .build();

        shaped()
                .category(RecipeCategory.MISC)
                .result(ModItems.TINCTORIA_SEED_LIGHT_GRAY.asItem(), 1)
                .pattern("###")
                .pattern("#L#")
                .pattern("###")
                .define('#', Items.DYE.pick(DyeColor.LIGHT_GRAY))
                .define('L', ModItems.TINCTORIA_SEED_UNPRIMED.asItem())
                .unlockedBy(ModItems.TINCTORIA_SEED_UNPRIMED)
                .build();

        shaped()
                .category(RecipeCategory.MISC)
                .result(ModItems.TINCTORIA_SEED_LIME.asItem(), 1)
                .pattern("###")
                .pattern("#L#")
                .pattern("###")
                .define('#', Items.DYE.pick(DyeColor.LIME))
                .define('L', ModItems.TINCTORIA_SEED_UNPRIMED.asItem())
                .unlockedBy(ModItems.TINCTORIA_SEED_UNPRIMED)
                .build();

        shaped()
                .category(RecipeCategory.MISC)
                .result(ModItems.TINCTORIA_SEED_MAGENTA.asItem(), 1)
                .pattern("###")
                .pattern("#L#")
                .pattern("###")
                .define('#', Items.DYE.pick(DyeColor.MAGENTA))
                .define('L', ModItems.TINCTORIA_SEED_UNPRIMED.asItem())
                .unlockedBy(ModItems.TINCTORIA_SEED_UNPRIMED)
                .build();

        shaped()
                .category(RecipeCategory.MISC)
                .result(ModItems.TINCTORIA_SEED_ORANGE.asItem(), 1)
                .pattern("###")
                .pattern("#L#")
                .pattern("###")
                .define('#', Items.DYE.pick(DyeColor.ORANGE))
                .define('L', ModItems.TINCTORIA_SEED_UNPRIMED.asItem())
                .unlockedBy(ModItems.TINCTORIA_SEED_UNPRIMED)
                .build();

        shaped()
                .category(RecipeCategory.MISC)
                .result(ModItems.TINCTORIA_SEED_PINK.asItem(), 1)
                .pattern("###")
                .pattern("#L#")
                .pattern("###")
                .define('#', Items.DYE.pick(DyeColor.PINK))
                .define('L', ModItems.TINCTORIA_SEED_UNPRIMED.asItem())
                .unlockedBy(ModItems.TINCTORIA_SEED_UNPRIMED)
                .build();

        shaped()
                .category(RecipeCategory.MISC)
                .result(ModItems.TINCTORIA_SEED_PURPLE.asItem(), 1)
                .pattern("###")
                .pattern("#L#")
                .pattern("###")
                .define('#', Items.DYE.pick(DyeColor.PURPLE))
                .define('L', ModItems.TINCTORIA_SEED_UNPRIMED.asItem())
                .unlockedBy(ModItems.TINCTORIA_SEED_UNPRIMED)
                .build();

        shaped()
                .category(RecipeCategory.MISC)
                .result(ModItems.TINCTORIA_SEED_RED.asItem(), 1)
                .pattern("###")
                .pattern("#L#")
                .pattern("###")
                .define('#', Items.DYE.pick(DyeColor.RED))
                .define('L', ModItems.TINCTORIA_SEED_UNPRIMED.asItem())
                .unlockedBy(ModItems.TINCTORIA_SEED_UNPRIMED)
                .build();

        shaped()
                .category(RecipeCategory.MISC)
                .result(ModItems.TINCTORIA_SEED_WHITE.asItem(), 1)
                .pattern("###")
                .pattern("#L#")
                .pattern("###")
                .define('#', Items.DYE.pick(DyeColor.WHITE))
                .define('L', ModItems.TINCTORIA_SEED_UNPRIMED.asItem())
                .unlockedBy(ModItems.TINCTORIA_SEED_UNPRIMED)
                .build();

        shaped()
                .category(RecipeCategory.MISC)
                .result(ModItems.TINCTORIA_SEED_YELLOW.asItem(), 1)
                .pattern("###")
                .pattern("#L#")
                .pattern("###")
                .define('#', Items.DYE.pick(DyeColor.YELLOW))
                .define('L', ModItems.TINCTORIA_SEED_UNPRIMED.asItem())
                .unlockedBy(ModItems.TINCTORIA_SEED_UNPRIMED)
                .build();


        shaped()
                .category(RecipeCategory.DECORATIONS)
                .result(ModBlocks.OAK_FLOORBOARDS.asItem(), 3)
                .pattern(" #")
                .pattern("# ")
                .define('#', Items.OAK_PLANKS)
                .unlockedBy(Items.OAK_PLANKS)
                .build();

        shaped()
                .category(RecipeCategory.DECORATIONS)
                .result(ModBlocks.SPRUCE_FLOORBOARDS.asItem(), 3)
                .pattern(" #")
                .pattern("# ")
                .define('#', Items.SPRUCE_PLANKS)
                .unlockedBy(Items.SPRUCE_PLANKS)
                .build();

        shaped()
                .category(RecipeCategory.DECORATIONS)
                .result(ModBlocks.BIRCH_FLOORBOARDS.asItem(), 3)
                .pattern(" #")
                .pattern("# ")
                .define('#', Items.BIRCH_PLANKS)
                .unlockedBy(Items.BIRCH_PLANKS)
                .build();

        shaped()
                .category(RecipeCategory.DECORATIONS)
                .result(ModBlocks.JUNGLE_FLOORBOARDS.asItem(), 3)
                .pattern(" #")
                .pattern("# ")
                .define('#', Items.JUNGLE_PLANKS)
                .unlockedBy(Items.JUNGLE_PLANKS)
                .build();

        shaped()
                .category(RecipeCategory.DECORATIONS)
                .result(ModBlocks.ACACIA_FLOORBOARDS.asItem(), 3)
                .pattern(" #")
                .pattern("# ")
                .define('#', Items.ACACIA_PLANKS)
                .unlockedBy(Items.ACACIA_PLANKS)
                .build();

        shaped()
                .category(RecipeCategory.DECORATIONS)
                .result(ModBlocks.CRIMSON_FLOORBOARDS.asItem(), 3)
                .pattern(" #")
                .pattern("# ")
                .define('#', Items.CRIMSON_PLANKS)
                .unlockedBy(Items.CRIMSON_PLANKS)
                .build();

        shaped()
                .category(RecipeCategory.DECORATIONS)
                .result(ModBlocks.WARPED_FLOORBOARDS.asItem(), 3)
                .pattern(" #")
                .pattern("# ")
                .define('#', Items.WARPED_PLANKS)
                .unlockedBy(Items.WARPED_PLANKS)
                .build();

        shaped()
                .category(RecipeCategory.DECORATIONS)
                .result(ModBlocks.BAMBOO_FLOORBOARDS.asItem(), 3)
                .pattern(" #")
                .pattern("# ")
                .define('#', Items.BAMBOO_PLANKS)
                .unlockedBy(Items.BAMBOO_PLANKS)
                .build();

        shaped()
                .category(RecipeCategory.DECORATIONS)
                .result(ModBlocks.DARK_OAK_FLOORBOARDS.asItem(), 3)
                .pattern(" #")
                .pattern("# ")
                .define('#', Items.DARK_OAK_PLANKS)
                .unlockedBy(Items.DARK_OAK_PLANKS)
                .build();

        shaped()
                .category(RecipeCategory.DECORATIONS)
                .result(ModBlocks.MANGROVE_FLOORBOARDS.asItem(), 3)
                .pattern(" #")
                .pattern("# ")
                .define('#', Items.MANGROVE_PLANKS)
                .unlockedBy(Items.MANGROVE_PLANKS)
                .build();

        shaped()
                .category(RecipeCategory.DECORATIONS)
                .result(ModBlocks.PALE_OAK_FLOORBOARDS.asItem(), 3)
                .pattern(" #")
                .pattern("# ")
                .define('#', Items.PALE_OAK_PLANKS)
                .unlockedBy(Items.PALE_OAK_PLANKS)
                .build();

        shaped()
                .category(RecipeCategory.DECORATIONS)
                .result(ModBlocks.CHERRY_FLOORBOARDS.asItem(), 3)
                .pattern(" #")
                .pattern("# ")
                .define('#', Items.CHERRY_PLANKS)
                .unlockedBy(Items.CHERRY_PLANKS)
                .build();

        shaped()
                .category(RecipeCategory.DECORATIONS)
                .result(ModBlocks.POPLAR_FLOORBOARDS.asItem(), 3)
                .pattern(" #")
                .pattern("# ")
                .define('#', Items.POPLAR_PLANKS)
                .unlockedBy(Items.POPLAR_PLANKS)
                .build();


        shapeless()
                .category(RecipeCategory.MISC)
                .result(ModBlocks.CHISELED_ANCIENT_BRICKS.asItem(), 1)
                .requires(ModItems.ANCIENT_FRAGMENT_ARMOR.asItem(), 1)
                .requires(ModBlocks.ANCIENT_BRICKS.asItem(), 1)
                .unlockedBy(ModBlocks.ANCIENT_BRICKS)
                .build();


        shapeless()
                .category(RecipeCategory.MISC)
                .result(Items.DYE.pick(DyeColor.BLACK), 33)
                .requires(Items.DYE.pick(DyeColor.BLACK), 1)
                .requires(ModItems.TINCTORIA_BULB_RAINBOW.asItem(), 1)
                .unlockedBy(Items.DYE.pick(DyeColor.BLACK))
                .id("prismatic").build();

        shapeless()
                .category(RecipeCategory.MISC)
                .result(Items.DYE.pick(DyeColor.BLUE), 33)
                .requires(Items.DYE.pick(DyeColor.BLUE), 1)
                .requires(ModItems.TINCTORIA_BULB_RAINBOW.asItem(), 1)
                .unlockedBy(Items.DYE.pick(DyeColor.BLUE))
                .id("prismatic").build();

        shapeless()
                .category(RecipeCategory.MISC)
                .result(Items.DYE.pick(DyeColor.BROWN), 33)
                .requires(Items.DYE.pick(DyeColor.BROWN), 1)
                .requires(ModItems.TINCTORIA_BULB_RAINBOW.asItem(), 1)
                .unlockedBy(Items.DYE.pick(DyeColor.BROWN))
                .id("prismatic").build();

        shapeless()
                .category(RecipeCategory.MISC)
                .result(Items.DYE.pick(DyeColor.CYAN), 33)
                .requires(Items.DYE.pick(DyeColor.CYAN), 1)
                .requires(ModItems.TINCTORIA_BULB_RAINBOW.asItem(), 1)
                .unlockedBy(Items.DYE.pick(DyeColor.CYAN))
                .id("prismatic").build();

        shapeless()
                .category(RecipeCategory.MISC)
                .result(Items.DYE.pick(DyeColor.GRAY), 33)
                .requires(Items.DYE.pick(DyeColor.GRAY), 1)
                .requires(ModItems.TINCTORIA_BULB_RAINBOW.asItem(), 1)
                .unlockedBy(Items.DYE.pick(DyeColor.GRAY))
                .id("prismatic").build();

        shapeless()
                .category(RecipeCategory.MISC)
                .result(Items.DYE.pick(DyeColor.GREEN), 33)
                .requires(Items.DYE.pick(DyeColor.GREEN), 1)
                .requires(ModItems.TINCTORIA_BULB_RAINBOW.asItem(), 1)
                .unlockedBy(Items.DYE.pick(DyeColor.GREEN))
                .id("prismatic").build();

        shapeless()
                .category(RecipeCategory.MISC)
                .result(Items.DYE.pick(DyeColor.LIGHT_BLUE), 33)
                .requires(Items.DYE.pick(DyeColor.LIGHT_BLUE), 1)
                .requires(ModItems.TINCTORIA_BULB_RAINBOW.asItem(), 1)
                .unlockedBy(Items.DYE.pick(DyeColor.LIGHT_BLUE))
                .id("prismatic").build();

        shapeless()
                .category(RecipeCategory.MISC)
                .result(Items.DYE.pick(DyeColor.LIGHT_GRAY), 33)
                .requires(Items.DYE.pick(DyeColor.LIGHT_GRAY), 1)
                .requires(ModItems.TINCTORIA_BULB_RAINBOW.asItem(), 1)
                .unlockedBy(Items.DYE.pick(DyeColor.LIGHT_GRAY))
                .id("prismatic").build();

        shapeless()
                .category(RecipeCategory.MISC)
                .result(Items.DYE.pick(DyeColor.LIME), 33)
                .requires(Items.DYE.pick(DyeColor.LIME), 1)
                .requires(ModItems.TINCTORIA_BULB_RAINBOW.asItem(), 1)
                .unlockedBy(Items.DYE.pick(DyeColor.LIME))
                .id("prismatic").build();

        shapeless()
                .category(RecipeCategory.MISC)
                .result(Items.DYE.pick(DyeColor.MAGENTA), 33)
                .requires(Items.DYE.pick(DyeColor.MAGENTA), 1)
                .requires(ModItems.TINCTORIA_BULB_RAINBOW.asItem(), 1)
                .unlockedBy(Items.DYE.pick(DyeColor.MAGENTA))
                .id("prismatic").build();

        shapeless()
                .category(RecipeCategory.MISC)
                .result(Items.DYE.pick(DyeColor.ORANGE), 33)
                .requires(Items.DYE.pick(DyeColor.ORANGE), 1)
                .requires(ModItems.TINCTORIA_BULB_RAINBOW.asItem(), 1)
                .unlockedBy(Items.DYE.pick(DyeColor.ORANGE))
                .id("prismatic").build();

        shapeless()
                .category(RecipeCategory.MISC)
                .result(Items.DYE.pick(DyeColor.PINK), 33)
                .requires(Items.DYE.pick(DyeColor.PINK), 1)
                .requires(ModItems.TINCTORIA_BULB_RAINBOW.asItem(), 1)
                .unlockedBy(Items.DYE.pick(DyeColor.PINK))
                .id("prismatic").build();

        shapeless()
                .category(RecipeCategory.MISC)
                .result(Items.DYE.pick(DyeColor.PURPLE), 33)
                .requires(Items.DYE.pick(DyeColor.PURPLE), 1)
                .requires(ModItems.TINCTORIA_BULB_RAINBOW.asItem(), 1)
                .unlockedBy(Items.DYE.pick(DyeColor.PURPLE))
                .id("prismatic").build();

        shapeless()
                .category(RecipeCategory.MISC)
                .result(Items.DYE.pick(DyeColor.RED), 33)
                .requires(Items.DYE.pick(DyeColor.RED), 1)
                .requires(ModItems.TINCTORIA_BULB_RAINBOW.asItem(), 1)
                .unlockedBy(Items.DYE.pick(DyeColor.RED))
                .id("prismatic").build();

        shapeless()
                .category(RecipeCategory.MISC)
                .result(Items.DYE.pick(DyeColor.WHITE), 33)
                .requires(Items.DYE.pick(DyeColor.WHITE), 1)
                .requires(ModItems.TINCTORIA_BULB_RAINBOW.asItem(), 1)
                .unlockedBy(Items.DYE.pick(DyeColor.WHITE))
                .id("prismatic").build();

        shapeless()
                .category(RecipeCategory.MISC)
                .result(Items.DYE.pick(DyeColor.YELLOW), 33)
                .requires(Items.DYE.pick(DyeColor.YELLOW), 1)
                .requires(ModItems.TINCTORIA_BULB_RAINBOW.asItem(), 1)
                .unlockedBy(Items.DYE.pick(DyeColor.YELLOW))
                .id("prismatic").build();


        foodSuite().ingredient(ModItems.RAW_CHEVON).result(ModItems.COOKED_CHEVON).build();

        oreSuite().ingredient(ModItems.SMOKY_IRON_NUGGET).result(Items.IRON_NUGGET).id("from_smoky").build();

        shaped()
                .category(RecipeCategory.TOOLS)
                .result(ModBlocks.ACCUMULATOR.asItem(), 1)
                .pattern("###")
                .pattern("#C#")
                .pattern("###")
                .define('#', Items.COPPER_BLOCK.weathering().oxidized())
                .define('C', Items.HEAVY_CORE)
                .unlockedBy(Items.HEAVY_CORE)
                .build();

        shapeless()
                .category(RecipeCategory.TOOLS)
                .result(ModBlocks.ACCUMULATOR.asItem(), 1)
                .requires(ModBlocks.BROKEN_ACCUMULATOR.asItem(), 1)
                .requires(Items.HEAVY_CORE, 1)
                .unlockedBy(ModBlocks.BROKEN_ACCUMULATOR.asItem())
                .id("repair").build();


        shapeless()
                .category(RecipeCategory.TOOLS)
                .result(ModItems.CHALK.asItem(), 1)
                .requires(Blocks.CALCITE.asItem(), 1)
                .unlockedBy(Blocks.CALCITE.asItem())
                .build();


        shaped()
                .category(RecipeCategory.REDSTONE)
                .result(ModBlocks.COPPER_EVALUATOR.asItem(), 1)
                .pattern("#R#")
                .pattern("DDD")
                .pattern("#R#")
                .define('#', Items.CUT_COPPER.weathering().unaffected())
                .define('D', ModItems.COPPER_TUBE)
                .define('R', Items.REDSTONE)
                .unlockedBy(ModItems.COPPER_TUBE)
                .build();

        shaped()
                .category(RecipeCategory.REDSTONE)
                .result(ModBlocks.COPPER_CELL.asItem(), 1)
                .pattern("#R#")
                .pattern("RDR")
                .pattern("#R#")
                .define('#', ModBlocks.COPPER_EVALUATOR.asItem())
                .define('D', ModItems.COPPER_TUBE)
                .define('R', Items.REDSTONE)
                .unlockedBy(ModBlocks.COPPER_EVALUATOR.asItem())
                .build();

        shaped()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModBlocks.HAMMERBLEND_DOOR.asItem(), 3)
                .pattern("F")
                .pattern("F")
                .define('F', ModBlocks.HAMMERBLEND.asItem())
                .unlockedBy(ModBlocks.HAMMERBLEND.asItem())
                .build();
        shaped()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModBlocks.HAMMERBLEND_TRAPDOOR.asItem(), 2)
                .pattern("FF")
                .define('F', ModBlocks.HAMMERBLEND.asItem())
                .unlockedBy(ModBlocks.HAMMERBLEND.asItem())
                .build();

        shaped()
                .category(RecipeCategory.MISC)
                .result(Items.IRON_INGOT, 6)
                .pattern("SSS")
                .pattern("SIS")
                .pattern("SSS")
                .define('S', ModItems.SMOKY_IRON_NUGGET)
                .define('I', Items.IRON_INGOT)
                .unlockedBy(ModItems.SMOKY_IRON_NUGGET)
                .id("from_smoky").build();


        shaped()
                .category(RecipeCategory.MISC)
                .result(ModBlocks.SMOKY_IRON_BLOCK.asItem(), 1)
                .pattern("SSS")
                .pattern("SSS")
                .pattern("SSS")
                .define('S', ModItems.SMOKY_IRON_NUGGET)
                .unlockedBy(ModItems.SMOKY_IRON_NUGGET)
                .build();

        shaped()
                .category(RecipeCategory.REDSTONE)
                .result(ModBlocks.COPPER_ROUTER.asItem(), 1)
                .pattern("RDR")
                .pattern("CCC")
                .define('C', Items.COPPER_INGOT)
                .define('R', Items.REDSTONE)
                .define('D', ModItems.COPPER_TUBE)
                .unlockedBy(ModItems.COPPER_TUBE)
                .build();

        shaped()
                .category(RecipeCategory.REDSTONE)
                .result(ModBlocks.COPPER_MODULATOR.asItem(), 1)
                .pattern("DDD")
                .pattern("CCC")
                .define('C', Items.COPPER_INGOT)
                .define('D', ModItems.COPPER_TUBE)
                .unlockedBy(ModItems.COPPER_TUBE)
                .build();


        shaped()
                .category(RecipeCategory.REDSTONE)
                .result(ModItems.COPPER_TUBE, 3)
                .pattern("CCC")
                .pattern("GRQ")
                .pattern("CCC")
                .define('C', Items.COPPER_INGOT)
                .define('R', Items.REDSTONE)
                .define('G', Items.GLOWSTONE_DUST)
                .define('Q', Items.QUARTZ)
                .unlockedBy(Items.COPPER_INGOT)
                .id("1").build();


        shaped()
                .category(RecipeCategory.REDSTONE)
                .result(ModItems.COPPER_TUBE, 3)
                .pattern("CCC")
                .pattern("GQR")
                .pattern("CCC")
                .define('C', Items.COPPER_INGOT)
                .define('R', Items.REDSTONE)
                .define('G', Items.GLOWSTONE_DUST)
                .define('Q', Items.QUARTZ)
                .unlockedBy(Items.COPPER_INGOT)
                .id("2").build();


        shaped()
                .category(RecipeCategory.REDSTONE)
                .result(ModItems.COPPER_TUBE, 3)
                .pattern("CCC")
                .pattern("RGQ")
                .pattern("CCC")
                .define('C', Items.COPPER_INGOT)
                .define('R', Items.REDSTONE)
                .define('G', Items.GLOWSTONE_DUST)
                .define('Q', Items.QUARTZ)
                .unlockedBy(Items.COPPER_INGOT)
                .id("3").build();


        shaped()
                .category(RecipeCategory.REDSTONE)
                .result(ModItems.COPPER_TUBE, 3)
                .pattern("CCC")
                .pattern("RQG")
                .pattern("CCC")
                .define('C', Items.COPPER_INGOT)
                .define('R', Items.REDSTONE)
                .define('G', Items.GLOWSTONE_DUST)
                .define('Q', Items.QUARTZ)
                .unlockedBy(Items.COPPER_INGOT)
                .id("4").build();


        shaped()
                .category(RecipeCategory.REDSTONE)
                .result(ModItems.COPPER_TUBE, 3)
                .pattern("CCC")
                .pattern("QGR")
                .pattern("CCC")
                .define('C', Items.COPPER_INGOT)
                .define('R', Items.REDSTONE)
                .define('G', Items.GLOWSTONE_DUST)
                .define('Q', Items.QUARTZ)
                .unlockedBy(Items.COPPER_INGOT)
                .id("5").build();


        shaped()
                .category(RecipeCategory.REDSTONE)
                .result(ModItems.COPPER_TUBE, 3)
                .pattern("CCC")
                .pattern("QRG")
                .pattern("CCC")
                .define('C', Items.COPPER_INGOT)
                .define('R', Items.REDSTONE)
                .define('G', Items.GLOWSTONE_DUST)
                .define('Q', Items.QUARTZ)
                .unlockedBy(Items.COPPER_INGOT)
                .id("6").build();

        shapeless()
                .category(RecipeCategory.MISC)
                .result(ModItems.SMOKY_IRON_NUGGET.asItem(), 9)
                .requires(ModBlocks.SMOKY_IRON_BLOCK.asItem(), 1)
                .unlockedBy(ModBlocks.SMOKY_IRON_BLOCK)
                .build();

        shapeless()
                .category(RecipeCategory.MISC)
                .result(ModBlocks.GRAPEVINE.asItem(), 1)
                .requires(ModItems.GRAPES.asItem(), 1)
                .unlockedBy(ModItems.GRAPES)
                .build();

        shapeless()
                .category(RecipeCategory.TOOLS)
                .result(ModItems.GLOWCHALK.asItem(), 1)
                .requires(ModItems.CHALK.asItem(), 1)
                .requires(Items.GLOW_INK_SAC, 1)
                .unlockedBy(ModItems.CHALK)
                .build();

        shapeless()
                .category(RecipeCategory.TOOLS)
                .result(ModItems.GLOWCHALK.asItem(), 1)
                .requires(Items.CALCITE, 1)
                .requires(Items.GLOW_INK_SAC, 1)
                .unlockedBy(Items.CALCITE)
                .id("from_calcite").build();

        shaped()
                .category(RecipeCategory.TOOLS)
                .result(ModItems.CLIMBING_PICK.asItem(), 1)
                .pattern("CCC")
                .pattern(" W ")
                .pattern("S  ")
                .define('C', Items.COPPER_INGOT)
                .define('W', Items.WOOL.pick(DyeColor.WHITE))
                .define('S', Items.STICK)
                .unlockedBy(Items.COPPER_INGOT)
                .build();

        shapeless()
                .category(RecipeCategory.MISC)
                .result(ModItems.SOUL_POWDER_DUST, 51)
                .requires(Blocks.SOUL_SAND, 1)
                .unlockedBy(Blocks.SOUL_SAND)
                .build();


        shapeless()
                .category(RecipeCategory.MISC)
                .result(ModItems.SOUL_POWDER_DUST, 51)
                .requires(Blocks.SOUL_SOIL, 1)
                .unlockedBy(Blocks.SOUL_SOIL)
                .id("from_soil").build();


        shapeless()
                .category(RecipeCategory.MISC)
                .result(ModItems.SOUL_POWDER_CLUMP, 1)
                .requires(ModItems.SOUL_POWDER_DUST, 9)
                .unlockedBy(ModItems.SOUL_POWDER_DUST)
                .build();


        shapeless()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModBlocks.SOUL_POWDER.asItem(), 1)
                .requires(ModItems.SOUL_POWDER_DUST, 8)
                .requires(ModItems.SOUL_POWDER_CLUMP, 1)
                .unlockedBy(ModItems.SOUL_POWDER_DUST)
                .build();


        shaped()
                .category(RecipeCategory.TOOLS)
                .result(ModBlocks.SOULSTONE.asItem(), 1)
                .pattern("CC")
                .pattern("CC")
                .define('C', ModItems.SOUL_POWDER_CLUMP)
                .unlockedBy(ModItems.SOUL_POWDER_DUST)
                .build();

        shaped()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModBlocks.SOULSTONE_BRICKS.asItem(), 4)
                .pattern("CC")
                .pattern("CC")
                .define('C', ModBlocks.SOULSTONE.asItem())
                .unlockedBy(ModBlocks.SOULSTONE.asItem())
                .andStonecutting()
                .build();

        shaped()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModBlocks.CHISELED_SOULSTONE_BRICKS.asItem(), 1)
                .pattern("SSS")
                .pattern("SRS")
                .pattern("SSS")
                .define('S', ModItems.SOUL_POWDER_DUST)
                .define('R', ModBlocks.SOULSTONE_BRICKS.asItem())
                .unlockedBy(ModBlocks.SOULSTONE_BRICKS.asItem())
                .build();


        shaped()
                .category(RecipeCategory.MISC)
                .result(ModBlocks.EMPTY_FIREFLY_JAR.asItem(), 1)
                .pattern("SBS")
                .pattern("GLG")
                .pattern(" G ")
                .define('S', Items.STICK)
                .define('B', ItemTags.WOODEN_BUTTONS)
                .define('G', Items.GLASS)
                .define('L', Items.GLOW_LICHEN)
                .unlockedBy(Items.GLOW_LICHEN)
                .build();


        shapeless()
                .category(RecipeCategory.MISC)
                .result(ModItems.POWDERED_SHULKER_SHELL, 4)
                .requires(Items.SHULKER_SHELL, 1)
                .unlockedBy(Items.SHULKER_SHELL)
                .build();


        shaped()
                .category(RecipeCategory.REDSTONE)
                .result(ModBlocks.COPPER_RANDOMIZER.asItem(), 1)
                .pattern("CRC")
                .pattern("RTR")
                .pattern("CCC")
                .define('C', Items.CUT_COPPER.weathering().unaffected())
                .define('R', Items.REDSTONE)
                .define('T', ModItems.COPPER_TUBE)
                .unlockedBy(ModItems.COPPER_TUBE)
                .build();


        foodSuite()
                .ingredient(ModItems.HOGLIN_SHANK)
                .result(ModItems.COOKED_HOGLIN_SHANK)
                .build();




        shaped()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModBlocks.FLAGSTONE.asItem(), 2)
                .pattern("S")
                .pattern("S")
                .define('S', Items.COBBLESTONE)
                .unlockedBy(Items.COBBLESTONE)
                .andStonecutting()
                .build();

        shaped()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModBlocks.SANDSTONE_FLAGSTONE.asItem(), 2)
                .pattern("S")
                .pattern("S")
                .define('S', Items.SANDSTONE)
                .unlockedBy(Items.SANDSTONE)
                .andStonecutting()
                .build();


        shaped()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModBlocks.RED_SANDSTONE_FLAGSTONE.asItem(), 2)
                .pattern("S")
                .pattern("S")
                .define('S', Items.RED_SANDSTONE)
                .unlockedBy(Items.RED_SANDSTONE)
                .andStonecutting()
                .build();

        shaped()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModBlocks.DEEPSLATE_FLAGSTONE.asItem(), 2)
                .pattern("S")
                .pattern("S")
                .define('S', Items.COBBLED_DEEPSLATE)
                .unlockedBy(Items.COBBLED_DEEPSLATE)
                .andStonecutting()
                .build();


        shaped()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModBlocks.NETHERRACK_FLAGSTONE.asItem(), 2)
                .pattern("S")
                .pattern("S")
                .define('S', Items.NETHERRACK)
                .unlockedBy(Items.NETHERRACK)
                .andStonecutting()
                .build();


        shaped()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModBlocks.BLACKSTONE_FLAGSTONE.asItem(), 2)
                .pattern("S")
                .pattern("S")
                .define('S', Items.BLACKSTONE)
                .unlockedBy(Items.BLACKSTONE)
                .andStonecutting()
                .build();

        shaped()
                .category(RecipeCategory.TOOLS)
                .result(ModBlocks.SNAULT.asItem(), 1)
                .pattern("C")
                .pattern("S")
                .pattern("C")
                .define('C', Items.BARREL)
                .define('S', ModBlocks.SNAIL_SHELL.asItem())
                .unlockedBy(ModBlocks.SNAIL_SHELL.asItem())
                .build();


        shaped()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModBlocks.SNAIL_SHELL.asItem(), 1)
                .pattern("SSS")
                .pattern("S S")
                .pattern("SSS")
                .define('S', ModItems.SNAIL_SHELL_SHARD)
                .unlockedBy(ModItems.SNAIL_SHELL_SHARD)
                .build();


        shaped()
                .category(RecipeCategory.TOOLS)
                .result(ModItems.SULFUR_BALL.get(), 1)
                .pattern(" S ")
                .pattern("SPS")
                .pattern(" S ")
                .define('S', Items.SLIME_BALL)
                .define('P', Items.POTENT_SULFUR)
                .unlockedBy(Items.POTENT_SULFUR)
                .build();

        shapeless()
                .category(RecipeCategory.TOOLS)
                .result(ModItems.BOUNCING_BALL.get(), 1)
                .requires(ModItems.SULFUR_BALL.asItem(), 1)
                .requires(Items.GLOW_INK_SAC, 1)
                .unlockedBy(ModItems.SULFUR_BALL)
                .build();


        shapeless()
                .result(Items.GUNPOWDER, 6)
                .requires(Items.CHARCOAL, 3)
                .requires(ModBlocks.SALT_DUST, 3)
                .requires(Blocks.POTENT_SULFUR, 3)
                .unlockedBy(Items.POTENT_SULFUR)
                .id("sulfur_bulk_large")
                .build();


        shapeless()
                .result(Items.GUNPOWDER, 4)
                .requires(Items.CHARCOAL, 2)
                .requires(ModBlocks.SALT_DUST, 2)
                .requires(Blocks.POTENT_SULFUR, 2)
                .unlockedBy(Items.POTENT_SULFUR)
                .id("sulfur_bulk")
                .build();

        shapeless()
                .result(Items.GUNPOWDER, 2)
                .requires(Items.CHARCOAL)
                .requires(ModBlocks.SALT_DUST)
                .requires(Blocks.POTENT_SULFUR)
                .unlockedBy(Items.POTENT_SULFUR)
                .id("sulfur")
                .build();

        shapeless()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModItems.TILE, 2)
                .requires(Items.BRICK, 1)
                .unlockedBy(Items.BRICK)
                .andStonecutting()
                .build();


        shapeless()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModItems.STONE_TILE, 4)
                .requires(Items.SMOOTH_STONE, 1)
                .unlockedBy(Items.SMOOTH_STONE)
                .andStonecutting()
                .build();

        shapeless()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModItems.DIORITE_TILE, 4)
                .requires(Items.POLISHED_DIORITE, 1)
                .unlockedBy(Items.POLISHED_DIORITE)
                .andStonecutting()
                .build();

        shapeless()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModItems.TUFF_TILE, 4)
                .requires(Items.POLISHED_TUFF, 1)
                .unlockedBy(Items.POLISHED_TUFF)
                .andStonecutting()
                .build();

        shapeless()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModItems.ANDESITE_TILE, 4)
                .requires(Items.POLISHED_ANDESITE, 1)
                .unlockedBy(Items.POLISHED_ANDESITE)
                .andStonecutting()
                .build();

        shapeless()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModItems.GRANITE_TILE, 4)
                .requires(Items.POLISHED_GRANITE, 1)
                .unlockedBy(Items.POLISHED_GRANITE)
                .andStonecutting()
                .build();

        shapeless()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModItems.DEEPSLATE_TILE, 4)
                .requires(Items.POLISHED_DEEPSLATE, 1)
                .unlockedBy(Items.POLISHED_DEEPSLATE)
                .andStonecutting()
                .build();

        shapeless()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModItems.QUARTZ_TILE, 4)
                .requires(Items.SMOOTH_QUARTZ, 1)
                .unlockedBy(Items.SMOOTH_QUARTZ)
                .andStonecutting()
                .build();

        shapeless()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModItems.BLACKSTONE_TILE, 4)
                .requires(Items.POLISHED_BLACKSTONE, 1)
                .unlockedBy(Items.POLISHED_BLACKSTONE)
                .andStonecutting()
                .build();

        shapeless()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModItems.SANDSTONE_TILE, 4)
                .requires(Items.SMOOTH_SANDSTONE, 1)
                .unlockedBy(Items.SMOOTH_SANDSTONE)
                .andStonecutting()
                .build();

        shapeless()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModItems.RED_SANDSTONE_TILE, 4)
                .requires(Items.SMOOTH_RED_SANDSTONE, 1)
                .unlockedBy(Items.SMOOTH_RED_SANDSTONE)
                .andStonecutting()
                .build();

        shapeless()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModItems.TERRACOTTA_TILE, 4)
                .requires(Items.TERRACOTTA, 1)
                .unlockedBy(Items.TERRACOTTA)
                .andStonecutting()
                .build();

        shapeless()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModItems.WHITE_TERRACOTTA_TILE, 4)
                .requires(Items.DYED_TERRACOTTA.pick(DyeColor.WHITE), 1)
                .unlockedBy(Items.DYED_TERRACOTTA.pick(DyeColor.WHITE))
                .andStonecutting()
                .build();

        shapeless()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModItems.LIGHT_GRAY_TERRACOTTA_TILE, 4)
                .requires(Items.DYED_TERRACOTTA.pick(DyeColor.LIGHT_GRAY), 1)
                .unlockedBy(Items.DYED_TERRACOTTA.pick(DyeColor.LIGHT_GRAY))
                .andStonecutting()
                .build();

        shapeless()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModItems.GRAY_TERRACOTTA_TILE, 4)
                .requires(Items.DYED_TERRACOTTA.pick(DyeColor.GRAY), 1)
                .unlockedBy(Items.DYED_TERRACOTTA.pick(DyeColor.GRAY))
                .andStonecutting()
                .build();

        shapeless()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModItems.BLACK_TERRACOTTA_TILE, 4)
                .requires(Items.DYED_TERRACOTTA.pick(DyeColor.BLACK), 1)
                .unlockedBy(Items.DYED_TERRACOTTA.pick(DyeColor.BLACK))
                .andStonecutting()
                .build();

        shapeless()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModItems.BROWN_TERRACOTTA_TILE, 4)
                .requires(Items.DYED_TERRACOTTA.pick(DyeColor.BROWN), 1)
                .unlockedBy(Items.DYED_TERRACOTTA.pick(DyeColor.BROWN))
                .andStonecutting()
                .build();

        shapeless()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModItems.RED_TERRACOTTA_TILE, 4)
                .requires(Items.DYED_TERRACOTTA.pick(DyeColor.RED), 1)
                .unlockedBy(Items.DYED_TERRACOTTA.pick(DyeColor.RED))
                .andStonecutting()
                .build();

        shapeless()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModItems.ORANGE_TERRACOTTA_TILE, 4)
                .requires(Items.DYED_TERRACOTTA.pick(DyeColor.ORANGE), 1)
                .unlockedBy(Items.DYED_TERRACOTTA.pick(DyeColor.ORANGE))
                .andStonecutting()
                .build();

        shapeless()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModItems.YELLOW_TERRACOTTA_TILE, 4)
                .requires(Items.DYED_TERRACOTTA.pick(DyeColor.YELLOW), 1)
                .unlockedBy(Items.DYED_TERRACOTTA.pick(DyeColor.YELLOW))
                .andStonecutting()
                .build();

        shapeless()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModItems.LIME_TERRACOTTA_TILE, 4)
                .requires(Items.DYED_TERRACOTTA.pick(DyeColor.LIME), 1)
                .unlockedBy(Items.DYED_TERRACOTTA.pick(DyeColor.LIME))
                .andStonecutting()
                .build();

        shapeless()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModItems.GREEN_TERRACOTTA_TILE, 4)
                .requires(Items.DYED_TERRACOTTA.pick(DyeColor.GREEN), 1)
                .unlockedBy(Items.DYED_TERRACOTTA.pick(DyeColor.GREEN))
                .andStonecutting()
                .build();

        shapeless()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModItems.CYAN_TERRACOTTA_TILE, 4)
                .requires(Items.DYED_TERRACOTTA.pick(DyeColor.CYAN), 1)
                .unlockedBy(Items.DYED_TERRACOTTA.pick(DyeColor.CYAN))
                .andStonecutting()
                .build();

        shapeless()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModItems.LIGHT_BLUE_TERRACOTTA_TILE, 4)
                .requires(Items.DYED_TERRACOTTA.pick(DyeColor.LIGHT_BLUE), 1)
                .unlockedBy(Items.DYED_TERRACOTTA.pick(DyeColor.LIGHT_BLUE))
                .andStonecutting()
                .build();

        shapeless()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModItems.BLUE_TERRACOTTA_TILE, 4)
                .requires(Items.DYED_TERRACOTTA.pick(DyeColor.BLUE), 1)
                .unlockedBy(Items.DYED_TERRACOTTA.pick(DyeColor.BLUE))
                .andStonecutting()
                .build();

        shapeless()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModItems.PURPLE_TERRACOTTA_TILE, 4)
                .requires(Items.DYED_TERRACOTTA.pick(DyeColor.PURPLE), 1)
                .unlockedBy(Items.DYED_TERRACOTTA.pick(DyeColor.PURPLE))
                .andStonecutting()
                .build();

        shapeless()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModItems.MAGENTA_TERRACOTTA_TILE, 4)
                .requires(Items.DYED_TERRACOTTA.pick(DyeColor.MAGENTA), 1)
                .unlockedBy(Items.DYED_TERRACOTTA.pick(DyeColor.MAGENTA))
                .andStonecutting()
                .build();

        shapeless()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModItems.PINK_TERRACOTTA_TILE, 4)
                .requires(Items.DYED_TERRACOTTA.pick(DyeColor.PINK), 1)
                .unlockedBy(Items.DYED_TERRACOTTA.pick(DyeColor.PINK))
                .andStonecutting()
                .build();

        for (TileDefinition tile : TileDefinition.ALL) {
            shapeless()
                    .category(RecipeCategory.BUILDING_BLOCKS)
                    .result(tile.getItem(), 4)
                    .requires(tile.getIngredient(), 1)
                    .unlockedBy(tile.getIngredient())
                    .andStonecutting()
                    .build();
        }

        ModItems.COPPER_TILES.zipUnwaxedWaxed((t, w) -> shapeless()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .id("from_honeycomb")
                .result(w)
                .requires(t, 1)
                .requires(Items.HONEYCOMB, 1)
                .unlockedBy(t)
                .build());


        shaped()
                .category(RecipeCategory.FOOD)
                .result(ModBlocks.CASK.asItem(), 1)
                .pattern(" bN")
                .pattern("bBb")
                .pattern(" b ")
                .define('N', Tags.Items.NUGGETS_IRON)
                .define('b', ItemTags.WOODEN_BUTTONS)
                .define('B', Tags.BlockItems.BARRELS.item())
                .unlockedBy(Tags.BlockItems.BARRELS.item())
                .build();


        shaped()
                .category(RecipeCategory.REDSTONE)
                .result(ModBlocks.COPPER_RELAY.asItem(), 3)
                .pattern("RRR")
                .pattern("TCT")
                .define('T', ModItems.COPPER_TUBE.asItem())
                .define('C', Items.COPPER_INGOT)
                .define('R', Items.REDSTONE)
                .unlockedBy(ModItems.COPPER_TUBE.asItem())
                .build();


        shaped()
                .category(RecipeCategory.TOOLS)
                .result(ModItems.CROOK.asItem(), 1)
                .pattern(" //")
                .pattern(" / ")
                .pattern("/  ")
                .define('/', Items.STICK)
                .unlockedBy(Items.STICK)
                .build();


        shaped()
                .category(RecipeCategory.TOOLS)
                .result(ModItems.CROOK.asItem(), 1)
                .pattern("  /")
                .pattern(" //")
                .pattern("/  ")
                .define('/', Items.STICK)
                .unlockedBy(Items.STICK)
                .id("alt").build();


        shaped()
                .category(RecipeCategory.REDSTONE)
                .result(ModBlocks.POWDER_KEG.asItem(), 1)
                .pattern("S")
                .pattern("B")
                .define('S', Items.STRING)
                .define('B', Items.BARREL)
                .unlockedBy(Items.GUNPOWDER)
                .build();

        shaped()
                .category(RecipeCategory.MISC)
                .result(ModBlocks.SALT_BLOCK.asItem(), 1)
                .pattern("SSS")
                .pattern("SSS")
                .pattern("SSS")
                .define('S', ModBlocks.SALT_DUST.asItem())
                .unlockedBy(ModBlocks.SALT_DUST.asItem())
                .build();


        shapeless()
                .category(RecipeCategory.MISC)
                .result(ModBlocks.SALT_DUST, 9)
                .requires(ModBlocks.SALT_BLOCK.asItem(), 1)
                .unlockedBy(ModBlocks.SALT_BLOCK)
                .build();


        shapeless()
                .result(ModBlocks.RAW_HAMMERBLEND)
                .requires(Items.COAL, 3)
                .requires(Tags.Items.RAW_MATERIALS_COPPER, 3)
                .requires(Tags.Items.RAW_MATERIALS_IRON, 3)
                .unlockedBy(Tags.Items.RAW_MATERIALS_IRON)
                .build();


        shapeless()
                .result(ModBlocks.RAW_HAMMERBLEND, 3)
                .requires(Tags.BlockItems.STORAGE_BLOCKS_COAL.item())
                .requires(Tags.BlockItems.STORAGE_BLOCKS_RAW_COPPER.item())
                .requires(Tags.BlockItems.STORAGE_BLOCKS_RAW_IRON.item())
                .unlockedBy(Tags.Items.RAW_MATERIALS_IRON)
                .id("bulk_small")
                .build();


        shapeless()
                .result(ModBlocks.RAW_HAMMERBLEND, 6)
                .requires(Tags.BlockItems.STORAGE_BLOCKS_COAL.item(), 2)
                .requires(Tags.BlockItems.STORAGE_BLOCKS_RAW_COPPER.item(), 2)
                .requires(Tags.BlockItems.STORAGE_BLOCKS_RAW_IRON.item(), 2)
                .unlockedBy(Tags.Items.RAW_MATERIALS_IRON)
                .id("bulk_medium")
                .build();

        shapeless()
                .result(ModBlocks.RAW_HAMMERBLEND, 9)
                .requires(Tags.BlockItems.STORAGE_BLOCKS_COAL.item(), 3)
                .requires(Tags.BlockItems.STORAGE_BLOCKS_RAW_COPPER.item(), 3)
                .requires(Tags.BlockItems.STORAGE_BLOCKS_RAW_IRON.item(), 3)
                .unlockedBy(Tags.Items.RAW_MATERIALS_IRON)
                .id("bulk_large")
                .build();





        shaped()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModBlocks.BLAST_CORE.asItem(), 1)
                .pattern("III")
                .pattern("IBI")
                .pattern("DDD")
                .define('B', Items.BLAST_FURNACE)
                .define('I', Tags.BlockItems.STORAGE_BLOCKS_IRON.item())
                .define('D', Items.POLISHED_DEEPSLATE)
                .unlockedBy(Items.BLAST_FURNACE)
                .build();


        shaped()
                .category(RecipeCategory.BUILDING_BLOCKS)
                .result(ModBlocks.BLAST_CRUCIBLE.asItem(), 1)
                .pattern("DSD")
                .pattern("D D")
                .pattern("DSD")
                .define('S', Items.SMOOTH_STONE_SLAB)
                .define('D', Items.POLISHED_DEEPSLATE)
                .unlockedBy(ModBlocks.BLAST_CORE.asItem())
                .build();


        customBlasting()
                .ingredient(Tags.BlockItems.STORAGE_BLOCKS_RAW_IRON.item())
                .result(Items.IRON_BLOCK)
                .cookingTime(1350)
                .id("from_raw")
                .build();

        customBlasting()
                .ingredient(Tags.BlockItems.STORAGE_BLOCKS_RAW_GOLD.item())
                .result(Items.GOLD_BLOCK)
                .cookingTime(1350)
                .build();

        customBlasting()
                .ingredient(Tags.BlockItems.STORAGE_BLOCKS_RAW_COPPER.item())
                .result(Items.COPPER_BLOCK.weathering().unaffected())
                .cookingTime(1350)
                .build();

        customBlasting()
                .ingredient(ModBlocks.SMOKY_IRON_BLOCK)
                .result(Items.IRON_BLOCK)
                .cookingTime(1500)
                .id("from_smoky")
                .build();

        customBlasting()
                .ingredient(ModBlocks.RAW_HAMMERBLEND)
                .result(ModBlocks.HAMMERBLEND)
                .cookingTime(900)
                .build();

        customBlasting()
                .ingredient(ModItems.SMOKY_IRON_NUGGET)
                .result(Items.IRON_INGOT)
                .cookingTime(300)
                .id("from_smoky")
                .build();


        customBlasting()
                .ingredient(Tags.BlockItems.GLASS_BLOCKS_CHEAP.item())
                .result(Items.QUARTZ)
                .cookingTime(1000)
                .id("from_glass")
                .unlockedByResult()
                .build();


        customBlasting()
                .ingredient(Tags.BlockItems.NETHER_NATURAL_LOGS.item())
                .result(Items.CHARCOAL, 3)
                .cookingTime(350)
                .id("from_nether_logs")
                .build();


        customBlasting()
                .ingredient(Items.COAL)
                .result(Items.CHARCOAL, 2)
                .cookingTime(1200)
                .id("from_coal")
                .build();

        customBlasting()
                .ingredient(Items.COAL_BLOCK)
                .result(Items.CHARCOAL, 18)
                .cookingTime(10800)
                .id("from_coal_block")
                .build();

        customBlasting()
                .ingredient(Items.GILDED_BLACKSTONE)
                .result(Items.GOLD_INGOT, 16)
                .cookingTime(400)
                .id("from_gilded_blackstone")
                .build();

        customBlasting()
                .ingredient(Items.PRISMARINE_SHARD)
                .result(Items.PRISMARINE_CRYSTALS)
                .cookingTime(1400)
                .id("from_shards")
                .build();

        customBlasting()
                .ingredient(Tags.BlockItems.GRAVELS.item())
                .result(Items.FLINT, 2)
                .cookingTime(300)
                .id("from_gravel")
                .build();

        customBlasting()
                .ingredient(Items.ROTTEN_FLESH)
                .result(Items.LEATHER)
                .cookingTime(400)
                .id("from_rotten_flesh")
                .build();

        customBlasting()
                .ingredient(Items.TERRACOTTA)
                .result(Items.BRICKS)
                .cookingTime(400)
                .id("from_terracotta")
                .build();

        customBlasting()
                .ingredient(Items.SOUL_SAND)
                .result(Items.SOUL_SOIL)
                .cookingTime(100)
                .id("from_soul_sand")
                .build();

        customBlasting()
                .ingredient(Items.BLACKSTONE)
                .result(Items.BASALT, 2)
                .cookingTime(550)
                .id("from_blackstone")
                .build();

        customBlasting()
                .ingredient(Items.BRICKS)
                .result(Items.NETHER_BRICKS)
                .cookingTime(500)
                .id("from_bricks")
                .unlockedByResult()
                .build();


        customBlasting()
                .ingredient(Items.BRICK)
                .result(Items.NETHER_BRICK)
                .cookingTime(250)
                .id("from_brick")
                .unlockedByResult()
                .build();


        superheatedBlasting()
                .ingredient(Items.DEEPSLATE)
                .result(Items.OBSIDIAN)
                .cookingTime(SUPERHEAT_UNIT / 2)
                .id("from_deepslate")
                .unlockedByResult()
                .build();

        superheatedBlasting()
                .ingredient(Items.STONE)
                .result(Items.OBSIDIAN)
                .cookingTime(SUPERHEAT_UNIT)
                .id("from_stone")
                .unlockedByResult()
                .build();


        customBlasting()
                .ingredient(Items.AMETHYST_BLOCK)
                .result(Items.TINTED_GLASS)
                .cookingTime(300)
                .build();

        customBlasting()
                .ingredient(Items.MUD)
                .result(Items.CLAY)
                .cookingTime(100).build();


        superheatedBlasting()
                .ingredient(Items.ENDER_PEARL)
                .result(Items.ENDER_EYE)
                .cookingTime(SUPERHEAT_UNIT)
                .unlockedByResult()
                .build();

        superheatedBlasting()
                .ingredient(Items.ANCIENT_DEBRIS)
                .result(Items.NETHERITE_SCRAP)
                .cookingTime(SUPERHEAT_UNIT * 3)
                .unlockedByResult()
                .build();

        superheatedBlasting()
                .ingredient(Items.NETHERRACK)
                .result(Items.MAGMA_BLOCK)
                .cookingTime(SUPERHEAT_UNIT / 4)
                .build();

        superheatedBlasting()
                .ingredient(Items.SOUL_SOIL)
                .result(ModBlocks.SOULSTONE)
                .cookingTime(SUPERHEAT_UNIT / 2)
                .build();

        superheatedBlasting()
                .ingredient(Items.SCULK)
                .result(Items.ECHO_SHARD)
                .cookingTime(SUPERHEAT_UNIT * 6)
                .build();

        superheatedBlasting()
                .ingredient(Items.BONE_BLOCK)
                .result(Items.CALCITE)
                .cookingTime(SUPERHEAT_UNIT / 4)
                .build();

        superheatedBlasting()
                .ingredient(Items.TUFF)
                .result(Items.DEEPSLATE)
                .cookingTime(SUPERHEAT_UNIT / 4)
                .build();

        superheatedBlasting()
                .ingredient(ModBlocks.RAW_HAMMERBLEND)
                .result(ModBlocks.HAMMERBLEND, 2)
                .cookingTime(SUPERHEAT_UNIT)
                .build();


        shaped()
                .result(ModBlocks.SIFTER)
                .pattern("sSs")
                .pattern("s s")
                .pattern("sss")
                .define('s', Items.POLISHED_DEEPSLATE_SLAB)
                .define('S', Items.STRING)
                .unlockedBy(Items.DEEPSLATE)
                .build();

        customBlasting().
                result(Blocks.CRYING_OBSIDIAN)
                .ingredient(Blocks.OBSIDIAN)
                .cookingTime(800)
                .build();


        oreSuite().ingredient(Items.SMOOTH_BASALT).result(ModItems.BLAST_BRICK).build();


        shaped()
                .result(ModBlocks.NETHER_BLAST_BRICKS, 5)
                .pattern("bbb")
                .pattern("nnn")
                .pattern("bbb")
                .define('b', ModItems.BLAST_BRICK)
                .define('n', Items.POLISHED_BLACKSTONE_BRICKS)
                .build();

        shaped()
                .result(ModBlocks.OBSIDIAN_BLAST_BRICKS, 3)
                .pattern("NNN")
                .pattern("OOO")
                .pattern("NNN")
                .define('N', ModBlocks.NETHER_BLAST_BRICKS)
                .define('O', Items.CRYING_OBSIDIAN)
                .build();

        shaped()
                .result(ModBlocks.OBSIDIAN_BLAST_BRICKS, 1)
                .pattern("N")
                .pattern("O")
                .pattern("N")
                .define('N', ModBlocks.NETHER_BLAST_BRICKS)
                .define('O', Items.CRYING_OBSIDIAN)
                .id("single")
                .build();


        shaped()
                .result(ModBlocks.OBSIDIAN_BLAST_BRICKS, 2)
                .pattern("NN")
                .pattern("OO")
                .pattern("NN")
                .define('N', ModBlocks.NETHER_BLAST_BRICKS)
                .define('O', Items.CRYING_OBSIDIAN)
                .id("double")
                .build();


        shaped()
                .result(Items.ARMOR_STAND)
                .withComponent(ModDataComponents.ARMOR_STAND_STATE.get(), ArmorStandState.SMALL)
                .pattern("/")
                .pattern("/")
                .pattern("S")
                .define('/', Items.STICK)
                .define('S', Items.SMOOTH_STONE_SLAB)
                .id("small")
                .build();


        shaped()
                .result(Items.BED.pick(DyeColor.WHITE))
                .pattern(" C ")
                .pattern("WWW")
                .pattern("PPP")
                .define('C', Items.CLOCK)
                .define('W', Items.WOOL.pick(DyeColor.WHITE))
                .define('P', ItemTags.PLANKS)
                .unlockedBy(Items.CLOCK)
                .build();

        shaped()
                .result(Items.BED.pick(DyeColor.ORANGE))
                .pattern(" C ")
                .pattern("WWW")
                .pattern("PPP")
                .define('C', Items.CLOCK)
                .define('W', Items.WOOL.pick(DyeColor.ORANGE))
                .define('P', ItemTags.PLANKS)
                .unlockedBy(Items.CLOCK)
                .build();

        shaped()
                .result(Items.BED.pick(DyeColor.MAGENTA))
                .pattern(" C ")
                .pattern("WWW")
                .pattern("PPP")
                .define('C', Items.CLOCK)
                .define('W', Items.WOOL.pick(DyeColor.MAGENTA))
                .define('P', ItemTags.PLANKS)
                .unlockedBy(Items.CLOCK)
                .build();

        shaped()
                .result(Items.BED.pick(DyeColor.LIGHT_BLUE))
                .pattern(" C ")
                .pattern("WWW")
                .pattern("PPP")
                .define('C', Items.CLOCK)
                .define('W', Items.WOOL.pick(DyeColor.LIGHT_BLUE))
                .define('P', ItemTags.PLANKS)
                .unlockedBy(Items.CLOCK)
                .build();

        shaped()
                .result(Items.BED.pick(DyeColor.YELLOW))
                .pattern(" C ")
                .pattern("WWW")
                .pattern("PPP")
                .define('C', Items.CLOCK)
                .define('W', Items.WOOL.pick(DyeColor.YELLOW))
                .define('P', ItemTags.PLANKS)
                .unlockedBy(Items.CLOCK)
                .build();

        shaped()
                .result(Items.BED.pick(DyeColor.LIME))
                .pattern(" C ")
                .pattern("WWW")
                .pattern("PPP")
                .define('C', Items.CLOCK)
                .define('W', Items.WOOL.pick(DyeColor.LIME))
                .define('P', ItemTags.PLANKS)
                .unlockedBy(Items.CLOCK)
                .build();

        shaped()
                .result(Items.BED.pick(DyeColor.PINK))
                .pattern(" C ")
                .pattern("WWW")
                .pattern("PPP")
                .define('C', Items.CLOCK)
                .define('W', Items.WOOL.pick(DyeColor.PINK))
                .define('P', ItemTags.PLANKS)
                .unlockedBy(Items.CLOCK)
                .build();

        shaped()
                .result(Items.BED.pick(DyeColor.GRAY))
                .pattern(" C ")
                .pattern("WWW")
                .pattern("PPP")
                .define('C', Items.CLOCK)
                .define('W', Items.WOOL.pick(DyeColor.GRAY))
                .define('P', ItemTags.PLANKS)
                .unlockedBy(Items.CLOCK)
                .build();

        shaped()
                .result(Items.BED.pick(DyeColor.LIGHT_GRAY))
                .pattern(" C ")
                .pattern("WWW")
                .pattern("PPP")
                .define('C', Items.CLOCK)
                .define('W', Items.WOOL.pick(DyeColor.LIGHT_GRAY))
                .define('P', ItemTags.PLANKS)
                .unlockedBy(Items.CLOCK)
                .build();

        shaped()
                .result(Items.BED.pick(DyeColor.CYAN))
                .pattern(" C ")
                .pattern("WWW")
                .pattern("PPP")
                .define('C', Items.CLOCK)
                .define('W', Items.WOOL.pick(DyeColor.CYAN))
                .define('P', ItemTags.PLANKS)
                .unlockedBy(Items.CLOCK)
                .build();

        shaped()
                .result(Items.BED.pick(DyeColor.PURPLE))
                .pattern(" C ")
                .pattern("WWW")
                .pattern("PPP")
                .define('C', Items.CLOCK)
                .define('W', Items.WOOL.pick(DyeColor.PURPLE))
                .define('P', ItemTags.PLANKS)
                .unlockedBy(Items.CLOCK)
                .build();

        shaped()
                .result(Items.BED.pick(DyeColor.BLUE))
                .pattern(" C ")
                .pattern("WWW")
                .pattern("PPP")
                .define('C', Items.CLOCK)
                .define('W', Items.WOOL.pick(DyeColor.BLUE))
                .define('P', ItemTags.PLANKS)
                .unlockedBy(Items.CLOCK)
                .build();

        shaped()
                .result(Items.BED.pick(DyeColor.BROWN))
                .pattern(" C ")
                .pattern("WWW")
                .pattern("PPP")
                .define('C', Items.CLOCK)
                .define('W', Items.WOOL.pick(DyeColor.BROWN))
                .define('P', ItemTags.PLANKS)
                .unlockedBy(Items.CLOCK)
                .build();

        shaped()
                .result(Items.BED.pick(DyeColor.GREEN))
                .pattern(" C ")
                .pattern("WWW")
                .pattern("PPP")
                .define('C', Items.CLOCK)
                .define('W', Items.WOOL.pick(DyeColor.GREEN))
                .define('P', ItemTags.PLANKS)
                .unlockedBy(Items.CLOCK)
                .build();

        shaped()
                .result(Items.BED.pick(DyeColor.RED))
                .pattern(" C ")
                .pattern("WWW")
                .pattern("PPP")
                .define('C', Items.CLOCK)
                .define('W', Items.WOOL.pick(DyeColor.RED))
                .define('P', ItemTags.PLANKS)
                .unlockedBy(Items.CLOCK)
                .build();

        shaped()
                .result(Items.BED.pick(DyeColor.BLACK))
                .pattern(" C ")
                .pattern("WWW")
                .pattern("PPP")
                .define('C', Items.CLOCK)
                .define('W', Items.WOOL.pick(DyeColor.BLACK))
                .define('P', ItemTags.PLANKS)
                .unlockedBy(Items.CLOCK)
                .build();

        shaped()
                .result(Items.STRAW_BED, 8)
                .pattern(" C ")
                .pattern("HHH")
                .define('C', Items.CLOCK)
                .define('H', Items.HAY_BLOCK)
                .unlockedBy(Items.CLOCK)
                .build();


        shaped()
                .result(ModItems.ECHO_BELL)
                .pattern(" IS")
                .pattern(" II")
                .pattern("/  ")
                .define('S', Items.ECHO_SHARD)
                .define('I', Tags.Items.INGOTS_IRON)
                .define('/', Items.STICK)
                .unlockedBy(Items.ECHO_SHARD)
                .build();


        shaped()
                .result(ModItems.COPPER_HORN)
                .pattern("CHC")
                .pattern(" C ")
                .define('C', Tags.Items.INGOTS_COPPER)
                .define('H', Items.GOAT_HORN)
                .unlockedBy(Items.GOAT_HORN)
                .build();

        shaped()
                .result(ModItems.COPPER_TRUMPET)
                .pattern("CNC")
                .define('C', Tags.Items.INGOTS_COPPER)
                .define('N', Items.NOTE_BLOCK)
                .unlockedBy(Items.NOTE_BLOCK)
                .build();

        shaped()
                .result(ModItems.WRENCH)
                .pattern(" N ")
                .pattern(" CN")
                .pattern("C  ")
                .define('C', Tags.Items.INGOTS_COPPER)
                .define('N', Tags.Items.NUGGETS_COPPER)
                .unlockedBy(Tags.Items.NUGGETS_COPPER)
                .build();


        shaped()
                .result(ModItems.WRENCH)
                .pattern(" N ")
                .pattern("NC ")
                .pattern("  C")
                .define('C', Tags.Items.INGOTS_COPPER)
                .define('N', Tags.Items.NUGGETS_COPPER)
                .unlockedBy(Tags.Items.NUGGETS_COPPER)
                .id("alt")
                .build();


        shaped()
                .result(ModItems.LICH_SKULL)
                .pattern("CCC")
                .pattern("CSC")
                .pattern("CTC")
                .define('C', ModItems.RAISER_CORTEX)
                .define('S', Items.SKELETON_SKULL)
                .define('T', Items.TOTEM_OF_UNDYING)
                .unlockedBy(ModItems.RAISER_CORTEX)
                .build();

        shaped()
                .result(ModBlocks.LUMINARY)
                .pattern(" C ")
                .pattern("DTD")
                .pattern("D D")
                .define('C', Tags.BlockItems.CHAINS.item())
                .define('T', Items.TINTED_GLASS)
                .define('D', Items.DIAMOND)
                .unlockedBy(Items.TINTED_GLASS)
                .build();

        shaped()
                .result(ModItems.ENGRAVABLE_DISC)
                .pattern("CRC")
                .pattern("RGR")
                .pattern("CRC")
                .define('C', Items.CHARCOAL)
                .define('R', Items.RESIN_CLUMP)
                .define('G', Tags.Items.INGOTS_GOLD)
                .unlockedBy(Tags.Items.MUSIC_DISCS)
                .build();

        shapeless()
                .result(ModItems.ENGRAVABLE_DISC)
                .requires(ModItems.ENGRAVABLE_DISC)
                .requires(Items.RESIN_CLUMP)
                .id("wipe")
                .unlockedBy(ModItems.ENGRAVABLE_DISC)
                .build();

        shaped()
                .result(ModBlocks.REDSTONE_DIMMER)
                .pattern(" Q ")
                .pattern("QLQ")
                .pattern(" Q ")
                .define('L', Items.REDSTONE_LAMP)
                .define('Q', Items.QUARTZ)
                .unlockedBy(Items.REDSTONE_LAMP)
                .build();


        shaped()
                .result(ModBlocks.END_RESCUER)
                .pattern("VVV")
                .pattern("BEB")
                .pattern("PPP")
                .define('V', ModBlocks.VOID_GLASS_BLOCK)
                .define('E', Items.DRAGON_EGG)
                .define('B', Items.END_STONE_BRICKS)
                .define('P', Items.PURPUR_PILLAR)
                .unlockedBy(Items.DRAGON_EGG)
                .build();


        shaped()
                .result(ModBlocks.END_RESCUER, 2)
                .pattern("VVV")
                .pattern("BRB")
                .pattern("PPP")
                .define('V', ModBlocks.VOID_GLASS_BLOCK)
                .define('R', ModBlocks.END_RESCUER)
                .define('B', Items.END_STONE_BRICKS)
                .define('P', Items.PURPUR_PILLAR)
                .unlockedBy(ModBlocks.END_RESCUER)
                .id("duplicate")
                .build();


        shaped()
                .result(ModBlocks.CANVAS)
                .pattern("///")
                .pattern("/P/")
                .pattern("///")
                .define('/', Items.STICK)
                .define('P', Items.PAPER)
                .unlockedBy(Items.PAPER)
                .build();


        shaped()
                .result(Items.ENDER_EYE)
                .pattern("GGG")
                .pattern("GPG")
                .pattern("GGG")
                .define('G', ModItems.VOID_GLASS_SHARD)
                .define('P', Items.ENDER_PEARL)
                .unlockedBy(ModItems.VOID_GLASS_SHARD)
                .build();


        shapeless()
                .result(ModBlocks.VOID_GLASS_BLOCK)
                .requires(ModItems.VOID_GLASS_SHARD, 9)
                .unlockedBy(ModItems.VOID_GLASS_SHARD)
                .build();


        shaped()
                .result(ModBlocks.SHATTERPLATE, 2)
                .pattern("HHH")
                .pattern("HCH")
                .pattern("SSS")
                .define('H', ModBlocks.HAMMERBLEND)
                .define('C', Items.HEAVY_CORE)
                .define('S', Items.SMOOTH_STONE)
                .unlockedBy(Items.HEAVY_CORE)
                .build();

        shaped()
                .result(ModItems.SHAPER)
                .pattern("  E")
                .pattern(" R ")
                .pattern("R  ")
                .define('E', Items.ENDER_EYE)
                .define('R', Items.END_ROD)
                .unlockedBy(Items.END_ROD)
                .build();

        shaped()
                .result(ModItems.SHAPER)
                .pattern("E  ")
                .pattern(" R ")
                .pattern("  R")
                .define('E', Items.ENDER_EYE)
                .define('R', Items.END_ROD)
                .unlockedBy(Items.END_ROD)
                .id("alt")
                .build();

        shaped()
                .result(ModBlocks.TRANQUILGLASS)
                .pattern("LVL")
                .pattern("VEV")
                .pattern("LVL")
                .define('E', Items.DRAGON_EGG)
                .define('V', ModBlocks.VOID_GLASS_BLOCK)
                .define('L', Items.LAPIS_LAZULI)
                .unlockedBy(Items.DRAGON_EGG)
                .build();

        shaped()
                .result(ModBlocks.TRANQUILGLASS, 2)
                .pattern("LVL")
                .pattern("VGV")
                .pattern("LVL")
                .define('G', ModBlocks.TRANQUILGLASS)
                .define('V', ModBlocks.VOID_GLASS_BLOCK)
                .define('L', Items.LAPIS_LAZULI)
                .unlockedBy(ModBlocks.TRANQUILGLASS)
                .id("duplicate")
                .build();

        shapeless().result(ModBlocks.CHEESE).requires(ModItems.CHEESE_SLICE, 9).unlockedBy(ModItems.CHEESE_SLICE).build();
        shapeless().result(ModItems.CHEESE_SLICE, 9).requires(ModBlocks.CHEESE).unlockedBy(ModBlocks.CHEESE).build();


        shaped()
                .result(ModItems.MAGNET)
                .pattern("R L")
                .pattern("I I")
                .pattern(" I ")
                .define('R', Tags.Items.DUSTS_REDSTONE)
                .define('L', Tags.Items.GEMS_LAPIS)
                .define('I', Tags.Items.INGOTS_IRON)
                .unlockedBy(Tags.Items.DUSTS_REDSTONE)
                .build();


        shaped()
                .result(ModBlocks.FRAMING, 8)
                .pattern("///")
                .pattern("/ /")
                .pattern("///")
                .define('/', Items.BAMBOO)
                .unlockedBy(Items.BAMBOO)
                .build();


        shaped()
                .result(ModBlocks.RUNESTONE, 2)
                .category(RecipeCategory.REDSTONE)
                .pattern("OEO")
                .pattern("OVO")
                .pattern("EEE")
                .define('O', Blocks.OBSIDIAN)
                .define('E', Blocks.END_STONE_BRICKS)
                .define('V', ModBlocks.VOID_GLASS_BLOCK)
                .unlockedBy(ModBlocks.VOID_GLASS_BLOCK)
                .build();




    }


    private void special(String name, Supplier<Recipe<?>> recipe) {
        SpecialRecipeBuilder.special(recipe).save(output, ResourceKey.create(Registries.RECIPE, modIdentifier(name)));
    }

    private CustomRecipeBuilder.Cooking customBlasting() {
        return CustomRecipeBuilder.customBlasting(this);
    }

    private CustomRecipeBuilder.Cooking superheatedBlasting() {
        return CustomRecipeBuilder.superheatedBlasting(this);
    }


    private CustomRecipeBuilder.Cooking blasting() {
        return CustomRecipeBuilder.blasting(this);
    }

    private CustomRecipeBuilder.Cooking smelting() {
        return CustomRecipeBuilder.smelting(this);
    }

    private CustomRecipeBuilder.Cooking smoking() {
        return CustomRecipeBuilder.smoking(this);
    }

    private CustomRecipeBuilder.Cooking campfire() {
        return CustomRecipeBuilder.campfire(this);
    }

    private CustomRecipeBuilder.Cooking oreSuite() {
        return CustomRecipeBuilder.oreSmeltSuite(this);
    }

    private CustomRecipeBuilder.Cooking foodSuite() {
        return CustomRecipeBuilder.foodCookSuite(this);
    }

    protected CustomRecipeBuilder.Shaped shaped() {
        return CustomRecipeBuilder.shaped(this);
    }

    private CustomRecipeBuilder.Shapeless shapeless() {
        return CustomRecipeBuilder.shapeless(this);
    }

    private CustomRecipeBuilder.Stonecutting stonecutting() {
        return CustomRecipeBuilder.stonecutting(this);
    }

    private void stonecutShapes(ItemLike base, ItemLike stairs, ItemLike slab, ItemLike wall) {
        stonecutting().ingredient(base).result(stairs).build();
        stonecutting().ingredient(base).result(slab, 2).build();
        stonecutting().ingredient(base).result(wall).build();
    }


    public RecipeOutput getOutput() {
        return output;
    }

    @Override
    public @NotNull Criterion<InventoryChangeTrigger.TriggerInstance> has(ItemLike itemLike) {
        return ITEM_CRITERIA.computeIfAbsent(itemLike.asItem(), super::has);
    }

    @Override
    public @NotNull Criterion<InventoryChangeTrigger.TriggerInstance> has(TagKey<Item> tag) {
        return TAG_CRITERIA.computeIfAbsent(tag, super::has);
    }

    @Override
    public boolean test(IContext iContext) {
        return false;
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return null;
    }
}
