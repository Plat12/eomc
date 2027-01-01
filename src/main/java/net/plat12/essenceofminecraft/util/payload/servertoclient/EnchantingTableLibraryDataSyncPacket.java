package net.plat12.essenceofminecraft.util.payload.servertoclient;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.block.entity.entities.CustomEnchantingTableBlockEntity;
import net.plat12.essenceofminecraft.gui.menu.CustomEnchantingMenu;
import net.plat12.essenceofminecraft.gui.screen.CustomEnchantingScreen;
import net.plat12.essenceofminecraft.util.ModUtils;

public record EnchantingTableLibraryDataSyncPacket(BlockPos tablePos,
                                                CustomEnchantingTableBlockEntity.LibraryData newData) implements CustomPacketPayload {
    public static final Type<EnchantingTableLibraryDataSyncPacket> TYPE = new Type<>(EssenceOfMinecraft.modIdentifier("enchanting_table_library_data_sync_packet"));

    public static final StreamCodec<RegistryFriendlyByteBuf, EnchantingTableLibraryDataSyncPacket> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC,
            EnchantingTableLibraryDataSyncPacket::tablePos,
            CustomEnchantingTableBlockEntity.LibraryData.STREAM_CODEC,
            EnchantingTableLibraryDataSyncPacket::newData,
            EnchantingTableLibraryDataSyncPacket::new
    );

    public static void handle(EnchantingTableLibraryDataSyncPacket packet, IPayloadContext context) {
        ModUtils.handlePacket(context, () -> {
            BlockPos tablePos = packet.tablePos();
            CustomEnchantingTableBlockEntity.LibraryData newData = packet.newData();
            if (context.player().level().getBlockEntity(tablePos) instanceof CustomEnchantingTableBlockEntity be) {
                be.setLibraryData(newData);
            }

            if (context.player().containerMenu instanceof CustomEnchantingMenu menu
                    && menu.getBlockEntity().getBlockPos().equals(tablePos)) {
                menu.getBlockEntity().setLibraryData(newData);
            }

            if (ModUtils.MC.get().gui.screen() instanceof CustomEnchantingScreen screen) {
                screen.refreshSliders();
            }


        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
