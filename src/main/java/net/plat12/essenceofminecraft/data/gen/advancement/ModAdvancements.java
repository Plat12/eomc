package net.plat12.essenceofminecraft.data.gen.advancement;

import com.mojang.datafixers.util.Pair;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.predicates.MobEffectsPredicate;
import net.minecraft.advancements.predicates.entity.EntityPredicate;
import net.minecraft.advancements.triggers.CriterionTrigger;
import net.minecraft.advancements.triggers.EffectsChangedTrigger;
import net.minecraft.advancements.triggers.SummonedEntityTrigger;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.advancements.AdvancementSubProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.Instruments;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.data.component.components.canvas.Paint;
import net.plat12.essenceofminecraft.data.component.components.song.NoteBlockSong;
import net.plat12.essenceofminecraft.data.gen.advancement.trigger.ManualTrigger;
import net.plat12.essenceofminecraft.data.gen.advancement.trigger.StatsTrigger;
import net.plat12.essenceofminecraft.effect.ModEffects;
import net.plat12.essenceofminecraft.entity.entities.raiser.util.Death;
import net.plat12.essenceofminecraft.entity.entities.raiser.util.DeathQueue;
import net.plat12.essenceofminecraft.item.ModItems;
import net.plat12.essenceofminecraft.item.items.OreNoduleItem;
import net.plat12.essenceofminecraft.registry.arrow.ArrowParts;

import java.util.*;
import java.util.function.Predicate;

import static net.plat12.essenceofminecraft.data.gen.ModGlobalLootModifiersProvider.GLYPH_SHERDS;
import static net.plat12.essenceofminecraft.util.ModUtils.hasLineOfSight;

public class ModAdvancements {
    public static final String ADVANCEMENTS_KEY = "advancement.essenceofminecraft.%s";
    public static final String DESCRIPTION_KEY = ADVANCEMENTS_KEY + ".description";
    public static final Map<String, Pair<String, String>> TITLES_AND_DESCRIPTIONS = new HashMap<>();
    public static final DeferredRegister<CriterionTrigger<?>> TRIGGERS = DeferredRegister.create(
            Registries.TRIGGER_TYPE,
            EssenceOfMinecraft.MOD_ID
    );
    public static final DeferredHolder<CriterionTrigger<?>, ManualTrigger> MANUAL_TRIGGER = TRIGGERS.register(
            "manual_trigger",
            ManualTrigger::new
    );
    public static final DeferredHolder<CriterionTrigger<?>, StatsTrigger> STATS_TRIGGER = TRIGGERS.register(
            "stats_trigger",
            StatsTrigger::new
    );

    public static void grantCriterion(ServerPlayer player, String criterion) {
        MANUAL_TRIGGER.get().trigger(player, criterion);
    }

    public static void grantCriterion(ServerPlayer player, ItemLike item) {
        grantCriterion(player, item.asItem().getDescriptionId());
    }

    public static void grantCriteriaInRange(Vec3 pos, ServerLevel level, Collection<String> criteria, double radius,
                                            Predicate<? super ServerPlayer> filter) {
        double radiusSqr = radius * radius;
        level.getPlayers(p -> filter.test(p) && p.distanceToSqr(pos) <= radiusSqr)
                .forEach(player -> criteria.forEach(criterion -> grantCriterion(player, criterion)));
    }

    public static void grantCriteriaInRange(Vec3 pos, ServerLevel level, double radius,
                                            Predicate<? super ServerPlayer> filter, String... criteria) {
        grantCriteriaInRange(pos, level, List.of(criteria), radius, filter);
    }

    public static void grantCriteriaInRange(Vec3 pos, ServerLevel level, double radius, String... criteria) {
        grantCriteriaInRange(pos, level, List.of(criteria), radius, p -> true);
    }

    public static void grantCriteriaInRange(BlockPos blockPos, ServerLevel level, double radius,
                                            Predicate<? super ServerPlayer> filter, String... criteria) {
        grantCriteriaInRange(Vec3.atCenterOf(blockPos), level, List.of(criteria), radius, filter);
    }

    public static void grantCriteriaInRange(BlockPos blockPos, ServerLevel level, double radius, String... criteria) {
        grantCriteriaInRange(Vec3.atCenterOf(blockPos), level, List.of(criteria), radius, p -> true);
    }

    public static void grantCriteriaInSight(Vec3 pos, ServerLevel level, double radius, String... criteria) {
        grantCriteriaInRange(pos, level, radius, p -> hasLineOfSight(level, p, pos), criteria);
    }

    public static void grantVanillaAdvancement(ServerPlayer player, String id) {
        AdvancementHolder holder = player.level().getServer().getAdvancements().get(Identifier.withDefaultNamespace(id));
        if (holder == null) return;
        PlayerAdvancements advancements = player.getAdvancements();
        AdvancementProgress progress = advancements.getOrStartProgress(holder);
        if (progress.isDone()) return;
        for (String criterion : progress.getRemainingCriteria()) {
            advancements.award(holder, criterion);
        }
    }


    public static void grantVanillaAdvancementsInRange(Vec3 pos, ServerLevel level,
                                                       Collection<String> advancementIds,
                                                       double radius,
                                                       Predicate<? super ServerPlayer> filter) {

        double radiusSqr = radius * radius;
        List<ServerPlayer> nearbyPlayers = level.getPlayers(p -> filter.test(p) && p.distanceToSqr(pos) <= radiusSqr);
        nearbyPlayers.forEach(player -> advancementIds.forEach(id -> grantVanillaAdvancement(player, id)));
    }

    public static void grantVanillaAdvancementsInRange(Vec3 pos, ServerLevel level, double radius, Predicate<? super ServerPlayer> filter, String... advancementIds) {

        grantVanillaAdvancementsInRange(pos, level, List.of(advancementIds), radius, filter);
    }

    public static void grantVanillaAdvancementsInRange(Vec3 pos, ServerLevel level, double radius, String... advancementIds) {

        grantVanillaAdvancementsInRange(pos, level, List.of(advancementIds), radius, p -> true);
    }

    public static void grantVanillaAdvancementsInRange(BlockPos blockPos, ServerLevel level, double radius, Predicate<? super ServerPlayer> filter, String... advancementIds) {

        grantVanillaAdvancementsInRange(Vec3.atCenterOf(blockPos), level, List.of(advancementIds), radius, filter);
    }

    public static void grantVanillaAdvancementsInRange(BlockPos blockPos, ServerLevel level, double radius, String... advancementIds) {

        grantVanillaAdvancementsInRange(Vec3.atCenterOf(blockPos), level, List.of(advancementIds), radius, p -> true);
    }

    public static class ModAdvancementGenerator extends AdvancementSubProvider {

        public ModAdvancementGenerator(BootstrapContext<Advancement> output) {
            super(output);
        }

        @Override
        public void generate() {
            AdvancementHolder allayInLuminary = AdvancementBuilder.create("allay_in_luminary")
                    .icon(ModBlocks.LUMINARY)
                    .componentOnIcon(ModDataComponents.STORED_ALLAYS.get(), List.of(Component.empty()))
                    .title("Friend Inside Me")
                    .description("Bottle one or more Allays inside of a Luminary... They'll be fine")
                    .parent("husbandry/allay_deliver_item_to_player")
                    .triggeredManually()
                    .build(this.output);


            AdvancementHolder useLuminary = AdvancementBuilder.create("use_luminary")
                    .icon(ModBlocks.LUMINARY)
                    .componentOnIcon(ModDataComponents.STORED_ALLAYS.get(), List.of(Component.empty()))
                    .title("They Do Lots of Things!")
                    .description("Have an Allay deliver an item to you from a chest using a Luminary")
                    .triggeredManually()
                    .parent(allayInLuminary)
                    .build(this.output);


            AdvancementHolder maxPowderKeg = AdvancementBuilder.create("max_powder_keg")
                    .icon(ModBlocks.POWDER_KEG)
                    .goal()
                    .title("What Makes Me a Good Demoman?")
                    .description("Watch a completely full Powder Keg explode")
                    .triggeredManually()
                    .parent("adventure/root")
                    .build(this.output);

            AdvancementHolder creakingFloorboardCreak = AdvancementBuilder.create("creaking_floorboard_creak")
                    .icon(Items.PALE_OAK_PLANKS)
                    .title("The Telltale Plank")
                    .description("Hear a Creaking make a Floorboard creak")
                    .triggeredManually()
                    .parent("adventure/heart_transplanter")
                    .build(this.output);


            AdvancementHolder seeRaiserRevive = AdvancementBuilder.create("see_raiser_revive")
                    .icon(Items.SKELETON_SKULL)
                    .title("Sometimes They Come Back")
                    .description("Witness a Raiser bring a monster back from the dead")
                    .triggeredManually()
                    .parent("adventure/kill_a_mob")
                    .build(this.output);

            DeathQueue queue = new DeathQueue(1);
            queue.add(new Death(Vec3.ZERO, new CompoundTag()));
            AdvancementHolder useLichSkull = AdvancementBuilder.create("use_lich_skull")
                    .icon(ModItems.LICH_SKULL)
                    .challenge()
                    .componentOnIcon(ModDataComponents.STORED_DEATHS.get(), queue)
                    .title("Death is Coming!")
                    .description("Use a Lich Skull to revive a dead mob as your loyal Thrall")
                    .triggeredManually()
                    .parent(seeRaiserRevive)
                    .build(this.output);

            AdvancementHolder fermentWine = AdvancementBuilder.create("ferment_wine")
                    .icon(ModBlocks.CASK)
                    .title("Worth the Wait")
                    .description("Brew and bottle a beverage in a Cask")
                    .triggeredManually()
                    .parent("husbandry/root")
                    .build(this.output);

            AdvancementHolder drinkAgedWine = AdvancementBuilder.create("drink_aged_wine")
                    .icon(ModItems.RED_WINE_BOTTLE)
                    .goal()
                    .title("Vintage")
                    .description("Drink a Bottle of Wine or Cider aged 8 years or more. What a delicacy!")
                    .triggeredManually()
                    .parent(fermentWine)
                    .build(this.output);

            AdvancementHolder drinkEnchantedGlimmeringCider = AdvancementBuilder.create("drink_enchanted_glimmering_cider")
                    .icon(ModItems.ENCHANTED_GLIMMERING_CIDER_BOTTLE)
                    .challenge()
                    .title("Beyond Expensive")
                    .description("Drink a Bottle of Enchanted Glimmering Cider, brewed from Enchanted Golden Apples... then reconsider your life choices")
                    .triggeredManually(ModItems.ENCHANTED_GLIMMERING_CIDER_BOTTLE)
                    .parent(fermentWine)
                    .build(this.output);

            AdvancementHolder inebriated = AdvancementBuilder.create("inebriated")
                    .icon(ModItems.WANDERING_WINE_BOTTLE)
                    .title("One Too Many")
                    .description("Drink a Bottle of Wine, Cider or Mead while already benefitting from the effects of another. Hic!")
                    .triggeredManually()
                    .parent(fermentWine)
                    .build(this.output);

            AdvancementHolder drinkAllWine = AdvancementBuilder.create("drink_all_wine")
                    .icon(ModItems.GLIMMERING_CIDER_BOTTLE)
                    .challenge()
                    .hidden()
                    .title("Sommelier")
                    .description("Taste every drink you can brew in a Cask")
                    .triggeredManually(ModItems.RED_WINE_BOTTLE.get(), ModItems.BURGUNDY_WINE_BOTTLE, ModItems.BERYL_WINE_BOTTLE,
                            ModItems.GLOWING_WINE_BOTTLE, ModItems.CIDER_BOTTLE, ModItems.WANDERING_WINE_BOTTLE,
                            ModItems.GLIMMERING_CIDER_BOTTLE, ModItems.ENCHANTED_GLIMMERING_CIDER_BOTTLE, ModItems.MEAD_BOTTLE)
                    .parent(drinkEnchantedGlimmeringCider)
                    .build(this.output);


            AdvancementHolder getTinctoriaSeed = AdvancementBuilder.create("get_tinctoria_seed")
                    .icon(ModItems.TINCTORIA_SEED_RED)
                    .title("Not in Kansas Anymore")
                    .description("Restore a Faded Tinctoria Seed to its former glory using Dyes")
                    .requireAny()
                    .pickupSeparately(ModItems.TINCTORIA_SEED_WHITE, ModItems.TINCTORIA_SEED_ORANGE,
                            ModItems.TINCTORIA_SEED_MAGENTA, ModItems.TINCTORIA_SEED_LIGHT_BLUE,
                            ModItems.TINCTORIA_SEED_YELLOW, ModItems.TINCTORIA_SEED_LIME,
                            ModItems.TINCTORIA_SEED_PINK, ModItems.TINCTORIA_SEED_GRAY,
                            ModItems.TINCTORIA_SEED_LIGHT_GRAY, ModItems.TINCTORIA_SEED_CYAN,
                            ModItems.TINCTORIA_SEED_PURPLE, ModItems.TINCTORIA_SEED_BLUE,
                            ModItems.TINCTORIA_SEED_BROWN, ModItems.TINCTORIA_SEED_GREEN,
                            ModItems.TINCTORIA_SEED_RED, ModItems.TINCTORIA_SEED_BLACK)
                    .parent("husbandry/plant_any_sniffer_seed")
                    .build(this.output);

            AdvancementHolder getRainbowTinctoriaSeed = AdvancementBuilder.create("get_rainbow_tinctoria_seed")
                    .icon(ModItems.TINCTORIA_SEED_RAINBOW)
                    .challenge()
                    .hidden()
                    .title("Somewhere Over the Rainbow")
                    .description("Obtain a preserved, multicolored Tinctoria Seed")
                    .pickupItem(ModItems.TINCTORIA_SEED_RAINBOW)
                    .parent(getTinctoriaSeed)
                    .build(this.output);

            AdvancementHolder getWanderBerries = AdvancementBuilder.create("get_wanderberries")
                    .icon(ModItems.WANDERBERRIES)
                    .title("Let Me Wander Over Yonder")
                    .description("Obtain some Wanderberries. They get tastier the farther away your home is!")
                    .pickupItem(ModItems.WANDERBERRIES)
                    .parent("husbandry/plant_any_sniffer_seed")
                    .build(this.output);


            AdvancementHolder campfireSetSpawn = AdvancementBuilder.create("campfire_set_spawn")
                    .icon(Items.CAMPFIRE)
                    .title("Bonfire Lit")
                    .description("Use a Campfire to set your respawn point")
                    .triggeredManually()
                    .parent("adventure/root")
                    .build(this.output);


            AdvancementHolder getBlastBricks = AdvancementBuilder.create("get_blast_bricks")
                    .icon(ModBlocks.BLAST_BRICKS)
                    .title("Seared Stone")
                    .description("After smelting Smooth Basalt from an Amethyst Geode, craft it into heat-resistant Blast Bricks")
                    .pickupItem(ModBlocks.BLAST_BRICKS)
                    .parent("story/form_obsidian")
                    .build(this.output);


            AdvancementHolder activateBlastFurnace = AdvancementBuilder.create("activate_blast_furnace")
                    .icon(ModBlocks.BLAST_CORE)
                    .title("Thermal Foundation")
                    .description("Light a Blast Furnace. Watch out for the flames!")
                    .triggeredManually()
                    .parent(getBlastBricks)
                    .build(this.output);

            AdvancementHolder superheatBlastFurnace = AdvancementBuilder.create("superheat_blast_furnace")
                    .icon(Items.BLAZE_POWDER)
                    .title("SUPER. HOT.")
                    .description("Superheat a Blast Furnace using Blaze remains")
                    .triggeredManually()
                    .parent("story/enter_the_nether")
                    .build(this.output);


            AdvancementHolder heavyCoreOnBlastFurnace = AdvancementBuilder.create("heavy_core_on_blast_furnace")
                    .icon(Items.HEAVY_CORE)
                    .goal()
                    .title("Aggressive Venting")
                    .description("Bring a Blast Furnace to its fullest potential using a Heavy Core")
                    .triggeredManually()
                    .parent(activateBlastFurnace)
                    .build(this.output);

            AdvancementHolder maxItemsInBlastFurnace = AdvancementBuilder.create("max_items_in_blast_furnace")
                    .icon(ModBlocks.BLAST_CRUCIBLE)
                    .challenge()
                    .title("Smeltery")
                    .description("Smelt the maximum amount of items possible in a Blast Furnace")
                    .triggeredManually()
                    .parent(activateBlastFurnace)
                    .build(this.output);


            AdvancementHolder getMysticEssence = AdvancementBuilder.create("get_mystic_essence")
                    .icon(ModItems.MYSTIC_ESSENCE)
                    .title("Essence of Minecraft")
                    .description("Obtain a mote of Mystic Essence")
                    .pickupItem(ModItems.MYSTIC_ESSENCE)
                    .parent("story/mine_diamond")
                    .build(this.output);

            AdvancementHolder useShatterplate = AdvancementBuilder.create("use_shatterplate")
                    .icon(ModBlocks.SHATTERPLATE)
                    .title("Hydraulic Press Channel")
                    .description("Crush a block between two Shatterplates pushed by Pistons")
                    .triggeredManually()
                    .parent("story/mine_diamond")
                    .build(this.output);

            AdvancementHolder crackDiamondNodule = AdvancementBuilder.create("crack_diamond_nodule")
                    .icon(ModItems.ORE_NODULE)
                    .componentOnIcon(ModDataComponents.ORE_NODULE_STATE.get(), new OreNoduleItem.State(
                            OreNoduleItem.CRACKS_PER_NODULE, OreNoduleItem.Tier.DIAMOND, OreNoduleItem.CRACKS_PER_NODULE))
                    .title("Gacha")
                    .description("Crack open an Ore Nodule and find Diamonds inside")
                    .triggeredManually()
                    .goal().hidden()
                    .parent("story/mine_diamond")
                    .build(this.output);

            AdvancementHolder discoverEnchantment = AdvancementBuilder.create("discover_enchantment")
                    .icon(Items.BOOK)
                    .title("Thirst For Knowledge")
                    .description("Discover an unknown Enchantment at an Enchanting Table")
                    .triggeredManually()
                    .parent(getMysticEssence)
                    .build(this.output);


            AdvancementHolder discoverAllEnchantments = AdvancementBuilder.create("discover_all_enchantments")
                    .icon(Items.CHISELED_BOOKSHELF)
                    .challenge().hidden()
                    .title("Apocrypha")
                    .description("Discover every Enchantment")
                    .parent(discoverEnchantment)
                    .triggeredManually().build(this.output);


            AdvancementHolder maxEnchantingTable = AdvancementBuilder.create("max_enchanting_table")
                    .icon(Items.ENCHANTING_TABLE)
                    .challenge()
                    .title("Archmage")
                    .description("Use an Enchanting Table that can bestow any Enchantment at its maximum level")
                    .triggeredManually()
                    .parent("story/enchant_item")
                    .build(this.output);

            AdvancementHolder getRevenantScrap = AdvancementBuilder.create("get_revenant_scrap")
                    .icon(ModItems.REVENANT_SCRAP)
                    .hidden()
                    .title("I Always Come Back")
                    .description("Watch a Revenant-enchanted item survive the unsurvivable")
                    .pickupItem(ModItems.REVENANT_SCRAP)
                    .parent("story/enchant_item")
                    .build(this.output);


            AdvancementHolder useFletchingTable = AdvancementBuilder.create("use_fletching_table")
                    .icon(ModItems.FLETCHED_ARROW)
                    .componentOnIcon(ModDataComponents.ARROW_PARTS.get(), ArrowParts.of(Items.ARMADILLO_SCUTE, Items.IRON_BARS, Items.QUARTZ))
                    .title("Fletcher's Paradise")
                    .description("Craft a special Arrow using a Fletching Table")
                    .triggeredManually()
                    .parent("adventure/shoot_arrow")
                    .build(this.output);

            AdvancementHolder getArrowOfPlenty = AdvancementBuilder.create("get_arrow_of_plenty")
                    .icon(ModItems.ARROW_OF_PLENTY)
                    .goal()
                    .hidden()
                    .title("Endless Arrows")
                    .description("Find the rare Arrow of Plenty")
                    .pickupItem(ModItems.ARROW_OF_PLENTY)
                    .parent("adventure/shoot_arrow")
                    .build(this.output);

            AdvancementHolder getHammerblend = AdvancementBuilder.create("get_hammerblend")
                    .icon(ModBlocks.HAMMERBLEND)
                    .title("Not Too Expensive")
                    .description("Mix Iron, Copper and Coal, then smelt them in a Blast Furnace to get Hammerblend, The Blacksmith's Iron")
                    .pickupItem(ModBlocks.HAMMERBLEND)
                    .parent(activateBlastFurnace)
                    .build(this.output);


            AdvancementHolder perfectEnchantment = AdvancementBuilder.create("perfect_enchantment")
                    .icon(Items.ANVIL)
                    .title("Level++")
                    .description("Bring a maximum-level Enchantment to its fullest potential using an Anvil")
                    .triggeredManually()
                    .parent(getHammerblend)
                    .build(this.output);



            AdvancementHolder getGlyphSherd = AdvancementBuilder.create("get_glyph_sherd")
                    .icon(ModItems.GLYPH_SHERD_M)
                    .title("M is for Minecraft")
                    .description("Find a Glyph Sherd")
                    .requireAny()
                    .pickupSeparately(GLYPH_SHERDS)
                    .parent("adventure/salvage_sherd").build(this.output);


            AdvancementHolder getAllGlyphSherds = AdvancementBuilder.create("get_all_glyph_sherds")
                    .icon(ModItems.GLYPH_SHERD_Z).hidden().goal()
                    .title("Words That Stay")
                    .description("Find every Glyph Sherd")
                    .requireAll().pickupSeparately(GLYPH_SHERDS)
                    .parent(getGlyphSherd).build(this.output);


            AdvancementHolder mineTenMillion = AdvancementBuilder.create("mine_ten_million")
                    .icon(Items.NETHERITE_PICKAXE)
                    .superChallenge()
                    .title("Rock and Stone!")
                    .description("Mine 10.000.000 blocks")
                    .completeStat(10_000_000, Stats.BLOCK_MINED)
                    .parent("adventure/root")
                    .build(this.output);


            AdvancementHolder placeOneMillion = AdvancementBuilder.create("place_one_million")
                    .icon(Items.BRICKS)
                    .superChallenge()
                    .title("Beacontown Wasn't Built in a Day")
                    .description("Place 1.000.000 blocks")
                    .completeStat(new StatsTrigger.StatSource.WholeTypeButOnlyBlockItems(Stats.ITEM_USED), 1_000_000)
                    .parent("adventure/root")
                    .build(this.output);


            AdvancementHolder craftHalfMillion = AdvancementBuilder.create("craft_half_million")
                    .icon(Items.CRAFTING_TABLE)
                    .superChallenge()
                    .title("Satiscraftory")
                    .description("Craft 500.000 items")
                    .completeStat(500_000, Stats.ITEM_CRAFTED)
                    .parent("adventure/root")
                    .build(this.output);


            AdvancementHolder walkFiveMillion = AdvancementBuilder.create("walk_five_million")
                    .icon(Items.GOLDEN_BOOTS)
                    .superChallenge()
                    .title("'Cause I Have Walked Five Million Blocks...")
                    .description("Walk, run or sneak for 5.000.000 blocks...")
                    .completeStat(5_000_000_00, Stats.WALK_ONE_CM, Stats.CROUCH_ONE_CM, Stats.SPRINT_ONE_CM)
                    .parent("adventure/root")
                    .build(this.output);

            AdvancementHolder walkTenMillion = AdvancementBuilder.create("walk_ten_million")
                    .icon(Items.NETHERITE_BOOTS)
                    .superChallenge()
                    .title("...And I Will Walk Five Million More")
                    .description("...and then do it again")
                    .completeStat(10_000_000_00, Stats.WALK_ONE_CM, Stats.CROUCH_ONE_CM, Stats.SPRINT_ONE_CM)
                    .parent(walkFiveMillion)
                    .build(this.output);


            AdvancementHolder minecartOneMillion = AdvancementBuilder.create("minecart_one_million")
                    .icon(Items.RAIL)
                    .superChallenge()
                    .title("On a Rail")
                    .description("Ride a Minecart for 1.000.000 blocks")
                    .completeStat(1_000_000_00, Stats.MINECART_ONE_CM)
                    .parent("adventure/root")
                    .build(this.output);


            AdvancementHolder horseOneMillion = AdvancementBuilder.create("horse_one_million")
                    .icon(Items.SADDLE)
                    .superChallenge()
                    .title("Ghost Rider")
                    .description("Ride a Horse for 1.000.000 blocks")
                    .completeStat(1_000_000_00, Stats.HORSE_ONE_CM)
                    .parent("adventure/root")
                    .build(this.output);


            AdvancementHolder survive100Days = AdvancementBuilder.create("survive_100_days")
                    .icon(Items.BREAD)
                    .superGoal()
                    .title("Notable")
                    .description("Play on this world for 100 in-game days")
                    .triggeredManually()
                    .parent("adventure/root")
                    .build(this.output);


            AdvancementHolder survive1000Days = AdvancementBuilder.create("survive_1000_days")
                    .icon(Items.SUNFLOWER)
                    .superChallenge()
                    .title("Sunset of a Thousand Suns")
                    .description("Play on this world for 1.000 in-game days")
                    .triggeredManually()
                    .parent(survive100Days)
                    .build(this.output);


            AdvancementHolder trade100Thousand = AdvancementBuilder.create("trade_100_thousand")
                    .icon(Items.EMERALD)
                    .superChallenge()
                    .title("Craftpitalism")
                    .description("Trade with a Villager 100.000 times")
                    .completeStat(100_000, Stats.TRADED_WITH_VILLAGER)
                    .parent("adventure/trade")
                    .build(this.output);


            AdvancementHolder chargeAccumulator = AdvancementBuilder.create("charge_accumulator")
                    .icon(ModBlocks.ACCUMULATOR)
                    .title("Waxed Lightly Weathered Cut Copper ZAP!").goal()
                    .description("Store a bolt of lightning in a Copper Accumulator by zapping it with a Lightning Rod")
                    .triggeredManually()
                    .parent("adventure/lightning_rod_with_villager_no_fire")
                    .build(this.output);

            AdvancementHolder manyLodestonesTracked = AdvancementBuilder.create("many_lodestones_tracked")
                    .icon(Items.MAP)
                    .title("Overworld Positioning System")
                    .description("Hold a compass tracking 64 Lodestones or more")
                    .triggeredManually()
                    .parent("adventure/use_lodestone")
                    .build(this.output);


            AdvancementHolder getAncientFragment = AdvancementBuilder.create("get_ancient_fragment")
                    .icon(ModItems.ANCIENT_FRAGMENT_PICKAXE)
                    .title("Some Assembly Required")
                    .description("Find an Ancient Fragment")
                    .pickupSeparately(ModItems.ANCIENT_FRAGMENT_ARMOR, ModItems.ANCIENT_FRAGMENT_AXE,
                            ModItems.ANCIENT_FRAGMENT_HOE, ModItems.ANCIENT_FRAGMENT_SHOVEL,
                            ModItems.ANCIENT_FRAGMENT_PICKAXE, ModItems.ANCIENT_FRAGMENT_HANDLE)
                    .requireAny()
                    .parent("adventure/salvage_sherd")
                    .build(this.output);


            AdvancementHolder getAncientTool = AdvancementBuilder.create("get_ancient_tool")
                    .icon(ModItems.ANCIENT_SHOVELAXE)
                    .title("Jack of Two Trades")
                    .description("Craft any Ancient Tool, a combination of two existing tool types. Nifty!")
                    .pickupSeparately(
                            ModItems.ANCIENT_AXEHOE, ModItems.ANCIENT_AXEPICKAXE,
                            ModItems.ANCIENT_SHOVELAXE, ModItems.ANCIENT_SHOVELHOE,
                            ModItems.ANCIENT_PICKAXEHOE, ModItems.ANCIENT_PICKAXESHOVEL)
                    .requireAny()
                    .parent(getAncientFragment)
                    .build(this.output);

            AdvancementHolder getAllAncientTools = AdvancementBuilder.create("get_all_ancient_tools")
                    .icon(ModItems.ANCIENT_AXEPICKAXE)
                    .title("Jack of All Trades")
                    .goal().hidden()
                    .description("Craft every possible combination of Ancient Tool")
                    .pickupSeparately(
                            ModItems.ANCIENT_AXEHOE, ModItems.ANCIENT_AXEPICKAXE,
                            ModItems.ANCIENT_SHOVELAXE, ModItems.ANCIENT_SHOVELHOE,
                            ModItems.ANCIENT_PICKAXEHOE, ModItems.ANCIENT_PICKAXESHOVEL)
                    .requireAll()
                    .parent(getAncientTool)
                    .build(this.output);

            AdvancementHolder getAncientArmor = AdvancementBuilder.create("get_ancient_armor")
                    .icon(ModItems.ANCIENT_CHESTPLATE)
                    .title("Cover Me in Crusty Ceramics")
                    .description("Craft a piece of Ancient Armor")
                    .pickupSeparately(
                            ModItems.ANCIENT_HELMET, ModItems.ANCIENT_LEGGINGS,
                            ModItems.ANCIENT_CHESTPLATE, ModItems.ANCIENT_BOOTS)
                    .requireAny()
                    .parent(getAncientFragment)
                    .build(this.output);


            AdvancementHolder mixPotions = AdvancementBuilder.create("mix_potions")
                    .icon(Items.POTION)
                    .componentOnIcon(DataComponents.POTION_CONTENTS, new PotionContents(Potions.NIGHT_VISION))
                    .title("Both? Both Is Good")
                    .description("Mix two potions together in a Brewing Stand")
                    .triggeredManually()
                    .parent("nether/brew_potion")
                    .build(this.output);


            AdvancementHolder shrinkAndGrow = AdvancementBuilder.create("shrink_and_grow")
                    .icon(Items.POTION)
                    .componentOnIcon(DataComponents.POTION_CONTENTS, new PotionContents(Optional.empty(),
                            Optional.of(ModEffects.SHRINKING.value().getColor()), List.of(), Optional.empty()))
                    .title("Drink Me, Eat Me")
                    .description("Experience both Shrinking and Growing")
                    .criterion("shrinking", EffectsChangedTrigger.TriggerInstance.hasEffects(
                            MobEffectsPredicate.Builder.effects().and(ModEffects.SHRINKING)))
                    .criterion("growing", EffectsChangedTrigger.TriggerInstance.hasEffects(
                            MobEffectsPredicate.Builder.effects().and(ModEffects.GROWING)))
                    .hidden()
                    .parent("nether/brew_potion")
                    .build(this.output);

            AdvancementHolder tipArrows = AdvancementBuilder.create("tip_arrows")
                    .icon(Items.TIPPED_ARROW)
                    .componentOnIcon(DataComponents.POTION_CONTENTS, new PotionContents(Potions.REGENERATION))
                    .title("Here's a Tip")
                    .description("Tip arrows in a Brewing Stand")
                    .triggeredManually()
                    .parent("nether/brew_potion")
                    .build(this.output);

            AdvancementHolder recordDisc = AdvancementBuilder.create("record_disc")
                    .icon(ModItems.ENGRAVABLE_DISC)
                    .title("Anodic Music")
                    .description("Record Note Blocks onto a Blank Disc using a Jukebox. HARDCORE TO THE MEGA!")
                    .triggeredManually()
                    .parent("adventure/play_jukebox_in_meadows")
                    .build(this.output);

            AdvancementHolder remixDisc = AdvancementBuilder.create("remix_disc")
                    .icon(ModItems.ENGRAVABLE_DISC)
                    .componentOnIcon(ModDataComponents.NOTE_BLOCK_SONG.get(), new NoteBlockSong(new HashMap<>(),
                            "ey boys! This one's readin' the advancement JSON! Sic' em!"))
                    .hidden()
                    .title("Minecraft Is My DAW of Choice")
                    .description("Record sounds from an Engraved Disc onto a Blank Disc")
                    .triggeredManually()
                    .parent(recordDisc)
                    .build(this.output);


            AdvancementHolder paintCanvas = AdvancementBuilder.create("paint_canvas")
                    .icon(ModItems.PAINT)
                    .componentOnIcon(ModDataComponents.PAINT.get(), new Paint(Map.of(), 0xFF2ECC71, false))
                    .title("En Plein Air")
                    .description("With a Brush in one hand and a Paint Bucket in the other, make a Canvas your own")
                    .triggeredManually()
                    .parent("adventure/root")
                    .build(this.output);


            AdvancementHolder lockCanvas = AdvancementBuilder.create("lock_canvas")
                    .icon(ModBlocks.CANVAS)
                    .title("Vincent Van Block")
                    .description("Use a Honeycomb on a Canvas to wax it, making it permanently sealed")
                    .triggeredManually()
                    .parent(paintCanvas)
                    .build(this.output);


            AdvancementHolder seeVoidFinger = AdvancementBuilder.create("see_void_finger")
                    .icon(ModItems.VOID_GLASS_SHARD)
                    .hidden()
                    .title("Echoing Void")
                    .description("Witness a Void Finger crystallize End Stone into Void Glass")
                    .triggeredManually()
                    .parent("end/root")
                    .build(this.output);

            AdvancementHolder runicTelepad = AdvancementBuilder.create("runic_telepad")
                    .icon(ModBlocks.RUNESTONE)
                    .title("Thinking With Runestones")
                    .description("Step on a Runestone and find yourself standing on a different one with the same Rune")
                    .triggeredManually()
                    .parent(seeVoidFinger)
                    .build(this.output);


            AdvancementHolder callVoidFinger = AdvancementBuilder.create("call_void_finger")
                    .icon(ModBlocks.VOID_GLASS_BLOCK).goal()
                    .title("Stormcaller")
                    .description("Using a Shard of Void Glass, find a thin spot in the fabric of the End and provoke the Void with the Beam of a Void Glass block")
                    .triggeredManually()
                    .parent(seeVoidFinger)
                    .build(this.output);


            AdvancementHolder beaconTravel = AdvancementBuilder.create("beacon_travel")
                    .goal()
                    .icon(Blocks.BEACON)
                    .title("There and Back Again")
                    .description("Use Void Glass to travel between two distant, maximum-level Beacons with beams of the same color")
                    .triggeredManually()
                    .parent(seeVoidFinger)
                    .build(this.output);

            AdvancementHolder getTranquilglass = AdvancementBuilder.create("get_tranquilglass")
                    .icon(ModBlocks.TRANQUILGLASS)
                    .title("Peace and Quiet")
                    .description("Obtain Tranquil Glass, a block that brings peace to the world around it using a Beacon or any light")
                    .pickupItem(ModBlocks.TRANQUILGLASS)
                    .parent("end/dragon_egg")
                    .build(this.output);

            AdvancementHolder useRescuer = AdvancementBuilder.create("use_rescuer")
                    .icon(ModBlocks.END_RESCUER)
                    .title("End-surance Policy")
                    .description("Escape death by using an End Rescuer")
                    .triggeredManually()
                    .parent("end/dragon_egg")
                    .build(this.output);

            AdvancementHolder useShaper = AdvancementBuilder.create("use_shaper")
                    .icon(ModItems.SHAPER)
                    .title("Transmogrification")
                    .description("Use a Shaper to change the shape of a block")
                    .triggeredManually()
                    .parent("end/root")
                    .build(this.output);

            AdvancementHolder useWrench = AdvancementBuilder.create("use_wrench")
                    .icon(ModItems.WRENCH)
                    .title("Texas Style")
                    .description("Use a Wrench to rotate or configure a block")
                    .triggeredManually()
                    .parent("adventure/root")
                    .build(this.output);


            AdvancementHolder openLostBundle = AdvancementBuilder.create("open_lost_bundle")
                    .icon(ModItems.LOST_BUNDLE)
                    .title("Finder's Fee")
                    .description("Recover a lost item by opening a Bundle purchased from a Wandering Trader. Don't forget to thank them!")
                    .triggeredManually()
                    .parent("adventure/trade")
                    .build(this.output);

            List<ItemLike> fireflyJars = List.of(ModItems.FIREFLY_JAR, ModItems.FIREFLY_JAR_LUSH, ModItems.FIREFLY_JAR_SCULK,
                    ModItems.FIREFLY_JAR_MUSHROOM, ModItems.FIREFLY_JAR_PALE, ModItems.FIREFLY_JAR_CRIMSON, ModItems.FIREFLY_JAR_WARPED,
                    ModItems.FIREFLY_JAR_END, ModItems.FIREFLY_JAR_SOUL);

            AdvancementHolder getFireflyJar = AdvancementBuilder.create("get_firefly_jar")
                    .icon(ModItems.FIREFLY_JAR)
                    .title("You Would Not Believe Your Eyes")
                    .description("Open an Empty Firefly Jar and wait for some Fireflies to take the bait")
                    .pickupSeparately(fireflyJars)
                    .requireAny()
                    .parent("adventure/root")
                    .build(this.output);

            AdvancementHolder getAllFireflyJars = AdvancementBuilder.create("get_all_firefly_jars")
                    .icon(ModItems.FIREFLY_JAR_SCULK).goal()
                    .title("Kaleidoscope")
                    .description("Collect every type of Firefly there is")
                    .pickupSeparately(fireflyJars)
                    .requireAll()
                    .parent(getFireflyJar)
                    .build(this.output);


            AdvancementHolder buildCopperGolem = AdvancementBuilder.create("build_copper_golem")
                    .icon(Items.COPPER_GOLEM_SPAWN_EGG)
                    .title("Hello, World!")
                    .description("Build a Copper Golem, your very own sorting buddy")
                    .criterion("build_golem", SummonedEntityTrigger.TriggerInstance.summonedEntity(
                            EntityPredicate.Builder.entity()
                                    .of(this.output.lookup(Registries.ENTITY_TYPE), EntityTypes.COPPER_GOLEM)))
                    .parent("adventure/root")
                    .build(this.output);



            AdvancementHolder seeCopperGolemCommunicate = AdvancementBuilder.create("see_copper_golem_communicate")
                    .icon(Items.COPPER_GOLEM_STATUE.weathering().unaffected())
                    .title("Internet of Things")
                    .description("Watch two Copper Golems share information about your chests using their antennae")
                    .triggeredManually()
                    .parent(buildCopperGolem)
                    .build(this.output);

            AdvancementHolder useMagnet = AdvancementBuilder.create("use_magnet")
                    .icon(ModItems.MAGNET)
                    .title("Get Over Here!")
                    .description("Grab an Item from afar using a Magnet")
                    .triggeredManually()
                    .parent("adventure/root")
                    .build(this.output);

            AdvancementHolder useClimbingPicks = AdvancementBuilder.create("use_climbing_picks")
                    .icon(ModItems.CLIMBING_PICK)
                    .title("Mount Kami")
                    .description("With a Climbing Pick in each hand, climb your way up the side of a block")
                    .triggeredManually()
                    .parent("adventure/kill_a_mob")
                    .build(this.output);

            AdvancementHolder playGoatHorn = AdvancementBuilder.create("play_goat_horn")
                    .icon(Items.GOAT_HORN)
                    .title("LOUD NOISES!")
                    .description("Toot a Goat Horn")
                    .triggeredManually(Items.GOAT_HORN)
                    .parent("adventure/root")
                    .build(this.output);

            AdvancementBuilder playAllGoatHorns = AdvancementBuilder.create("play_all_goat_horns")
                    .icon(Items.GOAT_HORN)
                    .goal()
                    .title("G.O.A.T.")
                    .description("Toot every type of Goat Horn there is")
                    .requireAll()
                    .parent(playGoatHorn);
            List.of(Instruments.PONDER_GOAT_HORN, Instruments.SING_GOAT_HORN, Instruments.SEEK_GOAT_HORN,
                            Instruments.FEEL_GOAT_HORN, Instruments.ADMIRE_GOAT_HORN, Instruments.CALL_GOAT_HORN,
                            Instruments.YEARN_GOAT_HORN, Instruments.DREAM_GOAT_HORN)
                    .forEach(k -> playAllGoatHorns.triggeredManually(k.identifier().toString()));
            playAllGoatHorns.build(this.output);

            AdvancementHolder playCopperHorn = AdvancementBuilder.create("play_copper_horn")
                    .icon(ModItems.COPPER_HORN)
                    .title("Instrument Maniac")
                    .description("Toot a Copper Horn")
                    .triggeredManually(ModItems.COPPER_HORN)
                    .parent(playGoatHorn)
                    .build(this.output);

            AdvancementHolder playCopperTrumpet = AdvancementBuilder.create("play_copper_trumpet")
                    .icon(ModItems.COPPER_TRUMPET)
                    .title("Doot Doot")
                    .description("Make a Copper Trumpet blare")
                    .triggeredManually(ModItems.COPPER_TRUMPET)
                    .parent(playGoatHorn)
                    .build(this.output);

            AdvancementHolder freezeBlaze = AdvancementBuilder.create("freeze_blaze")
                    .icon(Items.BLUE_ICE)
                    .goal()
                    .title("Chill...")
                    .description("Kill a Blaze by freezing it to death")
                    .triggeredManually()
                    .parent("nether/obtain_blaze_rod")
                    .build(this.output);

            AdvancementHolder ricochetKill = AdvancementBuilder.create("ricochet_kill")
                    .icon(Items.SHIELD)
                    .goal()
                    .title("Not ever!")
                    .description("Kill a mob with a shot deflected by a Ricochet Shield")
                    .triggeredManually()
                    .parent("story/deflect_arrow")
                    .build(this.output);

            AdvancementHolder reboundBounce = AdvancementBuilder.create("rebound_bounce")
                    .icon(Items.SLIME_BALL)
                    .title("I Can See My Base From Here!")
                    .description("Bounce off the ground with a Rebound Shield")
                    .triggeredManually()
                    .parent("story/deflect_arrow")
                    .build(this.output);

            AdvancementHolder dodgeAttack = AdvancementBuilder.create("dodge_attack")
                    .icon(Items.FEATHER)
                    .title("Ultra Instinct")
                    .description("Dodge an attack with Evasion")
                    .triggeredManually()
                    .parent("story/enchant_item")
                    .build(this.output);

            AdvancementHolder storedDamageKill = AdvancementBuilder.create("stored_damage_kill")
                    .icon(Items.GOLDEN_SWORD)
                    .goal()
                    .title("This Weapon Does Not Waste")
                    .description("Kill a mob with damage stored by Overkill")
                    .triggeredManually()
                    .parent("story/enchant_item")
                    .build(this.output);

            AdvancementHolder chainReaction = AdvancementBuilder.create("chain_reaction")
                    .icon(Items.CREEPER_HEAD)
                    .challenge()
                    .title("Like Uranium Atoms")
                    .description("Witness a single explosion set off 5 Creepers")
                    .triggeredManually()
                    .parent(maxPowderKeg)
                    .build(this.output);

            AdvancementHolder killAllSplitEndermites = AdvancementBuilder.create("kill_all_split_endermites")
                    .icon(Items.ENDERMITE_SPAWN_EGG)
                    .goal()
                    .title("Annoying Little Buggers")
                    .description("Wipe out every Endermite that split from a single one")
                    .triggeredManually()
                    .parent("adventure/kill_a_mob")
                    .build(this.output);

            AdvancementHolder findOreWithEchoBell = AdvancementBuilder.create("find_ore_with_echo_bell")
                    .icon(ModItems.ECHO_BELL)
                    .title("For Thee")
                    .description("Track down some ore using an Echo Bell")
                    .triggeredManually()
                    .parent("adventure/avoid_vibration")
                    .build(this.output);

            AdvancementHolder callHorse = AdvancementBuilder.create("call_horse")
                    .icon(Items.IRON_HORSE_ARMOR)
                    .title("Come Hither")
                    .description("Call your horse to your side with a Goat Horn")
                    .triggeredManually()
                    .parent(playGoatHorn)
                    .build(this.output);

            AdvancementHolder witnessHaunting = AdvancementBuilder.create("witness_haunting")
                    .icon(Items.NETHERRACK)
                    .challenge().hidden()
                    .title("HIM")
                    .description("§kAND THEN THE NIGHTMARES SHALL BEGIN")
                    .triggeredManually()
                    .parent("adventure/root")
                    .build(this.output);

            AdvancementHolder completeAllFrescoes = AdvancementBuilder.create("complete_all_frescoes")
                    .icon(ModItems.CREAKING_FRESCO_PIECE_5)
                    .challenge()
                    .title("It Belongs In A Museum!")
                    .description("Piece together all four Frescoes")
                    .triggeredManually(ModBlocks.CREAKING_FRESCO.get().getDescriptionId())
                    .triggeredManually(ModBlocks.PORTAL_FRESCO.get().getDescriptionId())
                    .triggeredManually(ModBlocks.SNIFFER_FRESCO.get().getDescriptionId())
                    .triggeredManually(ModBlocks.WARDEN_FRESCO.get().getDescriptionId())
                    .requireAll()
                    .parent("adventure/salvage_sherd")
                    .build(this.output);

            AdvancementHolder zoglinShankPoison = AdvancementBuilder.create("zoglin_shank_poison")
                    .icon(ModItems.ZOGLIN_SHANK)
                    .hidden()
                    .title("Repugnant")
                    .description("Poison a mob by slapping it with a Zoglin Shank")
                    .triggeredManually()
                    .parent("nether/root")
                    .build(this.output);

            AdvancementHolder getFourLeafClover = AdvancementBuilder.create("get_four_leaf_clover")
                    .icon(ModItems.FOUR_LEAF_CLOVER)
                    .title("Pocoloco")
                    .description("Find a Lucky Clover")
                    .pickupItem(ModItems.FOUR_LEAF_CLOVER)
                    .parent("adventure/root")
                    .build(this.output);


            AdvancementHolder getSnailShell = AdvancementBuilder.create("get_snail_shell")
                    .icon(ModBlocks.SNAIL_SHELL)
                    .title("Mollusk Husk")
                    .description("Uncover the shell of an ancient Snail")
                    .pickupItem(ModBlocks.SNAIL_SHELL)
                    .parent("adventure/salvage_sherd")
                    .build(this.output);

            AdvancementHolder fillSnault = AdvancementBuilder.create("fill_snault")
                    .icon(ModBlocks.SNAULT)
                    .goal()
                    .title("It's Like It's Bigger On The Inside")
                    .description("Fill a Snault to the brim")
                    .triggeredManually()
                    .parent(getSnailShell)
                    .build(this.output);


        }

    }


}
