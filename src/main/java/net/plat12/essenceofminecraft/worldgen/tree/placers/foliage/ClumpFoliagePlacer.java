package net.plat12.essenceofminecraft.worldgen.tree.placers.foliage;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.foliageplacers.BlobFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.plat12.essenceofminecraft.worldgen.tree.placers.ModTreePlacers;

public class ClumpFoliagePlacer extends BlobFoliagePlacer {
    public static final MapCodec<ClumpFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(instance ->
            blobParts(instance).apply(instance, ClumpFoliagePlacer::new));

    public ClumpFoliagePlacer(IntProvider radius, IntProvider offset, int height) {
        super(radius, offset, height);
    }

    @Override
    protected FoliagePlacerType<?> type() {
        return ModTreePlacers.CLUMP_FOLIAGE_PLACER.get();
    }

    @Override
    protected void createFoliage(WorldGenLevel level, FoliageSetter foliageSetter, RandomSource random, TreeFeature config,
                                 int treeHeight, FoliageAttachment foliageAttachment, int foliageHeight, int leafRadius, int offset) {
        for (int y = height; y >= -height; y--) {
            placeLeavesRow(level, foliageSetter, random, config, foliageAttachment.pos().above(offset - 1),
                    leafRadius + foliageAttachment.radiusOffsetXZ(), y, foliageAttachment.doubleTrunk());
        }
    }

    @Override
    protected boolean shouldSkipLocation(RandomSource random, int dx, int y, int dz, int currentRadius, boolean doubleTrunk) {
        float distance = (dx * dx + dz * dz) / Mth.square(currentRadius + 0.3F) + y * y / Mth.square(height + 0.5F);
        return distance > 1 || dx + dz + Math.abs(y) > 6 || distance > 0.7F && random.nextFloat() < 0.25F;
    }
}
