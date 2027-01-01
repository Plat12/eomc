package net.plat12.essenceofminecraft.mixin.entity;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.plat12.essenceofminecraft.util.misc.SizeScaling;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(AttributeMap.class)
public abstract class AttributeMapMixin {

    @Shadow
    @Final
    private Map<Holder<Attribute>, AttributeInstance> attributes;

    @Shadow
    @Final
    private AttributeSupplier supplier;

    @Inject(method = "onAttributeModified", at = @At("TAIL"))
    private void eomc$scaleWithSize(AttributeInstance instance, CallbackInfo ci) {
        if (!instance.getAttribute().is(Attributes.SCALE)
                || this.attributes.get(instance.getAttribute()) != instance) {
            return;
        }
        double normalSize = this.supplier.getBaseValue(Attributes.SCALE);
        if (normalSize > 0.0) {
            SizeScaling.applySizeScaling((AttributeMap) (Object) this, instance.getValue() / normalSize);
        }
    }
}
