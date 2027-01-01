package net.plat12.essenceofminecraft.particle.particles.options;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.particle.ModParticles;
import net.plat12.essenceofminecraft.particle.particles.TermiteParticle.TermiteType;

public record TermiteParticleOption(Direction direction, Vec3 target, TermiteType type) implements ParticleOptions {


    public static final MapCodec<TermiteParticleOption> CODEC =
            RecordCodecBuilder.mapCodec((o) ->
                    o.group(
                            Codec.INT.fieldOf("direction").forGetter(TermiteParticleOption::directionOrdinal),
                            Vec3.CODEC.fieldOf("target").forGetter(TermiteParticleOption::target),
                            Codec.INT.fieldOf("type").forGetter(TermiteParticleOption::typeOrdinal)
                    ).apply(o, TermiteParticleOption::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, TermiteParticleOption> STREAM_CODEC;

    static {
        STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.INT, TermiteParticleOption::directionOrdinal,
                ByteBufCodecs.DOUBLE, TermiteParticleOption::targetX,
                ByteBufCodecs.DOUBLE, TermiteParticleOption::targetY,
                ByteBufCodecs.DOUBLE, TermiteParticleOption::targetZ,
                ByteBufCodecs.INT, TermiteParticleOption::typeOrdinal,
                TermiteParticleOption::new
        );
    }

    public TermiteParticleOption(int direction, Vec3 target, int type) {
        this(Direction.values()[direction], target, TermiteType.values()[type]);
    }

    public TermiteParticleOption() {
        this(Direction.UP, Vec3.ZERO, TermiteType.WANDERING);
    }

    public TermiteParticleOption(int direction, double x, double y, double z, int type) {
        this(Direction.values()[direction], new Vec3(x, y, z), TermiteType.values()[type]);
    }

    public int typeOrdinal() {
        return type.ordinal();
    }

    public int directionOrdinal() {
        return direction.ordinal();
    }

    public double targetX() {
        return target.x;
    }

    public double targetY() {
        return target.y;
    }

    public double targetZ() {
        return target.z;
    }

    @Override
    public ParticleType<?> getType() {
        return switch (type) {
            case WANDERING -> ModParticles.WANDERING_TERMITE.get();
            case STATIONARY -> null;
            case TARGETED -> ModParticles.TRAIL_TERMITE.get();
        };
    }


}
