package net.plat12.essenceofminecraft.mixin.entity;

import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownExperienceBottle;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import static net.plat12.essenceofminecraft.enchantment.EnchantmentUtils.getEssenceStacks;
import static net.plat12.essenceofminecraft.enchantment.EnchantmentUtils.getEssenceStacksFromXP;

@Mixin(ThrownExperienceBottle.class)
public class ThrownExperienceBottleMixin {

    @Redirect(method = "onHit", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/ExperienceOrb;awardWithDirection(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;I)V"))
    private void eomc$dropEssence(ServerLevel level, Vec3 location, Vec3 direction, int amount) {
        Integer storedEssence = ((ThrownExperienceBottle) (Object) (this)).getItem().get(ModDataComponents.STORED_ESSENCE);
        NonNullList<ItemStack> essenceStacks =
                storedEssence != null ?
                        getEssenceStacks(storedEssence)
                        : getEssenceStacksFromXP(amount);

        for (ItemStack stack : essenceStacks) {
            Containers.dropItemStack(level, location.x, location.y, location.z, stack);
        }
    }


}
