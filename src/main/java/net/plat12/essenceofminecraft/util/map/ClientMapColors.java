package net.plat12.essenceofminecraft.util.map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.plat12.essenceofminecraft.util.payload.servertoclient.MapBlocksPacket;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static net.plat12.essenceofminecraft.util.ColorUtils.averageColors;
import static net.plat12.essenceofminecraft.util.ColorUtils.averagePixels;

public class ClientMapColors {
    private static final Map<BlockState, List<Surface>> SURFACES = new HashMap<>();
    private static final Map<TextureAtlasSprite, Integer> TEXTURE_COLORS = new HashMap<>();
    private static @Nullable BlockStateModelSet surfaceModels;

    public static void receiveBlocks(MapBlocksPacket packet) {
        ClientLevel level = Minecraft.getInstance().level;
        MapItemSavedData data = level == null ? null : level.getMapData(packet.mapId());
        if (data == null) return;
        MapBlocks.Holder holder = (MapBlocks.Holder) data;
        MapBlocks blocks = holder.eomc$getMapBlocks();
        if (blocks == null) {
            blocks = new MapBlocks();
            holder.eomc$setMapBlocks(blocks);
        }
        blocks.setCenter(packet.centerX(), packet.centerZ());
        blocks.applyPatch(packet.patch());
        Minecraft.getInstance().getMapTextureManager().update(packet.mapId(), data);
    }

    public static void clearCachedColors(MapItemSavedData data, BlockStateModelSet models) {
        if (surfaceModels != models) {
            surfaceModels = models;
            SURFACES.clear();
            TEXTURE_COLORS.clear();
        }
        MapBlocks blocks = ((MapBlocks.Holder) data).eomc$getMapBlocks();
        if (blocks != null) blocks.clearCachedColors();
    }

    public static int getPixelColor(MapItemSavedData data, int x, int y, int mapColor) {
        MapBlocks blocks = ((MapBlocks.Holder) data).eomc$getMapBlocks();
        MapPixel pixel = blocks == null ? null : blocks.getPixel(x, y);
        if (pixel == null) return mapColor;

        int index = x + y * MapBlocks.MAP_SIDE;
        int[] cachedColors = blocks.getCachedColors();
        if (cachedColors[index] == 0) cachedColors[index] = calculateColor(pixel, blocks.getBlockPos(data.scale, x, y));
        return ARGB.scaleRGB(cachedColors[index], MapColor.Brightness.byId(data.colors[index] & 3).modifier);
    }

    private static int calculateColor(MapPixel pixel, BlockPos pos) {
        BlockState state = pixel.state();
        TintGetter tintGetter = new TintGetter(pixel.biome());
        List<Integer> colors = new ArrayList<>();
        for (Surface surface : SURFACES.computeIfAbsent(state, ClientMapColors::findSurfaces)) {
            BlockTintSource tintSource = surface.tintSource;
            int tint = tintSource == null ? -1
                    : surface.isParticle ? tintSource.colorAsTerrainParticle(state, tintGetter, pos)
                    : tintSource.colorInWorld(state, tintGetter, pos);
            colors.add(ARGB.multiply(ARGB.opaque(surface.textureColor), ARGB.opaque(tint)));
        }
        return ARGB.opaque(averageColors(colors));
    }

    private static List<Surface> findSurfaces(BlockState state) {
        Minecraft minecraft = Minecraft.getInstance();
        BlockStateModel model = minecraft.getModelManager().getBlockStateModelSet().get(state);
        List<BlockStateModelPart> parts = new ArrayList<>();
        model.collectParts(BlockAndTintGetter.EMPTY, BlockPos.ZERO, state, RandomSource.create(0), parts);

        List<BakedQuad> unculledQuads = parts.stream().flatMap(p -> p.getQuads(null).stream()).toList();
        List<BakedQuad> quads = Stream.concat(
                parts.stream().flatMap(p -> p.getQuads(Direction.UP).stream()),
                unculledQuads.stream().filter(q -> q.direction() == Direction.UP)
        ).toList();
        if (quads.isEmpty()) quads = unculledQuads;

        List<Surface> surfaces = quads.stream()
                .map(BakedQuad::materialInfo)
                .map(m -> new Surface(TEXTURE_COLORS.computeIfAbsent(m.sprite(), ClientMapColors::averageTexture),
                        m.isTinted() ? minecraft.getBlockColors().getTintSource(state, m.tintIndex()) : null, false))
                .distinct().toList();
        return surfaces.isEmpty()
                ? List.of(new Surface(TEXTURE_COLORS.computeIfAbsent(
                        model.particleMaterial(BlockAndTintGetter.EMPTY, BlockPos.ZERO, state).sprite(), ClientMapColors::averageTexture),
                minecraft.getBlockColors().getTintSource(state, 0), true))
                : surfaces;
    }

    private static int averageTexture(TextureAtlasSprite sprite) {
        return averagePixels(sprite.contents().getOriginalImage().getPixels());
    }

    private record Surface(int textureColor, @Nullable BlockTintSource tintSource, boolean isParticle) {
    }

    private record TintGetter(Holder<Biome> biome) implements BlockAndTintGetter {
        @Override
        public CardinalLighting cardinalLighting() {
            return CardinalLighting.DEFAULT;
        }

        @Override
        public LevelLightEngine getLightEngine() {
            return LevelLightEngine.EMPTY;
        }

        @Override
        public int getBlockTint(BlockPos pos, ColorResolver resolver) {
            return resolver.getColor(biome.value(), pos.getX(), pos.getZ());
        }

        @Override
        public @Nullable BlockEntity getBlockEntity(BlockPos pos) {
            return null;
        }

        @Override
        public BlockState getBlockState(BlockPos pos) {
            return Blocks.AIR.defaultBlockState();
        }

        @Override
        public FluidState getFluidState(BlockPos pos) {
            return Fluids.EMPTY.defaultFluidState();
        }

        @Override
        public int getHeight() {
            return 0;
        }

        @Override
        public int getMinY() {
            return 0;
        }
    }
}
