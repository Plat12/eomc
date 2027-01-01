package net.plat12.essenceofminecraft.util.payload.servertoclient;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.util.map.ClientMapColors;
import net.plat12.essenceofminecraft.util.map.MapBlocks;

import static net.plat12.essenceofminecraft.util.ModUtils.handlePacket;

public record MapBlocksPacket(MapId mapId, int centerX, int centerZ, MapBlocks.Patch patch) implements CustomPacketPayload {
    public static final Type<MapBlocksPacket> TYPE = new Type<>(EssenceOfMinecraft.modIdentifier("map_blocks_packet"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MapBlocksPacket> STREAM_CODEC = StreamCodec.composite(
            MapId.STREAM_CODEC,
            MapBlocksPacket::mapId,
            ByteBufCodecs.INT,
            MapBlocksPacket::centerX,
            ByteBufCodecs.INT,
            MapBlocksPacket::centerZ,
            MapBlocks.Patch.STREAM_CODEC,
            MapBlocksPacket::patch,
            MapBlocksPacket::new
    );

    public static void handle(MapBlocksPacket packet, IPayloadContext context) {
        handlePacket(context, () -> ClientMapColors.receiveBlocks(packet));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
