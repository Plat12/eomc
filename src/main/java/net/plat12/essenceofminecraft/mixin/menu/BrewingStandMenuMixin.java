package net.plat12.essenceofminecraft.mixin.menu;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.BrewingStandMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.plat12.essenceofminecraft.crafting.recipe.UniversalPotionRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BrewingStandMenu.class)
public abstract class BrewingStandMenuMixin extends AbstractContainerMenu {

    protected BrewingStandMenuMixin(MenuType<?> menuType, int containerId) {
        super(menuType, containerId);
    }

    @WrapOperation(method = "quickMoveStack", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/inventory/Slot;mayPlace(Lnet/minecraft/world/item/ItemStack;)Z"))
    private boolean eomc$movePotionsToBottleSlotsFirst(Slot ingredientSlot, ItemStack stack, Operation<Boolean> original) {
        boolean hasEmptyBottleSlot = this.slots.subList(0, 3).stream().anyMatch(s -> !s.hasItem());
        return !(stack.getItem() instanceof PotionItem && hasEmptyBottleSlot) && original.call(ingredientSlot, stack);
    }

    @Mixin(targets = "net.minecraft.world.inventory.BrewingStandMenu$PotionSlot")
    public abstract static class PotionSlotMixin extends Slot {

        protected PotionSlotMixin(Container container, int slot, int x, int y, Section section) {
            super(container, slot, x, y, section);
        }

        @Override
        public int getMaxStackSize(ItemStack stack) {
            return stack.getItem() instanceof ArrowItem
                    ? Math.min(stack.getMaxStackSize(), UniversalPotionRecipe.MAX_ARROWS_PER_SLOT)
                    : super.getMaxStackSize(stack);
        }
    }
}
