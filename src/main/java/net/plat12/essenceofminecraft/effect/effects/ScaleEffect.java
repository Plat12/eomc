package net.plat12.essenceofminecraft.effect.effects;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;


public class ScaleEffect extends MobEffect {
    private static final double SCALE_PER_LEVEL = 0.25;

    public ScaleEffect(MobEffectCategory category, int color, boolean growing) {
        super(category, color);
        this.addAttributeModifier(Attributes.SCALE, modIdentifier(growing ? "growing" : "shrinking"),
                growing ? SCALE_PER_LEVEL : -SCALE_PER_LEVEL, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }
}
