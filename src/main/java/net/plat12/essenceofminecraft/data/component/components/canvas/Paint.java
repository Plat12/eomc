package net.plat12.essenceofminecraft.data.component.components.canvas;

import com.google.common.math.IntMath;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;
import net.plat12.essenceofminecraft.util.ModUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

import static net.plat12.essenceofminecraft.util.ModUtils.pluralTranslatable;


public class Paint implements TooltipProvider {
    public static final int DURABILITY_PER_DYE = 48;
    public static final int MAX_DYES_PER_PAINT = 128;
    public static final int MAX_DURABILITY = DURABILITY_PER_DYE * (MAX_DYES_PER_PAINT + 1);
    public static final Codec<Paint> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ModUtils.mapCodec(DyeColor.CODEC, Codec.INT).fieldOf("color_counts").forGetter(p -> p.colorCounts),
            Codec.INT.fieldOf("color").forGetter(p -> p.color),
            Codec.BOOL.fieldOf("glowing").forGetter(p -> p.glowing)
    ).apply(instance, Paint::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, Paint> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.map(HashMap::new, DyeColor.STREAM_CODEC, ByteBufCodecs.INT),
            p -> p.colorCounts,
            ByteBufCodecs.INT,
            p -> p.color,
            ByteBufCodecs.BOOL,
            p -> p.glowing,
            Paint::new
    );
    public static int GLOWING_ONLY_COLOR = 0xFF80FFC0;
    private final Map<DyeColor, Integer> colorCounts = new HashMap<>();
    private int color = 0;
    private boolean glowing = false;


    public Paint() {
    }


    public Paint(Map<DyeColor, Integer> colorCounts, int color, boolean glowing) {
        this.colorCounts.putAll(colorCounts);
        this.color = color;
        this.glowing = glowing;
    }

    public int getColor() {
        return isGlowingOnly() ? GLOWING_ONLY_COLOR : color;
    }

    public Map<DyeColor, Integer> getColorCounts() {
        return colorCounts;
    }

    public boolean isGlowing() {
        return glowing;
    }

    public boolean isGlowingOnly() {
        return glowing && colorCounts.isEmpty();
    }


    @Override
    public void addToTooltip(Item.TooltipContext tooltipContext, Consumer<Component> consumer, TooltipFlag tooltipFlag, DataComponentGetter dataComponentGetter) {
        if (colorCounts.isEmpty()) return;
        int gcd = colorCounts.values().stream().reduce(0, IntMath::gcd);
        colorCounts.entrySet().stream()
                .sorted(Map.Entry.<DyeColor, Integer>comparingByValue().reversed())
                .forEach(e -> consumer.accept(pluralTranslatable("tooltip.essenceofminecraft.paint.parts",
                        e.getValue() / gcd, Component.translatable("color.minecraft." + e.getKey().getName()))
                        .withStyle(ChatFormatting.GRAY)));
    }


    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Paint paint)) return false;
        return getColor() == paint.getColor() && isGlowing() == paint.isGlowing()
                && Objects.equals(getColorCounts(), paint.getColorCounts());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getColorCounts(), getColor(), isGlowing());
    }

}
