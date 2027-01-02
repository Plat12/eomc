package net.plat12.essenceofminecraft.data.gen;

import net.minecraft.client.color.item.Potion;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.model.*;
import net.minecraft.client.renderer.block.dispatch.Variant;
import net.minecraft.client.renderer.item.EmptyModel;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.RangeSelectItemModel;
import net.minecraft.client.renderer.item.SelectItemModel;
import net.minecraft.client.renderer.item.properties.conditional.IsUsingItem;
import net.minecraft.client.renderer.item.properties.numeric.UseCycle;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.block.blocks.PathBlock;
import net.plat12.essenceofminecraft.block.tile.TileDefinition;
import net.plat12.essenceofminecraft.data.gen.model.ModBlockModels;
import net.plat12.essenceofminecraft.data.gen.model.ModItemModels;
import net.plat12.essenceofminecraft.item.ModItems;
import net.plat12.essenceofminecraft.item.model.*;
import net.plat12.essenceofminecraft.item.model.arrow.ArrowPartProperty;
import net.plat12.essenceofminecraft.item.model.arrow.ArrowPotionOverlayProperty;
import net.plat12.essenceofminecraft.registry.arrow.ArrowPart;
import net.plat12.essenceofminecraft.registry.arrow.ArrowPartRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static net.minecraft.client.data.models.BlockModelGenerators.createRotatedVariants;
import static net.minecraft.client.data.models.BlockModelGenerators.plainModel;
import static net.minecraft.client.data.models.ItemModelGenerators.createFlatModelDispatch;
import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;
import static net.plat12.essenceofminecraft.util.ModUtils.getNamespaceLessItemName;


public class ModModelProvider extends ModelProvider {
    public ModModelProvider(PackOutput p_388260_) {
        super(p_388260_);
    }

    private static void depthSensorModel(ItemModelGenerators itemModels) {
        List<RangeSelectItemModel.Entry> entries = new ArrayList<>();
        for (int i = 0; i < 64; i++) {
            Identifier modelLocation = itemModels.createFlatItemModel(
                    ModItems.DEPTH_SENSOR.asItem(),
                    "_" + (i + 1),
                    ModelTemplates.FLAT_ITEM
            );

            entries.add(
                    ItemModelUtils.override(
                            ItemModelUtils.plainModel(modelLocation),
                            i
                    )
            );
        }

        itemModels.itemModelOutput.accept(
                ModItems.DEPTH_SENSOR.asItem(),
                ItemModelUtils.rangeSelect(
                        new DepthSensorProperty(),
                        64.0f,
                        entries
                )
        );
    }

    public static Identifier createFlatItemModel(Identifier id, ItemModelGenerators itemModels) {
        return ModelTemplates.FLAT_ITEM.create(id, TextureMapping.layer0(new Material(id)), itemModels.modelOutput);
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        List<ItemLike> simpleItems = List.of(ModItems.BLAST_BRICK,
                ModItems.RAW_CHEVON, ModItems.COOKED_CHEVON,
                ModItems.ANCIENT_FRAGMENT_AXE, ModItems.ANCIENT_FRAGMENT_SHOVEL, ModItems.ANCIENT_FRAGMENT_PICKAXE, ModItems.ANCIENT_FRAGMENT_HOE,
                ModItems.ANCIENT_FRAGMENT_ARMOR, ModItems.ANCIENT_BRICK,
                ModItems.TINCTORIA_SEED_UNPRIMED, ModItems.TINCTORIA_SEED_BLACK, ModItems.TINCTORIA_SEED_BLUE, ModItems.TINCTORIA_SEED_BROWN,
                ModItems.TINCTORIA_SEED_CYAN, ModItems.TINCTORIA_SEED_GRAY, ModItems.TINCTORIA_SEED_GREEN, ModItems.TINCTORIA_SEED_LIGHT_BLUE,
                ModItems.TINCTORIA_SEED_LIGHT_GRAY, ModItems.TINCTORIA_SEED_LIME, ModItems.TINCTORIA_SEED_MAGENTA, ModItems.TINCTORIA_SEED_ORANGE,
                ModItems.TINCTORIA_SEED_PINK, ModItems.TINCTORIA_SEED_PURPLE, ModItems.TINCTORIA_SEED_RED, ModItems.TINCTORIA_SEED_WHITE,
                ModItems.TINCTORIA_SEED_YELLOW, ModItems.TINCTORIA_SEED_RAINBOW, ModItems.TINCTORIA_BULB_RAINBOW, ModItems.WANDERVINE_SEEDS,
                ModItems.WANDERBERRIES, ModItems.SMOKY_IRON_NUGGET, ModItems.NIGHT_ESSENCE_MUSIC_DISC,
                ModBlocks.COPPER_ROUTER.asItem(), ModBlocks.COPPER_MODULATOR.asItem(), ModItems.SNIFFER_FRESCO_PIECE_0,
                ModItems.SNIFFER_FRESCO_PIECE_1, ModItems.SNIFFER_FRESCO_PIECE_2, ModItems.SNIFFER_FRESCO_PIECE_3, ModItems.SNIFFER_FRESCO_PIECE_4,
                ModItems.SNIFFER_FRESCO_PIECE_5, ModItems.SNIFFER_FRESCO_PIECE_6, ModItems.SNIFFER_FRESCO_PIECE_7, ModItems.WARDEN_FRESCO_PIECE_0,
                ModItems.WARDEN_FRESCO_PIECE_1, ModItems.WARDEN_FRESCO_PIECE_2, ModItems.WARDEN_FRESCO_PIECE_3, ModItems.WARDEN_FRESCO_PIECE_4,
                ModItems.WARDEN_FRESCO_PIECE_5, ModItems.WARDEN_FRESCO_PIECE_6, ModItems.WARDEN_FRESCO_PIECE_7, ModItems.WARDEN_FRESCO_PIECE_8,
                ModItems.WARDEN_FRESCO_PIECE_9, ModItems.WARDEN_FRESCO_PIECE_10, ModItems.WARDEN_FRESCO_PIECE_11, ModItems.CREAKING_FRESCO_PIECE_0,
                ModItems.CREAKING_FRESCO_PIECE_1, ModItems.CREAKING_FRESCO_PIECE_2, ModItems.CREAKING_FRESCO_PIECE_3, ModItems.CREAKING_FRESCO_PIECE_4,
                ModItems.CREAKING_FRESCO_PIECE_5, ModItems.CREAKING_FRESCO_PIECE_6, ModItems.CREAKING_FRESCO_PIECE_7, ModItems.CREAKING_FRESCO_PIECE_8,
                ModItems.CREAKING_FRESCO_PIECE_9, ModItems.CREAKING_FRESCO_PIECE_10, ModItems.CREAKING_FRESCO_PIECE_11, ModItems.CREAKING_FRESCO_PIECE_12,
                ModItems.CREAKING_FRESCO_PIECE_13, ModItems.CREAKING_FRESCO_PIECE_14, ModItems.CREAKING_FRESCO_PIECE_15, ModItems.PORTAL_FRESCO_PIECE_0,
                ModItems.PORTAL_FRESCO_PIECE_1, ModItems.PORTAL_FRESCO_PIECE_2, ModItems.PORTAL_FRESCO_PIECE_3, ModItems.PORTAL_FRESCO_PIECE_4,
                ModItems.PORTAL_FRESCO_PIECE_5, ModItems.PORTAL_FRESCO_PIECE_6, ModItems.PORTAL_FRESCO_PIECE_7, ModItems.PORTAL_FRESCO_PIECE_8,
                ModItems.SOUL_POWDER_CLUMP, ModItems.SOUL_POWDER_DUST, ModBlocks.EMPTY_FIREFLY_JAR.asItem(), ModItems.FIREFLY_SPAWN_EGG,
                ModItems.FIREFLY_JAR, ModItems.FIREFLY_JAR_PALE, ModItems.FIREFLY_JAR_CRIMSON, ModItems.FIREFLY_JAR_WARPED, ModItems.FIREFLY_JAR_END,
                ModItems.FIREFLY_JAR_SCULK, ModItems.FIREFLY_JAR_SOUL, ModItems.FIREFLY_JAR_LUSH, ModItems.FIREFLY_JAR_MUSHROOM, ModItems.POWDERED_SHULKER_SHELL,
                ModBlocks.SNAIL_SHELL, ModItems.SNAIL_SHELL_SHARD, ModItems.BOUNCING_BALL.get(), ModItems.SULFUR_BALL, ModItems.GLYPH_SHERD_BLANK,
                ModItems.GLYPH_SHERD_A, ModItems.GLYPH_SHERD_B, ModItems.GLYPH_SHERD_C, ModItems.GLYPH_SHERD_D, ModItems.GLYPH_SHERD_E,
                ModItems.GLYPH_SHERD_F, ModItems.GLYPH_SHERD_G, ModItems.GLYPH_SHERD_H, ModItems.GLYPH_SHERD_I, ModItems.GLYPH_SHERD_J,
                ModItems.GLYPH_SHERD_K, ModItems.GLYPH_SHERD_L, ModItems.GLYPH_SHERD_M, ModItems.GLYPH_SHERD_N, ModItems.GLYPH_SHERD_O,
                ModItems.GLYPH_SHERD_P, ModItems.GLYPH_SHERD_Q, ModItems.GLYPH_SHERD_R, ModItems.GLYPH_SHERD_S, ModItems.GLYPH_SHERD_T,
                ModItems.GLYPH_SHERD_U, ModItems.GLYPH_SHERD_V, ModItems.GLYPH_SHERD_W, ModItems.GLYPH_SHERD_X, ModItems.GLYPH_SHERD_Y,
                ModItems.GLYPH_SHERD_Z, ModItems.TILE, ModItems.STONE_TILE, ModItems.DIORITE_TILE, ModItems.TUFF_TILE, ModItems.ANDESITE_TILE,
                ModItems.GRANITE_TILE, ModItems.DEEPSLATE_TILE, ModItems.QUARTZ_TILE, ModItems.BLACKSTONE_TILE, ModItems.SANDSTONE_TILE,
                ModItems.RED_SANDSTONE_TILE, ModItems.TERRACOTTA_TILE, ModItems.WHITE_TERRACOTTA_TILE, ModItems.LIGHT_GRAY_TERRACOTTA_TILE, ModItems.GRAY_TERRACOTTA_TILE,
                ModItems.BLACK_TERRACOTTA_TILE, ModItems.BROWN_TERRACOTTA_TILE, ModItems.RED_TERRACOTTA_TILE, ModItems.ORANGE_TERRACOTTA_TILE, ModItems.YELLOW_TERRACOTTA_TILE,
                ModItems.LIME_TERRACOTTA_TILE, ModItems.GREEN_TERRACOTTA_TILE, ModItems.CYAN_TERRACOTTA_TILE, ModItems.LIGHT_BLUE_TERRACOTTA_TILE,
                ModItems.BLUE_TERRACOTTA_TILE, ModItems.PURPLE_TERRACOTTA_TILE, ModItems.MAGENTA_TERRACOTTA_TILE, ModItems.PINK_TERRACOTTA_TILE,
                ModItems.CHEESE_SLICE, ModBlocks.GRAPEVINE, ModItems.GRAPES,
                ModItems.RED_WINE_BOTTLE, ModItems.BURGUNDY_WINE_BOTTLE, ModItems.BERYL_WINE_BOTTLE, ModItems.GLOWING_WINE_BOTTLE, ModItems.WANDERING_WINE_BOTTLE,
                ModItems.GLIMMERING_CIDER_BOTTLE, ModItems.CIDER_BOTTLE, ModItems.ENCHANTED_GLIMMERING_CIDER_BOTTLE, ModItems.WARPED_SHELF_FUNGUS,
                ModItems.CRIMSON_SHELF_FUNGUS, ModBlocks.COPPER_RELAY, ModItems.SAWDUST, ModItems.ZAPPED_SPIKE, ModItems.MYSTIC_ESSENCE, ModBlocks.SALT_DUST, ModItems.ARROW_OF_PLENTY,
                ModItems.RAISER_SPAWN_EGG, ModItems.RAISER_CORTEX, ModItems.MEAD_BOTTLE,
                ModItems.FOUR_LEAF_CLOVER, ModItems.VOID_GLASS_SHARD, ModItems.LOST_BUNDLE
        );

        for (ItemLike item : simpleItems) {
            itemModels.generateFlatItem(item.asItem(), ModelTemplates.FLAT_ITEM);
        }

        for (TileDefinition tile : TileDefinition.ALL) {
            itemModels.generateFlatItem(tile.getItem(), modIdentifier(
                    "item/" + tile.getTextureName()), ModelTemplates.FLAT_ITEM);
        }

        List<ItemLike> handheldItems = List.of(ModItems.CHALK, ModItems.GLOWCHALK, ModItems.ANCIENT_AXEHOE, ModItems.ANCIENT_AXEPICKAXE,
                ModItems.ANCIENT_PICKAXEHOE, ModItems.ANCIENT_SHOVELHOE, ModItems.ANCIENT_SHOVELAXE, ModItems.ANCIENT_PICKAXESHOVEL,
                ModItems.ANCIENT_FRAGMENT_HANDLE, ModItems.CLIMBING_PICK, ModItems.HOGLIN_SHANK, ModItems.COOKED_HOGLIN_SHANK, ModItems.ZOGLIN_SHANK,
                ModItems.CROOK, ModItems.WRENCH, ModItems.SHAPER, ModItems.MAGNET);

        for (ItemLike item : handheldItems) {
            itemModels.generateFlatItem(item.asItem(), ModelTemplates.FLAT_HANDHELD_ITEM);
        }

        List<DeferredBlock<?>> simpleBlocks = List.of(ModBlocks.CHISELED_ANCIENT_BRICKS, ModBlocks.BROKEN_ACCUMULATOR,
                ModBlocks.SMOKY_IRON_ORE, ModBlocks.SMOKY_IRON_BLOCK, ModBlocks.CHISELED_SOULSTONE_BRICKS,
                ModBlocks.RIDDLED_PLANKS, ModBlocks.WAXED_RIDDLED_PLANKS, ModBlocks.SALT_BLOCK,
                ModBlocks.RAW_HAMMERBLEND, ModBlocks.TRANQUILGLASS, ModBlocks.CHEESE,
                ModBlocks.COMPACTED_LEAF_LITTER);
        for (DeferredBlock<?> block : simpleBlocks) {
            createBlockWithItem(block, blockModels, TexturedModel.CUBE);
        }

        createRotatedPillarBlockWithItem(ModBlocks.RIDDLED_LOG, blockModels);
        createRotatedPillarBlockWithItem(ModBlocks.WAXED_RIDDLED_LOG, blockModels);


        blockModels.family(ModBlocks.ANCIENT_BRICKS.get())
                .wall(ModBlocks.ANCIENT_BRICK_WALL.get())
                .slab(ModBlocks.ANCIENT_BRICK_SLAB.get())
                .stairs(ModBlocks.ANCIENT_BRICK_STAIRS.get());

        blockModels.family(ModBlocks.SOULSTONE_BRICKS.get())
                .wall(ModBlocks.SOULSTONE_BRICK_WALL.get())
                .slab(ModBlocks.SOULSTONE_BRICK_SLAB.get())
                .stairs(ModBlocks.SOULSTONE_BRICK_STAIRS.get());

        blockModels.family(ModBlocks.BLAST_BRICKS.get())
                .wall(ModBlocks.BLAST_BRICK_WALL.get())
                .slab(ModBlocks.BLAST_BRICK_SLAB.get())
                .stairs(ModBlocks.BLAST_BRICK_STAIRS.get());

        blockModels.family(ModBlocks.NETHER_BLAST_BRICKS.get())
                .wall(ModBlocks.NETHER_BLAST_BRICK_WALL.get())
                .slab(ModBlocks.NETHER_BLAST_BRICK_SLAB.get())
                .stairs(ModBlocks.NETHER_BLAST_BRICK_STAIRS.get());

        blockModels.family(ModBlocks.OBSIDIAN_BLAST_BRICKS.get())
                .wall(ModBlocks.OBSIDIAN_BLAST_BRICK_WALL.get())
                .slab(ModBlocks.OBSIDIAN_BLAST_BRICK_SLAB.get())
                .stairs(ModBlocks.OBSIDIAN_BLAST_BRICK_STAIRS.get());


        blockModels.createDoor(ModBlocks.HAMMERBLEND_DOOR.get());
        blockModels.createTrapdoor(ModBlocks.HAMMERBLEND_TRAPDOOR.get());


        List<DeferredBlock<?>> floorboards = List.of(ModBlocks.ACACIA_FLOORBOARDS, ModBlocks.BIRCH_FLOORBOARDS, ModBlocks.CRIMSON_FLOORBOARDS,
                ModBlocks.DARK_OAK_FLOORBOARDS, ModBlocks.JUNGLE_FLOORBOARDS, ModBlocks.OAK_FLOORBOARDS, ModBlocks.SPRUCE_FLOORBOARDS,
                ModBlocks.WARPED_FLOORBOARDS, ModBlocks.PALE_OAK_FLOORBOARDS, ModBlocks.MANGROVE_FLOORBOARDS, ModBlocks.CHERRY_FLOORBOARDS,
                ModBlocks.BAMBOO_FLOORBOARDS, ModBlocks.POPLAR_FLOORBOARDS);

        for (DeferredBlock<?> floorboard : floorboards) {
            createBlockWithItem(floorboard, blockModels, TexturedModel.CARPET);
        }

        List<DeferredBlock<?>> blockItems = List.of(ModBlocks.ACCUMULATOR,
                ModBlocks.COPPER_CELL, ModBlocks.COPPER_EVALUATOR,
                ModBlocks.FILTER,
                ModBlocks.SHATTERPLATE, ModBlocks.SOUL_POWDER, ModBlocks.SOULSTONE,
                ModBlocks.COPPER_RANDOMIZER, ModBlocks.SNAULT, ModBlocks.CASK, ModBlocks.TERMITE_MOUND,
                ModBlocks.POWDER_KEG, ModBlocks.BLAST_CRUCIBLE, ModBlocks.SIFTER, ModBlocks.REDSTONE_DIMMER, ModBlocks.VOID_GLASS_BLOCK,
                ModBlocks.VOID_GLASS_ORE, ModBlocks.HAMMERBLEND, ModBlocks.FRAMING, ModBlocks.RUNESTONE);

        for (DeferredBlock<?> block : blockItems) {
            blockModels.itemModelOutput.accept(block.asItem(), ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(block.get())));
        }

        createArmorItem(itemModels, ModItems.ANCIENT_HELMET);
        createArmorItem(itemModels, ModItems.ANCIENT_CHESTPLATE);
        createArmorItem(itemModels, ModItems.ANCIENT_LEGGINGS);
        createArmorItem(itemModels, ModItems.ANCIENT_BOOTS);


        List<DeferredBlock<?>> pathBlocks = List.of(ModBlocks.FLAGSTONE, ModBlocks.SANDSTONE_FLAGSTONE, ModBlocks.BLACKSTONE_FLAGSTONE,
                ModBlocks.DEEPSLATE_FLAGSTONE, ModBlocks.NETHERRACK_FLAGSTONE, ModBlocks.RED_SANDSTONE_FLAGSTONE);

        for (DeferredBlock<?> block : pathBlocks) {
            createPathBlockWithItem(block, blockModels);
        }


        new ModBlockModels(blockModels).register();
        new ModItemModels(itemModels).register();

        depthSensorModel(itemModels);
        copperTubeModel(itemModels);
        fletchedArrowModel(itemModels);
        echoBellModel(itemModels);
        lichSkullModel(itemModels);
        luminaryModel(itemModels);


    }


    private void luminaryModel(ItemModelGenerators itemModels) {
        ItemModel.Unbaked normal = ItemModelUtils.plainModel(itemModels.createFlatItemModel(ModBlocks.LUMINARY.asItem(), ModelTemplates.FLAT_ITEM));
        ItemModel.Unbaked empty = ItemModelUtils.plainModel(itemModels.createFlatItemModel(ModBlocks.LUMINARY.asItem(), "_empty", ModelTemplates.FLAT_ITEM));
        itemModels.itemModelOutput.accept(
                ModBlocks.LUMINARY.asItem(),
                ItemModelUtils.conditional(
                        new LuminaryEmptyProperty(),
                        empty,
                        normal
                )
        );
    }

    private void lichSkullModel(ItemModelGenerators itemModels) {
        ItemModel.Unbaked inactive = ItemModelUtils.plainModel(itemModels.createFlatItemModel(ModItems.LICH_SKULL.asItem(), ModelTemplates.FLAT_ITEM));
        ItemModel.Unbaked active = ItemModelUtils.plainModel(itemModels.createFlatItemModel(ModItems.LICH_SKULL.asItem(), "_active", ModelTemplates.FLAT_ITEM));
        itemModels.itemModelOutput.accept(
                ModItems.LICH_SKULL.asItem(),
                ItemModelUtils.conditional(
                        new LichSkullActiveProperty(),
                        active,
                        inactive
                )
        );
    }

    private void instrumentModel(ItemModelGenerators itemModels, Item item) {
        ItemModel.Unbaked baseModel =
                ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(item));

        ItemModel.Unbaked playingModel =
                ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(item, "_playing"));

        ItemModel.Unbaked inventoryModel =
                ItemModelUtils.plainModel(itemModels.createFlatItemModel(item, "_inventory", ModelTemplates.FLAT_ITEM));

        ItemModel.Unbaked holdingModel =
                ItemModelUtils.conditional(new IsUsingItem(), playingModel, baseModel);

        itemModels.itemModelOutput.accept(
                item,
                createFlatModelDispatch(inventoryModel, holdingModel)
        );
    }


    private void echoBellModel(ItemModelGenerators itemModels) {
        ItemModel.Unbaked baseModel = ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(ModItems.ECHO_BELL.asItem()));
        ItemModel.Unbaked using0 = ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(ModItems.ECHO_BELL.asItem(), "_using_0"));
        ItemModel.Unbaked using1 = ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(ModItems.ECHO_BELL.asItem(), "_using_1"));
        ItemModel.Unbaked using2 = ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(ModItems.ECHO_BELL.asItem(), "_using_2"));

        ItemModel.Unbaked activeModel = ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(ModItems.ECHO_BELL.asItem(), "_active"));
        ItemModel.Unbaked activeUsing0 = ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(ModItems.ECHO_BELL.asItem(), "_active_using_0"));
        ItemModel.Unbaked activeUsing1 = ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(ModItems.ECHO_BELL.asItem(), "_active_using_1"));
        ItemModel.Unbaked activeUsing2 = ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(ModItems.ECHO_BELL.asItem(), "_active_using_2"));

        itemModels.itemModelOutput.accept(
                ModItems.ECHO_BELL.asItem(),
                ItemModelUtils.conditional(
                        new EchoBellProperty(),
                        ItemModelUtils.rangeSelect(
                                new UseCycle(10.0F),
                                0.1F,
                                activeModel,
                                ItemModelUtils.override(activeUsing0, 0.25F),
                                ItemModelUtils.override(activeUsing1, 0.5F),
                                ItemModelUtils.override(activeUsing2, 0.75F)
                        ),
                        ItemModelUtils.rangeSelect(
                                new UseCycle(10.0F),
                                0.1F,
                                baseModel,
                                ItemModelUtils.override(using0, 0.25F),
                                ItemModelUtils.override(using1, 0.5F),
                                ItemModelUtils.override(using2, 0.75F)
                        )
                )
        );
    }

    private void copperTubeModel(ItemModelGenerators itemModels) {
        List<RangeSelectItemModel.Entry> entries = new ArrayList<>();
        for (int i = 1; i <= 25; i++) {
            Identifier modelLocation = itemModels.createFlatItemModel(
                    ModItems.COPPER_TUBE.asItem(),
                    "_" + i,
                    ModelTemplates.FLAT_ITEM
            );

            entries.add(
                    ItemModelUtils.override(
                            ItemModelUtils.plainModel(modelLocation),
                            i == 1 ? 0 : i
                    )
            );
        }

        itemModels.itemModelOutput.accept(
                ModItems.COPPER_TUBE.asItem(),
                ItemModelUtils.rangeSelect(
                        new CopperTubeProperty(),
                        1.0f,
                        entries
                )
        );
    }

    private void fletchedArrowModel(ItemModelGenerators itemModels) {

        Identifier potionOverlay = itemModels.createFlatItemModel(ModItems.FLETCHED_ARROW.get(), "_potion_overlay", ModelTemplates.FLAT_ITEM);

        Map<Item, Identifier> visualItemModels = ArrowPartRegistry.ARROW_PARTS.getEntries().stream()
                .map(DeferredHolder::get)
                .map(ArrowPart::getVisualItem)
                .distinct()
                .collect(Collectors.toMap(
                        visualItem -> visualItem,
                        visualItem -> createFlatItemModel(
                                modIdentifier(
                                        "item/arrow_part/" + getNamespaceLessItemName(visualItem)),
                                itemModels)
                ));

        Map<ArrowPartRegistry.Part, List<SelectItemModel.SwitchCase<ResourceKey<Item>>>> casesByPart =
                ArrowPartRegistry.ARROW_PARTS.getEntries().stream()
                        .map(DeferredHolder::get)
                        .collect(Collectors.groupingBy(
                                ArrowPart::partType,
                                Collectors.collectingAndThen(
                                        Collectors.toMap(
                                                ArrowPart::getVisualItem,
                                                part -> ItemModelUtils.when(
                                                        Objects.requireNonNull(part.visualItem().keyOrNull()),
                                                        ItemModelUtils.plainModel(visualItemModels.get(part.getVisualItem()))
                                                ),
                                                (existing, duplicate) -> existing
                                        ),
                                        map -> new ArrayList<>(map.values())
                                )
                        ));

        itemModels.itemModelOutput.accept(
                ModItems.FLETCHED_ARROW.get(),
                ItemModelUtils.composite(
                        ItemModelUtils.select(
                                new ArrowPartProperty(ArrowPartRegistry.Part.FIN),
                                casesByPart.get(ArrowPartRegistry.Part.FIN)
                        ),
                        ItemModelUtils.select(
                                new ArrowPartProperty(ArrowPartRegistry.Part.SHAFT),
                                casesByPart.get(ArrowPartRegistry.Part.SHAFT)
                        ),
                        ItemModelUtils.select(
                                new ArrowPartProperty(ArrowPartRegistry.Part.HEAD),
                                casesByPart.get(ArrowPartRegistry.Part.HEAD)
                        ),
                        ItemModelUtils.conditional(
                                new ArrowPotionOverlayProperty(),
                                ItemModelUtils.tintedModel(potionOverlay, new Potion()),
                                new EmptyModel.Unbaked()
                        )
                )
        );
    }

    public void createBlockWithItem(DeferredBlock<?> deferredBlock, BlockModelGenerators blockModels, TexturedModel.Provider model) {
        blockModels.createTrivialBlock(deferredBlock.get(), model);
        createBlockItem(deferredBlock, blockModels, model);
    }

    public void createBlockItem(DeferredBlock<?> deferredBlock, BlockModelGenerators blockModels, TexturedModel.Provider model) {
        Block block = deferredBlock.get();
        blockModels.itemModelOutput.accept(deferredBlock.asItem(),
                ItemModelUtils.plainModel(model.get(block).getTemplate().getDefaultModelLocation(block)));
    }

    private void createBlockItem(DeferredBlock<?> deferredBlock, BlockModelGenerators blockModels) {
        Block block = deferredBlock.get();
        Identifier modelLoc = ModelLocationUtils.getModelLocation(block);
        blockModels.itemModelOutput.accept(deferredBlock.asItem(),
                ItemModelUtils.plainModel(modelLoc));
    }

    public void createPathBlockWithItem(DeferredBlock<?> deferredBlock, BlockModelGenerators blockModels) {
        PathBlock block = (PathBlock) deferredBlock.get();


        TextureMapping textureMapping = new TextureMapping()
                .put(TextureSlot.TOP, TextureMapping.getBlockTexture(block))
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(block.getResultBlock()))
                .put(TextureSlot.BOTTOM, TextureMapping.getBlockTexture(block.getResultBlock()));

        Identifier model = ModelTemplates.CUBE_BOTTOM_TOP_INDENTED.create(block, textureMapping, blockModels.modelOutput);

        createRotatedVariant(block, model, blockModels);

        createBlockItem(deferredBlock, blockModels);
    }

    public void createRotatedPillarBlockWithItem(DeferredBlock<?> deferredBlock, BlockModelGenerators blockModels) {
        Block block = deferredBlock.get();
        Identifier Identifier = ModelTemplates.CUBE_COLUMN.create(block, TextureMapping.logColumn(block), blockModels.modelOutput);
        MultiVariant multivariant = BlockModelGenerators.plainVariant(ModelTemplates.CUBE_COLUMN_HORIZONTAL.create(block, TextureMapping.logColumn(block), blockModels.modelOutput));
        blockModels.blockStateOutput.accept(BlockModelGenerators.createRotatedPillarWithHorizontalVariant(block, BlockModelGenerators.plainVariant(Identifier), multivariant));
        createBlockItem(deferredBlock, blockModels);
    }

    public void createArmorItem(ItemModelGenerators itemModels, DeferredItem<?> deferredItem) {
        String path = deferredItem.getId().getPath();
        String armorType;

        if (path.contains("helmet")) {
            armorType = "helmet";
        } else if (path.contains("chestplate") || path.contains("ribcage")) {
            armorType = "chestplate";
        } else if (path.contains("leggings")) {
            armorType = "leggings";
        } else if (path.contains("boots")) {
            armorType = "boots";
        } else {
            armorType = "";
        }

        itemModels.generateDynamicTrimmableItem(deferredItem.get(),
                itemModels.createFlatItemModel(deferredItem.get(), ModelTemplates.FLAT_ITEM),
                ItemModelGenerators.prefixForSlotTrim(armorType), null);
    }

    public void createRotatedVariant(Block block, Identifier model, BlockModelGenerators blockModels) {
        Variant variant = plainModel(model);
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(block, createRotatedVariants(variant)));
    }

    @Override
    protected Stream<? extends Holder<Block>> getKnownBlocks() {
        return ModBlocks.BLOCKS.getEntries().stream();
    }

    @Override
    protected Stream<? extends Holder<Item>> getKnownItems() {
        return ModItems.ITEMS.getEntries().stream()
                .filter(item -> !item.getId().equals(ModItems.GRAPPLING_CROSSBOW.getId()));
    }

}
