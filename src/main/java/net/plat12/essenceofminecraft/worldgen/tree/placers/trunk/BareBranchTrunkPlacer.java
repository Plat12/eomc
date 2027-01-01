package net.plat12.essenceofminecraft.worldgen.tree.placers.trunk;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;
import net.plat12.essenceofminecraft.worldgen.tree.placers.ModTreePlacers;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

public class BareBranchTrunkPlacer extends TrunkPlacer {
    public static final MapCodec<BareBranchTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(instance ->
            trunkPlacerParts(instance).apply(instance, BareBranchTrunkPlacer::new));

    public BareBranchTrunkPlacer(int baseHeight, int heightRandA, int heightRandB) {
        super(baseHeight, heightRandA, heightRandB);
    }

    @Override
    protected TrunkPlacerType<?> type() {
        return ModTreePlacers.BARE_BRANCH_TRUNK_PLACER.get();
    }

    @Override
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(WorldGenLevel level, BiConsumer<BlockPos, BlockState> trunkSetter,
                                                            RandomSource random, int treeHeight, BlockPos origin, TreeFeature config) {
        placeBelowTrunkBlock(level, trunkSetter, random, origin.below(), config);

        boolean hasLongCrown = treeHeight >= 10 && random.nextFloat() < 0.4F;
        int highestBranch = treeHeight - (hasLongCrown ? 7 : 5);
        int lastBranch = 0;
        for (int y = 0; y < treeHeight; y++) {
            BlockPos trunkPos = origin.above(y);
            placeLog(level, trunkSetter, random, trunkPos, config);

            if (y >= 2 && y <= highestBranch && y > lastBranch + 1 && random.nextFloat() < 0.4F) {
                lastBranch = y;
                Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                placeLog(level, trunkSetter, random, trunkPos.relative(side), config,
                        state -> state.trySetValue(BlockStateProperties.AXIS, side.getAxis()));
            }
        }

        List<FoliagePlacer.FoliageAttachment> crowns = new ArrayList<>();
        crowns.add(new FoliagePlacer.FoliageAttachment(origin.above(treeHeight), 0, false));
        if (hasLongCrown) {
            crowns.add(new FoliagePlacer.FoliageAttachment(origin.above(treeHeight - 2), 0, false));
        }
        return crowns;
    }
}
