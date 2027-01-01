package net.plat12.essenceofminecraft.loot.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record EssenceLootConfig(int minEssence, int maxEssence, float chance) {
    public static final Codec<EssenceLootConfig> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.INT.fieldOf("min_essence").forGetter(EssenceLootConfig::minEssence),
                    Codec.INT.fieldOf("max_essence").forGetter(EssenceLootConfig::maxEssence),
                    Codec.floatRange(0.0f, 1.0f).fieldOf("chance").forGetter(EssenceLootConfig::chance)
            ).apply(instance, EssenceLootConfig::new));


    public static EssenceLootConfig guaranteed(int minEssence, int maxEssence) {
        return new EssenceLootConfig(minEssence, maxEssence, 1.0f);
    }
}
