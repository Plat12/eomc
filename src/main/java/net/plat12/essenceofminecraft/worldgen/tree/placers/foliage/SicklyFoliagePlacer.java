package net.plat12.essenceofminecraft.worldgen.tree.placers.foliage;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.plat12.essenceofminecraft.worldgen.tree.placers.ModTreePlacers;

public class SicklyFoliagePlacer extends FoliagePlacer {
    public static final MapCodec<SicklyFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(instance ->
            foliagePlacerParts(instance).apply(instance, SicklyFoliagePlacer::new));

    public SicklyFoliagePlacer(IntProvider radius, IntProvider offset) {
        super(radius, offset);
    }

    @Override
    protected FoliagePlacerType<?> type() {
        return ModTreePlacers.SICKLY_FOLIAGE_PLACER.get();
    }

    @Override
    protected void createFoliage(WorldGenLevel level, FoliageSetter foliageSetter, RandomSource random, TreeFeature config,
                                 int treeHeight, FoliageAttachment foliageAttachment, int foliageHeight, int leafRadius, int offset) {
        int radius = leafRadius + foliageAttachment.radiusOffsetXZ();
        placeLeavesRow(level, foliageSetter, random, config, foliageAttachment.pos(), radius - 1, offset, foliageAttachment.doubleTrunk());
        placeLeavesRow(level, foliageSetter, random, config, foliageAttachment.pos(), radius, offset - 1, foliageAttachment.doubleTrunk());
    }

    @Override
    public int foliageHeight(RandomSource random, int treeHeight, TreeFeature config) {
        return 2;
    }

    @Override
    protected boolean shouldSkipLocation(RandomSource random, int dx, int y, int dz, int currentRadius, boolean doubleTrunk) {
        return dx + dz > currentRadius || dx + dz == currentRadius && random.nextFloat() < 0.45F;
    }
}
