package net.plat12.essenceofminecraft.mixin.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.TippedArrowItem;
import net.plat12.essenceofminecraft.crafting.recipe.UniversalPotionRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({PotionItem.class, TippedArrowItem.class})
public abstract class PotionItemMixin {

    @Inject(method = "getName", at = @At("HEAD"), cancellable = true)
    private void eomc$useMixedPotionName(ItemStack itemStack, CallbackInfoReturnable<Component> cir) {
        Component name = UniversalPotionRecipe.getName(itemStack);
        if (name != null) {
            cir.setReturnValue(name);
        }
    }
}
