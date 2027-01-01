package net.plat12.essenceofminecraft.mixin.enchantment;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.plat12.essenceofminecraft.enchantment.EnchantmentUtils;
import net.plat12.essenceofminecraft.enchantment.component.ModEnchantmentEffectComponents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EnchantmentHelper.class)
public class EnchantmentHelperMixin {

    @ModifyReturnValue(method = "processDurabilityChange", at = @At("RETURN"))
    private static int eomc$increaseItemDamage(int original, ServerLevel level, ItemStack stack, int amount) {
        if (!EnchantmentHelper.has(stack, ModEnchantmentEffectComponents.ITEM_DAMAGE_INCREASE.get())) return original;
        Float doublingChance = EnchantmentUtils.getEnchantmentComponentValue(stack, ModEnchantmentEffectComponents.ITEM_DAMAGE_INCREASE.get(), level);
        return doublingChance != null && level.getRandom().nextFloat() < doublingChance ? original * 2 : original;
    }
}
