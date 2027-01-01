package net.plat12.essenceofminecraft.data.component.components.canvas;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.util.ColorUtils;
import org.jspecify.annotations.NonNull;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.LongStream;

import static net.plat12.essenceofminecraft.util.ModUtils.pluralTranslatable;

public class Canvas implements TooltipProvider {
    public static final int WHITE = 0xFFFCFCF2;
    public static final Map<DyeColor, Integer> DYE_COLORS = Map.ofEntries(
            Map.entry(DyeColor.WHITE, WHITE),
            Map.entry(DyeColor.LIGHT_GRAY, 0xFFD9D9D9),
            Map.entry(DyeColor.GRAY, 0xFF848484),
            Map.entry(DyeColor.BLACK, 0xFF27263D),
            Map.entry(DyeColor.BROWN, 0xFF794621),
            Map.entry(DyeColor.RED, 0xFFD2443F),
            Map.entry(DyeColor.ORANGE, 0xFFE69E34),
            Map.entry(DyeColor.YELLOW, 0xFFE7E72A),
            Map.entry(DyeColor.LIME, 0xFF83D41C),
            Map.entry(DyeColor.GREEN, 0xFF63862E),
            Map.entry(DyeColor.CYAN, 0xFF3C8EB0),
            Map.entry(DyeColor.LIGHT_BLUE, 0xFF8FB9F4),
            Map.entry(DyeColor.BLUE, 0xFF14499A),
            Map.entry(DyeColor.PURPLE, 0xFF8C39BC),
            Map.entry(DyeColor.MAGENTA, 0xFFE594DF),
            Map.entry(DyeColor.PINK, 0xFFF7B4D6)
    );
    private static final int CANVAS_SIDE = 16;
    private static final int EMISSIVE_DATA_SIZE = (CANVAS_SIDE * CANVAS_SIDE) / 64;
    public static final Codec<Canvas> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT_STREAM.xmap(
                    s -> {
                        int[] flat = s.toArray();
                        int[][] grid = new int[CANVAS_SIDE][CANVAS_SIDE];
                        for (int i = 0; i < flat.length; i++) grid[i / CANVAS_SIDE][i % CANVAS_SIDE] = flat[i];
                        return grid;
                    },
                    grid -> {
                        int[] flat = new int[CANVAS_SIDE * CANVAS_SIDE];
                        for (int i = 0; i < CANVAS_SIDE; i++)
                            System.arraycopy(grid[i], 0, flat, i * CANVAS_SIDE, CANVAS_SIDE);
                        return Arrays.stream(flat);
                    }
            ).fieldOf("contents").forGetter(c -> c.contents),
            Codec.INT_STREAM.xmap(
                    s -> {
                        int[] flat = s.toArray();
                        int[][] grid = new int[CANVAS_SIDE][CANVAS_SIDE];
                        for (int i = 0; i < flat.length; i++) grid[i / CANVAS_SIDE][i % CANVAS_SIDE] = flat[i];
                        return grid;
                    },
                    grid -> {
                        int[] flat = new int[CANVAS_SIDE * CANVAS_SIDE];
                        for (int i = 0; i < CANVAS_SIDE; i++)
                            System.arraycopy(grid[i], 0, flat, i * CANVAS_SIDE, CANVAS_SIDE);
                        return Arrays.stream(flat);
                    }
            ).fieldOf("layers").forGetter(c -> c.layers),
            Codec.LONG_STREAM.xmap(LongStream::toArray, Arrays::stream)
                    .fieldOf("emissiveData").forGetter(c -> c.emissiveData),
            Codec.STRING.optionalFieldOf("painter", "").forGetter(c -> c.painter),
            Codec.BOOL.fieldOf("locked").forGetter(c -> c.locked)
    ).apply(instance, Canvas::new));
    public static final StreamCodec<ByteBuf, Canvas> STREAM_CODEC = StreamCodec.of(
            (buf, canvas) -> {
                for (int[] row : canvas.contents) for (int v : row) ByteBufCodecs.INT.encode(buf, v);
                for (int[] row : canvas.layers) for (int v : row) ByteBufCodecs.INT.encode(buf, v);
                for (long v : canvas.emissiveData) ByteBufCodecs.VAR_LONG.encode(buf, v);
                ByteBufCodecs.STRING_UTF8.encode(buf, canvas.painter);
                ByteBufCodecs.BOOL.encode(buf, canvas.locked);
            },
            buf -> {
                int[][] contents = new int[CANVAS_SIDE][CANVAS_SIDE];
                int[][] layers = new int[CANVAS_SIDE][CANVAS_SIDE];
                long[] emissiveData = new long[EMISSIVE_DATA_SIZE];
                for (int i = 0; i < CANVAS_SIDE; i++)
                    for (int j = 0; j < CANVAS_SIDE; j++) contents[i][j] = ByteBufCodecs.INT.decode(buf);
                for (int i = 0; i < CANVAS_SIDE; i++)
                    for (int j = 0; j < CANVAS_SIDE; j++) layers[i][j] = ByteBufCodecs.INT.decode(buf);
                for (int i = 0; i < EMISSIVE_DATA_SIZE; i++) emissiveData[i] = ByteBufCodecs.VAR_LONG.decode(buf);
                String painter = ByteBufCodecs.STRING_UTF8.decode(buf);
                boolean locked = ByteBufCodecs.BOOL.decode(buf);
                return new Canvas(contents, layers, emissiveData, painter, locked);
            }
    );
    private final int[][] contents = new int[CANVAS_SIDE][CANVAS_SIDE];
    private final int[][] layers = new int[CANVAS_SIDE][CANVAS_SIDE];
    private final long[] emissiveData = new long[EMISSIVE_DATA_SIZE];
    private String painter = "";
    private int averageColor = WHITE;
    private boolean locked = false;

    private Canvas(int[][] contents, int[][] layers, long[] emissiveData, String painter, boolean locked) {
        for (int i = 0; i < CANVAS_SIDE; i++) {
            this.contents[i] = contents[i].clone();
            this.layers[i] = layers[i].clone();
        }
        System.arraycopy(emissiveData, 0, this.emissiveData, 0, EMISSIVE_DATA_SIZE);
        this.painter = painter;
        this.locked = locked;
        refreshAverageColor();
    }

    public Canvas() {
        clear();
    }


    public void lock() {
        locked = true;
    }

    private void set(int x, int y, int packed) {
        contents[y][x] = packed;
        refreshAverageColor();
    }

    private void refreshAverageColor() {
        averageColor = ColorUtils.getVividAverageColor(getFlattenedColors());
    }


    public void clear(int x, int y) {
        set(x, y, WHITE);
        layers[y][x] = 0;
        setEmissive(x, y, false);
    }

    public int getColor(int x, int y) {
        return contents[y][x];
    }

    public int getBrushStrokeCount() {
        return Arrays.stream(layers).flatMapToInt(Arrays::stream).sum();
    }

    public double getPaintedPercentage() {
        return (double) Arrays.stream(layers).flatMapToInt(Arrays::stream).filter(layer -> layer > 0).count()
                / (CANVAS_SIDE * CANVAS_SIDE);
    }

    public void addPainter(Player player) {
        String playerName = player.getPlainTextName();

        List<String> names = Arrays.asList(painter.split("\\s*,\\s*"));

        if (!names.contains(playerName)) {
            if (painter.isBlank()) {
                painter = playerName;
            } else {
                painter += ", " + playerName;
            }
        }
    }

    public void clear() {
        for (int i = 0; i < CANVAS_SIDE; i++) {
            Arrays.fill(contents[i], WHITE);
            Arrays.fill(layers[i], 0);
        }
        Arrays.fill(emissiveData, 0);
        averageColor = WHITE;
    }

    public void add(int x, int y, int color) {
        if (layers[y][x] == 0) {
            if (color != WHITE) {
                set(x, y, color);
                layers[y][x] = 1;
            }
        } else {
            int newLayer = layers[y][x] + 1;
            int current = contents[y][x];
            int mixed = ColorUtils.blendPaint(current, color, newLayer);
            if (current != mixed) {
                set(x, y, mixed);
                layers[y][x] = newLayer;
            }

        }
    }

    public void add(int x, int y, ItemStack colorStack) {
        Paint paint = colorStack.get(ModDataComponents.PAINT);
        if (paint == null) return;
        int color = paint.getColor();
        if (color != 0) {
            add(x, y, color);
        }

        if (paint.isGlowing()) {
            setEmissive(x, y, true);
        }

    }

    public int @NonNull [] getFlattenedColors() {
        int[] flattened = new int[CANVAS_SIDE * CANVAS_SIDE];
        for (int y = 0; y < CANVAS_SIDE; y++) {
            System.arraycopy(contents[y], 0, flattened, y * CANVAS_SIDE, CANVAS_SIDE);
        }
        return flattened;
    }

    public boolean isEmpty() {
        if (painter.isBlank()) {
            return true;
        }
        for (int i = 0; i < EMISSIVE_DATA_SIZE; i++) {
            if (emissiveData[i] != 0) {
                return false;
            }
        }
        for (int i = 0; i < CANVAS_SIDE; i++) {
            for (int j = 0; j < CANVAS_SIDE; j++) {
                if (layers[i][j] != 0) {
                    return false;
                }
            }
        }
        return true;
    }

    public boolean isLocked() {
        return locked;
    }


    public boolean isEmissive(int x, int y) {
        int bit = y * CANVAS_SIDE + x;
        return (emissiveData[bit >> 6] & (1L << (bit & 63))) != 0;
    }

    private void setEmissive(int x, int y, boolean emissive) {
        int bit = y * CANVAS_SIDE + x;
        int idx = bit >> 6;
        long mask = 1L << (bit & 63);
        if (emissive) {
            emissiveData[idx] |= mask;
        } else {
            emissiveData[idx] &= ~mask;
        }
    }

    @Override
    public void addToTooltip(Item.TooltipContext tooltipContext, Consumer<Component> consumer, TooltipFlag tooltipFlag, DataComponentGetter dataComponentGetter) {
        if (locked) {
            consumer.accept(Component.translatable("tooltip.essenceofminecraft.canvas.locked").withStyle(ChatFormatting.GOLD));
        }
        consumer.accept(Component.translatable("tooltip.essenceofminecraft.by", painter).withStyle(ChatFormatting.GRAY));
        consumer.accept(pluralTranslatable("tooltip.essenceofminecraft.canvas.brushstrokes",
                getBrushStrokeCount()).withStyle(ChatFormatting.GRAY));
    }


    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Canvas canvas)) return false;
        return locked == canvas.locked
                && Objects.deepEquals(contents, canvas.contents)
                && Objects.deepEquals(layers, canvas.layers)
                && Objects.deepEquals(emissiveData, canvas.emissiveData)
                && Objects.equals(painter, canvas.painter);
    }

    @Override
    public int hashCode() {
        return Objects.hash(Arrays.deepHashCode(contents), Arrays.deepHashCode(layers), Arrays.hashCode(emissiveData),
                painter, locked);
    }

    public int getAverageColor() {
        return averageColor;
    }

    public Canvas copy() {
        return new Canvas(this.contents, this.layers, this.emissiveData, this.painter, this.locked);
    }

}