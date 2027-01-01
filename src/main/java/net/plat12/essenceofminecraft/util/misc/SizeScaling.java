package net.plat12.essenceofminecraft.util.misc;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;

import java.util.List;
import java.util.function.DoubleUnaryOperator;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;

public class SizeScaling {
    private static final Identifier MODIFIER_ID = modIdentifier("size_scaling");
    private static final double MAX_RESISTANCE = 0.5;

    public static final List<Rule> RULES = List.of(
            multiplyAttribute(Attributes.MAX_HEALTH, size -> size),
            multiplyAttribute(Attributes.ATTACK_DAMAGE, size -> size),
            multiplyAttribute(Attributes.BLOCK_INTERACTION_RANGE, size -> size),
            multiplyAttribute(Attributes.ENTITY_INTERACTION_RANGE, size -> size),
            multiplyAttribute(Attributes.SAFE_FALL_DISTANCE, size -> size),
            multiplyAttribute(Attributes.STEP_HEIGHT, size -> size),
            multiplyAttribute(Attributes.MOVEMENT_SPEED, SizeScaling::getMobilityFactor),
            multiplyAttribute(Attributes.JUMP_STRENGTH, SizeScaling::getMobilityFactor),
            multiplyAttribute(Attributes.ATTACK_SPEED, size -> getMobilityFactor(1.0 / size)),
            multiplyAttribute(Attributes.FALL_DAMAGE_MULTIPLIER, size -> getMobilityFactor(1.0 / size)),
            addToAttribute(Attributes.ATTACK_KNOCKBACK, SizeScaling::getResistanceBonus),
            addToAttribute(Attributes.KNOCKBACK_RESISTANCE, SizeScaling::getResistanceBonus),
            addToAttribute(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE, SizeScaling::getResistanceBonus),
            addToAttribute(Attributes.MOVEMENT_EFFICIENCY, SizeScaling::getResistanceBonus));

    public static void applySizeScaling(AttributeMap attributes, double size) {
        for (Rule rule : RULES) {
            double amount = rule.amount().applyAsDouble(size);
            boolean scaled = attributes.hasModifier(rule.attribute(), MODIFIER_ID);
            if (!scaled && amount == 0.0) continue;

            AttributeInstance instance = attributes.getInstance(rule.attribute());
            if (instance == null) continue;
            if (amount == 0.0) {
                instance.removeModifier(MODIFIER_ID);
            } else if (!scaled || instance.getModifier(MODIFIER_ID).amount() != amount) {
                instance.addOrUpdateTransientModifier(new AttributeModifier(MODIFIER_ID, amount, rule.operation()));
            }
        }
    }

    public static float getHealthFactor(AttributeMap attributes) {
        return attributes.hasModifier(Attributes.MAX_HEALTH, MODIFIER_ID)
                ? (float) (1.0 + attributes.getModifierValue(Attributes.MAX_HEALTH, MODIFIER_ID))
                : 1.0F;
    }

    private static double getMobilityFactor(double factor) {
        return Math.clamp(factor, 0.25, 3.0);
    }

    private static double getResistanceBonus(double size) {
        return Math.clamp((size - 1.0) * 0.5, -MAX_RESISTANCE, MAX_RESISTANCE);
    }

    private static Rule multiplyAttribute(Holder<Attribute> attribute, DoubleUnaryOperator factor) {
        return new Rule(attribute, Operation.ADD_MULTIPLIED_TOTAL, size -> factor.applyAsDouble(size) - 1.0);
    }

    private static Rule addToAttribute(Holder<Attribute> attribute, DoubleUnaryOperator bonus) {
        return new Rule(attribute, Operation.ADD_VALUE, bonus);
    }

    public record Rule(Holder<Attribute> attribute, Operation operation, DoubleUnaryOperator amount) {
    }
}
