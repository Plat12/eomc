package net.plat12.essenceofminecraft.data.gen;

import net.minecraft.advancements.predicates.StatePropertiesPredicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.AlternativesEntry;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.ApplyExplosionDecay;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchBlock;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.block.blocks.AbstractDustBlock;
import net.plat12.essenceofminecraft.block.blocks.CheeseCauldronBlock;
import net.plat12.essenceofminecraft.block.blocks.PathBlock;
import net.plat12.essenceofminecraft.block.blocks.fresco.CreakingFrescoBlock;
import net.plat12.essenceofminecraft.block.blocks.fresco.PortalFrescoBlock;
import net.plat12.essenceofminecraft.block.blocks.fresco.SnifferFrescoBlock;
import net.plat12.essenceofminecraft.block.blocks.fresco.WardenFrescoBlock;
import net.plat12.essenceofminecraft.block.blocks.functional.FireflyJarBlock;
import net.plat12.essenceofminecraft.block.blocks.functional.PowderKegBlock;
import net.plat12.essenceofminecraft.block.blocks.fungi.NetherShelfFungusBlock;
import net.plat12.essenceofminecraft.item.ModItems;

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

public class ModBlockLootTableProvider extends BlockLootSubProvider {
    protected ModBlockLootTableProvider(LootTableSubProvider.Context output) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), output);
    }

    private <T extends Comparable<T> & StringRepresentable> LootItemCondition.Builder hasState(Block block, Property<T> property, T value) {
        return MatchBlock.blockMatches(blocks, block,
                StatePropertiesPredicate.Builder.properties().hasProperty(property, value));
    }

    private LootItemCondition.Builder hasState(Block block, IntegerProperty property, int value) {
        return MatchBlock.blockMatches(blocks, block,
                StatePropertiesPredicate.Builder.properties().hasProperty(property, value));
    }

    private LootItemCondition.Builder hasState(Block block, BooleanProperty property) {
        return MatchBlock.blockMatches(blocks, block,
                StatePropertiesPredicate.Builder.properties().hasProperty(property, true));
    }

    @Override
    protected void generate() {
        List<DeferredBlock<?>> selfDropBlocks = List.of(

                ModBlocks.BLAST_BRICKS,
                ModBlocks.OBSIDIAN_BLAST_BRICKS,
                ModBlocks.NETHER_BLAST_BRICKS,
                ModBlocks.HAMMERBLEND,
                ModBlocks.RAW_HAMMERBLEND,
                ModBlocks.HAMMERBLEND_TRAPDOOR,
                ModBlocks.FILTER,
                ModBlocks.BLAST_CORE,
                ModBlocks.ANCIENT_BRICKS,
                ModBlocks.CHISELED_ANCIENT_BRICKS,
                ModBlocks.ANCIENT_BRICK_STAIRS,
                ModBlocks.ANCIENT_BRICK_WALL,
                ModBlocks.OAK_FLOORBOARDS,
                ModBlocks.DARK_OAK_FLOORBOARDS,
                ModBlocks.SPRUCE_FLOORBOARDS,
                ModBlocks.JUNGLE_FLOORBOARDS,
                ModBlocks.ACACIA_FLOORBOARDS,
                ModBlocks.CRIMSON_FLOORBOARDS,
                ModBlocks.WARPED_FLOORBOARDS,
                ModBlocks.BIRCH_FLOORBOARDS,
                ModBlocks.MANGROVE_FLOORBOARDS,
                ModBlocks.BAMBOO_FLOORBOARDS,
                ModBlocks.CHERRY_FLOORBOARDS,
                ModBlocks.PALE_OAK_FLOORBOARDS,
                ModBlocks.POPLAR_FLOORBOARDS,
                ModBlocks.ACCUMULATOR,
                ModBlocks.BROKEN_ACCUMULATOR,
                ModBlocks.SHATTERPLATE,
                ModBlocks.COPPER_CELL,
                ModBlocks.COPPER_EVALUATOR,
                ModBlocks.SMOKY_IRON_BLOCK,
                ModBlocks.COPPER_ROUTER,
                ModBlocks.COPPER_MODULATOR,
                ModBlocks.SOULSTONE,
                ModBlocks.SOULSTONE_BRICKS,
                ModBlocks.CHISELED_SOULSTONE_BRICKS,
                ModBlocks.SOULSTONE_BRICK_STAIRS,
                ModBlocks.SOULSTONE_BRICK_WALL,
                ModBlocks.EMPTY_FIREFLY_JAR,
                ModBlocks.COPPER_RANDOMIZER,
                ModBlocks.SNAIL_SHELL,
                ModBlocks.GRAPEVINE,
                ModBlocks.COPPER_RELAY,
                ModBlocks.RIDDLED_LOG,
                ModBlocks.RIDDLED_PLANKS,
                ModBlocks.WAXED_RIDDLED_LOG,
                ModBlocks.WAXED_RIDDLED_PLANKS,
                ModBlocks.TERMITE_MOUND,
                ModBlocks.SALT_BLOCK,
                ModBlocks.SALT_DUST,
                ModBlocks.BLAST_CRUCIBLE,
                ModBlocks.BLAST_BRICK_STAIRS,
                ModBlocks.BLAST_BRICK_WALL,
                ModBlocks.NETHER_BLAST_BRICK_STAIRS,
                ModBlocks.NETHER_BLAST_BRICK_WALL,
                ModBlocks.OBSIDIAN_BLAST_BRICK_STAIRS,
                ModBlocks.OBSIDIAN_BLAST_BRICK_WALL,
                ModBlocks.SIFTER,
                ModBlocks.REDSTONE_DIMMER,
                ModBlocks.END_RESCUER,
                ModBlocks.VOID_GLASS_BLOCK,
                ModBlocks.TRANQUILGLASS,
                ModBlocks.CHEESE,
                ModBlocks.COMPACTED_LEAF_LITTER,
                ModBlocks.FRAMING,
                ModBlocks.RUNESTONE
        );

        for (DeferredBlock<?> block : selfDropBlocks) {
            dropSelf(block.get());
        }


        dropOther(ModBlocks.TINCTORIA_PLANT_RED.get(), ModItems.TINCTORIA_SEED_RED.get());
        dropOther(ModBlocks.TINCTORIA_PLANT_GREEN.get(), ModItems.TINCTORIA_SEED_GREEN.get());
        dropOther(ModBlocks.TINCTORIA_PLANT_BLUE.get(), ModItems.TINCTORIA_SEED_BLUE.get());
        dropOther(ModBlocks.TINCTORIA_PLANT_BLACK.get(), ModItems.TINCTORIA_SEED_BLACK.get());
        dropOther(ModBlocks.TINCTORIA_PLANT_BROWN.get(), ModItems.TINCTORIA_SEED_BROWN.get());
        dropOther(ModBlocks.TINCTORIA_PLANT_CYAN.get(), ModItems.TINCTORIA_SEED_CYAN.get());
        dropOther(ModBlocks.TINCTORIA_PLANT_GRAY.get(), ModItems.TINCTORIA_SEED_GRAY.get());
        dropOther(ModBlocks.TINCTORIA_PLANT_LIME.get(), ModItems.TINCTORIA_SEED_LIME.get());
        dropOther(ModBlocks.TINCTORIA_PLANT_LIGHT_GRAY.get(), ModItems.TINCTORIA_SEED_LIGHT_GRAY.get());
        dropOther(ModBlocks.TINCTORIA_PLANT_LIGHT_BLUE.get(), ModItems.TINCTORIA_SEED_LIGHT_BLUE.get());
        dropOther(ModBlocks.TINCTORIA_PLANT_MAGENTA.get(), ModItems.TINCTORIA_SEED_MAGENTA.get());
        dropOther(ModBlocks.TINCTORIA_PLANT_ORANGE.get(), ModItems.TINCTORIA_SEED_ORANGE.get());
        dropOther(ModBlocks.TINCTORIA_PLANT_PINK.get(), ModItems.TINCTORIA_SEED_PINK.get());
        dropOther(ModBlocks.TINCTORIA_PLANT_PURPLE.get(), ModItems.TINCTORIA_SEED_PURPLE.get());
        dropOther(ModBlocks.TINCTORIA_PLANT_WHITE.get(), ModItems.TINCTORIA_SEED_WHITE.get());
        dropOther(ModBlocks.TINCTORIA_PLANT_YELLOW.get(), ModItems.TINCTORIA_SEED_YELLOW.get());
        dropOther(ModBlocks.TINCTORIA_PLANT_RAINBOW.get(), ModItems.TINCTORIA_SEED_RAINBOW.get());
        dropOther(ModBlocks.FLAGSTONE.get(), ((PathBlock) ModBlocks.FLAGSTONE.get()).getResultBlock());
        dropOther(ModBlocks.SANDSTONE_FLAGSTONE.get(), ((PathBlock) ModBlocks.SANDSTONE_FLAGSTONE.get()).getResultBlock());
        dropOther(ModBlocks.RED_SANDSTONE_FLAGSTONE.get(), ((PathBlock) ModBlocks.RED_SANDSTONE_FLAGSTONE.get()).getResultBlock());
        dropOther(ModBlocks.DEEPSLATE_FLAGSTONE.get(), ((PathBlock) ModBlocks.DEEPSLATE_FLAGSTONE.get()).getResultBlock());
        dropOther(ModBlocks.BLACKSTONE_FLAGSTONE.get(), ((PathBlock) ModBlocks.BLACKSTONE_FLAGSTONE.get()).getResultBlock());
        dropOther(ModBlocks.NETHERRACK_FLAGSTONE.get(), ((PathBlock) ModBlocks.NETHERRACK_FLAGSTONE.get()).getResultBlock());
        dropOther(ModBlocks.RECORDING_JUKEBOX.get(), Items.JUKEBOX);


        add(ModBlocks.HAMMERBLEND_DOOR.get(), block -> createDoorTable(ModBlocks.HAMMERBLEND_DOOR.get()));
        Stream.of(ModBlocks.ANCIENT_BRICK_SLAB, ModBlocks.SOULSTONE_BRICK_SLAB, ModBlocks.BLAST_BRICK_SLAB,
                        ModBlocks.NETHER_BLAST_BRICK_SLAB, ModBlocks.OBSIDIAN_BLAST_BRICK_SLAB)
                .forEach(b -> add(b.get(), this::createSlabItemTable));


        add(ModBlocks.SMOKY_IRON_ORE.get(),
                block -> createMultipleOreDrops(ModBlocks.SMOKY_IRON_ORE.get(), ModItems.SMOKY_IRON_NUGGET.get(), 1, 3));

        add(ModBlocks.VOID_GLASS_ORE.get(),
                block -> createMultipleOreDrops(ModBlocks.VOID_GLASS_ORE.get(), ModItems.VOID_GLASS_SHARD.get(), 1, 3));


        add(ModBlocks.CRIMSON_SHELF_FUNGUS.get(), block -> createPartsTable(block, NetherShelfFungusBlock.TOP, NetherShelfFungusBlock.BOTTOM));
        add(ModBlocks.WARPED_SHELF_FUNGUS.get(), block -> createPartsTable(block, NetherShelfFungusBlock.TOP, NetherShelfFungusBlock.BOTTOM));

        add(ModBlocks.CREAKING_FRESCO.get(), block -> createFrescoTable(block, CreakingFrescoBlock.PIECE));
        add(ModBlocks.PORTAL_FRESCO.get(), block -> createFrescoTable(block, PortalFrescoBlock.PIECE));
        add(ModBlocks.SNIFFER_FRESCO.get(), block -> createFrescoTable(block, SnifferFrescoBlock.PIECE));
        add(ModBlocks.WARDEN_FRESCO.get(), block -> createFrescoTable(block, WardenFrescoBlock.PIECE));

        add(ModBlocks.FIREFLY_JAR.get(), this::createFireflyJarTable);
        add(ModBlocks.SOUL_POWDER.get(), block -> createDustTable(block, ModItems.SOUL_POWDER_DUST));
        add(ModBlocks.SAWDUST.get(), block -> createDustTable(block, ModItems.SAWDUST));
        add(ModBlocks.POWDER_KEG.get(), this::createPowderKegTable);
        add(ModBlocks.SALTY_CAULDRON.get(), LootTable.lootTable()
                .withPool(LootPool.lootPool().name("essenceofminecraft:salty_cauldron_self").add(LootItem.lootTableItem(Items.CAULDRON)))
                .withPool(LootPool.lootPool().name("essenceofminecraft:salty_cauldron_salt").add(LootItem.lootTableItem(ModBlocks.SALT_DUST)
                        .apply(SetItemCountFunction.setCount(ContextIntProviders.exactly(3)))))
                .apply(ApplyExplosionDecay.explosionDecay()));

        add(ModBlocks.CHEESE_CAULDRON.get(), block -> LootTable.lootTable()
                .withPool(LootPool.lootPool().name("essenceofminecraft:cheese_cauldron_self").add(LootItem.lootTableItem(Items.CAULDRON)))
                .withPool(LootPool.lootPool().name("essenceofminecraft:cheese_cauldron_cheese").add(LootItem.lootTableItem(ModBlocks.CHEESE))
                        .when(hasState(block, CheeseCauldronBlock.AGE, CheeseCauldronBlock.MAX_AGE)))
                .apply(ApplyExplosionDecay.explosionDecay()));

        add(Blocks.JUNGLE_LEAVES, block -> createLeavesDrops(block, Blocks.JUNGLE_SAPLING, NORMAL_LEAVES_SAPLING_CHANCES));
    }

    private LootTable.Builder createPartsTable(Block block, BooleanProperty... parts) {
        Item item = BuiltInRegistries.ITEM.getValue(BuiltInRegistries.BLOCK.getKey(block));
        LootTable.Builder table = LootTable.lootTable();
        for (BooleanProperty part : parts) {
            table.withPool(LootPool.lootPool().add(LootItem.lootTableItem(item).when(hasState(block, part))));
        }
        return table;
    }

    private LootTable.Builder createFrescoTable(Block block, IntegerProperty piece) {
        Identifier fresco = BuiltInRegistries.BLOCK.getKey(block);
        return createAlternativesTable(piece.getPossibleValues().stream().map(index ->
                LootItem.lootTableItem(BuiltInRegistries.ITEM.getValue(fresco.withSuffix("_piece_" + index)))
                        .when(hasState(block, piece, index))));
    }

    private LootTable.Builder createDustTable(Block block, ItemLike dust) {
        return createAlternativesTable(AbstractDustBlock.LEVEL.getPossibleValues().stream().map(level ->
                LootItem.lootTableItem(dust)
                        .when(hasState(block, AbstractDustBlock.LEVEL, level))
                        .apply(SetItemCountFunction.setCount(ContextIntProviders.exactly(level)))));
    }

    private LootTable.Builder createAlternativesTable(Stream<? extends LootPoolEntryContainer.Builder<?>> entries) {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool().add(AlternativesEntry.alternatives(entries.toArray(LootPoolEntryContainer.Builder<?>[]::new))))
                .apply(ApplyExplosionDecay.explosionDecay());
    }

    private LootTable.Builder createFireflyJarTable(Block block) {
        LootPool.Builder pool = LootPool.lootPool();
        for (FireflyJarBlock.FireflyVariant variant : FireflyJarBlock.FireflyVariant.values()) {
            String suffix = variant == FireflyJarBlock.FireflyVariant.NORMAL ? "" : "_" + variant.getSerializedName();
            Item jar = BuiltInRegistries.ITEM.getValue(BuiltInRegistries.BLOCK.getKey(block).withSuffix(suffix));
            pool.add(LootItem.lootTableItem(jar).when(hasState(block, FireflyJarBlock.VARIANT, variant)));
        }
        return LootTable.lootTable().withPool(pool).apply(ApplyExplosionDecay.explosionDecay());
    }

    private LootTable.Builder createPowderKegTable(Block block) {
        LootPool.Builder gunpowder = LootPool.lootPool().name("essenceofminecraft:powder_keg_gunpowder");
        for (int amount : PowderKegBlock.GUNPOWDER_AMOUNT.getPossibleValues()) {
            gunpowder.add(LootItem.lootTableItem(Items.GUNPOWDER)
                    .when(hasState(block, PowderKegBlock.GUNPOWDER_AMOUNT, amount))
                    .apply(SetItemCountFunction.setCount(ContextIntProviders.exactly(amount))));
        }
        return LootTable.lootTable()
                .withPool(LootPool.lootPool().name("essenceofminecraft:powder_keg_self").add(LootItem.lootTableItem(block)))
                .withPool(gunpowder);
    }


    protected LootTable.Builder createMultipleOreDrops(Block pBlock, Item item, int minDrops, int maxDrops) {
        return this.createSilkTouchDispatchTable(pBlock,
                this.applyExplosionDecay(pBlock, LootItem.lootTableItem(item)
                        .apply(SetItemCountFunction.setCount(ContextIntProviders.between(minDrops, maxDrops)))
                        .apply(ApplyBonusCount.addOreBonusCount(this.enchantments.getOrThrow(Enchantments.FORTUNE)))));
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return Stream.concat(ModBlocks.BLOCKS.getEntries().stream().<Block>map(DeferredHolder::value), Stream.of(Blocks.JUNGLE_LEAVES))
                .toList();
    }
}
