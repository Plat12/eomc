package net.plat12.essenceofminecraft.crafting.recipe;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.enchantment.Repairable;
import net.minecraft.world.level.Level;
import net.plat12.essenceofminecraft.crafting.ModRecipes;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.data.component.components.itemstack.SerializableItemStack;
import net.plat12.essenceofminecraft.enchantment.EnchantmentUtils;
import net.plat12.essenceofminecraft.item.ModItems;

import java.util.ArrayList;
import java.util.List;

public class RevenantRepairRecipe extends CustomRecipe {
    public RevenantRepairRecipe() {
        super();
    }


    @Override
    public boolean matches(CraftingInput craftingInput, Level level) {
        Repairable repairable = null;
        boolean foundRevenant = false;
        List<ItemStack> otherItems = new ArrayList<>();
        for (int i = 0; i < craftingInput.size(); i++) {
            ItemStack stack = craftingInput.getItem(i);
            if (stack.isEmpty()) return false;
            if (stack.is(ModItems.REVENANT_SCRAP) && stack.has(ModDataComponents.STORED_ITEM)) {
                if (foundRevenant) return false;
                repairable = stack.get(ModDataComponents.STORED_ITEM).value().get(DataComponents.REPAIRABLE);
                foundRevenant = true;
            } else {
                otherItems.add(stack);
            }
        }
        if (!foundRevenant || otherItems.size() != 8) return false;
        Repairable finalRepairable = repairable;

        if (finalRepairable == null) {
            return otherItems.stream().allMatch(s -> EnchantmentUtils.getEssenceValue(s) > 0);
        }


        return otherItems.stream().anyMatch(finalRepairable::isValidRepairItem)
                && otherItems.stream().allMatch(s -> finalRepairable.isValidRepairItem(s)
                || EnchantmentUtils.getEssenceValue(s) > 0);
    }

    @Override
    public ItemStack assemble(CraftingInput craftingInput) {
        for (int i = 0; i < craftingInput.size(); i++) {
            ItemStack stack = craftingInput.getItem(i);
            SerializableItemStack storedStack = stack.get(ModDataComponents.STORED_ITEM);
            if (stack.is(ModItems.REVENANT_SCRAP) && storedStack != null) {
                return storedStack.value();
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public RecipeSerializer<? extends CustomRecipe> getSerializer() {
        return ModRecipes.REVENANT_REPAIR.get();
    }

}
