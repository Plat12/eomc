package net.plat12.essenceofminecraft.worldgen.tree.placers.foliage;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.foliageplacers.BlobFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.plat12.essenceofminecraft.worldgen.tree.placers.ModTreePlacers;

public class CanopyFoliagePlacer extends BlobFoliagePlacer {
    public static final MapCodec<CanopyFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(instance ->
            blobParts(instance).apply(instance, CanopyFoliagePlacer::new));

    public CanopyFoliagePlacer(IntProvider radius, IntProvider offset, int height) {
        super(radius, offset, height);
    }

    @Override
    protected FoliagePlacerType<?> type() {
        return ModTreePlacers.CANOPY_FOLIAGE_PLACER.get();
    }

    @Override
    protected void createFoliage(WorldGenLevel level, FoliageSetter foliageSetter, RandomSource random, TreeFeature config,
                                 int treeHeight, FoliageAttachment foliageAttachment, int foliageHeight, int leafRadius, int offset) {
        if (foliageAttachment.radiusOffsetXZ() <= 0) {
            super.createFoliage(level, foliageSetter, random, config, treeHeight, foliageAttachment, foliageHeight, leafRadius, offset);
            return;
        }
        int radius = leafRadius + foliageAttachment.radiusOffsetXZ();
        placeLeavesRow(level, foliageSetter, random, config, foliageAttachment.pos(), radius - 1, offset, foliageAttachment.doubleTrunk());
        placeLeavesRow(level, foliageSetter, random, config, foliageAttachment.pos(), radius, offset - 1, foliageAttachment.doubleTrunk());
    }

    @Override
    protected boolean shouldSkipLocation(RandomSource random, int dx, int y, int dz, int currentRadius, boolean doubleTrunk) {
        return currentRadius > radius.maxInclusive()
                ? dx + dz > currentRadius + 1
                : super.shouldSkipLocation(random, dx, y, dz, currentRadius, doubleTrunk);
    }
}
