package net.plat12.essenceofminecraft.mixin.effect;

import net.minecraft.world.effect.InstantaneousMobEffect;
import net.minecraft.world.effect.SaturationMobEffect;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(InstantaneousMobEffect.class)
public class InstantaneousMobEffectMixin {


    @Inject(method = "isInstantaneous", at = @At("HEAD"), cancellable = true)
    public void eomc$makeSaturationLasting(CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof SaturationMobEffect
                && (!ModConfig.SPEC.isLoaded() || ModConfig.Hunger.ENABLE_HUNGER_REWORK.getAsBoolean())) {
            cir.setReturnValue(false);
        }
    }

}
