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

public class SwampOakTrunkPlacer extends TrunkPlacer {
    public static final MapCodec<SwampOakTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(instance ->
            trunkPlacerParts(instance).apply(instance, SwampOakTrunkPlacer::new));

    public SwampOakTrunkPlacer(int baseHeight, int heightRandA, int heightRandB) {
        super(baseHeight, heightRandA, heightRandB);
    }

    @Override
    protected TrunkPlacerType<?> type() {
        return ModTreePlacers.SWAMP_OAK_TRUNK_PLACER.get();
    }

    @Override
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(WorldGenLevel level, BiConsumer<BlockPos, BlockState> trunkSetter,
                                                            RandomSource random, int treeHeight, BlockPos origin, TreeFeature config) {
        placeBelowTrunkBlock(level, trunkSetter, random, origin.below(), config);
        placeRoots(level, trunkSetter, random, origin, config);

        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        float shape = random.nextFloat();
        if (shape < 0.35F) {
            return placeLeaningTrunk(level, trunkSetter, random, treeHeight, origin, config, lean);
        } else if (shape < 0.7F) {
            return placeTwinTrunk(level, trunkSetter, random, treeHeight, origin, config, lean);
        }
        return placeWideTrunk(level, trunkSetter, random, Math.min(treeHeight, 6), origin, config);
    }

    private void placeRoots(WorldGenLevel level, BiConsumer<BlockPos, BlockState> trunkSetter, RandomSource random,
                            BlockPos origin, TreeFeature config) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (random.nextFloat() < 0.6F) {
                int y = random.nextInt(2);
                while (y >= -2 && placeLog(level, trunkSetter, random, origin.above(y).relative(direction), config)) {
                    y--;
                }
            }
        }
    }

    private List<FoliagePlacer.FoliageAttachment> placeLeaningTrunk(WorldGenLevel level, BiConsumer<BlockPos, BlockState> trunkSetter, RandomSource random,
                                                                    int height, BlockPos origin, TreeFeature config, Direction lean) {
        for (int y = 0; y < height; y++) {
            int offset = y < 2 ? 0 : y < height - 2 ? 1 : 2;
            placeLog(level, trunkSetter, random, origin.above(y).relative(lean, offset), config);
        }
        return List.of(new FoliagePlacer.FoliageAttachment(origin.above(height).relative(lean, 2), 0, false));
    }

    private List<FoliagePlacer.FoliageAttachment> placeTwinTrunk(WorldGenLevel level, BiConsumer<BlockPos, BlockState> trunkSetter, RandomSource random,
                                                                 int height, BlockPos origin, TreeFeature config, Direction lean) {
        int splitHeight = random.nextIntBetweenInclusive(1, 2);
        for (int y = 0; y <= splitHeight; y++) {
            placeLog(level, trunkSetter, random, origin.above(y), config);
        }

        List<FoliagePlacer.FoliageAttachment> crowns = new ArrayList<>();
        for (Direction side : List.of(lean, lean.getOpposite())) {
            int stemHeight = Math.max(height - random.nextInt(2), 5);
            for (int y = splitHeight; y < stemHeight; y++) {
                placeLog(level, trunkSetter, random, origin.above(y).relative(side, y < splitHeight + 2 ? 1 : 2), config);
            }
            crowns.add(new FoliagePlacer.FoliageAttachment(origin.above(stemHeight).relative(side, stemHeight > splitHeight + 2 ? 2 : 1), -1, false));
        }
        return crowns;
    }

    private List<FoliagePlacer.FoliageAttachment> placeWideTrunk(WorldGenLevel level, BiConsumer<BlockPos, BlockState> trunkSetter, RandomSource random,
                                                                 int height, BlockPos origin, TreeFeature config) {
        for (int y = 0; y < height; y++) {
            placeLog(level, trunkSetter, random, origin.above(y), config);
        }

        List<FoliagePlacer.FoliageAttachment> crowns = new ArrayList<>();
        crowns.add(new FoliagePlacer.FoliageAttachment(origin.above(height), 0, false));
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (random.nextFloat() < 0.75F) {
                int length = random.nextIntBetweenInclusive(2, 3);
                BlockPos branchPos = origin.above(height - 2);
                for (int i = 1; i <= length; i++) {
                    placeLog(level, trunkSetter, random, branchPos.relative(side, i), config,
                            state -> state.trySetValue(BlockStateProperties.AXIS, side.getAxis()));
                }
                placeLog(level, trunkSetter, random, branchPos.relative(side, length).above(), config);
                crowns.add(new FoliagePlacer.FoliageAttachment(branchPos.relative(side, length).above(2), -1, false));
            }
        }
        return crowns;
    }
}
