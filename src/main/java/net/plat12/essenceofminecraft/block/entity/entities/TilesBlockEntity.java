package net.plat12.essenceofminecraft.block.entity.entities;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.Connection;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.plat12.essenceofminecraft.block.entity.ModBlockEntities;
import net.plat12.essenceofminecraft.block.entity.entities.abstracts.ExtendedBlockEntity;
import net.plat12.essenceofminecraft.block.tile.TileSlot;
import net.plat12.essenceofminecraft.item.items.CopperTileItem;
import net.plat12.essenceofminecraft.item.items.GlyphSherdItem;
import net.plat12.essenceofminecraft.item.items.TileItem;
import org.jetbrains.annotations.Nullable;

import java.util.*;

import static net.plat12.essenceofminecraft.util.ModUtils.redstoneSignal;

public class TilesBlockEntity extends ExtendedBlockEntity {

    private static final String TILES_KEY = "tiles";

    private volatile Contents contents = Contents.EMPTY;

    public TilesBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.TILES.get(), pos, blockState);
    }

    public List<@Nullable TileItem> getTiles() {
        return contents.tiles;
    }

    public @Nullable TileItem getTile(TileSlot slot) {
        return contents.tiles.get(slot.index());
    }

    public boolean hasTile(TileSlot slot) {
        return getTile(slot) != null;
    }

    public int countTiles() {
        return (int) contents.tiles.stream().filter(Objects::nonNull).count();
    }

    public @Nullable TileItem getMainTile() {
        return contents.tiles.stream().filter(Objects::nonNull).findFirst().orElse(null);
    }

    public @Nullable WeatherState getYoungestCopperStage() {
        return contents.tiles.stream()
                .filter(t -> t instanceof CopperTileItem copperTile && !copperTile.isWaxed())
                .map(t -> ((CopperTileItem) t).getWeatherState())
                .min(Comparator.naturalOrder()).orElse(null);
    }

    public VoxelShape getShape() {
        return contents.shape;
    }

    public void setTile(TileSlot slot, @Nullable TileItem tile) {
        TileItem[] tiles = contents.tiles.toArray(TileItem[]::new);
        tiles[slot.index()] = tile;
        contents = Contents.of(tiles);
        setChanged();
    }

    public List<ItemStack> getDrops() {
        Map<TileItem, Integer> counts = new LinkedHashMap<>();
        for (TileItem tile : contents.tiles) {
            if (tile != null) counts.merge(tile, 1, Integer::sum);
        }
        return counts.entrySet().stream().map(entry -> new ItemStack(entry.getKey(), entry.getValue())).toList();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        Map<TileItem, Integer> masks = new LinkedHashMap<>();
        for (TileSlot slot : TileSlot.ALL) {
            TileItem tile = getTile(slot);
            if (tile != null) masks.merge(tile, slot.mask(), (first, second) -> first | second);
        }
        ValueOutput.TypedOutputList<Entry> entries = output.list(TILES_KEY, Entry.CODEC);
        masks.forEach((tile, slots) -> entries.add(new Entry(tile, slots)));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        TileItem[] tiles = new TileItem[TileSlot.COUNT];
        for (Entry entry : input.listOrEmpty(TILES_KEY, Entry.CODEC)) {
            if (!(entry.item instanceof TileItem tile)) continue;
            for (TileSlot slot : TileSlot.ALL) {
                if ((entry.slots & slot.mask()) != 0) tiles[slot.index()] = tile;
            }
        }
        contents = Contents.of(tiles);
    }

    @Override
    public void onDataPacket(Connection net, ValueInput input) {
        super.onDataPacket(net, input);
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
    }

    @Override
    public int comparatorOutput(BlockState state, Level level, BlockPos pos, Direction direction) {
        long glyphs = 0;
        for (Direction face : Direction.values()) {
            glyphs = Math.max(glyphs, TileSlot.onFace(face).stream()
                    .filter(slot -> getTile(slot) instanceof GlyphSherdItem).count());
        }
        return redstoneSignal((double) glyphs / 4);
    }

    private record Entry(Item item, int slots) {
        private static final Codec<Entry> CODEC = RecordCodecBuilder.create(builder -> builder.group(
                BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(Entry::item),
                Codec.INT.fieldOf("slots").forGetter(Entry::slots)
        ).apply(builder, Entry::new));
    }

    private record Contents(List<@Nullable TileItem> tiles, VoxelShape shape) {
        private static final Contents EMPTY = of(new TileItem[TileSlot.COUNT]);

        private static Contents of(TileItem[] tiles) {
            VoxelShape shape = Shapes.empty();
            for (TileSlot slot : TileSlot.ALL) {
                if (tiles[slot.index()] != null) shape = Shapes.or(shape, slot.shape());
            }
            return new Contents(Collections.unmodifiableList(Arrays.asList(tiles)), shape);
        }
    }
}
