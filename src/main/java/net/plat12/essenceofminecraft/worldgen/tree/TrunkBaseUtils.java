package net.plat12.essenceofminecraft.worldgen.tree;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.FlowerBedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.TreeFeature;

import java.util.function.BiConsumer;

public class TrunkBaseUtils {

    public static boolean isReplaceableByTrunk(WorldGenLevel level, BlockPos pos) {
        return TreeFeature.validTreePos(level, pos)
                || level.isStateAtPosition(pos, s -> s.getBlock() instanceof FlowerBedBlock);
    }

    public static void placeFlaredBase(WorldGenLevel level, BiConsumer<BlockPos, BlockState> trunkSetter, RandomSource random, BlockPos origin,
                                       TreeFeature config, int flareHeight, IntProvider rootLength, boolean isHollow) {
        for (int i = 0; i < 4; i++) {
            extendTrunkToGround(level, trunkSetter, random, origin.offset(i % 2, -1, i / 2), config);
        }

        int entrance = random.nextInt(8);
        for (int column = 0; column < 8; column++) {
            Direction side = Direction.from2DDataValue(column / 2);
            BlockPos columnPos = origin
                    .offset(side.getAxis() == Direction.Axis.Z ? column % 2 : 0, 0,
                            side.getAxis() == Direction.Axis.X ? column % 2 : 0)
                    .relative(side, side.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 2 : 1);

            boolean isEntrance = isHollow && column == entrance;
            int columnHeight = isHollow ? random.nextIntBetweenInclusive(5, 6) : random.nextIntBetweenInclusive(1, flareHeight);
            for (int y = isEntrance ? 2 : 0; y < columnHeight; y++) {
                placeLogIfPossible(level, trunkSetter, random, columnPos.above(y), config, Direction.Axis.Y);
            }
            extendTrunkToGround(level, trunkSetter, random, columnPos.below(), config);

            if (!isEntrance && random.nextBoolean()) {
                placeSurfaceRoot(level, trunkSetter, random, columnPos, config, side, rootLength.sample(random));
            }
        }
    }

    private static void extendTrunkToGround(WorldGenLevel level, BiConsumer<BlockPos, BlockState> trunkSetter, RandomSource random,
                                            BlockPos pos, TreeFeature config) {
        for (int depth = 0; depth < 6; depth++) {
            if (!placeLogIfPossible(level, trunkSetter, random, pos.below(depth), config, Direction.Axis.Y)) {
                break;
            }
        }
    }

    private static void placeSurfaceRoot(WorldGenLevel level, BiConsumer<BlockPos, BlockState> trunkSetter, RandomSource random,
                                         BlockPos start, TreeFeature config, Direction side, int length) {
        BlockPos rootPos = start;
        for (int i = 0; i < length; i++) {
            rootPos = rootPos.relative(side);
            if (random.nextFloat() < 0.35F) {
                rootPos = rootPos.relative(random.nextBoolean() ? side.getClockWise() : side.getCounterClockWise());
            }
            if (!isReplaceableByTrunk(level, rootPos)) {
                rootPos = rootPos.above();
            }
            for (int drop = 0; drop < 2 && isReplaceableByTrunk(level, rootPos.below()); drop++) {
                rootPos = rootPos.below();
            }
            if (isReplaceableByTrunk(level, rootPos.below())
                    || !placeLogIfPossible(level, trunkSetter, random, rootPos, config, side.getAxis())) {
                return;
            }
        }
    }

    private static boolean placeLogIfPossible(WorldGenLevel level, BiConsumer<BlockPos, BlockState> trunkSetter, RandomSource random,
                                              BlockPos pos, TreeFeature config, Direction.Axis axis) {
        if (!isReplaceableByTrunk(level, pos)) return false;
        trunkSetter.accept(pos, config.trunkProvider().value().getState(level, random, pos).trySetValue(BlockStateProperties.AXIS, axis));
        return true;
    }
}
