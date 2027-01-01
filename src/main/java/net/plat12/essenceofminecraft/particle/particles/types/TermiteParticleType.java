package net.plat12.essenceofminecraft.particle.particles.types;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.plat12.essenceofminecraft.particle.particles.options.TermiteParticleOption;

public class TermiteParticleType extends ParticleType<TermiteParticleOption> {
    public TermiteParticleType() {
        super(false);
    }

    @Override
    public MapCodec<TermiteParticleOption> codec() {
        return TermiteParticleOption.CODEC;
    }

    @Override
    public StreamCodec<? super RegistryFriendlyByteBuf, TermiteParticleOption> streamCodec() {
        return TermiteParticleOption.STREAM_CODEC;
    }
}
