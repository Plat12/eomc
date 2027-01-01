package net.plat12.essenceofminecraft.mixin.map;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.network.protocol.game.ClientboundMapItemDataPacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.util.map.MapBlocks;
import net.plat12.essenceofminecraft.util.map.MapPixel;
import net.plat12.essenceofminecraft.util.payload.servertoclient.MapBlocksPacket;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Objects;

@Mixin(MapItemSavedData.class)
public abstract class MapItemSavedDataMixin implements MapBlocks.Holder {

    @Shadow
    @Final
    public int centerX;

    @Shadow
    @Final
    public int centerZ;

    @Unique
    private @Nullable MapBlocks eomc$mapBlocks;

    @Shadow
    private void setColorsDirty(int x, int y) {
        throw new AssertionError();
    }

    @Override
    public @Nullable MapBlocks eomc$getMapBlocks() {
        return eomc$mapBlocks;
    }

    @Override
    public void eomc$setMapBlocks(MapBlocks blocks) {
        eomc$mapBlocks = blocks;
    }

    @Override
    public boolean eomc$updatePixel(int x, int y, @Nullable MapPixel pixel) {
        if (eomc$mapBlocks == null || Objects.equals(eomc$mapBlocks.getPixel(x, y), pixel)) return false;
        eomc$mapBlocks.setPixel(x, y, pixel);
        setColorsDirty(x, y);
        return true;
    }

    @Inject(method = "setColor", at = @At("HEAD"))
    private void eomc$forgetReplacedBlock(int x, int y, byte newColor, CallbackInfo ci) {
        if (eomc$mapBlocks != null) eomc$mapBlocks.setPixel(x, y, null);
    }

    @ModifyReturnValue(method = "locked", at = @At("RETURN"))
    private MapItemSavedData eomc$copyBlocksToLockedMap(MapItemSavedData locked) {
        if (eomc$mapBlocks != null) ((MapBlocks.Holder) locked).eomc$setMapBlocks(eomc$mapBlocks.copy());
        return locked;
    }

    @ModifyReturnValue(method = "getUpdatePacket", at = @At("RETURN"))
    private @Nullable Packet<?> eomc$sendBlocksWithColors(@Nullable Packet<?> original, MapId id, Player player) {
        if (eomc$mapBlocks == null || !ModConfig.World.REAL_MAP_COLORS.getAsBoolean()
                || !(original instanceof ClientboundMapItemDataPacket packet) || packet.colorPatch().isEmpty()) return original;
        MapItemSavedData.MapPatch colors = packet.colorPatch().get();
        return new ClientboundBundlePacket(List.of(packet, new ClientboundCustomPayloadPacket(new MapBlocksPacket(id, centerX, centerZ,
                eomc$mapBlocks.createPatch(colors.startX(), colors.startY(), colors.width(), colors.height())))));
    }
}
