package net.plat12.essenceofminecraft.effect.effects;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.plat12.essenceofminecraft.effect.ModEffects;
import net.plat12.essenceofminecraft.particle.ModParticles;
import net.plat12.essenceofminecraft.util.ModUtils;

public class UndeadEffect extends MobEffect {


    public UndeadEffect(MobEffectCategory pCategory, int pColor) {
        super(pCategory, pColor, ModParticles.UNDEAD.get());
    }


    public static boolean isUndead(LivingEntity entity, TagKey<?> tag) {
        return (tag == EntityTypeTags.UNDEAD || tag == EntityTypeTags.SENSITIVE_TO_SMITE || tag == EntityTypeTags.INVERTED_HEALING_AND_HARM
                || tag == EntityTypeTags.WITHER_FRIENDS || tag == EntityTypeTags.CAN_BREATHE_UNDER_WATER
                || tag == EntityTypeTags.IMMUNE_TO_POISON || tag == EntityTypeTags.IMMUNE_TO_REGENERATION)
                && entity.hasEffect(ModEffects.UNDEAD);
    }

    public static boolean isSunBurnTick(LivingEntity entity) {
        if (entity.level().isBrightOutside() && !entity.level().isClientSide()) {
            float magicValue = entity.getLightLevelDependentMagicValue();
            BlockPos blockpos = BlockPos.containing(entity.getX(), entity.getEyeY(), entity.getZ());
            return !(entity.isInWaterOrRain() || entity.isInPowderSnow || entity.wasInPowderSnow)
                    && magicValue > 0.5F && entity.getRandom().nextFloat() * 30.0F < (magicValue - 0.4F) * 2.0F
                    && entity.level().canSeeSky(blockpos) &&
                    !(entity.canUseSlot(EquipmentSlot.HEAD) && entity.hasItemInSlot(EquipmentSlot.HEAD)
                    || entity.canUseSlot(EquipmentSlot.BODY) && entity.hasItemInSlot(EquipmentSlot.BODY));
        }
        return false;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        ModUtils.sinkInWater(entity, false);
        if (isSunBurnTick(entity)) {
            entity.igniteForSeconds(8.0f);
        }

        return true;
    }


}
