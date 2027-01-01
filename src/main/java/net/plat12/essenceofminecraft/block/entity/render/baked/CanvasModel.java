package net.plat12.essenceofminecraft.block.entity.render.baked;

import com.mojang.blaze3d.platform.Transparency;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.DynamicBlockStateModel;
import net.neoforged.neoforge.client.model.block.CustomUnbakedBlockStateModel;
import net.neoforged.neoforge.client.model.quad.MutableQuad;
import net.plat12.essenceofminecraft.block.entity.entities.CanvasBlockEntity;
import net.plat12.essenceofminecraft.block.entity.entityblocks.CanvasBlock;
import net.plat12.essenceofminecraft.data.component.components.canvas.Canvas;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;

public class CanvasModel implements CustomUnbakedBlockStateModel {

    public static final MapCodec<CanvasModel> CODEC = MapCodec.unit(CanvasModel::new);

    private static final Identifier WHITE_TEXTURE = modIdentifier("block/white");
    private static final Material WHITE_MATERIAL = new Material(WHITE_TEXTURE);
    private static final ModelDebugName DEBUG_NAME = () -> "canvas_model";

    @Override
    public MapCodec<? extends CustomUnbakedBlockStateModel> codec() {
        return CODEC;
    }

    @Override
    public void resolveDependencies(Resolver resolver) {
    }

    @Override
    public BlockStateModel bake(ModelBaker baker) {
        return new Baked(baker.materials().get(WHITE_MATERIAL, DEBUG_NAME));
    }

    public static class Baked implements DynamicBlockStateModel {

        private static final int CANVAS_SIDE = 16;
        private static final float DEPTH = 15.0f / 16.0f;
        private static final float PIXEL = 1.0f / 16.0f;

        private final Material.Baked whiteMaterial;

        public Baked(Material.Baked whiteMaterial) {
            this.whiteMaterial = whiteMaterial;
        }

        @Override
        public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state,
                                 RandomSource random, List<BlockStateModelPart> parts) {
            BlockEntity be = level.getBlockEntity(pos);
            if (!(be instanceof CanvasBlockEntity canvasEntity)) return;

            Canvas canvas = canvasEntity.getCanvas();
            if (canvas == null) return;

            Direction facing = state.getValue(CanvasBlock.FACING);
            List<BakedQuad> quads = buildQuads(canvas, facing);
            if (quads.isEmpty()) return;

            parts.add(new Part(quads, whiteMaterial));
        }

        private List<BakedQuad> buildQuads(Canvas canvas, Direction facing) {
            List<BakedQuad> quads = new ArrayList<>(CANVAS_SIDE * CANVAS_SIDE);
            MutableQuad mq = new MutableQuad();

            for (int py = 0; py < CANVAS_SIDE; py++) {
                for (int px = 0; px < CANVAS_SIDE; px++) {
                    quads.add(buildPixelQuad(mq, facing, px, py, canvas.getColor(px, py), canvas.isEmissive(px, py)));
                }
            }

            return quads;
        }

        private BakedQuad buildPixelQuad(MutableQuad mq, Direction facing, int px, int py,
                                         int color, boolean emissive) {
            float left = px * PIXEL;
            float right = (px + 1) * PIXEL;
            float bottom = (CANVAS_SIDE - py - 1) * PIXEL;
            float top = (CANVAS_SIDE - py) * PIXEL;
            boolean notEmissive = !emissive;


            mq.reset();
            mq.setSprite(whiteMaterial, Transparency.NONE);
            mq.setDirection(facing);


            mq.setCubeFaceFromSpriteCoords(facing, left, bottom, right, top, DEPTH);

            mq.setUvFromSprite(0, 0f, 0f);
            mq.setUvFromSprite(1, 1f, 0f);
            mq.setUvFromSprite(2, 1f, 1f);
            mq.setUvFromSprite(3, 0f, 1f);

            mq.setColor(color);
            mq.setTintIndex(-1);
            mq.setShadeOverride(emissive ? Direction.UP : null);
            mq.setLightEmission(emissive ? 15 : 0);
            mq.setAmbientOcclusion(notEmissive);

            return mq.toBakedQuad();
        }

        @Override
        public @Nullable Object createGeometryKey(BlockAndTintGetter level, BlockPos pos,
                                                  BlockState state, RandomSource random) {
            BlockEntity be = level.getBlockEntity(pos);
            if (!(be instanceof CanvasBlockEntity canvasEntity)) return null;
            Canvas canvas = canvasEntity.getCanvas();
            if (canvas == null) return null;
            Direction facing = state.getValue(CanvasBlock.FACING);
            return new GeometryKey(facing, canvas.getFlattenedColors().clone());
        }

        @Override
        public Material.Baked particleMaterial() {
            return whiteMaterial;
        }

        @Override
        public @BakedQuad.MaterialFlags int materialFlags() {
            return 0;
        }

        private record Part(List<BakedQuad> quads, Material.Baked material) implements BlockStateModelPart {

            @Override
            public List<BakedQuad> getQuads(@Nullable Direction cullFace) {
                return cullFace == null ? quads : List.of();
            }

            @Override
            public Material.Baked particleMaterial() {
                return material;
            }

            @Override
            public @BakedQuad.MaterialFlags int materialFlags() {
                return 0;
            }

            @Override
            @Deprecated
            public boolean useAmbientOcclusion() {
                return false;
            }
        }

        private record GeometryKey(Direction facing, int[] colors) {
            @Override
            public boolean equals(Object o) {
                if (!(o instanceof GeometryKey(Direction facing1, int[] colors1))) return false;
                return facing == facing1 && Arrays.equals(colors, colors1);
            }

            @Override
            public int hashCode() {
                return 31 * facing.hashCode() + Arrays.hashCode(colors);
            }
        }
    }
}