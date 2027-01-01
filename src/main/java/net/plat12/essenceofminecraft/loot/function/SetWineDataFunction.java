package net.plat12.essenceofminecraft.loot.function;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.block.entity.entities.CaskBlockEntity;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.data.component.components.WineData;
import net.plat12.essenceofminecraft.item.ModItems;
import net.plat12.essenceofminecraft.item.items.WineBottleItem;

import java.util.*;
import java.util.stream.Collectors;

import static net.plat12.essenceofminecraft.util.ModUtils.intRound;

public class SetWineDataFunction extends SetComponentFunction<WineData> {

    public static final MapCodec<SetWineDataFunction> CODEC = makeCodec(SetWineDataFunction::new);

    protected SetWineDataFunction(Optional<Holder<LootItemCondition>> predicates) {
        super(predicates);
    }

    public static ComponentBuilder<WineData> builder() {
        return ComponentBuilder.of(SetWineDataFunction::new);
    }

    public static LootItemFunction create() {
        return builder().build();
    }

    @Override
    protected DataComponentType<WineData> type(ItemStack item, LootContext context) {
        return ModDataComponents.WINE_DATA.get();
    }

    @Override
    protected WineData generate(ItemStack item, LootContext context) {
        RandomSource random = context.getRandom();
        ServerLevel level = context.getLevel();

        Item wineType = item.getItem();
        boolean isWanderingTrader = Optional.ofNullable(context.getOptional(LootContextParams.THIS_ENTITY))
                .map(e -> e instanceof WanderingTrader)
                .orElse(false);
        boolean isBerylWine = wineType == ModItems.BERYL_WINE_BOTTLE.get();
        long worldAge = level.getGameTime();

        int minAge = 24000;
        int maxAge = 24000 * 365;

        int effectiveMax = Math.toIntExact(Math.max(minAge * 2, Math.min(maxAge, worldAge - minAge)));
        long age = random.nextIntBetweenInclusive(minAge, effectiveMax);
        long bottlingTime = worldAge - age;
        GlobalPos bottlingLocation = generateBottlingLocation(random, context, level, isWanderingTrader);
        float bottlingTemperature = WineBottleItem.getTemperature(level, bottlingLocation.pos());

        MobEffectInstance innateEffect = generateInnateEffect(random, wineType, isBerylWine);

        int effectCount = random.nextIntBetweenInclusive(1, 4);
        List<MobEffectInstance> effects = generateAdditiveEffects(random, effectCount,
                isBerylWine && effectCount > CaskBlockEntity.OPTIMAL_BERYL_WINE_EFFECTS,
                wineType == ModItems.GLOWING_WINE_BOTTLE.get() ? 2 : 1);

        return new WineData(bottlingLocation, bottlingTime, effects, innateEffect, bottlingTemperature);
    }

    private GlobalPos generateBottlingLocation(RandomSource random, LootContext context,
                                               ServerLevel level, boolean isWanderingTrader) {
        BlockPos origin = BlockPos.containing(
                Optional.ofNullable(context.getOptional(LootContextParams.ORIGIN))
                        .orElse(new Vec3(0, 64, 0)));

        int maxDistance = isWanderingTrader ? 6000 : 100;
        int distance = random.nextIntBetweenInclusive(30, maxDistance);
        double angle = random.nextDouble() * Math.TAU;

        int xDiff = intRound(distance * Math.cos(angle));
        int zDiff = intRound(distance * Math.sin(angle));

        return GlobalPos.of(level.dimension(), origin.offset(xDiff, 0, zDiff));
    }

    private MobEffectInstance generateInnateEffect(RandomSource random, Item wineType, boolean isBerylWine) {
        if (isBerylWine) {
            Holder<MobEffect> effect = CaskBlockEntity.BERYL_WINE_EFFECTS
                    .get(random.nextInt(CaskBlockEntity.BERYL_WINE_EFFECTS.size()));
            int duration = CaskBlockEntity.BERYL_WINE_INNATE_EFFECT_DURATION * 1200;
            return new MobEffectInstance(effect, duration);
        }
        return CaskBlockEntity.INNATE_EFFECTS.get(wineType);
    }

    private List<MobEffectInstance> generateAdditiveEffects(RandomSource random, int effectCount,
                                                            boolean isPenalised, int durationMultiplier) {
        List<Holder<MobEffect>> allEffects = new ArrayList<>(CaskBlockEntity.ADDITIVE_MAP.values());
        Collections.shuffle(allEffects, new Random(random.nextLong()));

        return allEffects.subList(0, Math.min(effectCount, allEffects.size()))
                .stream()
                .map(effect -> buildEffectInstance(random, effect, isPenalised, durationMultiplier))
                .collect(Collectors.toList());
    }

    private MobEffectInstance buildEffectInstance(RandomSource random, Holder<MobEffect> effect,
                                                  boolean isPenalised, int durationMultiplier) {
        int simulatedCount = random.nextIntBetweenInclusive(16, 192);
        double countRatio = simulatedCount / 256.0;

        int simulatedBottleCount = Math.max(1, (int) Math.ceil(
                random.nextIntBetweenInclusive(1, 128) * CaskBlockEntity.BOTTLES_PER_INGREDIENT));

        double totalDuration = countRatio * CaskBlockEntity.TOTAL_EFFECT_DURATION_AT_4_STACKS * 1200;
        int duration = (int) Math.ceil(totalDuration / simulatedBottleCount);
        int amplifier = intRound(countRatio * CaskBlockEntity.EFFECT_AMPLIFIER_AT_4_STACKS);

        if (isPenalised) duration /= 2;
        duration *= durationMultiplier;

        return new MobEffectInstance(effect, duration, amplifier, true, true);
    }

    @Override
    public MapCodec<SetWineDataFunction> codec() {
        return CODEC;
    }
}
