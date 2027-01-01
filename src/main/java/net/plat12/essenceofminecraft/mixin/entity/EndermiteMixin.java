package net.plat12.essenceofminecraft.mixin.entity;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.monster.Endermite;
import net.plat12.essenceofminecraft.sound.ModSounds;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Endermite.class)
public abstract class EndermiteMixin {

    @Inject(method = "getAmbientSound", at = @At("HEAD"), cancellable = true)
    private void eomc$replaceAmbientSound(CallbackInfoReturnable<SoundEvent> cir) {
        cir.setReturnValue(ModSounds.ENDERMITE_IDLE.get());
    }

    @Inject(method = "getHurtSound", at = @At("HEAD"), cancellable = true)
    private void eomc$replaceHurtSound(DamageSource source, CallbackInfoReturnable<SoundEvent> cir) {
        cir.setReturnValue(ModSounds.ENDERMITE_HURT.get());
    }

    @Inject(method = "getDeathSound", at = @At("HEAD"), cancellable = true)
    private void eomc$replaceDeathSound(CallbackInfoReturnable<SoundEvent> cir) {
        cir.setReturnValue(ModSounds.ENDERMITE_DEATH.get());
    }

}