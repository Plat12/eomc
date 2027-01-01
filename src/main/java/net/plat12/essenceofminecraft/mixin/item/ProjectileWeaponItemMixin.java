package net.plat12.essenceofminecraft.mixin.item;


import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.neoforged.neoforge.common.extensions.ProjectileWeaponItemExtension;
import net.plat12.essenceofminecraft.data.attachment.ModDataAttachments;
import net.plat12.essenceofminecraft.enchantment.EnchantmentUtils;
import net.plat12.essenceofminecraft.enchantment.component.ModEnchantmentEffectComponents;
import org.spongepowered.asm.mixin.Mixin;


@Mixin(ProjectileWeaponItem.class)
public class ProjectileWeaponItemMixin implements ProjectileWeaponItemExtension {

    @Override
    public AbstractArrow customArrow(AbstractArrow arrow, ItemStack projectileStack, ItemStack weaponStack) {
        if (!EnchantmentHelper.has(weaponStack, ModEnchantmentEffectComponents.ARROW_RETURN_ACCELERATION.get())
                && !(EnchantmentHelper.has(weaponStack, ModEnchantmentEffectComponents.ARROW_HOMING_POWER.get())))
            return arrow;
        Float arrowReturnAcceleration = EnchantmentUtils.getEnchantmentComponentValue(weaponStack, ModEnchantmentEffectComponents.ARROW_RETURN_ACCELERATION.get(), arrow.level());
        if (arrowReturnAcceleration != null) {
            arrow.setData(ModDataAttachments.ARROW_RETURN_ACCELERATION.get(), arrowReturnAcceleration);
        }
        Float arrowHomingPower = EnchantmentUtils.getEnchantmentComponentValue(weaponStack, ModEnchantmentEffectComponents.ARROW_HOMING_POWER.get(), arrow.level());
        if (arrowHomingPower != null) {
            arrow.setData(ModDataAttachments.ARROW_HOMING_POWER.get(), arrowHomingPower);
        }

        return arrow;
    }
}
