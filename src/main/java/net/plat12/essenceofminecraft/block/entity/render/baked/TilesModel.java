package net.plat12.essenceofminecraft.block.entity.render.baked;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.model.DynamicBlockStateModel;
import net.neoforged.neoforge.client.model.block.CustomUnbakedBlockStateModel;
import net.neoforged.neoforge.client.model.quad.MutableQuad;
import net.plat12.essenceofminecraft.block.entity.entities.TilesBlockEntity;
import net.plat12.essenceofminecraft.block.tile.TileSlot;
import net.plat12.essenceofminecraft.item.ModItems;
import net.plat12.essenceofminecraft.item.items.TileItem;
import org.jetbrains.annotations.Nullable;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public class TilesModel implements CustomUnbakedBlockStateModel {

    public static final MapCodec<TilesModel> CODEC = MapCodec.unit(TilesModel::new);

    private static final ModelDebugName DEBUG_NAME = () -> "tiles_model";

    @Override
    public MapCodec<? extends CustomUnbakedBlockStateModel> codec() {
        return CODEC;
    }

    @Override
    public void resolveDependencies(Resolver resolver) {
    }

    @Override
    public BlockStateModel bake(ModelBaker baker) {
        Map<TileItem, TileMaterials> materials = new IdentityHashMap<>();
        for (Item item : BuiltInRegistries.ITEM) {
            if (item instanceof TileItem tile) {
                materials.put(tile, new TileMaterials(
                        baker.materials().get(new Material(tile.getFrontTexture()), DEBUG_NAME),
                        baker.materials().get(new Material(tile.getSideTexture()), DEBUG_NAME)));
            }
        }
        return new Baked(materials);
    }

    private record TileMaterials(Material.Baked front, Material.Baked side) {
    }

    private static class Baked implements DynamicBlockStateModel {

        private final Map<TileItem, TileMaterials> materials;
        private final Material.Baked defaultParticle;
        private final int flags;

        private Baked(Map<TileItem, TileMaterials> materials) {
            this.materials = materials;
            this.defaultParticle = materials.get((TileItem) ModItems.TILE.get()).front;
            TileSlot slot = TileSlot.ALL.getFirst();
            int flags = 0;
            for (TileMaterials tile : materials.values()) {
                flags |= quad(slot, slot.box(), slot.face(), tile.front).materialInfo().flags();
                flags |= quad(slot, slot.box(), slot.face(), tile.side).materialInfo().flags();
            }
            this.flags = flags;
        }

        private static @Nullable List<@Nullable TileItem> getTiles(BlockAndTintGetter level, BlockPos pos) {
            return level.getBlockEntity(pos) instanceof TilesBlockEntity tiles ? tiles.getTiles() : null;
        }

        private static BakedQuad quad(TileSlot slot, AABB box, Direction side, Material.Baked material) {
            Direction right = TileSlot.right(slot.face());
            Direction up = TileSlot.up(slot.face());
            double column = slot.horizontal() == right ? TileSlot.SIZE : 0;
            double row = slot.vertical() == up ? TileSlot.SIZE : 0;

            MutableQuad quad = new MutableQuad();
            quad.setSprite(material);
            quad.setCubeFace(side, (float) box.minX, (float) box.minY, (float) box.minZ,
                    (float) box.maxX, (float) box.maxY, (float) box.maxZ);
            for (int vertex = 0; vertex < BakedQuad.VERTEX_COUNT; vertex++) {
                float x = quad.x(vertex);
                float y = quad.y(vertex);
                float z = quad.z(vertex);
                double depth = TileSlot.along(slot.face(), x, y, z) - (1.0 - TileSlot.THICKNESS);
                double u = TileSlot.along(right, x, y, z) - column;
                double v = TileSlot.SIZE - (TileSlot.along(up, x, y, z) - row);
                if (side == right) u -= depth;
                if (side == right.getOpposite()) u += depth;
                if (side == up) v += depth;
                if (side == up.getOpposite()) v -= depth;
                quad.setUvFromSprite(vertex, (float) (u / TileSlot.SIZE), (float) (v / TileSlot.SIZE));
            }
            quad.setTintIndex(-1);
            quad.setAmbientOcclusion(true);
            return quad.toBakedQuad();
        }

        @Override
        public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> parts) {
            List<TileItem> tiles = getTiles(level, pos);
            if (tiles == null) return;

            QuadCollection.Builder quads = new QuadCollection.Builder();
            for (TileSlot slot : TileSlot.ALL) {
                TileItem tile = tiles.get(slot.index());
                if (tile != null) addTile(quads, tiles, slot, materials.get(tile));
            }
            parts.add(new SimpleModelWrapper(quads.build(), true, particleMaterial(level, pos, state)));
        }

        private void addTile(QuadCollection.Builder quads, List<TileItem> tiles, TileSlot slot, TileMaterials material) {
            boolean trimHorizontal = isTrimmed(tiles, slot, slot.horizontal());
            boolean trimVertical = isTrimmed(tiles, slot, slot.vertical());
            AABB box = slot.box();
            if (trimHorizontal) box = trim(box, slot.horizontal());
            if (trimVertical) box = trim(box, slot.vertical());

            quads.addUnculledFace(quad(slot, box, slot.face().getOpposite(), material.front));
            quads.addCulledFace(slot.face(), quad(slot, box, slot.face(), material.side));
            addEdge(quads, tiles, slot, box, slot.horizontal(), trimHorizontal, material);
            addEdge(quads, tiles, slot, box, slot.vertical(), trimVertical, material);
        }

        private void addEdge(QuadCollection.Builder quads, List<TileItem> tiles, TileSlot slot, AABB box, Direction edge,
                             boolean trimmed, TileMaterials material) {
            if (!trimmed) {
                quads.addCulledFace(edge, quad(slot, box, edge, material.side));
            }
            if (tiles.get(slot.beside(edge).index()) == null) {
                quads.addUnculledFace(quad(slot, box, edge.getOpposite(), material.side));
            }
        }

        private static boolean isTrimmed(List<TileItem> tiles, TileSlot slot, Direction edge) {
            return edge.ordinal() < slot.face().ordinal() && tiles.get(slot.acrossCorner(edge).index()) != null;
        }

        private static AABB trim(AABB box, Direction edge) {
            return box.contract(edge.getStepX() * TileSlot.THICKNESS, edge.getStepY() * TileSlot.THICKNESS, edge.getStepZ() * TileSlot.THICKNESS);
        }

        @Override
        public @Nullable Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
            List<TileItem> tiles = getTiles(level, pos);
            return tiles == null ? null : new GeometryKey(this, tiles);
        }

        @Override
        public Material.Baked particleMaterial() {
            return defaultParticle;
        }

        @Override
        public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {
            List<TileItem> tiles = getTiles(level, pos);
            if (tiles == null) return defaultParticle;
            for (TileItem tile : tiles) {
                if (tile != null) return materials.get(tile).front;
            }
            return defaultParticle;
        }

        @Override
        public @BakedQuad.MaterialFlags int materialFlags() {
            return flags;
        }
    }

    private record GeometryKey(Baked model, List<TileItem> tiles) {
    }
}
