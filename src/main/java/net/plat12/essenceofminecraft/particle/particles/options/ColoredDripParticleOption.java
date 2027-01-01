package net.plat12.essenceofminecraft.particle.particles.options;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.plat12.essenceofminecraft.particle.ModParticles;

public record ColoredDripParticleOption(int color, float alpha, DripState state) implements ParticleOptions {

    public static final MapCodec<ColoredDripParticleOption> CODEC =
            RecordCodecBuilder.mapCodec((o) ->
                    o.group(ExtraCodecs.RGB_COLOR_CODEC.fieldOf("color").forGetter(ColoredDripParticleOption::color),
                                    ExtraCodecs.POSITIVE_FLOAT.fieldOf("alpha").forGetter(ColoredDripParticleOption::alpha),
                                    Codec.INT.fieldOf("state").forGetter(ColoredDripParticleOption::stateOrdinal))
                            .apply(o, ColoredDripParticleOption::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, ColoredDripParticleOption> STREAM_CODEC;

    static {
        STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.INT, ColoredDripParticleOption::color,
                ByteBufCodecs.FLOAT, ColoredDripParticleOption::alpha,
                ByteBufCodecs.INT, ColoredDripParticleOption::stateOrdinal,
                ColoredDripParticleOption::new);
    }

    public ColoredDripParticleOption(int color, float alpha, int state) {
        this(color, alpha, DripState.values()[state]);
    }

    public ColoredDripParticleOption(int color, float alpha) {
        this(color, alpha, DripState.HANGING);
    }

    public int stateOrdinal() {
        return state.ordinal();
    }

    @Override
    public ParticleType<?> getType() {
        return switch (state) {
            case HANGING -> ModParticles.HANGING_COLORED_DROPLET.get();
            case FALLING -> ModParticles.FALLING_COLORED_DROPLET.get();
            case LANDING -> ModParticles.LANDING_COLORED_DROPLET.get();
        };
    }

    public enum DripState {
        HANGING,
        FALLING,
        LANDING;

        public String toString() {
            return this.name().toLowerCase();
        }
    }
}

