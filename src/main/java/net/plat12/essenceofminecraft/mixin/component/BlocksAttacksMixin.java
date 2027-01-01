package net.plat12.essenceofminecraft.mixin.component;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.plat12.essenceofminecraft.enchantment.component.ModEnchantmentEffectComponents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import static net.plat12.essenceofminecraft.util.ModUtils.isMoving;

@Mixin(BlocksAttacks.class)
public class BlocksAttacksMixin {

    @ModifyVariable(
            method = "hurtBlockingItem(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/InteractionHand;FI)V",
            at = @At("STORE"),
            ordinal = 1)
    private int eomc$preventShieldDamage(int i, Level level, ItemStack itemStack, LivingEntity entity, InteractionHand hand, float damage, int fixedDamage) {
        if (EnchantmentHelper.has(itemStack, ModEnchantmentEffectComponents.UNBREAKABLE_IF_STILL.get())
                && !isMoving(entity, 0.005)) {
            return 0;
        }

        return i;
    }
}
