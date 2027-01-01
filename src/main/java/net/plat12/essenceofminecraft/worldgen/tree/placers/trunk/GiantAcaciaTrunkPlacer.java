package net.plat12.essenceofminecraft.worldgen.tree.placers.trunk;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;
import net.plat12.essenceofminecraft.worldgen.tree.placers.ModTreePlacers;

import java.util.List;
import java.util.function.BiConsumer;

import static net.plat12.essenceofminecraft.worldgen.tree.TrunkBaseUtils.placeFlaredBase;

public class GiantAcaciaTrunkPlacer extends TrunkPlacer {
    public static final MapCodec<GiantAcaciaTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(instance ->
            trunkPlacerParts(instance).apply(instance, GiantAcaciaTrunkPlacer::new));

    public GiantAcaciaTrunkPlacer(int baseHeight, int heightRandA, int heightRandB) {
        super(baseHeight, heightRandA, heightRandB);
    }

    @Override
    protected TrunkPlacerType<?> type() {
        return ModTreePlacers.GIANT_ACACIA_TRUNK_PLACER.get();
    }

    @Override
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(WorldGenLevel level, BiConsumer<BlockPos, BlockState> trunkSetter,
                                                            RandomSource random, int treeHeight, BlockPos origin, TreeFeature config) {
        for (int i = 0; i < 4; i++) {
            placeBelowTrunkBlock(level, trunkSetter, random, origin.offset(i % 2, -1, i / 2), config);
        }
        placeFlaredBase(level, trunkSetter, random, origin, config, 2, UniformInt.of(1, 2), false);

        int bendHeight = treeHeight - 8;
        float angle = random.nextFloat() * Mth.TWO_PI;
        BlockPos trunkPos = origin;
        for (int y = 0; y < treeHeight; y++) {
            int distance = Math.clamp(y - bendHeight, 0, 5);
            trunkPos = origin.offset(Math.round(Mth.cos(angle) * distance), y, Math.round(Mth.sin(angle) * distance));
            for (int i = 0; i < 4; i++) {
                placeLog(level, trunkSetter, random, trunkPos.offset(i % 2, 0, i / 2), config);
            }
        }
        for (int i = 0; i < 4; i++) {
            placeLog(level, trunkSetter, random, trunkPos.offset(i % 2 * 3 - 1, 0, i / 2 * 3 - 1), config);
        }

        float limbAngle = angle + Mth.PI + random.nextFloat() - 0.5F;
        BlockPos limbPos = origin;
        for (int distance = 1; distance <= 4; distance++) {
            limbPos = origin.offset(Math.round(Mth.cos(limbAngle) * distance), bendHeight - 2 + distance, Math.round(Mth.sin(limbAngle) * distance));
            for (int i = 0; i < 4; i++) {
                placeLog(level, trunkSetter, random, limbPos.offset(i % 2, 0, i / 2), config);
            }
        }
        return List.of(new FoliagePlacer.FoliageAttachment(trunkPos.above(), 1, true),
                new FoliagePlacer.FoliageAttachment(limbPos.above(), -1, true));
    }
}
