package net.plat12.essenceofminecraft.util.payload.servertoclient;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.util.ModUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


public record BulkParticlePacket(List<ParticlePacket> particles)
        implements CustomPacketPayload {
    public static final Type<BulkParticlePacket> TYPE = new Type<>(EssenceOfMinecraft.modIdentifier("bulk_particle_packet"));

    public static final StreamCodec<RegistryFriendlyByteBuf, BulkParticlePacket> STREAM_CODEC =
            StreamCodec.of(BulkParticlePacket::encode, BulkParticlePacket::decode);

    private static void encode(RegistryFriendlyByteBuf buf, BulkParticlePacket packet) {
        List<ParticlePacket> particles = packet.particles();
        buf.writeVarInt(particles.size());

        int i = 0;
        while (i < particles.size()) {
            ParticleOptions options = particles.get(i).particleData();

            int runEnd = i + 1;
            while (runEnd < particles.size()
                    && options.equals(particles.get(runEnd).particleData())) {
                runEnd++;
            }

            buf.writeVarInt(runEnd - i);
            ParticleTypes.STREAM_CODEC.encode(buf, options);

            ParticlePacket first = particles.get(i);
            buf.writeDouble(first.x());
            buf.writeDouble(first.y());
            buf.writeDouble(first.z());
            buf.writeFloat((float) first.xSpeed());
            buf.writeFloat((float) first.ySpeed());
            buf.writeFloat((float) first.zSpeed());

            double prevX = first.x();
            double prevY = first.y();
            double prevZ = first.z();
            for (int j = i + 1; j < runEnd; j++) {
                ParticlePacket p = particles.get(j);

                buf.writeFloat((float) (p.x() - prevX));
                buf.writeFloat((float) (p.y() - prevY));
                buf.writeFloat((float) (p.z() - prevZ));

                buf.writeFloat((float) p.xSpeed());
                buf.writeFloat((float) p.ySpeed());
                buf.writeFloat((float) p.zSpeed());

                prevX = p.x();
                prevY = p.y();
                prevZ = p.z();
            }

            i = runEnd;
        }
    }

    private static BulkParticlePacket decode(RegistryFriendlyByteBuf buf) {
        int total = buf.readVarInt();
        List<ParticlePacket> particles = new ArrayList<>(total);

        int remaining = total;
        while (remaining > 0) {
            int runLength = buf.readVarInt();
            ParticleOptions options = ParticleTypes.STREAM_CODEC.decode(buf);

            double x = buf.readDouble();
            double y = buf.readDouble();
            double z = buf.readDouble();
            float xSpeed = buf.readFloat();
            float ySpeed = buf.readFloat();
            float zSpeed = buf.readFloat();
            particles.add(new ParticlePacket(options, x, y, z, xSpeed, ySpeed, zSpeed));

            for (int j = 1; j < runLength; j++) {
                x += buf.readFloat();
                y += buf.readFloat();
                z += buf.readFloat();
                xSpeed = buf.readFloat();
                ySpeed = buf.readFloat();
                zSpeed = buf.readFloat();
                particles.add(new ParticlePacket(options, x, y, z, xSpeed, ySpeed, zSpeed));
            }

            remaining -= runLength;
        }

        return new BulkParticlePacket(particles);
    }

    public static void handle(BulkParticlePacket packet, IPayloadContext context) {
        ModUtils.handlePacket(context, () -> {
            if (context.player().level() instanceof Level level) {
                for (ParticlePacket particle : packet.particles) {
                    ParticlePacket.handle(particle, level);
                }
            }
        });
    }

    public static BulkParticlePacket create() {
        return new BulkParticlePacket(new ArrayList<>());
    }

    public static BulkParticlePacket create(int initialSize) {
        return new BulkParticlePacket(new ArrayList<>(initialSize));
    }

    public void add(ParticleOptions particleData, double x, double y, double z,
                    double xSpeed, double ySpeed, double zSpeed) {
        particles.add(new ParticlePacket(particleData, x, y, z, xSpeed, ySpeed, zSpeed));
    }


    public void compress() {
        if (particles.size() < 2) {
            return;
        }

        Map<ParticleOptions, List<ParticlePacket>> groups = new LinkedHashMap<>();
        for (ParticlePacket particle : particles) {
            groups.computeIfAbsent(particle.particleData(), key -> new ArrayList<>())
                    .add(particle);
        }

        if (groups.size() == particles.size()) {
            return;
        }

        particles.clear();
        for (List<ParticlePacket> group : groups.values()) {
            particles.addAll(group);
        }
    }

    public void submit(ServerLevel level, Vec3 center) {
        compress();
        PacketDistributor.sendToPlayersNear(level, null, center.x, center.y, center.z, 64, this);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}