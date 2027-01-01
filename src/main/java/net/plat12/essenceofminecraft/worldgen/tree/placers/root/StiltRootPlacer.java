package net.plat12.essenceofminecraft.worldgen.tree.placers.root;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.IntProviders;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.rootplacers.AboveRootPlacement;
import net.minecraft.world.level.levelgen.feature.rootplacers.RootPlacer;
import net.minecraft.world.level.levelgen.feature.rootplacers.RootPlacerType;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.plat12.essenceofminecraft.worldgen.tree.placers.ModTreePlacers;

import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;

public class StiltRootPlacer extends RootPlacer {
    public static final MapCodec<StiltRootPlacer> CODEC = RecordCodecBuilder.mapCodec(instance ->
            rootPlacerParts(instance)
                    .and(instance.group(
                            IntProviders.codec(1, 12).fieldOf("root_count").forGetter(placer -> placer.rootCount),
                            IntProviders.codec(1, 8).fieldOf("root_reach").forGetter(placer -> placer.rootReach)))
                    .apply(instance, StiltRootPlacer::new));

    private final IntProvider rootCount;
    private final IntProvider rootReach;

    public StiltRootPlacer(IntProvider trunkOffsetY, Holder<BlockStateProvider> rootProvider, Optional<AboveRootPlacement> aboveRootPlacement,
                           IntProvider rootCount, IntProvider rootReach) {
        super(trunkOffsetY, rootProvider, aboveRootPlacement);
        this.rootCount = rootCount;
        this.rootReach = rootReach;
    }

    @Override
    protected RootPlacerType<?> type() {
        return ModTreePlacers.STILT_ROOT_PLACER.get();
    }

    @Override
    public boolean placeRoots(WorldGenLevel level, BiConsumer<BlockPos, BlockState> rootSetter, RandomSource random,
                              BlockPos origin, BlockPos trunkOrigin, TreeFeature config) {
        Set<BlockPos> rootPositions = new LinkedHashSet<>();
        int archHeight = trunkOrigin.getY() - origin.getY();
        int roots = rootCount.sample(random);
        float firstAngle = random.nextFloat() * Mth.TWO_PI;
        for (int root = 0; root < roots; root++) {
            float angle = firstAngle + (root + random.nextFloat() * 0.4F) * Mth.TWO_PI / roots;
            int reach = rootReach.sample(random);
            int archSteps = 2 * (archHeight + reach);
            for (int step = 0; step <= archSteps + 8; step++) {
                float bend = Math.min((float) step / archSteps, 1) * Mth.HALF_PI;
                float distance = 1.5F + reach * Mth.sin(bend);
                BlockPos rootPos = trunkOrigin.offset(
                        Mth.floor(1 + Mth.cos(angle) * distance),
                        -Math.round(archHeight * (1 - Mth.cos(bend))) - Math.max(step - archSteps, 0),
                        Mth.floor(1 + Mth.sin(angle) * distance));
                if (!canPlaceRoot(level, rootPos)) break;
                boolean isInsideTrunk = rootPos.getX() - trunkOrigin.getX() >= 0 && rootPos.getX() - trunkOrigin.getX() <= 1
                        && rootPos.getZ() - trunkOrigin.getZ() >= 0 && rootPos.getZ() - trunkOrigin.getZ() <= 1;
                if (!isInsideTrunk) {
                    rootPositions.add(rootPos);
                }
            }
        }

        rootPositions.stream().sorted(Comparator.comparingInt(Vec3i::getY).reversed())
                .forEach(p -> placeRoot(level, rootSetter, random, p, config));
        return true;
    }
}
