package net.plat12.essenceofminecraft.mixin.entity.camouflage;

import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.plat12.essenceofminecraft.util.RenderingUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin {
    @Inject(method = "getModelTint", at = @At("HEAD"), cancellable = true)
    private void eomc$applyModelTint(LivingEntityRenderState state, CallbackInfoReturnable<Integer> cir) {
        Integer tintColor = state.getRenderData(RenderingUtils.TINT_COLOR);
        if (tintColor != null) {
            cir.setReturnValue(tintColor);
        }
    }
}
