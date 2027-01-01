package net.plat12.essenceofminecraft.effect.effects;

import it.unimi.dsi.fastutil.ints.Int2DoubleFunction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;


public class RushOrCrashEffect extends XorYEffect {

    public RushOrCrashEffect(int pColor, boolean rush) {
        super(rush ? MobEffectCategory.BENEFICIAL : MobEffectCategory.HARMFUL, pColor, rush);
        Identifier id = modIdentifier(rush ? "rush" : "crash");
        Int2DoubleFunction amount = amplifier -> (rush ? 0.1 : -0.2) * (amplifier + 1);
        addAttributeModifier(Attributes.ATTACK_SPEED, id.withSuffix("_attack"), AttributeModifier.Operation.ADD_MULTIPLIED_BASE, amount);
        addAttributeModifier(Attributes.BLOCK_BREAK_SPEED, id.withSuffix("_block_break"), AttributeModifier.Operation.ADD_MULTIPLIED_BASE, amount);
        addAttributeModifier(Attributes.FLYING_SPEED, id.withSuffix("_flying"), AttributeModifier.Operation.ADD_MULTIPLIED_BASE, amount);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, id.withSuffix("_movement"), AttributeModifier.Operation.ADD_MULTIPLIED_BASE, amount);
        addAttributeModifier(Attributes.WATER_MOVEMENT_EFFICIENCY, id.withSuffix("_water"), AttributeModifier.Operation.ADD_MULTIPLIED_BASE, amount);
    }
}
