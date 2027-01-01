package net.plat12.essenceofminecraft.crafting.recipe;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.Tags;
import net.plat12.essenceofminecraft.crafting.ModRecipes;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.data.component.components.canvas.Canvas;
import net.plat12.essenceofminecraft.data.component.components.canvas.Paint;
import net.plat12.essenceofminecraft.item.ModItems;
import net.plat12.essenceofminecraft.util.ColorUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PaintRecipe extends CustomRecipe {
    public PaintRecipe() {
        super();
    }

    public static ItemStack createPaintFromColorMap(Map<DyeColor, Integer> colorCounts, boolean glowing, int maxDamage, int damage) {
        int color = -1;
        int colorCount = 0;
        for (Map.Entry<DyeColor, Integer> entry : colorCounts.entrySet()) {
            int dyeColor = Canvas.DYE_COLORS.get(entry.getKey());
            for (int i = 0; i < entry.getValue(); i++) {
                colorCount++;
                color = color == -1 ? dyeColor : ColorUtils.blendPaint(color, dyeColor, colorCount);
            }
        }

        ItemStack result = new ItemStack(ModItems.PAINT.get());
        result.set(ModDataComponents.PAINT, new Paint(colorCounts, color, glowing));
        result.set(DataComponents.MAX_DAMAGE, maxDamage);
        result.setDamageValue(damage);
        return result;
    }

    @Override
    public boolean matches(CraftingInput craftingInput, Level level) {
        int totalDurability = 0;
        int inkSacCount = 0;
        int itemCount = 0;
        boolean hasPaint = false;
        boolean hasWaterBucket = false;

        for (ItemStack item : craftingInput.items()) {
            if (item.isEmpty()) continue;
            itemCount++;
            if (item.is(Items.GLOW_INK_SAC)) {
                inkSacCount++;
                if (inkSacCount > 1) return false;
                totalDurability += Paint.DURABILITY_PER_DYE;
            } else if (item.has(ModDataComponents.PAINT)) {
                hasPaint = true;
                totalDurability += item.getOrDefault(DataComponents.MAX_DAMAGE, Paint.DURABILITY_PER_DYE);
            } else if (item.is(Tags.Items.BUCKETS_WATER)) {
                if (hasWaterBucket) return false;
                hasWaterBucket = true;
            } else if (item.has(DataComponents.DYE)) {
                totalDurability += Paint.DURABILITY_PER_DYE;
            } else {
                return false;
            }

        }
        if (itemCount < 2 || (hasPaint == hasWaterBucket)) return false;

        return totalDurability <= Paint.MAX_DURABILITY;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput craftingInput) {
        NonNullList<ItemStack> remaining = NonNullList.withSize(craftingInput.size(), ItemStack.EMPTY);
        boolean foundFirstPaint = false;
        for (int i = 0; i < craftingInput.size(); i++) {
            if (craftingInput.getItem(i).is(ModItems.PAINT)) {
                if (foundFirstPaint) {
                    remaining.set(i, new ItemStack(Items.BUCKET));
                } else {
                    foundFirstPaint = true;
                }
            }
        }
        return remaining;
    }

    @Override
    public ItemStack assemble(CraftingInput craftingInput) {
        boolean hasInkSac = false;
        boolean hasDye = false;
        List<ItemStack> paints = new ArrayList<>();

        for (ItemStack item : craftingInput.items()) {
            if (item.isEmpty()) continue;
            if (item.is(Items.GLOW_INK_SAC)) hasInkSac = true;
            else if (item.has(ModDataComponents.PAINT)) paints.add(item);
            else if (item.has(DataComponents.DYE)) hasDye = true;
        }

        if (hasInkSac && !hasDye && paints.size() == 1) {
            Paint existingPaint = paints.getFirst().get(ModDataComponents.PAINT);
            if (existingPaint != null && existingPaint.isGlowingOnly()) {
                ItemStack result = paints.getFirst().copy();
                result.setDamageValue(0);
                return result;
            }
        }

        Map<DyeColor, Integer> mergedColorCounts = new LinkedHashMap<>();
        boolean glowing = hasInkSac;
        int maxDamage = hasInkSac ? Paint.DURABILITY_PER_DYE : 0;
        int damage = 0;

        for (ItemStack item : craftingInput.items()) {
            if (item.isEmpty()) continue;
            if (item.is(Items.GLOW_INK_SAC)) continue;
            if (item.is(Tags.Items.BUCKETS_WATER)) continue;

            if (item.has(ModDataComponents.PAINT)) {
                Paint paint = item.get(ModDataComponents.PAINT);
                if (paint == null) continue;
                glowing = glowing || paint.isGlowing();
                maxDamage += item.getMaxDamage();
                damage += item.getDamageValue();
                paint.getColorCounts().forEach((dye, count) ->
                        mergedColorCounts.merge(dye, count, Integer::sum)
                );
            } else if (item.has(DataComponents.DYE)) {
                maxDamage += Paint.DURABILITY_PER_DYE;
                mergedColorCounts.merge(item.get(DataComponents.DYE), 1, Integer::sum);
            }
        }

        return createPaintFromColorMap(mergedColorCounts, glowing, maxDamage, damage);
    }

    @Override
    public RecipeSerializer<? extends CustomRecipe> getSerializer() {
        return ModRecipes.PAINT.get();
    }
}
