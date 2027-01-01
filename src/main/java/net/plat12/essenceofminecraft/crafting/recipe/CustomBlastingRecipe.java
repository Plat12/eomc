package net.plat12.essenceofminecraft.crafting.recipe;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.*;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.crafting.ModRecipes;

public class CustomBlastingRecipe extends AbstractCookingRecipe {
    public CustomBlastingRecipe(Recipe.CommonInfo commonInfo, CookingBookInfo bookInfo, Ingredient ingredient, ItemStackTemplate result, float experience, int cookingTime) {
        super(commonInfo, bookInfo, ingredient, result, 0, cookingTime);
    }

    @Override
    public RecipeSerializer<? extends AbstractCookingRecipe> getSerializer() {
        return ModRecipes.CUSTOM_BLASTING_SERIALIZER.get();
    }

    @Override
    public RecipeType<? extends AbstractCookingRecipe> getType() {
        return ModRecipes.CUSTOM_BLASTING.get();
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.BLAST_FURNACE_BLOCKS;
    }

    @Override
    protected Item furnaceIcon() {
        return ModBlocks.BLAST_CORE.asItem();
    }
}
