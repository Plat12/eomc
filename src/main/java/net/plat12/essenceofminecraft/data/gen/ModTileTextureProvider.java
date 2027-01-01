package net.plat12.essenceofminecraft.data.gen;

import com.google.common.hash.Hashing;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.plat12.essenceofminecraft.block.tile.TileDefinition;
import net.plat12.essenceofminecraft.block.tile.TileTexture;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.concurrent.CompletableFuture;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;

public class ModTileTextureProvider implements DataProvider {

    public static final String TILE_LAYOUT = """
            ................................
            ................................
            ................................
            ............7007................
            ..........7100102737............
            ..........72011120304757........
            ........730312223141501077......
            ........740413233242626170......
            ......760515243443535272........
            ......770612253544536373........
            ........17273646555574..........
            ............3747566675..........
            ................6767............
            ................................
            ................................
            ................................
            """.replace("\n", "");

    private final PackOutput.PathProvider textures;
    private final ResourceManager resources;

    public ModTileTextureProvider(PackOutput output, ResourceManager resources) {
        this.textures = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "textures");
        this.resources = resources;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        return CompletableFuture.runAsync(() -> {
            for (TileDefinition tile : TileDefinition.ALL) {
                if (tile.getTexture() == null) continue;
                int[] source = readTexture(tile.getTextureSource());
                saveTexture(cache, "block/" + tile.getTextureName(), tile.getTexture().paint(source, this::readTexture), TileTexture.SIZE);
                saveTexture(cache, "item/" + tile.getTextureName(), paintIcon(tile.getIconTexture().paint(source, this::readTexture)), 16);
            }
        });
    }

    private int[] paintIcon(int[] front) {
        int[] icon = new int[TILE_LAYOUT.length() / 2];
        for (int i = 0; i < icon.length; i++) {
            char x = TILE_LAYOUT.charAt(i * 2);
            if (x != '.') {
                icon[i] = front[(TILE_LAYOUT.charAt(i * 2 + 1) - '0') * TileTexture.SIZE + x - '0'];
            }
        }
        return icon;
    }

    private int[] readTexture(Identifier id) {
        try (InputStream stream = resources.open(id.withPath(p -> "textures/" + p + ".png")); NativeImage image = NativeImage.read(stream)) {
            return image.getPixels();
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read the texture " + id + " needed to generate other textures", e);
        }
    }

    private void saveTexture(CachedOutput cache, String path, int[] pixels, int width) {
        try {
            int height = pixels.length / width;
            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            image.setRGB(0, 0, width, height, pixels, 0, width);
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            ImageIO.write(image, "png", bytes);
            cache.writeIfNeeded(textures.file(modIdentifier(path), "png"), bytes.toByteArray(), Hashing.sha1().hashBytes(bytes.toByteArray()));
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save the generated texture " + path, e);
        }
    }

    @Override
    public String getName() {
        return "Tile Textures";
    }
}
