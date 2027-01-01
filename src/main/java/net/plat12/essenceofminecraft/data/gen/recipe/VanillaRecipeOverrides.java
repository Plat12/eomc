package net.plat12.essenceofminecraft.data.gen.recipe;

import net.minecraft.advancements.Advancement;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.plat12.essenceofminecraft.block.ModBlocks;

public class VanillaRecipeOverrides extends ModRecipeProvider {
    public VanillaRecipeOverrides(BootstrapContext<Recipe<?>> recipeOutput, BootstrapContext<Advancement> advancementOutput) {
        super(recipeOutput, advancementOutput);
    }

    @Override
    protected void buildRecipes() {
        shaped()
                .category(RecipeCategory.MISC)
                .result(Items.SCAFFOLDING, 2)
                .pattern("/S/")
                .pattern("/ /")
                .pattern("/ /")
                .define('/', Items.STICK)
                .define('S', Items.STRING)
                .unlockedBy(Items.STICK)
                .build();

        shaped()
                .result(Items.ANVIL)
                .category(RecipeCategory.MISC)
                .pattern("HHH")
                .pattern(" H ")
                .pattern(" H ")
                .define('H', ModBlocks.HAMMERBLEND)
                .unlockedBy(ModBlocks.HAMMERBLEND)
                .build();
    }
}
