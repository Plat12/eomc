package net.plat12.essenceofminecraft.data.gen;


import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;
import net.neoforged.neoforge.common.loot.CanItemPerformAbility;
import net.neoforged.neoforge.common.loot.LootTableIdCondition;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.item.ModItems;
import net.plat12.essenceofminecraft.loot.modifier.*;
import net.plat12.essenceofminecraft.loot.util.EssenceLootConfig;
import net.plat12.essenceofminecraft.loot.util.ItemLootConfig;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;


public class ModGlobalLootModifiersProvider extends GlobalLootModifierProvider {

    public static final List<ItemLike> GLYPH_SHERDS = List.of(ModItems.GLYPH_SHERD_BLANK,
            ModItems.GLYPH_SHERD_A, ModItems.GLYPH_SHERD_B, ModItems.GLYPH_SHERD_C, ModItems.GLYPH_SHERD_D, ModItems.GLYPH_SHERD_E,
            ModItems.GLYPH_SHERD_F, ModItems.GLYPH_SHERD_G, ModItems.GLYPH_SHERD_H, ModItems.GLYPH_SHERD_I, ModItems.GLYPH_SHERD_J,
            ModItems.GLYPH_SHERD_K, ModItems.GLYPH_SHERD_L, ModItems.GLYPH_SHERD_M, ModItems.GLYPH_SHERD_N, ModItems.GLYPH_SHERD_O,
            ModItems.GLYPH_SHERD_P, ModItems.GLYPH_SHERD_Q, ModItems.GLYPH_SHERD_R, ModItems.GLYPH_SHERD_S, ModItems.GLYPH_SHERD_T,
            ModItems.GLYPH_SHERD_U, ModItems.GLYPH_SHERD_V, ModItems.GLYPH_SHERD_W, ModItems.GLYPH_SHERD_X, ModItems.GLYPH_SHERD_Y,
            ModItems.GLYPH_SHERD_Z);


    public ModGlobalLootModifiersProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    public static void addItemToLootList(List<ItemLootConfig> lootList, Item item, float chance, int minCount, int maxCount) {
        lootList.add(new ItemLootConfig(item, chance, minCount, maxCount));
    }

    public static void addItemToLootList(List<ItemLootConfig> lootList, Item item, float chance) {
        lootList.add(new ItemLootConfig(item, chance, 1, 1));
    }

    @Override
    protected void start() {
        List<ItemLootConfig> archaeologyTrailRuinsRareLoot = new ArrayList<>();
        List<LootEntry> archaeologyTrailRuinsRareItems = Arrays.asList(
                new LootEntry(ModItems.ANCIENT_FRAGMENT_PICKAXE.get(), 0.083333f),
                new LootEntry(ModItems.ANCIENT_FRAGMENT_SHOVEL.get(), 0.083333f),
                new LootEntry(ModItems.ANCIENT_FRAGMENT_AXE.get(), 0.083333f),
                new LootEntry(ModItems.ANCIENT_FRAGMENT_HOE.get(), 0.083333f),
                new LootEntry(ModItems.ANCIENT_FRAGMENT_HANDLE.get(), 0.083333f),
                new LootEntry(ModItems.ANCIENT_FRAGMENT_ARMOR.get(), 0.083333f),
                new LootEntry(Items.HOST_ARMOR_TRIM_SMITHING_TEMPLATE, 0.083333f),
                new LootEntry(Items.RAISER_ARMOR_TRIM_SMITHING_TEMPLATE, 0.083333f),
                new LootEntry(Items.SHAPER_ARMOR_TRIM_SMITHING_TEMPLATE, 0.083333f),
                new LootEntry(Items.WAYFINDER_ARMOR_TRIM_SMITHING_TEMPLATE, 0.083333f),
                new LootEntry(Items.MUSIC_DISC_RELIC, 0.083333f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_0.get(), 0.00595f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_1.get(), 0.00595f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_2.get(), 0.00595f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_3.get(), 0.00595f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_4.get(), 0.00595f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_5.get(), 0.00595f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_6.get(), 0.00595f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_7.get(), 0.00595f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_8.get(), 0.00595f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_9.get(), 0.00595f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_10.get(), 0.00595f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_11.get(), 0.00595f)
        );

        for (LootEntry entry : archaeologyTrailRuinsRareItems) {
            addItemToLootList(archaeologyTrailRuinsRareLoot, entry.item(), entry.chance());
        }

        List<ItemLootConfig> archaeologyTrailRuinsCommonLoot = new ArrayList<>();
        List<LootEntry> archaeologyTrailRuinsCommonItems = Arrays.asList(
                new LootEntry(ModItems.ANCIENT_BRICK.get(), 0.088f),
                new LootEntry(Items.DYED_CANDLE.pick(DyeColor.BROWN), 0.044f),
                new LootEntry(Items.COPPER_INGOT, 0.044f),
                new LootEntry(ModBlocks.SNAIL_SHELL.asItem(), 0.044f),
                new LootEntry(Items.EMERALD, 0.044f),
                new LootEntry(Items.DYED_CANDLE.pick(DyeColor.GREEN), 0.044f),
                new LootEntry(Items.DYED_CANDLE.pick(DyeColor.PURPLE), 0.044f),
                new LootEntry(Items.DYED_CANDLE.pick(DyeColor.RED), 0.044f),
                new LootEntry(Items.STAINED_GLASS_PANE.pick(DyeColor.BLUE), 0.044f),
                new LootEntry(Items.BEETROOT_SEEDS, 0.022f),
                new LootEntry(Items.HEARTBREAK_POTTERY_SHERD, 0.022f),
                new LootEntry(Items.HEART_POTTERY_SHERD, 0.022f),
                new LootEntry(Items.FRIEND_POTTERY_SHERD, 0.022f),
                new LootEntry(Items.FLOWER_POT, 0.022f),
                new LootEntry(Items.LEAD, 0.022f),
                new LootEntry(Items.STAINED_GLASS_PANE.pick(DyeColor.LIGHT_BLUE), 0.022f),
                new LootEntry(Items.STAINED_GLASS_PANE.pick(DyeColor.MAGENTA), 0.022f),
                new LootEntry(Items.HOWL_POTTERY_SHERD, 0.022f),
                new LootEntry(Items.STAINED_GLASS_PANE.pick(DyeColor.PINK), 0.022f),
                new LootEntry(Items.STAINED_GLASS_PANE.pick(DyeColor.PURPLE), 0.022f),
                new LootEntry(Items.STAINED_GLASS_PANE.pick(DyeColor.RED), 0.022f),
                new LootEntry(Items.SPRUCE_HANGING_SIGN, 0.022f),
                new LootEntry(Items.DANGER_POTTERY_SHERD, 0.022f),
                new LootEntry(Items.BURN_POTTERY_SHERD, 0.022f),
                new LootEntry(Items.SHEAF_POTTERY_SHERD, 0.022f),
                new LootEntry(Items.GOLD_NUGGET, 0.022f),
                new LootEntry(ModItems.SNIFFER_FRESCO_PIECE_0.get(), 0.0103529f),
                new LootEntry(ModItems.SNIFFER_FRESCO_PIECE_1.get(), 0.0103529f),
                new LootEntry(ModItems.SNIFFER_FRESCO_PIECE_2.get(), 0.0103529f),
                new LootEntry(ModItems.SNIFFER_FRESCO_PIECE_3.get(), 0.0103529f),
                new LootEntry(ModItems.SNIFFER_FRESCO_PIECE_4.get(), 0.0103529f),
                new LootEntry(ModItems.SNIFFER_FRESCO_PIECE_5.get(), 0.0103529f),
                new LootEntry(ModItems.SNIFFER_FRESCO_PIECE_6.get(), 0.0103529f),
                new LootEntry(ModItems.SNIFFER_FRESCO_PIECE_7.get(), 0.0103529f),
                new LootEntry(ModItems.PORTAL_FRESCO_PIECE_0.get(), 0.0103529f),
                new LootEntry(ModItems.PORTAL_FRESCO_PIECE_1.get(), 0.0103529f),
                new LootEntry(ModItems.PORTAL_FRESCO_PIECE_2.get(), 0.0103529f),
                new LootEntry(ModItems.PORTAL_FRESCO_PIECE_3.get(), 0.0103529f),
                new LootEntry(ModItems.PORTAL_FRESCO_PIECE_4.get(), 0.0103529f),
                new LootEntry(ModItems.PORTAL_FRESCO_PIECE_5.get(), 0.0103529f),
                new LootEntry(ModItems.PORTAL_FRESCO_PIECE_6.get(), 0.0103529f),
                new LootEntry(ModItems.PORTAL_FRESCO_PIECE_7.get(), 0.0103529f),
                new LootEntry(ModItems.PORTAL_FRESCO_PIECE_8.get(), 0.0103529f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_0.get(), 0.00275f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_1.get(), 0.00275f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_2.get(), 0.00275f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_3.get(), 0.00275f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_4.get(), 0.00275f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_5.get(), 0.00275f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_6.get(), 0.00275f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_7.get(), 0.00275f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_8.get(), 0.00275f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_9.get(), 0.00275f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_10.get(), 0.00275f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_11.get(), 0.00275f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_12.get(), 0.00275f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_13.get(), 0.00275f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_14.get(), 0.00275f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_15.get(), 0.00275f)
        );
        archaeologyTrailRuinsCommonItems = addGlyphSherds(archaeologyTrailRuinsCommonItems, 0.133f);


        for (LootEntry entry : archaeologyTrailRuinsCommonItems) {
            addItemToLootList(archaeologyTrailRuinsCommonLoot, entry.item(), entry.chance());
        }

        List<LootEntry> archaeologyOceanRuinColdItems = Arrays.asList(
                new LootEntry(ModItems.ANCIENT_FRAGMENT_HANDLE.get(), 0.133f),
                new LootEntry(Items.EMERALD, 0.133f),
                new LootEntry(Items.PRISMARINE_SHARD, 0.133f),
                new LootEntry(ModItems.ANCIENT_FRAGMENT_AXE.get(), 0.133f),
                new LootEntry(Items.BLADE_POTTERY_SHERD, 0.133f),
                new LootEntry(Items.COAST_ARMOR_TRIM_SMITHING_TEMPLATE, 0.067f),
                new LootEntry(Items.EXPLORER_POTTERY_SHERD, 0.067f),
                new LootEntry(Items.MOURNER_POTTERY_SHERD, 0.067f),
                new LootEntry(Items.PLENTY_POTTERY_SHERD, 0.067f),
                new LootEntry(Items.NAUTILUS_SHELL, 0.067f),
                new LootEntry(ModBlocks.SNAIL_SHELL.asItem(), 0.067f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_0.get(), 0.00595f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_1.get(), 0.00595f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_2.get(), 0.00595f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_3.get(), 0.00595f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_4.get(), 0.00595f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_5.get(), 0.00595f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_6.get(), 0.00595f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_7.get(), 0.00595f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_8.get(), 0.00595f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_9.get(), 0.00595f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_10.get(), 0.00595f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_11.get(), 0.00595f),
                new LootEntry(ModItems.SNIFFER_FRESCO_PIECE_0.get(), 0.00595f),
                new LootEntry(ModItems.SNIFFER_FRESCO_PIECE_1.get(), 0.00595f),
                new LootEntry(ModItems.SNIFFER_FRESCO_PIECE_2.get(), 0.00595f),
                new LootEntry(ModItems.SNIFFER_FRESCO_PIECE_3.get(), 0.00595f),
                new LootEntry(ModItems.SNIFFER_FRESCO_PIECE_4.get(), 0.00595f),
                new LootEntry(ModItems.SNIFFER_FRESCO_PIECE_5.get(), 0.00595f),
                new LootEntry(ModItems.SNIFFER_FRESCO_PIECE_6.get(), 0.00595f),
                new LootEntry(ModItems.SNIFFER_FRESCO_PIECE_7.get(), 0.00595f),
                new LootEntry(ModItems.PORTAL_FRESCO_PIECE_0.get(), 0.00595f),
                new LootEntry(ModItems.PORTAL_FRESCO_PIECE_1.get(), 0.00595f),
                new LootEntry(ModItems.PORTAL_FRESCO_PIECE_2.get(), 0.00595f),
                new LootEntry(ModItems.PORTAL_FRESCO_PIECE_3.get(), 0.00595f),
                new LootEntry(ModItems.PORTAL_FRESCO_PIECE_4.get(), 0.00595f),
                new LootEntry(ModItems.PORTAL_FRESCO_PIECE_5.get(), 0.00595f),
                new LootEntry(ModItems.PORTAL_FRESCO_PIECE_6.get(), 0.00595f),
                new LootEntry(ModItems.PORTAL_FRESCO_PIECE_7.get(), 0.00595f),
                new LootEntry(ModItems.PORTAL_FRESCO_PIECE_8.get(), 0.00595f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_0.get(), 0.00595f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_1.get(), 0.00595f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_2.get(), 0.00595f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_3.get(), 0.00595f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_4.get(), 0.00595f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_5.get(), 0.00595f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_6.get(), 0.00595f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_7.get(), 0.00595f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_8.get(), 0.00595f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_9.get(), 0.00595f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_10.get(), 0.00595f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_11.get(), 0.00595f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_12.get(), 0.00595f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_13.get(), 0.00595f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_14.get(), 0.00595f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_15.get(), 0.00595f)
        );
        archaeologyOceanRuinColdItems = addGlyphSherds(archaeologyOceanRuinColdItems, 0.133f);


        List<ItemLootConfig> archaeologyOceanRuinColdLoot = new ArrayList<>();
        for (LootEntry entry : archaeologyOceanRuinColdItems) {
            addItemToLootList(archaeologyOceanRuinColdLoot, entry.item(), entry.chance());
        }


        List<LootEntry> archaeologyOceanRuinWarmItems = Arrays.asList(
                new LootEntry(ModItems.ANCIENT_FRAGMENT_HANDLE.get(), 0.133f),
                new LootEntry(Items.EMERALD, 0.133f),
                new LootEntry(Items.GOLD_NUGGET, 0.133f),
                new LootEntry(Items.COPPER_INGOT, 0.133f),
                new LootEntry(ModItems.ANCIENT_FRAGMENT_SHOVEL.get(), 0.133f),
                new LootEntry(Items.ANGLER_POTTERY_SHERD, 0.067f),
                new LootEntry(Items.SHELTER_POTTERY_SHERD, 0.067f),
                new LootEntry(Items.SNIFFER_EGG, 0.067f),
                new LootEntry(Items.SNORT_POTTERY_SHERD, 0.067f),
                new LootEntry(Items.SPONGE, 0.067f),
                new LootEntry(ModBlocks.SNAIL_SHELL.asItem(), 0.067f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_0.get(), 0.00595f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_1.get(), 0.00595f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_2.get(), 0.00595f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_3.get(), 0.00595f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_4.get(), 0.00595f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_5.get(), 0.00595f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_6.get(), 0.00595f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_7.get(), 0.00595f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_8.get(), 0.00595f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_9.get(), 0.00595f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_10.get(), 0.00595f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_11.get(), 0.00595f),
                new LootEntry(ModItems.SNIFFER_FRESCO_PIECE_0.get(), 0.00595f),
                new LootEntry(ModItems.SNIFFER_FRESCO_PIECE_1.get(), 0.00595f),
                new LootEntry(ModItems.SNIFFER_FRESCO_PIECE_2.get(), 0.00595f),
                new LootEntry(ModItems.SNIFFER_FRESCO_PIECE_3.get(), 0.00595f),
                new LootEntry(ModItems.SNIFFER_FRESCO_PIECE_4.get(), 0.00595f),
                new LootEntry(ModItems.SNIFFER_FRESCO_PIECE_5.get(), 0.00595f),
                new LootEntry(ModItems.SNIFFER_FRESCO_PIECE_6.get(), 0.00595f),
                new LootEntry(ModItems.SNIFFER_FRESCO_PIECE_7.get(), 0.00595f),
                new LootEntry(ModItems.PORTAL_FRESCO_PIECE_0.get(), 0.00595f),
                new LootEntry(ModItems.PORTAL_FRESCO_PIECE_1.get(), 0.00595f),
                new LootEntry(ModItems.PORTAL_FRESCO_PIECE_2.get(), 0.00595f),
                new LootEntry(ModItems.PORTAL_FRESCO_PIECE_3.get(), 0.00595f),
                new LootEntry(ModItems.PORTAL_FRESCO_PIECE_4.get(), 0.00595f),
                new LootEntry(ModItems.PORTAL_FRESCO_PIECE_5.get(), 0.00595f),
                new LootEntry(ModItems.PORTAL_FRESCO_PIECE_6.get(), 0.00595f),
                new LootEntry(ModItems.PORTAL_FRESCO_PIECE_7.get(), 0.00595f),
                new LootEntry(ModItems.PORTAL_FRESCO_PIECE_8.get(), 0.00595f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_0.get(), 0.00595f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_1.get(), 0.00595f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_2.get(), 0.00595f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_3.get(), 0.00595f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_4.get(), 0.00595f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_5.get(), 0.00595f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_6.get(), 0.00595f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_7.get(), 0.00595f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_8.get(), 0.00595f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_9.get(), 0.00595f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_10.get(), 0.00595f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_11.get(), 0.00595f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_12.get(), 0.00595f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_13.get(), 0.00595f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_14.get(), 0.00595f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_15.get(), 0.00595f)
        );
        archaeologyOceanRuinWarmItems = addGlyphSherds(archaeologyOceanRuinWarmItems, 0.133f);

        List<ItemLootConfig> archaeologyOceanRuinWarmLoot = new ArrayList<>();
        for (LootEntry entry : archaeologyOceanRuinWarmItems) {
            addItemToLootList(archaeologyOceanRuinWarmLoot, entry.item(), entry.chance());
        }


        List<LootEntry> archaeologyDesertWellItems = Arrays.asList(
                new LootEntry(Items.ARMS_UP_POTTERY_SHERD, 0.25f),
                new LootEntry(Items.BREWER_POTTERY_SHERD, 0.25f),
                new LootEntry(ModItems.ANCIENT_BRICK.get(), 0.125f),
                new LootEntry(Items.DIAMOND, 0.125f),
                new LootEntry(ModItems.ANCIENT_FRAGMENT_ARMOR.get(), 0.125f),
                new LootEntry(Items.EMERALD, 0.125f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_0.get(), 0.005555f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_1.get(), 0.005555f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_2.get(), 0.005555f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_3.get(), 0.005555f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_4.get(), 0.005555f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_5.get(), 0.005555f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_6.get(), 0.005555f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_7.get(), 0.005555f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_8.get(), 0.005555f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_9.get(), 0.005555f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_10.get(), 0.005555f),
                new LootEntry(ModItems.WARDEN_FRESCO_PIECE_11.get(), 0.005555f),
                new LootEntry(ModItems.SNIFFER_FRESCO_PIECE_0.get(), 0.005555f),
                new LootEntry(ModItems.SNIFFER_FRESCO_PIECE_1.get(), 0.005555f),
                new LootEntry(ModItems.SNIFFER_FRESCO_PIECE_2.get(), 0.005555f),
                new LootEntry(ModItems.SNIFFER_FRESCO_PIECE_3.get(), 0.005555f),
                new LootEntry(ModItems.SNIFFER_FRESCO_PIECE_4.get(), 0.005555f),
                new LootEntry(ModItems.SNIFFER_FRESCO_PIECE_5.get(), 0.005555f),
                new LootEntry(ModItems.SNIFFER_FRESCO_PIECE_6.get(), 0.005555f),
                new LootEntry(ModItems.SNIFFER_FRESCO_PIECE_7.get(), 0.005555f),
                new LootEntry(ModItems.PORTAL_FRESCO_PIECE_0.get(), 0.005555f),
                new LootEntry(ModItems.PORTAL_FRESCO_PIECE_1.get(), 0.005555f),
                new LootEntry(ModItems.PORTAL_FRESCO_PIECE_2.get(), 0.005555f),
                new LootEntry(ModItems.PORTAL_FRESCO_PIECE_3.get(), 0.005555f),
                new LootEntry(ModItems.PORTAL_FRESCO_PIECE_4.get(), 0.005555f),
                new LootEntry(ModItems.PORTAL_FRESCO_PIECE_5.get(), 0.005555f),
                new LootEntry(ModItems.PORTAL_FRESCO_PIECE_6.get(), 0.005555f),
                new LootEntry(ModItems.PORTAL_FRESCO_PIECE_7.get(), 0.005555f),
                new LootEntry(ModItems.PORTAL_FRESCO_PIECE_8.get(), 0.005555f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_0.get(), 0.005555f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_1.get(), 0.005555f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_2.get(), 0.005555f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_3.get(), 0.005555f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_4.get(), 0.005555f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_5.get(), 0.005555f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_6.get(), 0.005555f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_7.get(), 0.005555f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_8.get(), 0.005555f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_9.get(), 0.005555f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_10.get(), 0.005555f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_11.get(), 0.005555f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_12.get(), 0.005555f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_13.get(), 0.005555f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_14.get(), 0.005555f),
                new LootEntry(ModItems.CREAKING_FRESCO_PIECE_15.get(), 0.005555f)
        );
        archaeologyDesertWellItems = addGlyphSherds(archaeologyDesertWellItems, 0.25f);
        List<ItemLootConfig> archaeologyDesertWellLoot = new ArrayList<>();
        for (LootEntry entry : archaeologyDesertWellItems) {
            addItemToLootList(archaeologyDesertWellLoot, entry.item(), entry.chance());
        }


        List<ItemLootConfig> entitiesGoatLoot = new ArrayList<>();
        entitiesGoatLoot.add(new ItemLootConfig(Items.GOAT_HORN, 0.005f, 1, 2));
        entitiesGoatLoot.add(new ItemLootConfig(ModItems.RAW_CHEVON.get(), 1f, 1, 4));

        List<ItemLootConfig> entitiesHoglinLoot = new ArrayList<>();
        entitiesHoglinLoot.add(new ItemLootConfig(ModItems.HOGLIN_SHANK.get(), 1f, 1, 1));
        entitiesHoglinLoot.add(new ItemLootConfig(ModItems.HOGLIN_SHANK.get(), 0.25f, 1, 1));
        entitiesHoglinLoot.add(new ItemLootConfig(ModItems.HOGLIN_SHANK.get(), 0.125f, 1, 1));
        entitiesHoglinLoot.add(new ItemLootConfig(ModItems.HOGLIN_SHANK.get(), 0.0625f, 1, 1));


        List<ItemLootConfig> entitiesZoglinLoot = new ArrayList<>();
        entitiesZoglinLoot.add(new ItemLootConfig(ModItems.ZOGLIN_SHANK.get(), 0.25f, 1, 1));
        entitiesZoglinLoot.add(new ItemLootConfig(ModItems.ZOGLIN_SHANK.get(), 0.125f, 1, 1));
        entitiesZoglinLoot.add(new ItemLootConfig(ModItems.ZOGLIN_SHANK.get(), 0.0625f, 1, 1));


        List<ItemLootConfig> entitiesIronGolemLoot = new ArrayList<>();
        entitiesIronGolemLoot.add(new ItemLootConfig(Items.POPPY, 1f, 0, 2));



        List<ItemLootConfig> blocksLapisOreLoot = new ArrayList<>();
        blocksLapisOreLoot.add(new ItemLootConfig(ModItems.MYSTIC_ESSENCE.get(), 1f, 0, 6));

        List<ItemLootConfig> blocksAmethystClusterLoot = new ArrayList<>();
        blocksAmethystClusterLoot.add(new ItemLootConfig(ModItems.MYSTIC_ESSENCE.get(), 1f, 0, 5));

        List<ItemLootConfig> blocksSculkLoot = new ArrayList<>();
        blocksSculkLoot.add(new ItemLootConfig(ModItems.MYSTIC_ESSENCE.get(), 1f, 0, 1));

        List<ItemLootConfig> blocksGlowstoneLoot = new ArrayList<>();
        blocksGlowstoneLoot.add(new ItemLootConfig(ModItems.MYSTIC_ESSENCE.get(), 1f, 0, 8));

        List<ItemLootConfig> blocksNetherQuartzLoot = new ArrayList<>();
        blocksNetherQuartzLoot.add(new ItemLootConfig(ModItems.MYSTIC_ESSENCE.get(), 1f, 1, 6));

        List<ItemLootConfig> blocksSpawnerLoot = new ArrayList<>();
        blocksSpawnerLoot.add(new ItemLootConfig(ModItems.MYSTIC_ESSENCE.get(), 1f, 32, 128));


        List<ItemLootConfig> gameplaySnifferDiggingLoot = new ArrayList<>();
        gameplaySnifferDiggingLoot.add(new ItemLootConfig(Items.PITCHER_POD, 0.25f, 1, 1));
        gameplaySnifferDiggingLoot.add(new ItemLootConfig(Items.TORCHFLOWER_SEEDS, 0.25f, 1, 1));
        gameplaySnifferDiggingLoot.add(new ItemLootConfig(ModItems.TINCTORIA_SEED_UNPRIMED.get(), 0.25f, 1, 1));
        gameplaySnifferDiggingLoot.add(new ItemLootConfig(ModItems.TINCTORIA_SEED_RAINBOW.get(), 0.02f, 1, 1));
        gameplaySnifferDiggingLoot.add(new ItemLootConfig(ModItems.WANDERVINE_SEEDS.get(), 0.25f, 1, 1));


        add("replace_archaeology_trail_ruins_rare", new ReplaceLootModifier(Optional.of(Holder.direct(
                LootTableIdCondition.builder(Identifier.parse("archaeology/trail_ruins_rare")).build())),
                archaeologyTrailRuinsRareLoot, true));

        add("replace_archaeology_trail_ruins_common", new ReplaceLootModifier(Optional.of(Holder.direct(
                LootTableIdCondition.builder(Identifier.parse("archaeology/trail_ruins_common")).build())),
                archaeologyTrailRuinsCommonLoot, true));

        add("replace_archaeology_ocean_ruin_cold", new ReplaceLootModifier(Optional.of(Holder.direct(
                LootTableIdCondition.builder(Identifier.parse("archaeology/ocean_ruin_cold")).build())),
                archaeologyOceanRuinColdLoot, true));

        add("replace_archaeology_ocean_ruin_warm", new ReplaceLootModifier(Optional.of(Holder.direct(
                LootTableIdCondition.builder(Identifier.parse("archaeology/ocean_ruin_warm")).build())),
                archaeologyOceanRuinWarmLoot, true));

        add("replace_archaeology_desert_well", new ReplaceLootModifier(Optional.of(Holder.direct(
                LootTableIdCondition.builder(Identifier.parse("archaeology/desert_well")).build())),
                archaeologyDesertWellLoot, true));

        add("replace_entities_goat", new ReplaceLootModifier(Optional.of(Holder.direct(
                LootTableIdCondition.builder(Identifier.parse("entities/goat")).build())),
                entitiesGoatLoot, false));

        add("replace_entities_hoglin", new ReplaceLootModifier(Optional.of(Holder.direct(
                LootTableIdCondition.builder(Identifier.parse("entities/hoglin")).build())),
                entitiesHoglinLoot, false));

        add("replace_entities_zoglin", new ReplaceLootModifier(Optional.of(Holder.direct(
                LootTableIdCondition.builder(Identifier.parse("entities/zoglin")).build())),
                entitiesZoglinLoot, false));


        add("replace_entities_iron_golem", new ReplaceLootModifier(Optional.of(Holder.direct(
                LootTableIdCondition.builder(Identifier.parse("entities/iron_golem")).build())),
                entitiesIronGolemLoot, false));


        add("add_blocks_lapis_ore", new AddLootModifier(Optional.of(Holder.direct(
                LootTableIdCondition.builder(Identifier.parse("blocks/lapis_ore")).build())),
                blocksLapisOreLoot, false));

        add("add_blocks_deepslate_lapis_ore", new AddLootModifier(Optional.of(Holder.direct(
                LootTableIdCondition.builder(Identifier.parse("blocks/deepslate_lapis_ore")).build())),
                blocksLapisOreLoot, false));


        add("add_blocks_amethyst_cluster", new AddLootModifier(Optional.of(Holder.direct(
                LootTableIdCondition.builder(Identifier.parse("blocks/amethyst_cluster")).build())),
                blocksAmethystClusterLoot, false));


        add("add_blocks_sculk", new AddLootModifier(Optional.of(Holder.direct(
                LootTableIdCondition.builder(Identifier.parse("blocks/sculk")).build())),
                blocksSculkLoot, false));


        add("add_blocks_glowstone", new AddLootModifier(Optional.of(Holder.direct(
                LootTableIdCondition.builder(Identifier.parse("blocks/glowstone")).build())),
                blocksGlowstoneLoot, false));


        add("add_blocks_nether_quartz_ore", new AddLootModifier(Optional.of(Holder.direct(
                LootTableIdCondition.builder(Identifier.parse("blocks/nether_quartz_ore")).build())),
                blocksNetherQuartzLoot, false));

        add("add_blocks_spawner", new AddLootModifier(Optional.of(Holder.direct(
                LootTableIdCondition.builder(Identifier.parse("blocks/spawner")).build())),
                blocksSpawnerLoot, false));


        add("replace_gameplay_sniffer_digging", new ReplaceLootModifier(Optional.of(Holder.direct(
                LootTableIdCondition.builder(Identifier.parse("gameplay/sniffer_digging")).build())),
                gameplaySnifferDiggingLoot, true));

        add("add_chests_trial_chambers_reward_common", new AddEssenceLootModifier(Optional.of(Holder.direct(
                LootTableIdCondition.builder(Identifier.parse("chests/trial_chambers/reward_common")).build())),
                new EssenceLootConfig(16, 48, 1f)));

        add("add_chests_trial_chambers_reward_rare", new AddEssenceLootModifier(Optional.of(Holder.direct(
                LootTableIdCondition.builder(Identifier.parse("chests/trial_chambers/reward_rare")).build())),
                new EssenceLootConfig(32, 96, 1f)));


        add("add_chests_trial_chambers_reward_ominous", new AddEssenceLootModifier(Optional.of(Holder.direct(
                LootTableIdCondition.builder(Identifier.parse("chests/trial_chambers/reward_ominous")).build())),
                new EssenceLootConfig(20, 64, 1f)));

        add("add_chests_trial_chambers_reward_ominous_common", new AddEssenceLootModifier(Optional.of(Holder.direct(
                LootTableIdCondition.builder(Identifier.parse("chests/trial_chambers/reward_ominous_common")).build())),
                new EssenceLootConfig(16, 48, 1f)));

        add("add_chests_trial_chambers_reward_ominous_rare", new AddEssenceLootModifier(Optional.of(Holder.direct(
                LootTableIdCondition.builder(Identifier.parse("chests/trial_chambers/reward_ominous_rare")).build())),
                new EssenceLootConfig(48, 112, 1f)));

        add("add_chests_trial_chambers_reward_ominous_unique", new AddEssenceLootModifier(Optional.of(Holder.direct(
                LootTableIdCondition.builder(Identifier.parse("chests/trial_chambers/reward_ominous_unique")).build())),
                new EssenceLootConfig(128, 256, 1f)));


        Map.of(
                Items.LEATHER_HORSE_ARMOR, Items.LEATHER,
                Items.IRON_HORSE_ARMOR, Items.IRON_INGOT,
                Items.GOLDEN_HORSE_ARMOR, Items.GOLD_INGOT,
                Items.DIAMOND_HORSE_ARMOR, Items.DIAMOND,
                Items.COPPER_HORSE_ARMOR, Items.COPPER_INGOT
        ).forEach((armor, material) -> replaceInAllChestTables(armor, material, 1, 3));


        List<String> foliage = Arrays.asList(
                "short_grass", "tall_grass", "bush"
        );
        List<ItemLootConfig> fourLeafClover = List.of(new ItemLootConfig(ModItems.FOUR_LEAF_CLOVER.get(),
                1 / 777f, 1, 1));
        foliage.forEach(s -> {
            add("add_blocks_" + s, new AddLootModifier(Optional.of(Holder.direct(
                    LootTableIdCondition.builder(Identifier.parse("blocks/" + s)).build())),
                    fourLeafClover, false));
        });

        List<ItemLootConfig> grapevineSeeds = List.of(new ItemLootConfig(ModBlocks.GRAPEVINE.asItem(),
                0.03f, 1, 1));
        List.of("short_grass", "tall_grass", "fern", "large_fern").forEach(s -> {
            add("add_grapevine_seeds_to_" + s, new AddLootModifier(Optional.of(Holder.direct(
                    LootTableIdCondition.builder(Identifier.parse("blocks/" + s))
                            .and(LootItemEntityPropertyCondition.entityPresent(LootContext.EntityTarget.THIS))
                            .and(CanItemPerformAbility.canItemPerformAbility(ItemAbilities.SHEARS_DIG).invert())
                            .build())),
                    grapevineSeeds, false));
        });


        forAllChests((name, resourceLoc) -> {
            this.add("add_fletched_arrow_to_" + name, new AddFletchedArrowLootModifier(Optional.of(Holder.direct(
                    LootTableIdCondition.builder(resourceLoc).build())), 1, 32, 1 / 15D));
        });


        forAllChests((name, resourceLoc) -> {
            this.add("add_arrow_of_plenty_to_" + name, new AddLootModifier(Optional.of(Holder.direct(
                    LootTableIdCondition.builder(resourceLoc).build())),
                    List.of(new ItemLootConfig(ModItems.ARROW_OF_PLENTY.get(), 1 / 1000f, 1, 1)),
                    false));
        });


        forAllChests((name, resourceLoc) -> {
            this.add("add_potion_to_" + name, new AddPotionLootModifier(Optional.of(Holder.direct(
                    LootTableIdCondition.builder(resourceLoc).build())), 1, 8, 1 / 30D));
        });


    }


    private List<LootEntry> addGlyphSherds(List<LootEntry> baseLoot, float totalChance) {
        int sherdAmount = GLYPH_SHERDS.size();
        float individualChance = totalChance / sherdAmount;

        List<LootEntry> result = new ArrayList<>(baseLoot);

        for (ItemLike item : GLYPH_SHERDS) {
            result.add(new LootEntry(item.asItem(), individualChance));
        }

        return result;
    }

    private void replaceInAllChestTables(Item target, TagKey<Item> tag, Item replacement, int minCount, int maxCount) {
        String name = target != null ? target.getDescriptionId() : tag.location().toString();

        forAllChests((s, rl) -> this.add(
                "replace_" + name + "_with_" + replacement.getDescriptionId() + "_in_" + s,
                new ReplaceSpecificLootModifier(Optional.of(Holder.direct(
                        LootTableIdCondition.builder(rl).build())), target, tag, replacement, minCount, maxCount)));
    }

    private void replaceInAllChestTables(Item target, Item replacement) {
        replaceInAllChestTables(target, null, replacement, -1, -1);
    }

    private void replaceInAllChestTables(Item target, Item replacement, int minCount, int maxCount) {
        replaceInAllChestTables(target, null, replacement, minCount, maxCount);
    }

    private void replaceInAllChestTables(TagKey<Item> tag, Item replacement) {
        replaceInAllChestTables(null, tag, replacement, -1, -1);
    }

    private void replaceInAllChestTables(TagKey<Item> tag, Item replacement, int minCount, int maxCount) {
        replaceInAllChestTables(null, tag, replacement, minCount, maxCount);
    }

    private void replaceInAllChestTables(Item target, Item replacement, int count) {
        replaceInAllChestTables(target, null, replacement, count, count);
    }

    private void replaceInAllChestTables(TagKey<Item> tag, Item replacement, int count) {
        replaceInAllChestTables(null, tag, replacement, count, count);
    }

    private void forAllChests(BiConsumer<String, Identifier> modifier) {
        BuiltInLootTables.all()
                .forEach(rl -> {
                    Identifier location = rl.identifier();
                    String path = location.getPath();
                    if (!path.startsWith("chests")) return;
                    modifier.accept(path, location);
                });
    }

    private void addEmeraldsTo(String table, float chance, int min, int max) {
        this.add("add_emeralds_" + table, new AddLootModifier(
                Optional.of(Holder.direct(LootTableIdCondition.builder(Identifier.parse(table)).build())),
                List.of(new ItemLootConfig(Items.EMERALD, chance, min, max)),
                false));
    }

    public record LootEntry(Item item, float chance) {
    }

    public record LootEntryWithCounts(Item item, float chance, int maxCount, int minCount) {
    }
}