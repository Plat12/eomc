package net.plat12.essenceofminecraft.worldgen.tree;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.IntProviders;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

public record MegaFungusFeature(BlockState stem, BlockState hat, BlockState decor, IntProvider height, int capRadius,
                                int capHeight,
                                int capCount, IntProvider sideCapCount, boolean hasWeepingVines) implements Feature {
    public static final MapCodec<MegaFungusFeature> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            BlockState.CODEC.fieldOf("stem").forGetter(MegaFungusFeature::stem),
            BlockState.CODEC.fieldOf("hat").forGetter(MegaFungusFeature::hat),
            BlockState.CODEC.fieldOf("decor").forGetter(MegaFungusFeature::decor),
            IntProviders.codec(8, 40).fieldOf("height").forGetter(MegaFungusFeature::height),
            Codec.intRange(1, 10).fieldOf("cap_radius").forGetter(MegaFungusFeature::capRadius),
            Codec.intRange(1, 10).fieldOf("cap_height").forGetter(MegaFungusFeature::capHeight),
            Codec.intRange(1, 4).fieldOf("cap_count").forGetter(MegaFungusFeature::capCount),
            IntProviders.codec(0, 6).fieldOf("side_cap_count").forGetter(MegaFungusFeature::sideCapCount),
            Codec.BOOL.fieldOf("has_weeping_vines").forGetter(MegaFungusFeature::hasWeepingVines)
    ).apply(instance, MegaFungusFeature::new));

    private static void placeWeepingVines(WorldGenLevel level, RandomSource random, BlockPos top, int length) {
        for (int depth = 0; depth <= length; depth++) {
            BlockPos vinePos = top.below(depth);
            if (!level.isEmptyBlock(vinePos)) continue;
            if (depth == length || !level.isEmptyBlock(vinePos.below())) {
                level.setBlock(vinePos, Blocks.WEEPING_VINES.defaultBlockState()
                        .setValue(GrowingPlantHeadBlock.AGE, random.nextIntBetweenInclusive(23, 25)), Block.UPDATE_CLIENTS);
                return;
            }
            level.setBlock(vinePos, Blocks.WEEPING_VINES_PLANT.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public MapCodec<MegaFungusFeature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {
        int stemHeight = this.height.sample(random);
        for (int y = 0; y <= stemHeight; y++) {
            for (int i = 0; i < 4; i++) {
                if (level.isOutsideBuildHeight(origin.getY() + y) || !canStemReplace(level, origin.offset(i % 2, y, i / 2))) {
                    stemHeight = y - 1;
                }
            }
        }
        if (stemHeight < this.height.minInclusive()) return false;

        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        for (int y = 0; y < stemHeight; y++) {
            BlockPos stemPos = origin.above(y).relative(lean, y < stemHeight / 2 ? 0 : 1);
            for (int i = 0; i < 4; i++) {
                placeStem(level, stemPos.offset(i % 2, 0, i / 2));
            }
        }
        for (int i = 0; i < 4; i++) {
            extendStemToGround(level, origin.offset(i % 2, -1, i / 2));
        }
        for (int column = 0; column < 8; column++) {
            Direction side = Direction.from2DDataValue(column / 2);
            BlockPos columnPos = origin
                    .offset(side.getAxis() == Direction.Axis.Z ? column % 2 : 0, 0, side.getAxis() == Direction.Axis.X ? column % 2 : 0)
                    .relative(side, side.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 2 : 1);
            int columnHeight = random.nextIntBetweenInclusive(1, 4);
            for (int y = 0; y < columnHeight; y++) {
                placeStem(level, columnPos.above(y));
            }
            extendStemToGround(level, columnPos.below());
        }

        BlockPos stemTop = origin.above(stemHeight - 1).relative(lean);
        for (int cap = 0; cap < this.capCount; cap++) {
            placeCap(level, random, stemTop.below(cap * 5),
                    this.capRadius - 2 * (this.capCount - 1 - cap), this.capHeight, 1);
        }

        int sideCaps = this.sideCapCount.sample(random);
        int lowestCap = stemHeight - (this.capCount - 1) * 5;
        float firstAngle = random.nextFloat() * Mth.TWO_PI;
        for (int cap = 0; cap < sideCaps; cap++) {
            float angle = firstAngle + Mth.TWO_PI * cap / sideCaps;
            int y = Math.round(lowestCap * (0.35F + random.nextFloat() * 0.3F));
            BlockPos capPos = origin.above(y).relative(lean, y < stemHeight / 2 ? 0 : 1);
            for (int distance = 1; distance <= 3; distance++) {
                BlockPos armPos = capPos.offset(Mth.floor(1 + Mth.cos(angle) * distance), 0, Mth.floor(1 + Mth.sin(angle) * distance));
                placeStem(level, armPos);
                if (distance == 3) {
                    placeCap(level, random, armPos, 2, 2, 0);
                }
            }
        }
        return true;
    }

    private void placeCap(WorldGenLevel level, RandomSource random, BlockPos center, int radius, int height, int extraWidth) {
        for (int dx = -radius; dx <= radius + extraWidth; dx++) {
            for (int dz = -radius; dz <= radius + extraWidth; dz++) {
                int distance = Mth.square(Math.max(Math.max(-dx, dx - extraWidth), 0)) + Mth.square(Math.max(Math.max(-dz, dz - extraWidth), 0));
                if (distance > Mth.square(radius + 0.3F)) continue;

                boolean isRim = distance > Mth.square(radius - 0.7F);
                int bottom = isRim ? -random.nextInt(Math.max(height / 2, 1) + 1) : 0;
                for (int y = height; y >= bottom; y--) {
                    float depth = distance / Mth.square(radius + 0.3F) + y * y / Mth.square(height + 0.5F);
                    boolean isShell = y < 0 || depth > 0.6F;
                    if (y >= 0 && depth > 1 || !isShell && random.nextFloat() > 0.3F) continue;

                    BlockPos pos = center.offset(dx, y, dz);
                    if (level.isStateAtPosition(pos, BlockBehaviour.BlockStateBase::canBeReplaced)) {
                        setBlock(level, pos, random.nextFloat() < (isShell ? 0.02F : 0.3F) ? this.decor : this.hat);
                    }
                }

                BlockPos vinePos = center.offset(dx, bottom - 1, dz);
                if (this.hasWeepingVines && isRim && random.nextFloat() < 0.3F
                        && level.getBlockState(vinePos.above()).is(this.hat.getBlock())) {
                    placeWeepingVines(level, random, vinePos, random.nextIntBetweenInclusive(1, 6));
                }
            }
        }
    }

    private void extendStemToGround(WorldGenLevel level, BlockPos pos) {
        for (int depth = 0; depth < 6 && canStemReplace(level, pos.below(depth)); depth++) {
            placeStem(level, pos.below(depth));
        }
    }

    private void placeStem(WorldGenLevel level, BlockPos pos) {
        if (canStemReplace(level, pos)) {
            setBlock(level, pos, this.stem);
        }
    }

    private static boolean canStemReplace(WorldGenLevel level, BlockPos pos) {
        return level.isStateAtPosition(pos, s -> s.canBeReplaced() || s.getBlock() instanceof VegetationBlock || s.getBlock() instanceof GrowingPlantBlock);
    }
}
