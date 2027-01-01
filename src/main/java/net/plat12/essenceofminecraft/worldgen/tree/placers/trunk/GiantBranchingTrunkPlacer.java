package net.plat12.essenceofminecraft.worldgen.tree.placers.trunk;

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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.worldgen.tree.placers.ModTreePlacers;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

import static net.plat12.essenceofminecraft.worldgen.tree.TrunkBaseUtils.isReplaceableByTrunk;
import static net.plat12.essenceofminecraft.worldgen.tree.TrunkBaseUtils.placeFlaredBase;

public class GiantBranchingTrunkPlacer extends TrunkPlacer {
    public static final MapCodec<GiantBranchingTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(instance ->
            trunkPlacerParts(instance)
                    .and(instance.group(
                            TrunkShape.CODEC.fieldOf("trunk_shape").forGetter(placer -> placer.trunkShape),
                            BranchShape.CODEC.fieldOf("branch_shape").forGetter(placer -> placer.branchShape)))
                    .apply(instance, GiantBranchingTrunkPlacer::new));

    private final TrunkShape trunkShape;
    private final BranchShape branchShape;

    public GiantBranchingTrunkPlacer(int baseHeight, int heightRandA, int heightRandB, TrunkShape trunkShape, BranchShape branchShape) {
        super(baseHeight, heightRandA, heightRandB);
        this.trunkShape = trunkShape;
        this.branchShape = branchShape;
    }

    @Override
    protected TrunkPlacerType<?> type() {
        return ModTreePlacers.GIANT_BRANCHING_TRUNK_PLACER.get();
    }

    @Override
    protected boolean validTreePos(WorldGenLevel level, BlockPos pos) {
        return isReplaceableByTrunk(level, pos);
    }

    @Override
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(WorldGenLevel level, BiConsumer<BlockPos, BlockState> trunkSetter,
                                                            RandomSource random, int treeHeight, BlockPos origin, TreeFeature config) {
        if (config.rootPlacer().isEmpty()) {
            for (int i = 0; i < 4; i++) {
                placeBelowTrunkBlock(level, trunkSetter, random, origin.offset(i % 2, -1, i / 2), config);
            }
        }

        boolean isHollow = random.nextFloat() < trunkShape.hollowChance;
        if (trunkShape.flareHeight > 0) {
            placeFlaredBase(level, trunkSetter, random, origin, config, trunkShape.flareHeight, trunkShape.rootLength, isHollow);
        }

        List<FoliagePlacer.FoliageAttachment> crowns = new ArrayList<>();
        int stems = trunkShape.stemCount.sample(random);
        int splitHeight = Math.round(treeHeight * trunkShape.splitHeight);
        float firstStemAngle = random.nextFloat() * Mth.TWO_PI;
        for (int stem = 0; stem < stems; stem++) {
            int stemHeight = stem == 0 ? treeHeight : treeHeight - random.nextInt(treeHeight / 4 + 1);
            int thickHeight = Mth.ceil(stemHeight * trunkShape.thickHeight);
            float stemAngle = firstStemAngle + Mth.TWO_PI * stem / stems;

            List<BlockPos> stemPositions = new ArrayList<>();
            for (int y = 0; y < stemHeight; y++) {
                float progress = Math.max(0, (float) (y - splitHeight) / Math.max(stemHeight - splitHeight, 1));
                float lean = trunkShape.lean * progress;
                float twist = trunkShape.twist * Mth.sin(Mth.TWO_PI * progress);
                BlockPos stemPos = origin.offset(
                        Math.round(Mth.cos(stemAngle) * lean - Mth.sin(stemAngle) * twist), y,
                        Math.round(Mth.sin(stemAngle) * lean + Mth.cos(stemAngle) * twist));
                stemPositions.add(stemPos);
                for (int i = 0; i < (y < thickHeight ? 4 : 1) && (!isHollow || y >= 4); i++) {
                    placeLog(level, trunkSetter, random, stemPos.offset(i % 2, 0, i / 2), config);
                }
            }
            crowns.add(new FoliagePlacer.FoliageAttachment(stemPositions.getLast().above(), 0, thickHeight >= stemHeight));

            int branches = branchShape.count.sample(random);
            int lowestBranch = Math.max(Math.round(stemHeight * branchShape.lowestHeight), stems > 1 ? splitHeight : 0);
            int highestBranch = Math.max(stemHeight - 3, lowestBranch);
            float firstBranchAngle = random.nextFloat() * Mth.TWO_PI;
            for (int branch = 0; branch < branches; branch++) {
                float progress = (float) branch / Math.max(branches - 1, 1);
                int y = lowestBranch + Math.round((highestBranch - lowestBranch) * progress);
                int length = Math.max(Math.round(branchShape.length.sample(random) * (1 - 0.5F * progress)), 1) + 1;
                double center = y < thickHeight ? 1 : 0.5;
                placeBranch(level, trunkSetter, random, config, crowns, Vec3.atLowerCornerOf(stemPositions.get(y)).add(center, 0, center),
                        firstBranchAngle + 2.4F * branch + random.nextFloat() * 0.6F, length, random.nextFloat() < branchShape.forkChance);
            }
        }
        return crowns;
    }

    private void placeBranch(WorldGenLevel level, BiConsumer<BlockPos, BlockState> trunkSetter, RandomSource random, TreeFeature config,
                             List<FoliagePlacer.FoliageAttachment> crowns, Vec3 start, float angle, int length, boolean hasFork) {
        Direction.Axis axis = Math.abs(Mth.cos(angle)) > Math.abs(Mth.sin(angle)) ? Direction.Axis.X : Direction.Axis.Z;
        BlockPos logPos = BlockPos.containing(start);
        for (int i = 1; i <= length; i++) {
            Vec3 branchPoint = start.add(Mth.cos(angle) * i,
                    Math.round(branchShape.rise * length * Math.pow((double) i / length, 1.5)), Mth.sin(angle) * i);
            logPos = BlockPos.containing(branchPoint);
            placeLog(level, trunkSetter, random, logPos, config, state -> state.trySetValue(BlockStateProperties.AXIS, axis));

            if (hasFork && i == length / 2) {
                float turn = (random.nextBoolean() ? 1 : -1) * (0.6F + random.nextFloat() * 0.4F);
                placeBranch(level, trunkSetter, random, config, crowns, branchPoint, angle + turn, length - i, false);
            }
        }
        crowns.add(new FoliagePlacer.FoliageAttachment(logPos.above(), branchShape.leafRadiusOffset.sample(random), false));
    }

    public record TrunkShape(IntProvider stemCount, float splitHeight, int lean, float twist, float thickHeight,
                             int flareHeight, IntProvider rootLength, float hollowChance) {
        public static final Codec<TrunkShape> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                IntProviders.codec(1, 4).fieldOf("stem_count").forGetter(TrunkShape::stemCount),
                Codec.floatRange(0, 1).fieldOf("split_height").forGetter(TrunkShape::splitHeight),
                Codec.intRange(0, 8).fieldOf("lean").forGetter(TrunkShape::lean),
                Codec.floatRange(0, 3).fieldOf("twist").forGetter(TrunkShape::twist),
                Codec.floatRange(0, 1).fieldOf("thick_height").forGetter(TrunkShape::thickHeight),
                Codec.intRange(0, 8).fieldOf("flare_height").forGetter(TrunkShape::flareHeight),
                IntProviders.codec(0, 8).fieldOf("root_length").forGetter(TrunkShape::rootLength),
                Codec.floatRange(0, 1).fieldOf("hollow_chance").forGetter(TrunkShape::hollowChance)
        ).apply(instance, TrunkShape::new));
    }

    public record BranchShape(IntProvider count, IntProvider length, float rise, float lowestHeight, float forkChance,
                              IntProvider leafRadiusOffset) {
        public static final Codec<BranchShape> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                IntProviders.codec(0, 16).fieldOf("count").forGetter(BranchShape::count),
                IntProviders.codec(1, 10).fieldOf("length").forGetter(BranchShape::length),
                Codec.floatRange(0, 0.6F).fieldOf("rise").forGetter(BranchShape::rise),
                Codec.floatRange(0, 1).fieldOf("lowest_height").forGetter(BranchShape::lowestHeight),
                Codec.floatRange(0, 1).fieldOf("fork_chance").forGetter(BranchShape::forkChance),
                IntProviders.codec(-4, 4).fieldOf("leaf_radius_offset").forGetter(BranchShape::leafRadiusOffset)
        ).apply(instance, BranchShape::new));
    }
}
