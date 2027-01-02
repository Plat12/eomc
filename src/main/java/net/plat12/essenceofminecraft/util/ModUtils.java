package net.plat12.essenceofminecraft.util;

import com.mojang.authlib.GameProfile;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.longs.LongCollection;
import it.unimi.dsi.fastutil.longs.LongIterator;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.core.*;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.CommonColors;
import net.minecraft.util.Mth;
import net.minecraft.util.Prediction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.animal.cow.MushroomCow;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuConstructor;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.*;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.entity.SignTextSlot;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.PotentSulfurState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.end.EnderDragonFight;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.world.level.redstone.Redstone;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.DataMapHooks;
import net.neoforged.neoforge.common.FarmlandWaterManager;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.extensions.IHolderExtension;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.common.world.ClimateSettingsBuilder;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.block.ModPoiTypes;
import net.plat12.essenceofminecraft.block.blocks.PathBlock;
import net.plat12.essenceofminecraft.block.blocks.functional.TranquilglassBlock;
import net.plat12.essenceofminecraft.data.attachment.attachments.FoodRegenHandler;
import net.plat12.essenceofminecraft.data.attachment.attachments.Owner;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.data.component.components.itemstack.SerializableItemStack;
import net.plat12.essenceofminecraft.data.gen.advancement.ModAdvancements;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.data.gen.datamap.ModDataMaps;
import net.plat12.essenceofminecraft.data.gen.tag.ModTags;
import net.plat12.essenceofminecraft.enchantment.component.ModEnchantmentEffectComponents;
import net.plat12.essenceofminecraft.entity.goal.FleeCampfireGoal;
import net.plat12.essenceofminecraft.mixin.block.entity.PotentSulfurBlockEntityInvoker;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.payload.servertoclient.ParticlePacket;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import java.util.stream.Collectors;
import java.util.stream.Gatherer;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import static net.minecraft.world.level.BlockGetter.traverseBlocks;
import static net.minecraft.world.phys.AABB.encapsulatingFullBlocks;
import static net.plat12.essenceofminecraft.EssenceOfMinecraft.LOGGER;
import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;
import static net.plat12.essenceofminecraft.crafting.ModRecipes.CUSTOM_BLASTING_SUPPLIER;
import static net.plat12.essenceofminecraft.crafting.ModRecipes.SUPERHEATED_BLASTING_SUPPLIER;
import static net.plat12.essenceofminecraft.data.component.ModDataComponents.getTooltipHandlers;


public class ModUtils {

    public static final UUID FAKE_PLAYER_UUID = new UUID(7451037802321897319L, 7451037802321897319L);
    public static final Set<ResourceKey<Biome>> FIREFLY_LIGHT_OVERRIDE_BIOMES = Set.of(
            Biomes.LUSH_CAVES, Biomes.DEEP_DARK, Biomes.CRIMSON_FOREST,
            Biomes.WARPED_FOREST, Biomes.SOUL_SAND_VALLEY, Biomes.END_HIGHLANDS
    );

    public static final Set<ResourceKey<BlockSoundSet>> WOOD_SOUND_SETS = Set.of(BlockSoundSets.WOOD, BlockSoundSets.BAMBOO_WOOD,
            BlockSoundSets.CHERRY_WOOD, BlockSoundSets.NETHER_WOOD, BlockSoundSets.HANGING_SIGN, BlockSoundSets.MANGROVE_ROOTS,
            BlockSoundSets.CHERRY_WOOD_HANGING_SIGN, BlockSoundSets.BAMBOO_WOOD_HANGING_SIGN, BlockSoundSets.NETHER_WOOD_HANGING_SIGN,
            BlockSoundSets.CHISELED_BOOKSHELF);
    public static final FontDescription ALT_FONT = new FontDescription.Resource(Identifier.withDefaultNamespace("alt"));
    public static final List<RecipeType<? extends AbstractCookingRecipe>> SMELTING_RECIPES =
            List.of(SUPERHEATED_BLASTING_SUPPLIER.get(), CUSTOM_BLASTING_SUPPLIER.get(),
                    RecipeType.SMELTING, RecipeType.BLASTING, RecipeType.SMOKING, RecipeType.CAMPFIRE_COOKING);

    public static final
    Map<RecipeType<? extends AbstractCookingRecipe>, RecipeManager.CachedCheck<SingleRecipeInput, ? extends AbstractCookingRecipe>>
            SMELTING_MANAGERS = SMELTING_RECIPES.stream()
            .collect(Collectors.toMap(
                    Function.identity(),
                    RecipeManager::createCheck
            ));

    public static final Codec<AABB> BOUNDING_BOX_CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.DOUBLE.fieldOf("minX").forGetter(aabb -> aabb.minX),
                    Codec.DOUBLE.fieldOf("minY").forGetter(aabb -> aabb.minY),
                    Codec.DOUBLE.fieldOf("minZ").forGetter(aabb -> aabb.minZ),
                    Codec.DOUBLE.fieldOf("maxX").forGetter(aabb -> aabb.maxX),
                    Codec.DOUBLE.fieldOf("maxY").forGetter(aabb -> aabb.maxY),
                    Codec.DOUBLE.fieldOf("maxZ").forGetter(aabb -> aabb.maxZ)
            ).apply(instance, AABB::new)
    );

    public static final float PATH_SPEED = 1.15F;
    public static final float PLAYER_WALKING_SPEED = 4.317f;
    public static final float PLAYER_RUNNING_SPEED = 5.612f;
    public static final float PLAYER_WALKING_SPEED_BPT = PLAYER_WALKING_SPEED / 20;
    public static final float PLAYER_RUNNING_SPEED_BPT = PLAYER_RUNNING_SPEED / 20;
    public static final double PLAYER_VOLUME = 0.648D;

    public static final int WANDERBERRIES_BASE_HUNGER = 2;
    public static final float WANDERBERRIES_BASE_SATURATION = 0.4f;


    public static final int DEFAULT_RANDOM_TICK_SPEED = 3;
    public static final double RANDOM_TICK_INTERVAL_TICKS = 4096D / DEFAULT_RANDOM_TICK_SPEED;
    public static final double RANDOM_TICK_INTERVAL_SECONDS = RANDOM_TICK_INTERVAL_TICKS / 20D;

    public static final int TOOLTIP_LINE_CHARACTER_LIMIT = 32;
    public static final ResourceKey<DamageType> EXTREME_HEAT =
            ResourceKey.create(Registries.DAMAGE_TYPE, modIdentifier("extreme_heat"));
    public static final double SALT_FOOD_MULTIPLIER = 1.15D;
    public static final double SALT_CONSUME_SPEED_MULTIPLIER = 0.75D;


    public static final double CAMPFIRE_RADIUS = 10;
    public static final Set<EntitySpawnReason> INITIAL_SPAWN_REASONS = Set.of(
            EntitySpawnReason.NATURAL,
            EntitySpawnReason.CHUNK_GENERATION,
            EntitySpawnReason.SPAWNER,
            EntitySpawnReason.STRUCTURE,
            EntitySpawnReason.MOB_SUMMONED,
            EntitySpawnReason.JOCKEY,
            EntitySpawnReason.EVENT,
            EntitySpawnReason.REINFORCEMENT,
            EntitySpawnReason.TRIGGERED,
            EntitySpawnReason.SPAWN_ITEM_USE,
            EntitySpawnReason.COMMAND,
            EntitySpawnReason.DISPENSER,
            EntitySpawnReason.PATROL,
            EntitySpawnReason.TRIAL_SPAWNER,
            EntitySpawnReason.BREEDING);
    public static final ResourceKey<DamageType> ELECTRICITY =
            ResourceKey.create(Registries.DAMAGE_TYPE, modIdentifier("electricity"));
    public static final String[] ROMAN_THOUSANDS = new String[]{"", "M", "MM", "MMM"};
    public static final String[] ROMAN_HUNDREDS = new String[]{"", "C", "CC", "CCC", "CD", "D", "DC", "DCC", "DCCC", "CM"};
    public static final String[] ROMAN_TENS = new String[]{"", "X", "XX", "XXX", "XL", "L", "LX", "LXX", "LXXX", "XC"};
    public static final String[] ROMAN_ONES = new String[]{"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX"};
    public static final int EXPLORER_COMPASS_MIN_DISTANCE = 500;
    public static final int EXPLORER_COMPASS_MAX_DISTANCE = 50_000;
    public static final Identifier LEADER_ZOMBIE_ID = Identifier.withDefaultNamespace("leader_zombie_bonus");
    public static final int CAVE_SPIDER_MIN_DEPTH = 15;
    public static final int BREEZE_CHANCE_CAP_Y = 256;
    public static final Comparator<CreativeModeTab> CREATIVE_MODE_TAB_COMPARATOR = tabComparator();
    public static final Map<Item, List<Pair<CreativeModeTab, Integer>>> TABS_BY_ITEM = precomputeTabs();
    public static final Comparator<ItemStack> ITEMSTACK_COMPARATOR = itemSorter();
    public static final int DEFAULT_FIREWORK_COLOR = 0xFFd62a2a;
    public static final int HAPPY_GHAST_TRAVEL_DISTANCE = 32;
    public static final int HAPPY_GHAST_TRAVEL_DISTANCE_SQR = HAPPY_GHAST_TRAVEL_DISTANCE * HAPPY_GHAST_TRAVEL_DISTANCE;
    public static final int HAPPY_GHAST_CRUISING_HEIGHT = 16;
    public static final Set<Holder<MapDecorationType>> PLAYER_MAP_DECORATIONS = Set.of(MapDecorationTypes.PLAYER, MapDecorationTypes.PLAYER_OFF_MAP,
            MapDecorationTypes.PLAYER_OFF_LIMITS, MapDecorationTypes.FRAME);
    public static final java.nio.file.Path DEFAULT_DIRECTORY = FMLPaths.GAMEDIR.get().resolve("panorama");
    public static final java.nio.file.Path ACTUAL_DIRECTORY = DEFAULT_DIRECTORY.resolve("screenshots");


    private static final Map<Direction, List<BlockPos>> GRASS_EATING_OFFSETS =
            Arrays.stream(Direction.Plane.HORIZONTAL.stream().toArray(Direction[]::new))
                    .collect(Collectors.toMap(dir -> dir, dir -> {
                        BlockPos front = BlockPos.ZERO.relative(dir);
                        return BlockPos.betweenClosedStream(
                                        new BlockPos(-1, 0, -1), new BlockPos(1, 1, 1))
                                .map(BlockPos::immutable)
                                .sorted(Comparator.<BlockPos>comparingInt(Vec3i::getY)
                                        .thenComparing(p -> p.distManhattan(front)))
                                .toList();
                    }));
    private static final int MAX_TELEPORT_ATTEMPTS = 10;
    private static final int TELEPORT_HORIZONTAL_RANGE = 3;
    private static final int TELEPORT_VERTICAL_RANGE = 1;
    private static final int MIN_HORIZONTAL_DISPLACEMENT = 2;
    // lurk constants, move these eventually
    private static final double MAX_CHARGE = 100;
    private static final int MIN_SHOT_TIME = 3 * 20;
    private static final int MAX_SHOT_TIME = 10 * 20;
    private static final int SHOT_DECAY_TIME = 4 * 20;
    private static final double MAX_SPEED = 7.127 / 20;
    private static final double DISTANCE_WEIGHT = 0.6;
    private static final double MAX_RATE = MAX_CHARGE / MIN_SHOT_TIME;
    private static final double RATE_GAP = (MAX_SHOT_TIME - MIN_SHOT_TIME) * MAX_CHARGE;
    private static final int RATE_PRODUCT = MAX_SHOT_TIME * MIN_SHOT_TIME;
    private static final double DISTANCE_MULT = (DISTANCE_WEIGHT * RATE_GAP) / (RATE_PRODUCT);
    private static final double SPEED_WEIGHT = 1 - DISTANCE_WEIGHT;
    private static final double SPEED_MULT = (SPEED_WEIGHT * RATE_GAP) / (RATE_PRODUCT * MAX_SPEED);
    private static final double DECAY_RATE = -MAX_CHARGE / SHOT_DECAY_TIME;

    private static double getChargeRate(double followRange, double distanceSqr, double speed, boolean visible) {
        if (!visible) {
            return DECAY_RATE;
        }
        return MAX_RATE - DISTANCE_MULT * distanceSqr * 1 / (followRange * followRange) - SPEED_MULT * speed;
    }

    public static int getFireworkTintColor(ItemStack fireworkStack, int index) {
        Fireworks firework = fireworkStack.get(DataComponents.FIREWORKS);
        if (firework == null) return DEFAULT_FIREWORK_COLOR;

        List<FireworkExplosion> explosions = firework.explosions();
        if (explosions.isEmpty()) return DEFAULT_FIREWORK_COLOR;
        int maxColors = index + 1;
        List<Integer> mainColors = new ArrayList<>(maxColors);
        int fadeColor = 0;
        boolean isBottom = index == 2;
        for (FireworkExplosion explosion : explosions) {
            if (mainColors.size() < maxColors) {
                mainColors.addAll(explosion.colors());
            }
            if (isBottom && fadeColor == 0) {
                IntList fadeColors = explosion.fadeColors();
                if (!fadeColors.isEmpty()) {
                    fadeColor = fadeColors.getFirst();
                }
            }
            if (mainColors.size() >= maxColors && (!isBottom || fadeColor != 0)) break;
        }

        if (isBottom && fadeColor != 0) {
            return fadeColor;
        }
        return switch (mainColors.size()) {
            case 0 -> DEFAULT_FIREWORK_COLOR;
            case 1 -> mainColors.getFirst();
            case 2 -> index == 0 ? mainColors.getFirst() : mainColors.get(1);
            default -> mainColors.get(index);
        };

    }

    public static boolean isInNorthernHemisphere(BlockPos pos) {
        return pos.getZ() <= 0;
    }

    public static boolean isInSouthernHemisphere(BlockPos pos) {
        return !isInNorthernHemisphere(pos);
    }

    public static int intInRange(Random random, int min, int max) {
        return random.nextInt(max - min + 1) + min;
    }

    public static int getEnchantmentLevel(ItemStack stack, Level level, ResourceKey<Enchantment> enchantment) {
        if (stack == null) return 0;
        return level.registryAccess().lookup(Registries.ENCHANTMENT)
                .flatMap(r -> r.get(enchantment))
                .map(stack::getEnchantmentLevel).orElse(0);
    }

    public static double getGravityMultiplier(Level level) {
        return Objects.requireNonNullElse(level.dimensionTypeRegistration().getData(ModDataMaps.GRAVITY_MULTIPLIERS), 1.0D);
    }

    public static float getTemperatureAt(Level level, BlockPos pos) {
        return getBiomeTemperature(level.getBiome(pos).key(), level);
    }

    public static float getDownfallAt(Level level, BlockPos pos) {
        return getBiomeDownfall(level.getBiome(pos).key(), level);
    }

    public static float getBiomeTemperature(ResourceKey<Biome> biomeKey, Level level) {
        return getBiomeClimateSettings(biomeKey, level).getTemperature();

    }

    public static float getBiomeDownfall(ResourceKey<Biome> biomeKey, Level level) {
        return getBiomeClimateSettings(biomeKey, level).getDownfall();
    }

    public static ClimateSettingsBuilder getBiomeClimateSettings(ResourceKey<Biome> biomeKey, Level level) {
        return ClimateSettingsBuilder.copyOf(level.registryAccess().lookupOrThrow(Registries.BIOME)
                .getValueOrThrow(biomeKey).getModifiedClimateSettings());
    }

    public static boolean isBiomeAtPosSimilarTo(Level level, BlockPos pos, ResourceKey<Biome> targetBiome, double threshold) {
        return areBiomesSimilar(level, level.getBiome(pos).key(), targetBiome, threshold);

    }

    public static boolean areBiomesSimilar(Level level, ResourceKey<Biome> biomeToCompare, ResourceKey<Biome> targetBiome, double threshold) {
        // https://www.desmos.com/calculator/jyppuwkkfg biome points graph
        float targetTemperature = (getBiomeTemperature(targetBiome, level) + 1) / 3f;
        float targetDownfall = getBiomeDownfall(targetBiome, level);

        float biomeTemperature = (getBiomeTemperature(biomeToCompare, level) + 1) / 3f;
        float biomeDownfall = getBiomeDownfall(biomeToCompare, level);

        double t = biomeTemperature - targetTemperature;
        double d = biomeDownfall - targetDownfall;
        double coeffSqr = t * t + d * d;
        double threshSqr = threshold * threshold;

        return coeffSqr < threshSqr;
    }

    public static boolean isFireflyLiked(Level level, BlockPos pos) {
        return isFireflyLiked(level, level.getBiome(pos).key());
    }

    public static boolean isFireflyLiked(Level level, ResourceKey<Biome> biome) {
        return areBiomesSimilar(level, biome, Biomes.MANGROVE_SWAMP, 0.15);
    }

    public static boolean isBlockInRange(Level level, BlockPos pos, Block targetBlock, int range) {
        return getBlockInRange(level, pos, targetBlock, range) != null;
    }

    public static @Nullable BlockPos getBlockInRange(Level level, BlockPos pos, Block targetBlock, int range) {
        return streamBlocks(level, pos, range, s -> s.is(targetBlock))
                .min(Comparator.comparingInt(p -> p.distChessboard(pos)))
                .orElse(null);
    }

    public static float floatInRange(float min, float max, long seed) {
        if (min >= max) {
            throw new IllegalArgumentException("min must be less than max");
        }
        return min + (max - min) * new Random(seed).nextFloat();
    }

    public static float floatInRange(float min, float max, RandomSource random) {
        if (min >= max) {
            throw new IllegalArgumentException("min must be less than max");
        }
        return min + (max - min) * random.nextFloat();
    }

    public static int intInRange(int min, int max, RandomSource random) {
        return random.nextIntBetweenInclusive(Math.min(min, max), Math.max(min, max));
    }

    public static int secondsToTicks(double seconds) {
        return intRound(seconds * 20);
    }

    public static double doubleInRange(double min, double max, RandomSource random) {
        if (min >= max) {
            throw new IllegalArgumentException("min must be less than max");
        }
        return min + (max - min) * random.nextDouble();
    }

    public static double doubleInRing(double min, double max, RandomSource random) {
        if (min <= 0 || min >= max) {
            throw new IllegalArgumentException("require 0 < min < max");
        }
        double value = doubleInRange(min, max, random);
        return random.nextBoolean() ? value : -value;
    }

    public static double doubleWithVariance(double base, double variance, RandomSource random) {
        return base + base * variance * (2.0 * random.nextDouble() - 1.0);
    }

    public static boolean isHurt(LivingEntity entity) {
        return entity.hurtTime > 0;
    }

    public static EquipmentSlot toSlot(InteractionHand hand) {
        return hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
    }

    public static int toInt(boolean b) {
        return b ? 1 : 0;
    }

    public static boolean isJeb(LivingEntity entity) {
        return isName(entity, "jeb_");
    }

    public static boolean isName(LivingEntity entity, String... names) {
        if (entity == null) return false;
        Component entityName = entity.getCustomName();
        if (entityName != null) {
            return Arrays.stream(names).anyMatch(name -> entityName.getString().equals(name));
        }
        return false;
    }

    public static boolean isWet(Level level, BlockPos pos) {
        if (level.getFluidState(pos).is(FluidTags.WATER)) {
            return true;
        }
        if (level.getFluidState(pos).is(FluidTags.LAVA)) {
            return false;
        }
        for (Direction direction : Direction.values()) {
            if (level.getFluidState(pos.relative(direction)).is(FluidTags.WATER)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isDinnerbone(LivingEntity entity) {
        String entityName = entity.getType().getDescription().getString();
        String reversedName = new StringBuilder(entityName).reverse().toString();
        return isName(entity, "Dinnerbone", "Grumm", reversedName);
    }

    public static Map<Block, Block> getFlagstonesWithSources() {
        List<PathBlock> flagstones = getBlockTagContents(ModTags.Blocks.FLAGSTONES).stream()
                .map(block -> (PathBlock) block)
                .toList();
        return flagstones.stream()
                .collect(Collectors.toMap(
                        PathBlock::getResultBlock,
                        flagstone -> flagstone
                ));
    }

    public static List<Block> getBlockTagContents(TagKey<Block> tag) {
        return StreamSupport.stream(BuiltInRegistries.BLOCK.getTagOrEmpty(tag).spliterator(), false).
                map(Holder::value).toList();
    }

    public static List<Block> getBlockTagContentsFromItemTag(TagKey<Item> tag) {
        return getItemTagContents(tag)
                .stream()
                .filter(item -> item instanceof BlockItem)
                .map(item -> ((BlockItem) item).getBlock())
                .collect(Collectors.toList());
    }

    public static List<Item> getItemTagContents(TagKey<Item> tag) {
        return StreamSupport.stream(BuiltInRegistries.ITEM.getTagOrEmpty(tag).spliterator(), false)
                .map(Holder::value).toList();
    }

    public static List<ItemStack> getArmorHumanoid(LivingEntity entity) {
        return Arrays.stream(new EquipmentSlot[]{
                        EquipmentSlot.HEAD,
                        EquipmentSlot.CHEST,
                        EquipmentSlot.LEGS,
                        EquipmentSlot.FEET
                })
                .map(entity::getItemBySlot)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    public static ItemStack getArmorCreature(LivingEntity entity) {
        return entity.getItemBySlot(EquipmentSlot.BODY);
    }

    public static void updateNeighborsBehindOutputs(Level level, BlockPos pos, Block block, Direction... outputs) {
        for (Direction output : outputs) {
            level.updateNeighborsAt(pos.relative(output), block, ExperimentalRedstoneUtils.initialOrientation(level, output, Direction.UP));
        }
    }

    public static void processCube(BlockPos pos, int radius, Consumer<BlockPos> action) {
        final int baseX = pos.getX();
        final int baseY = pos.getY();
        final int baseZ = pos.getZ();
        final int minX = baseX - radius;
        final int maxX = baseX + radius;
        final int minY = baseY - radius;
        final int maxY = baseY + radius;
        final int minZ = baseZ - radius;
        final int maxZ = baseZ + radius;
        final BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();

        for (int x = minX; x <= maxX; x++) {
            mutablePos.setX(x);
            for (int y = minY; y <= maxY; y++) {
                mutablePos.setY(y);
                for (int z = minZ; z <= maxZ; z++) {
                    action.accept(mutablePos.setZ(z).immutable());
                }
            }
        }
    }

    private static Stream<BoundingBox> streamSectionsContaining(Level level, BlockPos center, int radius, Predicate<BlockState> predicate) {
        BlockPos min = center.offset(-radius, -radius, -radius).atY(Math.max(center.getY() - radius, level.getMinY()));
        BlockPos max = center.offset(radius, radius, radius).atY(Math.min(center.getY() + radius, level.getMaxY()));
        if (min.getY() > max.getY()) return Stream.empty();

        SectionPos minSection = SectionPos.of(min);
        SectionPos maxSection = SectionPos.of(max);
        return SectionPos.betweenClosedStream(minSection.x(), minSection.y(), minSection.z(),
                        maxSection.x(), maxSection.y(), maxSection.z())
                .filter(s -> {
                    ChunkAccess chunk = level.getChunk(s.x(), s.z());
                    return chunk.getSection(chunk.getSectionIndexFromSectionY(s.y())).maybeHas(predicate);
                })
                .map(s -> BoundingBox.fromCorners(
                        BlockPos.max(min, s.origin()), BlockPos.min(max, s.origin().offset(15, 15, 15))));
    }

    public static Stream<BlockPos> streamBlocks(Level level, BlockPos center, int radius, Predicate<BlockState> predicate) {
        return streamSectionsContaining(level, center, radius, predicate)
                .flatMap(BlockPos::betweenClosedStream)
                .filter(p -> predicate.test(level.getBlockState(p)))
                .map(BlockPos::immutable);
    }

    public static double getClosestBlock(Level level, BlockPos pos, int radius, Predicate<BlockState> test) {
        ToDoubleFunction<BoundingBox> distanceToSectionSqr = b -> pos.distToLowCornerSqr(
                Math.clamp(pos.getX(), b.minX(), b.maxX()),
                Math.clamp(pos.getY(), b.minY(), b.maxY()),
                Math.clamp(pos.getZ(), b.minZ(), b.maxZ()));
        List<BoundingBox> sections = streamSectionsContaining(level, pos, radius, test)
                .sorted(Comparator.comparingDouble(distanceToSectionSqr))
                .toList();

        double closestSqr = Double.MAX_VALUE;
        for (BoundingBox section : sections) {
            if (distanceToSectionSqr.applyAsDouble(section) >= closestSqr) break;
            for (BlockPos checkPos : BlockPos.betweenClosed(section.minX(), section.minY(), section.minZ(),
                    section.maxX(), section.maxY(), section.maxZ())) {
                double distanceSqr = checkPos.distSqr(pos);
                if (distanceSqr < closestSqr && test.test(level.getBlockState(checkPos))) {
                    closestSqr = distanceSqr;
                }
            }
        }
        return closestSqr == Double.MAX_VALUE ? -1 : Math.sqrt(closestSqr);
    }

    public static BooleanProperty getDirectionProperty(Direction dir) {
        return switch (dir) {
            case UP -> BlockStateProperties.UP;
            case DOWN -> BlockStateProperties.DOWN;
            case NORTH -> BlockStateProperties.NORTH;
            case SOUTH -> BlockStateProperties.SOUTH;
            case EAST -> BlockStateProperties.EAST;
            case WEST -> BlockStateProperties.WEST;
        };
    }

    public static long calculatePigeonTravelTime(BlockPos startPos, BlockPos targetPos, int startingDayTime) {
        final double PIGEON_SPEED_BLOCKS_PER_TICK = 1.0;
        final int DAYLIGHT_TRAVEL_START = 0;
        final int DAYLIGHT_TRAVEL_END = 12000;
        final int TICKS_PER_DAY = 24000;
        final int FEEDING_DURATION_TICKS = 600;
        final int MORNING_FEEDING_TIME = 300;
        final int EVENING_FEEDING_TIME = 11400;
        final int REST_DURATION_TICKS = 100;
        final int REST_INTERVAL_TICKS = 12000;

        double distance = Math.sqrt(
                Math.pow(targetPos.getX() - startPos.getX(), 2) +
                        Math.pow(targetPos.getY() - startPos.getY(), 2) +
                        Math.pow(targetPos.getZ() - startPos.getZ(), 2)
        );

        long baseFlightTicks = (long) Math.ceil(distance / PIGEON_SPEED_BLOCKS_PER_TICK);

        long totalTravelTime = 0;
        int currentDayTime = startingDayTime;
        long remainingFlightTicks = baseFlightTicks;
        boolean hasFedMorning = false;
        boolean hasFedEvening = false;

        while (remainingFlightTicks > 0) {
            if (currentDayTime >= DAYLIGHT_TRAVEL_END || currentDayTime < DAYLIGHT_TRAVEL_START) {
                int ticksUntilMorning = (DAYLIGHT_TRAVEL_START - currentDayTime + TICKS_PER_DAY) % TICKS_PER_DAY;
                totalTravelTime += ticksUntilMorning;
                currentDayTime = DAYLIGHT_TRAVEL_START;
                hasFedMorning = false;
                hasFedEvening = false;
                continue;
            }

            if (!hasFedMorning && currentDayTime >= MORNING_FEEDING_TIME) {
                totalTravelTime += FEEDING_DURATION_TICKS;
                currentDayTime = (currentDayTime + FEEDING_DURATION_TICKS) % TICKS_PER_DAY;
                hasFedMorning = true;
                continue;
            }

            if (!hasFedEvening && currentDayTime >= EVENING_FEEDING_TIME) {
                totalTravelTime += FEEDING_DURATION_TICKS;
                currentDayTime = (currentDayTime + FEEDING_DURATION_TICKS) % TICKS_PER_DAY;
                hasFedEvening = true;
                continue;
            }

            int maxFlyable = (int) Math.min(remainingFlightTicks, REST_INTERVAL_TICKS);
            int ticksUntilSunset = DAYLIGHT_TRAVEL_END - currentDayTime;
            maxFlyable = Math.min(maxFlyable, ticksUntilSunset);

            if (!hasFedMorning) {
                int ticksUntilFeed = MORNING_FEEDING_TIME - currentDayTime;
                maxFlyable = Math.min(maxFlyable, ticksUntilFeed);
            }

            if (!hasFedEvening) {
                int ticksUntilFeed = EVENING_FEEDING_TIME - currentDayTime;
                maxFlyable = Math.min(maxFlyable, ticksUntilFeed);
            }

            totalTravelTime += maxFlyable;
            currentDayTime += maxFlyable;
            remainingFlightTicks -= maxFlyable;

            if (remainingFlightTicks > 0 && maxFlyable == REST_INTERVAL_TICKS) {
                totalTravelTime += REST_DURATION_TICKS;
                currentDayTime += REST_DURATION_TICKS;
            }
        }

        return totalTravelTime;
    }

    public static void testPidgeon() {
        Random random = new Random();
        int testCount = 10000;
        long totalTravelTicks = 0;
        double totalDistance = 0;

        LOGGER.info("Random Test Cases for Pigeon Travel Time:");
        LOGGER.info("----------------------------------------");
        LOGGER.info("Format: StartPos -> TargetPos | StartTime | TravelTime (ticks) | Time (readable)");
        LOGGER.info("----------------------------------------");

        for (int i = 0; i < testCount; i++) {
            BlockPos startPos = new BlockPos(
                    random.nextInt(2000) - 1000,
                    random.nextInt(128) + 64,
                    random.nextInt(2000) - 1000
            );

            int distance = intInRange(random, 1000, 1000000);
            double angle = random.nextDouble() * Math.TAU;
            BlockPos targetPos = new BlockPos(
                    startPos.getX() + (int) (Math.cos(angle) * distance),
                    startPos.getY() + random.nextInt(100) - 50,
                    startPos.getZ() + (int) (Math.sin(angle) * distance)
            );

            int startTime = random.nextInt(24000);

            long travelTime = calculatePigeonTravelTime(startPos, targetPos, startTime);

            double actualDistance = Math.sqrt(
                    Math.pow(targetPos.getX() - startPos.getX(), 2) +
                            Math.pow(targetPos.getY() - startPos.getY(), 2) +
                            Math.pow(targetPos.getZ() - startPos.getZ(), 2)
            );

            totalTravelTicks += travelTime;
            totalDistance += actualDistance;

            LOGGER.info("Test {}: [{},{},{}] -> [{},{},{}] | Time: {} | Distance: {} | Travel: {} ticks ({})",
                    i + 1,
                    startPos.getX(), startPos.getY(), startPos.getZ(),
                    targetPos.getX(), targetPos.getY(), targetPos.getZ(),
                    startTime,
                    String.format("%.1f", actualDistance),
                    travelTime,
                    formatTime(travelTime)
            );
        }

        long averageTravelTicks = totalTravelTicks / testCount;

        double averageMinutes = totalTravelTicks / 1200.0;
        double averageBlocksPerMinute = totalDistance / averageMinutes;

        LOGGER.info("----------------------------------------");
        LOGGER.info("Average Travel Time: {} ticks ({})", averageTravelTicks, formatTime(averageTravelTicks));
        LOGGER.info("Average Distance: {} blocks", String.format("%.1f", totalDistance / testCount));
        LOGGER.info("Average Speed: {} blocks/minute", String.format("%.2f", averageBlocksPerMinute));
    }

    public static String formatTime(long ticks) {
        long seconds = ticks / 20;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;

        return String.format("%dd %02dh %02dm %02ds",
                days, hours % 24, minutes % 60, seconds % 60);
    }

    public static boolean isMoving(Entity entity, double threshold) {
        return entity.position().distanceToSqr(((IOldPositionHandler) entity).eomc$getOldPos()) > threshold * threshold;
    }

    public static double euclideanDistance(Vec3i vec1, Vec3i vec2) {
        return Vec3.atLowerCornerOf(vec1).distanceTo(Vec3.atLowerCornerOf(vec2));
    }

    public static List<BlockPos> getAdjacentsWithDiagonals(BlockPos pos) {
        List<BlockPos> adjacents = new ArrayList<>();

        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -1; z <= 1; z++) {
                    if (x == 0 && y == 0 && z == 0) {
                        continue;
                    }

                    adjacents.add(new BlockPos(pos.getX() + x, pos.getY() + y, pos.getZ() + z));
                }
            }
        }
        return adjacents;
    }

    public static Direction getRandomHorizontalDirection(RandomSource random) {
        Direction[] directions = {Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST};
        return directions[random.nextInt(directions.length)];
    }

    public static boolean isFluidGeneric(FluidState state, Fluid fluid) {
        return fluid instanceof FlowingFluid flowingFluid ?
                state.is(fluid) || state.is(flowingFluid) : state.is(fluid);
    }

    public static int getTotalLight(Level level, BlockPos pos) {
        return level.getRawBrightness(pos, 0);
    }

    public static long getDistanceFromSpawnPoint(ServerPlayer player) {
        Level level = player.level();
        return (long) getCrossDimensionalDistance(level,
                Optional.ofNullable(player.getRespawnConfig()).map(c -> c.respawnData().globalPos())
                        .orElseGet(() -> level.getRespawnData().globalPos()),
                GlobalPos.of(level.dimension(), player.blockPosition()));
    }

    public static double getCrossDimensionalDistance(Level level, GlobalPos from, GlobalPos to) {
        BlockPos fromPos = from.pos();
        BlockPos toPos = to.pos();
        double deltaY = fromPos.getY() - toPos.getY();

        ResourceKey<Level> fromDimension = from.dimension();
        ResourceKey<Level> toDimension = to.dimension();

        if (fromDimension.equals(toDimension)) {
            return Math.sqrt(fromPos.distSqr(toPos));
        }

        RegistryAccess registryAccess = level.registryAccess();
        double fromMultiplier = getScalingFactor(registryAccess, fromDimension);
        double toMultiplier = getScalingFactor(registryAccess, toDimension);

        double deltaX = fromPos.getX() * fromMultiplier - toPos.getX() * toMultiplier;
        double deltaZ = fromPos.getZ() * fromMultiplier - toPos.getZ() * toMultiplier;

        return Math.sqrt(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ);
    }

    public static double getScalingFactor(RegistryAccess access, ResourceKey<Level> dim) {
        return access.lookup(Registries.LEVEL_STEM)
                .flatMap(r -> r.getOptional(Registries.levelToLevelStem(dim)))
                .map(stem -> stem.type().value().coordinateScale()).orElse(1.0D);

    }

    public static MutableComponent getDimensionName(ResourceKey<Level> dimension) {
        String key = dimension.identifier().toLanguageKey("dimension");
        return Component.translatableWithFallback(key, dimension.identifier().toString());
    }

    public static String romanNumeral(int number) {
        if (number <= 0) {
            return "";
        }
        if (number > 3999) {
            return String.valueOf(number);
        }
        return ROMAN_THOUSANDS[number / 1000] +
                ROMAN_HUNDREDS[(number % 1000) / 100] +
                ROMAN_TENS[(number % 100) / 10] +
                ROMAN_ONES[number % 10];
    }

    public static void processRandomTicks(ServerLevel level, LevelChunk chunk, int randomTickSpeed) {
        final RandomSource random = level.getRandom();
        final ChunkPos chunkPos = chunk.getPos();
        final int minBlockX = chunkPos.getMinBlockX();
        final int minBlockZ = chunkPos.getMinBlockZ();
        final int chunkHeight = level.getHeight();

        final int blocksToTick = (chunkHeight / 16) * randomTickSpeed;

        BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();

        for (int i = 0; i < blocksToTick; i++) {
            int x = minBlockX + (random.nextInt() & 15);
            int z = minBlockZ + (random.nextInt() & 15);
            int y = random.nextInt(chunkHeight);

            mutablePos.set(x, y, z);

            BlockState blockState = chunk.getBlockState(mutablePos);


            if (blockState.isRandomlyTicking()) {
                blockState.randomTick(level, mutablePos, random);
            }
        }
    }

    public static void spawnAntiZombificationParticles(ServerLevel level, BlockPos obsidianPos, Entity target) {
        int color = 0x8308E4;
        int reverseColor = 0x6006AB;
        RandomSource random = level.getRandom();
        int particleCount = random.nextIntBetweenInclusive(32, 64);
        AABB targetBoundingBox = target.getBoundingBox();

        for (int i = 0; i < particleCount; i++) {
            Direction face = Direction.values()[random.nextInt(Direction.values().length)];

            double offsetX = face.getStepX() == 0 ? random.nextDouble() : (face.getStepX() > 0 ? 1.05 : -0.05);
            double offsetY = face.getStepY() == 0 ? random.nextDouble() : (face.getStepY() > 0 ? 1.05 : -0.05);
            double offsetZ = face.getStepZ() == 0 ? random.nextDouble() : (face.getStepZ() > 0 ? 1.05 : -0.05);

            double sourceX = obsidianPos.getX() + offsetX;
            double sourceY = obsidianPos.getY() + offsetY;
            double sourceZ = obsidianPos.getZ() + offsetZ;

            double targetX =
                    targetBoundingBox.minX + random.nextDouble() * (targetBoundingBox.maxX - targetBoundingBox.minX);
            double targetY =
                    targetBoundingBox.minY + random.nextDouble() * (targetBoundingBox.maxY - targetBoundingBox.minY);
            double targetZ =
                    targetBoundingBox.minZ + random.nextDouble() * (targetBoundingBox.maxZ - targetBoundingBox.minZ);

            Vec3 obsidianPos3d = new Vec3(sourceX, sourceY, sourceZ);
            Vec3 entityPos = new Vec3(targetX, targetY, targetZ);

            double distance = Math.sqrt(
                    Math.pow(targetX - sourceX, 2) +
                            Math.pow(targetY - sourceY, 2) +
                            Math.pow(targetZ - sourceZ, 2)
            );

            int travelTime = (int) Math.ceil((1 + floatInRange(-0.25f, 0.25f, random)) * (distance / 0.2));

            TrailParticleOption particleToEntity = new TrailParticleOption(entityPos, color, travelTime);
            TrailParticleOption particleToObsidian = new TrailParticleOption(obsidianPos3d, reverseColor, travelTime);

            level.sendParticles(particleToEntity,
                    sourceX,
                    sourceY,
                    sourceZ,
                    1, 0, 0, 0, 0);

            level.sendParticles(particleToObsidian,
                    targetX,
                    targetY,
                    targetZ,
                    1, 0, 0, 0, 0);
        }
    }

    public static <T> Stream<T> getAll(Level level, ResourceKey<Registry<T>> registry) {
        return level.registryAccess().lookup(registry)
                .map(Registry::stream).orElse(Stream.<T>builder().build());
    }

    public static <T> Holder<T> toHolder(T object, ResourceKey<Registry<T>> objectRegistry, Level level) {
        return level.registryAccess()
                .lookup(objectRegistry)
                .flatMap(registry -> registry.getResourceKey(object)
                        .flatMap(registry::get))
                .map(IHolderExtension::getDelegate)
                .orElse(Holder.direct(object));
    }

    public static FakePlayer getFakePlayer(ServerLevel level, String id) {
        return FakePlayerFactory.get(level, new GameProfile(FAKE_PLAYER_UUID, id));
    }

    public static int getItemHunger(ItemStack stack) {
        FoodProperties properties = stack.get(DataComponents.FOOD);
        return properties != null ? properties.nutrition() : 0;
    }

    public static int getItemHunger(Item item) {
        return getItemHunger(new ItemStack(item));
    }

    public static float getItemSaturation(ItemStack stack) {
        FoodProperties properties = stack.get(DataComponents.FOOD);
        return properties != null ? properties.saturation() : 0;
    }

    public static float getItemSaturation(Item item) {
        return getItemSaturation(new ItemStack(item));
    }

    public static String getFieldName(Object var, Class<?> clazz) {
        Field[] fields = clazz.getDeclaredFields();
        for (Field f : fields) {
            int mods = f.getModifiers();
            if (Modifier.isStatic(mods) && Modifier.isFinal(mods)) {
                try {
                    f.setAccessible(true);
                    Object value = f.get(null);
                    if (Objects.equals(var, value)) {
                        return f.getName();
                    }
                } catch (IllegalAccessException ignored) {
                }
            }
        }
        return null;
    }

    public static void addTextSmart(Component text, Consumer<Component> tooltip, ChatFormatting... formatting) {
        addTextSmart(text.getString(), formatting).forEach(tooltip);
    }

    public static MutableComponent pluralTranslatable(String key, long count, Object... args) {
        Object[] allArgs = Stream.concat(Stream.of(count), Arrays.stream(args)).toArray();
        return Component.translatable(key + (count == 1 ? ".one" : ".many"), allArgs);
    }

    public static List<Component> addTextSmart(String text, ChatFormatting... formatting) {
        return addTextSmart(text, TOOLTIP_LINE_CHARACTER_LIMIT, formatting);
    }

    public static List<Component> addTextSmart(String text, int maxLength, ChatFormatting... formatting) {
        if (text == null) return List.of();
        List<Component> lines = new ArrayList<>();
        if (text.length() <= maxLength) {
            lines.add(Component.literal(text).withStyle(formatting));
            return lines;
        }
        String[] words = text.split("\\s+");
        StringBuilder currentLine = new StringBuilder();

        for (String word : words) {
            if (currentLine.length() + word.length() + 1 > maxLength) {
                if (!currentLine.isEmpty()) {
                    lines.add(Component.literal(currentLine.toString().trim()).withStyle(formatting));
                    currentLine = new StringBuilder();
                }
                if (word.length() > maxLength) {
                    int startIndex = 0;
                    while (startIndex < word.length()) {
                        int endIndex = Math.min(startIndex + maxLength, word.length());
                        String part = word.substring(startIndex, endIndex);
                        lines.add(Component.literal(part).withStyle(formatting));
                        startIndex = endIndex;
                    }
                } else {
                    currentLine.append(word).append(" ");
                }
            } else {
                currentLine.append(word).append(" ");
            }
        }
        if (!currentLine.isEmpty()) {
            lines.add(Component.literal(currentLine.toString().trim()).withStyle(formatting));
        }
        return lines;
    }

    public static void emptyLine(Consumer<Component> tooltip, int amount) {
        for (int i = 0; i < amount; i++) {
            tooltip.accept(Component.empty());
        }
    }

    public static void emptyLine(Consumer<Component> tooltip) {
        emptyLine(tooltip, 1);
    }

    public static void addParagraphs(Consumer<Component> tooltip, ChatFormatting formatting, String... paragraphs) {
        addParagraphs(formatting, paragraphs).forEach(tooltip);
    }

    public static List<Component> addParagraphs(ChatFormatting formatting, String... paragraphs) {
        if (paragraphs == null || paragraphs.length == 0) {
            return List.of();
        }
        List<Component> lines = new ArrayList<>();
        for (int i = 0; i < paragraphs.length; i++) {
            lines.addAll(addTextSmart(paragraphs[i], formatting));
            if (i < paragraphs.length - 1) {
                lines.add(Component.empty());
            }
        }
        return lines;
    }

    public static String getNamespacedItemName(Item item, boolean dot) {
        String name = BuiltInRegistries.ITEM.getKey(item).toString();
        if (!dot) return name;
        return name.replace(":", ".");
    }

    public static String getNamespaceLessItemName(Item item) {
        String name = getNamespacedItemName(item, false);
        return name.substring(name.indexOf(':') + 1);
    }

    public static String getNamespacedItemName(Item item) {
        return getNamespacedItemName(item, true);
    }

    public static boolean isBeingObserved(Level level, LivingEntity entity, int range, boolean scaleWithDistance) {
        if (entity.hasEffect(MobEffects.INVISIBILITY)) return false;
        Set<LivingEntity> nearbyEntities = new HashSet<>(level.getEntitiesOfClass(LivingEntity.class, entity.getBoundingBox().inflate(range)));
        nearbyEntities.remove(entity);
        if (nearbyEntities.isEmpty()) return false;
        for (LivingEntity nearbyEntity : nearbyEntities) {
            if (isBeingObserved(entity, nearbyEntity, scaleWithDistance)) return true;
        }
        return false;

    }

    public static boolean isBeingObserved(LivingEntity target, LivingEntity observer, boolean scaleWithDistance) {
        if (target.equals(observer)) return false;
        return target.isLookingAtMe(observer,
                0.5F, scaleWithDistance, true,
                target.getEyeY(), target.getY() + 0.5F * target.getScale(), (target.getEyeY() + target.getY()) / 2.0F);
    }

    public static boolean randomTeleport(Level level, LivingEntity entity, double teleportDiameter) {
        if (entity.isPassenger()) {
            entity.stopRiding();
        }

        Vec3 originalPosition = entity.position();
        RandomSource random = entity.getRandom();

        double minY = level.getMinY();
        double maxY = level.getMaxY();

        for (int attempt = 0; attempt < 16; attempt++) {
            double targetX = entity.getX() + (random.nextDouble() - 0.5) * teleportDiameter;
            double targetY = Math.clamp(
                    entity.getY() + (random.nextDouble() - 0.5) * teleportDiameter,
                    minY,
                    maxY
            );
            double targetZ = entity.getZ() + (random.nextDouble() - 0.5) * teleportDiameter;


            if (entity.randomTeleport(targetX, targetY, targetZ, true, BlockTags.CONSUMABLE_DOES_NOT_TELEPORT_TO)) {
                level.gameEvent(GameEvent.TELEPORT, originalPosition, GameEvent.Context.of(entity));

                SoundHelper.sound(SoundEvents.CHORUS_FRUIT_TELEPORT).at(entity.position())
                        .withSource(SoundSource.PLAYERS).withDefaultPitch().serverOnly().play(level);
                entity.resetFallDistance();

                if (entity instanceof Player player) {
                    player.resetCurrentImpulseContext();
                }

                return true;
            }
        }

        return false;
    }

    public static boolean randomTeleport(Level level, LivingEntity entity) {
        return randomTeleport(level, entity, 8);
    }

    public static <T extends Entity> boolean hasEntityOfClassInRange(LivingEntity target, Class<T> entityClass, double range,
                                                                     Predicate<? super T> filter) {
        List<? extends Entity> entities = target.level().getEntitiesOfClass(entityClass, target.getBoundingBox().inflate(range), filter);
        entities.remove(target);
        return !entities.isEmpty();
    }

    public static <T extends Entity> boolean hasEntityOfClassInRange(LivingEntity target, Class<T> entityClass, double range) {
        return hasEntityOfClassInRange(target, entityClass, range, Objects::nonNull);
    }

    public static boolean attemptProjectileAvoidanceTeleport(Entity entity, DamageSource damageSource, Level level) {
        if (!damageSource.is(DamageTypeTags.IS_PROJECTILE) || level.isClientSide() ||
                !entity.isAlive() || entity instanceof Enderman) {
            return false;
        }

        for (int i = 0; i < 64; i++) {
            if (teleportEntity(entity, level)) return true;
        }
        return false;
    }

    private static boolean teleportEntity(Entity entity, Level level) {
        EntityDimensions dims = entity.getDimensions(entity.getPose());
        double sizeMultiplier = Math.max(1.0, (dims.width() + dims.height()) / 2.0);
        double range = 32.0 * sizeMultiplier;

        RandomSource random = entity.getRandom();
        double x = entity.getX() + (random.nextDouble() - 0.5) * range * 2.0;
        double y = entity.getY() + random.nextInt((int) range) - (int) (range / 2);
        double z = entity.getZ() + (random.nextDouble() - 0.5) * range * 2.0;

        return teleportToLocation(entity, level, x, y, z);
    }

    private static boolean teleportToLocation(Entity entity, Level level, double x, double y, double z) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, y, z);
        while (pos.getY() > level.getMinY() && !level.getBlockState(pos).is(BlockTags.BLOCKS_MOTION)) {
            pos.move(Direction.DOWN);
        }

        if (!level.getBlockState(pos).is(BlockTags.BLOCKS_MOTION)) return false;

        double finalY = pos.getY() + 1.0;

        if (!isSpaceClear(entity, level, x, finalY, z)) return false;

        Vec3 oldPos = entity.position();
        entity.teleportTo(x, finalY, z);
        boolean success = entity.position() != oldPos;

        if (success) {
            if (!level.isClientSide()) {
                level.gameEvent(GameEvent.TELEPORT, oldPos, GameEvent.Context.of(entity));

                if (!entity.isSilent()) {
                    SoundHelper.sound(SoundEvents.ENDERMAN_TELEPORT).at(oldPos).withSource(entity.getSoundSource())
                            .withDefaultPitch().play(level);
                    SoundHelper.sound(SoundEvents.ENDERMAN_TELEPORT).at(entity.position())
                            .withSource(entity.getSoundSource()).withDefaultPitch().play(level);
                }
                for (BlockPos particlePos : List.of(pos, BlockPos.containing(oldPos))) {
                    ((ServerLevel) level).sendParticles(ParticleTypes.PORTAL,
                            particlePos.getX() + 0.5, particlePos.getY() + 0.5, particlePos.getZ() + 0.5,
                            75, 0.5, 1.0, 0.5, 0.0);
                }
            }
        }


        return success;
    }

    private static boolean isSpaceClear(Entity entity, Level level, double x, double y, double z) {
        EntityDimensions dims = entity.getDimensions(entity.getPose());
        AABB bounds = new AABB(
                x - dims.width() / 2, y, z - dims.width() / 2,
                x + dims.width() / 2, y + dims.height(), z + dims.width() / 2
        );

        return StreamSupport.stream(level.getBlockCollisions(entity, bounds).spliterator(), false)
                .allMatch(VoxelShape::isEmpty);
    }

    public static double getDistanceFromGround(Entity entity, Level level) {
        Vec3 start = entity.position();
        Vec3 end = new Vec3(start.x, level.getMinY(), start.z);

        BlockHitResult hit = level.clip(new ClipContext(
                start, end,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.ANY,
                entity
        ));

        if (hit.getType() == HitResult.Type.BLOCK) {
            return start.y - hit.getLocation().y;
        }

        return start.y - level.getMinY();
    }

    public static DamageSource extremeHeat(Level level) {
        return new DamageSource(
                level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(EXTREME_HEAT),
                null,
                null,
                null
        );
    }

    public static DamageSource electricity(Level level) {
        return new DamageSource(
                level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(ELECTRICITY),
                null,
                null,
                null
        );
    }

    public static DamageSource electricity(Entity causingEntity) {
        return new DamageSource(
                causingEntity.level().registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(ELECTRICITY),
                causingEntity,
                causingEntity,
                causingEntity.position()
        );
    }

    public static boolean isTermiteLoved(Level level, BlockPos pos, BlockState state) {
        return state.is(BlockTags.LOGS)
                || state.is(BlockTags.PLANKS)
                || state.getSoundsKey(level, pos, null).filter(WOOD_SOUND_SETS::contains).isPresent();
    }

    public static boolean isTermiteLoved(Level level, BlockPos pos) {
        return isTermiteLoved(level, pos, level.getBlockState(pos));
    }

    public static void chargeItem(ItemStack item, int chargeAmount) {
        if (chargeAmount <= 0) return;
        Integer charge = item.get(ModDataComponents.ELECTRIC_CHARGE);
        charge = charge == null ? 0 : Math.abs(charge);
        item.set(ModDataComponents.ELECTRIC_CHARGE, charge + chargeAmount);
    }

    public static void dischargeItem(ItemStack item, int dischargeAmount) {
        dischargeAmount = Math.abs(dischargeAmount);
        Integer charge = item.get(ModDataComponents.ELECTRIC_CHARGE);
        if (charge == null) return;
        int newCharge = charge - dischargeAmount;
        if (newCharge <= 0) {
            item.remove(ModDataComponents.ELECTRIC_CHARGE);
        } else {
            item.set(ModDataComponents.ELECTRIC_CHARGE, newCharge);
        }
    }

    public static void dischargeItem(ItemStack item) {
        dischargeItem(item, 1);
    }

    public static boolean isCharged(ItemStack item) {
        return item.has(ModDataComponents.ELECTRIC_CHARGE);
    }

    public static boolean isCharged(Entity entity) {
        if (!(entity instanceof LivingEntity living)) return false;
        return getArmorHumanoid(living).stream().anyMatch(ModUtils::isCharged);
    }

    public static double getShapeVolume(VoxelShape shape) {
        if (shape.isEmpty()) {
            return 0.0;
        }
        final double[] totalVolume = {0.0};
        shape.forAllBoxes((minX, minY, minZ, maxX, maxY, maxZ) -> {
            double width = maxX - minX;
            double height = maxY - minY;
            double depth = maxZ - minZ;
            totalVolume[0] += width * height * depth;
        });

        return Math.clamp(totalVolume[0], 0, 1);
    }

    public static Vec3 getPerpendicular(Vec3 v) {
        if (Math.abs(v.x) < 0.9) {
            return new Vec3(1, 0, 0).cross(v).normalize();
        } else {
            return new Vec3(0, 1, 0).cross(v).normalize();
        }
    }

    public static double getEntityVolume(Entity entity) {
        AABB boundingBox = entity.getBoundingBox();
        return boundingBox.getXsize() * boundingBox.getYsize() * boundingBox.getZsize();
    }

    public static BlockState copyStateWithProperties(BlockState sourceState, Block resultBlock) {
        BlockState resultState = resultBlock.defaultBlockState();


        for (Property<?> property : sourceState.getProperties()) {
            resultState = copyProperty(sourceState, resultState, property);
        }

        return resultState;
    }

    private static <T extends Comparable<T>> BlockState copyProperty(
            BlockState sourceState,
            BlockState resultState,
            Property<T> property) {
        T value = sourceState.getValue(property);
        return resultState.setValue(property, value);
    }

    public static boolean isOnCooldown(Player player) {
        return player.getAttackStrengthScale(0.5f) < 1.0;
    }

    public static BlockPos findAdjacentEmpty(BlockPos pos, Level level) {
        for (Direction dir : Direction.allShuffled(level.getRandom())) {
            if (level.getBlockState(pos.relative(dir)).getCollisionShape(level, pos).isEmpty()) {
                return pos.relative(dir);
            }
        }
        return pos;
    }

    public static double getFallDistance(LivingEntity entity, double fallDamage) {
        double s = entity.getAttributeValue(Attributes.SAFE_FALL_DISTANCE);
        double m = entity.getAttributeValue(Attributes.FALL_DAMAGE_MULTIPLIER);
        return 1 / m * fallDamage + s - 0.5D;
    }

    public static boolean canDestroy(BlockPos pos, Level level, Block toughestDestroyableBlock) {
        return level.getBlockState(pos).getDestroySpeed(level, pos) <= toughestDestroyableBlock.defaultBlockState()
                .getDestroySpeed(level, pos);
    }

    public static void tryCreateSalt(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(BlockStateProperties.LEVEL_CAULDRON) == LayeredCauldronBlock.MAX_FILL_LEVEL
                && getHeat(level.getBlockState(pos.below())) > 0
                && random.nextFloat() < ModConfig.Progression.Homesteading.SALT_CHANCE.getAsDouble()) {
            level.setBlockAndUpdate(pos, ModBlocks.SALTY_CAULDRON.get().defaultBlockState());
        }
    }

    public static int getHeat(BlockState state) {
        return state.getFluidState().is(FluidTags.LAVA) ? 8
                : state.getBlock() instanceof BaseFireBlock ? 5
                : state.is(Blocks.MAGMA_BLOCK) ? 4
                : CampfireBlock.isLitCampfire(state) ? 3 : 0;
    }

    public static int getDurability(ItemStack stack) {
        return stack.getMaxDamage() - stack.getDamageValue();
    }

    public static void setDurability(ItemStack stack, int durability) {
        stack.setDamageValue(stack.getMaxDamage() - durability);
    }

    public static boolean useItem(ItemStack stack, ServerLevel level, BlockPos pos, Direction direction) {
        return useItem(stack, level, Vec3.atBottomCenterOf(pos), direction);
    }

    public static boolean useItem(ItemStack stack, ServerLevel level, Vec3 pos, Direction direction) {
        if (stack.isEmpty()) return false;
        UseOnContext context = new UseOnContext(level, getFakePlayer(level, "Item User"), InteractionHand.MAIN_HAND, stack,
                new BlockHitResult(pos, direction, BlockPos.containing(pos), false));
        return stack.useOn(context) instanceof InteractionResult.Success;
    }

    public static @Nullable BlockState getTilledState(ServerLevel level, BlockPos pos) {
        for (BlockTransformer.BlockTransformData transform : DataMapHooks.getAllTransformers(
                level.registryAccess().getOrThrow(BlockTransformers.HOE))) {
            BlockState tilledState = transform.blockStateProvider().value().getOptionalState(level, level.getRandom(), pos);
            if (tilledState != null) return tilledState;
        }
        return null;
    }

    public static MenuProvider menuProviderAt(BlockPos pos, Component title, MenuConstructor constructor) {
        return new SimpleMenuProvider(constructor, title) {
            @Override
            public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
                buffer.writeBlockPos(pos);
            }
        };
    }

    public static int intRound(float value) {
        return Math.toIntExact(Math.round(value));
    }

    public static int intRound(double value) {
        return Math.toIntExact(Math.round(value));
    }

    public static boolean areEqual(List<ItemStack> first, List<ItemStack> second) {
        if (first.size() != second.size()) return false;
        for (int i = 0; i < first.size(); i++) {
            if (!ItemStack.isSameItemSameComponents(first.get(i), second.get(i))) {
                return false;
            }
        }
        return true;
    }

    public static void handlePacket(IPayloadContext context, Runnable action) {
        context.enqueueWork(action);
    }

    public static List<ItemStack> compress(List<ItemStack> input) {
        if (input.isEmpty()) {
            return List.of();
        }
        if (input.size() == 1) {
            return List.of(input.getFirst());
        }

        Map<SerializableItemStack, Integer> totals = new HashMap<>(input.size());

        for (ItemStack stack : input) {
            if (stack.isEmpty()) continue;

            SerializableItemStack key = new SerializableItemStack(stack);
            totals.merge(key, stack.getCount(), Integer::sum);
        }

        List<ItemStack> result = new ArrayList<>();

        for (Map.Entry<SerializableItemStack, Integer> entry : totals.entrySet()) {
            ItemStack template = entry.getKey().value();
            int remaining = entry.getValue();
            int max = template.getMaxStackSize();

            while (remaining > 0) {
                int size = Math.min(remaining, max);
                ItemStack out = template.copy();
                out.setCount(size);
                result.add(out);
                remaining -= size;
            }
        }

        return result;
    }

    public static double roundToPlaces(double value, int places) {
        double scaler = Math.pow(10, places);
        return Math.round(value * scaler) / scaler;
    }

    @SafeVarargs
    public static <T> Set<T> join(Set<T>... sets) {
        Set<T> result = new HashSet<>();
        for (Set<T> set : sets) {
            result.addAll(set);
        }
        return result;
    }

    public static <K, V> Codec<Map<K, V>> mapCodec(Codec<K> keyCodec, Codec<V> valueCodec) {
        return Codec.mapPair(keyCodec.fieldOf("key"), valueCodec.fieldOf("value")).codec().listOf()
                .xmap(
                        list -> list.stream().collect(Collectors.toMap(
                                Pair::getFirst, Pair::getSecond,
                                (_, b) -> b,
                                HashMap::new)),
                        map -> map.entrySet().stream().map(entry -> Pair.of(entry.getKey(), entry.getValue())).toList()
                );
    }

    public static <F, S> Codec<Pair<F, S>> pairCodec(Codec<F> firstCodec, Codec<S> secondCodec) {
        return Codec.mapPair(firstCodec.fieldOf("first"), secondCodec.fieldOf("second")).codec();
    }

    public static void addParticle(Level level, ParticleOptions particleData, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        if (level.isClientSide()) {
            level.addParticle(particleData, x, y, z, xSpeed, ySpeed, zSpeed);
        } else if (level instanceof ServerLevel serverLevel) {
            addServerParticle(serverLevel, particleData, x, y, z, xSpeed, ySpeed, zSpeed);
        }
    }


    public static void addServerParticle(ServerLevel level, ParticleOptions particleData, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        double range = particleData.getType().getOverrideLimiter() ? 512 : 32;
        PacketDistributor.sendToPlayersNear(level, null, x, y, z, range,
                new ParticlePacket(particleData, x, y, z, xSpeed, ySpeed, zSpeed));
    }

    public static void addParticleForPlayer(ServerPlayer player, ParticleOptions particleData, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        PacketDistributor.sendToPlayer(player, new ParticlePacket(particleData, x, y, z, xSpeed, ySpeed, zSpeed));
    }

    public static Map<EquipmentSlot, ItemStack> getAllEquipment(LivingEntity entity) {
        Map<EquipmentSlot, ItemStack> result = new HashMap<>();
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            result.put(slot, entity.getItemBySlot(slot).copy());
        }
        return result;
    }

    public static void setAllEquipment(LivingEntity entity, Map<EquipmentSlot, ItemStack> items) {
        items.forEach(entity::setItemSlot);
    }

    public static Direction getOrientation(LivingEntity entity) {
        if (!entity.horizontalCollision) return Direction.UP;
        BlockPos pos = entity.blockPosition();

        Direction closestDirection = Direction.UP;
        double minDistance = Double.MAX_VALUE;

        AABB entityBox = entity.getBoundingBox();

        for (Direction direction : Direction.values()) {
            if (direction.getAxis().isVertical()) continue;

            double distance = getEdgeDistance(entityBox, new AABB(pos.relative(direction)), direction);

            if (distance < minDistance) {
                minDistance = distance;
                closestDirection = direction;
            }
        }

        return closestDirection.getOpposite();
    }

    private static double getEdgeDistance(AABB entityBox, AABB blockBox, Direction direction) {
        return switch (direction) {
            case NORTH ->
                    entityBox.minZ - blockBox.maxZ;
            case SOUTH ->
                    blockBox.minZ - entityBox.maxZ;
            case WEST ->
                    entityBox.minX - blockBox.maxX;
            case EAST ->
                    blockBox.minX - entityBox.maxX;
            default -> Double.MAX_VALUE;
        };
    }

    public static boolean isLeader(Zombie zombie) {
        return zombie.getAttributes().hasModifier(Attributes.SPAWN_REINFORCEMENTS_CHANCE, LEADER_ZOMBIE_ID);
    }

    public static void customCampfireTick(Level level, BlockPos pos, BlockState state, CampfireBlockEntity campfire) {
        if (!state.getValue(BlockStateProperties.LIT)) return;
        long gametime = level.getGameTime();
        if (gametime % 2 == 0 && ModConfig.World.Campfires.UPDRAFTS.getAsBoolean()) {
            boolean strong = state.getValue(CampfireBlock.SIGNAL_FIRE);
            double height = strong ? 24 : 10;
            updraft(level, pos, 2, height, 0.6);
        }
        boolean heals = ModConfig.World.Campfires.HEALING.getAsBoolean();
        boolean shortensEffects = ModConfig.World.Campfires.SHORTEN_EFFECTS.getAsBoolean();
        boolean scares = ModConfig.World.Campfires.SCARE_ENEMIES.getAsBoolean();
        if (level.isClientSide() || gametime % 10 != 0 || !(heals || shortensEffects || scares)) return;
        Vec3 firePos = Vec3.atBottomCenterOf(pos).add(0, 10 / 16d, 0);
        boolean[] isSafe = new boolean[]{true};
        List<LivingEntity> nearbyEntities =
                level.getEntitiesOfClass(LivingEntity.class,
                        new AABB(pos).inflate(CAMPFIRE_RADIUS),
                        e -> {
                            boolean withinLight = e.blockPosition().distManhattan(pos) <= CAMPFIRE_RADIUS;
                            if (withinLight && isHostile(e)) {
                                isSafe[0] = false;
                            }
                            return withinLight && hasLineOfSight(level, e, firePos);
                        });

        boolean safe = isSafe[0];

        for (LivingEntity entity : nearbyEntities) {
            if ((heals || shortensEffects) && safe && (entity instanceof Player
                    || entity instanceof Villager
                    || entity instanceof TamableAnimal animal && animal.isTame()
                    || entity instanceof AbstractHorse horse && horse.isTamed())
                    && !isInCombat(entity)) {
                recoverAtCampfire(entity, heals, shortensEffects);
            } else if (scares && isHostile(entity) && !entity.is(ModTags.Entities.IGNORES_CAMPFIRES)
                    && entity instanceof PathfinderMob mob) {
                FleeCampfireGoal.scare(mob, firePos);
            }
        }
    }

    private static boolean isHostile(LivingEntity entity) {
        return entity instanceof Enemy && Owner.of(entity) == null;
    }

    public static void geyserUpdraft(Level level, BlockPos pos, BlockState state) {
        PotentSulfurState geyserState = state.getValue(PotentSulfurBlock.STATE);
        boolean isErupting = geyserState == PotentSulfurState.ERUPTING || geyserState == PotentSulfurState.CONTINUOUS;
        if (!isErupting || level.getGameTime() % 2 != 0 || !ModConfig.World.GEYSER_UPDRAFTS.getAsBoolean()) return;
        BlockPos surface = PotentSulfurBlockEntityInvoker.eomc$findWaterSurface(level, pos);
        if (surface == null) return;
        int waterBlocks = surface.getY() - pos.getY() - 1;
        double height = 24 * waterBlocks;
        updraft(level, surface, 2 + waterBlocks, height, height * 0.025);
    }

    private static void recoverAtCampfire(LivingEntity entity, boolean heals, boolean shortensEffects) {
        long gameTime = entity.level().getGameTime();
        if (entity.getPersistentData().getLongOr("LastCampfireRecovery", -1) == gameTime) return;
        entity.getPersistentData().putLong("LastCampfireRecovery", gameTime);

        double speed = ModConfig.World.Campfires.RECOVERY_SPEED.getAsDouble();
        if (heals && entity.getHealth() < entity.getMaxHealth()) {
            entity.heal((float) (0.05 * speed));
        }
        if (!shortensEffects) return;
        int skippedTicks = (int) Math.ceil(5 * speed);
        for (MobEffectInstance instance : new ArrayList<>(entity.getActiveEffects())) {
            Holder<MobEffect> effect = instance.getEffect();
            if (effect.value().getCategory() != MobEffectCategory.HARMFUL || instance.isInfiniteDuration()) continue;
            int newDuration = Math.max(instance.getDuration() - skippedTicks, 1);
            entity.forceAddEffect(new MobEffectInstance(effect, newDuration, instance.getAmplifier(), instance.isAmbient(),
                    instance.isVisible(), instance.showIcon()), null);
        }
    }

    public static InteractionResult campfireRightClickEmpty(BlockState state, Level level, BlockPos pos, Player player) {
        if (!state.getValue(CampfireBlock.LIT)) {
            return InteractionResult.PASS;
        }

        if (!level.dimension().equals(Level.OVERWORLD)) {
            return InteractionResult.PASS;
        }

        if (player instanceof ServerPlayer serverplayer) {
            ServerPlayer.RespawnConfig currentConfig = serverplayer.getRespawnConfig();
            ServerPlayer.RespawnConfig newConfig = new ServerPlayer.RespawnConfig(
                    LevelData.RespawnData.of(level.dimension(), pos, 0.0F, 0.0F),
                    false
            );

            if (currentConfig == null || !currentConfig.isSamePosition(newConfig)) {
                serverplayer.setRespawnPosition(newConfig, true);
                ModAdvancements.grantCriterion(serverplayer, "campfire_set_spawn");
                return InteractionResult.SUCCESS_SERVER;
            }
        }

        return InteractionResult.CONSUME;
    }

    public static boolean hasLineOfSight(Level level, LivingEntity observer, Vec3 target) {
        return level.clip(new ClipContext(observer.getEyePosition(), target, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, observer))
                .getType() == HitResult.Type.MISS;
    }

    public static boolean hasLineOfSight(Level level, LivingEntity observer, LivingEntity target) {
        return hasLineOfSight(level, observer, target.getEyePosition());
    }

    public static boolean willBeObservedAt(LivingEntity target, LivingEntity observer, Vec3 position, boolean scaleWithDistance) {
        if (target.equals(observer)) return false;

        double eyeY = position.y + target.getEyeHeight();
        double midY = position.y + 0.5F * target.getScale();
        double gazeMid = (eyeY + position.y) / 2.0F;

        Vec3 look = observer.getViewVector(1.0F).normalize();

        for (double gazeHeight : new double[]{eyeY, midY, gazeMid}) {
            Vec3 dir = new Vec3(
                    position.x - observer.getX(),
                    gazeHeight - observer.getEyeY(),
                    position.z - observer.getZ()
            );
            double dist = dir.length();
            dir = dir.normalize();
            double dot = look.dot(dir);

            Vec3 gazePoint = new Vec3(position.x, gazeHeight, position.z);

            if (dot > (double) 1.0F - (double) 0.5F / (scaleWithDistance ? dist : (double) 1.0F)
                    && observer.getEyePosition().distanceTo(gazePoint) <= 128.0F
                    && hasLineOfSight(observer.level(), observer, gazePoint)) {
                return true;
            }
        }

        return false;
    }

    @SuppressWarnings("unchecked")
    public static void addComponentsToTooltip(ItemStack stack, Item.TooltipContext context, TooltipDisplay tooltipDisplay,
                                              TooltipFlag tooltipFlag, Consumer<Component> tooltipAdder) {
        ModDataComponents.DATA_COMPONENT_TYPES.getEntries().forEach(d -> {
            DataComponentType<?> type = d.get();

            ModDataComponents.AddToTooltip<?> handler = getTooltipHandlers().get(type);
            if (handler != null) {
                Object value = stack.get(type);
                if (value != null && tooltipDisplay.shows(type)) {
                    ((ModDataComponents.AddToTooltip<Object>) handler).addToTooltip(value, context, tooltipAdder, tooltipFlag, stack.getComponents());
                }
                return;
            }

            if (!(stack.get(type) instanceof TooltipProvider)) return;
            stack.addToTooltip((DataComponentType<? extends TooltipProvider>) type, context, tooltipDisplay, tooltipAdder, tooltipFlag);
        });

        if (stack.get(DataComponents.AXOLOTL_VARIANT) instanceof Axolotl.Variant variant) {
            tooltipAdder.accept(Component.translatable("tooltip.essenceofminecraft.axolotl." + variant.getName())
                    .withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY));
        }
    }

    public static void sinkInWater(Entity e, boolean ballast) {
        if (!(e instanceof LivingEntity entity)
                || !entity.isInWater()
                || (ballast && entity.getPose() == Pose.SWIMMING)
                || (ballast && !EnchantmentHelper.has(entity.getItemBySlot(EquipmentSlot.FEET),
                ModEnchantmentEffectComponents.GROUNDED_UNDERWATER.get()))
                || entity instanceof Player player && player.getAbilities().flying) {
            return;
        }
        Vec3 velocity = entity.getDeltaMovement();
        boolean jumpPressed = entity.jumping;
        entity.setOnGround(entity.onGround() || entity.verticalCollision);

        if (jumpPressed && entity.onGround()) {
            velocity = velocity.add(0, 0.5f, 0);
            entity.setOnGround(false);
        } else {
            velocity = velocity.add(0, -0.05f, 0);
        }

        if (ballast && velocity.multiply(1, 0, 1).length() < 0.145f && (entity.zza > 0 || entity.xxa != 0)
                && !entity.isShiftKeyDown()) {
            velocity = velocity.multiply(1.3f, 1, 1.3f);
        }

        entity.setDeltaMovement(velocity);
        entity.needsSync = true;

        if (entity instanceof Player) {
            entity.syncVelocity = true;
        }
    }

    public static void makePoofParticles(LivingEntity entity) {
        makeParticles(entity, ParticleTypes.POOF);
    }

    public static void makeParticles(LivingEntity entity, ParticleOptions options) {
        for (int i = 0; i < 20; i++) {
            double d0 = entity.getRandom().nextGaussian() * 0.02;
            double d1 = entity.getRandom().nextGaussian() * 0.02;
            double d2 = entity.getRandom().nextGaussian() * 0.02;
            addParticle(entity.level(), options, entity.getRandomX(1.0) - d0 * 10.0,
                    entity.getRandomY() - d1 * 10.0, entity.getRandomZ(1.0) - d2 * 10.0, d0, d1, d2);
        }
    }

    public static Component extractText(SignBlockEntity sign) {
        Component frontComponent = extractTextFromSide(sign.getText(SignTextSlot.FRONT));
        if (frontComponent != null) {
            return frontComponent;
        }
        return extractTextFromSide(sign.getText(SignTextSlot.BACK));
    }

    private static Component extractTextFromSide(SignText signText) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            String line = signText.getMessages(false).get(i).getString();
            if (!line.isBlank()) {
                result.append(line);
                if (i < 3) {
                    result.append('\n');
                }
            }
        }


        String text = result.toString();
        if (text.isBlank()) {
            return null;
        }
        DyeColor color = signText.getColor();
        return color == DyeColor.BLACK ? Component.literal(text).withStyle(ChatFormatting.GRAY)
                : Component.literal(text).withColor(CommonColors.TEXTURE_TINT_COLORS.pick(color) & 0xFFFFFF);
    }

    public static Optional<Component> getNameFromNearbySigns(Level level, BlockPos centerPos) {
        for (Direction dir : Direction.values()) {
            if (level.getBlockEntity(centerPos.relative(dir)) instanceof SignBlockEntity sign
                    && extractText(sign) instanceof Component name) {
                return Optional.of(name);
            }
        }
        return Optional.empty();
    }

    public static List<MutableComponent> split(Component component) {
        Style style = component.getStyle();
        return Arrays.stream(component.getString().split("\n")).map(s -> Component.literal(s).withStyle(style)).toList();
    }

    public static <T extends SavedData> T getSavedData(SavedDataType<T> type, ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(type);
    }

    public static <T extends SavedData> T getGlobalSavedData(SavedDataType<T> type, ServerLevel level) {
        return level.getServer().getDataStorage().computeIfAbsent(type);
    }

    public static boolean isUltraWarm(DimensionType type) {
        return type.attributes().contains(EnvironmentAttributes.WATER_EVAPORATES);
    }

    public static ItemStackTemplate templateOf(ItemLike item) {
        return templateOf(new ItemStack(item));
    }

    public static ItemStackTemplate templateOf(Holder<Item> item) {
        return templateOf(new ItemStack(item));
    }

    public static ItemStackTemplate templateOf(ItemStack stack) {
        return ItemStackTemplate.fromNonEmptyStack(stack);
    }

    public static ItemStack stackOf(ItemStackTemplate template) {
        return template == null ? ItemStack.EMPTY : template.create();
    }

    public static ItemStack stackOf(ItemInstance instance) {
        return new ItemStack(instance.typeHolder(), instance.count());
    }

    public static boolean doSpawnCaveSpider(Level level, BlockPos pos) {
        if (level.dimension() != Level.OVERWORLD || !ModConfig.Mobs.Spawning.CAVE_SPIDERS.getAsBoolean()) return false;
        int y = pos.getY();
        int threshold = level.getSeaLevel() - CAVE_SPIDER_MIN_DEPTH;
        if (y >= threshold) return false;

        double progress = (double) (threshold - y) / (threshold - level.getMinY());
        double chance = Mth.lerp(progress, 0.3, 0.8);

        return new Random(level.getGameTime() + pos.asLong()).nextDouble() < chance;
    }

    public static boolean doSpawnBreeze(Level level, BlockPos pos) {
        if (level.dimension() != Level.OVERWORLD || !ModConfig.Mobs.Spawning.BREEZES.getAsBoolean()) return false;
        int y = Math.min(pos.getY(), BREEZE_CHANCE_CAP_Y);
        int minY = 100;
        if (y < minY) return false;

        double progress = (double) (y - minY) / (BREEZE_CHANCE_CAP_Y - minY);
        double chance = Mth.lerp(progress, 0.02, 0.08);

        return new Random(level.getGameTime() + pos.asLong()).nextDouble() < chance;
    }

    public static CompletableFuture<?> loadChunks(Level level, BlockPos center, int radiusInBlocks) {
        if (level == null || !(level.getChunkSource() instanceof ServerChunkCache chunkSource))
            return CompletableFuture.completedFuture(null);
        return chunkSource.addTicketAndLoadWithRadius(TicketType.PORTAL, ChunkPos.containing(center), toChunks(radiusInBlocks));
    }

    public static CompletableFuture<?> loadChunkAt(Level level, BlockPos center) {
        return loadChunks(level, center, 0);
    }

    public static boolean isInCombat(LivingEntity entity) {
        return entity.hurtTime > 0
                || entity.getLastHurtMob() != null && entity.tickCount - entity.getLastHurtMobTimestamp() <= 100
                || entity.getLastHurtByMob() != null && entity.tickCount - entity.getLastHurtByMobTimestamp() <= 100;
    }

    public static Optional<String> modSleepChecks(CanPlayerSleepEvent event) {
        ServerPlayer player = event.getEntity();
        if (ModConfig.World.Beds.NO_COMBAT.getAsBoolean() && isInCombat(player)) {
            return Optional.of("in_combat");
        }

        if (ModConfig.World.Beds.REQUIRE_HEALTH.getAsBoolean() && player.getHealth() < player.getMaxHealth() / 2) {
            return Optional.of("low_health");
        }

        BlockPos bedPos = event.getPos();
        Level level = player.level();
        BlockPos playerPos = player.blockPosition();
        if (ModConfig.World.Beds.REQUIRE_ROOF.getAsBoolean()
                && (level.canSeeSky(bedPos) || level.canSeeSky(playerPos))) {
            return Optional.of("no_roof");
        }
        int averageLight =
                (level.getBrightness(LightLayer.BLOCK, bedPos) + level.getBrightness(LightLayer.BLOCK, playerPos) + 1)
                        / 2;
        if (ModConfig.World.Beds.REQUIRE_LIGHT.getAsBoolean()
                && averageLight < ModConfig.World.Beds.MIN_LIGHT.getAsInt()) {
            return Optional.of("too_dark");
        }
        return Optional.empty();

    }

    public static Optional<ItemStack> getGift(Villager villager) {
        List<MerchantOffer> offers = villager.getOffers().stream()
                .filter(e -> !e.isOutOfStock() && !e.getResult().is(Items.EMERALD))
                .toList();

        if (offers.isEmpty()) return Optional.empty();

        int maxCost = offers.stream().mapToInt(o -> o.getCostA().getCount()).max().getAsInt();

        int totalWeight = offers.stream()
                .mapToInt(o -> maxCost + 1 - o.getCostA().getCount())
                .sum();

        int roll = villager.getRandom().nextInt(totalWeight);

        int cumulative = 0;
        for (MerchantOffer offer : offers) {
            cumulative += maxCost + 1 - offer.getCostA().getCount();
            if (roll < cumulative) {
                offer.increaseUses();
                return Optional.of(offer.getResult().copy());
            }
        }

        return Optional.empty();
    }

    public static boolean hasNoGifts(Villager villager) {
        MerchantOffers offers = villager.getOffers();
        return offers.isEmpty() || offers.stream().noneMatch(e -> !e.isOutOfStock()
                && !e.getResult().is(Items.EMERALD));
    }

    public static void listenToEvents(Object target) {
        NeoForge.EVENT_BUS.register(target);
    }

    public static void stopListeningToEvents(Object target) {
        NeoForge.EVENT_BUS.unregister(target);
    }

    @SafeVarargs
    public static <T> void forEach(Consumer<T> action, T... items) {
        Stream.of(items).forEach(action);
    }

    public static long fmix64(long k) {
        k ^= k >>> 33;
        k *= 0xff51afd7ed558ccdL;
        k ^= k >>> 33;
        k *= 0xc4ceb9fe1a85ec53L;
        k ^= k >>> 33;
        return k;
    }

    public static Stream<BlockPos> getPoiInRange(ServerLevel level, PoiType type, BlockPos center, int radius) {
        return getPoiInRange(level, h -> h.value().equals(type), center, radius);
    }

    public static Stream<BlockPos> getPoiInRange(ServerLevel level, ResourceKey<PoiType> type, BlockPos center, int radius) {
        return getPoiInRange(level, h -> h.is(type), center, radius);
    }

    public static Stream<BlockPos> getPoiInRange(ServerLevel level, Predicate<Holder<PoiType>> filter, BlockPos center, int radius) {
        return level.getPoiManager().getInRange(filter, center, radius, PoiManager.Occupancy.ANY).map(PoiRecord::getPos);
    }

    public static void reset(LivingEntity entity, boolean rescue) {
        entity.ejectPassengers();
        entity.stopRiding();
        entity.stopFallFlying();
        entity.resetFallDistance();
        entity.clearFire();
        entity.clearFreeze();
        entity.stopUsingItem();
        entity.stopSleeping();
        entity.setDeltaMovement(Vec3.ZERO);
        if (rescue) {
            removeHarmfulEffects(entity);
        } else {
            entity.removeAllEffects();
        }
    }

    public static void removeHarmfulEffects(LivingEntity entity) {
        List.copyOf(entity.getActiveEffects()).forEach(e -> {
            Holder<MobEffect> effect = e.getEffect();
            if (!effect.value().isBeneficial()) {
                entity.removeEffect(effect);
            }
        });
    }

    public static BlockPos supportPos(EndCrystal crystal) {
        return crystal.blockPosition().below();
    }

    public static void endPortalAnimateTick(Level level, BlockState state, BlockPos pos, RandomSource random) {
        if (random.nextInt(100) == 0 && (state.getBlock() instanceof EndPortalBlock
                || state.getBlock() instanceof EndGatewayBlock)) {
            SoundHelper.sound(ModSounds.END_PORTAL_AMBIENT).at(pos).withVolume(0.5f).withPitch(0.8f, 1.2f)
                    .play(level, random);
        }
    }

    public static boolean hasLineOfSight(BlockPos posA, BlockPos posB, Level level) {
        Vec3 centerA = Vec3.atCenterOf(posA);
        Vec3 centerB = Vec3.atCenterOf(posB);

        Vec3 direction = centerB.subtract(centerA).normalize();

        Vec3 start = centerA.add(direction.scale(0.6));
        Vec3 end = centerB.subtract(direction.scale(0.6));

        if (start.distanceToSqr(end) < 1.0E-6) {
            return true;
        }

        return level.clip(new ClipContext(
                start,
                end,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                CollisionContext.empty()
        )).getType() == HitResult.Type.MISS;
    }

    public static AABB createBoundingBoxFromPositions(LongCollection positions) {
        if (positions.isEmpty()) {
            return new AABB(0, 0, 0, 0, 0, 0);
        }

        LongIterator iter = positions.iterator();
        long first = iter.nextLong();

        int minX = BlockPos.getX(first);
        int minY = BlockPos.getY(first);
        int minZ = BlockPos.getZ(first);
        int maxX = minX;
        int maxY = minY;
        int maxZ = minZ;

        while (iter.hasNext()) {
            long pos = iter.nextLong();
            minX = Math.min(minX, BlockPos.getX(pos));
            minY = Math.min(minY, BlockPos.getY(pos));
            minZ = Math.min(minZ, BlockPos.getZ(pos));
            maxX = Math.max(maxX, BlockPos.getX(pos));
            maxY = Math.max(maxY, BlockPos.getY(pos));
            maxZ = Math.max(maxZ, BlockPos.getZ(pos));
        }

        return encapsulatingFullBlocks(new BlockPos(minX, minY, minZ), new BlockPos(maxX, maxY, maxZ));
    }

    public static BlockHitResult clipParabola(BlockGetter level, Entity thrown, Vec3 impulseOrigin, double impulseStrength, double maxTime, double stepTime) {
        Vec3 center = thrown.getBoundingBox().getCenter();
        return clipParabola(level, center,
                thrown.getDeltaMovement().add(center.subtract(impulseOrigin).normalize().scale(impulseStrength)),
                new Vec3(0, -thrown.getGravity(), 0), maxTime, stepTime,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, thrown);
    }

    public static BlockHitResult clipParabola(
            BlockGetter level,
            Vec3 from,
            Vec3 initialMotion,
            Vec3 gravity,
            double maxTime,
            double stepTime,
            ClipContext.Block blockMode,
            ClipContext.Fluid fluidMode,
            @Nullable Entity entity
    ) {
        Vec3 segmentStart = from;
        Vec3 velocity = initialMotion;
        double t = 0.0;
        CollisionContext collisionContext = entity != null ? CollisionContext.of(entity) : CollisionContext.empty();
        while (t < maxTime) {
            double dt = Math.min(stepTime, maxTime - t);

            Vec3 segmentEnd = segmentStart
                    .add(velocity.scale(dt))
                    .add(gravity.scale(0.5 * dt * dt));
            ClipContext context = new ClipContext(segmentStart, segmentEnd, blockMode, fluidMode, collisionContext);

            Optional<BlockHitResult> result = traverseBlocks(segmentStart, segmentEnd, context,
                    (ctx, pos) -> {
                        BlockState blockState = level.getBlockState(pos);
                        FluidState fluidState = level.getFluidState(pos);
                        Vec3 segFrom = ctx.getFrom();
                        Vec3 segTo = ctx.getTo();

                        VoxelShape blockShape = ctx.getBlockShape(blockState, level, pos);
                        BlockHitResult blockResult = level.clipWithInteractionOverride(segFrom, segTo, pos, blockShape, blockState);

                        VoxelShape fluidShape = ctx.getFluidShape(fluidState, level, pos);
                        BlockHitResult liquidResult = fluidShape.clip(segFrom, segTo, pos);

                        double blockDistSq = blockResult
                                == null ? Double.MAX_VALUE : segFrom.distanceToSqr(blockResult.getLocation());
                        double liquidDistSq = liquidResult
                                == null ? Double.MAX_VALUE : segFrom.distanceToSqr(liquidResult.getLocation());

                        return Optional.ofNullable(blockDistSq <= liquidDistSq ? blockResult : liquidResult);
                    },
                    ctx -> Optional.empty()
            );

            if (result.isPresent()) {
                return result.get();
            }

            velocity = velocity.add(gravity.scale(dt));
            segmentStart = segmentEnd;
            t += dt;
        }

        Vec3 delta = from.subtract(segmentStart);
        return BlockHitResult.miss(
                segmentStart,
                Direction.getApproximateNearest(delta.x, delta.y, delta.z),
                BlockPos.containing(segmentStart)
        );
    }

    public static void angerEndermenInRadius(Player target, double radius, int angerTime) {
        EntityReference<LivingEntity> playerRef = EntityReference.of(target);
        target.level().getEntitiesOfClass(Enderman.class, target.getHitbox().inflate(radius)).forEach(e -> {
            e.setPersistentAngerTarget(playerRef);
            e.setTimeToRemainAngry(angerTime);
        });
    }

    public static int getSleeplessTicks(ServerPlayer player) {
        return Math.clamp(player.getStats().getValue(Stats.CUSTOM.get(Stats.TIME_SINCE_REST)), 0, Integer.MAX_VALUE);
    }

    public static double getSleeplessDays(ServerPlayer player) {
        return Math.max(0.0D, getSleeplessTicks(player) / 24000D);
    }

    private static Map<Item, List<Pair<CreativeModeTab, Integer>>> precomputeTabs() {
        Map<Item, List<Pair<CreativeModeTab, Integer>>> map = new HashMap<>();

        CreativeModeTabs.allTabs().stream()
                .sorted(CREATIVE_MODE_TAB_COMPARATOR)
                .forEach(tab -> {
                    List<ItemStack> items = new ArrayList<>(tab.getSearchTabDisplayItems());
                    for (int i = 0; i < items.size(); i++) {
                        Item item = items.get(i).getItem();
                        map.computeIfAbsent(item, k -> new ArrayList<>()).add(Pair.of(tab, i));
                    }
                });

        return map;
    }

    private static Comparator<CreativeModeTab> tabComparator() {
        return Comparator.<CreativeModeTab>comparingInt(t -> t.row().ordinal())
                .thenComparing(CreativeModeTab::column);
    }

    public static List<Pair<CreativeModeTab, Integer>> tabsContaining(ItemStack stack) {
        return TABS_BY_ITEM.getOrDefault(stack.getItem(), List.of());
    }

    private static Comparator<ItemStack> itemSorter() {
        return (stack1, stack2) -> {
            Item item1 = stack1.getItem();
            Item item2 = stack2.getItem();
            if (item1 != item2) {
                List<Pair<CreativeModeTab, Integer>> tabList1 = tabsContaining(stack1);
                List<Pair<CreativeModeTab, Integer>> tabList2 = tabsContaining(stack2);
                if (tabList1 != tabList2) {
                    int size1 = tabList1.size();
                    int size2 = tabList2.size();
                    int minSize = Math.min(size1, size2);
                    for (int i = 0; i < minSize; i++) {
                        int cmp = CREATIVE_MODE_TAB_COMPARATOR.compare(tabList1.get(i).getFirst(), tabList2.get(i).getFirst());
                        if (cmp != 0) return cmp;
                    }

                    int sizeCompare = Integer.compare(size2, size1);
                    if (sizeCompare != 0) return sizeCompare;

                    for (int i = 0; i < minSize; i++) {
                        int cmp = Integer.compare(tabList1.get(i).getSecond(), tabList2.get(i).getSecond());
                        if (cmp != 0) return cmp;
                    }
                }

                return Integer.compare(Item.getId(item1), Item.getId(item2));
            }


            int countCmp = Integer.compare(stack2.getCount(), stack1.getCount());
            if (countCmp != 0) return countCmp;

            int durabilityCmp = Integer.compare(stack1.getDamageValue(), stack2.getDamageValue());
            if (durabilityCmp != 0) return durabilityCmp;

            return Integer.compare(ItemStack.hashItemAndComponents(stack1), ItemStack.hashItemAndComponents(stack2));
        };
    }

    public static long ticksToMs(double ticks) {
        return Math.round(ticks * 50D);
    }

    public static long secondsToMs(double seconds) {
        return Math.round(seconds * 1000D);
    }

    public static boolean teleportToAroundBlockPos(Mob entity, BlockPos targetPos) {
        RandomSource random = entity.getRandom();

        for (int attempt = 0; attempt < MAX_TELEPORT_ATTEMPTS; attempt++) {
            int xd = random.nextIntBetweenInclusive(-TELEPORT_HORIZONTAL_RANGE, TELEPORT_HORIZONTAL_RANGE);
            int zd = random.nextIntBetweenInclusive(-TELEPORT_HORIZONTAL_RANGE, TELEPORT_HORIZONTAL_RANGE);

            boolean sufficientlyDisplaced = Math.abs(xd) >= MIN_HORIZONTAL_DISPLACEMENT
                    || Math.abs(zd) >= MIN_HORIZONTAL_DISPLACEMENT;
            if (!sufficientlyDisplaced) continue;

            int yd = random.nextIntBetweenInclusive(-TELEPORT_VERTICAL_RANGE, TELEPORT_VERTICAL_RANGE);

            if (tryTeleportTo(entity, targetPos.offset(xd, yd, zd))) {
                return true;
            }
        }

        return false;
    }

    public static boolean tryTeleportTo(Mob entity, BlockPos pos) {
        if (!canTeleportTo(entity, pos)) return false;

        entity.snapTo(
                pos.getX() + 0.5,
                pos.getY(),
                pos.getZ() + 0.5,
                entity.getYRot(),
                entity.getXRot()
        );
        entity.getNavigation().stop();

        return true;
    }

    public static boolean canTeleportTo(Mob entity, BlockPos pos) {
        PathType pathType = WalkNodeEvaluator.getPathTypeStatic(entity, pos);
        if (pathType != PathType.WALKABLE) return false;

        if (entity.level().getBlockState(pos.below()).getBlock() instanceof LeavesBlock) return false;

        Vec3i displacement = pos.subtract(entity.blockPosition());
        AABB displacedBounds = entity.getBoundingBox().move(displacement.getX(), displacement.getY(), displacement.getZ());

        return entity.level().noCollision(entity, displacedBounds);
    }

    public static boolean isInSunlight(BlockPos pos, Level level) {
        return level.isBrightOutside() && level.getBrightness(LightLayer.SKY, pos) > 0;
    }

    public static Optional<BlockPos> extractTargetPosFromItem(HappyGhast ghast) {
        Level level = ghast.level();
        BlockPos pos = BlockPos.containing(ghast.getBoundingBox().getCenter());
        for (Entity entity : ghast.getPassengers()) {
            if (entity instanceof LivingEntity passenger) {
                Optional<BlockPos> targetPos = extractTargetPosFromEntity(passenger, level, pos);
                if (targetPos.isPresent()) return targetPos;
            }
        }
        return Optional.empty();

    }

    private static Optional<BlockPos> extractTargetPosFromEntity(LivingEntity driver, Level level, BlockPos pos) {
        Optional<BlockPos> mainHand = extractTargetPosFromItem(driver.getMainHandItem(), level, pos);
        return mainHand.isPresent() ? mainHand : extractTargetPosFromItem(driver.getOffhandItem(), level, pos);
    }

    public static Optional<BlockPos> extractTargetPosFromItem(ItemStack item, Level travelerLevel, BlockPos travelerPos) {
        LodestoneTracker tracker = item.get(DataComponents.LODESTONE_TRACKER);
        ResourceKey<Level> currentDimension = travelerLevel.dimension();
        if (tracker != null) {
            Optional<GlobalPos> target = tracker.target();
            if (target.isPresent()) {
                GlobalPos targetPos = target.get();
                if (targetPos.dimension().equals(currentDimension)) {
                    return extractTargetPosIfValid(targetPos.pos(), travelerPos, travelerLevel);
                }
            }
        }

        MapItemSavedData map = MapItem.getSavedData(item, travelerLevel);
        if (map == null || !map.dimension.equals(currentDimension)) return Optional.empty();

        int centerX = map.centerX;
        int centerZ = map.centerZ;
        int y = travelerPos.getY();
        int scaling = 1 << map.scale;

        BlockPos bestTarget = null;
        double bestDistSqr = Double.MAX_VALUE;

        for (MapDecoration decoration : map.getDecorations()) {
            if (PLAYER_MAP_DECORATIONS.contains(decoration.type())) continue;

            double worldX = centerX + (decoration.x() / 2.0) * scaling;
            double worldZ = centerZ + (decoration.y() / 2.0) * scaling;
            BlockPos decPos = new BlockPos(Mth.floor(worldX), y, Mth.floor(worldZ));

            double distSqr = decPos.distSqr(travelerPos);
            if (distSqr >= bestDistSqr) continue;

            Optional<BlockPos> travelPos = extractTargetPosIfValid(decPos, travelerPos, travelerLevel, distSqr);
            if (travelPos.isPresent()) {
                bestDistSqr = distSqr;
                bestTarget = travelPos.get();
            }
        }

        if (bestTarget != null) return Optional.of(bestTarget);

        return extractTargetPosIfValid(new BlockPos(centerX, y, centerZ), travelerPos, travelerLevel);
    }

    public static Optional<BlockPos> extractTargetPosIfValid(BlockPos pos, BlockPos travelerPos, Level travelerLevel) {
        return extractTargetPosIfValid(pos, travelerPos, travelerLevel, travelerPos.distSqr(pos));
    }

    private static Optional<BlockPos> extractTargetPosIfValid(BlockPos pos, BlockPos travelerPos, Level travelerLevel, double distSqr) {
        if (distSqr < HAPPY_GHAST_TRAVEL_DISTANCE_SQR) return Optional.empty();

        Vec3 direction = Vec3.atLowerCornerOf(pos.atY(travelerPos.getY()).subtract(travelerPos)).normalize();
        BlockPos scaledPos = BlockPos.containing(
                Vec3.atLowerCornerOf(travelerPos).add(direction.scale(HAPPY_GHAST_TRAVEL_DISTANCE))
        );

        return Optional.of(atHeight(scaledPos, travelerLevel, HAPPY_GHAST_CRUISING_HEIGHT));
    }

    public static BlockPos atHeight(BlockPos pos, Level level, int desiredHeight) {
        return level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, pos).above(desiredHeight);
    }

    public static int getHeight(BlockPos pos, Level level) {
        return level.getHeight(Heightmap.Types.MOTION_BLOCKING, pos);
    }

    public static <T> Codec<Optional<T>> optionalCodec(Codec<T> codec) {
        return codec.optionalFieldOf("").codec();
    }

    public static Vec3 randomUnitVec3(RandomSource random) {
        double x = random.nextGaussian();
        double y = random.nextGaussian();
        double z = random.nextGaussian();
        double len = Math.sqrt(x * x + y * y + z * z);
        return new Vec3(x / len, y / len, z / len);
    }

    public static void updraft(Level level, BlockPos origin, double radius, double height, double maxStrength) {
        Vec3 bottomCenter = Vec3.atBottomCenterOf(origin);
        double originY = bottomCenter.y;
        Vec3 lookTarget = bottomCenter.add(0, 1.1, 0);
        AABB area = new AABB(bottomCenter.subtract(radius, 0, radius), bottomCenter.add(radius, height, radius));
        level.getEntitiesOfClass(LivingEntity.class, area, e -> e.isFallFlying()
                        && hasLineOfSight(level, e, lookTarget))
                .forEach(entity -> {
                    double verticalDistance = Math.abs(entity.getBoundingBox().getCenter().y - originY);
                    double progress = Math.clamp(verticalDistance / height, 0D, 1D);
                    double target = Mth.lerp(progress, maxStrength, 0D);

                    Vec3 delta = entity.getDeltaMovement();
                    if (delta.y < target) {
                        double eased = Mth.lerp(0.2, delta.y, target);
                        entity.setDeltaMovement(delta.x, eased, delta.z);
                        entity.needsSync = true;
                    }
                });
    }

    public static void applySlowdown(Entity entity, double amount) {
        entity.setDeltaMovement(entity.getDeltaMovement().scale(amount));
        entity.needsSync = true;
    }

    public static boolean consumeGrass(LivingEntity entity) {
        if (!(entity.level() instanceof ServerLevel level)) return false;
        if (!entity.onGround()) return false;
        boolean canEatGrass = level.getGameRules().get(GameRules.MOB_GRIEFING);
        Block edibleGround = entity instanceof MushroomCow ? Blocks.MYCELIUM : Blocks.GRASS_BLOCK;
        BlockPos onPos = entity.getOnPos();
        for (BlockPos offset : GRASS_EATING_OFFSETS.get(entity.getDirection())) {
            if (consumeGrassAt(onPos.offset(offset), level, edibleGround, canEatGrass)) {
                return true;
            }
        }
        return false;
    }

    private static boolean consumeGrassAt(BlockPos pos, ServerLevel level, Block edibleGround, boolean canEatGrass) {
        BlockState state = level.getBlockState(pos);
        if (edibleGround == Blocks.GRASS_BLOCK && state.is(BlockTags.EDIBLE_FOR_SHEEP)) {
            if (canEatGrass) {
                level.destroyBlock(pos, false);
            }
            return true;
        }
        if (state.is(edibleGround)) {
            if (canEatGrass) {
                level.setBlockAndUpdate(pos, Blocks.DIRT.defaultBlockState());
            }
            return true;
        }
        return false;
    }

    public static <T extends Comparable<T>> int compareLists(List<T> a, List<T> b) {
        int minSize = Math.min(a.size(), b.size());

        for (int i = 0; i < minSize; i++) {
            int cmp = a.get(i).compareTo(b.get(i));
            if (cmp != 0) {
                return cmp;
            }
        }

        return Integer.compare(a.size(), b.size());
    }

    public static boolean isDragonAlive(ServerLevel level) {
        ServerLevel end = level.getServer().getLevel(Level.END);
        if (end == null) {
            return false;
        }
        EnderDragonFight fight = end.getDragonFight();
        return fight != null && fight.dragonUUID() != null;
    }

    public static <R extends T, T> Gatherer<T, Void, R> classFilter(Class<R> clazz) {
        return Gatherer.of((_, element, downstream) ->
                !clazz.isInstance(element) || downstream.push(clazz.cast(element))
        );
    }

    public static boolean suppressedByTranquilGlass(FinalizeSpawnEvent event) {
        Entity spawned = event.getEntity();
        BlockPos spawnPos = spawned.blockPosition();
        return spawned instanceof Enemy
                && event.getLevel() instanceof ServerLevel level
                && getPoiInRange(level, ModPoiTypes.TRANQUILGLASS.get(), spawnPos, TranquilglassBlock.getMaxRadius())
                .anyMatch(p -> {
                    int radius = TranquilglassBlock.getRadius(p, level);
                    return radius > 0 && p.distSqr(spawnPos) <= radius * radius;
                });
    }

    public static int toChunks(int blocks) {
        return Math.max(1, (blocks + 15) >> 4);
    }

    public static boolean isNearStructure(ServerLevel level, BlockPos pos, ResourceKey<Structure> structure, int radius) {
        return level.getChunkSource().getGenerator()
                .findNearestMapStructure(level,
                        HolderSet.direct(level.registryAccess().holderOrThrow(structure)),
                        pos, toChunks(radius), false) != null;
    }

    public static <T> Codec<Set<T>> setCodec(Codec<T> codec) {
        return codec.listOf().xmap(HashSet::new, s -> s.stream().toList());
    }

    public static void giveOrDrop(Player player, ItemStack item) {
        boolean isPlayerRemoved =
                player.isRemoved() && player.getRemovalReason() != Entity.RemovalReason.CHANGED_DIMENSION;
        boolean isPlayerDisconnected = false;

        if (player instanceof ServerPlayer serverPlayer) {
            isPlayerDisconnected = serverPlayer.hasDisconnected();
        }

        if (!isPlayerRemoved && !isPlayerDisconnected) {
            if (player instanceof ServerPlayer) {
                player.getInventory().placeItemBackInInventory(item, Prediction.SERVER_ONLY);
            }
        } else {
            player.drop(item, false, Prediction.SERVER_ONLY);
        }
    }

    public static void giveOrDrop(Player player, Iterable<ItemStack> stacks) {
        stacks.forEach(s -> giveOrDrop(player, s));
    }

    public CompletableFuture<Optional<List<ItemStack>>> sortedStacks(List<ItemStack> stacks) {
        return CompletableFuture
                .supplyAsync(() -> compress(new ArrayList<>(stacks)))
                .thenApplyAsync(compressed -> {
                    if (isAlreadySorted(compressed)) return Optional.empty();
                    compressed.sort(ITEMSTACK_COMPARATOR);
                    return Optional.of(compressed);
                });
    }

    private boolean isAlreadySorted(List<ItemStack> list) {
        for (int i = 0; i < list.size() - 1; i++) {
            if (ITEMSTACK_COMPARATOR.compare(list.get(i), list.get(i + 1)) > 0) return false;
        }
        return true;
    }


    public static boolean isNearWater(LevelReader level, BlockPos pos, BlockState state) {

        for(BlockPos blockPos : BlockPos.betweenClosed(pos.offset(-4, 0, -4), pos.offset(4, 1, 4))) {
            if (state.canBeHydrated(level, pos, level.getFluidState(blockPos))) {
                return true;
            }
        }

        return FarmlandWaterManager.hasBlockWaterTicket(level, pos);
    }


    public static void eatCheese(LivingEntity eater) {
        for (MobEffectInstance instance : new ArrayList<>(eater.getActiveEffects())) {
            Holder<MobEffect> effect = instance.getEffect();
            MobEffectCategory category = effect.value().getCategory();
            int duration = instance.getDuration();
            if (category == MobEffectCategory.NEUTRAL || duration < 0 || duration > 12000) continue;
            int newDuration = category == MobEffectCategory.HARMFUL ? duration / 2 : duration + 600;
            eater.forceAddEffect(new MobEffectInstance(effect, newDuration, instance.getAmplifier(), instance.isAmbient(),
                    instance.isVisible(), instance.showIcon()), eater);
        }
    }

    public static void setBlockNoUpdate(Level level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, Block.UPDATE_NONE);
    }

    public static void removeBlockNoUpdate(Level level, BlockPos pos) {
        setBlockNoUpdate(level, pos, Blocks.AIR.defaultBlockState());
    }


    public static BlockHitResult throughHit(BlockHitResult hit, BlockPos pos, Player player) {
        Vec3 entry = hit.getLocation();
        Vec3 far = entry.add(player.getViewVector(1.0F).scale(2.0));

        Optional<Vec3> exit = new AABB(pos).clip(far, entry);
        if (exit.isEmpty()) return hit;

        Vec3 mid = entry.add(exit.get()).scale(0.5);
        return new BlockHitResult(mid, hit.getDirection(), pos, true);
    }

    public static int redstoneSignal(double progress) {
        return Mth.lerpDiscrete((float) Math.clamp(progress, 0, 1), Redstone.SIGNAL_NONE, Redstone.SIGNAL_MAX);
    }


    public static void fancyTeleport(Entity entity, Vec3 targetPos, ServerLevel level, SoundEvent sound) {
        if (entity.level() instanceof ServerLevel originLevel) fancyTpEffects(entity, originLevel, sound);

        entity.teleportTo(level,
                targetPos.x,
                targetPos.y,
                targetPos.z, Set.of(),
                entity.getYRot(), entity.getXRot(), true
        );

        fancyTpEffects(entity, level, sound);
    }

    private static void fancyTpEffects(Entity entity, ServerLevel level, SoundEvent sound) {
        AABB box = entity.getBoundingBox();
        Vec3 center = box.getCenter();
        double volume = box.getXsize() * box.getYsize() * box.getZsize();
        int count = Math.clamp((int) (volume * 100), 20, 500);
        SoundHelper.sound(sound).sourceEntity(entity).play(level);
        level.sendParticles(
                ParticleTypes.PORTAL,
                center.x,
                center.y,
                center.z,
                count,
                box.getXsize() / 2, box.getYsize() / 2, box.getZsize() / 2,
                0.0
        );
    }


    public interface ArrowWithDisplayItem {
        ItemStack getDisplayItemStack();
    }


    public interface IOldPositionHandler {
        void eomc$updateOldPos();

        Vec3 eomc$getOldPos();
    }

    public interface SizedHealthHolder {
        void eomc$markHealthScaled();
    }

    public interface TintableEntity {
        int eomc$getTintColor();
    }

    public interface CubeMapAccessor {
        void eomc$reloadCustomTextures(TextureManager textureManager);

        boolean eomc$hasCustomTextures();
    }

    public interface BeaconAccessor {
        boolean eomc$isMaxLevel();
    }

    public interface DroplessExplosion {
        void eomc$setNoDrops(boolean noDrops);

        boolean eomc$hasNoDrops();
    }

    public interface BundleContentsAccessor {
        int eomc$getMaxCapacity();

        void eomc$setMaxCapacity(int maxCapacity);
    }

    public interface BundleContentsMutableAccessor {
        int eomc$getMaxCapacity();

        void eomc$setMaxCapacity(int maxCapacity);
    }


    public interface FoodRegenHandlerHolder {
        void eomc$setHandler(FoodRegenHandler handler);

        double eomc$getProgress();

        double eomc$getExhaustionProgress();
    }

    public record Crop(BlockPos pos, int age, int maxAge) {

        public static Crop of(Level level, BlockPos pos) {
            BlockState state = level.getBlockState(pos);
            if (!(state.getBlock() instanceof CropBlock cropBlock)) return null;
            return new Crop(pos, cropBlock.getAge(state), cropBlock.getMaxAge());
        }

        public static Set<Crop> update(Collection<Crop> crops, Level level) {
            return crops.stream()
                    .map(crop -> crop.update(level))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
        }

        public static Set<Crop> getHarvestable(Collection<Crop> crops) {
            return crops.stream().filter(Crop::isHarvestable).collect(Collectors.toSet());
        }

        public static Set<Crop> ofArea(Level level, BlockPos center, int radius) {
            Set<Crop> result = new HashSet<>();
            processCube(center, radius, (pos) -> {
                Crop crop = Crop.of(level, pos);
                if (crop != null) {
                    result.add(crop);
                }
            });
            return result;
        }


        public Crop update(Level level) {
            BlockState state = level.getBlockState(pos);
            if (!(state.getBlock() instanceof CropBlock cropBlock)) return null;

            int currentAge = cropBlock.getAge(state);
            int currentMaxAge = cropBlock.getMaxAge();
            if (currentAge == this.age && currentMaxAge == this.maxAge) return this;

            return new Crop(pos, currentAge, currentMaxAge);
        }

        public boolean isHarvestable() {
            return age >= maxAge;
        }

        public double growthProgress() {
            return maxAge > 0 ? (double) age / maxAge : 0D;
        }

    }

    public static class MC {

        public static Minecraft get() {
            return Minecraft.getInstance();
        }

        public static BlockPos getPos() {
            return Minecraft.getInstance().player.blockPosition();
        }

        public static Level getLevel() {
            return Minecraft.getInstance().level;
        }

        public static Player getPlayer() {
            return Minecraft.getInstance().player;
        }

    }








}
