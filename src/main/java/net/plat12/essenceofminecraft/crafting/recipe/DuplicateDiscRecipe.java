package net.plat12.essenceofminecraft.crafting.recipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.plat12.essenceofminecraft.crafting.ModRecipes;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.item.ModItems;

public class DuplicateDiscRecipe extends CustomRecipe {
    public DuplicateDiscRecipe() {
        super();
    }


    @Override
    public boolean matches(CraftingInput craftingInput, Level level) {
        int blankCount = 0;
        int engravedCount = 0;
        for (int i = 0; i < craftingInput.size(); i++) {
            ItemStack stack = craftingInput.getItem(i);
            if (stack.is(ModItems.ENGRAVABLE_DISC)) {
                if (stack.has(ModDataComponents.NOTE_BLOCK_SONG)) {
                    if (++engravedCount > 1) return false;
                } else {
                    blankCount++;
                }
            } else if (!stack.isEmpty()) {
                return false;
            }
        }
        return engravedCount == 1 && blankCount > 0
                && blankCount < new ItemStack(ModItems.ENGRAVABLE_DISC.get()).getMaxStackSize();
    }

    @Override
    public ItemStack assemble(CraftingInput craftingInput) {
        ItemStack disc = ItemStack.EMPTY;
        int count = 1;
        for (int i = 0; i < craftingInput.size(); i++) {
            ItemStack stack = craftingInput.getItem(i);
            if (stack.is(ModItems.ENGRAVABLE_DISC)) {
                if (stack.has(ModDataComponents.NOTE_BLOCK_SONG)) {
                    disc = stack;
                } else {
                    count++;
                }
            }
        }

        return disc.copyWithCount(count);
    }

    @Override
    public RecipeSerializer<? extends CustomRecipe> getSerializer() {
        return ModRecipes.DUPLICATE_DISC.get();
    }

}
