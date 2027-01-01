package net.plat12.essenceofminecraft.mixin.component;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.alchemy.PotionContents;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(PotionContents.class)
public class PotionContentsMixin {

    @Shadow
    @Final
    private Optional<String> customName;

    @Inject(method = "getName", at = @At("HEAD"), cancellable = true)
    private void eomc$useCustomName(String name, CallbackInfoReturnable<Component> cir) {
        this.customName.ifPresent(string -> cir.setReturnValue(Component.literal(string)));
    }
}