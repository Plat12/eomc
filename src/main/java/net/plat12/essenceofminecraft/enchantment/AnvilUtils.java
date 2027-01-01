package net.plat12.essenceofminecraft.enchantment;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.*;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.data.gen.tag.ModTags;
import net.plat12.essenceofminecraft.gui.menu.CustomAnvilMenu;

import java.util.*;

import static net.plat12.essenceofminecraft.util.ModUtils.*;

public class AnvilUtils {
    // anvil constants
    public static final double REPAIR_SCALING_THRESHOLD = 4.0;
    public static final double MIN_REPAIR_EFFICIENCY = 0.05;
    private static final double BASE_ENCHANTABILITY_RATIO_TO_HAMMERBLEND = 1.5;
    private static final double REPAIR_EFFICIENCY_DECAY_RATE = 0.5D;
    private static final Comparator<ItemStack> FUSE_PRIORITY = Comparator
            .comparingDouble(AnvilUtils::getItemCost)
            .thenComparingInt(s -> s.getMaxDamage() - s.getDamageValue())
            .thenComparing(s -> s.has(DataComponents.CUSTOM_NAME))
            .thenComparingInt(ItemStack::hashItemAndComponents);


    public static boolean isPerfected(ItemStack stack, ItemStack previousStack) {
        Map<Holder<Enchantment>, Integer> enchants = EnchantmentUtils.getEnchantmentsWithLevels(stack);
        if (enchants.isEmpty()) return false;
        for (Map.Entry<Holder<Enchantment>, Integer> enchant : EnchantmentUtils.getEnchantmentsWithLevels(previousStack).entrySet()) {
            Holder<Enchantment> holder = enchant.getKey();
            int level = enchant.getValue();
            if (level >= holder.value().getMaxLevel() && enchants.getOrDefault(holder, -1) > level) {
                return true;
            }
        }
        return false;
    }

    public static boolean canBePerfected(ItemStack stack) {
        int maxPerfected = ModConfig.Crafting.Anvil.MAX_PERFECTED_ENCHANTS.getAsInt();
        int maxPerfectedLevel = ModConfig.Crafting.Anvil.MAX_PERFECTED_LEVEL.getAsInt();
        if (maxPerfectedLevel <= 0 || maxPerfected <= 0) return false;

        Map<Holder<Enchantment>, Integer> enchantments = EnchantmentUtils.getEnchantmentsWithLevels(stack);
        if (enchantments.isEmpty()) return false;

        int perfectedTotal = countPerfected(enchantments);
        for (Map.Entry<Holder<Enchantment>, Integer> entry : enchantments.entrySet()) {
            if (isEligibleForPerfecting(entry.getKey(), entry.getValue(), perfectedTotal, maxPerfected, maxPerfectedLevel)) {
                return true;
            }
        }
        return false;
    }

    public static boolean canBePerfected(ItemStack stack, Holder<Enchantment> enchantment) {
        int maxPerfected = ModConfig.Crafting.Anvil.MAX_PERFECTED_ENCHANTS.getAsInt();
        int maxPerfectedLevel = ModConfig.Crafting.Anvil.MAX_PERFECTED_LEVEL.getAsInt();
        if (maxPerfectedLevel <= 0 || maxPerfected <= 0) return false;

        Map<Holder<Enchantment>, Integer> enchantments = EnchantmentUtils.getEnchantmentsWithLevels(stack);
        Integer level = enchantments.get(enchantment);
        if (level == null) return false;

        return isEligibleForPerfecting(enchantment, level, countPerfected(enchantments), maxPerfected, maxPerfectedLevel);
    }

    private static int countPerfected(Map<Holder<Enchantment>, Integer> enchantments) {
        int count = 0;
        for (Map.Entry<Holder<Enchantment>, Integer> entry : enchantments.entrySet()) {
            int maxLevel = entry.getKey().value().getMaxLevel();
            if (maxLevel > 1 && entry.getValue() > maxLevel) count++;
        }
        return count;
    }

    private static boolean isEligibleForPerfecting(Holder<Enchantment> enchant, int level, int perfectedTotal,
                                                   int maxPerfected, int maxPerfectedLevel) {
        if (enchant.is(ModTags.Enchantments.UNPERFECTABLE)) return false;
        int maxLevel = enchant.value().getMaxLevel();
        if (maxLevel < 2 || level < maxLevel || level - maxLevel >= maxPerfectedLevel) return false;

        return perfectedTotal - (level > maxLevel ? 1 : 0) < maxPerfected;
    }

    public static ItemStack tryPerfect(ItemStack stack, Holder<Enchantment> enchantment) {
        if (!canBePerfected(stack, enchantment)) return null;
        ItemStack result = stack.copy();
        ItemEnchantments.Mutable mutableEnchants = new ItemEnchantments.Mutable(EnchantmentHelper.getEnchantmentsForCrafting(stack));
        mutableEnchants.set(enchantment, mutableEnchants.getLevel(enchantment) + 1);
        result.set(EnchantmentHelper.getComponentType(result), mutableEnchants.toImmutable());
        return result;
    }

    public static List<Holder<Enchantment>> getPerfectables(ItemStack stack) {
        int maxPerfected = ModConfig.Crafting.Anvil.MAX_PERFECTED_ENCHANTS.getAsInt();
        int maxPerfectedLevel = ModConfig.Crafting.Anvil.MAX_PERFECTED_LEVEL.getAsInt();
        if (maxPerfectedLevel <= 0 || maxPerfected <= 0) return List.of();

        Map<Holder<Enchantment>, Integer> enchantments = EnchantmentUtils.getEnchantmentsWithLevels(stack);
        if (enchantments.isEmpty()) return List.of();

        int perfectedTotal = countPerfected(enchantments);

        return enchantments.entrySet().stream()
                .filter(e -> isEligibleForPerfecting(e.getKey(), e.getValue(), perfectedTotal, maxPerfected, maxPerfectedLevel))
                .map(Map.Entry::getKey)
                .sorted(EnchantmentUtils.enchantmentSorter(enchantments::get))
                .toList();
    }

    public static float getHoning(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.HONING_AMOUNT, 0f);
    }


    public static boolean canRepair(ItemStack first, ItemStack second) {
        if (first.getDamageValue() <= 0) return false;
        Repairable repairable = first.get(DataComponents.REPAIRABLE);
        return repairable != null && (repairable.isValidRepairItem(second) || isHammerblend(second));
    }


    private static Pair<ItemStack, ItemStack> computeRepair(ItemStack first, ItemStack second) {
        ItemStack result = first.copy();
        ItemStack remainder = second.copy();

        int materialCount = remainder.getCount();
        int toolDamage = result.getDamageValue();

        double durabilityScaler =
                ModConfig.Crafting.Anvil.DURABILITY_PERCENTAGE_PER_REPAIR_ITEM.getAsDouble()
                        * calculateRepairEfficiency(result)
                        * result.getMaxDamage()
                        * (isHammerblend(remainder)
                        ? ModConfig.Crafting.Anvil.HAMMERBLEND_REPAIR_EFFICIENCY.getAsDouble() : 1.0);

        int maxRestoredDurability = intRound(materialCount * durabilityScaler);
        int actualRestoredDurability = Math.min(toolDamage, maxRestoredDurability);
        int materialsToConsume = actualRestoredDurability == maxRestoredDurability
                ? materialCount
                : Math.min(materialCount, (int) Math.ceil(actualRestoredDurability / durabilityScaler));

        remainder.shrink(materialsToConsume);
        result.setDamageValue(toolDamage - actualRestoredDurability);
        return Pair.of(result, remainder);
    }


    private static double calculateRepairEfficiency(ItemStack tool) {
        double itemValue = getItemCost(tool);
        if (itemValue <= REPAIR_SCALING_THRESHOLD) {
            return 1.0;
        }

        double scalingFactor = (itemValue - REPAIR_SCALING_THRESHOLD) / REPAIR_SCALING_THRESHOLD;
        double efficiency = Math.exp(-scalingFactor * REPAIR_EFFICIENCY_DECAY_RATE);
        return Math.max(efficiency, MIN_REPAIR_EFFICIENCY);
    }

    private static boolean isHammerblend(ItemStack stack) {
        return !stack.isEmpty() && stack.is(ModBlocks.HAMMERBLEND.asItem());
    }


    public static ItemStack tryTransfer(ItemStack sourceStack, ItemStack targetStack) {
        if (!ModConfig.Crafting.Anvil.ALLOW_TRANSFER.getAsBoolean()) return null;
        Map<Holder<Enchantment>, Integer> transferables = getTransferables(sourceStack, targetStack);
        if (transferables.isEmpty()) {
            return null;
        }
        ItemStack result = applyTransfer(targetStack, transferables);
        if (violatesPerfectedLimit(result)) return null;
        if (sourceStack.has(ModDataComponents.WAS_RANDOMLY_ENCHANTED) || targetStack.has(ModDataComponents.WAS_RANDOMLY_ENCHANTED)) {
            result.set(ModDataComponents.WAS_RANDOMLY_ENCHANTED, Unit.INSTANCE);
        }
        setInvestedEssence(result, getInvestedEssence(targetStack) + getInvestedEssence(sourceStack));
        return ItemStack.isSameItemSameComponents(result, targetStack) ? null : result;
    }

    private static boolean isTransferableEnchantment(Map.Entry<Holder<Enchantment>, Integer> e,
                                                     ItemStack targetStack,
                                                     Map<Holder<Enchantment>, Integer> targetEnchantsWithLevels) {
        Holder<Enchantment> enchant = e.getKey();
        return enchant.value().isSupportedItem(targetStack)
                && (EnchantmentUtils.containsEqualEnchantAtLesserOrEqualLevel(targetEnchantsWithLevels, e)
                || EnchantmentHelper.isEnchantmentCompatible(targetEnchantsWithLevels.keySet(), enchant));
    }

    public static Map<Holder<Enchantment>, Integer> getTransferables(ItemStack sourceStack, ItemStack targetStack) {
        Map<Holder<Enchantment>, Integer> targetEnchants = EnchantmentUtils.getEnchantmentsWithLevels(targetStack);
        Map<Holder<Enchantment>, Integer> transferables = new LinkedHashMap<>();
        for (Map.Entry<Holder<Enchantment>, Integer> e : EnchantmentUtils.getEnchantmentsWithLevels(sourceStack).entrySet()) {
            if (isTransferableEnchantment(e, targetStack, targetEnchants)) {
                transferables.put(e.getKey(), e.getValue());
            }
        }
        return transferables;
    }


    private static ItemStack applyTransfer(ItemStack targetStack, Map<Holder<Enchantment>, Integer> transferables) {
        ItemStack result = targetStack.copy();
        ItemEnchantments.Mutable newEnchants = new ItemEnchantments.Mutable(
                Objects.requireNonNullElse(result.get(EnchantmentHelper.getComponentType(result)),
                        ItemEnchantments.EMPTY));
        transferables.forEach((e, l) -> EnchantmentUtils.addEnchantment(newEnchants, e, l));
        result.set(EnchantmentHelper.getComponentType(result), newEnchants.toImmutable());
        return result;
    }

    public static ItemStack getFuseProgenitor(ItemStack a, ItemStack b) {
        return FUSE_PRIORITY.compare(a, b) >= 0 ? a : b;
    }

    private static boolean areFusable(ItemStack a, ItemStack b) {
        Map<Holder<Enchantment>, Integer> ea = EnchantmentUtils.getEnchantmentsWithLevels(a);
        Map<Holder<Enchantment>, Integer> eb = EnchantmentUtils.getEnchantmentsWithLevels(b);
        for (Holder<Enchantment> h : ea.keySet()) {
            if (!eb.containsKey(h) && !EnchantmentHelper.isEnchantmentCompatible(eb.keySet(), h)) return false;
        }
        for (Holder<Enchantment> h : eb.keySet()) {
            if (!ea.containsKey(h) && !EnchantmentHelper.isEnchantmentCompatible(ea.keySet(), h)) return false;
        }
        return true;
    }

    public static ItemStack tryFuse(ItemStack a, ItemStack b) {
        if (a.getItem() != b.getItem() || !(a.isCombineRepairable() || b.isCombineRepairable())) return null;
        if (!areFusable(a, b)) return null;
        ItemStack result = fuse(a, b);
        return result == null || ItemStack.matches(result, a) || ItemStack.matches(result, b) ? null : result;
    }

    public static ItemStack fuse(ItemStack a, ItemStack b) {
        ItemStack progenitor = getFuseProgenitor(a, b);
        ItemStack donor = progenitor == a ? b : a;
        ItemStack result = progenitor.copy();
        if (progenitor.has(ModDataComponents.WAS_RANDOMLY_ENCHANTED) || donor.has(ModDataComponents.WAS_RANDOMLY_ENCHANTED)) {
            result.set(ModDataComponents.WAS_RANDOMLY_ENCHANTED, Unit.INSTANCE);
        }
        ItemEnchantments.Mutable newEnchants = new ItemEnchantments.Mutable(
                Objects.requireNonNullElse(progenitor.get(EnchantmentHelper.getComponentType(progenitor)),
                        ItemEnchantments.EMPTY));
        EnchantmentUtils.getEnchantmentsWithLevels(donor)
                .forEach((e, l) -> EnchantmentUtils.addEnchantment(newEnchants, e, l));
        result.set(EnchantmentHelper.getComponentType(result), newEnchants.toImmutable());
        if (violatesPerfectedLimit(result)) return null;


        double fuseDivisor = ModConfig.Crafting.Anvil.FUSE_DIVISOR.getAsDouble();
        int newMaxDurability = intRound((a.getMaxDamage() + b.getMaxDamage()) / fuseDivisor);
        result.set(DataComponents.MAX_DAMAGE, newMaxDurability);
        setDurability(result, getDurability(a) + getDurability(b));

        if (a.has(DataComponents.ENCHANTABLE) && b.has(DataComponents.ENCHANTABLE)
                && (a.has(ModDataComponents.HONING_AMOUNT) || b.has(ModDataComponents.HONING_AMOUNT))) {
            float newHoning = (float) Math.min(ModConfig.Crafting.Anvil.MAX_HONING.getAsDouble(),
                    (getHoning(a) + getHoning(b)) / fuseDivisor);
            result.set(ModDataComponents.HONING_AMOUNT, newHoning);
            int newEnchantability = intRound(getBaseEnchantability(progenitor) * (1 + newHoning));
            result.set(DataComponents.ENCHANTABLE, new Enchantable(Math.max(0, newEnchantability)));
        }
        setInvestedEssence(result, getInvestedEssence(a) + getInvestedEssence(b));
        return result;
    }

    private static boolean violatesPerfectedLimit(ItemStack stack) {
        return countPerfected(EnchantmentUtils.getEnchantmentsWithLevels(stack)) > ModConfig.Crafting.Anvil.MAX_PERFECTED_ENCHANTS.getAsInt();
    }



    public static double getHammerblendCost(Holder<Enchantment> holder, int level) {
        Enchantment enchant = holder.value();
        double base = enchant.getAnvilCost() * ModConfig.Crafting.Anvil.ANVIL_COST_TO_HAMMERBLEND.getAsDouble();
        return base * levelFactor(level, enchant.getMaxLevel(),
                ModConfig.Crafting.Anvil.MAX_LEVEL_ANVIL_COST_MULTIPLIER.getAsDouble());
    }

    public static int getInvestedEssence(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.ESSENCE_USED_TO_ENCHANT, 0);
    }

    public static void setInvestedEssence(ItemStack stack, int amount) {
        if (amount > 0) stack.set(ModDataComponents.ESSENCE_USED_TO_ENCHANT, amount);
        else stack.remove(ModDataComponents.ESSENCE_USED_TO_ENCHANT);
    }

    private static double levelFactor(int level, int maxLevel, double maxMult) {
        if (maxLevel <= 1) return 1.0;
        if (level > maxLevel) {
            return maxMult * (1.0 + (level - maxLevel) * 0.5);
        }
        double ratio = (double) (Math.max(level, 1) - 1) / (maxLevel - 1);
        return 1.0 + (maxMult - 1.0) * Math.sqrt(ratio);
    }

    public static double getEnchantmentValue(ItemStack stack) {
        return EnchantmentUtils.getEnchantmentsWithLevels(stack).entrySet().stream()
                .mapToDouble(e -> getHammerblendCost(e.getKey(), e.getValue()))
                .sum();
    }


    public static double getItemCost(ItemStack stack) {
        return getEnchantmentValue(stack)
                + getHoning(stack) * ModConfig.Crafting.Anvil.HONING_MULT.getAsDouble()
                + BASE_ENCHANTABILITY_RATIO_TO_HAMMERBLEND
                / ((double) getBaseEnchantability(stack) / EnchantmentUtils.BASELINE_ENCHANTABILITY);
    }

    private static double honingFactor(ItemStack stack) {
        return 1.0 + getHoning(stack) * ModConfig.Crafting.Anvil.HONING_MULT.getAsDouble();
    }

    private static double enchantGain(ItemStack before, ItemStack after) {
        return Math.max(0D, getEnchantmentValue(after) - getEnchantmentValue(before));
    }

    private static double fuseCost(ItemStack a, ItemStack b, ItemStack result) {
        ItemStack progenitor = getFuseProgenitor(a, b);
        ItemStack donor = progenitor == a ? b : a;
        return getEnchantmentValue(donor) * honingFactor(result)
                * ModConfig.Crafting.Anvil.FUSE_MULT.getAsDouble();
    }

    private static double transferCost(ItemStack target, ItemStack result) {
        return enchantGain(target, result) * honingFactor(target)
                * ModConfig.Crafting.Anvil.TRANSFER_MULT.getAsDouble();
    }

    private static double perfectCost(ItemStack item, ItemStack result) {
        return enchantGain(item, result) * honingFactor(item)
                * ModConfig.Crafting.Anvil.PERFECTING_MULT.getAsDouble();
    }



    public static int getBaseEnchantability(ItemStack stack) {
        return EnchantmentUtils.getItemEnchantability(new ItemStack(stack.getItem()));
    }


    public static AnvilResult getResult(CustomAnvilMenu menu) {
        ItemStack first = menu.getFirstItem();
        ItemStack second = menu.getSecondItem();
        boolean firstEmpty = first.isEmpty();
        boolean secondEmpty = second.isEmpty();
        if (firstEmpty && secondEmpty) return AnvilResult.NONE;

        // single item
        if (firstEmpty != secondEmpty) {
            ItemStack item = firstEmpty ? second : first;
            Holder<Enchantment> toPerfect = menu.getSelectedPerfectableEnchantment();
            if (toPerfect == null || !menu.getPerfectableEnchantments().contains(toPerfect)) {
                return AnvilResult.noop(item);
            }

            ItemStack result = tryPerfect(item, toPerfect);
            if (result == null) return AnvilResult.FAILURE;
            return finish(result, perfectCost(item, result), 1);
        }

        // double item
        ItemStack fused = tryFuse(first, second);
        if (fused != null) return finish(fused, fuseCost(first, second, fused), 1);

        ItemStack transferred = tryTransfer(first, second);
        if (transferred != null) return finish(transferred, transferCost(second, transferred), 1);

        if (canRepair(first, second)) {
            Pair<ItemStack, ItemStack> repair = computeRepair(first, second);
            menu.setRemainder(repair.getSecond());
            return finish(repair.getFirst(), 0, 0);
        }
        return AnvilResult.FAILURE;
    }


    private static AnvilResult finish(ItemStack result, double rawCost, int minCost) {
        double honingToApply = ModConfig.Crafting.Anvil.HONING_PER_OPERATION.getAsDouble();
        double maxHoning = ModConfig.Crafting.Anvil.MAX_HONING.getAsDouble();
        if (honingToApply > 0 && maxHoning > 0) {
            double currentHoning = getHoning(result);
            if (currentHoning < maxHoning) {
                float newHoning = (float) Math.min(maxHoning, currentHoning + honingToApply);
                int newValue = intRound(getBaseEnchantability(result) * (1 + newHoning));
                result.set(DataComponents.ENCHANTABLE, new Enchantable(Math.max(1, newValue)));
                result.set(ModDataComponents.HONING_AMOUNT, newHoning);
            }
        }
        int cost = rawCost <= 0 && minCost == 0 ? 0 : intRound(Math.max(minCost, rawCost));
        return new AnvilResult(result, cost);
    }

    public record AnvilResult(ItemStack result, int cost, boolean isNoop) {
        public static final AnvilResult FAILURE = new AnvilResult(null, 0);
        public static final AnvilResult NONE = new AnvilResult(ItemStack.EMPTY, 0);

        public AnvilResult(ItemStack result, int cost) {
            this(result, cost, false);
        }

        public boolean isSuccess() {
            return result != null;
        }

        public static AnvilResult noop(ItemStack result) {
            return new AnvilResult(result.copy(), 0, true);
        }

    }
}