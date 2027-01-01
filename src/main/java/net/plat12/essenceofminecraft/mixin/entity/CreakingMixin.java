package net.plat12.essenceofminecraft.mixin.entity;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.creaking.Creaking;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Creaking.class)
public abstract class CreakingMixin {

    @Redirect(
            method = "createAttributes()Lnet/minecraft/world/entity/ai/attributes/AttributeSupplier$Builder;",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/ai/attributes/AttributeSupplier$Builder;add(Lnet/minecraft/core/Holder;D)Lnet/minecraft/world/entity/ai/attributes/AttributeSupplier$Builder;"
            )
    )
    private static AttributeSupplier.Builder eomc$modifyAttributes(AttributeSupplier.Builder builder, Holder<Attribute> attribute, double originalValue) {

        if (attribute == Attributes.ATTACK_DAMAGE && originalValue == 3.0D) {
            return builder.add(attribute, 7.0D);
        } else if (attribute == Attributes.FOLLOW_RANGE && originalValue == 32.0D) {
            return builder.add(attribute, 96.0D);
        } else if (attribute == Attributes.MOVEMENT_SPEED && originalValue == 0.4F) {
            return builder.add(attribute, 0.85D);
        }
        return builder.add(attribute, originalValue);
    }
}