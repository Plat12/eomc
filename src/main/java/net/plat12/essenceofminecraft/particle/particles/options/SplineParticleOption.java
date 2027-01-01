package net.plat12.essenceofminecraft.particle.particles.options;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.util.spline.SplineGenerator;
import net.plat12.essenceofminecraft.util.spline.generators.SplineGeneratorType;

public record SplineParticleOption(Vec3 target, double speed, SplineGeneratorType splineGeneratorType,
                                   ParticleType<SplineParticleOption> type, int count,
                                   int spacing) implements ParticleOptions {


    public static final MapCodec<SplineParticleOption> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Vec3.CODEC.fieldOf("target").forGetter(SplineParticleOption::target),
                    Codec.doubleRange(0.01, 100).fieldOf("speed").forGetter(SplineParticleOption::speed),
                    StringRepresentable.fromEnum(SplineGeneratorType::values).fieldOf("spline_generator_type")
                            .forGetter(SplineParticleOption::splineGeneratorType),
                    Identifier.CODEC.fieldOf("type")
                            .xmap(location -> {
                                ParticleType<?> particleType = BuiltInRegistries.PARTICLE_TYPE.get(location)
                                        .map(Holder.Reference::value)
                                        .orElseThrow(() -> new IllegalArgumentException(
                                                "Unknown particle type: " + location));
                                @SuppressWarnings("unchecked")
                                ParticleType<SplineParticleOption> castedType = (ParticleType<SplineParticleOption>) particleType;
                                return castedType;
                            }, BuiltInRegistries.PARTICLE_TYPE::getKey)
                            .forGetter(SplineParticleOption::type),
                    Codec.intRange(1, 256).optionalFieldOf("count", 1).forGetter(SplineParticleOption::count),
                    Codec.intRange(1, 200).optionalFieldOf("spacing", 1).forGetter(SplineParticleOption::spacing)
            ).apply(instance, SplineParticleOption::new)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, SplineParticleOption> STREAM_CODEC;

    static {
        STREAM_CODEC = StreamCodec.composite(
                StreamCodec.composite(
                        ByteBufCodecs.DOUBLE, Vec3::x,
                        ByteBufCodecs.DOUBLE, Vec3::y,
                        ByteBufCodecs.DOUBLE, Vec3::z,
                        Vec3::new
                ), SplineParticleOption::target,

                ByteBufCodecs.DOUBLE, SplineParticleOption::speed,

                ByteBufCodecs.enumCodec(SplineGeneratorType.class, SplineGeneratorType::ordinal),
                SplineParticleOption::splineGeneratorType,

                Identifier.STREAM_CODEC
                        .map(location -> {
                            ParticleType<?> particleType = BuiltInRegistries.PARTICLE_TYPE.get(location)
                                    .map(Holder.Reference::value)
                                    .orElseThrow(() -> new IllegalArgumentException(
                                            "Unknown particle type: " + location));
                            @SuppressWarnings("unchecked")
                            ParticleType<SplineParticleOption> castedType = (ParticleType<SplineParticleOption>) particleType;
                            return castedType;
                        }, BuiltInRegistries.PARTICLE_TYPE::getKey),
                SplineParticleOption::type,

                ByteBufCodecs.VAR_INT, SplineParticleOption::count,
                ByteBufCodecs.VAR_INT, SplineParticleOption::spacing,

                SplineParticleOption::new
        );
    }

    public ParticleType<SplineParticleOption> getType() {
        return type;
    }

    public void send(ServerLevel level, Vec3 start) {
        level.getServer().getPlayerList().broadcast(null, start.x, start.y, start.z, 32, level.dimension(),
                new ClientboundLevelParticlesPacket(this, true, false, start.x, start.y, start.z, 0, 0, 0, 0, 1));
    }

    public SplineGenerator splineGenerator() {
        return splineGeneratorType.getSplineGenerator();
    }
}