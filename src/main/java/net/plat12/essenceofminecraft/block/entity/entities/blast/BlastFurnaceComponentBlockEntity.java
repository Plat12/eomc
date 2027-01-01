package net.plat12.essenceofminecraft.block.entity.entities.blast;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.plat12.essenceofminecraft.block.entity.entities.abstracts.ExtendedBlockEntity;
import net.plat12.essenceofminecraft.util.payload.SyncedStorage;

public abstract class BlastFurnaceComponentBlockEntity extends ExtendedBlockEntity {

    protected boolean menuOpen = false;

    public BlastFurnaceComponentBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }

    public abstract boolean isSuperheated();


    public boolean isSmeltable(ItemStack stack) {
        return SyncedStorage.isSmeltable(stack, level) || isSuperheatedSmeltable(stack);
    }

    public boolean isSuperheatedSmeltable(ItemStack stack) {
        return isSuperheated() && SyncedStorage.isSuperheatedSmeltable(stack, level);
    }

    public int getSuperheatTicks(ItemStack stack) {
        return SyncedStorage.getSuperheatTicks(stack, level);
    }

    public int getFuelTicks(ItemStack stack) {
        return SyncedStorage.getFuelTicks(stack, level);
    }

    public SmeltResult resolveSmelt(ItemStack stack) {
        SyncedStorage.ItemSmeltingData data = SyncedStorage.getItemSmeltingData(stack, level);
        AbstractCookingRecipe superheatedRecipe = data.superheatedRecipe();

        boolean useSuperheat = superheatedRecipe != null && isSuperheated();
        AbstractCookingRecipe chosenRecipe = useSuperheat ? superheatedRecipe : data.recipe();
        return new SmeltResult(
                SyncedStorage.getSmeltingResult(stack, chosenRecipe),
                chosenRecipe == null ? SyncedStorage.ItemSmeltingData.DEFAULT_COOKING_TIME : chosenRecipe.cookingTime(),
                useSuperheat,
                stack.getItem());
    }

    public void closeMenu() {
        menuOpen = false;
    }


    public record SmeltResult(ItemStack output, int ticks, boolean superheated, Item sourceItem) {
    }
}