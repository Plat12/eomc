package net.plat12.essenceofminecraft.crafting.recipe;

import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Unit;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.crafting.ModRecipes;
import net.plat12.essenceofminecraft.data.gen.tag.ModTags;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.util.ModUtils;

public class SaltingRecipe extends CustomRecipe {
    public SaltingRecipe() {
        super();
    }

    private static boolean isSaltableFood(ItemStack stack) {
        return stack.is(ModTags.Items.SALTABLE_FOODS)
                && !stack.has(ModDataComponents.SALTED)
                && (stack.has(DataComponents.FOOD) || stack.has(DataComponents.CONSUMABLE));
    }

    private static ItemStack salted(ItemStack stack) {
        ItemStack copy = stack.copyWithCount(1);
        if (!isSaltableFood(stack)) return copy;
        FoodProperties originalProperties = copy.get(DataComponents.FOOD);
        Consumable originalConsumable = copy.get(DataComponents.CONSUMABLE);
        copy.set(ModDataComponents.SALTED, Unit.INSTANCE);
        if (originalProperties != null) {
            FoodProperties saltedProperties = new FoodProperties((int) Math.ceil(
                    originalProperties.nutrition() * ModUtils.SALT_FOOD_MULTIPLIER),
                    (float) (originalProperties.saturation() * ModUtils.SALT_FOOD_MULTIPLIER),
                    originalProperties.canAlwaysEat());
            copy.set(DataComponents.FOOD, saltedProperties);
        }
        if (originalConsumable != null) {
            Consumable saltedConsumable = new Consumable((float) (originalConsumable.consumeSeconds()
                    * ModUtils.SALT_CONSUME_SPEED_MULTIPLIER),
                    originalConsumable.animation(), originalConsumable.sound(), originalConsumable.hasConsumeParticles(),
                    originalConsumable.onConsumeEffects());
            copy.set(DataComponents.CONSUMABLE, saltedConsumable);
        }

        return copy;
    }

    @Override
    public boolean matches(CraftingInput craftingInput, Level level) {
        int saltCount = 0;
        int foodCount = 0;
        for (int i = 0; i < craftingInput.size(); i++) {
            ItemStack stack = craftingInput.getItem(i);
            if (stack.is(ModBlocks.SALT_DUST.asItem())) {
                if (++saltCount > 1) return false;
            } else if (isSaltableFood(stack)) {
                if (++foodCount > 1) return false;
            } else if (!stack.isEmpty()) {
                return false;
            }
        }
        return saltCount == 1 && foodCount == 1;
    }

    @Override
    public ItemStack assemble(CraftingInput craftingInput) {
        ItemStack foodStack = ItemStack.EMPTY;
        for (int i = 0; i < craftingInput.size(); i++) {
            ItemStack stack = craftingInput.getItem(i);
            if (isSaltableFood(stack)) {
                foodStack = stack;
                break;
            }
        }

        return salted(foodStack);
    }

    @Override
    public RecipeSerializer<? extends CustomRecipe> getSerializer() {
        return ModRecipes.SALTING.get();
    }

}
