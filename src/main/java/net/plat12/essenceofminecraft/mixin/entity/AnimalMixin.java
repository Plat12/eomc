package net.plat12.essenceofminecraft.mixin.entity;

import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Animal.class)
public class AnimalMixin {

    @Inject(method = "canFallInLove", at = @At("HEAD"), cancellable = true)
    private void eomc$preventChickenBreeding(CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof Chicken && ModConfig.Progression.Homesteading.ENABLE_HUSBANDRY_REWORK.get()) {
            cir.setReturnValue(false);
        }
    }
}
