package net.plat12.essenceofminecraft.data.gen.config;

import net.minecraft.core.BlockPos;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.*;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;


public class ModConfig {
    public static final ModConfigSpec SPEC;
    static final Builder BUILDER = new ModConfigSpec.Builder();
    private static final String EOMC_NAME = "Essence of Minecraft";
    private static final String COMMON_KEY = ".section." + EssenceOfMinecraft.MOD_ID + ".synced.toml";
    private static final String TITLE = ".title";
    private static final String BASE_KEY = EssenceOfMinecraft.MOD_ID + ".configuration";

    static {
        ConfigBuilder.CONFIG_TRANSLATIONS.put(BASE_KEY + COMMON_KEY, EOMC_NAME);
        ConfigBuilder.CONFIG_TRANSLATIONS.put(BASE_KEY + COMMON_KEY + TITLE, EOMC_NAME);
        ConfigBuilder.CONFIG_TRANSLATIONS.put(BASE_KEY + TITLE, EOMC_NAME);
        Progression.init();
        Crafting.init();
        Hunger.init();
        World.init();
        Mobs.init();
        Machines.init();
        SPEC = BUILDER.build();
    }

    public static class Hunger {

        private static final ConfigCategory HUNGER =
                new ConfigCategory("hunger", "Hunger",
                        "Configure the mod's reworked hunger system.");

        public static final BooleanValue ENABLE_HUNGER_REWORK = HUNGER.config("enable_hunger_rework", "Hunger Rework",
                "Replace the hunger bar with food that directly regenerates health."
                        + "\nIf this is turned off, hunger behaves like in Vanilla and the other options in this section have no effect.",
                RestartType.NONE, true);

        public static final DoubleValue HEALTH_PER_SATURATION = HUNGER.config("health_per_saturation", "Saturation to Heal One Half-Heart",
                "The rate at which saturation is converted to health (half-hearts). The default value of 2 / 3 matches Vanilla behaviour.",
                RestartType.NONE, 2 / 3D, 0.0001, 10);


        public static final DoubleValue SECONDS_PER_HEALTH = HUNGER.config("seconds_per_health", "Seconds to Heal One Half-Heart",
                "How many seconds half a heart of health takes to regenerate from food",
                RestartType.NONE, 1, 0.0001, 120);


        public static final DoubleValue SATURATION_EFFECT_MULTIPLIER = HUNGER.config("saturation_effect_multiplier", "Saturation Regeneration Bonus",
                "The multiplier applied to the food regeneration speed when the player has the Saturation Effect. Multiplier is equal to effect level * mult.\nSetting this value to 1 makes the first level of the Saturation Effect have no impact.",
                RestartType.NONE, 1.15, 1, 3);



        public static final EnumValue<ExhaustionEffect> EXHAUSTION_EFFECT = HUNGER.config("exhaustion_effect", "Exhaustion Effect",
                """
                        Whether performing energy-intensive actions while regenerating should:
                        - Do nothing (NO_EFFECT)
                        - Pause the regeneration until exhaustion reaches 0 (PAUSE_REGENERATION)
                        - Slow the regeneration speed until exhaustion reaches 0 (SLOW_REGENERATION)
                        - Waste the regenerated health until exhaustion reaches 0 (WASTE_REGENERATION)
                        Setting this to NO_EFFECT will also make the Hunger potion effect do nothing.""",
                RestartType.NONE, ExhaustionEffect.PAUSE_REGENERATION, ExhaustionEffect.class);


        public static final DoubleValue EXHAUSTION_MULTIPLIER = HUNGER.config("exhaustion_multiplier", "Exhaustion Regeneration Penalty",
                """
                        The multiplier applied to the food regeneration speed when the player is performing an energy-intensive action.\
                        
                        Only has an effect if the Exhaustion Effect is set to SLOW_REGENERATION.\
                        
                        Setting this value to 1 is the same as setting the Exhaustion Effect to NO_EFFECT, and setting it to 0 is the same as setting it to WASTE_REGENERATION""",
                RestartType.NONE, 0.25, 0, 1);


        public static final EnumValue<ExhaustionEffect> SPRINTING_EFFECT = HUNGER.config("sprinting_effect", "Sprinting Effect",
                """
                        Whether sprinting, swimming or jumping while regenerating should:
                        - Do nothing (NO_EFFECT)
                        - Pause the regeneration (PAUSE_REGENERATION)
                        - Slow the regeneration speed (SLOW_REGENERATION)
                        - Waste the regenerated health (WASTE_REGENERATION)
                        This is distinct from the selected Exhaustion Effect, and is applied separately.""",
                RestartType.NONE, ExhaustionEffect.PAUSE_REGENERATION, ExhaustionEffect.class);


        public static final DoubleValue SPRINTING_MULTIPLIER = HUNGER.config("sprinting_multiplier", "Sprinting Regeneration Penalty",
                """
                        The multiplier applied to the food regeneration speed when the player is sprinting, swimming or jumping.\
                        
                        Only has an effect if the Sprinting Effect is set to SLOW_REGENERATION.\
                        
                        Setting this value to 1 is the same as setting the Sprinting Effect to NO_EFFECT, and setting it to 0 is the same as setting it to WASTE_REGENERATION
                        
                        This is distinct from the selected Exhaustion Effect, and is applied separately.""",
                RestartType.NONE, 0.25, 0, 1);


        public static void init() {

        }

        public enum ExhaustionEffect {
            NO_EFFECT,
            PAUSE_REGENERATION,
            SLOW_REGENERATION,
            WASTE_REGENERATION
        }

    }

    public static class Progression {
        private static final ConfigCategory PROGRESSION =
                new ConfigCategory("progression", "Progression",
                        "Configure the changes to the game's main aspects of progression.");

        public static void init() {
            End.init();
            Homesteading.init();
        }

        public static class Homesteading {
            private static final ConfigCategory HOMESTEADING =
                    new ConfigCategory(PROGRESSION, "homesteading", "Food, Agriculture and Husbandry",
                            "Configure the changes to food items, crops and farm animals");
            public static final DoubleValue CROP_GROWTH_MULTIPLIER = HOMESTEADING.config("crop_growth_multiplier", "Crop Growth Speed Multiplier",
                    "A multiplier on the speed at which crops grow.\nSetting this value to 1 makes crops grow at their usual speed, and higher values make them grow faster.", RestartType.NONE, 0.5, 0.1, 10);
            public static final BooleanValue ENABLE_HUSBANDRY_REWORK = HOMESTEADING.config("enable_husbandry_rework", "Husbandry Rework",
                    "Make baby animals consume grass (or mycelium, for Mooshrooms) to grow up and rework how chickens breed.", RestartType.NONE, true);

            public static final BooleanValue LIVE_FISH = HOMESTEADING.config("live_fish", "Catch Live Fish",
                    "Make fish caught with a Fishing Rod jump out of the water alive instead of being caught as items.",
                    RestartType.NONE, true);

            public static final DoubleValue MIN_CHEESE_DAYS = HOMESTEADING.config("min_cheese_days", "Minimum Cheese Aging Time",
                    "How many in-game days Cheese takes to age on average in total darkness.",
                    RestartType.NONE, 2, 0.1, 100);

            public static final DoubleValue MAX_CHEESE_DAYS = HOMESTEADING.config("max_cheese_days", "Maximum Cheese Aging Time",
                    "How many in-game days Cheese takes to age on average in full light.",
                    RestartType.NONE, 8, 0.1, 100);

            public static final DoubleValue SALT_CHANCE = HOMESTEADING.config("salt_chance", "Salt Creation Chance",
                    "The chance that a full Water Cauldron above a heat source has of turning into a Salty Cauldron each time it is randomly ticked."
                            + "\nA value of 1 is a 100% chance, and setting this value to 0 disables it entirely.",
                    RestartType.NONE, 0.25, 0, 1);

            public static final IntValue WANDERBERRIES_DISTANCE = HOMESTEADING.config("wanderberries_distance", "Wanderberries Distance",
                    "The distance from the player's spawn point, in blocks, at which Wanderberries provide the configured hunger and saturation.",
                    RestartType.NONE, 750, 1, 1000000);

            public static final IntValue WANDERBERRIES_HUNGER = HOMESTEADING.config("wanderberries_hunger", "Wanderberries Hunger",
                    "The hunger that Wanderberries provide at the Wanderberries Distance.",
                    RestartType.NONE, 8, 2, 20);

            public static final DoubleValue WANDERBERRIES_SATURATION = HOMESTEADING.config("wanderberries_saturation", "Wanderberries Saturation",
                    "The saturation that Wanderberries provide at the Wanderberries Distance.",
                    RestartType.NONE, 12.8, 0.4, 40);

            public static void init() {
                Wine.init();
            }

            public static class Wine {
                private static final ConfigCategory WINE =
                        new ConfigCategory(HOMESTEADING, "wine", "Wine",
                                "Configure how Wine is made and how it ages.");

                public static final DoubleValue FERMENTATION_MINUTES = WINE.config("fermentation_minutes", "Fermentation Time",
                        "The base amount of minutes that Wine takes to ferment in a Cask."
                                + "\nEach bottle in the Cask adds a quarter of this time.",
                        RestartType.NONE, 20, 0.05, 1440);

                public static final DoubleValue PEAK_YEARS = WINE.config("peak_years", "Years for Peak Age",
                        "How many in-game years Wine that ages with time takes to reach its peak.",
                        RestartType.NONE, 16, 0.01, 10000);

                public static final DoubleValue PEAK_KILOMETERS = WINE.config("peak_kilometers", "Kilometers for Peak Age",
                        "How many kilometers away from where it was bottled Wine that ages with distance needs to be to reach its peak.",
                        RestartType.NONE, 10000, 0.01, 100000);

                public static final DoubleValue PEAK_TEMPERATURE = WINE.config("peak_temperature", "Temperature for Peak Age",
                        "How much hotter than where it was bottled the location of Wine that ages with temperature needs to be for it to reach its peak."
                                + "\nDeserts have a temperature of 2, and the Nether has a temperature of 4.",
                        RestartType.NONE, 5, 0.01, 100);

                public static final DoubleValue PEAK_DURATION_BONUS = WINE.config("peak_duration_bonus", "Peak Duration Bonus",
                        "How much longer the Effects of Wine last at its peak."
                                + "\nA value of 1 is a 100% increase.",
                        RestartType.NONE, 100D, 0, 1000);

                public static final DoubleValue PEAK_POTENCY_BONUS = WINE.config("peak_potency_bonus", "Peak Potency Bonus",
                        "How much stronger the Effects of Wine are at its peak."
                                + "\nA value of 1 is a 100% increase.",
                        RestartType.NONE, 10D, 0, 100);

                public static final DoubleValue PEAK_FOOD_BONUS = WINE.config("peak_food_bonus", "Peak Food Bonus",
                        "How much more food Wine provides at its peak."
                                + "\nA value of 1 is a 100% increase.",
                        RestartType.NONE, 5D, 0, 100);

                public static void init() {
                }
            }
        }

        public static class End {
            private static final ConfigCategory END =
                    new ConfigCategory(PROGRESSION, "end", "The End",
                            "Configure the changes to the End dimension.");
            public static final IntValue END_SPAWN_X = END.config("end_spawn_x", "End Spawn Point X",
                    "The X coordinate of the End spawn point."
                            + "\nWARNING: Any value between -1024 and 1024 will be clamped to keep the spawnpoint in the Outer End",
                    RestartType.NONE, 7000, -30_000_000, 30_000_000);

            public static final IntValue END_SPAWN_Z = END.config("end_spawn_z", "End Spawn Point Z",
                    "The Z coordinate of the End spawn point."
                            + "\nWARNING: Any value between -1024 and 1024 will be clamped to keep the spawnpoint in the Outer End",
                    RestartType.NONE, 7000, -30_000_000, 30_000_000);
            public static final BooleanValue SPAWN_VOID_FINGERS = END.config("spawn_void_fingers", "Spawn Void Fingers",
                    "Spawn 'Void Fingers' in the Outer End, allowing Void Glass to be obtained.\nIf this is turned off, Void Glass and all its products will be unobtainable.",
                    RestartType.NONE, true);

            public static final BooleanValue SPAWN_PHANTOMS = END.config("spawn_phantoms", "Spawn End Phantoms",
                    "Spawn Phantoms in the End.",
                    RestartType.NONE, true);

            public static BlockPos getSpawn() {
                int x = END_SPAWN_X.getAsInt();
                int z = END_SPAWN_Z.getAsInt();
                return new BlockPos(
                        Math.max(Math.abs(x), 1024) * (x < 0 ? -1 : 1),
                        64,
                        Math.max(Math.abs(z), 1024) * (z < 0 ? -1 : 1));
            }

            public static void init() {
                Storms.init();
                ThinSpots.init();
                Endermen.init();
                BeaconTravel.init();
            }

            public static class Storms {
                private static final ConfigCategory STORMS =
                        new ConfigCategory(END, "void_storms", "Void Finger Storms",
                                "Configure the storms that Void Fingers appear in.\nNone of these have an effect if Spawn Void Fingers is disabled.");

                public static final IntValue MIN_MINUTES_BETWEEN_STORMS = STORMS.config("min_minutes_between_storms", "Minimum Time Between Storms",
                        "The minimum amount of minutes between two storms.",
                        RestartType.NONE, 20, 1, 1440);

                public static final IntValue MAX_MINUTES_BETWEEN_STORMS = STORMS.config("max_minutes_between_storms", "Maximum Time Between Storms",
                        "The maximum amount of minutes between two storms.",
                        RestartType.NONE, 30, 1, 1440);

                public static final IntValue MIN_STRIKES = STORMS.config("min_strikes", "Minimum Strikes per Storm",
                        "The minimum amount of Void Fingers in a storm.",
                        RestartType.NONE, 6, 1, 64);

                public static final IntValue MAX_STRIKES = STORMS.config("max_strikes", "Maximum Strikes per Storm",
                        "The maximum amount of Void Fingers in a storm.",
                        RestartType.NONE, 8, 1, 64);

                public static final IntValue MAX_ORES = STORMS.config("max_ores", "Maximum Ores per Strike",
                        "The maximum amount of End Stone that a Void Finger can turn into Void Glass Ore.",
                        RestartType.NONE, 12, 1, 256);

                public static final IntValue MAX_ORES_FOCUSED = STORMS.config("max_ores_focused", "Maximum Ores per Lightning Rod Strike",
                        "The maximum amount of End Stone that a Void Finger can turn into Void Glass Ore when it hits a Lightning Rod.",
                        RestartType.NONE, 24, 1, 256);

                public static void init() {
                }
            }

            public static class ThinSpots {
                private static final ConfigCategory THIN_SPOTS =
                        new ConfigCategory(END, "thin_spots", "Thin Spots",
                                "Configure the hidden spots that Void Glass can tear open.\nNone of these have an effect if Spawn Void Fingers is disabled.");

                public static final IntValue SPACING = THIN_SPOTS.config("spacing", "Thin Spot Spacing",
                        "The average distance, in blocks, between two thin spots."
                                + "\nWARNING: Changing this value in an existing world moves all of its thin spots.",
                        RestartType.WORLD, 1280, 128, 100000);

                public static final DoubleValue SENSING_RANGE = THIN_SPOTS.config("sensing_range", "Sensing Range",
                        "How close to a thin spot players need to be to sense it, as a fraction of the Thin Spot Spacing.",
                        RestartType.NONE, 0.6, 0.05, 2);

                public static final IntValue STRIKES = THIN_SPOTS.config("strikes", "Strikes per Thin Spot",
                        "The amount of Void Fingers that appear when a thin spot is torn open.",
                        RestartType.NONE, 6, 1, 64);

                public static final BooleanValue SENSING_SOUND = THIN_SPOTS.config("sensing_sound", "Sensing Sound",
                        "Play a pulse that gets faster and higher as players holding Void Glass get closer to a thin spot.",
                        RestartType.NONE, true);

                public static final BooleanValue SENSING_WISP = THIN_SPOTS.config("sensing_wisp", "Sensing Wisp",
                        "Show a wisp of particles that points players holding Void Glass towards the closest thin spot.",
                        RestartType.NONE, true);

                public static void init() {
                }
            }

            public static class Endermen {
                private static final ConfigCategory ENDERMEN =
                        new ConfigCategory(END, "endermen", "Endermen",
                                "Configure how Endermen behave in the End.");

                public static final BooleanValue CALM_IN_END = ENDERMEN.config("calm_in_end", "Calm Endermen",
                        "Prevent Endermen in the End from being angered by players looking at them.",
                        RestartType.NONE, true);

                public static final IntValue ANGER_RADIUS = ENDERMEN.config("anger_radius", "Anger Radius",
                        "The distance, in blocks, within which Endermen are angered by mining Void Glass Ore or tearing open a thin spot."
                                + "\nSetting this value to 0 disables this entirely.",
                        RestartType.NONE, 32, 0, 128);

                public static final IntValue ANGER_SECONDS = ENDERMEN.config("anger_seconds", "Anger Duration",
                        "How many seconds Endermen stay angry for after Void Glass Ore is mined or a thin spot is torn open.",
                        RestartType.NONE, 180, 1, 3600);

                public static void init() {
                }
            }

            public static class BeaconTravel {
                private static final ConfigCategory BEACON_TRAVEL =
                        new ConfigCategory(END, "beacon_travel", "Beacon Travel",
                                "Configure travelling between Beacons with Void Glass.");

                public static final BooleanValue ENABLED = BEACON_TRAVEL.config("enabled", "Beacon Travel",
                        "Allow players to travel between Beacons with the same beam colors by using Void Glass on them.",
                        RestartType.NONE, true);

                public static final IntValue MIN_DISTANCE = BEACON_TRAVEL.config("min_distance", "Minimum Travel Distance",
                        "The minimum distance, in blocks, between two Beacons that can be travelled between.",
                        RestartType.NONE, 512, 0, 1000000);

                public static final BooleanValue CONSUME_GLASS = BEACON_TRAVEL.config("consume_glass", "Consume Void Glass",
                        "Consume the Void Glass used to travel.",
                        RestartType.NONE, true);

                public static void init() {
                }
            }
        }


    }

    public static class Crafting {
        private static final ConfigCategory CRAFTING =
                new ConfigCategory("crafting", "Crafting & Enchanting",
                        "Configure the changes to Potion Brewing, Enchanting, The Anvil, and the new Blast Furnace.");

        public static void init() {
            Brewing.init();
            Enchanting.init();
            Anvil.init();
            BlastFurnace.init();
        }


        public static class Brewing {
            private static final ConfigCategory BREWING =
                    new ConfigCategory(CRAFTING, "brewing", "Potion Brewing",
                            "Configure the changes to Potion Brewing.");

            public static final IntValue MAX_MIXED_EFFECTS = BREWING.config("max_mixed_effects", "Maximum Effects Per Potion",
                    "Allows potions to be mixed in a Brewing Stand until they have this many effects."
                            + "\nSetting this value to 1 disables potion mixing entirely."
                            + "\nSome effects are only brewable by mixing.",
                    RestartType.NONE, 2, 1, 8);


            public static final IntValue MAX_EXTENSION_STEPS = BREWING.config("max_extension_steps", "Maximum Extension Steps",
                    "Allows potions to be extended in a Brewing Stand this many times."
                            + "\nSetting this value to 0 disables potion extension entirely.",
                    RestartType.NONE, 2, 0, 8);

            public static final IntValue MAX_AMPLIFIER = BREWING.config("max_amplifier", "Maximum Effect Level",
                    "Allows potions to be amplified in a Brewing Stand until their effect is of the specified level."
                            + "\nSetting this value to 1 disables potion amplification entirely.",
                    RestartType.NONE, 3, 1, 8);


            public static void init() {
            }

        }

        public static class Enchanting {
            private static final ConfigCategory ENCHANTING =
                    new ConfigCategory(CRAFTING, "enchanting", "Enchanting",
                            "Configure the changes to the Enchanting system.");

            public static final DoubleValue LEVEL_TO_ESSENCE_MULT = ENCHANTING.config("level_to_essence_mult", "XP Level to Mystic Essence Rate",
                    "The conversion rate between vanilla XP levels and Mystic Essence item counts, used by the Enchanting system",
                    RestartType.NONE, 1.25, 0.1, 6);

            public static final DoubleValue XP_POINTS_TO_ESSENCE_MULT = ENCHANTING.config("xp_points_to_essence_mult", "XP Point to Mystic Essence Rate",
                    "The conversion rate between vanilla XP points and Mystic Essence item counts.\nOnly used by Bottles O' Enchanting.",
                    RestartType.NONE, 2.25, 0.1, 6);

            public static final DoubleValue TREASURE_COST_MULT = ENCHANTING.config("treasure_cost_mult", "Treasure Cost Multiplier",
                    "The multiplier Treasure Enchantments have on their Essence Cost in Enchanting",
                    RestartType.NONE, 2.5, 0, 6);

            public static final DoubleValue TREASURE_WEIGHT_MULT = ENCHANTING.config("treasure_weight_mult", "Treasure Weight Multiplier",
                    "The multiplier Treasure Enchantments have on their weight.\nLower means rarer",
                    RestartType.NONE, 0.1, 0, 6);

            public static final DoubleValue MAX_RANDOMIZED_DISCOUNT = ENCHANTING.config("max_randomized_discount", "Maximum Random Enchanting Discount",
                    "The maximum discount that can be applied when randomly enchanting. A value of 1 is a maximum discount of 100%",
                    RestartType.NONE, 0.85, 0, 1);

            public static final IntValue BOTTLE_ESSENCE_CAPACITY = ENCHANTING.config("bottle_essence_capacity", "Bottle Essence Capacity",
                    "The maximum amount of Mystic Essence that can be stored in a Bottle O' Enchanting.",
                    RestartType.NONE, 256, 1, 16384);

            public static void init() {
                Table.init();
            }

            public static class Table {

                private static final ConfigCategory TABLE =
                        new ConfigCategory(ENCHANTING, "table", "Enchanting Table",
                                "Configure the changes to the Enchanting Table.");


                public static final IntValue LIBRARY_RADIUS = TABLE.config("library_radius",
                        "Library Scan Radius",
                        "The radius, in blocks, that an Enchanting Table will scan around itself for Chiseled Bookshelves and Lecterns."
                                + "\nAn excessive radius can negatively impact performance.",
                        RestartType.NONE, 12, 4, 64);

                public static final IntValue MAX_ESSENCE = TABLE.config("max_essence",
                        "Essence Capacity",
                        "The amount of Mystic Essence that can be stored in an Enchanting Table.",
                        RestartType.NONE, 2048, 64, 16384);

                public static final DoubleValue LIBRARY_LEVELS_PER_EXTRA_LIBRARY_SLOT = TABLE.config("library_levels_per_extra_library_slot",
                        "Library Levels per Library Slot",
                        "The total Library Levels an Enchanting Table needs to have to allow one more Enchantment to be visible in the Library."
                                + "\nLibrary levels are calculated as the total sum of all levels of that Enchantment in books in the Library, divided by that Enchantment's max level.",
                        RestartType.NONE, 8, 0.1, 64);

                public static final DoubleValue LIBRARY_LEVELS_PER_EXTRA_RANDOM_ENCHANT = TABLE.config("library_levels_per_extra_random_enchant",
                        "Library Levels per Random Enchantment",
                        "The total Library Levels an Enchanting Table needs to have to allow one more Enchantment to be applied when random enchanting is selected."
                                + "\nLibrary levels are calculated as the total sum of all levels of that Enchantment in books in the Library, divided by that Enchantment's max level.",
                        RestartType.NONE, 32, 0.4, 256);


                public static final DoubleValue LIBRARY_LEVELS_PER_EXTRA_MAX_LEVEL = TABLE.config("library_levels_per_extra_max_level",
                        "Library Levels per Level Limit Increase",
                        "The amount of Library Levels for a given Enchantment that must be in the Library for that Enchantment to be allowed to be one level higher."
                                + "\nLibrary levels are calculated as the total sum of all levels of that Enchantment in books in the Library, divided by that Enchantment's max level.",
                        RestartType.NONE, 2, 0.1, 32);


                public static final DoubleValue LIBRARY_LEVELS_PER_EXTRA_ENCHANTMENT = TABLE.config("library_levels_per_extra_enchantment",
                        "Library Levels per Enchantment Limit Increase",
                        "The amount of Library Levels that must be in the Library that are compatible with the currently-enchanting item to allow one more Enchantment to be added to it."
                                + "\nLibrary levels are calculated as the total sum of all levels of that Enchantment in books in the Library, divided by that Enchantment's max level."
                                + "\nFor this value, all Library Levels for all enchantments compatible with the item are added together.",
                        RestartType.NONE, 8, 0.1, 32);

                public static final DoubleValue TREASURE_MULT = TABLE.config("treasure_mult", "Treasure Library Levels Multiplier",
                        "The multiplier Treasure Enchantments have on their Library Levels. This is only applied when calculating Library Levels for Library Slots"
                                + "\nLibrary levels are calculated as the total sum of all levels of that Enchantment in books in the Library, divided by that Enchantment's max level.",
                        RestartType.NONE, 2D, -6, 6);

                public static final DoubleValue CURSE_MULT = TABLE.config("curse_mult", "Curse Library Levels Multiplier",
                        "The multiplier Curse Enchantments have on their Library Levels. This is only applied when calculating Library Levels for Library Slots"
                                + "\nLibrary levels are calculated as the total sum of all levels of that Enchantment in books in the Library, divided by that Enchantment's max level.",
                        RestartType.NONE, -1D, -6, 6);

                public static final IntValue MAX_ENCHANTMENTS = TABLE.config("max_enchantments",
                        "Maximum Enchantments",
                        "The maximum amount of Enchantments an Enchanting Table can apply.",
                        RestartType.NONE, 3, 1, 20);

                public static final DoubleValue DISCOUNT_PERCENTAGE_PER_EXTRA_LIBRARY_LEVELS = TABLE.config("discount_percentage_per_extra_library_levels",
                        "Efficiency per Surplus Enchantment Power",
                        "The amount of Enchanting Efficiency that will be given per unit of Library Levels above the maximum."
                                + "\nEfficiency acts as a discount on Essence costs, an Efficiency of 1 is a 100% discount"
                                + "\nLibrary levels are calculated as the total sum of all levels of that Enchantment in books in the Library, divided by that Enchantment's max level.",
                        RestartType.NONE, 0.00085, 0.0000000001, 1);


                public static final DoubleValue MAX_DISCOUNT = TABLE.config("max_discount",
                        "Maximum Efficiency",
                        "The maximum amount of Enchanting Efficiency obtained by having Library Levels above the maximum.\nEfficiency acts as a discount on Essence costs.\nAn Efficiency of 1 is a 100% discount",
                        RestartType.NONE, 0.85, 0.01, 1);


                public static void init() {
                }

            }


        }

        public static class Anvil {
            private static final ConfigCategory ANVIL =
                    new ConfigCategory(CRAFTING, "anvil", "Anvil",
                            "Configure the changes to the Anvil.");


            public static final IntValue HAMMERBLEND_RADIUS = ANVIL.config("hammerblend_radius",
                    "Hammerblend Scan Radius",
                    "The radius, in blocks, that an Anvil will scan around itself for Hammerblend blocks."
                            + "\nAn excessive radius can negatively impact performance.",
                    RestartType.NONE, 12, 1, 64);

            public static final DoubleValue ANVIL_COST_TO_HAMMERBLEND = ANVIL.config("anvil_cost_to_hammerblend",
                    "Hammerblend Multiplier",
                    "The conversion rate between vanilla 'Anvil Cost' for enchantments and Hammerblend item counts, "
                            + "used by the Anvil",
                    RestartType.NONE, 2.25, 0.1, 6);

            public static final DoubleValue MAX_LEVEL_ANVIL_COST_MULTIPLIER = ANVIL.config("max_level_anvil_cost_multiplier",
                    "Maximum Level Cost Multiplier",
                    "The multiplier applied to the Hammerblend Cost of an Enchantment when it is at its maximum level",
                    RestartType.NONE, 2.5, 0.1, 16);

            public static final DoubleValue HONING_PER_OPERATION = ANVIL.config("honing_per_operation",
                    "Enchantability Increase per Operation",
                    """
                            The percentage increase of enchantability that is additively applied to items when they're made via the Anvil.\
                            
                            A value of 1 means enchantability will increase by 100%.\
                            
                            Setting this value to 0 disables enchantability increase entirely""",
                    RestartType.NONE, 0.05, 0, 8);


            public static final DoubleValue MAX_HONING = ANVIL.config("max_honing",
                    "Maximum Enchantability Increase",
                    """
                            The maximum percentage increase of enchantability allowed to be on an item.\
                            
                            A value of 1 means the maximum enchantability increase is 100%.\
                            
                            Setting this value to 0 disables enchantability increase entirely""",
                    RestartType.NONE, 1D, 0, 8);


            public static final DoubleValue HONING_MULT = ANVIL.config("honing_mult",
                    "Enchantability Increase Cost Multiplier",
                    """
                            How much each operation's Hammerblend cost scales with the enchantability increase of the item.\
                            
                            The cost is multiplied by 1 + (enchantability increase * this value).\
                            
                            A value of 0 means operation costs only depend on the enchantments involved.\
                            
                            Only has an effect if enchantability increase is enabled.""",
                    RestartType.NONE, 0.25D, 0D, 25D);

            public static final DoubleValue FUSE_MULT = ANVIL.config("fuse_mult",
                    "Fuse Cost Multiplier",
                    "The multiplier applied to the Hammerblend value of the enchantments on the consumed item when fusing.",
                    RestartType.NONE, 2.0, 0, 25);

            public static final DoubleValue PERFECTING_MULT = ANVIL.config("perfecting_mult",
                    "Perfecting Cost Multiplier",
                    "The multiplier applied to the Hammerblend cost of Perfecting operations."
                            + "\nPerfecting allows bringing enchantments to levels above their usual maximum.",
                    RestartType.NONE, 4.25, 0, 25);

            public static final DoubleValue TRANSFER_MULT = ANVIL.config("transfer_mult",
                    "Transfer Cost Multiplier",
                    "The multiplier applied to the Hammerblend value of the enchantments gained by the target when Transferring.",
                    RestartType.NONE,
                    1.5, 0, 25);


            public static final IntValue MAX_PERFECTED_ENCHANTS = ANVIL.config("max_perfected_enchants",
                    "Maximum Perfected Enchantments per Item",
                    "The maximum amount of Perfected (level > max) Enchantments allowed on an item."
                            + "\nSetting this value to 0 disables Perfecting entirely",
                    RestartType.NONE, 1, 0, 10);

            public static final IntValue MAX_PERFECTED_LEVEL = ANVIL.config("max_perfected_level",
                    "Maximum Perfected Levels",
                    "The maximum amount of levels above maximum an Enchantment can have."
                            + "\nSetting this value to 0 disables Perfecting entirely",
                    RestartType.NONE, 1, 0, 10);


            public static final BooleanValue ALLOW_TRANSFER = ANVIL.config("allow_transfer",
                    "Allow Enchantment Transferring",
                    "Allow compatible enchantments to be transferred between items of different types, destroying the donator item in the process.",
                    RestartType.NONE, true);

            public static final IntValue COST_FOR_BREAKING = ANVIL.config("cost_for_breaking",
                    "Average Breaking Cost",
                    "The amount of Hammerblend that must be consumed on average before the Anvil completely breaks.",
                    RestartType.NONE, 320, 1, 8192);

            public static final DoubleValue DURABILITY_PERCENTAGE_PER_REPAIR_ITEM = ANVIL.config("durability_percentage_per_repair_item",
                    "Durability Repaired per Item",
                    "The percentage of durability restored by a single repair material in the Anvil.\nA value of one indicates a 100% repair",
                    RestartType.NONE, 0.25, 0.01, 1);


            public static final DoubleValue HAMMERBLEND_REPAIR_EFFICIENCY = ANVIL.config("hammerblend_repair_efficiency", "Hammerblend Repair Efficiency",
                    "The fraction of durability that Hammerblend restores compared to an item's own repair material."
                            + "\nA value of 1 makes them equal.",
                    RestartType.NONE, 0.75, 0.01, 10);

            public static final DoubleValue FUSE_DIVISOR = ANVIL.config("fuse_divisor", "Fuse Divisor",
                    "What the sum of the maximum durability and enchantability increase of two items is divided by when fusing them."
                            + "\nA value of 1 fully adds them together, and a value of 2 averages them.",
                    RestartType.NONE, 1.8, 1, 10);

            public static void init() {
            }

        }

        public static class BlastFurnace {
            private static final ConfigCategory BLAST_FURNACE =
                    new ConfigCategory(CRAFTING, "blast_furnace", "Blast Furnace",
                            "Configure the new and improved Blast Furnace");

            public static final IntValue MIN_CHAMBER_VOLUME = BLAST_FURNACE.config("min_chamber_volume", "Minimum Chamber Volume",
                    "The minimum volume of the chamber of a Blast Furnace, measured in blocks.",
                    RestartType.NONE, 48, 1, 127);

            public static final IntValue MAX_CHAMBER_VOLUME = BLAST_FURNACE.config("max_chamber_volume", "Maximum Chamber Volume",
                    "The maximum volume of the chamber of a Blast Furnace, measured in blocks.",
                    RestartType.NONE, 8192, 128, 32768);

            public static final IntValue VOLUME_PER_EXTRA_CONCURRENT_STACK = BLAST_FURNACE.config("volume_per_extra_concurrent_stack",
                    "Chamber Volume per Concurrent Stack",
                    "The amount of volume, in blocks, needed for a Blast Furnace to smelt one more item simultaneously.",
                    RestartType.NONE, 16, 1, 32768);

            public static final DoubleValue MAX_SMELTING_SPEED_INCREASE = BLAST_FURNACE.config("max_smelting_speed_increase",
                    "Maximum Smelting Speed Increase",
                    "The maximum amount of increase that the furnace's smelting speed can be given.\nA value of 1 indicates that the furnace can be 100% faster at most, and so on.",
                    RestartType.NONE, 3, 0.001, 128);

            public static final DoubleValue MAX_FUEL_EFFICIENCY_INCREASE = BLAST_FURNACE.config("max_fuel_efficiency_increase",
                    "Maximum Fuel Efficiency Increase",
                    "The maximum amount of increase that the furnace's fuel efficiency can be given."
                            + "\nA value of 1 indicates that the furnace can be 100% more efficient at most (meaning it uses half the amount of fuel), and so on.",
                    RestartType.NONE, 4, 0.001, 128);

            public static final DoubleValue SUPERHEAT_SPEED = BLAST_FURNACE.config("superheat_speed", "Superheated Smelting Speed",
                    "The multiplier applied to the smelting speed of a superheated Blast Furnace."
                            + "\nHigher values also make the superheating fuel run out faster.",
                    RestartType.NONE, 3D, 1, 64);

            public static final IntValue SUPERHEAT_MIN_VOLUME = BLAST_FURNACE.config("superheat_min_volume", "Minimum Superheating Volume",
                    "The minimum volume of the chamber that a Blast Furnace needs to be superheated, measured in blocks.",
                    RestartType.NONE, 512, 1, 32768);

            public static final DoubleValue STARTUP_SECONDS = BLAST_FURNACE.config("startup_seconds", "Startup Time",
                    "How many seconds a Blast Furnace takes to start smelting after being ignited.",
                    RestartType.NONE, 8, 0.05, 600);

            public static final DoubleValue CHAMBER_DAMAGE = BLAST_FURNACE.config("chamber_damage", "Chamber Damage",
                    "The damage, in half-hearts, that anything inside the chamber of an active Blast Furnace periodically takes.",
                    RestartType.NONE, 3D, 0, 1000);

            public static void init() {
            }

        }


    }

    public static class World {
        private static final ConfigCategory WORLD =
                new ConfigCategory("world", "World Rules",
                        "Configure the changes to the rules of the game and to the world itself.");

        public static final BooleanValue REMOVE_EXPERIENCE = WORLD.config("remove_experience", "Remove Experience",
                "Remove experience orbs, points and levels from the game, leaving Mystic Essence as the only enchanting resource."
                        + "\nIf this is turned off while the Hunger Rework is enabled, the experience bar will still display food regeneration, and only the level number will be visible.",
                RestartType.NONE, true);

        public static final BooleanValue BAN_FIREWORK_BOOSTING = WORLD.config("ban_firework_boosting", "Ban Firework Boosting",
                "Prevent Firework Rockets from being used to gain speed while gliding.",
                RestartType.NONE, true);

        public static final BooleanValue NETHER_ROOF_DAMAGE = WORLD.config("nether_roof_damage", "Nether Roof Damage",
                "Damage and ignite anything that stands above the Nether's bedrock ceiling.",
                RestartType.NONE, true);

        public static final BooleanValue CRYING_OBSIDIAN_PORTALS = WORLD.config("crying_obsidian_portals", "Crying Obsidian Portals",
                "Make Nether Portals require a frame of Crying Obsidian instead of Obsidian."
                        + "\nWARNING: Existing portals will break when their frame is next updated if this value is changed.",
                RestartType.NONE, true);

        public static final BooleanValue HIDE_DEBUG_INFO = WORLD.config("hide_debug_info", "Hide Debug Info",
                "Hide coordinates and other details from the F3 screen for players that aren't in Creative or Spectator Mode."
                        + "\nIf this is turned off, the 'reduced_debug_info' game rule decides what is shown.",
                RestartType.WORLD, true);

        public static final BooleanValue STICKY_CHAINS = WORLD.config("sticky_chains", "Sticky Chains",
                "Make Chains pull and push the blocks they're attached to when moved by a Piston.",
                RestartType.NONE, true);

        public static final BooleanValue FIREFLIES = WORLD.config("fireflies", "Fireflies",
                "Make Fireflies appear naturally at night.",
                RestartType.NONE, true);

        public static final BooleanValue GEYSER_UPDRAFTS = WORLD.config("geyser_updrafts", "Geyser Updrafts",
                "Make erupting Geysers push gliding players and creatures far upwards."
                        + "\nThe deeper the water above the Potent Sulfur, the higher and stronger the updraft.",
                RestartType.NONE, true);

        public static final BooleanValue REAL_MAP_COLORS = WORLD.config("real_map_colors", "Real Map Colors",
                "Make Maps show the actual colors of blocks, including those from resource packs, instead of a limited palette."
                        + "\nAreas that were mapped before this was enabled need to be explored again.",
                RestartType.WORLD, true);

        public static final BooleanValue COPPER_GRATE_PASS_THROUGH = WORLD.config("copper_grate_pass_through", "Items Pass Through Copper Grates",
                "Allow items, Breezes, Wind Charges and very small creatures to pass through Copper Grates.",
                RestartType.NONE, true);

        public static final DoubleValue RAIN_FILL_BOTTLE_CHANCE = WORLD.config("rain_fill_bottle_chance", "Rain Bottle Filling Chance",
                "The chance that a held Glass Bottle has of being filled by rain every 15 seconds."
                        + "\nA value of 1 is a 100% chance, and setting this value to 0 disables it entirely.",
                RestartType.NONE, 0.5, 0, 1);

        public static final DoubleValue RAIN_FILL_BUCKET_CHANCE = WORLD.config("rain_fill_bucket_chance", "Rain Bucket Filling Chance",
                "The chance that a held Bucket has of being filled by rain every 15 seconds."
                        + "\nA value of 1 is a 100% chance, and setting this value to 0 disables it entirely.",
                RestartType.NONE, 0.166667, 0, 1);

        public static final IntValue SOUL_POWDER_MOUNDING = WORLD.config("soul_powder_mounding", "Soul Powder Mounding",
                "How many layers higher than its surroundings Soul Powder can pile up before it spreads sideways."
                        + "\nHigher values make steeper piles.",
                RestartType.NONE, 2, 2, 27);

        public static void init() {
            Beds.init();
            Campfires.init();
            Hauntings.init();
            Vegetation.init();
        }

        public static class Beds {
            private static final ConfigCategory BEDS =
                    new ConfigCategory(WORLD, "beds", "Beds",
                            "Configure the conditions that need to be met to sleep in a Bed.");

            public static final BooleanValue NO_COMBAT = BEDS.config("no_combat", "Forbid Sleeping in Combat",
                    "Prevent players from sleeping if they've recently been in combat.",
                    RestartType.NONE, true);

            public static final BooleanValue REQUIRE_HEALTH = BEDS.config("require_health", "Require Health",
                    "Prevent players from sleeping if they have less than half of their health.",
                    RestartType.NONE, true);

            public static final BooleanValue REQUIRE_ROOF = BEDS.config("require_roof", "Require Roof",
                    "Prevent players from sleeping if the sky is visible from the Bed.",
                    RestartType.NONE, true);

            public static final BooleanValue REQUIRE_LIGHT = BEDS.config("require_light", "Require Light",
                    "Prevent players from sleeping if the area around the Bed is too dark.",
                    RestartType.NONE, true);

            public static final IntValue MIN_LIGHT = BEDS.config("min_light", "Minimum Light Level",
                    "The minimum block light level needed to sleep."
                            + "\nOnly has an effect if Require Light is enabled.",
                    RestartType.NONE, 10, 1, 15);

            public static void init() {
            }
        }

        public static class Campfires {
            private static final ConfigCategory CAMPFIRES =
                    new ConfigCategory(WORLD, "campfires", "Campfires",
                            "Configure the new abilities of Campfires.");

            public static final BooleanValue RESPAWN = CAMPFIRES.config("respawn", "Respawn at Campfires",
                    "Allow players to set their spawn point by interacting with a lit Campfire in the Overworld.",
                    RestartType.NONE, true);

            public static final BooleanValue HEALING = CAMPFIRES.config("healing", "Campfire Healing",
                    "Make lit Campfires slowly heal nearby players, Villagers and tamed animals when there are no enemies around.",
                    RestartType.NONE, true);

            public static final BooleanValue SHORTEN_EFFECTS = CAMPFIRES.config("shorten_effects", "Campfires Shorten Negative Effects",
                    "Make the negative Effects of nearby players, Villagers and tamed animals wear off faster around lit Campfires"
                            + " when there are no enemies around.",
                    RestartType.NONE, true);

            public static final DoubleValue RECOVERY_SPEED = CAMPFIRES.config("recovery_speed", "Campfire Recovery Speed",
                    "A multiplier on how quickly Campfires heal and shorten negative Effects."
                            + "\nA value of 1 heals half a heart every 10 seconds and makes negative Effects wear off 50% faster.",
                    RestartType.NONE, 1, 0.1, 10);

            public static final BooleanValue SCARE_ENEMIES = CAMPFIRES.config("scare_enemies", "Campfires Scare Enemies",
                    "Make enemies flee from lit Campfires. Bosses are not affected.",
                    RestartType.NONE, true);

            public static final BooleanValue UPDRAFTS = CAMPFIRES.config("updrafts", "Campfire Updrafts",
                    "Make lit Campfires push gliding players and creatures upwards.",
                    RestartType.NONE, true);

            public static void init() {
            }
        }

        public static class Hauntings {
            private static final ConfigCategory HAUNTINGS =
                    new ConfigCategory(WORLD, "hauntings", "Painting Hauntings",
                            "Configure the strange events that happen around certain paintings.");

            public static final BooleanValue ENABLED = HAUNTINGS.config("enabled", "Painting Hauntings",
                    "Allow strange events to happen around certain paintings.",
                    RestartType.NONE, true);

            public static final BooleanValue CHANGE_BLOCKS = HAUNTINGS.config("change_blocks", "Hauntings Change Blocks",
                    "Allow the strange events around certain paintings to change nearby blocks."
                            + "\nThe 'mob_griefing' game rule must also be enabled.",
                    RestartType.NONE, true);

            public static void init() {
            }
        }

        public static class Vegetation {
            private static final ConfigCategory VEGETATION =
                    new ConfigCategory(WORLD, "vegetation", "Dynamic Vegetation",
                            "Configure how vegetation grows and spreads on its own.");

            public static final DoubleValue SPEED = VEGETATION.config("speed", "Vegetation Speed Multiplier",
                    "A multiplier on the speed at which vegetation grows and spreads. This does not affect dropped saplings."
                            + "\nSetting this value to 1 makes it grow at its usual speed, and setting it to 0 stops it entirely.",
                    RestartType.NONE, 1D, 0, 10);

            public static final BooleanValue PLANTS = VEGETATION.config("plants", "Plant Growth",
                    "Make grass, flowers and other plants grow on Grass Blocks and Podzol.",
                    RestartType.NONE, true);

            public static final BooleanValue PODZOL = VEGETATION.config("podzol", "Podzol Spread",
                    "Turn Grass Blocks in the deep shade of trees into Podzol.",
                    RestartType.NONE, true);

            public static final BooleanValue MUSHROOMS = VEGETATION.config("mushrooms", "Mushroom Growth",
                    "Make mushrooms sometimes grow in the deep shade of trees.",
                    RestartType.NONE, true);

            public static final BooleanValue SAPLINGS = VEGETATION.config("saplings", "Forest Spread",
                    "Make natural leaves at the edges of forests plant saplings.",
                    RestartType.NONE, true);

            public static final BooleanValue DROPPED_SAPLINGS = VEGETATION.config("dropped_saplings", "Dropped Sapling Planting",
                    "Make dropped saplings plant themselves.",
                    RestartType.NONE, true);

            public static final BooleanValue LEAF_LITTER = VEGETATION.config("leaf_litter", "Leaf Litter",
                    "Make natural leaves drop Leaf Litter or Pink Petals."
                            + "\nSpruce Leaves never drop any.",
                    RestartType.NONE, true);

            public static final BooleanValue SHELF_FUNGI = VEGETATION.config("shelf_fungi", "Shelf Fungus Growth",
                    "Make Shelf Fungi grow on the stems of huge fungi in the Nether.",
                    RestartType.NONE, true);

            public static final BooleanValue PALE_MOSS = VEGETATION.config("pale_moss", "Pale Moss Spread",
                    "Make Pale Moss Blocks slowly spread in patches in Pale Gardens.",
                    RestartType.NONE, true);

            public static final BooleanValue OVERGROWN_STONE = VEGETATION.config("overgrown_stone", "Overgrown Stone",
                    "Make Cobblestone and Stone Bricks slowly grow moss and vines in humid biomes.",
                    RestartType.NONE, true);

            public static final BooleanValue NYLIUM = VEGETATION.config("nylium", "Nylium Growth",
                    "Make Nylium spread over Netherrack and grow plants in Crimson and Warped Forests.",
                    RestartType.NONE, true);

            public static final BooleanValue RAIN_GROWTH = VEGETATION.config("rain_growth", "Faster Growth in Rain",
                    "Make vegetation grow and spread twice as fast while it is raining.",
                    RestartType.NONE, true);

            public static void init() {
            }
        }
    }

    public static class Mobs {
        private static final ConfigCategory MOBS =
                new ConfigCategory("mobs", "Mobs",
                        "Configure the changes to mobs and how they spawn.");

        public static final BooleanValue RANDOM_SIZES = MOBS.config("random_sizes", "Random Mob Sizes",
                "Make mobs spawn with slightly different sizes."
                        + "\nMobs that have already spawned keep their size.",
                RestartType.NONE, true);

        public static final DoubleValue SIZE_VARIATION = MOBS.config("size_variation", "Mob Size Variation",
                "How much the sizes of newly spawned mobs differ from normal."
                        + "\nAt 0.05, most mobs are between 0.9 and 1.1 times their normal size.",
                RestartType.NONE, 0.05, 0, 1);

        public static final DoubleValue MIN_SIZE = MOBS.config("min_size", "Smallest Mob Size",
                "The smallest random size a mob can spawn with, compared to its normal size.",
                RestartType.NONE, 0.7, 0.1, 1);

        public static final DoubleValue MAX_SIZE = MOBS.config("max_size", "Largest Mob Size",
                "The largest random size a mob can spawn with, compared to its normal size."
                        + "\nLeader Zombies are another 25% larger.",
                RestartType.NONE, 1.4, 1, 5);

        public static final BooleanValue CREEPER_CHAIN_EXPLOSIONS = MOBS.config("creeper_chain_explosions", "Creeper Chain Explosions",
                "Make Creepers ignite when hit by an explosion instead of being damaged.",
                RestartType.NONE, true);

        public static final BooleanValue BLOCK_VANILLA_PHANTOMS = MOBS.config("block_vanilla_phantoms", "Block Insomnia Phantoms",
                "Prevent Phantoms from spawning around players that haven't slept.",
                RestartType.NONE, true);

        public static final DoubleValue MAX_PET_DAMAGE = MOBS.config("max_pet_damage", "Maximum Damage to Own Pets",
                "The maximum damage, in half-hearts, that players can deal to their own pets with a single hit."
                        + "\nSetting this value to 0 makes pets immune to their owner.",
                RestartType.NONE, 0.25, 0, 1024);

        public static void init() {
            Spawning.init();
            DynamicDifficulty.init();
        }

        public static class Spawning {
            private static final ConfigCategory SPAWNING =
                    new ConfigCategory(MOBS, "spawning", "Mob Spawning",
                            "Choose which mobs can replace or accompany other mobs when they naturally spawn.");

            public static final BooleanValue RAISERS = SPAWNING.config("raisers", "Raisers",
                    "Make some Creepers spawn as Raisers instead.",
                    RestartType.NONE, true);

            public static final BooleanValue BLAZES = SPAWNING.config("blazes", "Blazes",
                    "Make some Zombified Piglins spawn as Blazes that drop no loot instead.",
                    RestartType.NONE, true);

            public static final BooleanValue CAVE_SPIDERS = SPAWNING.config("cave_spiders", "Cave Spiders",
                    "Make some Spiders spawn as Cave Spiders underground instead, more often the deeper they are.",
                    RestartType.NONE, true);

            public static final BooleanValue BREEZES = SPAWNING.config("breezes", "Breezes",
                    "Make some mobs spawn as Breezes high up in the Overworld instead, more often the higher they are.",
                    RestartType.NONE, true);

            public static final BooleanValue KILLER_RABBITS = SPAWNING.config("killer_rabbits", "Killer Rabbits",
                    "Make a Rabbit spawn as a Killer Rabbit once in a long while.",
                    RestartType.NONE, true);

            public static final BooleanValue PHANTOMS = SPAWNING.config("phantoms", "Overworld Phantoms",
                    "Make groups of Phantoms accompany some undead mobs that spawn under the open night sky.",
                    RestartType.NONE, true);

            public static final BooleanValue ENDERMITES = SPAWNING.config("endermites", "Endermites",
                    "Make Endermites accompany some mobs that spawn naturally.",
                    RestartType.NONE, true);

            public static final BooleanValue ENDERMITE_SPLITTING = SPAWNING.config("endermite_splitting", "Endermite Splitting",
                    "Make Endermites split into smaller copies when they are killed.",
                    RestartType.NONE, true);

            public static final BooleanValue CLIMBING_FROSTBITES = SPAWNING.config("climbing_frostbites", "Climber Frostbites",
                    "Make some Frostbites spawn with a Climbing Pick in each hand.\nTurning this off makes Climbing Picks unobtainable",
                    RestartType.NONE, true);

            public static void init() {
            }
        }

        public static class DynamicDifficulty {
            private static final ConfigCategory DYNAMIC_DIFFICULTY =
                    new ConfigCategory(MOBS, "dynamic_difficulty", "Dynamic Difficulty",
                            "Configure how the difficulty changes throughout the world, and how smart it makes enemies.");

            public static final BooleanValue ENABLED = DYNAMIC_DIFFICULTY.config("enabled", "Dynamic Difficulty",
                    "Make the local difficulty increase with depth in the Overworld and vary by region in the Nether and the End,"
                            + " and allow enemies to spawn with smart behaviours."
                            + "\nIf this is turned off, none of the other settings in this section have an effect.",
                    RestartType.NONE, true);

            public static final DoubleValue DEPTH_MULTIPLIER = DYNAMIC_DIFFICULTY.config("depth_multiplier", "Maximum Difficulty Multiplier",
                    "The multiplier applied to the local difficulty at the bottom of the Overworld, and in the most dangerous regions of the Nether and the End."
                            + "\nSetting this value to 1 makes the difficulty independent of location.",
                    RestartType.NONE, 3D, 1, 10);

            public static final DoubleValue START_DIFFICULTY = DYNAMIC_DIFFICULTY.config("start_difficulty", "Smart Enemy Starting Difficulty",
                    "The local difficulty above which enemies can spawn with a smart behaviour.",
                    RestartType.NONE, 1D, 0, 100);

            public static final DoubleValue FULL_DIFFICULTY = DYNAMIC_DIFFICULTY.config("full_difficulty", "Smart Enemy Full Difficulty",
                    "The local difficulty at which the chance for enemies to spawn with a smart behaviour stops increasing.",
                    RestartType.NONE, 7D, 0, 100);

            public static final DoubleValue MAX_CHANCE = DYNAMIC_DIFFICULTY.config("max_chance", "Maximum Smart Enemy Chance",
                    "The chance that an enemy has of spawning with a smart behaviour at the Smart Enemy Full Difficulty.\nA value of 1 is a 100% chance.",
                    RestartType.NONE, 0.9, 0, 1);

            public static final DoubleValue CHANCE_MULTIPLIER = DYNAMIC_DIFFICULTY.config("chance_multiplier", "Smart Enemy Chance Multiplier",
                    "A multiplier on the chance that enemies have of spawning with a smart behaviour.\nSetting this value to 0 disables smart behaviours entirely.",
                    RestartType.NONE, 1D, 0, 10);

            public static final DoubleValue SMARTNESS_START_DIFFICULTY = DYNAMIC_DIFFICULTY.config("smartness_start_difficulty", "Smartness Starting Difficulty",
                    "The local difficulty above which smart behaviours can be better than the lowest smartness.",
                    RestartType.NONE, 2D, 0, 100);

            public static final DoubleValue SMARTNESS_FULL_DIFFICULTY = DYNAMIC_DIFFICULTY.config("smartness_full_difficulty", "Smartness Full Difficulty",
                    "The local difficulty from which smart behaviours can reach the highest smartness.",
                    RestartType.NONE, 8D, 0, 100);

            public static final IntValue MAX_SMARTNESS = DYNAMIC_DIFFICULTY.config("max_smartness", "Maximum Smartness",
                    "The highest smartness that a smart behaviour can have.",
                    RestartType.NONE, 3, 1, 3);

            public static void init() {
                SmartBehaviours.init();
            }

            public static class SmartBehaviours {
                private static final ConfigCategory SMART_BEHAVIOURS =
                        new ConfigCategory(DYNAMIC_DIFFICULTY, "smart_behaviours", "Smart Behaviours",
                                "Choose which smart behaviours enemies can have.");

                public static final BooleanValue FLANK = SMART_BEHAVIOURS.config("flank", "Flanking",
                        "Allow enemies to walk around their target to attack from the side or from behind.",
                        RestartType.NONE, true);

                public static final BooleanValue AMBUSH = SMART_BEHAVIOURS.config("ambush", "Ambushing",
                        "Allow enemies to hide and wait for the right moment to attack.",
                        RestartType.NONE, true);

                public static final BooleanValue DODGE = SMART_BEHAVIOURS.config("dodge", "Dodging",
                        "Allow enemies to avoid projectiles.",
                        RestartType.NONE, true);

                public static final BooleanValue KEEP_DISTANCE = SMART_BEHAVIOURS.config("keep_distance", "Keeping Distance",
                        "Allow enemies to back off when their target gets close, if they are ranged.",
                        RestartType.NONE, true);

                public static final BooleanValue LEAD_SHOTS = SMART_BEHAVIOURS.config("lead_shots", "Leading Shots",
                        "Allow enemies to aim at where their target is going, if they are ranged.",
                        RestartType.NONE, true);

                public static final BooleanValue TRACK = SMART_BEHAVIOURS.config("track", "Tracking",
                        "Allow enemies to search for a target they lost sight of.",
                        RestartType.NONE, true);

                public static final BooleanValue RETREAT = SMART_BEHAVIOURS.config("retreat", "Retreating",
                        "Allow enemies to run away when they are badly hurt, and then come back.",
                        RestartType.NONE, true);

                public static final BooleanValue TAKE_SHELTER = SMART_BEHAVIOURS.config("take_shelter", "Taking Shelter",
                        "Allow enemies to hide from targets they cannot reach.",
                        RestartType.NONE, true);

                public static final BooleanValue SHIELD_SENSE = SMART_BEHAVIOURS.config("shield_sense", "Shield Sense",
                        "Allow enemies to avoid attacking a raised shield.",
                        RestartType.NONE, true);

                public static final BooleanValue CUT_OFF = SMART_BEHAVIOURS.config("cut_off", "Cutting Off",
                        "Allow enemies to get in the way of a target that runs away.",
                        RestartType.NONE, true);

                public static final BooleanValue HIT_AND_RUN = SMART_BEHAVIOURS.config("hit_and_run", "Hit and Run",
                        "Allow enemies to step back after hitting their target.",
                        RestartType.NONE, true);

                public static final BooleanValue OPPORTUNIST = SMART_BEHAVIOURS.config("opportunist", "Opportunism",
                        "Allow enemies to wait for their target to be vulnerable.",
                        RestartType.NONE, true);

                public static final BooleanValue CLEAR_SHOT = SMART_BEHAVIOURS.config("clear_shot", "Clear Shots",
                        "Allow enemies to move when something is in the way of their shots, if they are ranged.",
                        RestartType.NONE, true);

                public static final BooleanValue HAZARD_SENSE = SMART_BEHAVIOURS.config("hazard_sense", "Hazard Sense",
                        "Allow enemies to pay attention to lava, fire and drops when they fight.",
                        RestartType.NONE, true);

                public static final BooleanValue PATIENT_SHOT = SMART_BEHAVIOURS.config("patient_shot", "Patient Shots",
                        "Allow enemies to wait for a raised shield to be lowered before they shoot, if they are ranged.",
                        RestartType.NONE, true);

                public static final BooleanValue SPREAD_OUT = SMART_BEHAVIOURS.config("spread_out", "Spreading Out",
                        "Allow enemies to keep away from each other when they approach their target.",
                        RestartType.NONE, true);

                public static void init() {
                }
            }
        }
    }

    public static class Machines {
        private static final ConfigCategory MACHINES =
                new ConfigCategory("machines", "Functional Blocks",
                        "Configure the range, speed and capacity of the mod's functional blocks.");

        public static final BooleanValue SMART_DISPENSERS = MACHINES.config("smart_dispensers", "Smart Dispensers",
                "Dispensers place blocks and use items that they would otherwise just drop.",
                RestartType.NONE, true);

        public static final IntValue TRANQUIL_GLASS_RANGE = MACHINES.config("tranquil_glass_range", "Tranquil Glass Range",
                "The distance, in blocks, within which Tranquil Glass lit by a Beacon prevents enemies from spawning.",
                RestartType.NONE, 80, 1, 256);

        public static final IntValue RUNESTONE_RANGE = MACHINES.config("runestone_range", "Runestone Range",
                "The maximum distance, in blocks, between two linked Runestones.",
                RestartType.NONE, 32, 1, 256);

        public static final IntValue RECORDING_JUKEBOX_RANGE = MACHINES.config("recording_jukebox_range", "Recording Jukebox Range",
                "The distance, in blocks, within which a Recording Jukebox can hear Note Blocks."
                        + "\nThe area is kept loaded while recording, so an excessive range can negatively impact performance.",
                RestartType.NONE, 64, 1, 128);

        public static final DoubleValue SHATTERPLATE_SPEED = MACHINES.config("shatterplate_speed", "Shatterplate Speed",
                "A multiplier on the speed at which Shatterplates crush blocks.",
                RestartType.NONE, 1, 0.05, 20);

        public static final DoubleValue END_RESCUER_HEALTH = MACHINES.config("end_rescuer_health", "End Rescuer Health",
                "The fraction of their maximum health that players are left with after being saved by an End Rescuer."
                        + "\nA value of 1 fully heals them.",
                RestartType.NONE, 0.2, 0.01, 1);

        public static void init() {
            Luminary.init();
        }

        public static class Luminary {
            private static final ConfigCategory LUMINARY =
                    new ConfigCategory(MACHINES, "luminary", "Luminary",
                            "Configure the Luminary.\nIts ranges grow with the amount of Allays inside it.");

            public static final IntValue MAX_ALLAYS = LUMINARY.config("max_allays", "Maximum Allays",
                    "The maximum amount of Allays a Luminary can hold.",
                    RestartType.NONE, 16, 1, 64);

            public static final IntValue PLAYER_RANGE = LUMINARY.config("player_range", "Delivery Range",
                    "The distance, in blocks, within which a full Luminary can deliver items to its owner.",
                    RestartType.NONE, 256, 1, 1024);

            public static final IntValue INVENTORY_RANGE = LUMINARY.config("inventory_range", "Inventory Range",
                    "The distance, in blocks, within which a full Luminary can take items from containers."
                            + "\nAn excessive range can negatively impact performance.",
                    RestartType.NONE, 32, 1, 64);

            public static void init() {
            }
        }
    }

}
