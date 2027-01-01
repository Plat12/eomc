package net.plat12.essenceofminecraft.effect;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.effect.effects.*;
import net.plat12.essenceofminecraft.sound.ModSounds;

public class ModEffects {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, EssenceOfMinecraft.MOD_ID);

    public static final Holder<MobEffect> REACH = MOB_EFFECTS.register("reach",
            () -> new BaseEffect(MobEffectCategory.BENEFICIAL, 0xDF8367)
                    .addAttributeModifier(Attributes.BLOCK_INTERACTION_RANGE,
                            EssenceOfMinecraft.modIdentifier("reach_block"), 1f, AttributeModifier.Operation.ADD_VALUE)

                    .addAttributeModifier(Attributes.ENTITY_INTERACTION_RANGE,
                            EssenceOfMinecraft.modIdentifier("reach_entity"), 1f, AttributeModifier.Operation.ADD_VALUE));

    public static final Holder<MobEffect> SHRINKING = MOB_EFFECTS.register("shrinking",
            () -> new ScaleEffect(MobEffectCategory.NEUTRAL, 0XA3B62E, false));

    public static final Holder<MobEffect> GROWING = MOB_EFFECTS.register("growing",
            () -> new ScaleEffect(MobEffectCategory.NEUTRAL, 0X582310, true));

    public static final Holder<MobEffect> INEBRIATED = MOB_EFFECTS.register("inebriated",
            () -> new BaseEffect(MobEffectCategory.HARMFUL, 0x7A2842));



    public static final Holder<MobEffect> STEADFAST = MOB_EFFECTS.register("steadfast",
            () -> new BaseEffect(MobEffectCategory.BENEFICIAL, 0xC68884)
                    .addAttributeModifier(Attributes.KNOCKBACK_RESISTANCE,
                            EssenceOfMinecraft.modIdentifier("steadfast_knockback"), 0.5f, AttributeModifier.Operation.ADD_VALUE)
                    .addAttributeModifier(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE,
                            EssenceOfMinecraft.modIdentifier("steadfast_explosion_knockback"), 0.5f, AttributeModifier.Operation.ADD_VALUE));


    public static final Holder<MobEffect> AMPHIBIOUS = MOB_EFFECTS.register("amphibious",
            () -> new BaseEffect(MobEffectCategory.BENEFICIAL, 0xB8B671)
                    .addAttributeModifier(Attributes.OXYGEN_BONUS,
                            EssenceOfMinecraft.modIdentifier("amphibious_air_capacity"), 0.5f, AttributeModifier.Operation.ADD_VALUE));


    public static final Holder<MobEffect> SPIKY = MOB_EFFECTS.register("spiky",
            () -> new SpikyEffect(MobEffectCategory.BENEFICIAL, 0x314A40));

    public static final Holder<MobEffect> ZAPPED = MOB_EFFECTS.register("zapped",
            () -> new ZappedEffect(MobEffectCategory.HARMFUL, 0x314A40).withSoundOnAdded(ModSounds.ACCUMULATOR_AMBIENT.get()));

    public static final Holder<MobEffect> UNDEAD = MOB_EFFECTS.register("undead",
            () -> new UndeadEffect(MobEffectCategory.HARMFUL, 0x7DB65C).withSoundOnAdded(ModSounds.UNDEATH.get()));

    public static final Holder<MobEffect> RUSH = MOB_EFFECTS.register("rush", () ->
            new RushOrCrashEffect(0x63cbed, true));

    public static final Holder<MobEffect> CRASH = MOB_EFFECTS.register("crash", () ->
            new RushOrCrashEffect(0xed8935, false));

    public static final Holder<MobEffect> PURITY = MOB_EFFECTS.register("purity", () ->
            new PurityOrCorruptionEffect(0xf3e461, true));

    public static final Holder<MobEffect> CORRUPTION = MOB_EFFECTS.register("corruption", () ->
            new PurityOrCorruptionEffect(0x3c1761, false));

    public static final Holder<MobEffect> FRAILTY = MOB_EFFECTS.register("frailty", () ->
            new BaseEffect(MobEffectCategory.HARMFUL, 0x5a564b));


    public static void register(IEventBus eventBus) {
        MOB_EFFECTS.register(eventBus);
    }
}
