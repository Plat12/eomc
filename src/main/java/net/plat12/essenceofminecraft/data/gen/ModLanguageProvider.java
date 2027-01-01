package net.plat12.essenceofminecraft.data.gen;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.LanguageProvider;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.data.gen.advancement.ModAdvancements;
import net.plat12.essenceofminecraft.data.gen.config.ConfigBuilder;
import net.plat12.essenceofminecraft.effect.ModEffects;
import net.plat12.essenceofminecraft.enchantment.ModEnchantments;
import net.plat12.essenceofminecraft.entity.ModEntities;
import net.plat12.essenceofminecraft.item.ModItems;
import org.apache.commons.lang3.text.WordUtils;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import static net.plat12.essenceofminecraft.crafting.recipe.UniversalPotionRecipe.BASE_TRANSLATION_KEY;

public class ModLanguageProvider extends LanguageProvider {


    private static final Map<Holder<MobEffect>, String> ALT_EFFECT_NAMES = Map.ofEntries(
            Map.entry(MobEffects.INFESTED, "Infestation"),
            Map.entry(MobEffects.INSTANT_DAMAGE, "Harming"),
            Map.entry(MobEffects.INSTANT_HEALTH, "Healing"),
            Map.entry(MobEffects.JUMP_BOOST, "Leaping"),
            Map.entry(MobEffects.SPEED, "Swiftness"),
            Map.entry(MobEffects.WIND_CHARGED, "Wind Charging"),
            Map.entry(MobEffects.WITHER, "Decay"),
            Map.entry(ModEffects.STEADFAST, "Steadfastness"),
            Map.entry(ModEffects.AMPHIBIOUS, "Amphibiousness"),
            Map.entry(ModEffects.SPIKY, "Spiking"),
            Map.entry(ModEffects.UNDEAD, "Undeath"));
    private final Set<Block> excludedBlocks;
    private final Set<Item> excludedItems;
    private final Set<TagKey<?>> excludedTags;
    private final Set<MobEffect> excludedEffects;
    private final Set<EntityType<?>> excludedEntityTypes;
    private final Set<Potion> excludedPotions;

    private final CompletableFuture<HolderLookup.Provider> registries;

    public ModLanguageProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, "en_us");
        this.registries = registries;
        excludedBlocks = new HashSet<>();
        excludedItems = new HashSet<>();
        excludedTags = new HashSet<>();
        excludedEffects = new HashSet<>();
        excludedEntityTypes = new HashSet<>();
        excludedPotions = new HashSet<>();
    }


    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        return registries.thenCompose(r -> super.run(cache));
    }

    @Override
    protected void addTranslations() {

        this.exclude(ModItems.ANCIENT_AXEHOE.get(), "Ancient Chopping Hoe");
        this.exclude(ModItems.ANCIENT_AXEPICKAXE.get(), "Ancient Chopping Pickaxe");
        this.exclude(ModItems.ANCIENT_PICKAXEHOE.get(), "Ancient Mining Hoe");
        this.exclude(ModItems.ANCIENT_PICKAXESHOVEL.get(), "Ancient Mining Shovel");
        this.exclude(ModItems.ANCIENT_SHOVELAXE.get(), "Ancient Digging Axe");
        this.exclude(ModItems.ANCIENT_SHOVELHOE.get(), "Ancient Digging Hoe");
        this.add("effect.essenceofminecraft.reach", "Reach");
        this.exclude(ModItems.ANCIENT_FRAGMENT_AXE.get(), "Sharp Fragment");
        this.exclude(ModItems.ANCIENT_FRAGMENT_PICKAXE.get(), "Sturdy Fragment");
        this.exclude(ModItems.ANCIENT_FRAGMENT_HOE.get(), "Hooked Fragment");
        this.exclude(ModItems.ANCIENT_FRAGMENT_SHOVEL.get(), "Flat Fragment");
        this.exclude(ModItems.ANCIENT_FRAGMENT_HANDLE.get(), "Long Fragment");
        this.add("effect.essenceofminecraft.flight", "Flight");
        this.exclude(ModItems.ANCIENT_FRAGMENT_ARMOR.get(), "Tough Fragment");
        this.exclude(ModBlocks.FILTER.get(), "Copper Sorter");
        this.exclude(ModItems.TINCTORIA_SEED_UNPRIMED.get(), "Faded Tinctoria Seed");
        this.exclude(ModItems.TINCTORIA_SEED_RED.get(), "Red Tinctoria Seed");
        this.exclude(ModItems.TINCTORIA_SEED_GREEN.get(), "Green Tinctoria Seed");
        this.exclude(ModItems.TINCTORIA_SEED_BLUE.get(), "Blue Tinctoria Seed");
        this.exclude(ModItems.TINCTORIA_SEED_YELLOW.get(), "Yellow Tinctoria Seed");
        this.exclude(ModItems.TINCTORIA_SEED_PURPLE.get(), "Purple Tinctoria Seed");
        this.exclude(ModItems.TINCTORIA_SEED_CYAN.get(), "Cyan Tinctoria Seed");
        this.exclude(ModItems.TINCTORIA_SEED_LIGHT_GRAY.get(), "Light Gray Tinctoria Seed");
        this.exclude(ModItems.TINCTORIA_SEED_GRAY.get(), "Gray Tinctoria Seed");
        this.exclude(ModItems.TINCTORIA_SEED_PINK.get(), "Pink Tinctoria Seed");
        this.exclude(ModItems.TINCTORIA_SEED_BLACK.get(), "Black Tinctoria Seed");
        this.exclude(ModItems.TINCTORIA_SEED_WHITE.get(), "White Tinctoria Seed");
        this.exclude(ModItems.TINCTORIA_SEED_MAGENTA.get(), "Magenta Tinctoria Seed");
        this.exclude(ModItems.TINCTORIA_SEED_ORANGE.get(), "Orange Tinctoria Seed");
        this.exclude(ModItems.TINCTORIA_SEED_LIME.get(), "Lime Tinctoria Seed");
        this.exclude(ModItems.TINCTORIA_SEED_LIGHT_BLUE.get(), "Light Blue Tinctoria Seed");
        this.exclude(ModItems.TINCTORIA_SEED_RAINBOW.get(), "Pristine Tinctoria Seed");
        this.exclude(ModItems.TINCTORIA_SEED_BROWN.get(), "Brown Tinctoria Seed");
        this.exclude(ModItems.TINCTORIA_BULB_RAINBOW.get(), "Prismatic Tinctoria Bulb");
        this.exclude(ModBlocks.FILTER.asItem(), "Copper Sorter");
        this.add("sounds.essenceofminecraft.floorboard_creak", "Floorboard creaks");
        this.add("sounds.essenceofminecraft.accumulator_ambient", "Electricity zaps");
        this.add("sounds.essenceofminecraft.chalk_write", "Chalk writes");
        this.add("sounds.essenceofminecraft.chalk_erase", "Chalk erases");
        this.add("sounds.essenceofminecraft.chalk_change", "Chalk changes");
        this.add("sounds.essenceofminecraft.shatterplate_smash", "Shatterplate smashes");
        this.exclude(ModBlocks.ACCUMULATOR.get(), "Copper Accumulator");
        this.exclude(ModBlocks.ACCUMULATOR.asItem(), "Copper Accumulator");
        this.exclude(ModBlocks.BROKEN_ACCUMULATOR.get(), "Broken Copper Accumulator");
        this.exclude(ModBlocks.BROKEN_ACCUMULATOR.asItem(), "Broken Copper Accumulator");
        this.exclude(ModItems.SMOKY_IRON_NUGGET.get(), "Smoky Iron Lump");
        this.exclude(ModBlocks.SMOKY_IRON_BLOCK.get(), "Block of Smoky Iron");
        this.exclude(ModBlocks.SMOKY_IRON_BLOCK.asItem(), "Block of Smoky Iron");
        this.add("effect.essenceofminecraft.wanderlust", "Wanderlust");
        this.exclude(ModBlocks.SNIFFER_FRESCO.get(), "Snuffler Fresco");
        this.exclude(ModItems.SNIFFER_FRESCO_PIECE_0.get(), "Snuffler Fresco Piece");
        this.exclude(ModItems.SNIFFER_FRESCO_PIECE_1.get(), "Snuffler Fresco Piece");
        this.exclude(ModItems.SNIFFER_FRESCO_PIECE_2.get(), "Snuffler Fresco Piece");
        this.exclude(ModItems.SNIFFER_FRESCO_PIECE_3.get(), "Snuffler Fresco Piece");
        this.exclude(ModItems.SNIFFER_FRESCO_PIECE_4.get(), "Snuffler Fresco Piece");
        this.exclude(ModItems.SNIFFER_FRESCO_PIECE_5.get(), "Snuffler Fresco Piece");
        this.exclude(ModItems.SNIFFER_FRESCO_PIECE_6.get(), "Snuffler Fresco Piece");
        this.exclude(ModItems.SNIFFER_FRESCO_PIECE_7.get(), "Snuffler Fresco Piece");
        this.add("tooltip.essenceofminecraft.sniffer_fresco_piece_0", "Top left");
        this.add("tooltip.essenceofminecraft.sniffer_fresco_piece_1", "Top center left");
        this.add("tooltip.essenceofminecraft.sniffer_fresco_piece_2", "Top center right");
        this.add("tooltip.essenceofminecraft.sniffer_fresco_piece_3", "Top right");
        this.add("tooltip.essenceofminecraft.sniffer_fresco_piece_4", "Bottom left");
        this.add("tooltip.essenceofminecraft.sniffer_fresco_piece_5", "Bottom center left");
        this.add("tooltip.essenceofminecraft.sniffer_fresco_piece_6", "Bottom center right");
        this.add("tooltip.essenceofminecraft.sniffer_fresco_piece_7", "Bottom right");
        this.exclude(ModBlocks.WARDEN_FRESCO.get(), "Listener Fresco");
        this.exclude(ModItems.WARDEN_FRESCO_PIECE_0.get(), "Listener Fresco Piece");
        this.exclude(ModItems.WARDEN_FRESCO_PIECE_1.get(), "Listener Fresco Piece");
        this.exclude(ModItems.WARDEN_FRESCO_PIECE_2.get(), "Listener Fresco Piece");
        this.exclude(ModItems.WARDEN_FRESCO_PIECE_3.get(), "Listener Fresco Piece");
        this.exclude(ModItems.WARDEN_FRESCO_PIECE_4.get(), "Listener Fresco Piece");
        this.exclude(ModItems.WARDEN_FRESCO_PIECE_5.get(), "Listener Fresco Piece");
        this.exclude(ModItems.WARDEN_FRESCO_PIECE_6.get(), "Listener Fresco Piece");
        this.exclude(ModItems.WARDEN_FRESCO_PIECE_7.get(), "Listener Fresco Piece");
        this.exclude(ModItems.WARDEN_FRESCO_PIECE_8.get(), "Listener Fresco Piece");
        this.exclude(ModItems.WARDEN_FRESCO_PIECE_9.get(), "Listener Fresco Piece");
        this.exclude(ModItems.WARDEN_FRESCO_PIECE_10.get(), "Listener Fresco Piece");
        this.exclude(ModItems.WARDEN_FRESCO_PIECE_11.get(), "Listener Fresco Piece");
        this.add("tooltip.essenceofminecraft.warden_fresco_piece_0", "Top left");
        this.add("tooltip.essenceofminecraft.warden_fresco_piece_1", "Top center left");
        this.add("tooltip.essenceofminecraft.warden_fresco_piece_2", "Top center right");
        this.add("tooltip.essenceofminecraft.warden_fresco_piece_3", "Top right");
        this.add("tooltip.essenceofminecraft.warden_fresco_piece_4", "Left center edge");
        this.add("tooltip.essenceofminecraft.warden_fresco_piece_5", "Left center");
        this.add("tooltip.essenceofminecraft.warden_fresco_piece_6", "Right center");
        this.add("tooltip.essenceofminecraft.warden_fresco_piece_7", "Right center edge");
        this.add("tooltip.essenceofminecraft.warden_fresco_piece_8", "Bottom left");
        this.add("tooltip.essenceofminecraft.warden_fresco_piece_9", "Bottom center left");
        this.add("tooltip.essenceofminecraft.warden_fresco_piece_10", "Bottom center right");
        this.add("tooltip.essenceofminecraft.warden_fresco_piece_11", "Bottom right");
        this.exclude(ModBlocks.CREAKING_FRESCO.get(), "Watcher Fresco");
        this.exclude(ModItems.CREAKING_FRESCO_PIECE_0.get(), "Watcher Fresco Piece");
        this.exclude(ModItems.CREAKING_FRESCO_PIECE_1.get(), "Watcher Fresco Piece");
        this.exclude(ModItems.CREAKING_FRESCO_PIECE_2.get(), "Watcher Fresco Piece");
        this.exclude(ModItems.CREAKING_FRESCO_PIECE_3.get(), "Watcher Fresco Piece");
        this.exclude(ModItems.CREAKING_FRESCO_PIECE_4.get(), "Watcher Fresco Piece");
        this.exclude(ModItems.CREAKING_FRESCO_PIECE_5.get(), "Watcher Fresco Piece");
        this.exclude(ModItems.CREAKING_FRESCO_PIECE_6.get(), "Watcher Fresco Piece");
        this.exclude(ModItems.CREAKING_FRESCO_PIECE_7.get(), "Watcher Fresco Piece");
        this.exclude(ModItems.CREAKING_FRESCO_PIECE_8.get(), "Watcher Fresco Piece");
        this.exclude(ModItems.CREAKING_FRESCO_PIECE_9.get(), "Watcher Fresco Piece");
        this.exclude(ModItems.CREAKING_FRESCO_PIECE_10.get(), "Watcher Fresco Piece");
        this.exclude(ModItems.CREAKING_FRESCO_PIECE_11.get(), "Watcher Fresco Piece");
        this.exclude(ModItems.CREAKING_FRESCO_PIECE_12.get(), "Watcher Fresco Piece");
        this.exclude(ModItems.CREAKING_FRESCO_PIECE_13.get(), "Watcher Fresco Piece");
        this.exclude(ModItems.CREAKING_FRESCO_PIECE_14.get(), "Watcher Fresco Piece");
        this.exclude(ModItems.CREAKING_FRESCO_PIECE_15.get(), "Watcher Fresco Piece");
        this.add("tooltip.essenceofminecraft.creaking_fresco_piece_0", "First row, first piece");
        this.add("tooltip.essenceofminecraft.creaking_fresco_piece_1", "First row, second piece");
        this.add("tooltip.essenceofminecraft.creaking_fresco_piece_2", "First row, third piece");
        this.add("tooltip.essenceofminecraft.creaking_fresco_piece_3", "First row, fourth piece");
        this.add("tooltip.essenceofminecraft.creaking_fresco_piece_4", "Second row, first piece");
        this.add("tooltip.essenceofminecraft.creaking_fresco_piece_5", "Second row, second piece");
        this.add("tooltip.essenceofminecraft.creaking_fresco_piece_6", "Second row, third piece");
        this.add("tooltip.essenceofminecraft.creaking_fresco_piece_7", "Second row, fourth piece");
        this.add("tooltip.essenceofminecraft.creaking_fresco_piece_8", "Third row, first piece");
        this.add("tooltip.essenceofminecraft.creaking_fresco_piece_9", "Third row, second piece");
        this.add("tooltip.essenceofminecraft.creaking_fresco_piece_10", "Third row, third piece");
        this.add("tooltip.essenceofminecraft.creaking_fresco_piece_11", "Third row, fourth piece");
        this.add("tooltip.essenceofminecraft.creaking_fresco_piece_12", "Fourth row, first piece");
        this.add("tooltip.essenceofminecraft.creaking_fresco_piece_13", "Fourth row, second piece");
        this.add("tooltip.essenceofminecraft.creaking_fresco_piece_14", "Fourth row, third piece");
        this.add("tooltip.essenceofminecraft.creaking_fresco_piece_15", "Fourth row, fourth piece");
        this.exclude(ModBlocks.PORTAL_FRESCO.get(), "Gateway Fresco");
        this.exclude(ModItems.PORTAL_FRESCO_PIECE_0.get(), "Gateway Fresco Piece");
        this.exclude(ModItems.PORTAL_FRESCO_PIECE_1.get(), "Gateway Fresco Piece");
        this.exclude(ModItems.PORTAL_FRESCO_PIECE_2.get(), "Gateway Fresco Piece");
        this.exclude(ModItems.PORTAL_FRESCO_PIECE_3.get(), "Gateway Fresco Piece");
        this.exclude(ModItems.PORTAL_FRESCO_PIECE_4.get(), "Gateway Fresco Piece");
        this.exclude(ModItems.PORTAL_FRESCO_PIECE_5.get(), "Gateway Fresco Piece");
        this.exclude(ModItems.PORTAL_FRESCO_PIECE_6.get(), "Gateway Fresco Piece");
        this.exclude(ModItems.PORTAL_FRESCO_PIECE_7.get(), "Gateway Fresco Piece");
        this.exclude(ModItems.PORTAL_FRESCO_PIECE_8.get(), "Gateway Fresco Piece");
        this.add("tooltip.essenceofminecraft.portal_fresco_piece_0", "Top left");
        this.add("tooltip.essenceofminecraft.portal_fresco_piece_1", "Top center");
        this.add("tooltip.essenceofminecraft.portal_fresco_piece_2", "Top right");
        this.add("tooltip.essenceofminecraft.portal_fresco_piece_3", "Center left");
        this.add("tooltip.essenceofminecraft.portal_fresco_piece_4", "Center");
        this.add("tooltip.essenceofminecraft.portal_fresco_piece_5", "Center right");
        this.add("tooltip.essenceofminecraft.portal_fresco_piece_6", "Bottom left");
        this.add("tooltip.essenceofminecraft.portal_fresco_piece_7", "Bottom center");
        this.add("tooltip.essenceofminecraft.portal_fresco_piece_8", "Bottom right");
        this.add("painting.minecraft.dimma.title", "Fog");
        this.add("painting.minecraft.blick.title", "Gaze");
        this.add("painting.minecraft.mote.title", "Encounter");
        this.add("painting.minecraft.svedd.title", "Scorched");
        this.add("painting.minecraft.svunnen.title", "Bygone");
        this.add("painting.minecraft.vanner.title", "Friends");
        this.add("painting.minecraft.ursprung.title", "Origin");
        this.add("painting.minecraft.bergen.title", "Peaks");
        this.add("painting.minecraft.jeb.title", "Jeb");
        this.add("painting.minecraft.sorgen.title", "Sorrow");
        this.add("painting.minecraft.badguymelt.title", "Comeuppance");
        this.add("painting.minecraft.doomguy.title", "Doomguy");
        this.add("painting.minecraft.cruelsun.title", "Cruel Sun");
        this.add("painting.minecraft.mystery_man.title", "Mystery Man");
        this.add("painting.minecraft.alt.title", "Alt");
        this.add("painting.minecraft.backrooms.title", "Backrooms");
        this.add("painting.minecraft.blackwall.title", "Blackwall");
        this.add("painting.minecraft.blackwall_small.title", "Blackwall");
        this.add("painting.minecraft.blackwall_tall.title", "Blackwall");
        this.add("painting.minecraft.calypso.title", "Calypso");
        this.add("painting.minecraft.claudius.title", "Claudius");
        this.add("painting.minecraft.clouds.title", "Clouds");
        this.add("painting.minecraft.death.title", "Death");
        this.add("painting.minecraft.dog.title", "Dog");
        this.add("painting.minecraft.dreamland.title", "Dreamland");
        this.add("painting.minecraft.folken.title", "Folken");
        this.add("painting.minecraft.forgotten.title", "Forgotten");
        this.add("painting.minecraft.forgotten_mc.title", "Forgotten");
        this.add("painting.minecraft.friend.title", "Friend");
        this.add("painting.minecraft.furnace.title", "Furnace");
        this.add("painting.minecraft.heavy_weather.title", "Heavy Weather");
        this.add("painting.minecraft.home.title", "Home");
        this.add("painting.minecraft.homecoming.title", "Homecoming");
        this.add("painting.minecraft.isle.title", "Isle");
        this.add("painting.minecraft.kier_water.title", "Kier");
        this.add("painting.minecraft.knight.title", "Knight");
        this.add("painting.minecraft.mill.title", "Mill");
        this.add("painting.minecraft.mushroom.title", "Mushroom");
        this.add("painting.minecraft.ophelia.title", "Ophelia");
        this.add("painting.minecraft.remorse.title", "Remorse");
        this.add("painting.minecraft.remorse_alt.title", "Remorse");
        this.add("painting.minecraft.residence.title", "Residence");
        this.add("painting.minecraft.reuben.title", "Reuben");
        this.add("painting.minecraft.somewhere.title", "Somewhere");
        this.add("painting.minecraft.sunrise.title", "Sunrise");
        this.add("painting.minecraft.trotsky.title", "Trotsky");
        this.add("painting.minecraft.valley.title", "Valley");
        this.add("painting.minecraft.verge.title", "Verge");
        this.add("painting.minecraft.villa.title", "Villa");
        this.add("painting.minecraft.volition.title", "Volition");
        this.add("painting.minecraft.windmills.title", "Windmills");
        this.add("painting.minecraft.witherstorm.title", "Wither Storm");
        this.add("painting.minecraft.wulf_detail.title", "Wulf");
        this.add("painting.minecraft.wulf_medium.title", "Wulf");
        this.add("generator.minecraft.large_biomes", "Default");
        this.add("generator.minecraft.normal", "Small Biomes");
        this.add("sounds.essenceofminecraft.door_knock_angry", "Pounding on door");
        this.add("sounds.essenceofminecraft.door_knock", "Knocking on door");
        this.add("sounds.essenceofminecraft.window_tap", "Tapping on glass");
        this.exclude(ModBlocks.SOUL_POWDER.asItem(), "Block of Soul Powder");
        this.exclude(ModBlocks.SOUL_POWDER.get(), "Block of Soul Powder");
        this.exclude(ModBlocks.SOULSTONE.asItem(), "Soulstone");
        this.exclude(ModBlocks.SOULSTONE.get(), "Soulstone");
        this.exclude(ModItems.SOUL_POWDER_DUST.get(), "Soul Powder");
        this.exclude(ModItems.SOUL_POWDER_CLUMP.get(), "Clump of Soul Powder");
        this.exclude(ModBlocks.FIREFLY_JAR.asItem(), "Jar of Fireflies");
        this.exclude(ModBlocks.FIREFLY_JAR.get(), "Jar of Fireflies");
        this.exclude(ModBlocks.EMPTY_FIREFLY_JAR.get(), "Empty Firefly Jar");
        this.exclude(ModItems.FIREFLY_JAR_PALE.get(), "Jar of Pale Fireflies");
        this.exclude(ModItems.FIREFLY_JAR_CRIMSON.get(), "Jar of Crimson Fireflies");
        this.exclude(ModItems.FIREFLY_JAR_END.get(), "Jar of Chorus Fireflies");
        this.exclude(ModItems.FIREFLY_JAR_LUSH.get(), "Jar of Cave Fireflies");
        this.exclude(ModItems.FIREFLY_JAR_SCULK.get(), "Jar of Sculk Fireflies");
        this.exclude(ModItems.FIREFLY_JAR_SOUL.get(), "Jar of Soul Fireflies");
        this.exclude(ModItems.FIREFLY_JAR_WARPED.get(), "Jar of Warped Fireflies");
        this.exclude(ModItems.FIREFLY_JAR_MUSHROOM.get(), "Jar of Mushroom Fireflies");
        this.add("deathScreen.essenceofminecraft.time_since_death", "You were alive for%s");
        this.add("deathScreen.essenceofminecraft.time_since_death_hours", "Hour");
        this.add("deathScreen.essenceofminecraft.time_since_death_hours_plural", "Hours");
        this.add("deathScreen.essenceofminecraft.time_since_death_minutes", "Minute");
        this.add("deathScreen.essenceofminecraft.time_since_death_minutes_plural", "Minutes");
        this.add("deathScreen.essenceofminecraft.time_since_death_seconds", "Second");
        this.add("deathScreen.essenceofminecraft.time_since_death_seconds_plural", "Seconds");
        this.add("deathScreen.essenceofminecraft.time_since_death_mc_days", "In-game day");
        this.add("deathScreen.essenceofminecraft.time_since_death_mc_days_plural", "In-game days");
        this.add("tooltip.essenceofminecraft.snault.info", "Can hold %s mixed stacks of items");
        this.add("tooltip.essenceofminecraft.snault.info_2", "Interact while crouching to pick up");
        this.add("tooltip.essenceofminecraft.snault.empty", "Empty");
        this.add("tooltip.essenceofminecraft.snault.shift", "Hold [Sneak] to view contents");
        this.add("tooltip.essenceofminecraft.snault.fill", "%s %s%%");
        this.add("effect.essenceofminecraft.growing", "Growing");
        this.add("effect.essenceofminecraft.shrinking", "Shrinking");
        this.exclude(ModItems.BOUNCING_BALL.get(), "Glowball");
        this.add("entity.essenceofminecraft.bouncing_ball", "Glowball");
        this.add("entity.essenceofminecraft.sulfur_ball", "Sulfur Ball");
        this.add("entity.essenceofminecraft.zapped_spike", "Zapped Spike");
        this.add("entity.essenceofminecraft.fletched_arrow", "Fletched Arrow");
        this.add("entity.essenceofminecraft.grappling_hook", "Grappling Hook");
        this.exclude(ModItems.GLYPH_SHERD_BLANK.get(), "Glyph Sherd");
        this.add("tooltip.essenceofminecraft.glyph_sherd_blank", "Blank");
        this.exclude(ModItems.GLYPH_SHERD_A.get(), "Glyph Sherd");
        this.add("tooltip.essenceofminecraft.glyph_sherd_a", "Upward Hook");
        this.exclude(ModItems.GLYPH_SHERD_B.get(), "Glyph Sherd");
        this.add("tooltip.essenceofminecraft.glyph_sherd_b", "Downward Hook");
        this.exclude(ModItems.GLYPH_SHERD_C.get(), "Glyph Sherd");
        this.add("tooltip.essenceofminecraft.glyph_sherd_c", "Crooked Figure");
        this.exclude(ModItems.GLYPH_SHERD_D.get(), "Glyph Sherd");
        this.add("tooltip.essenceofminecraft.glyph_sherd_d", "Roofed Stairway");
        this.exclude(ModItems.GLYPH_SHERD_E.get(), "Glyph Sherd");
        this.add("tooltip.essenceofminecraft.glyph_sherd_e", "Left Corner");
        this.exclude(ModItems.GLYPH_SHERD_F.get(), "Glyph Sherd");
        this.add("tooltip.essenceofminecraft.glyph_sherd_f", "Roofed Dots");
        this.exclude(ModItems.GLYPH_SHERD_G.get(), "Glyph Sherd");
        this.add("tooltip.essenceofminecraft.glyph_sherd_g", "Lone Perch");
        this.exclude(ModItems.GLYPH_SHERD_H.get(), "Glyph Sherd");
        this.add("tooltip.essenceofminecraft.glyph_sherd_h", "Roofed Cross");
        this.exclude(ModItems.GLYPH_SHERD_I.get(), "Glyph Sherd");
        this.add("tooltip.essenceofminecraft.glyph_sherd_i", "Split Pole");
        this.exclude(ModItems.GLYPH_SHERD_J.get(), "Glyph Sherd");
        this.add("tooltip.essenceofminecraft.glyph_sherd_j", "Broken Pole");
        this.exclude(ModItems.GLYPH_SHERD_K.get(), "Glyph Sherd");
        this.add("tooltip.essenceofminecraft.glyph_sherd_k", "Separated Dots");
        this.exclude(ModItems.GLYPH_SHERD_L.get(), "Glyph Sherd");
        this.add("tooltip.essenceofminecraft.glyph_sherd_l", "United Dots");
        this.exclude(ModItems.GLYPH_SHERD_M.get(), "Glyph Sherd");
        this.add("tooltip.essenceofminecraft.glyph_sherd_m", "Right Corner");
        this.exclude(ModItems.GLYPH_SHERD_N.get(), "Glyph Sherd");
        this.add("tooltip.essenceofminecraft.glyph_sherd_n", "Double Gash");
        this.exclude(ModItems.GLYPH_SHERD_O.get(), "Glyph Sherd");
        this.add("tooltip.essenceofminecraft.glyph_sherd_o", "Curved Gash");
        this.exclude(ModItems.GLYPH_SHERD_P.get(), "Glyph Sherd");
        this.add("tooltip.essenceofminecraft.glyph_sherd_p", "Inverted Figures");
        this.exclude(ModItems.GLYPH_SHERD_Q.get(), "Glyph Sherd");
        this.add("tooltip.essenceofminecraft.glyph_sherd_q", "Large Mouth");
        this.exclude(ModItems.GLYPH_SHERD_R.get(), "Glyph Sherd");
        this.add("tooltip.essenceofminecraft.glyph_sherd_r", "Large Perimeter");
        this.exclude(ModItems.GLYPH_SHERD_S.get(), "Glyph Sherd");
        this.add("tooltip.essenceofminecraft.glyph_sherd_s", "Crooked Pole");
        this.exclude(ModItems.GLYPH_SHERD_T.get(), "Glyph Sherd");
        this.add("tooltip.essenceofminecraft.glyph_sherd_t", "Tall Awning");
        this.exclude(ModItems.GLYPH_SHERD_U.get(), "Glyph Sherd");
        this.add("tooltip.essenceofminecraft.glyph_sherd_u", "Dull Face");
        this.exclude(ModItems.GLYPH_SHERD_V.get(), "Glyph Sherd");
        this.add("tooltip.essenceofminecraft.glyph_sherd_v", "Anvil Hammer");
        this.exclude(ModItems.GLYPH_SHERD_W.get(), "Glyph Sherd");
        this.add("tooltip.essenceofminecraft.glyph_sherd_w", "Small Perimeter");
        this.exclude(ModItems.GLYPH_SHERD_X.get(), "Glyph Sherd");
        this.add("tooltip.essenceofminecraft.glyph_sherd_x", "Large Gash");
        this.exclude(ModItems.GLYPH_SHERD_Y.get(), "Glyph Sherd");
        this.add("tooltip.essenceofminecraft.glyph_sherd_y", "Twin Poles");
        this.exclude(ModItems.GLYPH_SHERD_Z.get(), "Glyph Sherd");
        this.add("tooltip.essenceofminecraft.glyph_sherd_z", "Tall Archway");
        this.exclude(ModItems.CRIMSON_SHELF_FUNGUS.get(), "Crimson Bracket");
        this.exclude(ModBlocks.CRIMSON_SHELF_FUNGUS.get(), "Crimson Bracket");
        this.exclude(ModItems.WARPED_SHELF_FUNGUS.get(), "Warped Bracket");
        this.exclude(ModBlocks.WARPED_SHELF_FUNGUS.get(), "Warped Bracket");
        this.exclude(ModItems.CHEESE_SLICE.get(), "Cheese Cube");
        this.exclude(ModBlocks.CHEESE.get(), "Block of Cheese");
        this.exclude(ModBlocks.CHEESE.get().asItem(), "Block of Cheese");


        this.add("sounds.essenceofminecraft.cask_cork_pop", "Cask cork pops");
        this.add("sounds.essenceofminecraft.cask_bubble", "Wine ferments");
        this.add("tooltip.essenceofminecraft.wine.bottled_on", "Bottled on the %s Day of the %s Month of the %s Year");
        this.addPlural("tooltip.essenceofminecraft.wine.days", "%s Day",
                "%s Days");
        this.addPlural("tooltip.essenceofminecraft.wine.months", "%s Month",
                "%s Months");
        this.addPlural("tooltip.essenceofminecraft.wine.years", "%s Year",
                "%s Years");
        this.addPlural("tooltip.essenceofminecraft.wine.weeks", "%s Week",
                "%s Weeks");
        this.add("tooltip.essenceofminecraft.wine.age", "%s old");
        this.add("tooltip.essenceofminecraft.wine.ordinal_1", "%sst");
        this.add("tooltip.essenceofminecraft.wine.ordinal_2", "%snd");
        this.add("tooltip.essenceofminecraft.wine.ordinal_3", "%srd");
        this.add("tooltip.essenceofminecraft.wine.ordinal", "%sth");
        this.add("tooltip.essenceofminecraft.wine.in", "In: %s");
        this.add("tooltip.essenceofminecraft.wine.here", "Here");
        this.add("tooltip.essenceofminecraft.wine.distance_m", "%sm Away from here");
        this.add("tooltip.essenceofminecraft.wine.distance_km", "%skm Away from here");
        this.add("tooltip.essenceofminecraft.wine.bottled_in_place", "Bottled in a %s place");
        this.add("tooltip.essenceofminecraft.wine.feels", "This bottle feels %s");
        this.add("tooltip.essenceofminecraft.wine.temp_glacial", "glacial");
        this.add("tooltip.essenceofminecraft.wine.temp_freezing", "freezing");
        this.add("tooltip.essenceofminecraft.wine.temp_cold", "cold");
        this.add("tooltip.essenceofminecraft.wine.temp_cool", "cool");
        this.add("tooltip.essenceofminecraft.wine.temp_tepid", "tepid");
        this.add("tooltip.essenceofminecraft.wine.temp_warm", "warm");
        this.add("tooltip.essenceofminecraft.wine.temp_hot", "hot");
        this.add("tooltip.essenceofminecraft.wine.temp_searing", "searing");
        this.add("tooltip.essenceofminecraft.wine.temp_scorching", "scorching");
        this.add("tooltip.essenceofminecraft.wine.temp_blazing", "blazing");


        this.add("tooltip.essenceofminecraft.cask.fermenting", "Fermenting...");
        this.addPlural("tooltip.essenceofminecraft.cask.contains", "Contains %s bottle of %s",
                "Contains %s bottles of %s");
        this.add("menu.essenceofminecraft.cask.button_hovertext", "Seal cask");
        this.add("menu.essenceofminecraft.cask.title", "Cask");
        this.exclude(ModBlocks.GRAPEVINE.asItem(), "Grapevine Seeds");
        this.addWine(ModItems.RED_WINE_BOTTLE.get(), "Red Wine");
        this.addWine(ModItems.BURGUNDY_WINE_BOTTLE.get(), "Burgundy Wine");
        this.addWine(ModItems.CIDER_BOTTLE.get(), "Cider");
        this.addWine(ModItems.BERYL_WINE_BOTTLE.get(), "Beryl Wine");
        this.addWine(ModItems.GLOWING_WINE_BOTTLE.get(), "Glowing Wine");
        this.addWine(ModItems.WANDERING_WINE_BOTTLE.get(), "Wandering Wine");
        this.addWine(ModItems.GLIMMERING_CIDER_BOTTLE.get(), "Glimmering Cider");
        this.addWine(ModItems.ENCHANTED_GLIMMERING_CIDER_BOTTLE.get(), "Enchanted Glimmering Cider");
        this.addWine(ModItems.MEAD_BOTTLE.get(), "Mead");

        this.add("effect.essenceofminecraft.inebriated", "Inebriated");
        this.add("effect.essenceofminecraft.nourishment", "Nourishment");
        this.add("effect.essenceofminecraft.steadfast", "Steadfast");
        this.add("effect.essenceofminecraft.amphibious", "Amphibious");
        this.add("effect.essenceofminecraft.spiky", "Spiky");
        this.add("effect.essenceofminecraft.zapped", "Zapped");
        this.add("sounds.essenceofminecraft.copper_pot_boil", "Liquid boils");
        this.add("sounds.essenceofminecraft.copper_pot_boil_strong", "Liquid boils intensely");
        this.add("sounds.essenceofminecraft.zapped_spike_hit", "Zapped spike hits");
        this.add("sounds.essenceofminecraft.zapped_spike_throw", "Zapped spike whooshes");
        this.addPlural("tooltip.essenceofminecraft.charged", "%s Charge remaining",
                "%s Charges remaining");
        this.add("tooltip.essenceofminecraft.stored_essence", "%s Stored essence");
        this.add("tooltip.essenceofminecraft.innate_enchantment", "Innate %s");
        this.add("tooltip.essenceofminecraft.enchantment_with_level", "%s %s");
        this.add("tooltip.essenceofminecraft.numbered_lodestone", "%s #%s");

        this.add("entity.minecraft.experience_bottle", "Thrown Mystic Bottle");
        this.add("item.minecraft.experience_bottle", "Mystic Bottle");
        this.add("sounds.essenceofminecraft.arrow_return", "Arrow returns");
        this.add("sounds.essenceofminecraft.arrow_homing", "Arrow seeks target");
        this.add("sounds.essenceofminecraft.shield_rebound", "Shield twangs");
        this.add("sounds.essenceofminecraft.enchantment_discovery", "Mystic knowledge gained");
        this.add("subtitles.block.enchantment_table.use", "Item enchanted");
        this.add("sounds.essenceofminecraft.book_page_flip", "Book rustles");
        this.add("sounds.essenceofminecraft.book_open", "Book opens");
        this.add("sounds.essenceofminecraft.book_close", "Book closes");
        this.add("sounds.essenceofminecraft.revenant_form", "Revenant item transforms");
        this.add("sounds.essenceofminecraft.dodge", "Damage dodged");

        this.exclude(ModBlocks.SALT_BLOCK.get(), "Block of Salt");
        this.exclude(ModBlocks.SALT_DUST.get(), "Salt");
        this.exclude(ModBlocks.SALT_BLOCK.asItem(), "Block of Salt");
        this.exclude(ModBlocks.SALT_DUST.asItem(), "Salt");
        this.add("tooltip.essenceofminecraft.salted", "Salted %s");
        this.add("tooltip.essenceofminecraft.fertilized", "Fertilized");
        this.add("tooltip.essenceofminecraft.revenant.restore", "Restores to: %s");
        this.add("tooltip.essenceofminecraft.revenant.material", "Restore using %s");
        this.add("tooltip.essenceofminecraft.revenant.materials", "Restore using %s and %s");
        this.addPlural("menu.essenceofminecraft.enchanting.library_slots", "The Library can show %s Enchantment",
                "The Library can show %s Enchantments");
        this.addPlural("menu.essenceofminecraft.enchanting.library_books", "It contains %s book",
                "It contains %s books");
        this.add("menu.essenceofminecraft.enchanting.efficiency", "The Library contains more books than necessary, making this Enchanting Table %s%% more efficient");
        this.add("menu.essenceofminecraft.enchanting.not_enough_essence", "Not enough Essence!");
        this.add("menu.essenceofminecraft.enchanting.cost", "%s Essence");
        this.add("menu.essenceofminecraft.enchanting.essence", "%s/%s");
        this.add("menu.essenceofminecraft.enchanting.cost.not_enough", "%s out of %s");

        this.add("menu.essenceofminecraft.enchanting.slider.no_books", "The Enchanting Table cannot bestow this Enchantment because it's not stored in The Library");

        this.add("menu.essenceofminecraft.enchanting.slider.level_limit.max", "This Enchantment can be bestowed up to its maximum level of %s");
        this.add("menu.essenceofminecraft.enchanting.slider.level_limit", "This Enchantment can be bestowed up to level %s, its maximum level is %s");
        this.addPlural("menu.essenceofminecraft.enchanting.slider.level_count", "The Library contains %s level of this Enchantment",
                "The Library contains %s levels of this Enchantment");
        this.addPlural("menu.essenceofminecraft.enchanting.enchant_limit", "This item type can be enchanted with at most %s Enchantment",
                "This item type can be enchanted with at most %s Enchantments");
        this.addPlural("menu.essenceofminecraft.enchanting.enchant_limit.max", "This item type can be enchanted with at most %s Enchantment, which is the highest amount of Enchantments an Enchanting Table can bestow",
                "This item type can be enchanted with at most %s Enchantments, which is the highest amount of Enchantments an Enchanting Table can bestow");
        this.addPlural("menu.essenceofminecraft.enchanting.enchant_limit.level_count", "The Library contains %s level of Enchantments that are compatible with this item type",
                "The Library contains %s levels of Enchantments that are compatible with this item type");

        this.add("menu.essenceofminecraft.enchanting.button_hovertext.enchant", "Confirm and Enchant");
        this.addPlural("menu.essenceofminecraft.enchanting.button_hovertext.random_enchant", "%s Unknown Enchantment...",
                "%s Unknown Enchantments...");
        this.add("menu.essenceofminecraft.enchanting.button_hovertext.discover", "Discover Enchantments");
        this.add("menu.essenceofminecraft.enchanting.button_hovertext.book", "View discovered Enchantments");
        this.add("menu.essenceofminecraft.anvil.tooltip.hammerblend", "Nearby Hammerblend: %s");
        this.add("menu.essenceofminecraft.anvil.title", "Anvil");
        this.add("menu.essenceofminecraft.anvil.cost", "Cost: %s");
        this.add("menu.essenceofminecraft.anvil.tooltip.not_enough_hammerblend", "Not enough Hammerblend!");
        this.add("menu.essenceofminecraft.anvil.rename", "Rename");
        this.add("menu.essenceofminecraft.anvil.bonus.honing", "Enchantability ^");
        this.add("menu.essenceofminecraft.anvil.bonus.durability", "Durability ^");



        this.add("sounds.essenceofminecraft.blast_furnace_ignition", "Blast Furnace sparks");
        this.add("sounds.essenceofminecraft.blast_furnace_blasting", "Blast Furnace roars");
        this.add("sounds.essenceofminecraft.blast_furnace_blasting_soul", "Blast Furnace roars");
        this.add("sounds.essenceofminecraft.blast_furnace_superheat", "Blast Furnace superheats");
        this.add("sounds.essenceofminecraft.blast_furnace_superheat_end", "Blast Furnace cools");
        this.add("sounds.essenceofminecraft.blast_furnace_blasting_superheated", "Blast Furnace seethes");
        this.add("sounds.essenceofminecraft.crucible_open", "Blast Crucible opens");
        this.add("sounds.essenceofminecraft.crucible_close", "Blast Crucible closes");
        this.add("sounds.essenceofminecraft.crucible_transfer", "Items transfer between Blast Crucibles");
        this.add("sounds.essenceofminecraft.crucible_open_joke", "Blaaaaaaaaaaaaaaaaaaast Cruuuuuuuuuuucibleeeeeeeeeeee oooooooooopeeeeeeeeeeensssssssss");
        this.add("sounds.essenceofminecraft.blast_furnace_start_soul", "Blast Furnace booms");
        this.add("sounds.essenceofminecraft.blast_furnace_stop", "Blast Furnace extinguishes");
        this.add("sounds.essenceofminecraft.blast_furnace_abort", "Blast Furnace sputters out");
        this.add("sounds.essenceofminecraft.blast_furnace_bootup", "Blast Furnace starts igniting");
        this.add("menu.essenceofminecraft.crucible", "Blast Crucible");
        this.addPlural("menu.essenceofminecraft.blast_core.stacks", "This Blast Furnace can smelt %s item at once",
                "This Blast Furnace can smelt %s items at once");
        this.add("menu.essenceofminecraft.blast_core.stacks.hint", "Bigger Furnaces can smelt more items simultaneously");
        this.add("menu.essenceofminecraft.blast_core.efficiency", "This Blast Furnace consumes %s%% less fuel");
        this.add("menu.essenceofminecraft.blast_core.efficiency.hint", "Furnaces with more Obsidian Blast Bricks in their walls burn less fuel");
        this.add("menu.essenceofminecraft.blast_core.speed", "This Blast Furnace smelts items %s%% faster");
        this.add("menu.essenceofminecraft.blast_core.speed.hint", "Furnaces with more Nether Blast Bricks in their walls smelt items faster");
        this.add("menu.essenceofminecraft.blast_core.percentage", "%s%% %s");
        this.add("menu.essenceofminecraft.blast_core.percentage.leftover", "other blocks");
        this.add("menu.essenceofminecraft.blast_core.button.start", "Begin blasting");
        this.add("menu.essenceofminecraft.blast_core.button.abort", "Abort blasting");
        this.add("menu.essenceofminecraft.blast_core.button.error", "Cannot start blasting!");
        this.add("menu.essenceofminecraft.blast_core.button.error.chamber_invalid", "Furnace is invalid");
        this.add("menu.essenceofminecraft.blast_core.button.error.no_crucibles", "Furnace does not contain placed crucibles");
        this.add("menu.essenceofminecraft.blast_core.button.error.all_crucibles_empty", "All crucibles are empty or they cannot process any items");
        this.add("menu.essenceofminecraft.blast_core.button.error.no_fuel", "Not enough fuel");
        this.add("menu.essenceofminecraft.blast_core.error", "The Furnace is invalid!");
        this.add("menu.essenceofminecraft.blast_core.error.generic_invalid", "For unknown reasons???? (You've probably broken the mod)");
        this.add("menu.essenceofminecraft.blast_core.error.chamber_not_enclosed", "It is too big or not enclosed by a wall. It must have a volume of at most %s blocks");
        this.add("menu.essenceofminecraft.blast_core.error.wall_invalid", "Its walls contain invalid blocks, the only allowed wall blocks are: %s");
        this.add("menu.essenceofminecraft.blast_core.error.more_than_one_core", "It contains more than one Blast Core");
        this.add("menu.essenceofminecraft.blast_core.error.chamber_too_small", "It is too small. It must have a volume of at least %s blocks");
        this.add("menu.essenceofminecraft.blast_core.error.too_many_partial_wall_blocks", "Over %s%% of its walls are not made up of Blast Bricks of any kind. At least %s%% of the walls must be made up of any Blast Brick variant");
        this.add("menu.essenceofminecraft.blast_core.no_items", "The Furnace contains no crucibles or they are all empty");
        this.add("menu.essenceofminecraft.blast_core.heavy_core.present", "A Heavy Core has been placed on top of this Blast Core");
        this.add("menu.essenceofminecraft.blast_core.heavy_core.not_present", "No Heavy Core has been placed on top of this Blast Core");
        this.add("menu.essenceofminecraft.blast_core.heavy_core.hint", "A Heavy Core vents the furnace's full power onto fewer items when not at maximum capacity, increasing smelting speed");
        this.add("menu.essenceofminecraft.blast_core.superheat.error.valid", "The furnace is spacious enough to be superheated");
        this.add("menu.essenceofminecraft.blast_core.superheat.error.chamber_too_small", "The furnace is not spacious enough to be superheated. It needs to be %s blocks larger");
        this.add("menu.essenceofminecraft.blast_core.superheat.error.chamber_invalid", "The furnace cannot be superheated because it is invalid");
        this.add("menu.essenceofminecraft.blast_core.superheat.active", "The furnace is superheated");
        this.add("menu.essenceofminecraft.blast_core.superheat.hint", "Superheating multiplies the furnace's smelting speed by %s and enables special recipes");


        this.add("menu.essenceofminecraft.blast_core", "Blast Core");
        this.add("sounds.essenceofminecraft.nodule_open", "Ore Nodule cracks open");
        this.add("sounds.essenceofminecraft.nodule_crack", "Ore Nodule cracks");
        this.add("sounds.essenceofminecraft.nodule_upgrade", "Ore Nodule rarifies");
        this.add("sounds.essenceofminecraft.sifter_success", "Sifter fills");
        this.add("sounds.essenceofminecraft.sifter_complete", "Ore Nodule emerges");
        this.add("sounds.essenceofminecraft.sifter_fail", "Sifter sifts");
        this.add("menu.essenceofminecraft.fletching.title", "Fletching");
        this.add("sounds.essenceofminecraft.echo_shard_ping", "Echo Bell rings");
        this.add("sounds.essenceofminecraft.copper_horn", "Copper Horn toots");
        this.add("sounds.essenceofminecraft.copper_trumpet", "Copper Trumpet blares");
        this.add("sounds.essenceofminecraft.instrument_switch", "Instrument clanks");
        this.add("sounds.essenceofminecraft.wrench", "Wrench clicks");
        this.add("sounds.essenceofminecraft.wrench_switch", "Wrench clacks");
        this.add("effect.essenceofminecraft.undead", "Undead");
        this.add("sounds.essenceofminecraft.undeath", "Undeath takes hold");

        this.add("sounds.essenceofminecraft.raiser_remove_death", "Raiser forgets death");
        this.add("sounds.essenceofminecraft.raiser_death", "Raiser dies");
        this.add("sounds.essenceofminecraft.raiser_throb", "Raiser brain pulsates");
        this.add("sounds.essenceofminecraft.raiser_add_death", "Raiser stores death");
        this.add("sounds.essenceofminecraft.raiser_revive", "Raiser thrall rises");
        this.add("sounds.essenceofminecraft.raiser_revive_charge", "Raiser revives");
        this.add("sounds.essenceofminecraft.raiser_hurt", "Raiser hurts");
        this.add("sounds.essenceofminecraft.raiser_ambient", "Raiser chitters");
        this.add("sounds.essenceofminecraft.raiser_convert", "Creeper converts to Raiser");
        this.add("tooltip.essenceofminecraft.dynamic_difficulty.static", "The game's difficulty is Static. It will not change significantly as you play");
        this.add("tooltip.essenceofminecraft.dynamic_difficulty.dynamic", "The game's difficulty is Dynamic. It may change as you play based on where you are in the world and other factors");
        this.add("item.minecraft.bundle.empty.description", "Can hold mixed stacks of items");
        this.add("tooltip.essenceofminecraft.backpack.empty", "Empty");
        this.add("tooltip.essenceofminecraft.backpack.slot", "Slot");
        this.add("tooltip.essenceofminecraft.backpack.slots", "Slots");
        this.add("item.essenceofminecraft.empty_luminary", "Empty Luminary");
        this.add("potion.essenceofminecraft.type.normal", "Potion of %s");
        this.add("potion.essenceofminecraft.type.splash", "Splash Potion of %s");
        this.add("potion.essenceofminecraft.type.lingering", "Lingering Potion of %s");
        this.add("potion.essenceofminecraft.type.arrow", "Arrow of %s");
        this.add("potion.essenceofminecraft.type.normal.2mixed", "Potion of %s and %s");
        this.add("potion.essenceofminecraft.type.splash.2mixed", "Splash Potion of %s and %s");
        this.add("potion.essenceofminecraft.type.lingering.2mixed", "Lingering Potion of %s and %s");
        this.add("potion.essenceofminecraft.type.arrow.2mixed", "Arrow of %s and %s");
        this.add("potion.essenceofminecraft.type.normal.mixed", "Mixed Potion");
        this.add("potion.essenceofminecraft.type.splash.mixed", "Mixed Splash Potion");
        this.add("potion.essenceofminecraft.type.lingering.mixed", "Mixed Lingering Potion");
        this.add("potion.essenceofminecraft.type.arrow.mixed", "Mixed Tipped Arrow");
        this.add("tooltip.essenceofminecraft.axolotl.lucy", "Leucistic");
        this.add("tooltip.essenceofminecraft.axolotl.wild", "Wild");
        this.add("tooltip.essenceofminecraft.axolotl.gold", "Gold");
        this.add("tooltip.essenceofminecraft.axolotl.cyan", "Cyan");
        this.add("tooltip.essenceofminecraft.axolotl.blue", "Blue");
        this.add("tooltip.essenceofminecraft.by", "By %s");
        this.addPlural("tooltip.essenceofminecraft.custom_disc.notes", "%s Note",
                "%s Notes");
        this.addPlural("tooltip.essenceofminecraft.custom_disc.songs", "%s Song:",
                "%s Songs:");
        this.add("tooltip.essenceofminecraft.custom_disc.title", "%s - %s");
        this.add("jukebox_song.essenceofminecraft.night_essence", "Toast Lyori - Infinite Essence (NIGHTTIME Mx.)");
        this.excludedItems.add(ModItems.NIGHT_ESSENCE_MUSIC_DISC.get());
        this.exclude(ModItems.ENGRAVABLE_DISC.get(), "Blank Disc");
        this.add("item.essenceofminecraft.engravable_disc_engraved", "Engraved Disc");
        this.add("item.essenceofminecraft.engravable_disc_album", "Engraved Album");
        this.add("sounds.essenceofminecraft.disc_record", "Disc hisses");
        this.add("sounds.essenceofminecraft.fracture", "Fracture shatters");
        this.add("tooltip.essenceofminecraft.rescuer.remove", "Rescue Point removed");
        this.add("tooltip.essenceofminecraft.rescuer.set", "Rescue Point set");
        this.add("tooltip.essenceofminecraft.rescuer.missing", "Your End Rescuer was missing or obstructed; your Rescue Point has been removed");
        this.add("tooltip.essenceofminecraft.rescuer.not_charged", "Your End Rescuer was not charged and could not activate");
        this.add("sounds.essenceofminecraft.rescuer_set", "End Rescuer links to player");
        this.add("sounds.essenceofminecraft.rescuer_rescue", "End Rescuer rescues player");
        this.addPlural("tooltip.essenceofminecraft.canvas.brushstrokes", "%s Brushstroke",
                "%s Brushstrokes");
        this.add("tooltip.essenceofminecraft.canvas.locked", "Waxed");
        this.add("item.essenceofminecraft.paint_glowing", "Glowing Paint Bucket");
        this.exclude(ModItems.PAINT.get(), "Paint Bucket");
        this.addPlural("tooltip.essenceofminecraft.paint.parts", "%s part %s",
                "%s parts %s");
        this.add("sounds.essenceofminecraft.end_portal", "Portal breathes");
        this.add("sounds.essenceofminecraft.paint_use", "Paint splotches");
        this.add("sounds.essenceofminecraft.paint_break", "Paint runs out");
        this.add("sounds.essenceofminecraft.runestone_change", "Runestone morphs");
        this.add("sounds.essenceofminecraft.runestone_activate", "Runestone activates");
        this.add("sounds.essenceofminecraft.runestone_deactivate", "Runestone deactivates");
        this.add("sounds.essenceofminecraft.endermite_duplicate", "Endermite duplicates");
        this.add("sounds.essenceofminecraft.void_glass_decay", "Void Glass decays");
        this.exclude(ModBlocks.VOID_GLASS_BLOCK.get(), "Void Glass");
        this.exclude(ModBlocks.VOID_GLASS_BLOCK.get().asItem(), "Void Glass");
        this.exclude(ModBlocks.VOID_GLASS_ORE.get(), "Crystallized End Stone");
        this.exclude(ModBlocks.VOID_GLASS_ORE.get().asItem(), "Crystallized End Stone");
        this.add("key.essenceofminecraft.cycle_hotbar_slot", "Cycle Selected Slot");
        this.add("key.essenceofminecraft.cycle_hotbar", "Cycle Hotbar");
        this.add("sounds.essenceofminecraft.end_lightning_impact", "Void Finger strikes");
        this.add("sounds.essenceofminecraft.end_lightning_thunder", "Void echoes");
        this.add("sounds.essenceofminecraft.end_lightning_charge", "Void Finger reaches out");
        this.exclude(ModItems.FOUR_LEAF_CLOVER.get(), "Lucky Clover");
        this.add("entity.essenceofminecraft.raiser", "Raiser");
        this.add("entity.essenceofminecraft.end_lightning_bolt", "Void Finger");
        this.add("tooltip.essenceofminecraft.magnifying_glass.quality.amazing", "Amazing");
        this.add("tooltip.essenceofminecraft.magnifying_glass.quality.great", "Great");
        this.add("tooltip.essenceofminecraft.magnifying_glass.quality.good", "Good");
        this.add("tooltip.essenceofminecraft.magnifying_glass.quality.average", "Average");
        this.add("tooltip.essenceofminecraft.magnifying_glass.quality.bad", "Bad");
        this.add("tooltip.essenceofminecraft.magnifying_glass.quality.terrible", "Terrible");
        this.add("tooltip.essenceofminecraft.magnifying_glass.horse.health", "Health");
        this.add("tooltip.essenceofminecraft.magnifying_glass.horse.speed", "Speed");
        this.add("tooltip.essenceofminecraft.magnifying_glass.horse.jump", "Jump Strength");
        this.add("tooltip.essenceofminecraft.magnifying_glass.animal.happiness", "Happiness");
        this.add("tooltip.essenceofminecraft.magnifying_glass.animal.age_locked", "Will not grow up");
        this.add("tooltip.essenceofminecraft.magnifying_glass.villager.reputation", "Reputation");
        this.add("sounds.essenceofminecraft.abductor_idle", "Abductor hisses");
        this.add("sounds.essenceofminecraft.abductor_attacking_idle", "Abductor seethes");
        this.add("sounds.essenceofminecraft.abductor_teleport", "Abductor teleports");
        this.add("sounds.essenceofminecraft.abductor_hurt", "Abductor hurts");
        this.add("sounds.essenceofminecraft.abductor_death", "Abductor dies");
        this.add("sounds.essenceofminecraft.abductor_pull_charge", "Abductor beckons");
        this.add("sounds.essenceofminecraft.abductor_push_charge", "Abductor swells");
        this.add("sounds.essenceofminecraft.abductor_push", "Abductor flings");
        this.add("sounds.essenceofminecraft.abductor_pull", "Abductor snatches");
        this.add("entity.essenceofminecraft.abductor", "Abductor");
        this.add("resourcePack.essenceofminecraft.infinite_essence", "Infinite Essence");
        this.add("resourcePack.essenceofminecraft.infinite_essence.description", "Replaces Infinite Amethyst with Infinite Essence by Toast Lyori. Contains Profanity");
        this.add("menu.essenceofminecraft.enchanting.search", "Search...");
        this.add("sounds.essenceofminecraft.tranquilglass_hum", "Tranquil Glass hums");
        this.add("sounds.essenceofminecraft.void_glass_hum", "Void Glass calls out");
        this.add("sounds.essenceofminecraft.void_glass_charge", "End Rescuer charges");
        this.add("sounds.essenceofminecraft.void_glass_sense", "Void Glass resonates");
        this.add("sounds.essenceofminecraft.beacon_travel", "Beacon Translocates");
        this.add("sounds.essenceofminecraft.fresco_place", "Fresco piece is placed");
        this.add("sounds.essenceofminecraft.fresco_rotate", "Fresco piece rotates");
        this.add("sounds.essenceofminecraft.snault_open", "Snault opens");
        this.add("sounds.essenceofminecraft.snault_close", "Snault closes");
        this.add("sounds.essenceofminecraft.snault_insert", "Snault fills");
        this.add("sounds.essenceofminecraft.snault_pick_up", "Snault is picked up");
        this.add("sounds.essenceofminecraft.snault_shatter", "Snault shatters");
        this.add("sounds.essenceofminecraft.firefly_jar_open", "Firefly Jar opens");
        this.add("sounds.essenceofminecraft.firefly_jar_close", "Firefly Jar closes");
        this.add("sounds.essenceofminecraft.firefly_jar_catch", "Fireflies are caught");
        this.add("sounds.essenceofminecraft.firefly_jar_release", "Fireflies escape");
        this.add("sounds.essenceofminecraft.filter_open", "Filter opens");
        this.add("sounds.essenceofminecraft.filter_close", "Filter closes");
        this.add("sounds.essenceofminecraft.filter_invert", "Filter inverts");
        this.add("sounds.essenceofminecraft.copper_component_on", "Copper component powers on");
        this.add("sounds.essenceofminecraft.copper_component_off", "Copper component powers off");
        this.add("sounds.essenceofminecraft.copper_component_switch", "Copper component switches");
        this.add("sounds.essenceofminecraft.copper_evaluator_hmm", "Copper Evaluator hmms");
        this.add("sounds.essenceofminecraft.powder_keg_fizz", "Powder Keg fizzes");
        this.add("sounds.essenceofminecraft.powder_keg_fill", "Powder Keg fills");
        this.add("sounds.essenceofminecraft.powder_keg_empty", "Powder Keg empties");
        this.add("sounds.essenceofminecraft.cask_open", "Cask opens");
        this.add("sounds.essenceofminecraft.cask_close", "Cask closes");
        this.add("sounds.essenceofminecraft.cask_seal", "Cask is sealed");
        this.add("sounds.essenceofminecraft.cask_pour", "Cask pours");
        this.add("sounds.essenceofminecraft.accumulator_burst", "Accumulator bursts");
        this.add("sounds.essenceofminecraft.accumulator_repair", "Accumulator is repaired");
        this.add("sounds.essenceofminecraft.lightning_rod_shatter", "Lightning Rod shatters");
        this.add("sounds.essenceofminecraft.runestone_teleport", "Runestone teleports");
        this.add("sounds.essenceofminecraft.spiky_prick", "Spikes prick");
        this.add("sounds.essenceofminecraft.vault_1", "Player vaults");
        this.add("sounds.essenceofminecraft.tinctoria_harvest", "Tinctoria is harvested");
        this.add("sounds.essenceofminecraft.ball_throw", "Ball flies");
        this.add("sounds.essenceofminecraft.ball_bounce", "Ball bounces");
        this.add("sounds.essenceofminecraft.ball_roll", "Ball rolls");
        this.add("sounds.essenceofminecraft.arrow_bounce", "Arrow bounces");
        this.add("sounds.essenceofminecraft.arrow_fish", "Arrow reels in a catch");
        this.add("sounds.essenceofminecraft.canvas_place", "Canvas is placed");
        this.add("sounds.essenceofminecraft.canvas_break", "Canvas breaks");
        this.add("sounds.essenceofminecraft.ancient_armor_equip", "Ancient armor clatters");
        this.add("sounds.essenceofminecraft.banner_equip", "Banner is equipped");
        this.add("sounds.essenceofminecraft.sawdust_ignite", "Sawdust ignites");
        this.add("sounds.essenceofminecraft.dust_spread", "Dust spreads");
        this.add("sounds.essenceofminecraft.soulstone_crumble", "Soulstone crumbles");
        this.add("sounds.essenceofminecraft.hammerblend_slam", "Hammerblend slams");
        this.add("sounds.essenceofminecraft.flagstone_carve", "Flagstone is carved");
        this.add("sounds.essenceofminecraft.fletching_table_use", "Fletching Table is used");
        this.add("sounds.essenceofminecraft.recording_jukebox_insert", "Disc is inserted");
        this.add("sounds.essenceofminecraft.chalk_glimmer", "Chalk glimmers");
        this.add("sounds.essenceofminecraft.armor_stand_shift", "Armor Stand shifts");
        this.add("trim_material.essenceofminecraft.void_glass", "Void Glass Material");
        this.add("trim_material.essenceofminecraft.mystic_essence", "Mystic Essence Material");
        this.add("trim_material.essenceofminecraft.raiser_cortex", "Raiser Cortex Material");
        this.add("trim_material.essenceofminecraft.smoky_iron", "Smoky Iron Material");
        this.add("trim_material.essenceofminecraft.snail_shell", "Snail Shell Material");
        this.exclude(ModBlocks.TRANQUILGLASS.get(), "Tranquil Glass");
        this.exclude(ModBlocks.TRANQUILGLASS.get().asItem(), "Tranquil Glass");


        this.add("death.attack.essenceofminecraft.extreme_heat", "%1$s was incinerated by extreme heat");
        this.add("death.attack.essenceofminecraft.extreme_heat.player", "%1$s was incinerated by extreme heat while fighting %2$s");

        this.add("death.attack.essenceofminecraft.electricity", "%1$s was zapped to death");
        this.add("death.attack.essenceofminecraft.electricity.player", "%1$s was zapped to death while fighting %2$s");

        this.add("sounds.essenceofminecraft.crook_pull", "Crook whooshes");
        this.add("sounds.essenceofminecraft.crook_push", "Crook thuds");
        this.add("block.minecraft.spawn.not_valid", "You have no respawn block, or it was obstructed");
        this.add("tooltip.essenceofminecraft.arrow_part.fin", "Fletching: %s");
        this.add("tooltip.essenceofminecraft.arrow_part.shaft", "Shaft: %s");
        this.add("tooltip.essenceofminecraft.arrow_part.head", "Head: %s");
        this.add("tooltip.essenceofminecraft.bed.in_combat", "You may not rest now; you're fighting");
        this.add("tooltip.essenceofminecraft.bed.low_health", "You may not rest now; you're wounded");
        this.add("tooltip.essenceofminecraft.bed.no_roof", "You may not rest now; you're not under a roof");
        this.add("tooltip.essenceofminecraft.bed.too_dark", "You may not rest now; it's too dark");
        this.add("tooltip.essenceofminecraft.beacon.low_level", "You may not travel; The Beacon Pyramid isn't tall enough");
        this.add("tooltip.essenceofminecraft.beacon.no_code", "You may not travel; The Beacon has no color");
        this.add("tooltip.essenceofminecraft.beacon.too_close", "You may not travel; The Target Beacon is too close");
        this.add("tooltip.essenceofminecraft.beacon.no_destination", "You may not travel; There is no other Beacon of this color");

        this.add("advancements.nether.obtain_ancient_debris.title", "Buried in Basalt");
        this.add("effect.essenceofminecraft.rush", "Sugar Rush");
        this.add("effect.essenceofminecraft.crash", "Sugar Crash");
        this.add("effect.essenceofminecraft.purity", "Purity");
        this.add("effect.essenceofminecraft.corruption", "Corruption");
        this.add("effect.essenceofminecraft.frailty", "Frailty");



        this.add("subtitles.entity.experience_orb.pickup", "Mystic Essence dings");
        this.add("enchantment.minecraft.protection", "Melee Protection");
        this.add("death.attack.anvil", "%1$s was squashed by heavy metal");
        this.add("death.attack.anvil.player", "%1$s was squashed by heavy metal while fighting %2$s");




        this.addBlockTranslations();
        this.addItemTranslations();
//        this.addEffectTranslations();
//        this.addEntityTranslations();
        this.addPotionTranslations();
        this.addEnchantmentTranslations();
        this.addAdvancementTranslations();
        ConfigBuilder.CONFIG_TRANSLATIONS.forEach(this::add);

    }


    private void addPlural(String key, String one, String many) {
        this.add(key + ".one", one);
        this.add(key + ".many", many);
    }

    private void addWine(Item wineBottle, String contents) {
        this.exclude(wineBottle, "Bottle of " + contents);
        this.add(wineBottle.getDescriptionId() + ".contents", contents);
    }

    private void exclude(EntityType<?> key, String name) {
        this.excludedEntityTypes.add(key);
        super.add(key, name);
    }

    public void exclude(Block key, String name) {
        this.excludedBlocks.add(key);
        super.add(key, name);
    }

    public void exclude(Item key, String name) {
        this.excludedItems.add(key);
        super.add(key, name);
    }

    public void exclude(MobEffect key, String name) {
        this.excludedEffects.add(key);
        super.add(key, name);
    }


    protected void addBlockTranslations() {
        ModBlocks.BLOCKS.getEntries().forEach(holder -> {
            if (!excludedBlocks.contains(holder.get())) {
                this.addBlock(
                        holder,
                        WordUtils.capitalize(holder.getId().getPath().replace('/', ' ').replace('_', ' '))
                );
            }
        });
    }

    protected void addEffectTranslations() {
        ModEffects.MOB_EFFECTS.getEntries().forEach(holder -> {
            if (!excludedEffects.contains(holder.get())) {
                this.addEffect(
                        holder,
                        WordUtils.capitalize(holder.getId().getPath().replace('/', ' ').replace('_', ' '))
                );
            }
        });
    }

    protected void addPotionTranslations() {
        ALT_EFFECT_NAMES.forEach((effect, name) ->
                this.add(BASE_TRANSLATION_KEY + "effect.alt." + effect.getRegisteredName(), name));
    }


    protected void addEntityTranslations() {
        ModEntities.ENTITY_TYPES.getEntries().forEach(holder -> {
            if (!excludedEntityTypes.contains(holder.get())) {
                this.addEntityType(
                        holder,
                        WordUtils.capitalize(holder.getId().getPath().replace('/', ' ').replace('_', ' '))
                );
            }
        });
    }

    protected void addEnchantmentTranslations() {
        ModEnchantments.ENCHANTMENT_IDS.forEach(id -> {
            String[] words = id.replace('_', ' ').split(" ");
            StringBuilder result = new StringBuilder();

            for (int i = 0; i < words.length; i++) {
                String word = words[i];

                if (i == 0 || word.length() >= 3) {
                    word = WordUtils.capitalize(word);
                }

                result.append(word);
                if (i < words.length - 1) {
                    result.append(" ");
                }
            }

            this.add(ModEnchantments.ENCHANTMENT_KEY + "." + id, result.toString());
        });
    }

    protected void addAdvancementTranslations() {
        ModAdvancements.TITLES_AND_DESCRIPTIONS.forEach(
                (id, titleAndDescription) -> {
                    this.add(ModAdvancements.ADVANCEMENTS_KEY.formatted(id), titleAndDescription.getFirst());
                    this.add(ModAdvancements.DESCRIPTION_KEY.formatted(id), titleAndDescription.getSecond());
                });
    }

    protected void addItemTranslations() {
        ModItems.ITEMS.getEntries().forEach(holder -> {

            if (!excludedItems.contains(holder.get()) && !(holder.get().getDescriptionId().startsWith("block"))) {
                this.addItem(
                        holder,
                        WordUtils.capitalize(holder.getId().getPath().replace('/', ' ').replace('_', ' '))
                );
            }
        });
    }

}
