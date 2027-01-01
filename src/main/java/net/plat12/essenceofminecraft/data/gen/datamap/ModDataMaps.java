package net.plat12.essenceofminecraft.data.gen.datamap;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.plat12.essenceofminecraft.util.ModUtils;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;

public class ModDataMaps {

    public static final DataMapType<Item, Double> SIFTER_FILL_CHANCES =
            register("sifter_fill_chances", Registries.ITEM, Codec.DOUBLE);

    public static final DataMapType<MobEffect, EffectPotionData> EFFECT_POTION_DATA =
            register("effect_potion_data", Registries.MOB_EFFECT, EffectPotionData.CODEC);

    public static final DataMapType<Item, Holder<MobEffect>> POTION_INGREDIENTS =
            register("potion_ingredients", Registries.ITEM, MobEffect.CODEC);

    public static final DataMapType<Item, Integer> ESSENCE_VALUES =
            register("essence_values", Registries.ITEM, Codec.INT);


    public static final DataMapType<Item, Integer> SUPERHEAT_TICKS =
            register("superheat_ticks", Registries.ITEM, Codec.INT);


    public static final DataMapType<DimensionType, Double> GRAVITY_MULTIPLIERS =
            register("gravity_multipliers", Registries.DIMENSION_TYPE, Codec.DOUBLE);

    public static final DataMapType<Block, Holder<Block>> SHAPER_CONVERSIONS =
            register("shaper_conversions", Registries.BLOCK, BuiltInRegistries.BLOCK.holderByNameCodec());

    public static final DataMapType<Block, Holder<Block>> SAPLINGS_FROM_LEAVES =
            register("saplings_from_leaves", Registries.BLOCK, BuiltInRegistries.BLOCK.holderByNameCodec());


    public static final DataMapType<MobEffect, Pair<Holder<MobEffect>, Holder<MobEffect>>> EFFECT_MIXES =
            register("effect_mixes", Registries.MOB_EFFECT, ModUtils.pairCodec(MobEffect.CODEC, MobEffect.CODEC));


    public static double getSifterFillChance(ItemStack stack) {
        Double chance = stack.getData(SIFTER_FILL_CHANCES);
        return Math.clamp(chance != null ? chance : 0D, 0D, 1D);
    }

    public static Block getShaperConversion(BlockState state) {
        return Optional.ofNullable(state.typeHolder().getData(SHAPER_CONVERSIONS))
                .map(Holder::value).orElse(null);
    }

    public static @Nullable Block getSaplingFromLeaves(BlockState state) {
        return Optional.ofNullable(state.typeHolder().getData(SAPLINGS_FROM_LEAVES))
                .map(Holder::value).orElse(null);
    }


    private static <A, B> DataMapType<A, B> register(String id, ResourceKey<Registry<A>> registry, Codec<B> codec) {
        return DataMapType.builder(modIdentifier(id), registry, codec).build();
    }


    public record EffectPotionData(Optional<Holder<MobEffect>> corrupted, int defaultDuration) {


        public static final Codec<EffectPotionData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ExtraCodecs.optionalEmptyMap(MobEffect.CODEC).fieldOf("corrupted").forGetter(EffectPotionData::corrupted),
                Codec.INT.fieldOf("defaultDuration").forGetter(EffectPotionData::defaultDuration)
        ).apply(instance, EffectPotionData::new));

        public static EffectPotionData create(Holder<MobEffect> corrupted, int defaultDuration) {
            return new EffectPotionData(Optional.ofNullable(corrupted), defaultDuration);
        }

        public static EffectPotionData create(int defaultDuration) {
            return create(null, defaultDuration);
        }

        public static EffectPotionData create(Holder<MobEffect> corrupted) {
            return create(corrupted, 1);
        }

        public static EffectPotionData create() {
            return create(1);
        }


    }
}
