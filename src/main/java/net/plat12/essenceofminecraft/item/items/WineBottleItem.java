package net.plat12.essenceofminecraft.item.items;

import com.ibm.icu.impl.Pair;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.data.component.components.WineData;
import net.plat12.essenceofminecraft.data.gen.advancement.ModAdvancements;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.effect.ModEffects;
import net.plat12.essenceofminecraft.util.ModUtils;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import static net.minecraft.world.item.component.Consumables.defaultFood;
import static net.plat12.essenceofminecraft.util.ModUtils.*;

public class WineBottleItem extends Item {
    public static final int TICKS_IN_A_YEAR = 24000 * 360;
    public static final String TOOLTIP_KEY = "tooltip.essenceofminecraft.wine";
    public static final WineData DEFAULT_DATA =
            new WineData(GlobalPos.of(Level.OVERWORLD, new BlockPos(0, 64, 0)), 0, List.of(), null, 0.5f);
    private final double foodAgingFactor;
    private final double potencyAgingFactor;
    private final double durationAgingFactor;
    private final int baseHunger;
    private final float baseSaturation;
    private final AgingReason agingReason;


    public WineBottleItem(Properties properties, int baseHunger, float baseSaturation,
                          double foodAgingFactor, double potencyAgingFactor, double durationAgingFactor, AgingReason agingReason) {
        super(properties.food(new FoodProperties.Builder().nutrition(baseHunger).saturationModifier(baseSaturation).alwaysEdible().build(),
                        defaultFood().sound(SoundEvents.GENERIC_DRINK).animation(ItemUseAnimation.DRINK)
                                .hasConsumeParticles(false).build())
                .component(ModDataComponents.WINE_DATA, DEFAULT_DATA)
                .usingConvertsTo(Items.GLASS_BOTTLE));
        this.foodAgingFactor = foodAgingFactor;
        this.potencyAgingFactor = potencyAgingFactor;
        this.durationAgingFactor = durationAgingFactor;
        this.agingReason = agingReason;
        this.baseHunger = baseHunger;
        this.baseSaturation = baseSaturation;
    }

    public WineBottleItem(Properties properties, int baseHunger, float baseSaturation,
                          double foodAgingFactor, double potencyAgingFactor, double durationAgingFactor) {
        this(properties, baseHunger, baseSaturation, foodAgingFactor, potencyAgingFactor, durationAgingFactor, AgingReason.TIME);

    }

    public WineBottleItem(Properties properties, int baseHunger, float baseSaturation, double agingFactor) {
        this(properties, baseHunger, baseSaturation, agingFactor, agingFactor, agingFactor, AgingReason.TIME);
    }


    public WineBottleItem(Properties properties, int baseHunger, float baseSaturation, double foodAgingFactor,
                          double effectAgingFactor) {
        this(properties, baseHunger, baseSaturation, foodAgingFactor, effectAgingFactor, effectAgingFactor, AgingReason.TIME);
    }

    private static @NotNull String getTemperatureDescriptor(double tempDiff) {
        String levelKey;
        if (tempDiff < -2.0) levelKey = "temp_glacial";
        else if (tempDiff < -1.0) levelKey = "temp_freezing";
        else if (tempDiff < -0.5) levelKey = "temp_cold";
        else if (tempDiff < 0.0) levelKey = "temp_cool";
        else if (tempDiff < 0.5) levelKey = "temp_tepid";
        else if (tempDiff < 1.0) levelKey = "temp_warm";
        else if (tempDiff < 2.0) levelKey = "temp_hot";
        else if (tempDiff < 3.0) levelKey = "temp_searing";
        else if (tempDiff < 4.0) levelKey = "temp_scorching";
        else levelKey = "temp_blazing";
        return levelKey;
    }

    public static float getTemperature(Level level, BlockPos pos) {
        return getTemperatureAt(level, pos) + (ModUtils.isUltraWarm(level.dimensionType()) ? 2.0f : 0f);
    }

    private static Component formatAgeText(long ageInDays) {
        List<Component> parts = new ArrayList<>();
        long remainingDays = ageInDays;
        if (ageInDays >= 30) {
            remainingDays = addAgePart(parts, "years", remainingDays, 360);
            remainingDays = addAgePart(parts, "months", remainingDays, 30);
        } else {
            remainingDays = addAgePart(parts, "weeks", remainingDays, 7);
        }
        addAgePart(parts, "days", remainingDays, 1);
        return getText("age", ComponentUtils.formatList(parts, ComponentUtils.DEFAULT_SEPARATOR))
                .withStyle(ChatFormatting.GRAY);
    }

    private static long addAgePart(List<Component> parts, String unit, long days, int daysPerUnit) {
        long count = days / daysPerUnit;
        if (count > 0) {
            parts.add(pluralTranslatable(TOOLTIP_KEY + "." + unit, count));
        }
        return days % daysPerUnit;
    }

    private static MutableComponent getText(String key, Object... args) {
        return Component.translatable(TOOLTIP_KEY + "." + key, args);
    }

    private static Component ordinal(int number) {
        String key = (number / 10) % 10 == 1 ? "ordinal" : switch (number % 10) {
            case 1 -> "ordinal_1";
            case 2 -> "ordinal_2";
            case 3 -> "ordinal_3";
            default -> "ordinal";
        };
        return getText(key, number);
    }

    private boolean isSameWine(ItemStack stack) {
        return (stack.getItem() == this) && stack.has(ModDataComponents.WINE_DATA);
    }

    public long getAge(Level level, ItemStack stack, GlobalPos currentPos) {
        if (!isSameWine(stack)) {
            return -1;
        }
        WineData wineData = stack.get(ModDataComponents.WINE_DATA);
        return switch (this.agingReason) {
            case TIME -> level.getGameTime() - wineData.bottlingTime();
            case DISTANCE -> (long) getCrossDimensionalDistance(level, wineData.bottlingLocation(), currentPos);
            case TEMPERATURE ->
                    Math.round((getTemperature(level, currentPos.pos()) - wineData.bottlingTemperature()) * 1000f);

        };

    }

    private double getScaledAge(Level level, ItemStack stack, GlobalPos currentPos) {
        long age = Math.max(0, getAge(level, stack, currentPos));
        return switch (agingReason) {
            case TIME ->
                    ((double) age / TICKS_IN_A_YEAR) / ModConfig.Progression.Homesteading.Wine.PEAK_YEARS.getAsDouble();
            case DISTANCE ->
                    ((double) age / 1000D) / ModConfig.Progression.Homesteading.Wine.PEAK_KILOMETERS.getAsDouble();
            case TEMPERATURE ->
                    ((double) age / 1000D) / ModConfig.Progression.Homesteading.Wine.PEAK_TEMPERATURE.getAsDouble();
        };

    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> components, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, components, flag);
        if (context.level() != null && context.level().isClientSide()) {
            Level level = context.level();
            GlobalPos pos = GlobalPos.of(level.dimension(), MC.getPos().above());
            WineData wineData = stack.get(ModDataComponents.WINE_DATA);
            if (wineData != null) {
                long age = getAge(context.level(), stack, pos);
                boolean inDifferentDimension = wineData.bottlingLocation().dimension() != pos.dimension();
                appendAgeTooltip(wineData.bottlingTime(), age, components, getDimensionName(wineData.bottlingLocation().dimension()),
                        inDifferentDimension, wineData.bottlingTemperature());
                appendEffectsTooltip(components, stack, level, pos, wineData.innateEffect() != null);
            }
        }

    }

    public List<MobEffectInstance> getEffects(Level level, ItemStack stack, GlobalPos currentPos) {
        if (!isSameWine(stack)) {
            return List.of();
        }
        WineData wineData = stack.get(ModDataComponents.WINE_DATA);
        List<MobEffectInstance> effects = new ArrayList<>();
        if (wineData.innateEffect() != null) {
            effects.add(new MobEffectInstance(wineData.innateEffect()));
        }
        double scaledAge = getScaledAge(level, stack, currentPos);
        if (scaledAge <= 0.0D) {
            return effects;
        }
        List<MobEffectInstance> baseEffects = wineData.baseEffects();
        double potencyScalar = ModConfig.Progression.Homesteading.Wine.PEAK_POTENCY_BONUS.getAsDouble() * scaledAge
                * potencyAgingFactor;
        double durationScalar = 1D
                + ModConfig.Progression.Homesteading.Wine.PEAK_DURATION_BONUS.getAsDouble() * scaledAge
                * durationAgingFactor;
        for (MobEffectInstance effect : baseEffects) {
            int potency = effect.getAmplifier();
            int scaledPotency = Math.toIntExact(Math.clamp(Math.round(
                            potency + (potency + 1) * potencyScalar),
                    0, 255));
            int scaledDuration = Math.clamp(Math.round(effect.getDuration() * durationScalar), 0, Integer.MAX_VALUE);

            effects.add(new MobEffectInstance(effect.getEffect(), scaledDuration, scaledPotency,
                    effect.isAmbient(), effect.isVisible()));
        }
        return effects;
    }

    public Pair<Integer, Float> getAdditionalHungerAndSaturation(Level level, ItemStack stack, GlobalPos currentPos) {
        if (!isSameWine(stack)) {
            return Pair.of(0, 0f);
        }
        double scaledAge = getScaledAge(level, stack, currentPos);
        double scalar =
                foodAgingFactor * ModConfig.Progression.Homesteading.Wine.PEAK_FOOD_BONUS.getAsDouble() * scaledAge;
        int hunger = intRound(baseHunger * scalar);
        float saturation = (float) (baseSaturation * scalar);
        return Pair.of(hunger, saturation);
    }

    private void appendEffectsTooltip(Consumer<Component> components, ItemStack stack, Level level, GlobalPos pos, boolean hasInnate) {
        List<MobEffectInstance> effects = this.getEffects(level, stack, pos);

        for (int i = 0; i < effects.size(); i++) {
            MobEffectInstance effect = effects.get(i);

            Component effectName = Component.translatable(effect.getEffect().value().getDescriptionId());

            String romanNumeral = romanNumeral(effect.getAmplifier() + 1);

            int totalSeconds = effect.getDuration() / 20;
            int hours = totalSeconds / 3600;
            int minutes = (totalSeconds % 3600) / 60;
            int seconds = totalSeconds % 60;
            String formattedDuration = String.format("%d:%02d:%02d", hours, minutes, seconds);

            ChatFormatting formatting = (hasInnate && i == 0) ? ChatFormatting.YELLOW : ChatFormatting.BLUE;

            Component effectText = Component.translatable("potion.withDuration",
                    Component.translatable("potion.withAmplifier", effectName, romanNumeral),
                    formattedDuration).withStyle(formatting);

            components.accept(effectText);
        }
    }

    private void appendTimeAgeTooltip(long age, Consumer<Component> components) {
        long ageInDays = age / 24000L;
        if (ageInDays < 1) {
            return;
        }

        components.accept(formatAgeText(ageInDays));
    }

    public void consume(Level level, ItemStack stack, GlobalPos currentPos, Player player) {
        if (!isSameWine(stack)) {
            return;
        }
        Pair<Integer, Float> foodAdditives = getAdditionalHungerAndSaturation(level, stack, currentPos);
        player.getFoodData().eat(new FoodProperties(foodAdditives.first, foodAdditives.second, false));

        List<MobEffectInstance> effects = getEffects(level, stack, currentPos);
        int inebriateDuration = effects.stream().mapToInt(MobEffectInstance::getDuration).max().orElse(0);
        if (inebriateDuration > 0) {
            if (player.hasEffect(ModEffects.INEBRIATED)) {
                int amplifier = Optional.ofNullable(player.getEffect(MobEffects.NAUSEA))
                        .map(MobEffectInstance::getAmplifier).orElse(-1) + 1;
                player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, inebriateDuration, amplifier, false, true));
                if (player instanceof ServerPlayer serverPlayer) {
                    ModAdvancements.grantCriterion(serverPlayer, "inebriated");
                }
            }
            player.addEffect(new MobEffectInstance(ModEffects.INEBRIATED, inebriateDuration, 0,
                    false, true));

        }
        effects.forEach(player::addEffect);
        if (player instanceof ServerPlayer serverPlayer) {
            ModAdvancements.grantCriterion(serverPlayer, stack.getItem());
            if (this.agingReason == AgingReason.TIME && getAge(level, stack, currentPos) >= TICKS_IN_A_YEAR * 8) {
                ModAdvancements.grantCriterion(serverPlayer, "drink_aged_wine");
            }

        }


    }

    private void appendAgeTooltip(long bottlingTime, long age, Consumer<Component> components, Component dimension, boolean inDifferentDimension, float temp) {
        appendBottlingDateTooltip(bottlingTime, components, dimension, inDifferentDimension, temp);
        if (this.agingReason == AgingReason.TIME) {
            appendTimeAgeTooltip(age, components);
        } else if (this.agingReason == AgingReason.TEMPERATURE) {
            appendTemperatureTooltip(age, components);
        } else {
            appendDistanceTooltip(age, components);
        }
    }

    private void appendTemperatureTooltip(long age, Consumer<Component> components) {
        double tempDiff = age / 1000.0;
        components.accept(getText("feels", getText(getTemperatureDescriptor(tempDiff))).withStyle(ChatFormatting.GRAY));
    }

    private void appendBottlingDateTooltip(long bottlingTime, Consumer<Component> components, Component dimension, boolean inDifferentDimension, float temp) {
        long bottlingDate = Math.max(0, bottlingTime) / 24000;
        int bottlingDay = (int) (bottlingDate % 30) + 1;
        int bottlingMonth = (int) ((bottlingDate / 30) % 12) + 1;
        int bottlingYear = (int) (bottlingDate / 360) + 1;

        components.accept(getText("bottled_on", ordinal(bottlingDay), ordinal(bottlingMonth), ordinal(bottlingYear))
                .withStyle(ChatFormatting.GRAY));
        if (inDifferentDimension && this.agingReason == AgingReason.DISTANCE) {
            components.accept(getText("in", dimension).withStyle(ChatFormatting.GRAY));
        }

        if (this.agingReason == AgingReason.TEMPERATURE) {
            components.accept(getText("bottled_in_place", getText(getTemperatureDescriptor(temp)))
                    .withStyle(ChatFormatting.GRAY));
        }

    }

    private void appendDistanceTooltip(long distance, Consumer<Component> components) {
        MutableComponent text;
        if (distance == 0) {
            text = getText("here");
        } else if (distance >= 1000) {
            text = getText("distance_km", String.format("%.1f", distance / 1000.0));
        } else {
            text = getText("distance_m", distance);
        }
        components.accept(text.withStyle(ChatFormatting.GRAY));
    }

    public enum AgingReason {
        TIME,
        DISTANCE,
        TEMPERATURE
    }


}
