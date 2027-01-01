package net.plat12.essenceofminecraft.effect.effects;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.List;

public class PurityOrCorruptionEffect extends XorYEffect {

    private final MobEffectCategory removedCategory;

    public PurityOrCorruptionEffect(int pColor, boolean purity) {
        super(purity ? MobEffectCategory.BENEFICIAL : MobEffectCategory.HARMFUL, pColor, purity);
        removedCategory = purity ? MobEffectCategory.HARMFUL : MobEffectCategory.BENEFICIAL;
    }

    @Override
    public void onEffectAdded(LivingEntity mob, int amplifier) {
        super.onEffectAdded(mob, amplifier);


        List<Holder<MobEffect>> toRemove = null;
        for (MobEffectInstance instance : mob.getActiveEffects()) {
            Holder<MobEffect> holder = instance.getEffect();
            MobEffect effect = holder.value();
            if (effect.getCategory() == removedCategory
                    && !(effect instanceof PurityOrCorruptionEffect)) {
                if (toRemove == null) toRemove = new ArrayList<>(2);
                toRemove.add(holder);
            }
        }

        if (toRemove != null) {
            for (Holder<MobEffect> holder : toRemove) {
                mob.removeEffect(holder);
            }
        }
    }
}
