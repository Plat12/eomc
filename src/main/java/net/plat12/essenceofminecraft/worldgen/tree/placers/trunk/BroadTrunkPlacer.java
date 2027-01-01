package net.plat12.essenceofminecraft.worldgen.tree.placers.trunk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.DarkOakTrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;
import net.plat12.essenceofminecraft.worldgen.tree.placers.ModTreePlacers;

import java.util.List;
import java.util.function.BiConsumer;

import static net.plat12.essenceofminecraft.worldgen.tree.TrunkBaseUtils.placeFlaredBase;

public class BroadTrunkPlacer extends DarkOakTrunkPlacer {
    public static final MapCodec<BroadTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(instance ->
            trunkPlacerParts(instance)
                    .and(Codec.intRange(0, 4).fieldOf("lower_branches").forGetter(placer -> placer.lowerBranches))
                    .apply(instance, BroadTrunkPlacer::new));

    private final int lowerBranches;

    public BroadTrunkPlacer(int baseHeight, int heightRandA, int heightRandB, int lowerBranches) {
        super(baseHeight, heightRandA, heightRandB);
        this.lowerBranches = lowerBranches;
    }

    @Override
    protected TrunkPlacerType<?> type() {
        return ModTreePlacers.BROAD_TRUNK_PLACER.get();
    }

    @Override
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(WorldGenLevel level, BiConsumer<BlockPos, BlockState> trunkSetter,
                                                            RandomSource random, int treeHeight, BlockPos origin, TreeFeature config) {
        float shape = random.nextFloat();
        boolean isWide = shape < 0.35F;
        int height = isWide ? baseHeight : treeHeight;
        List<FoliagePlacer.FoliageAttachment> crowns = super.placeTrunk(level, trunkSetter, random, height, origin, config);
        placeFlaredBase(level, trunkSetter, random, origin, config, 2, UniformInt.of(1, 2), false);

        int topBranches = isWide ? 4 : shape < 0.65F ? 1 : 0;
        int firstSide = random.nextInt(4);
        for (int branch = 0; branch < topBranches + lowerBranches; branch++) {
            Direction side = Direction.from2DDataValue((firstSide + branch) % 4);
            int branchHeight = branch < topBranches ? height - 4 : height - 6 + (branch - topBranches) % 2;
            int corner = random.nextInt(2);
            BlockPos branchPos = origin
                    .offset(side.getAxis() == Direction.Axis.Z ? corner : 0, branchHeight, side.getAxis() == Direction.Axis.X ? corner : 0)
                    .relative(side, side.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 1 : 0);
            for (int i = 1; i <= 4; i++) {
                placeLog(level, trunkSetter, random, branchPos.relative(side, i).above(i / 2), config,
                        state -> state.trySetValue(BlockStateProperties.AXIS, side.getAxis()));
            }
            crowns.add(new FoliagePlacer.FoliageAttachment(branchPos.relative(side, 4).above(3), 0, false));
        }
        return crowns;
    }
}
