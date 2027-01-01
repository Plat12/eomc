package net.plat12.essenceofminecraft.data.attachment.attachments;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.fml.util.thread.EffectiveSide;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.enchantment.EnchantmentUtils;
import net.plat12.essenceofminecraft.enchantment.component.ModEnchantmentEffectComponents;
import net.plat12.essenceofminecraft.util.ModUtils;
import org.jetbrains.annotations.Nullable;


public class FoodRegenHandler implements ModUtils.FoodRegenHandlerHolder {


    public static final StreamCodec<ByteBuf, FoodRegenHandler> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, h -> h.buffer,
            ByteBufCodecs.FLOAT, h -> h.rate,
            ByteBufCodecs.INT, h -> h.remainingTicks,
            ByteBufCodecs.INT, h -> h.maxTicks,
            ByteBufCodecs.FLOAT, h -> h.exhaustion,
            ByteBufCodecs.FLOAT, h -> h.maxExhaustion,
            FoodRegenHandler::new
    );


    private float buffer;
    private float rate;
    private int remainingTicks;
    private int maxTicks;
    private float exhaustion;
    private float maxExhaustion;

    private static final float NO_CHANGE = -1f;
    private static final double EXHAUSTION_PER_SATURATION = 4D;

    public FoodRegenHandler() {

    }

    public FoodRegenHandler(float buffer, float rate, int remainingTicks, int maxTicks,
                            float exhaustion, float maxExhaustion) {
        this.buffer = buffer;
        this.rate = rate;
        this.remainingTicks = remainingTicks;
        this.maxTicks = maxTicks;
        this.exhaustion = exhaustion;
        this.maxExhaustion = maxExhaustion;
    }

    private static int rollRegenTicks(Player player, double speed) {
        double chance = speed;
        if (chance <= 0.0D) return 0;

        double satMult = ModConfig.Hunger.SATURATION_EFFECT_MULTIPLIER.get();
        MobEffectInstance saturation = player.getEffect(MobEffects.SATURATION);
        if (satMult > 0.0D && saturation != null) {
            chance *= (saturation.getAmplifier() + 1) * satMult;
        }

        Float enchantMult = EnchantmentUtils.getEnchantmentComponentValue(player, ModEnchantmentEffectComponents.NATURAL_REGENERATION_MULTIPLIER.get());
        if (enchantMult != null) {
            chance += enchantMult * chance;
        }

        if (chance <= 0.0D) {
            return 0;
        }

        int times = (int) chance;
        double fractional = chance - times;
        if (fractional > 0.0D && player.getRandom().nextDouble() < fractional) {
            times++;
        }
        return times;
    }


    private void decayExhaustion() {
        if (exhaustion > 0f) {
            exhaustion = Math.max(0f, exhaustion - passiveDecayPerTick());
        }
    }

    private void trackExhaustion() {
        if (exhaustion <= 0f) {
            exhaustion = 0f;
            maxExhaustion = 0f;
        } else {
            maxExhaustion = Math.max(maxExhaustion, exhaustion);
        }
    }

    public void tick(Player player) {
        boolean bufferEmpty = buffer <= 0;
        if (bufferEmpty && needsFood(player)) {
            decayExhaustion();
            trackExhaustion();
            return;
        }
        if (!bufferEmpty) {
            drainBuffer();
        }

        boolean regenerating = remainingTicks > 0;
        float result = regen(player);

        if (!regenerating) {
            decayExhaustion();
        } else if (result != NO_CHANGE) {
            exhaustion = result;
        }
        trackExhaustion();

        if (remainingTicks <= 0) {
            rate = 0.0f;
            remainingTicks = 0;
            maxTicks = 0;
        }
    }

    private void drainBuffer() {
        float health = buffer * ModConfig.Hunger.HEALTH_PER_SATURATION.get().floatValue();
        int ticks = (int) Math.ceil(health * ModConfig.Hunger.SECONDS_PER_HEALTH.get() * 20);
        rate = health / ticks;
        remainingTicks = ticks;
        maxTicks = ticks;
        buffer = 0;
    }


    private float regen(Player player) {
        if (remainingTicks <= 0) return NO_CHANGE;
        ModConfig.Hunger.ExhaustionEffect configuredSprintEffect = ModConfig.Hunger.SPRINTING_EFFECT.get();
        ModConfig.Hunger.ExhaustionEffect sprintEffect =
                configuredSprintEffect != ModConfig.Hunger.ExhaustionEffect.NO_EFFECT
                        && (player.isSprinting() || player.isJumping() || player.isSwimming())
                        ? configuredSprintEffect
                        : ModConfig.Hunger.ExhaustionEffect.NO_EFFECT;

        if (sprintEffect == ModConfig.Hunger.ExhaustionEffect.PAUSE_REGENERATION) return NO_CHANGE;

        double healthPerSat = ModConfig.Hunger.HEALTH_PER_SATURATION.get();
        double debt = healthPerSat > 0.0D
                ? exhaustion * healthPerSat / EXHAUSTION_PER_SATURATION
                : 0.0D;
        ModConfig.Hunger.ExhaustionEffect exhaustionEffect = debt > 0.0D
                ? ModConfig.Hunger.EXHAUSTION_EFFECT.get()
                : ModConfig.Hunger.ExhaustionEffect.NO_EFFECT;

        if (exhaustionEffect == ModConfig.Hunger.ExhaustionEffect.PAUSE_REGENERATION) {
            if (rate <= 0.0f) return 0;
            return remainingDebtToExhaustion(debt - rate, healthPerSat);
        }

        double sprintFactor = speedFactor(sprintEffect, ModConfig.Hunger.SPRINTING_MULTIPLIER.get());
        double exhaustFactor = speedFactor(exhaustionEffect, ModConfig.Hunger.EXHAUSTION_MULTIPLIER.get());
        boolean sprintWaste = sprintFactor <= 0.0D;
        boolean exhaustWaste = exhaustFactor <= 0.0D;
        double speed = (sprintWaste ? 1.0D : sprintFactor) * (exhaustWaste ? 1.0D : exhaustFactor);

        int times = Math.min(rollRegenTicks(player, speed), remainingTicks);
        if (times <= 0) return NO_CHANGE;

        remainingTicks -= times;
        float amount = rate * times;
        if (!(sprintWaste || exhaustWaste)) {
            player.heal(amount);
        }

        return exhaustionEffect == ModConfig.Hunger.ExhaustionEffect.NO_EFFECT ? 0
                : remainingDebtToExhaustion(debt - amount, healthPerSat);
    }

    public void save(ValueOutput o) {
        ValueOutput output = o.child("FoodRegenHandler");
        output.putFloat("buffer", buffer);
        output.putFloat("rate", rate);
        output.putInt("remainingTicks", remainingTicks);
        output.putInt("maxTicks", maxTicks);
        output.putFloat("exhaustion", exhaustion);
        output.putFloat("maxExhaustion", maxExhaustion);
    }

    public void load(ValueInput i) {
        ValueInput input = i.childOrEmpty("FoodRegenHandler");
        buffer = input.getFloatOr("buffer", 0.0f);
        rate = input.getFloatOr("rate", 0.0f);
        remainingTicks = input.getIntOr("remainingTicks", 0);
        maxTicks = input.getIntOr("maxTicks", 0);
        exhaustion = input.getFloatOr("exhaustion", 0.0f);
        maxExhaustion = input.getFloatOr("maxExhaustion", 0.0f);
    }

    public boolean hasSameValues(@Nullable FoodRegenHandler other) {
        return other != null && buffer == other.buffer && rate == other.rate
                && remainingTicks == other.remainingTicks && maxTicks == other.maxTicks
                && exhaustion == other.exhaustion && maxExhaustion == other.maxExhaustion;
    }

    public FoodRegenHandler copy() {
        return new FoodRegenHandler(buffer, rate, remainingTicks, maxTicks, exhaustion, maxExhaustion);
    }

    @Override
    public void eomc$setHandler(FoodRegenHandler handler) {
        this.buffer = handler.buffer;
        this.rate = handler.rate;
        this.remainingTicks = handler.remainingTicks;
        this.maxTicks = handler.maxTicks;
        this.exhaustion = handler.exhaustion;
        this.maxExhaustion = handler.maxExhaustion;
    }

    public double getProgress(Player player) {
        if (needsFood(player) || maxTicks <= 0) return 1.0D;
        return 1.0D - Math.clamp((double) remainingTicks / maxTicks, 0D, 1D);
    }

    @Override
    public double eomc$getExhaustionProgress() {
        return maxExhaustion <= 0f
                || speedFactor(ModConfig.Hunger.EXHAUSTION_EFFECT.get(),
                ModConfig.Hunger.EXHAUSTION_MULTIPLIER.getAsDouble()) >= 1.0D ?
                0.0D : Math.clamp(exhaustion / maxExhaustion, 0.0D, 1);
    }


    public boolean needsFood(Player player) {
        if (player == null) {
            if (EffectiveSide.get().isServer()) return false;
            player = ModUtils.MC.getPlayer();
        }
        return player.getHealth() < player.getMaxHealth() && (rate <= 0.0f || remainingTicks <= 0 || maxTicks <= 0);
    }

    public void eat(float saturation, Player player) {
        if (saturation < 0f || !needsFood(player)) return;
        buffer += saturation;
    }

    public void addExhaustion(float amount) {
        if (amount <= 0f) return;
        exhaustion += amount;
        maxExhaustion = Math.max(maxExhaustion, exhaustion);
    }


    @Override
    public double eomc$getProgress() {
        return getProgress(ModUtils.MC.getPlayer());
    }

    public static double speedFactor(ModConfig.Hunger.ExhaustionEffect effect, double multiplier) {
        return switch (effect) {
            case WASTE_REGENERATION, PAUSE_REGENERATION -> 0.0D;
            case SLOW_REGENERATION -> Math.max(multiplier, 0.0D);
            case NO_EFFECT -> 1.0D;
        };
    }

    private static float remainingDebtToExhaustion(double remainingDebt, double healthPerSat) {
        if (remainingDebt <= 0.0D || healthPerSat <= 0.0D) return 0;
        return (float) (remainingDebt * EXHAUSTION_PER_SATURATION / healthPerSat);
    }

    private static float passiveDecayPerTick() {
        double healthPerSat = ModConfig.Hunger.HEALTH_PER_SATURATION.get();
        double secondsPerHealth = ModConfig.Hunger.SECONDS_PER_HEALTH.get();
        if (healthPerSat <= 0.0D || secondsPerHealth <= 0.0D) return 0f;
        double healthPerTick = 1.0D / (secondsPerHealth * 20.0D);
        return (float) (healthPerTick * EXHAUSTION_PER_SATURATION / healthPerSat);
    }
}
