package net.plat12.essenceofminecraft.mixin.map;

import com.google.common.collect.LinkedHashMultiset;
import com.google.common.collect.Multiset;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.util.map.MapBlocks;
import net.plat12.essenceofminecraft.util.map.MapPixel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MapItem.class)
public class MapItemMixin {

    @ModifyExpressionValue(
            method = "update",
            at = @At(value = "INVOKE", target = "Lcom/google/common/collect/LinkedHashMultiset;create()Lcom/google/common/collect/LinkedHashMultiset;")
    )
    private LinkedHashMultiset<MapColor> eomc$startCountingBlocks(LinkedHashMultiset<MapColor> original,
                                                                @Share("blockCount") LocalRef<Multiset<Pair<MapColor, BlockState>>> blockCount) {
        if (blockCount.get() == null) blockCount.set(LinkedHashMultiset.create());
        else blockCount.get().clear();
        return original;
    }

    @WrapOperation(
            method = "update",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockState;getMapColor(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/material/MapColor;",
                    ordinal = 3
            )
    )
    private MapColor eomc$countBlock(BlockState state, BlockGetter level, BlockPos pos, Operation<MapColor> original,
                                    @Share("blockCount") LocalRef<Multiset<Pair<MapColor, BlockState>>> blockCount) {
        MapColor color = original.call(state, level, pos);
        blockCount.get().add(Pair.of(color, state));
        return color;
    }

    @WrapOperation(
            method = "update",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/saveddata/maps/MapItemSavedData;updateColor(IIB)Z")
    )
    private boolean eomc$recordMostCommonBlock(MapItemSavedData data, int x, int y, byte newColor, Operation<Boolean> original,
                                              @Local(argsOnly = true) Level level,
                                              @Share("blockCount") LocalRef<Multiset<Pair<MapColor, BlockState>>> blockCount) {
        MapBlocks.Holder holder = (MapBlocks.Holder) data;
        MapBlocks blocks = holder.eomc$getMapBlocks();
        if (blocks == null || !ModConfig.World.REAL_MAP_COLORS.getAsBoolean()) return original.call(data, x, y, newColor);

        MapPixel oldPixel = blocks.getPixel(x, y);
        MapColor color = MapColor.byId((newColor & 0xFF) >> 2);
        BlockState mostCommonState = null;
        int highestCount = 0;
        for (Multiset.Entry<Pair<MapColor, BlockState>> entry : blockCount.get().entrySet()) {
            if (entry.getElement().getFirst() == color && entry.getCount() > highestCount) {
                mostCommonState = entry.getElement().getSecond();
                highestCount = entry.getCount();
            }
        }

        MapPixel newPixel = null;
        if (mostCommonState != null && color != MapColor.NONE) {
            newPixel = oldPixel != null && oldPixel.state() == mostCommonState ? oldPixel
                    : new MapPixel(mostCommonState, level.getBiome(level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE,
                    MapBlocks.getBlockPos(data.centerX, data.centerZ, data.scale, x, y))));
        }
        boolean colorChanged = original.call(data, x, y, newColor);
        return holder.eomc$updatePixel(x, y, newPixel) || colorChanged;
    }
}
