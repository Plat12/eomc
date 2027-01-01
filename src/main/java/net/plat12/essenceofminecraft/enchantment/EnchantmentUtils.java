package net.plat12.essenceofminecraft.enchantment;

import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.data.component.components.itemstack.SerializableItemStack;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.enchantment.component.ModEnchantmentEffectComponents;
import net.plat12.essenceofminecraft.item.ModItems;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.ModUtils;
import net.plat12.essenceofminecraft.util.payload.ClientStorage;
import net.plat12.essenceofminecraft.util.payload.servertoclient.EnchantmentDiscoveryPacket;
import net.plat12.essenceofminecraft.util.savedata.DiscoveredEnchantmentsSaveData;

import javax.annotation.Nullable;
import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static net.minecraft.world.item.enchantment.EnchantmentHelper.runIterationOnItem;
import static net.plat12.essenceofminecraft.event.ModEvents.scheduleAction;
import static net.plat12.essenceofminecraft.util.ModUtils.*;

public class EnchantmentUtils {
    public static final double ENCHANTMENT_COST_VARIANCE = 0.5;
    public static final int PAGES_PER_ENCHANT_LEVEL = 3;
    public static final int BASELINE_ENCHANTABILITY = 10;
    public static final double MAX_POOL_PORTION_FOR_RANDOM_ENCHANTS = 0.75;

    public static final float RICOCHET_BASE_SPEED = 4.0f;
    public static final float RICOCHET_MAX_SPEED = 9.0f;
    public static final int RICOCHET_MAX_LEVEL = 3;
    public static final float RICOCHET_SPEED_PER_LEVEL =
            (RICOCHET_MAX_SPEED - RICOCHET_BASE_SPEED) / RICOCHET_MAX_LEVEL;
    public static final float RICOCHET_BASE_ACCURACY = 0.55f;
    public static final float RICOCHET_ACCURACY_PER_LEVEL = (1.0f - RICOCHET_BASE_ACCURACY) / RICOCHET_MAX_LEVEL;

    public static final int HOMING_MAX_LEVEL = 5;
    public static final int HOMING_BASE_RADIUS = 6;
    public static final int HOMING_RADIUS_PER_LEVEL = 4;
    public static final double HOMING_BASE_ACCURACY = 0.85;
    public static final double HOMING_MAX_ACCURACY = 1;
    public static final double HOMING_ACCURACY_PER_LEVEL =
            (HOMING_MAX_ACCURACY - HOMING_BASE_ACCURACY) / HOMING_MAX_LEVEL;

    public static final int RESTORATION_MAX_LEVEL = 5;
    public static final double MAX_EXTRA_REGEN_SPEED = 0.9;
    public static final double MAX_EXTRA_REGEN_PER_ITEM = MAX_EXTRA_REGEN_SPEED / 4D;
    public static final double EXTRA_REGEN_PER_LEVEL = MAX_EXTRA_REGEN_PER_ITEM / RESTORATION_MAX_LEVEL;

    public static final int EVASION_MAX_LEVEL = 5;
    public static final double EVASION_MAX_TOTAL_DODGE_CHANCE = 0.2;
    public static final double MAX_DODGE_CHANCE_PER_ITEM = EVASION_MAX_TOTAL_DODGE_CHANCE / 4D;
    public static final double EVASION_DODGE_CHANCE_PER_LEVEL = MAX_DODGE_CHANCE_PER_ITEM / EVASION_MAX_LEVEL;


    public static final double WEIGHT_SCALING_MULTIPLIER = 1000D;

    public static final int FRACTURE_MAX_LEVEL = 5;
    public static final double FRACTURE_MIN_CHANCE = 0.1;
    public static final double FRACTURE_MAX_CHANCE = 1;
    public static final int FRACTURE_AREA_SIDE_PIXELS = 2;
    public static final double FRACTURE_AREA_SIDE = FRACTURE_AREA_SIDE_PIXELS / 16D;
    public static final int FRACTURE_AREA_BOUND = 16 - FRACTURE_AREA_SIDE_PIXELS;


    public static final double OVERKILL_DURABILITY_PER_DAMAGE = 1;
    public static final int OVERKILL_DAMAGE_CAP = 48;



    public static NonNullList<ItemStack> getEssenceStacksFromXP(int xpPoints) {
        return getEssenceStacks(ModUtils.intRound(xpPoints * ModConfig.Crafting.Enchanting.XP_POINTS_TO_ESSENCE_MULT.get()));
    }

    public static NonNullList<ItemStack> getEssenceStacks(int essencePoints) {
        if (essencePoints <= 0) {
            return NonNullList.create();
        }

        Item essence = ModItems.MYSTIC_ESSENCE.get();
        int maxStackSize = essence.getDefaultMaxStackSize();

        int fullStacks = essencePoints / maxStackSize;
        int remainder = essencePoints % maxStackSize;
        boolean hasRemainder = remainder > 0;
        NonNullList<ItemStack> result = NonNullList.createWithCapacity(fullStacks + (hasRemainder ? 1 : 0));

        for (int i = 0; i < fullStacks; i++) {
            result.add(new ItemStack(essence, maxStackSize));
        }
        if (hasRemainder) {
            result.add(new ItemStack(essence, remainder));
        }
        return result;
    }

    public static NonNullList<ItemStack> getEssenceStacks(ItemStack stack, Level level, Predicate<Object2IntMap.Entry<Holder<Enchantment>>> filter) {
        if (stack.isEmpty() || !EnchantmentHelper.hasAnyEnchantments(stack)) return NonNullList.create();
        int essencePoints = Objects.requireNonNullElseGet(stack.get(ModDataComponents.ESSENCE_USED_TO_ENCHANT),
                () -> Stream.of(stack.get(DataComponents.STORED_ENCHANTMENTS), stack.get(DataComponents.ENCHANTMENTS))
                        .filter(Objects::nonNull)
                        .flatMap(enchantments -> enchantments.entrySet().stream())
                        .filter(filter)
                        .mapToInt(entry ->
                                getEssenceCost(entry.getKey().value(), entry.getIntValue(), level, false))
                        .sum());
        return essencePoints > 0 ? getEssenceStacks(ModUtils.intRound(
                essencePoints * doubleInRange(0.5, 1.0, level.getRandom())))
                : NonNullList.create();
    }


    public static int getEssenceValue(ItemStack stack) {
        if (stack.getItem() == ModItems.MYSTIC_ESSENCE.get()) {
            return stack.getCount();
        }
        return 0;
    }

    public static void applyEnchantments(ItemStack stack, Map<ResourceKey<Enchantment>, Integer> enchants, Level level) {
        if (enchants.isEmpty()) return;
        ItemEnchantments.Mutable itemEnchants = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        level.registryAccess().lookup(Registries.ENCHANTMENT).ifPresent(r ->
                enchants.forEach((enchant, enchantLevel) ->
                        r.get(enchant).ifPresent(
                                enchantHolder -> itemEnchants.upgrade(enchantHolder, enchantLevel))));

        EnchantmentHelper.setEnchantments(stack, itemEnchants.toImmutable());
    }


    public static void applyEnchantments(ItemStack stack, Map<Holder<Enchantment>, Integer> enchants) {
        if (enchants.isEmpty()) return;
        ItemEnchantments.Mutable itemEnchants = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        enchants.forEach(itemEnchants::set);
        EnchantmentHelper.setEnchantments(stack, itemEnchants.toImmutable());
    }

    public static Set<ResourceKey<Enchantment>> getEnchantments(ItemStack stack) {
        return Stream.of(stack.get(DataComponents.STORED_ENCHANTMENTS), stack.get(DataComponents.ENCHANTMENTS))
                .filter(Objects::nonNull)
                .flatMap(enchantments -> enchantments.entrySet().stream())
                .map(entry -> entry.getKey().keyOrNull())
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }


    public static boolean isEnchantableAndUnenchanted(ItemStack stack) {
        return !stack.is(Items.BOOK) &&
                stack.has(DataComponents.ENCHANTABLE)
                && !EnchantmentHelper.hasAnyEnchantments(stack);
    }

    public static boolean hasUndiscoveredEnchantments(ItemStack stack, Level level, Player player) {
        if (!EnchantmentHelper.hasAnyEnchantments(stack) || stack.has(ModDataComponents.WAS_RANDOMLY_ENCHANTED))
            return false;
        if (level instanceof ServerLevel serverLevel) {
            DiscoveredEnchantmentsSaveData data = DiscoveredEnchantmentsSaveData.getOrCreate(serverLevel);
            return getEnchantments(stack).stream().anyMatch(enchant ->
                    !data.hasDiscoveredEnchantment(player, enchant));
        }
        return hasUndiscoveredEnchantments(stack);
    }

    public static boolean hasUndiscoveredEnchantments(ItemStack stack) {
        if (!EnchantmentHelper.hasAnyEnchantments(stack) || MC.getPlayer() == null)
            return false;
        return getEnchantments(stack).stream().anyMatch(enchant ->
                !ClientStorage.isEnchantmentDiscovered(enchant));
    }

    public static void discoverEnchantments(Level level, Player player,
                                            List<ResourceKey<Enchantment>> enchantments) {
        if (level instanceof ServerLevel serverLevel) {
            DiscoveredEnchantmentsSaveData.getOrCreate(serverLevel).discoverEnchantments(player, enchantments, serverLevel);
        }
        if (player instanceof ServerPlayer serverPlayer) {
            PacketDistributor.sendToPlayer(serverPlayer, new EnchantmentDiscoveryPacket(enchantments));
        } else {
            ClientStorage.discoverEnchantments(enchantments);
        }
    }

    public static void discoverEnchantments(Level level, Player player, ItemStack stack) {
        discoverEnchantments(level, player, new ArrayList<>(getEnchantments(stack)));
    }



    public static Optional<Enchantment> getEnchantmentFromKey(ResourceKey<Enchantment> enchantment, Level level) {
        return level.registryAccess().lookup(Registries.ENCHANTMENT)
                .flatMap(r -> r.get(enchantment))
                .map(Holder.Reference::value);
    }

    public static Optional<ResourceKey<Enchantment>> getKeyFromEnchantment(Enchantment enchantment, Level level) {
        return level.registryAccess().lookup(Registries.ENCHANTMENT)
                .flatMap(registry -> registry.getResourceKey(enchantment));
    }

    public static boolean canApplyEnchantmentToStack(ItemStack stack, ResourceKey<Enchantment> enchantment, Level level) {
        if (!stack.has(DataComponents.ENCHANTABLE)) return false;
        return getEnchantmentFromKey(enchantment,
                level).map(e -> e.isSupportedItem(stack))
                .orElse(false);
    }

    public static boolean persistsOnDeath(ItemStack stack) {
        return EnchantmentHelper.has(stack, ModEnchantmentEffectComponents.PERSIST_ON_DEATH.get());
    }

    public static Float getEnchantmentComponentValue(
            ItemStack stack,
            DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>> componentType,
            Level level) {

        if (stack.isEmpty()) return null;

        float[] total = {0f};
        boolean[] found = {false};

        runIterationOnItem(stack, (enchantmentHolder, enchantmentLevel) -> {
            List<ConditionalEffect<EnchantmentValueEffect>> effects =
                    enchantmentHolder.value().effects().get(componentType);

            if (effects == null) return;

            found[0] = true;
            total[0] += effects.stream()
                    .map(e -> e.effect().process(enchantmentLevel, level.getRandom(), 0))
                    .reduce(0f, Float::sum);
        });

        return found[0] ? total[0] : null;
    }

    public static Float getEnchantmentComponentValue(
            LivingEntity entity,
            DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>> componentType) {

        Level level = entity.level();
        float[] total = {0f};
        boolean[] found = {false};
        RandomSource random = level.getRandom();
        for (EquipmentSlot slot : EquipmentSlot.VALUES) {
            ItemStack stack = entity.getItemBySlot(slot);
            if (stack.isEmpty()) continue;

            runIterationOnItem(stack, (enchantmentHolder, enchantmentLevel) -> {
                Enchantment enchantment = enchantmentHolder.value();
                if (!enchantment.matchingSlot(slot)) return;

                List<ConditionalEffect<EnchantmentValueEffect>> effects =
                        enchantment.effects().get(componentType);
                if (effects == null) return;

                found[0] = true;
                total[0] += effects.stream()
                        .map(e -> e.effect().process(enchantmentLevel, random, 0))
                        .reduce(0f, Float::sum);
            });
        }

        return found[0] ? total[0] : null;
    }

    public static int getEssenceCost(Enchantment enchantment, int enchantmentLevel, Level level, boolean randomized) {
        double costXP = (enchantment.getMinCost(enchantmentLevel) + enchantment.getMaxCost(enchantmentLevel)) / 2D;
        if (isTreasure(enchantment, level)) {
            costXP *= ModConfig.Crafting.Enchanting.TREASURE_COST_MULT.get();
        }
        if (randomized) {
            costXP -= level.getRandom().nextDouble() * ModConfig.Crafting.Enchanting.MAX_RANDOMIZED_DISCOUNT.get() * costXP;
        }
        return ModUtils.intRound(costXP * ModConfig.Crafting.Enchanting.LEVEL_TO_ESSENCE_MULT.get());
    }

    public static boolean isTreasure(Enchantment enchantment, Level level) {
        return is(enchantment, EnchantmentTags.TREASURE, level);
    }

    public static boolean is(Enchantment enchant, TagKey<Enchantment> tag, Level level) {
        if (enchant == null || tag == null || level == null) {
            return false;
        }
        return toHolder(enchant, level).is(tag);
    }

    public static int getMinCost(Enchantment enchantment) {
        return enchantment.getMinCost(1);
    }

    public static int getMaxCost(Enchantment enchantment) {
        return enchantment.getMaxCost(enchantment.getMaxLevel());
    }

    public static double getAverageWorth(Enchantment enchantment) {
        return (getMinCost(enchantment) + getMaxCost(enchantment)) / 2D;
    }


    public static boolean isCurse(Enchantment enchantment, Level level) {
        return is(enchantment, EnchantmentTags.CURSE, level);
    }

    public static int getEssenceCost(ResourceKey<Enchantment> enchantment, int enchantmentLevel, Level level, boolean randomized) {
        return enchantmentLevel
                <= 0 ? 0 : getEssenceCost(Objects.requireNonNull(getEnchantmentFromKey(enchantment, level).orElse(null)),
                enchantmentLevel, level, randomized);

    }

    public static int getPageCount(ItemStack stack) {
        return Stream.of(stack.get(DataComponents.STORED_ENCHANTMENTS),
                        stack.get(DataComponents.ENCHANTMENTS))
                .filter(Objects::nonNull)
                .flatMap(enchantments -> enchantments.entrySet().stream())
                .map(entry -> entry.getIntValue() * PAGES_PER_ENCHANT_LEVEL)
                .reduce(0, Integer::sum);
    }

    public static Map<Holder<Enchantment>, Integer> getEnchantmentsWithLevels(ItemStack stack) {
        return Stream.of(stack.getOrDefault(EnchantmentHelper.getComponentType(stack), ItemEnchantments.EMPTY))
                .flatMap(enchantments -> enchantments.entrySet().stream())
                .collect(Collectors.toMap(Map.Entry::getKey, Object2IntMap.Entry::getIntValue));
    }

    public static double getBookLibraryLevels(ItemStack book) {
        return getEnchantmentsWithLevels(book).entrySet().stream()
                .mapToDouble(entry -> getLibraryLevels(entry.getKey(), entry.getValue()))
                .sum();
    }




    public static double getLibraryLevels(Holder<Enchantment> enchantmentHolder, int level) {
        return getLibraryLevels(level, enchantmentHolder.value().getMaxLevel(), getMultiplier(enchantmentHolder));
    }

    public static double getMultiplier(Holder<Enchantment> enchantmentHolder) {
        return enchantmentHolder.is(EnchantmentTags.CURSE) ? ModConfig.Crafting.Enchanting.Table.CURSE_MULT.get()
                : enchantmentHolder.is(EnchantmentTags.TREASURE) ? ModConfig.Crafting.Enchanting.Table.TREASURE_MULT.get()
                : 1D;
    }

    public static double getLibraryLevels(int level, int maxLevel, double multiplier) {
        return (level * multiplier) / maxLevel;
    }


    public static Comparator<Holder<Enchantment>> enchantmentSorter(Function<Holder<Enchantment>, Integer> levelGetter) {
        return (holder1, holder2) -> {
            Enchantment ench1 = holder1.value();
            Enchantment ench2 = holder2.value();

            int type1 = getEnchantmentType(holder1);
            int type2 = getEnchantmentType(holder2);
            if (type1 != type2) {
                return Integer.compare(type1, type2);
            }

            int level1 = levelGetter.apply(holder1);
            int level2 = levelGetter.apply(holder2);
            int levelCompare = Integer.compare(level2, level1);
            if (levelCompare != 0) {
                return levelCompare;
            }

            int weightCompare = Integer.compare(ench1.getWeight(), ench2.getWeight());
            if (weightCompare != 0) {
                return weightCompare;
            }

            int minCostCompare = Integer.compare(ench2.getMinCost(level1), ench1.getMinCost(level2));
            if (minCostCompare != 0) {
                return minCostCompare;
            }

            int maxCostCompare = Integer.compare(ench2.getMaxCost(level1), ench1.getMaxCost(level2));
            if (maxCostCompare != 0) {
                return maxCostCompare;
            }

            int anvilCostCompare = Integer.compare(ench2.getAnvilCost(), ench1.getAnvilCost());
            if (anvilCostCompare != 0) {
                return anvilCostCompare;
            }


            String name1 = Enchantment.getFullname(holder1, level1).getString();
            String name2 = Enchantment.getFullname(holder2, level2).getString();
            return name1.compareTo(name2);
        };
    }

    public static List<Holder<Enchantment>> sortTooltipEnchantments(Object2IntMap<Holder<Enchantment>> enchantmentLevels) {
        return enchantmentLevels.keySet().stream().sorted(enchantmentSorter(enchantmentLevels::getInt)).collect(Collectors.toList());
    }

    public static void removeEnchantments(ItemStack stack, Predicate<Map.Entry<Holder<Enchantment>, Integer>> removeIf) {
        Map<Holder<Enchantment>, Integer> cleansedEnchants = getEnchantmentsWithLevels(stack).entrySet().stream()
                .filter(removeIf.negate()).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        if (cleansedEnchants.isEmpty()) {
            stack.remove(EnchantmentHelper.getComponentType(stack));
        } else {
            applyEnchantments(stack, cleansedEnchants);
        }
    }


    private static int getEnchantmentType(Holder<Enchantment> holder) {
        if (holder.is(EnchantmentTags.CURSE)) {
            return 2;
        } else if (holder.is(EnchantmentTags.TREASURE)) {
            return 0;
        } else {
            return 1;
        }
    }


    public static int getScaledWeight(Holder<Enchantment> enchant) {
        return getScaledWeight(enchant.value(), enchant.is(EnchantmentTags.TREASURE));
    }

    public static int getScaledWeight(Enchantment enchantment, boolean treasure) {
        double weight = enchantment.getWeight() * WEIGHT_SCALING_MULTIPLIER;
        if (treasure) {
            weight *= ModConfig.Crafting.Enchanting.TREASURE_WEIGHT_MULT.get();
        }
        return (int) Math.ceil(weight);
    }


    public static List<ResourceKey<Enchantment>> getDiscoveredEnchantments(Player player, Level level) {
        if (level instanceof ServerLevel serverLevel) {
            return DiscoveredEnchantmentsSaveData.getOrCreate(serverLevel).getDiscoveredEnchantments(player);
        } else {
            return ClientStorage.getDiscoveredEnchantments();
        }
    }

    public static Holder<Enchantment> toHolder(Enchantment enchantment, Level level) {
        return ModUtils.toHolder(enchantment, Registries.ENCHANTMENT, level);
    }

    public static boolean areCompatible(Enchantment enchantment1, Enchantment enchantment2, Level level) {
        return Enchantment.areCompatible(toHolder(enchantment1, level), toHolder(enchantment2, level));
    }

    public static Map<ResourceKey<Enchantment>, Integer> getRandomEnchantments(Level level, ItemStack receivingStack, int count, long seed) {

        List<Holder.Reference<Enchantment>> pool = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).listElements()
                .filter(e -> !e.is(EnchantmentTags.CURSE)
                        && e.value().isSupportedItem(receivingStack))
                .toList();

        if (pool.isEmpty()) return Map.of();

        Random random = new Random(seed);
        Map<ResourceKey<Enchantment>, Integer> result = new HashMap<>();

        double enchantabilityScale = (double) getItemEnchantability(receivingStack) / BASELINE_ENCHANTABILITY;
        double enchantabilitySqrt = Math.sqrt(enchantabilityScale);
        count = Math.toIntExact(Math.min(count, Math.round(pool.size() * MAX_POOL_PORTION_FOR_RANDOM_ENCHANTS)));

        for (int i = 0; i < count && !pool.isEmpty(); i++) {
            Map<Holder.Reference<Enchantment>, Double> scaledWeights = new HashMap<>();
            double totalWeight = 0;

            for (Holder.Reference<Enchantment> e : pool) {
                int baseWeight = EnchantmentUtils.getScaledWeight(e.value(), e.is(EnchantmentTags.TREASURE));

                double scaledWeight = Math.pow(baseWeight, Math.min(1.5, 1 / enchantabilitySqrt));

                scaledWeights.put(e, scaledWeight);
                totalWeight += scaledWeight;
            }

            double roll = random.nextDouble() * totalWeight;
            double cumulative = 0;
            Holder.Reference<Enchantment> chosen = null;
            for (Holder.Reference<Enchantment> e : pool) {
                cumulative += scaledWeights.get(e);
                if (roll < cumulative) {
                    chosen = e;
                    break;
                }
            }
            if (chosen == null) continue;
            Enchantment chosenEnchant = chosen.value();
            int min = chosenEnchant.getMinLevel();
            int range = chosenEnchant.getMaxLevel() - min + 1;
            int levelChoice;
            if (range != 1) {
                double scaledRandom = Math.pow(random.nextDouble(), 1.2 / enchantabilityScale);
                levelChoice = min + (int) (scaledRandom * range);
            } else {
                levelChoice = min;
            }

            result.put(chosen.key(), levelChoice);



            Holder.Reference<Enchantment> finalChosen = chosen;
            pool = pool.stream().filter(e -> !e.equals(finalChosen)
                    && Enchantment.areCompatible(e, finalChosen)).toList();
        }

        return result;
    }

    public static List<ResourceKey<Enchantment>> getCompatibleDiscoveredEnchantments(Player player, Level level, ItemStack receivingStack, int count, Predicate<Holder<Enchantment>> filter) {
        return getDiscoveredEnchantments(player, level).stream()
                .filter(e -> EnchantmentUtils.getEnchantmentFromKey(e, level)
                        .map(enchant -> filter.test(toHolder(enchant, level))
                                && enchant.isSupportedItem(receivingStack)).orElse(false))
                .limit(count)
                .toList();
    }

    public static int getItemEnchantability(ItemStack stack) {
        Enchantable enchantable = stack.get(DataComponents.ENCHANTABLE);
        return enchantable != null ? enchantable.value() : 1;
    }


    public static ProjectileDeflection getDeflection(Entity entity) {
        if (!(entity instanceof LivingEntity deflector)) return ProjectileDeflection.REVERSE;
        ItemStack blockingStack = deflector.getItemBlockingWith();
        if (blockingStack == null
                || !EnchantmentHelper.has(blockingStack,
                ModEnchantmentEffectComponents.RICOCHET_POWER.get())) {
            return ProjectileDeflection.REVERSE;
        }

        Float power = getEnchantmentComponentValue(blockingStack, ModEnchantmentEffectComponents.RICOCHET_POWER.get(),
                deflector.level());

        return power != null ? ricochet(power) : ProjectileDeflection.REVERSE;

    }

    public static ProjectileDeflection ricochet(float level) {
        return (projectile, deflector, random, vanillaPower) -> {
            Entity owner = projectile.getOwner();
            if (owner == null || owner.equals(deflector)) {
                ProjectileDeflection.REVERSE.deflect(projectile, deflector, random, vanillaPower);
                return;
            }
            projectile.setOwner(deflector);
            if (deflector instanceof ServerPlayer) {
                projectile.getPersistentData().store("RicochetDeflector", UUIDUtil.CODEC, deflector.getUUID());
            } else {
                projectile.getPersistentData().remove("RicochetDeflector");
            }

            Vec3 projectilePos = projectile.position();
            Vec3 ownerPos = owner.position().add(0, owner.getEyeHeight() * 0.8, 0);

            float ricochetSpeed = RICOCHET_BASE_SPEED + (level - 1.0f) * RICOCHET_SPEED_PER_LEVEL;
            float accuracy = RICOCHET_BASE_ACCURACY + (level - 1.0f) * RICOCHET_ACCURACY_PER_LEVEL;


            Vec3 direction;
            if (!projectile.isNoGravity()) {
                double deltaX = ownerPos.x - projectilePos.x;
                double deltaY = ownerPos.y - projectilePos.y;
                double deltaZ = ownerPos.z - projectilePos.z;
                double horizontalDistance = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
                double adjustedY = deltaY + horizontalDistance * 0.2;
                direction = new Vec3(deltaX, adjustedY, deltaZ).normalize();
            } else {
                direction = ownerPos.subtract(projectilePos).normalize();
            }

            double spread = 0.1 * (1.0 - accuracy);
            Vec3 randomizedDirection = new Vec3(
                    direction.x + (random.nextGaussian() * spread),
                    direction.y + (random.nextGaussian() * spread),
                    direction.z + (random.nextGaussian() * spread)
            ).normalize();

            Vec3 newVelocity = randomizedDirection.scale(ricochetSpeed);

            projectile.setDeltaMovement(newVelocity);
            projectile.needsSync = true;

            double horizontalDistance = newVelocity.horizontalDistance();
            float yaw = (float) (Mth.atan2(newVelocity.x, newVelocity.z) * (double) 180.0F / (double) (float) Math.PI);
            float pitch = (float) (Mth.atan2(newVelocity.y, horizontalDistance) * (double) 180.0F
                    / (double) (float) Math.PI);

            projectile.setYRot(yaw);
            projectile.setXRot(pitch);
            projectile.yRotO = projectile.getYRot();
            projectile.xRotO = projectile.getXRot();

        };
    }

    public static int getHomingPriority(LivingEntity target, @Nullable Entity shooter) {
        if (target.equals(shooter)
                || target instanceof TamableAnimal tamable
                && shooter != null
                && Objects.equals(tamable.getOwner(), shooter)) return -1;
        // targets in combat with the owner have the highest priority
        if ((shooter instanceof LivingEntity owner
                && (target.equals((owner.getLastAttacker())) || owner.equals(target.getLastAttacker())))) {
            return 2;
        }

        boolean targetIsEnemy = target instanceof Enemy;

        // targets that are in combat with the owner but aren't their main aggressor follow
        if ((targetIsEnemy && target instanceof Mob mob && Objects.equals(mob.getTarget(), shooter))) {
            return 1;
        }
        // potentially hostile targets are last
        if ((shooter instanceof Player && targetIsEnemy && !(target instanceof NeutralMob)) || (target instanceof Player
                && shooter instanceof Enemy)) {
            return 0;
        }

        // anything else isn't a valid target
        return -1;
    }

    public static LivingEntity getHomingTarget(List<LivingEntity> potentialTargets, AbstractArrow arrow) {
        Entity owner = arrow.getOwner();
        Vec3 ownerPos = owner != null ? owner.position() : arrow.position();

        LivingEntity bestTarget = potentialTargets.stream()
                .max(Comparator.comparingInt((LivingEntity e) -> getHomingPriority(e, owner))
                        .thenComparing(e -> -ownerPos.distanceToSqr(e.position())))
                .orElse(null);

        return bestTarget != null && getHomingPriority(bestTarget, owner) >= 0 ? bestTarget : null;
    }

    public static Map<Enchantment, Set<Item>> getEnchantmentsForDisplay(Player player) {
        Level level = player.level();
        List<ResourceKey<Enchantment>> enchants = player.isCreative() ?
                level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).registryKeySet().stream().toList()
                : getDiscoveredEnchantments(player, level);
        return enchants.stream()
                .map(k -> EnchantmentUtils.getEnchantmentFromKey(k, level).orElse(null))
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(
                        Function.identity(),
                        e -> e.getSupportedItems().stream()
                                .map(Holder::value)
                                .collect(Collectors.toSet())
                ));
    }


    public static boolean canBeDisenchanted(ItemStack stack) {
        ItemEnchantments enchants = stack.get(EnchantmentHelper.getComponentType(stack));
        return enchants != null && (enchants.entrySet().stream()
                .anyMatch(entry -> !entry.getKey().is(EnchantmentTags.CURSE)));
    }


    public static int getMaximumEnchantsPossible(Level level) {
        Map<Item, Set<Enchantment>> itemEnchants = new HashMap<>();
        int maxCount = 0;

        for (Enchantment enchantment : getAll(level, Registries.ENCHANTMENT).toList()) {
            for (Holder<Item> itemHolder : enchantment.getSupportedItems()) {
                Set<Enchantment> enchants = itemEnchants.computeIfAbsent(itemHolder.value(), k -> new HashSet<>());
                enchants.add(enchantment);
                maxCount = Math.max(maxCount, enchants.size());
            }
        }

        return maxCount;
    }

    public static int getHighestEnchantMaxLevel(Level level) {
        return getAll(level, Registries.ENCHANTMENT).max(Comparator.comparingInt(Enchantment::getMaxLevel))
                .map(Enchantment::getMaxLevel).orElse(1);
    }

    public static ItemStack toScrap(ItemStack stack) {
        ItemStack scrap = new ItemStack(ModItems.REVENANT_SCRAP.get());
        stack.setDamageValue(0);
        scrap.set(ModDataComponents.STORED_ITEM, new SerializableItemStack(stack));
        return scrap;
    }


    public static boolean containsEqualEnchantAtLesserOrEqualLevel(Map<Holder<Enchantment>, Integer> enchants,
                                                                   Map.Entry<Holder<Enchantment>, Integer> enchantToCheck) {
        Integer existingLevel = enchants.get(enchantToCheck.getKey());
        return existingLevel != null && (int) enchantToCheck.getValue() >= existingLevel;
    }

    public static void addEnchantment(ItemEnchantments.Mutable enchantments, Holder<Enchantment> enchant, int level) {
        int currentLevel = enchantments.getLevel(enchant);
        if (currentLevel <= 0 || level > currentLevel) {
            enchantments.set(enchant, level);
            return;
        }
        if (level == currentLevel) {
            enchantments.set(enchant, Math.min(level + 1, Math.max(enchant.value().getMaxLevel(), level)));
        }
    }

    public static int getBundleCapacity(ItemStack bundle, Level level) {
        Float multiplier = getEnchantmentComponentValue(bundle, ModEnchantmentEffectComponents.BUNDLE_CAPACITY_MULTIPLIER.get(), level);
        return ModUtils.intRound(64 * (1.0f + (multiplier == null ? 0.0f : multiplier)));
    }

    public static void leftClickFracture(PlayerInteractEvent.LeftClickBlock event) {
        if (event.getAction() != PlayerInteractEvent.LeftClickBlock.Action.START
                || event.getHand() != InteractionHand.MAIN_HAND) return;
        Player player = event.getEntity();
        if (!(player.level() instanceof ServerLevel level) || player.getAttackStrengthScale(0.0f) < 1.0f) return;
        ItemStack stack = player.getItemInHand(InteractionHand.MAIN_HAND);
        if (stack.isEmpty()) return;
        Vec3 start = player.getEyePosition();
        Vec3 end = start.add(player.getLookAngle().scale(player.getAttributeValue(Attributes.BLOCK_INTERACTION_RANGE)));
        BlockPos pos = event.getPos();
        BlockHitResult result = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, player));
        if (hitFracture(level, result, pos, stack, player)) {
            breakFracture(level, pos, player, stack, result);
        }
    }

    private static void breakFracture(ServerLevel level, BlockPos pos, Player player, ItemStack stack, BlockHitResult result) {
        Vec3 hit = result.getLocation();
        SoundHelper.sound(ModSounds.FRACTURE).at(hit).withSource(SoundSource.PLAYERS).withPitch(0.5f, 1.3f).play(level);
        BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1)).forEach(p -> {
            BlockPos checkPos = p.immutable();
            scheduleAction(level, checkPos.distManhattan(pos) * 2, () -> {
                BlockState checkState = level.getBlockState(checkPos);
                if (player instanceof ServerPlayer serverPlayer && player.getMainHandItem() == stack
                        && player.mayBuild() && level.mayInteract(player, checkPos)
                        && stack.isCorrectToolForDrops(checkState)
                        && checkState.canHarvestBlock(level, checkPos, player)
                        && serverPlayer.gameMode.destroyBlock(checkPos)) {
                    serverPlayer.connection.send(new ClientboundLevelEventPacket(
                            LevelEvent.PARTICLES_DESTROY_BLOCK, checkPos, Block.getId(checkState), false));
                }
            });
        });

    }

    public static boolean hitFracture(Level level, BlockHitResult result, BlockPos pos, ItemStack stack, Player player) {
        Direction face = result.getDirection();
        return getFractureArea(level, pos, face, stack, player).map(fracture -> {
            Vec3 a = fracture.getFirst();
            Vec3 b = fracture.getSecond();
            Vec3 hit = result.getLocation();


            boolean inX = hit.x >= Math.min(a.x, b.x) && hit.x <= Math.max(a.x, b.x);
            boolean inY = hit.y >= Math.min(a.y, b.y) && hit.y <= Math.max(a.y, b.y);
            boolean inZ = hit.z >= Math.min(a.z, b.z) && hit.z <= Math.max(a.z, b.z);

            return switch (face.getAxis()) {
                case X -> inY && inZ;
                case Y -> inX && inZ;
                case Z -> inX && inY;
            };
        }).orElse(false);
    }

    public static Optional<Pair<Vec3, Vec3>> getFractureArea(Level level, BlockPos pos, Direction face, ItemStack stack, Player player) {
        Float fractureLevel = getEnchantmentComponentValue(stack, ModEnchantmentEffectComponents.FRACTURE_POWER.get(), level);
        if (fractureLevel == null) return Optional.empty();
        BlockState state = level.getBlockState(pos);
        if (!stack.isCorrectToolForDrops(state) || !(state.canHarvestBlock(level, pos, player))
                || !state.isFaceSturdy(level, pos, face) && !state.is(BlockTags.LEAVES))
            return Optional.empty();
        Random random = new Random(fractureSeed(pos, state, face));
        double chance = Mth.lerp(
                (fractureLevel - 1) / (FRACTURE_MAX_LEVEL - 1), FRACTURE_MIN_CHANCE, FRACTURE_MAX_CHANCE);
        if (random.nextDouble() > chance) return Optional.empty();

        double hLower = (random.nextInt(FRACTURE_AREA_BOUND) - 8) / 16D;
        double vLower = (random.nextInt(FRACTURE_AREA_BOUND) - 8) / 16D;

        boolean isVerticalFace = face.getAxis().isVertical();
        Vec3 horizontalVector = (isVerticalFace ? Direction.EAST : face.getClockWise(Direction.Axis.Y)).getUnitVec3();
        Vec3 verticalVector = (isVerticalFace ? Direction.SOUTH : Direction.UP).getUnitVec3();


        Vec3 base = Vec3.atCenterOf(pos).add(face.getUnitVec3().scale(0.5));

        Vec3 lowerCorner = base
                .add(horizontalVector.scale(hLower))
                .add(verticalVector.scale(vLower));
        Vec3 upperCorner = base
                .add(horizontalVector.scale(hLower + FRACTURE_AREA_SIDE))
                .add(verticalVector.scale(vLower + FRACTURE_AREA_SIDE));

        return Optional.of(Pair.of(lowerCorner, upperCorner));
    }


    public static long fractureSeed(BlockPos pos, BlockState state, Direction face) {
        long seed = pos.getX();
        seed = fmix64(seed + 0x9e3779b97f4a7c15L);

        seed ^= fmix64(pos.getY() + seed);
        seed ^= fmix64(pos.getZ() + seed);

        seed ^= fmix64((long) Block.getId(state) + seed);

        seed ^= fmix64(((long) face.ordinal() << 32) + seed);

        return fmix64(seed);
    }




}

