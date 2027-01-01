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

public class PaleOakTrunkPlacer extends TrunkPlacer {
    public static final MapCodec<PaleOakTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(instance ->
            trunkPlacerParts(instance).apply(instance, PaleOakTrunkPlacer::new));

    public PaleOakTrunkPlacer(int baseHeight, int heightRandA, int heightRandB) {
        super(baseHeight, heightRandA, heightRandB);
    }

    @Override
    protected TrunkPlacerType<?> type() {
        return ModTreePlacers.PALE_OAK_TRUNK_PLACER.get();
    }

    @Override
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(WorldGenLevel level, BiConsumer<BlockPos, BlockState> trunkSetter,
                                                            RandomSource random, int treeHeight, BlockPos origin, TreeFeature config) {
        placeBelowTrunkBlock(level, trunkSetter, random, origin.below(), config);

        float shape = random.nextFloat();
        boolean turnsClockwise = random.nextBoolean();
        Direction bend = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        List<BlockPos> trunk = new ArrayList<>();
        BlockPos trunkPos = origin;
        for (int y = 0; y < treeHeight; y++) {
            if (y >= 2 && y % 2 == 0) {
                placeLog(level, trunkSetter, random, trunkPos, config);
                trunkPos = trunkPos.relative(bend);
                if (shape < 0.7F) {
                    boolean turn = shape < 0.4F ? turnsClockwise : random.nextBoolean();
                    bend = turn ? bend.getClockWise() : bend.getCounterClockWise();
                }
            }
            placeLog(level, trunkSetter, random, trunkPos, config);
            trunk.add(trunkPos);
            trunkPos = trunkPos.above();
        }

        List<FoliagePlacer.FoliageAttachment> crowns = new ArrayList<>();
        crowns.add(new FoliagePlacer.FoliageAttachment(trunkPos, 0, false));
        Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        for (int y = treeHeight / 2; y < treeHeight - 1; y += random.nextIntBetweenInclusive(1, 2)) {
            Direction branchSide = side;
            Direction branchTurn = random.nextBoolean() ? side.getClockWise() : side.getCounterClockWise();
            BlockPos branchPos = trunk.get(y);
            int length = random.nextIntBetweenInclusive(1, 2);
            for (int i = 0; i < length; i++) {
                branchPos = branchPos.relative(branchSide);
                placeLog(level, trunkSetter, random, branchPos, config,
                        state -> state.trySetValue(BlockStateProperties.AXIS, branchSide.getAxis()));
                if (random.nextBoolean()) {
                    branchPos = branchPos.above();
                    placeLog(level, trunkSetter, random, branchPos, config);
                } else if (random.nextBoolean()) {
                    branchPos = branchPos.relative(branchTurn);
                    placeLog(level, trunkSetter, random, branchPos, config,
                            state -> state.trySetValue(BlockStateProperties.AXIS, branchTurn.getAxis()));
                }
            }
            if (random.nextFloat() < 0.6F) {
                crowns.add(new FoliagePlacer.FoliageAttachment(branchPos.above(), 0, false));
            }
            side = turnsClockwise ? side.getClockWise() : side.getCounterClockWise();
        }
        return crowns;
    }
}
