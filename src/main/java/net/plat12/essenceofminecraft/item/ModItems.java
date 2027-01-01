package net.plat12.essenceofminecraft.item;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.util.Unit;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ColorCollection;
import net.minecraft.world.level.block.WeatheringCopperCollection;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.block.blocks.functional.FireflyJarBlock;
import net.plat12.essenceofminecraft.entity.ModEntities;
import net.plat12.essenceofminecraft.item.items.*;
import net.plat12.essenceofminecraft.item.items.fresco.CreakingFrescoItem;
import net.plat12.essenceofminecraft.item.items.fresco.PortalFrescoItem;
import net.plat12.essenceofminecraft.item.items.fresco.SnifferFrescoItem;
import net.plat12.essenceofminecraft.item.items.fresco.WardenFrescoItem;
import net.plat12.essenceofminecraft.item.items.fungi.NetherShelfFungusItem;
import net.plat12.essenceofminecraft.item.items.tools.*;
import net.plat12.essenceofminecraft.sound.ModJukeboxSongs;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.util.ModUtils;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

import static net.minecraft.world.item.component.Consumables.defaultFood;
import static net.plat12.essenceofminecraft.EssenceOfMinecraft.MOD_ID;
import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;
import static net.plat12.essenceofminecraft.block.tile.TileDefinition.*;
import static net.plat12.essenceofminecraft.block.tile.TileTexture.*;

public class ModItems {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
    public static final DeferredItem<Item> BLAST_BRICK = ITEMS.registerItem("blast_brick", Item::new);
    public static final DeferredItem<Item> ANCIENT_FRAGMENT_AXE = ITEMS.registerItem("ancient_fragment_axe", Item::new);
    public static final DeferredItem<Item> ANCIENT_FRAGMENT_PICKAXE = ITEMS.registerItem("ancient_fragment_pickaxe", Item::new);
    public static final DeferredItem<Item> ANCIENT_FRAGMENT_HOE = ITEMS.registerItem("ancient_fragment_hoe", Item::new);
    public static final DeferredItem<Item> ANCIENT_FRAGMENT_SHOVEL = ITEMS.registerItem("ancient_fragment_shovel", Item::new);
    public static final DeferredItem<Item> ANCIENT_FRAGMENT_HANDLE = ITEMS.registerItem("ancient_fragment_handle", Item::new);
    public static final DeferredItem<Item> ANCIENT_FRAGMENT_ARMOR = ITEMS.registerItem("ancient_fragment_armor", Item::new);
    public static final DeferredItem<Item> ANCIENT_BRICK = ITEMS.registerItem("ancient_brick", Item::new);
    public static final DeferredItem<Item> TINCTORIA_SEED_UNPRIMED = ITEMS.registerItem("tinctoria_seed_unprimed", Item::new);
    public static final DeferredItem<Item> SMOKY_IRON_NUGGET = ITEMS.registerItem("smoky_iron_nugget",
            p -> new Item(p.trimMaterial(ModTrimMaterials.SMOKY_IRON)));
    public static final DeferredItem<Item> COPPER_TUBE = ITEMS.registerItem("copper_tube", Item::new);
    public static final DeferredItem<Item> POWDERED_SHULKER_SHELL = ITEMS.registerItem("powdered_shulker_shell", Item::new);
    public static final DeferredItem<Item> SNAIL_SHELL_SHARD = ITEMS.registerItem("snail_shell_shard",
            p -> new Item(p.trimMaterial(ModTrimMaterials.SNAIL_SHELL)));
    public static final DeferredItem<Item> MYSTIC_ESSENCE = ITEMS.registerItem("mystic_essence",
            p -> new FloatingItem(p.trimMaterial(ModTrimMaterials.MYSTIC_ESSENCE)));
    public static final DeferredItem<Item> REVENANT_SCRAP = ITEMS.registerItem("revenant_scrap", RevenantScrapItem::new);

    public static final DeferredItem<Item> DEPTH_SENSOR = ITEMS.registerItem("depth_sensor",
            Item::new);

    public static final DeferredItem<Item> SOUL_POWDER_DUST = ITEMS.registerItem("soul_powder_dust", properties ->
            new SoulPowderItem(properties, 1));
    public static final DeferredItem<Item> SOUL_POWDER_CLUMP = ITEMS.registerItem("soul_powder_clump", properties ->
            new SoulPowderItem(properties, 9));
    public static final DeferredItem<Item> SAWDUST = ITEMS.registerItem("sawdust", properties ->
            new SawdustItem(properties, 1));
    public static final DeferredItem<Item> ANCIENT_SHOVELAXE = ITEMS.registerItem("ancient_shovelaxe", properties ->
            new AncientToolItem(ModMaterials.ANCIENT_TOOL_MATERIAL, 3, -2.4f, properties, true, false, false, true));
    public static final DeferredItem<Item> ANCIENT_PICKAXEHOE = ITEMS.registerItem("ancient_pickaxehoe", properties ->
            new AncientToolItem(ModMaterials.ANCIENT_TOOL_MATERIAL, 3, -2.4f, properties, false, true, true, false));
    public static final DeferredItem<Item> ANCIENT_AXEHOE = ITEMS.registerItem("ancient_axehoe", properties ->
            new AncientToolItem(ModMaterials.ANCIENT_TOOL_MATERIAL, 3, -2.4f, properties, true, true, false, false));
    public static final DeferredItem<Item> ANCIENT_AXEPICKAXE = ITEMS.registerItem("ancient_axepickaxe", properties ->
            new AncientToolItem(ModMaterials.ANCIENT_TOOL_MATERIAL, 3, -2.4f, properties, true, false, true, false));
    public static final DeferredItem<Item> ANCIENT_PICKAXESHOVEL = ITEMS.registerItem("ancient_pickaxeshovel", properties ->
            new AncientToolItem(ModMaterials.ANCIENT_TOOL_MATERIAL, 3, -2.4f, properties, false, false, true, true));
    public static final DeferredItem<Item> ANCIENT_SHOVELHOE = ITEMS.registerItem("ancient_shovelhoe", properties ->
            new AncientToolItem(ModMaterials.ANCIENT_TOOL_MATERIAL, 3, -2.4f, properties, false, true, false, true));
    public static final DeferredItem<Item> CLIMBING_PICK = ITEMS.registerItem("climbing_pick", properties ->
            new ClimbingPickItem(ToolMaterial.IRON, 3, -2.4f, properties));
    public static final DeferredItem<BlockItem> TINCTORIA_SEED_RED = ITEMS.registerItem("tinctoria_seed_red",
            properties -> new BlockItem(ModBlocks.TINCTORIA_PLANT_RED.get(), properties.useItemDescriptionPrefix()));
    public static final DeferredItem<BlockItem> TINCTORIA_SEED_BLACK = ITEMS.registerItem("tinctoria_seed_black",
            properties -> new BlockItem(ModBlocks.TINCTORIA_PLANT_BLACK.get(), properties.useItemDescriptionPrefix()));
    public static final DeferredItem<BlockItem> TINCTORIA_SEED_BLUE = ITEMS.registerItem("tinctoria_seed_blue",
            properties -> new BlockItem(ModBlocks.TINCTORIA_PLANT_BLUE.get(), properties.useItemDescriptionPrefix()));
    public static final DeferredItem<BlockItem> TINCTORIA_SEED_BROWN = ITEMS.registerItem("tinctoria_seed_brown",
            properties -> new BlockItem(ModBlocks.TINCTORIA_PLANT_BROWN.get(), properties.useItemDescriptionPrefix()));
    public static final DeferredItem<BlockItem> TINCTORIA_SEED_CYAN = ITEMS.registerItem("tinctoria_seed_cyan",
            properties -> new BlockItem(ModBlocks.TINCTORIA_PLANT_CYAN.get(), properties.useItemDescriptionPrefix()));
    public static final DeferredItem<BlockItem> TINCTORIA_SEED_GRAY = ITEMS.registerItem("tinctoria_seed_gray",
            properties -> new BlockItem(ModBlocks.TINCTORIA_PLANT_GRAY.get(), properties.useItemDescriptionPrefix()));
    public static final DeferredItem<BlockItem> TINCTORIA_SEED_GREEN = ITEMS.registerItem("tinctoria_seed_green",
            properties -> new BlockItem(ModBlocks.TINCTORIA_PLANT_GREEN.get(), properties.useItemDescriptionPrefix()));
    public static final DeferredItem<BlockItem> TINCTORIA_SEED_LIGHT_BLUE = ITEMS.registerItem("tinctoria_seed_light_blue",
            properties -> new BlockItem(ModBlocks.TINCTORIA_PLANT_LIGHT_BLUE.get(), properties.useItemDescriptionPrefix()));
    public static final DeferredItem<BlockItem> TINCTORIA_SEED_LIGHT_GRAY = ITEMS.registerItem("tinctoria_seed_light_gray",
            properties -> new BlockItem(ModBlocks.TINCTORIA_PLANT_LIGHT_GRAY.get(), properties.useItemDescriptionPrefix()));
    public static final DeferredItem<BlockItem> TINCTORIA_SEED_LIME = ITEMS.registerItem("tinctoria_seed_lime",
            properties -> new BlockItem(ModBlocks.TINCTORIA_PLANT_LIME.get(), properties.useItemDescriptionPrefix()));
    public static final DeferredItem<BlockItem> TINCTORIA_SEED_MAGENTA = ITEMS.registerItem("tinctoria_seed_magenta",
            properties -> new BlockItem(ModBlocks.TINCTORIA_PLANT_MAGENTA.get(), properties.useItemDescriptionPrefix()));
    public static final DeferredItem<BlockItem> TINCTORIA_SEED_ORANGE = ITEMS.registerItem("tinctoria_seed_orange",
            properties -> new BlockItem(ModBlocks.TINCTORIA_PLANT_ORANGE.get(), properties.useItemDescriptionPrefix()));
    public static final DeferredItem<BlockItem> TINCTORIA_SEED_PINK = ITEMS.registerItem("tinctoria_seed_pink",
            properties -> new BlockItem(ModBlocks.TINCTORIA_PLANT_PINK.get(), properties.useItemDescriptionPrefix()));
    public static final DeferredItem<BlockItem> TINCTORIA_SEED_PURPLE = ITEMS.registerItem("tinctoria_seed_purple",
            properties -> new BlockItem(ModBlocks.TINCTORIA_PLANT_PURPLE.get(), properties.useItemDescriptionPrefix()));
    public static final DeferredItem<BlockItem> TINCTORIA_SEED_WHITE = ITEMS.registerItem("tinctoria_seed_white",
            properties -> new BlockItem(ModBlocks.TINCTORIA_PLANT_WHITE.get(), properties.useItemDescriptionPrefix()));
    public static final DeferredItem<BlockItem> TINCTORIA_SEED_YELLOW = ITEMS.registerItem("tinctoria_seed_yellow",
            properties -> new BlockItem(ModBlocks.TINCTORIA_PLANT_YELLOW.get(), properties.useItemDescriptionPrefix()));
    public static final DeferredItem<BlockItem> TINCTORIA_SEED_RAINBOW = ITEMS.registerItem("tinctoria_seed_rainbow",
            properties -> new BlockItem(ModBlocks.TINCTORIA_PLANT_RAINBOW.get(), properties.useItemDescriptionPrefix()));
    public static final DeferredItem<Item> TINCTORIA_BULB_RAINBOW = ITEMS.registerItem("tinctoria_bulb_rainbow", Item::new);
    public static final DeferredItem<BlockItem> WANDERVINE_SEEDS = ITEMS.registerItem("wandervine_seeds",
            properties -> new BlockItem(ModBlocks.WANDERVINE.get(), properties.useItemDescriptionPrefix()));
    public static final DeferredItem<Item> WANDERBERRIES = ITEMS.registerItem("wanderberries",
            properties -> new Item(properties.food(new FoodProperties.Builder().nutrition(ModUtils.WANDERBERRIES_BASE_HUNGER)
                    .saturationModifier(ModUtils.WANDERBERRIES_BASE_SATURATION).build())));
    public static final List<MobEffectInstance> ZOGLIN_SHANK_EFFECTS =
            List.of(new MobEffectInstance(MobEffects.HUNGER, 600, 2),
                    new MobEffectInstance(MobEffects.POISON, 600, 2),
                    new MobEffectInstance(MobEffects.WEAKNESS, 600, 2),
                    new MobEffectInstance(MobEffects.NAUSEA, 600, 2));
    public static final List<MobEffectInstance> HOGLIN_SHANK_EFFECTS =
            List.of(new MobEffectInstance(MobEffects.HUNGER, 600, 0),
                    new MobEffectInstance(MobEffects.NAUSEA, 600, 0));
    public static final DeferredItem<Item> CHALK = ITEMS.registerItem("chalk",
            properties -> new ChalkItem(properties.durability(256), false));
    public static final DeferredItem<Item> GLOWCHALK = ITEMS.registerItem("glowchalk",
            properties -> new ChalkItem(properties.durability(256), true));
    public static final DeferredItem<Item> SNIFFER_FRESCO_PIECE_0 = ITEMS.registerItem("sniffer_fresco_piece_0",
            properties -> new SnifferFrescoItem(properties, 0));
    public static final DeferredItem<Item> SNIFFER_FRESCO_PIECE_1 = ITEMS.registerItem("sniffer_fresco_piece_1",
            properties -> new SnifferFrescoItem(properties, 1));
    public static final DeferredItem<Item> SNIFFER_FRESCO_PIECE_2 = ITEMS.registerItem("sniffer_fresco_piece_2",
            properties -> new SnifferFrescoItem(properties, 2));
    public static final DeferredItem<Item> SNIFFER_FRESCO_PIECE_3 = ITEMS.registerItem("sniffer_fresco_piece_3",
            properties -> new SnifferFrescoItem(properties, 3));
    public static final DeferredItem<Item> SNIFFER_FRESCO_PIECE_4 = ITEMS.registerItem("sniffer_fresco_piece_4",
            properties -> new SnifferFrescoItem(properties, 4));
    public static final DeferredItem<Item> SNIFFER_FRESCO_PIECE_5 = ITEMS.registerItem("sniffer_fresco_piece_5",
            properties -> new SnifferFrescoItem(properties, 5));
    public static final DeferredItem<Item> SNIFFER_FRESCO_PIECE_6 = ITEMS.registerItem("sniffer_fresco_piece_6",
            properties -> new SnifferFrescoItem(properties, 6));
    public static final DeferredItem<Item> SNIFFER_FRESCO_PIECE_7 = ITEMS.registerItem("sniffer_fresco_piece_7",
            properties -> new SnifferFrescoItem(properties, 7));
    public static final DeferredItem<Item> WARDEN_FRESCO_PIECE_0 = ITEMS.registerItem("warden_fresco_piece_0",
            properties -> new WardenFrescoItem(properties, 0));
    public static final DeferredItem<Item> WARDEN_FRESCO_PIECE_1 = ITEMS.registerItem("warden_fresco_piece_1",
            properties -> new WardenFrescoItem(properties, 1));
    public static final DeferredItem<Item> WARDEN_FRESCO_PIECE_2 = ITEMS.registerItem("warden_fresco_piece_2",
            properties -> new WardenFrescoItem(properties, 2));
    public static final DeferredItem<Item> WARDEN_FRESCO_PIECE_3 = ITEMS.registerItem("warden_fresco_piece_3",
            properties -> new WardenFrescoItem(properties, 3));
    public static final DeferredItem<Item> WARDEN_FRESCO_PIECE_4 = ITEMS.registerItem("warden_fresco_piece_4",
            properties -> new WardenFrescoItem(properties, 4));
    public static final DeferredItem<Item> WARDEN_FRESCO_PIECE_5 = ITEMS.registerItem("warden_fresco_piece_5",
            properties -> new WardenFrescoItem(properties, 5));
    public static final DeferredItem<Item> WARDEN_FRESCO_PIECE_6 = ITEMS.registerItem("warden_fresco_piece_6",
            properties -> new WardenFrescoItem(properties, 6));
    public static final DeferredItem<Item> WARDEN_FRESCO_PIECE_7 = ITEMS.registerItem("warden_fresco_piece_7",
            properties -> new WardenFrescoItem(properties, 7));
    public static final DeferredItem<Item> WARDEN_FRESCO_PIECE_8 = ITEMS.registerItem("warden_fresco_piece_8",
            properties -> new WardenFrescoItem(properties, 8));
    public static final DeferredItem<Item> WARDEN_FRESCO_PIECE_9 = ITEMS.registerItem("warden_fresco_piece_9",
            properties -> new WardenFrescoItem(properties, 9));
    public static final DeferredItem<Item> WARDEN_FRESCO_PIECE_10 = ITEMS.registerItem("warden_fresco_piece_10",
            properties -> new WardenFrescoItem(properties, 10));
    public static final DeferredItem<Item> WARDEN_FRESCO_PIECE_11 = ITEMS.registerItem("warden_fresco_piece_11",
            properties -> new WardenFrescoItem(properties, 11));
    public static final DeferredItem<Item> CREAKING_FRESCO_PIECE_0 = ITEMS.registerItem("creaking_fresco_piece_0",
            properties -> new CreakingFrescoItem(properties, 0));
    public static final DeferredItem<Item> CREAKING_FRESCO_PIECE_1 = ITEMS.registerItem("creaking_fresco_piece_1",
            properties -> new CreakingFrescoItem(properties, 1));
    public static final DeferredItem<Item> CREAKING_FRESCO_PIECE_2 = ITEMS.registerItem("creaking_fresco_piece_2",
            properties -> new CreakingFrescoItem(properties, 2));
    public static final DeferredItem<Item> CREAKING_FRESCO_PIECE_3 = ITEMS.registerItem("creaking_fresco_piece_3",
            properties -> new CreakingFrescoItem(properties, 3));
    public static final DeferredItem<Item> CREAKING_FRESCO_PIECE_4 = ITEMS.registerItem("creaking_fresco_piece_4",
            properties -> new CreakingFrescoItem(properties, 4));
    public static final DeferredItem<Item> CREAKING_FRESCO_PIECE_5 = ITEMS.registerItem("creaking_fresco_piece_5",
            properties -> new CreakingFrescoItem(properties, 5));
    public static final DeferredItem<Item> CREAKING_FRESCO_PIECE_6 = ITEMS.registerItem("creaking_fresco_piece_6",
            properties -> new CreakingFrescoItem(properties, 6));
    public static final DeferredItem<Item> CREAKING_FRESCO_PIECE_7 = ITEMS.registerItem("creaking_fresco_piece_7",
            properties -> new CreakingFrescoItem(properties, 7));
    public static final DeferredItem<Item> CREAKING_FRESCO_PIECE_8 = ITEMS.registerItem("creaking_fresco_piece_8",
            properties -> new CreakingFrescoItem(properties, 8));
    public static final DeferredItem<Item> CREAKING_FRESCO_PIECE_9 = ITEMS.registerItem("creaking_fresco_piece_9",
            properties -> new CreakingFrescoItem(properties, 9));
    public static final DeferredItem<Item> CREAKING_FRESCO_PIECE_10 = ITEMS.registerItem("creaking_fresco_piece_10",
            properties -> new CreakingFrescoItem(properties, 10));
    public static final DeferredItem<Item> CREAKING_FRESCO_PIECE_11 = ITEMS.registerItem("creaking_fresco_piece_11",
            properties -> new CreakingFrescoItem(properties, 11));
    public static final DeferredItem<Item> CREAKING_FRESCO_PIECE_12 = ITEMS.registerItem("creaking_fresco_piece_12",
            properties -> new CreakingFrescoItem(properties, 12));
    public static final DeferredItem<Item> CREAKING_FRESCO_PIECE_13 = ITEMS.registerItem("creaking_fresco_piece_13",
            properties -> new CreakingFrescoItem(properties, 13));
    public static final DeferredItem<Item> CREAKING_FRESCO_PIECE_14 = ITEMS.registerItem("creaking_fresco_piece_14",
            properties -> new CreakingFrescoItem(properties, 14));
    public static final DeferredItem<Item> CREAKING_FRESCO_PIECE_15 = ITEMS.registerItem("creaking_fresco_piece_15",
            properties -> new CreakingFrescoItem(properties, 15));
    public static final DeferredItem<Item> PORTAL_FRESCO_PIECE_0 = ITEMS.registerItem("portal_fresco_piece_0",
            properties -> new PortalFrescoItem(properties, 0));
    public static final DeferredItem<Item> PORTAL_FRESCO_PIECE_1 = ITEMS.registerItem("portal_fresco_piece_1",
            properties -> new PortalFrescoItem(properties, 1));
    public static final DeferredItem<Item> PORTAL_FRESCO_PIECE_2 = ITEMS.registerItem("portal_fresco_piece_2",
            properties -> new PortalFrescoItem(properties, 2));
    public static final DeferredItem<Item> PORTAL_FRESCO_PIECE_3 = ITEMS.registerItem("portal_fresco_piece_3",
            properties -> new PortalFrescoItem(properties, 3));
    public static final DeferredItem<Item> PORTAL_FRESCO_PIECE_4 = ITEMS.registerItem("portal_fresco_piece_4",
            properties -> new PortalFrescoItem(properties, 4));
    public static final DeferredItem<Item> PORTAL_FRESCO_PIECE_5 = ITEMS.registerItem("portal_fresco_piece_5",
            properties -> new PortalFrescoItem(properties, 5));
    public static final DeferredItem<Item> PORTAL_FRESCO_PIECE_6 = ITEMS.registerItem("portal_fresco_piece_6",
            properties -> new PortalFrescoItem(properties, 6));
    public static final DeferredItem<Item> PORTAL_FRESCO_PIECE_7 = ITEMS.registerItem("portal_fresco_piece_7",
            properties -> new PortalFrescoItem(properties, 7));
    public static final DeferredItem<Item> PORTAL_FRESCO_PIECE_8 = ITEMS.registerItem("portal_fresco_piece_8",
            properties -> new PortalFrescoItem(properties, 8));
    public static final DeferredItem<Item> FIREFLY_JAR = ITEMS.registerItem("firefly_jar",
            properties -> new FireflyJarItem(properties, FireflyJarBlock.FireflyVariant.NORMAL));
    public static final DeferredItem<Item> FIREFLY_JAR_PALE = ITEMS.registerItem("firefly_jar_pale",
            properties -> new FireflyJarItem(properties, FireflyJarBlock.FireflyVariant.PALE));
    public static final DeferredItem<Item> FIREFLY_JAR_LUSH = ITEMS.registerItem("firefly_jar_lush",
            properties -> new FireflyJarItem(properties, FireflyJarBlock.FireflyVariant.LUSH));
    public static final DeferredItem<Item> FIREFLY_JAR_SCULK = ITEMS.registerItem("firefly_jar_sculk",
            properties -> new FireflyJarItem(properties, FireflyJarBlock.FireflyVariant.SCULK));
    public static final DeferredItem<Item> FIREFLY_JAR_CRIMSON = ITEMS.registerItem("firefly_jar_crimson",
            properties -> new FireflyJarItem(properties, FireflyJarBlock.FireflyVariant.CRIMSON));
    public static final DeferredItem<Item> FIREFLY_JAR_WARPED = ITEMS.registerItem("firefly_jar_warped",
            properties -> new FireflyJarItem(properties, FireflyJarBlock.FireflyVariant.WARPED));
    public static final DeferredItem<Item> FIREFLY_JAR_SOUL = ITEMS.registerItem("firefly_jar_soul",
            properties -> new FireflyJarItem(properties, FireflyJarBlock.FireflyVariant.SOUL));
    public static final DeferredItem<Item> FIREFLY_JAR_END = ITEMS.registerItem("firefly_jar_end",
            properties -> new FireflyJarItem(properties, FireflyJarBlock.FireflyVariant.END));
    public static final DeferredItem<Item> FIREFLY_JAR_MUSHROOM = ITEMS.registerItem("firefly_jar_mushroom",
            properties -> new FireflyJarItem(properties, FireflyJarBlock.FireflyVariant.MUSHROOM));
    public static final DeferredItem<Item> FIREFLY_SPAWN_EGG = ITEMS.registerItem("firefly_spawn_egg",
            FireflySpawnEggItem::new);
    public static final DeferredItem<Item> BOUNCING_BALL = ITEMS.registerItem("bouncing_ball",
            properties -> new BouncingBallItem(properties.stacksTo(16).dispensed(DispenseBehaviorIds.DEFAULT_PROJECTILE), ModEntities.BOUNCING_BALL));
    public static final DeferredItem<Item> SULFUR_BALL = ITEMS.registerItem("sulfur_ball",
            properties -> new BouncingBallItem(properties.stacksTo(16).dispensed(DispenseBehaviorIds.DEFAULT_PROJECTILE), ModEntities.SULFUR_BALL));
    public static final DeferredItem<Item> ZAPPED_SPIKE = ITEMS.registerItem("zapped_spike",
            properties -> new ZappedSpikeItem(properties.dispensed(DispenseBehaviorIds.DEFAULT_PROJECTILE)));
    public static final DeferredItem<Item> GLYPH_SHERD_BLANK = ITEMS.registerItem("glyph_sherd_blank",
            properties -> new GlyphSherdItem(properties, GlyphSherdItem.BLANK));
    public static final DeferredItem<Item> GLYPH_SHERD_A = ITEMS.registerItem("glyph_sherd_a",
            properties -> new GlyphSherdItem(properties, "a"));
    public static final DeferredItem<Item> GLYPH_SHERD_B = ITEMS.registerItem("glyph_sherd_b",
            properties -> new GlyphSherdItem(properties, "b"));
    public static final DeferredItem<Item> GLYPH_SHERD_C = ITEMS.registerItem("glyph_sherd_c",
            properties -> new GlyphSherdItem(properties, "c"));
    public static final DeferredItem<Item> GLYPH_SHERD_D = ITEMS.registerItem("glyph_sherd_d",
            properties -> new GlyphSherdItem(properties, "d"));
    public static final DeferredItem<Item> GLYPH_SHERD_E = ITEMS.registerItem("glyph_sherd_e",
            properties -> new GlyphSherdItem(properties, "e"));
    public static final DeferredItem<Item> GLYPH_SHERD_F = ITEMS.registerItem("glyph_sherd_f",
            properties -> new GlyphSherdItem(properties, "f"));
    public static final DeferredItem<Item> GLYPH_SHERD_G = ITEMS.registerItem("glyph_sherd_g",
            properties -> new GlyphSherdItem(properties, "g"));
    public static final DeferredItem<Item> GLYPH_SHERD_H = ITEMS.registerItem("glyph_sherd_h",
            properties -> new GlyphSherdItem(properties, "h"));
    public static final DeferredItem<Item> GLYPH_SHERD_I = ITEMS.registerItem("glyph_sherd_i",
            properties -> new GlyphSherdItem(properties, "i"));
    public static final DeferredItem<Item> GLYPH_SHERD_J = ITEMS.registerItem("glyph_sherd_j",
            properties -> new GlyphSherdItem(properties, "j"));
    public static final DeferredItem<Item> GLYPH_SHERD_K = ITEMS.registerItem("glyph_sherd_k",
            properties -> new GlyphSherdItem(properties, "k"));
    public static final DeferredItem<Item> GLYPH_SHERD_L = ITEMS.registerItem("glyph_sherd_l",
            properties -> new GlyphSherdItem(properties, "l"));
    public static final DeferredItem<Item> GLYPH_SHERD_M = ITEMS.registerItem("glyph_sherd_m",
            properties -> new GlyphSherdItem(properties, "m"));
    public static final DeferredItem<Item> GLYPH_SHERD_N = ITEMS.registerItem("glyph_sherd_n",
            properties -> new GlyphSherdItem(properties, "n"));
    public static final DeferredItem<Item> GLYPH_SHERD_O = ITEMS.registerItem("glyph_sherd_o",
            properties -> new GlyphSherdItem(properties, "o"));
    public static final DeferredItem<Item> GLYPH_SHERD_P = ITEMS.registerItem("glyph_sherd_p",
            properties -> new GlyphSherdItem(properties, "p"));
    public static final DeferredItem<Item> GLYPH_SHERD_Q = ITEMS.registerItem("glyph_sherd_q",
            properties -> new GlyphSherdItem(properties, "q"));
    public static final DeferredItem<Item> GLYPH_SHERD_R = ITEMS.registerItem("glyph_sherd_r",
            properties -> new GlyphSherdItem(properties, "r"));
    public static final DeferredItem<Item> GLYPH_SHERD_S = ITEMS.registerItem("glyph_sherd_s",
            properties -> new GlyphSherdItem(properties, "s"));
    public static final DeferredItem<Item> GLYPH_SHERD_T = ITEMS.registerItem("glyph_sherd_t",
            properties -> new GlyphSherdItem(properties, "t"));
    public static final DeferredItem<Item> GLYPH_SHERD_U = ITEMS.registerItem("glyph_sherd_u",
            properties -> new GlyphSherdItem(properties, "u"));
    public static final DeferredItem<Item> GLYPH_SHERD_V = ITEMS.registerItem("glyph_sherd_v",
            properties -> new GlyphSherdItem(properties, "v"));
    public static final DeferredItem<Item> GLYPH_SHERD_W = ITEMS.registerItem("glyph_sherd_w",
            properties -> new GlyphSherdItem(properties, "w"));
    public static final DeferredItem<Item> GLYPH_SHERD_X = ITEMS.registerItem("glyph_sherd_x",
            properties -> new GlyphSherdItem(properties, "x"));
    public static final DeferredItem<Item> GLYPH_SHERD_Y = ITEMS.registerItem("glyph_sherd_y",
            properties -> new GlyphSherdItem(properties, "y"));
    public static final DeferredItem<Item> GLYPH_SHERD_Z = ITEMS.registerItem("glyph_sherd_z",
            properties -> new GlyphSherdItem(properties, "z"));
    public static final DeferredItem<Item> TILE = ITEMS.registerItem("tile",
            properties -> new TileItem(properties, BlockSoundSets.DECORATED_POT));
    public static final DeferredItem<Item> STONE_TILE = ITEMS.registerItem("stone_tile",
            properties -> new TileItem(properties, BlockSoundSets.STONE));
    public static final DeferredItem<Item> DIORITE_TILE = ITEMS.registerItem("diorite_tile",
            properties -> new TileItem(properties, BlockSoundSets.STONE));
    public static final DeferredItem<Item> TUFF_TILE = ITEMS.registerItem("tuff_tile",
            properties -> new TileItem(properties, BlockSoundSets.POLISHED_TUFF));
    public static final DeferredItem<Item> ANDESITE_TILE = ITEMS.registerItem("andesite_tile",
            properties -> new TileItem(properties, BlockSoundSets.STONE));
    public static final DeferredItem<Item> GRANITE_TILE = ITEMS.registerItem("granite_tile",
            properties -> new TileItem(properties, BlockSoundSets.STONE));
    public static final DeferredItem<Item> DEEPSLATE_TILE = ITEMS.registerItem("deepslate_tile",
            properties -> new TileItem(properties, BlockSoundSets.POLISHED_DEEPSLATE));
    public static final DeferredItem<Item> QUARTZ_TILE = ITEMS.registerItem("quartz_tile",
            properties -> new TileItem(properties, BlockSoundSets.STONE));
    public static final DeferredItem<Item> BLACKSTONE_TILE = ITEMS.registerItem("blackstone_tile",
            properties -> new TileItem(properties, BlockSoundSets.STONE));
    public static final DeferredItem<Item> SANDSTONE_TILE = ITEMS.registerItem("sandstone_tile",
            properties -> new TileItem(properties, BlockSoundSets.STONE));
    public static final DeferredItem<Item> RED_SANDSTONE_TILE = ITEMS.registerItem("red_sandstone_tile",
            properties -> new TileItem(properties, BlockSoundSets.STONE));
    public static final DeferredItem<Item> TERRACOTTA_TILE = ITEMS.registerItem("terracotta_tile",
            properties -> new TileItem(properties, BlockSoundSets.STONE));
    public static final DeferredItem<Item> WHITE_TERRACOTTA_TILE = ITEMS.registerItem("white_terracotta_tile",
            properties -> new TileItem(properties, BlockSoundSets.STONE));
    public static final DeferredItem<Item> LIGHT_GRAY_TERRACOTTA_TILE = ITEMS.registerItem("light_gray_terracotta_tile",
            properties -> new TileItem(properties, BlockSoundSets.STONE));
    public static final DeferredItem<Item> GRAY_TERRACOTTA_TILE = ITEMS.registerItem("gray_terracotta_tile",
            properties -> new TileItem(properties, BlockSoundSets.STONE));
    public static final DeferredItem<Item> BLACK_TERRACOTTA_TILE = ITEMS.registerItem("black_terracotta_tile",
            properties -> new TileItem(properties, BlockSoundSets.STONE));
    public static final DeferredItem<Item> BROWN_TERRACOTTA_TILE = ITEMS.registerItem("brown_terracotta_tile",
            properties -> new TileItem(properties, BlockSoundSets.STONE));
    public static final DeferredItem<Item> RED_TERRACOTTA_TILE = ITEMS.registerItem("red_terracotta_tile",
            properties -> new TileItem(properties, BlockSoundSets.STONE));
    public static final DeferredItem<Item> ORANGE_TERRACOTTA_TILE = ITEMS.registerItem("orange_terracotta_tile",
            properties -> new TileItem(properties, BlockSoundSets.STONE));
    public static final DeferredItem<Item> YELLOW_TERRACOTTA_TILE = ITEMS.registerItem("yellow_terracotta_tile",
            properties -> new TileItem(properties, BlockSoundSets.STONE));
    public static final DeferredItem<Item> LIME_TERRACOTTA_TILE = ITEMS.registerItem("lime_terracotta_tile",
            properties -> new TileItem(properties, BlockSoundSets.STONE));
    public static final DeferredItem<Item> GREEN_TERRACOTTA_TILE = ITEMS.registerItem("green_terracotta_tile",
            properties -> new TileItem(properties, BlockSoundSets.STONE));
    public static final DeferredItem<Item> CYAN_TERRACOTTA_TILE = ITEMS.registerItem("cyan_terracotta_tile",
            properties -> new TileItem(properties, BlockSoundSets.STONE));
    public static final DeferredItem<Item> LIGHT_BLUE_TERRACOTTA_TILE = ITEMS.registerItem("light_blue_terracotta_tile",
            properties -> new TileItem(properties, BlockSoundSets.STONE));
    public static final DeferredItem<Item> BLUE_TERRACOTTA_TILE = ITEMS.registerItem("blue_terracotta_tile",
            properties -> new TileItem(properties, BlockSoundSets.STONE));
    public static final DeferredItem<Item> PURPLE_TERRACOTTA_TILE = ITEMS.registerItem("purple_terracotta_tile",
            properties -> new TileItem(properties, BlockSoundSets.STONE));
    public static final DeferredItem<Item> MAGENTA_TERRACOTTA_TILE = ITEMS.registerItem("magenta_terracotta_tile",
            properties -> new TileItem(properties, BlockSoundSets.STONE));
    public static final DeferredItem<Item> PINK_TERRACOTTA_TILE = ITEMS.registerItem("pink_terracotta_tile",
            properties -> new TileItem(properties, BlockSoundSets.STONE));
    public static final DeferredItem<Item> MUD_BRICK_TILE = tile("mud_brick", () -> Items.MUD_BRICKS).sounds(BlockSoundSets.MUD_BRICKS)
            .texture(cutOut(1, 0)).after(() -> Items.MUD_BRICK_WALL).register();
    public static final DeferredItem<Item> ANCIENT_BRICK_TILE = tile("ancient_brick", () -> ModBlocks.ANCIENT_BRICKS).sounds(BlockSoundSets.TUFF_BRICKS)
            .texture(recolored("tile")).after(() -> ModBlocks.CHISELED_ANCIENT_BRICKS).register();
    public static final DeferredItem<Item> RESIN_BRICK_TILE = tile("resin_brick", () -> Items.RESIN_BRICKS).sounds(BlockSoundSets.RESIN_BRICKS)
            .texture(blended("tile")).after(() -> Items.RESIN_BRICK_WALL).register();
    public static final DeferredItem<Item> CINNABAR_BRICK_TILE = tile("cinnabar_brick", () -> Items.CINNABAR_BRICKS).sounds(BlockSoundSets.CINNABAR)
            .texture(cutOut(1, 0)).after(() -> Items.CINNABAR_BRICK_WALL).register();
    public static final DeferredItem<Item> SULFUR_BRICK_TILE = tile("sulfur_brick", () -> Items.SULFUR_BRICKS).sounds(BlockSoundSets.SULFUR)
            .texture(cutOut(1, 0)).after(() -> Items.SULFUR_BRICK_WALL).register();
    public static final DeferredItem<Item> PACKED_ICE_BRICK_TILE = tile("packed_ice_brick", () -> Items.PACKED_ICE_BRICKS).sounds(BlockSoundSets.PACKED_ICE)
            .texture(cutOut(1, 0)).after(() -> Items.PACKED_ICE_BRICK_WALL).register();
    public static final DeferredItem<Item> PRISMARINE_BRICK_TILE = tile("prismarine_brick", () -> Items.PRISMARINE_BRICKS)
            .texture(cutOut(3, 8)).after(() -> Items.PRISMARINE_BRICK_SLAB).register();
    public static final DeferredItem<Item> DARK_PRISMARINE_TILE = tile("dark_prismarine", () -> Items.DARK_PRISMARINE)
            .texture(blended("granite_tile")).after(() -> Items.DARK_PRISMARINE_SLAB).register();
    public static final DeferredItem<Item> NETHER_BRICK_TILE = tile("nether_brick", () -> Items.NETHER_BRICKS).sounds(BlockSoundSets.NETHER_BRICKS)
            .texture(recolored("granite_tile")).after(() -> Items.NETHER_BRICK_FENCE).register();
    public static final DeferredItem<Item> RED_NETHER_BRICK_TILE = tile("red_nether_brick", () -> Items.RED_NETHER_BRICKS).sounds(BlockSoundSets.NETHER_BRICKS)
            .texture(recolored("andesite_tile")).after(() -> Items.RED_NETHER_BRICK_WALL).register();
    public static final DeferredItem<Item> SOULSTONE_TILE = tile("soulstone", () -> ModBlocks.SOULSTONE).sounds(BlockSoundSets.NETHERRACK)
            .texture(shrunk()).after(() -> ModBlocks.CHISELED_SOULSTONE_BRICKS).register();
    public static final DeferredItem<Item> END_STONE_BRICK_TILE = tile("end_stone_brick", () -> Items.END_STONE_BRICKS)
            .texture(cutOut(1, 0)).after(() -> Items.END_STONE_BRICK_WALL).register();
    public static final DeferredItem<Item> PURPUR_TILE = tile("purpur", () -> Items.PURPUR_BLOCK)
            .texture(cutOut(1, 0)).after(() -> Items.PURPUR_SLAB).register();
    public static final WeatheringCopperCollection<DeferredItem<Item>> COPPER_TILES = copperTiles(Items.CUT_COPPER, Items.CUT_COPPER_SLAB);
    public static final ColorCollection<DeferredItem<Item>> CONCRETE_TILES = coloredTiles("concrete", Items.CONCRETE, t -> t
            .texture(shrunk()).iconTexture(bordered(shrunk())).after(CreativeModeTabs.COLORED_BLOCKS, () -> Items.CONCRETE_SLAB.pick(DyeColor.PINK)));
    public static final DeferredItem<Item> WARPED_SHELF_FUNGUS = ITEMS.registerItem("warped_shelf_fungus",
            properties -> new NetherShelfFungusItem(properties) {
                @Override
                public Block getFungusBlock() {
                    return ModBlocks.WARPED_SHELF_FUNGUS.get();
                }
            });
    public static final DeferredItem<Item> CRIMSON_SHELF_FUNGUS = ITEMS.registerItem("crimson_shelf_fungus",
            properties -> new NetherShelfFungusItem(properties) {
                @Override
                public Block getFungusBlock() {
                    return ModBlocks.CRIMSON_SHELF_FUNGUS.get();
                }
            });
    public static final DeferredItem<Item> RED_WINE_BOTTLE = ITEMS.registerItem("red_wine_bottle",
            properties -> new WineBottleItem(properties,
                    4, 3f, 0.5D, 1.5D));
    public static final DeferredItem<Item> BURGUNDY_WINE_BOTTLE = ITEMS.registerItem("burgundy_wine_bottle",
            properties -> new WineBottleItem(properties,
                    3, 2.5f, 0.5D, 1D));
    public static final DeferredItem<Item> BERYL_WINE_BOTTLE = ITEMS.registerItem("beryl_wine_bottle",
            properties -> new WineBottleItem(properties,
                    4, 2f, 0.5D, 1D));
    public static final DeferredItem<Item> GLOWING_WINE_BOTTLE = ITEMS.registerItem("glowing_wine_bottle",
            properties -> new WineBottleItem(properties,
                    3, 4f, 0.5D, 0D, 2D));
    public static final DeferredItem<Item> CIDER_BOTTLE = ITEMS.registerItem("cider_bottle",
            properties -> new WineBottleItem(properties,
                    5, 6.5f, 1.2D, 0.3D));
    public static final DeferredItem<Item> WANDERING_WINE_BOTTLE = ITEMS.registerItem("wandering_wine_bottle",
            properties -> new WineBottleItem(properties,
                    4, 3f, 1D, 1D, 1D, WineBottleItem.AgingReason.DISTANCE));
    public static final DeferredItem<Item> GLIMMERING_CIDER_BOTTLE = ITEMS.registerItem("glimmering_cider_bottle",
            properties -> new WineBottleItem(properties,
                    6, 8f, 1.8D, 1D));
    public static final DeferredItem<Item> ENCHANTED_GLIMMERING_CIDER_BOTTLE = ITEMS.registerItem("enchanted_glimmering_cider_bottle",
            properties -> new WineBottleItem(properties.component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true),
                    8, 10f, 2D, 2D));
    public static final DeferredItem<Item> MEAD_BOTTLE = ITEMS.registerItem("mead_bottle",
            properties -> new WineBottleItem(properties,
                    5, 4f, 1.1D, 0.9D, 0.9D, WineBottleItem.AgingReason.TEMPERATURE));
    public static final DeferredItem<Item> GRAPPLING_CROSSBOW = ITEMS.registerItem("grappling_crossbow",
            properties -> new GrapplingCrossbowItem(properties.repairable(Items.BREEZE_ROD)));
    public static final DeferredItem<Item> CROOK = ITEMS.registerItem("crook", CrookItem::new);
    public static final DeferredItem<Item> ORE_NODULE = ITEMS.registerItem("ore_nodule", OreNoduleItem::new);
    public static final DeferredItem<Item> FLETCHED_ARROW = ITEMS.registerItem("fletched_arrow",
            properties -> new FletchedArrowItem(properties.dispensed(DispenseBehaviorIds.DEFAULT_PROJECTILE)));
    public static final DeferredItem<Item> ARROW_OF_PLENTY = ITEMS.registerItem("arrow_of_plenty",
            p -> new ArrowItem(p
                    .stacksTo(1)
                    .dispensed(DispenseBehaviorIds.DEFAULT_PROJECTILE)
                    .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
                    .rarity(Rarity.EPIC)) {
                @Override
                public boolean isInfinite(ItemStack ammo, ItemStack bow, LivingEntity livingEntity) {
                    return true;
                }
            });
    public static final DeferredItem<Item> ECHO_BELL = ITEMS.registerItem("echo_bell", EchoBellItem::new);
    public static final DeferredItem<Item> COPPER_HORN = ITEMS.registerItem("copper_horn", CopperHornItem::new);
    public static final DeferredItem<Item> COPPER_TRUMPET = ITEMS.registerItem("copper_trumpet", CopperTrumpetItem::new);
    public static final DeferredItem<Item> WRENCH = ITEMS.registerItem("wrench", WrenchItem::new);
    public static final DeferredItem<Item> RAISER_SPAWN_EGG =
            ITEMS.registerItem("raiser_spawn_egg", spawnEgg(ModEntities.RAISER));
    public static final DeferredItem<Item> RAISER_CORTEX = ITEMS.registerItem("raiser_cortex",
            p -> new Item(p.trimMaterial(ModTrimMaterials.RAISER_CORTEX)));
    public static final DeferredItem<Item> LICH_SKULL = ITEMS.registerItem("lich_skull", LichSkullItem::new);
    public static final DeferredItem<Item> FOUR_LEAF_CLOVER = ITEMS.registerItem("four_leaf_clover", p ->
            new Item(p.attributes(ItemAttributeModifiers.builder()
                    .add(Attributes.LUCK, new AttributeModifier(
                            modIdentifier("four_leaf_clover_luck"),
                            1.0f,
                            AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                    .build())));
    public static final DeferredItem<Item> ENGRAVABLE_DISC = ITEMS.registerItem("engravable_disc", EngravableDiscItem::new);
    public static final DeferredItem<Item> PAINT = ITEMS.registerItem("paint",
            p -> new PaintItem(p.setNoCombineRepair().stacksTo(1).component(DataComponents.BREAK_SOUND,
                    Holder.direct(ModSounds.PAINT_BREAK.get()))));
    public static final DeferredItem<Item> VOID_GLASS_SHARD = ITEMS.registerItem("void_glass_shard",
            p -> new VoidGlassShardItem(p.trimMaterial(ModTrimMaterials.VOID_GLASS)));
    public static final DeferredItem<Item> NIGHT_ESSENCE_MUSIC_DISC = ITEMS.registerItem("night_essence_music_disc",
            p -> new Item(p.stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(ModJukeboxSongs.NIGHT_ESSENCE)
                    .overrideDescription("item.minecraft.music_disc_otherside")));
    public static final DeferredItem<Item> SHAPER = ITEMS.registerItem("shaper", ShaperItem::new);
    public static final DeferredItem<Item> LOST_BUNDLE = ITEMS.registerItem("lost_bundle", LostBundleItem::new);
    public static final DeferredItem<Item> ANCIENT_HELMET = ITEMS.registerItem("ancient_helmet", properties ->
            new Item(ancientArmor(properties, ArmorType.HELMET)));
    public static final DeferredItem<Item> ANCIENT_CHESTPLATE = ITEMS.registerItem("ancient_chestplate", properties ->
            new Item(ancientArmor(properties, ArmorType.CHESTPLATE)));
    public static final DeferredItem<Item> ANCIENT_LEGGINGS = ITEMS.registerItem("ancient_leggings", properties ->
            new Item(ancientArmor(properties, ArmorType.LEGGINGS)));
    public static final DeferredItem<Item> ANCIENT_BOOTS = ITEMS.registerItem("ancient_boots", properties ->
            new Item(ancientArmor(properties, ArmorType.BOOTS)));
    private static final int FOOD_HUNGER = 5;
    public static final DeferredItem<Item> HOGLIN_SHANK = ITEMS.registerItem("hoglin_shank",
            properties -> new Item(properties.food(foodHealing(6).build(),
                            defaultFood().consumeSeconds(5)
                                    .onConsume(new ApplyStatusEffectsConsumeEffect(HOGLIN_SHANK_EFFECTS, 0.9F)).build())
                    .stacksTo(1).usingConvertsTo(Items.BONE)));
    public static final DeferredItem<Item> COOKED_HOGLIN_SHANK = ITEMS.registerItem("cooked_hoglin_shank",
            properties -> new Item(properties.food(foodHealing(18).build(),
                    defaultFood().consumeSeconds(4)
                            .onConsume(new ApplyStatusEffectsConsumeEffect(
                                    new MobEffectInstance(MobEffects.NAUSEA, 100, 0), 0.1F))
                            .build()).stacksTo(1).usingConvertsTo(Items.BONE)));
    public static final DeferredItem<Item> ZOGLIN_SHANK = ITEMS.registerItem("zoglin_shank",
            properties -> new Item(properties.food(foodHealing(2).build(),
                            defaultFood().consumeSeconds(6)
                                    .onConsume(new ApplyStatusEffectsConsumeEffect(ZOGLIN_SHANK_EFFECTS, 0.9F)).build())
                    .stacksTo(1).usingConvertsTo(Items.BONE)));
    public static final DeferredItem<Item> CHEESE_SLICE = ITEMS.registerItem("cheese_slice",
            properties -> new Item(properties.food(foodHealing(5).alwaysEdible().build(),
                    defaultFood().consumeSeconds(2f).build())));
    public static final DeferredItem<Item> GRAPES = ITEMS.registerItem("grapes",
            properties -> new Item(properties.food(foodHealing(3).build(),
                    defaultFood().build())));
    public static final DeferredItem<Item> RAW_CHEVON = ITEMS.registerItem("raw_chevon", properties ->
            new Item(properties.food(foodHealing(1).build())));
    public static final DeferredItem<Item> COOKED_CHEVON = ITEMS.registerItem("cooked_chevon", properties ->
            new Item(properties.food(foodHealing(7).build())));

    public static final DeferredItem<Item> MAGNET = ITEMS.registerItem("magnet", properties ->
            new MagnetItem(properties.durability(300)));

    private static Item.Properties ancientArmor(Item.Properties properties, ArmorType type) {
        ArmorMaterial material = ModMaterials.ANCIENT_ARMOR_MATERIAL;
        return properties.stacksTo(1)
                .component(DataComponents.UNBREAKABLE, Unit.INSTANCE)
                .attributes(AncientToolItem.ancientArmorAttributes(type))
                .enchantable(material.enchantmentValue())
                .component(DataComponents.EQUIPPABLE, Equippable.builder(type.getSlot())
                        .setEquipSound(material.equipSound()).setAsset(material.assetId()).build())
                .dispensed(DispenseBehaviorIds.EQUIPMENT);
    }

    private static <T extends Entity> Function<Item.Properties, SpawnEggItem> spawnEgg(Supplier<EntityType<T>> entity) {
        return properties -> new SpawnEggItem(properties.spawns(entity.get()));
    }

    public static FoodProperties.Builder foodHealing(float healedHealth) {
        int hunger = Math.clamp(Math.round(healedHealth), 1, 20);
        return new FoodProperties.Builder()
                .nutrition(hunger)
                .saturationModifier((3f * healedHealth) / (4f * hunger));
    }


    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }

}
