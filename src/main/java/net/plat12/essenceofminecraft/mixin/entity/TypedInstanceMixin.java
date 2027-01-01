package net.plat12.essenceofminecraft.mixin.entity;

import net.minecraft.core.TypedInstance;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.plat12.essenceofminecraft.effect.effects.UndeadEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TypedInstance.class)
public interface TypedInstanceMixin {

    @Inject(method = "is(Lnet/minecraft/tags/TagKey;)Z", at = @At("HEAD"), cancellable = true)
    private void eomc$applyUndeadTags(TagKey<?> tag, CallbackInfoReturnable<Boolean> cir) {
        if (this instanceof LivingEntity entity && UndeadEffect.isUndead(entity, tag)) {
            cir.setReturnValue(true);
        }
    }
}
