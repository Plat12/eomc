package net.plat12.essenceofminecraft.data.component.components;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.ItemStack;

public record CaskData(long sealingTime, long completionTime, double fermentationProgress, int maxWineAmount,
                       int wineAmount, ItemStack wine) {
    public static final Codec<CaskData> CODEC = RecordCodecBuilder.create(builder -> builder.group(
            Codec.LONG.fieldOf("sealing_time").forGetter(CaskData::sealingTime),
            Codec.LONG.fieldOf("completion_time").forGetter(CaskData::completionTime),
            Codec.DOUBLE.fieldOf("fermentation_progress").forGetter(CaskData::fermentationProgress),
            Codec.INT.fieldOf("max_wine_amount").forGetter(CaskData::maxWineAmount),
            Codec.INT.fieldOf("wine_amount").forGetter(CaskData::wineAmount),
            ItemStack.CODEC.fieldOf("wine").forGetter(CaskData::wine)
    ).apply(builder, CaskData::new));

}
