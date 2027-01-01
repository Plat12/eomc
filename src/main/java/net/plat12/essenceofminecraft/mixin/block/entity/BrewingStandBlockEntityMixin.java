package net.plat12.essenceofminecraft.mixin.block.entity;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.crafting.BrewingInput;
import net.minecraft.world.item.crafting.BrewingRecipe;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.plat12.essenceofminecraft.crafting.recipe.UniversalPotionRecipe;
import net.plat12.essenceofminecraft.data.gen.advancement.ModAdvancements;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BrewingStandBlockEntity.class)
public abstract class BrewingStandBlockEntityMixin extends BaseContainerBlockEntity {

    protected BrewingStandBlockEntityMixin(BlockEntityType<?> type, BlockPos worldPosition, BlockState blockState) {
        super(type, worldPosition, blockState);
    }

    @Override
    public int getMaxStackSize(ItemStack stack) {
        int maxStackSize = super.getMaxStackSize(stack);
        return stack.getItem() instanceof ArrowItem
                ? Math.min(maxStackSize, UniversalPotionRecipe.MAX_ARROWS_PER_SLOT) : maxStackSize;
    }

    @ModifyReturnValue(method = "canPlaceItem", at = @At("RETURN"))
    private boolean eomc$allowStackingArrows(boolean original, int slot, ItemStack stack) {
        ItemStack current = this.getItem(slot);
        return original || (stack.getItem() instanceof ArrowItem
                && ItemStack.isSameItemSameComponents(current, stack)
                && current.getCount() < this.getMaxStackSize(stack));
    }

    @WrapOperation(method = "doBrew", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/crafting/BrewingRecipe;assemble(Lnet/minecraft/world/item/crafting/BrewingInput;)Lnet/minecraft/world/item/ItemStack;"))
    private static ItemStack eomc$grantBrewingAdvancements(BrewingRecipe recipe, BrewingInput input, Operation<ItemStack> original,
                                                           @Local(argsOnly = true) ServerLevel level,
                                                           @Local(argsOnly = true) BlockPos pos) {
        if (recipe instanceof UniversalPotionRecipe && input.reagent().getItem() instanceof PotionItem) {
            ModAdvancements.grantCriteriaInRange(pos, level, 16,
                    input.input().getItem() instanceof PotionItem ? "mix_potions" : "tip_arrows");
        }
        return original.call(recipe, input);
    }
}
