package net.plat12.essenceofminecraft.particle.particles.types;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.plat12.essenceofminecraft.particle.particles.options.ColoredDripParticleOption;

public class ColoredDripParticleType extends ParticleType<ColoredDripParticleOption> {
    public ColoredDripParticleType() {
        super(false);
    }

    @Override
    public MapCodec<ColoredDripParticleOption> codec() {
        return ColoredDripParticleOption.CODEC;
    }

    @Override
    public StreamCodec<? super RegistryFriendlyByteBuf, ColoredDripParticleOption> streamCodec() {
        return ColoredDripParticleOption.STREAM_CODEC;
    }
}
