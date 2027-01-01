package net.plat12.essenceofminecraft.data.component.components;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.List;
import java.util.Optional;

public record WineData(GlobalPos bottlingLocation, long bottlingTime, List<MobEffectInstance> baseEffects,
                       MobEffectInstance innateEffect, float bottlingTemperature) {
    public static final Codec<WineData> CODEC = RecordCodecBuilder.create(builder -> builder.group(
            GlobalPos.CODEC.fieldOf("bottling_location").forGetter(WineData::bottlingLocation),
            Codec.LONG.fieldOf("bottling_time").forGetter(WineData::bottlingTime),
            Codec.list(MobEffectInstance.CODEC).fieldOf("base_effects").forGetter(WineData::baseEffects),
            MobEffectInstance.CODEC.optionalFieldOf("innate_effect").forGetter(wineData -> Optional.ofNullable(wineData.innateEffect)),
            Codec.FLOAT.fieldOf("bottling_temperature").forGetter(WineData::bottlingTemperature)
    ).apply(builder,
            (loc, time, effects, innate, temp)
                    -> new WineData(loc, time, effects, innate.orElse(null), temp)));


}
