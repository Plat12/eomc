package net.plat12.essenceofminecraft.particle.particles.types;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.plat12.essenceofminecraft.particle.particles.options.SplineParticleOption;

public class SplineParticleType extends ParticleType<SplineParticleOption> {
    public SplineParticleType() {
        super(false);
    }

    @Override
    public MapCodec<SplineParticleOption> codec() {
        return SplineParticleOption.CODEC;
    }

    @Override
    public StreamCodec<? super RegistryFriendlyByteBuf, SplineParticleOption> streamCodec() {
        return SplineParticleOption.STREAM_CODEC;
    }
}
