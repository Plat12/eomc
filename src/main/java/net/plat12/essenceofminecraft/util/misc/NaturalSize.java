package net.plat12.essenceofminecraft.util.misc;

import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.golem.AbstractGolem;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.neoforged.neoforge.attachment.AttachmentHolder;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.effect.effects.ScaleEffect;
import net.plat12.essenceofminecraft.util.ModUtils;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;
import static net.plat12.essenceofminecraft.util.ModUtils.isLeader;

public class NaturalSize {
    private static final Identifier MODIFIER_ID = modIdentifier("natural_size");

    public static double getNaturalSize(LivingEntity entity) {
        return hasNaturalSize(entity)
                ? 1.0 + entity.getAttributes().getModifierValue(Attributes.SCALE, MODIFIER_ID)
                : 1.0;
    }

    public static void setNaturalSize(LivingEntity entity, double size) {
        AttributeInstance scale = entity.getAttribute(Attributes.SCALE);
        if (scale == null) return;
        scale.addOrReplacePermanentModifier(new AttributeModifier(MODIFIER_ID, size - 1.0,
                AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
    }

    public static void decideNaturalSize(Mob mob) {
        EntitySpawnReason reason = mob.getSpawnType();
        if (reason == null || reason == EntitySpawnReason.BREEDING
                || !ModUtils.INITIAL_SPAWN_REASONS.contains(reason)
                || mob instanceof AbstractGolem || hasNaturalSize(mob)) {
            return;
        }
        setNaturalSize(mob, ModConfig.Mobs.RANDOM_SIZES.getAsBoolean() ? getRandomSize(mob) : 1.0);
    }

    public static void inheritNaturalSize(LivingEntity child, LivingEntity parentA, LivingEntity parentB) {
        double sizeA = getNaturalSize(parentA);
        double sizeB = getNaturalSize(parentB);
        double deviation = Math.abs(sizeA - sizeB) / (2 * 1.645);
        if (ModConfig.Mobs.RANDOM_SIZES.getAsBoolean()) {
            deviation = Math.max(deviation, ModConfig.Mobs.SIZE_VARIATION.getAsDouble() * 0.35);
        }

        double size = (sizeA + sizeB) / 2.0 + child.getRandom().nextGaussian() * deviation;
        double smallest = Math.min(ModConfig.Mobs.MIN_SIZE.getAsDouble(), Math.min(sizeA, sizeB));
        double largest = Math.max(ModConfig.Mobs.MAX_SIZE.getAsDouble(), Math.max(sizeA, sizeB));
        setNaturalSize(child, Math.clamp(size, smallest, largest));
    }

    public static void copyNaturalSize(LivingEntity from, LivingEntity to) {
        if (hasNaturalSize(from)) {
            setNaturalSize(to, getNaturalSize(from));
        }
    }

    public static void upgradeOldSave(LivingEntity entity, ValueInput input) {
        boolean old = false;
        for (SizeScaling.Rule rule : SizeScaling.RULES) {
            Identifier oldId = modIdentifier(EssenceOfMinecraft.MOD_ID + "_"
                    + rule.attribute().value().getDescriptionId() + "_scale");
            if (entity.getAttributes().hasModifier(rule.attribute(), oldId)) {
                entity.getAttribute(rule.attribute()).removeModifier(oldId);
                old = true;
            }
        }
        AttributeInstance scale = entity.getAttribute(Attributes.SCALE);
        if (!old || scale == null) return;

        double current = scale.getBaseValue();
        double size = input.child(AttachmentHolder.ATTACHMENTS_NBT_KEY)
                .flatMap(attachments -> attachments.child(modIdentifier("original_scale").toString()))
                .map(original -> original.getDoubleOr("original_scale", current))
                .orElse(current);
        scale.setBaseValue(1.0);
        if (!(entity instanceof Player)) {
            setNaturalSize(entity, size);
        }
        for (MobEffectInstance effect : entity.getActiveEffects()) {
            if (effect.getEffect().value() instanceof ScaleEffect scaleEffect) {
                scaleEffect.addAttributeModifiers(entity.getAttributes(), effect.getAmplifier());
            }
        }
    }

    private static boolean hasNaturalSize(LivingEntity entity) {
        return entity.getAttributes().hasModifier(Attributes.SCALE, MODIFIER_ID);
    }

    private static double getRandomSize(Mob mob) {
        double size = Math.exp(mob.getRandom().nextGaussian() * ModConfig.Mobs.SIZE_VARIATION.getAsDouble());
        size = Math.clamp(size, ModConfig.Mobs.MIN_SIZE.getAsDouble(),
                Math.max(ModConfig.Mobs.MIN_SIZE.getAsDouble(), ModConfig.Mobs.MAX_SIZE.getAsDouble()));
        return mob instanceof Zombie zombie && isLeader(zombie) ? size * 1.25 : size;
    }
}
