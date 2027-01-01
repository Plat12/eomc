package net.plat12.essenceofminecraft.mixin.entity;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.data.component.components.ArmorStandState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ArmorStand.class)
public abstract class ArmorStandMixin {

    @Inject(
            method = "brokenByPlayer",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/Block;popResource(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/item/ItemStack;)V",
                    shift = At.Shift.BEFORE
            )
    )
    private void eomc$saveArmorStandState(ServerLevel level, DamageSource damageSource, CallbackInfo ci,
                                     @Local ItemStack itemstack) {
        itemstack.set(ModDataComponents.ARMOR_STAND_STATE.get(), ArmorStandState.of((ArmorStand) (Object) this));
    }
}
