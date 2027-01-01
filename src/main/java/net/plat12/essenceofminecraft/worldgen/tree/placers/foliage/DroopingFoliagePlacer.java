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

public class DroopingFoliagePlacer extends FoliagePlacer {
    public static final MapCodec<DroopingFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(instance ->
            foliagePlacerParts(instance).apply(instance, DroopingFoliagePlacer::new));

    public DroopingFoliagePlacer(IntProvider radius, IntProvider offset) {
        super(radius, offset);
    }

    @Override
    protected FoliagePlacerType<?> type() {
        return ModTreePlacers.DROOPING_FOLIAGE_PLACER.get();
    }

    @Override
    protected void createFoliage(WorldGenLevel level, FoliageSetter foliageSetter, RandomSource random, TreeFeature config,
                                 int treeHeight, FoliageAttachment foliageAttachment, int foliageHeight, int leafRadius, int offset) {
        int radius = leafRadius + foliageAttachment.radiusOffsetXZ();
        placeLeavesRow(level, foliageSetter, random, config, foliageAttachment.pos(), radius - 1, offset, foliageAttachment.doubleTrunk());
        placeLeavesRowWithHangingLeavesBelow(level, foliageSetter, random, config, foliageAttachment.pos(), radius, offset - 1,
                foliageAttachment.doubleTrunk(), 0.6F, 0.5F);
    }

    @Override
    public int foliageHeight(RandomSource random, int treeHeight, TreeFeature config) {
        return 2;
    }

    @Override
    protected boolean shouldSkipLocation(RandomSource random, int dx, int y, int dz, int currentRadius, boolean doubleTrunk) {
        return dx + dz > currentRadius + 1;
    }
}
