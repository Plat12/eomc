package net.plat12.essenceofminecraft.crafting.recipe;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import net.plat12.essenceofminecraft.crafting.ModRecipes;

public class SuperheatedBlastingRecipe extends AbstractCookingRecipe {


    public SuperheatedBlastingRecipe(CommonInfo commonInfo, CookingBookInfo bookInfo, Ingredient ingredient, ItemStackTemplate result, float experience, int cookingTime) {
        super(commonInfo, bookInfo, ingredient, result, 0, cookingTime);
    }

    @Override
    public RecipeSerializer<? extends AbstractCookingRecipe> getSerializer() {
        return ModRecipes.SUPERHEATED_BLASTING_SERIALIZER.get();
    }

    @Override
    public RecipeType<? extends AbstractCookingRecipe> getType() {
        return ModRecipes.SUPERHEATED_BLASTING.get();
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.BLAST_FURNACE_BLOCKS;
    }

    @Override
    protected Item furnaceIcon() {
        return Items.BLAZE_POWDER;
    }
}
