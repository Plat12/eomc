package net.plat12.essenceofminecraft.util.map;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.saveddata.maps.MapId;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.IntStream;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;

public class MapBlocks extends SavedData {
    public static final int MAP_SIDE = 128;

    private static final Codec<MapBlocks> CODEC = RecordCodecBuilder.<Patch>create(instance -> instance.group(
            Codec.withAlternative(MapPixel.CODEC.xmap(Optional::of, Optional::orElseThrow), MapCodec.unitCodec(Optional.<MapPixel>empty()))
                    .listOf().fieldOf("palette").forGetter(p -> p.palette().stream().map(Optional::of).toList()),
            Codec.INT_STREAM.fieldOf("pixels").forGetter(p -> IntStream.of(p.indexes()))
    ).apply(instance, MapBlocks::createSavedPatch)).xmap(MapBlocks::new, b -> b.createPatch(0, 0, MAP_SIDE, MAP_SIDE));

    private final @Nullable MapPixel[] pixels = new MapPixel[MAP_SIDE * MAP_SIDE];
    private int centerX;
    private int centerZ;
    private int @Nullable [] cachedColors;

    public MapBlocks() {
    }

    private MapBlocks(Patch patch) {
        for (int i = 0; i < patch.indexes.length; i++) {
            int index = patch.indexes[i];
            pixels[i] = index == 0 ? null : patch.palette.get(index - 1);
        }
    }

    private static Patch createSavedPatch(List<Optional<MapPixel>> savedPalette, IntStream savedIndexes) {
        List<MapPixel> palette = savedPalette.stream().map(p -> p.orElse(null)).toList();
        int[] indexes = savedIndexes.limit(MAP_SIDE * MAP_SIDE).map(i -> i > 0 && i <= palette.size() ? i : 0).toArray();
        return new Patch(0, 0, MAP_SIDE, MAP_SIDE, palette, indexes);
    }

    public static SavedDataType<MapBlocks> type(MapId id) {
        return new SavedDataType<>(modIdentifier("map_blocks/" + id.id()), MapBlocks::new, CODEC);
    }

    public static BlockPos getBlockPos(int centerX, int centerZ, int scale, int x, int y) {
        return new BlockPos(centerX + (x - MAP_SIDE / 2 << scale), 0, centerZ + (y - MAP_SIDE / 2 << scale));
    }

    public BlockPos getBlockPos(int scale, int x, int y) {
        return getBlockPos(centerX, centerZ, scale, x, y);
    }

    public void setCenter(int centerX, int centerZ) {
        this.centerX = centerX;
        this.centerZ = centerZ;
    }

    public @Nullable MapPixel getPixel(int x, int y) {
        return pixels[x + y * MAP_SIDE];
    }

    public void setPixel(int x, int y, @Nullable MapPixel pixel) {
        pixels[x + y * MAP_SIDE] = pixel;
        if (cachedColors != null) cachedColors[x + y * MAP_SIDE] = 0;
        setDirty();
    }

    public int[] getCachedColors() {
        if (cachedColors == null) cachedColors = new int[pixels.length];
        return cachedColors;
    }

    public void clearCachedColors() {
        cachedColors = null;
    }

    public MapBlocks copy() {
        MapBlocks copy = new MapBlocks();
        System.arraycopy(pixels, 0, copy.pixels, 0, pixels.length);
        return copy;
    }

    public Patch createPatch(int startX, int startY, int width, int height) {
        Map<MapPixel, Integer> paletteIndexes = new HashMap<>();
        List<MapPixel> palette = new ArrayList<>();
        int[] indexes = new int[width * height];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                MapPixel pixel = getPixel(startX + x, startY + y);
                if (pixel == null) continue;
                indexes[x + y * width] = paletteIndexes.computeIfAbsent(pixel, p -> {
                    palette.add(p);
                    return palette.size();
                });
            }
        }
        return new Patch(startX, startY, width, height, palette, indexes);
    }

    public void applyPatch(Patch patch) {
        for (int y = 0; y < patch.height; y++) {
            for (int x = 0; x < patch.width; x++) {
                int index = patch.indexes[x + y * patch.width];
                setPixel(patch.startX + x, patch.startY + y, index == 0 ? null : patch.palette.get(index - 1));
            }
        }
    }

    public interface Holder {
        @Nullable MapBlocks eomc$getMapBlocks();

        void eomc$setMapBlocks(MapBlocks blocks);

        boolean eomc$updatePixel(int x, int y, @Nullable MapPixel pixel);
    }

    public record Patch(int startX, int startY, int width, int height, List<MapPixel> palette, int[] indexes) {
        public static final StreamCodec<RegistryFriendlyByteBuf, Patch> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Patch::startX,
                ByteBufCodecs.VAR_INT, Patch::startY,
                ByteBufCodecs.VAR_INT, Patch::width,
                ByteBufCodecs.VAR_INT, Patch::height,
                MapPixel.STREAM_CODEC.apply(ByteBufCodecs.list()), Patch::palette,
                StreamCodec.of(RegistryFriendlyByteBuf::writeVarIntArray, RegistryFriendlyByteBuf::readVarIntArray), Patch::indexes,
                Patch::new
        );
    }
}
