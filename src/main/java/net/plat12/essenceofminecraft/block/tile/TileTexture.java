package net.plat12.essenceofminecraft.block.tile;

import net.minecraft.resources.Identifier;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.IntStream;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;

@FunctionalInterface
public interface TileTexture {

    int SIZE = 8;
    int SOURCE_SIZE = 16;

    int[] paint(int[] source, Function<Identifier, int[]> textures);

    static TileTexture shrunk() {
        return (source, textures) -> {
            int[] kept = {0, 5, 6, 7, 8, 9, 10, 15};
            return IntStream.range(0, SIZE * SIZE).map(i -> source[kept[i / SIZE] * SOURCE_SIZE + kept[i % SIZE]]).toArray();
        };
    }

    static TileTexture cutOut(int left, int top) {
        return (source, textures) -> {
            int[] palette = palette(source);
            Random random = new Random(7);
            int[] pixels = new int[SIZE * SIZE];
            for (int i = 0; i < pixels.length; i++) {
                int x = i % SIZE;
                int y = i / SIZE;
                if (x == SIZE - 1 || y == SIZE - 1) {
                    pixels[i] = palette[(int) ((0.1 + 0.12 * random.nextDouble()) * (palette.length - 1))];
                } else if (x == 0 || y == 0) {
                    pixels[i] = palette[(int) ((0.86 + 0.12 * random.nextDouble()) * (palette.length - 1))];
                } else {
                    pixels[i] = source[(top + y) % SOURCE_SIZE * SOURCE_SIZE + (left + x) % SOURCE_SIZE];
                }
            }
            return pixels;
        };
    }

    static TileTexture recolored(String templateTile) {
        return (source, textures) -> {
            int[] palette = palette(source);
            int[] template = textures.apply(modIdentifier("block/" + templateTile));
            int[] order = IntStream.range(0, template.length).boxed()
                    .sorted(Comparator.comparingDouble(i -> getBrightness(template[i])))
                    .mapToInt(Integer::intValue).toArray();
            int[] pixels = new int[template.length];
            for (int i = 0; i < order.length; i++) {
                pixels[order[i]] = palette[(int) ((0.12 + 0.88 * i / (order.length - 1)) * (palette.length - 1))];
            }
            return pixels;
        };
    }

    static TileTexture blended(String templateTile) {
        return (source, textures) -> {
            int[] palette = palette(source);
            int[] template = textures.apply(modIdentifier("block/" + templateTile));
            double darkest = Arrays.stream(template).mapToDouble(TileTexture::getBrightness).min().orElseThrow();
            double brightest = Arrays.stream(template).mapToDouble(TileTexture::getBrightness).max().orElseThrow();
            return Arrays.stream(template)
                    .map(c -> averageAround(palette, (getBrightness(c) - darkest) / (brightest - darkest)))
                    .toArray();
        };
    }

    static TileTexture bordered(TileTexture texture) {
        return (source, textures) -> {
            int[] pixels = texture.paint(source, textures);
            for (int i = 0; i < pixels.length; i++) {
                if (i % SIZE != SIZE - 1 && i / SIZE != SIZE - 1) continue;
                boolean isNearlyBlack = getBrightness(pixels[i]) < 20;
                int color = 0xFF000000;
                for (int shift = 0; shift < 24; shift += 8) {
                    int channel = pixels[i] >> shift & 255;
                    color |= (isNearlyBlack ? channel + 16 : (int) (channel * 0.76)) << shift;
                }
                pixels[i] = color;
            }
            return pixels;
        };
    }

    private static int averageAround(int[] palette, double position) {
        int from = (int) (Math.max(0, position - 0.2) * (palette.length - 1));
        int to = (int) (Math.min(1, position + 0.2) * (palette.length - 1));
        int color = 0xFF000000;
        for (int shift = 0; shift < 24; shift += 8) {
            int channel = shift;
            color |= (int) Arrays.stream(palette, from, to + 1).map(c -> c >> channel & 255).average().orElseThrow() << shift;
        }
        return color;
    }

    private static int[] palette(int[] pixels) {
        return Arrays.stream(pixels, 0, SOURCE_SIZE * SOURCE_SIZE).boxed()
                .sorted(Comparator.comparingDouble(TileTexture::getBrightness))
                .mapToInt(Integer::intValue).toArray();
    }

    private static double getBrightness(int color) {
        return 0.3 * (color >> 16 & 255) + 0.59 * (color >> 8 & 255) + 0.11 * (color & 255);
    }
}
