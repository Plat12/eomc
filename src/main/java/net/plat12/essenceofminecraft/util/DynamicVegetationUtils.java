package net.plat12.essenceofminecraft.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.common.Tags;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.block.blocks.fungi.NetherShelfFungusBlock;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static net.plat12.essenceofminecraft.data.gen.datamap.ModDataMaps.getSaplingFromLeaves;
import static net.plat12.essenceofminecraft.util.ModUtils.*;


public class DynamicVegetationUtils {

    public static final Map<Block, Integer> SAPLING_GAPS = Map.of(
            Blocks.OAK_SAPLING, 4,
            Blocks.DARK_OAK_SAPLING, 5,
            Blocks.BIRCH_SAPLING, 3,
            Blocks.SPRUCE_SAPLING, 4,
            Blocks.JUNGLE_SAPLING, 5,
            Blocks.ACACIA_SAPLING, 6,
            Blocks.CHERRY_SAPLING, 7,
            Blocks.PALE_OAK_SAPLING, 5,
            Blocks.MANGROVE_PROPAGULE, 3,
            Blocks.POPLAR_SAPLING, 5
    );

    public static final Map<Block, Block> MOSSY_BLOCK_MAP = Map.of(
            Blocks.COBBLESTONE, Blocks.MOSSY_COBBLESTONE,
            Blocks.COBBLESTONE_STAIRS, Blocks.MOSSY_COBBLESTONE_STAIRS,
            Blocks.COBBLESTONE_SLAB, Blocks.MOSSY_COBBLESTONE_SLAB,
            Blocks.COBBLESTONE_WALL, Blocks.MOSSY_COBBLESTONE_WALL,

            Blocks.STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS,
            Blocks.STONE_BRICK_STAIRS, Blocks.MOSSY_STONE_BRICK_STAIRS,
            Blocks.STONE_BRICK_SLAB, Blocks.MOSSY_STONE_BRICK_SLAB,
            Blocks.STONE_BRICK_WALL, Blocks.MOSSY_STONE_BRICK_WALL
    );


    public static final List<Block> PLANTS = List.of(Blocks.SHORT_GRASS, Blocks.TALL_GRASS, Blocks.FERN, Blocks.LARGE_FERN, Blocks.PINK_PETALS,
            Blocks.BAMBOO, Blocks.BIG_DRIPLEAF_STEM, Blocks.SMALL_DRIPLEAF, Blocks.LEAF_LITTER, Blocks.PINK_PETALS, Blocks.BUSH, Blocks.DEAD_BUSH,
            Blocks.FIREFLY_BUSH, Blocks.SWEET_BERRY_BUSH, Blocks.CRIMSON_ROOTS, Blocks.WARPED_ROOTS, Blocks.NETHER_SPROUTS,
            Blocks.CRIMSON_FUNGUS, Blocks.WARPED_FUNGUS);

    public static final int UNDERBRUSH_THRESHOLD = 8;

    public static final float SAPLING_VIEWCONE_ANGLE_DEGREES = 80.0f;
    public static final int SAPLING_MAX_RAYCAST_ATTEMPTS = 10;
    public static final float LEAF_LITTER_VIEWCONE_ANGLE_DEGREES = 45.0f;
    public static final int LEAF_LITTER_MAX_RAYCAST_ATTEMPTS = 3;
    public static final int LEAF_SPREAD_DISTANCE = 24;

    private static final float BARREN_THRESHOLD = 0.20f;
    private static final float SHORT_GRASS_ONLY_THRESHOLD = 0.35f;
    private static final float BUSH_THRESHOLD = 0.55f;
    private static final float TALL_GRASS_THRESHOLD = 0.75f;

    private static final SimplexNoise PATCH_NOISE = new SimplexNoise(RandomSource.create(0));

    public static boolean shouldGrowThisTick(ServerLevel level, BlockPos pos, double chance) {
        double scaledChance = chance * ModConfig.World.Vegetation.SPEED.getAsDouble() * 0.25;
        double roll = level.getRandom().nextDouble();
        return roll < scaledChance
                || roll < scaledChance * 2 && ModConfig.World.Vegetation.RAIN_GROWTH.getAsBoolean()
                && level.isRaining() && level.getBiome(pos).value().hasPrecipitation();
    }

    public static void tryPlantSaplingFromLeaf(ServerLevel level, BlockPos pos, BlockState state) {
        if (state.getValue(BlockStateProperties.PERSISTENT)) return;
        Block sapling = getSaplingFromLeaves(state);
        if (sapling == null
                || level.getBlockState(pos.below()).is(BlockTags.BLOCKS_MOTION)
                || !level.isAreaLoaded(pos, LEAF_SPREAD_DISTANCE + getSaplingGap(sapling))
                || !isForestEdge(level, pos, sapling)) return;

        BlockPos plantPos = findPlacementPositionWithRaycast(level, pos, SAPLING_VIEWCONE_ANGLE_DEGREES,
                SAPLING_MAX_RAYCAST_ATTEMPTS, (groundPos, abovePos) -> {
                    if (!sapling.defaultBlockState().canSurvive(level, abovePos)) return false;

                    if (sapling != Blocks.MANGROVE_PROPAGULE && !level.canSeeSky(abovePos)) return false;

                    BlockState existingState = level.getBlockState(abovePos);
                    if (!existingState.canBeReplaced() || existingState.is(BlockTags.SNOW) ||
                            (!existingState.getFluidState().isEmpty() && sapling != Blocks.MANGROVE_PROPAGULE))
                        return false;

                    return !hasTreeOrSaplingNearby(level, abovePos, sapling);
                });

        if (plantPos != null) {
            level.setBlockAndUpdate(plantPos, sapling.defaultBlockState());
        }
    }

    public static void tryPlaceLeafLitter(ServerLevel level, BlockPos pos, BlockState state) {
        if (state.is(Blocks.SPRUCE_LEAVES)
                || level.getBlockState(pos.below()).is(BlockTags.BLOCKS_MOTION)
                || !level.isAreaLoaded(pos, LEAF_SPREAD_DISTANCE)) return;

        BlockState stateToPlace = state.is(Blocks.CHERRY_LEAVES) ? Blocks.PINK_PETALS.defaultBlockState()
                : Blocks.LEAF_LITTER.defaultBlockState();

        BlockPos placementPos = findPlacementPositionWithRaycast(level, pos, LEAF_LITTER_VIEWCONE_ANGLE_DEGREES,
                LEAF_LITTER_MAX_RAYCAST_ATTEMPTS, (groundPos, abovePos) -> {
                    BlockState aboveState = level.getBlockState(abovePos);
                    return aboveState.isEmpty() || aboveState.getBlock().equals(stateToPlace.getBlock());
                });

        if (placementPos != null) {
            tryPlaceOrIncrementSegmentableBlock(level, placementPos, stateToPlace);
        }
    }

    private static BlockPos findPlacementPositionWithRaycast(ServerLevel level, BlockPos sourcePos,
                                                             float viewconeAngleDegrees, int maxAttempts, PlacementValidator placementValidator) {

        RandomSource random = level.getRandom();
        Vec3 sourceVec = Vec3.atCenterOf(sourcePos.below());

        for (int attempt = 0; attempt < maxAttempts; attempt++) {
            Vec3 rayDirection = generateRandomDirectionInViewcone(random, viewconeAngleDegrees);

            Vec3 endVec = sourceVec.add(rayDirection.scale(LEAF_SPREAD_DISTANCE));

            BlockHitResult hitResult = level.clip(new ClipContext(
                    sourceVec,
                    endVec,
                    ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE,
                    CollisionContext.empty()
            ));

            if (hitResult.getType() == HitResult.Type.BLOCK) {
                BlockPos hitPos = hitResult.getBlockPos();
                BlockPos aboveHitPos = hitPos.above();

                BlockState hitState = level.getBlockState(hitPos);
                if (!hitState.getCollisionShape(level, hitPos).isEmpty() &&
                        placementValidator.isValidPlacement(hitPos, aboveHitPos)) {
                    return aboveHitPos;
                }
            }
        }

        return null;
    }

    private static Vec3 generateRandomDirectionInViewcone(RandomSource random, float viewconeAngleDegrees) {
        float maxAngleRad = (float) Math.toRadians(viewconeAngleDegrees);

        float angle = random.nextFloat() * maxAngleRad;

        float azimuth = random.nextFloat() * 2.0f * (float) Math.PI;

        float sinAngle = (float) Math.sin(angle);
        float cosAngle = (float) Math.cos(angle);

        float x = sinAngle * (float) Math.cos(azimuth);
        float y = -cosAngle;
        float z = sinAngle * (float) Math.sin(azimuth);

        return new Vec3(x, y, z).normalize();
    }

    public static int getSaplingGap(Block sapling) {
        return SAPLING_GAPS.getOrDefault(sapling, 4);
    }

    public static boolean hasTreeOrSaplingNearby(ServerLevel level, BlockPos pos, Block sapling) {
        return streamBlocks(level, pos, getSaplingGap(sapling), s -> s.is(Blocks.MANGROVE_ROOTS)
                || s.is(BlockTags.SAPLINGS)
                || s.is(BlockTags.LOGS) && (!s.hasProperty(BlockStateProperties.AXIS)
                || s.getValue(BlockStateProperties.AXIS) == Direction.Axis.Y))
                .findAny().isPresent();
    }

    private static boolean isForestEdge(ServerLevel level, BlockPos pos, Block sapling) {
        int count = 0;
        for (BlockPos columnPos : BlockPos.betweenClosed(pos.offset(-1, 0, -1), pos.offset(1, 0, 1))) {
            BlockPos plantPos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, columnPos);
            if (plantPos.getY() <= pos.getY() + 1
                    && plantPos.getY() >= pos.getY() - 29
                    && sapling.defaultBlockState().canSurvive(level, plantPos)) {
                count++;
            }
        }
        return count >= 3;
    }

    private static boolean isCrowdedByPlants(ServerLevel level, BlockPos pos) {
        int count = 0;
        for (BlockPos nearbyPos : BlockPos.betweenClosed(pos.offset(-2, -1, -2), pos.offset(2, 1, 2))) {
            BlockState state = level.getBlockState(nearbyPos);
            boolean isPlant = PLANTS.contains(state.getBlock())
                    || state.is(Tags.BlockItems.FLOWERS.block())
                    || state.getBlock() instanceof MushroomBlock;
            boolean isUpperHalf = state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)
                    && state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER;
            if (isPlant && !isUpperHalf && !state.is(Blocks.LEAF_LITTER)) {
                count++;
            }
        }
        return count >= 10;
    }

    public static void tryGrowVegetation(ServerLevel level, BlockPos pos) {
        if (!shouldGrowThisTick(level, pos, 0.01)) return;

        BlockPos plantPos = pos.above();
        BlockState plantState = level.getBlockState(plantPos);
        if (plantState.is(BlockTags.SNOW)) return;

        boolean inUnderBrush = level.getBrightness(LightLayer.SKY, plantPos) <= UNDERBRUSH_THRESHOLD;

        if (inUnderBrush) {
            BlockPos coverPos = plantPos;
            while (coverPos.getY() < level.getMaxY() && !level.getBlockState(coverPos).is(BlockTags.BLOCKS_MOTION)) {
                coverPos = coverPos.above();
            }
            if (!level.getBlockState(coverPos).is(BlockTags.LEAVES)) return;
            if (!level.getBlockState(pos).is(Blocks.PODZOL) && ModConfig.World.Vegetation.PODZOL.getAsBoolean()) {
                level.setBlockAndUpdate(pos, Blocks.PODZOL.defaultBlockState());
                return;
            }
        }

        boolean growPlants = ModConfig.World.Vegetation.PLANTS.getAsBoolean();
        if (!growPlants && !inUnderBrush) return;

        Block existingBlock = plantState.getBlock();
        if (growPlants && existingBlock instanceof FlowerBedBlock && plantState.getValue(FlowerBedBlock.AMOUNT) < 4) {
            BlockState newState = plantState.setValue(FlowerBedBlock.AMOUNT,
                    plantState.getValue(FlowerBedBlock.AMOUNT) + 1);
            level.setBlockAndUpdate(plantPos, newState);
            return;
        }

        if (!isValidPlantingSpot(plantState)) return;


        float adjustedNoiseValue = generatePositionNoise(pos.getX(), pos.getZ());

        if (adjustedNoiseValue < BARREN_THRESHOLD) {
            return;
        }

        boolean hasExistingVegetation =
                PLANTS.contains(existingBlock) || plantState.is(Tags.BlockItems.FLOWERS.block());
        if (!hasExistingVegetation && isCrowdedByPlants(level, plantPos)) return;

        RandomSource random = level.getRandom();
        float rand = random.nextFloat();

        Holder<Biome> biome = level.getBiome(pos);

        if (inUnderBrush) {
            float grassChance = 0.2f;

            if (hasExistingVegetation) return;

            if (plantState.canBeReplaced()) {
                if (ModConfig.World.Vegetation.MUSHROOMS.getAsBoolean() && random.nextDouble() < 0.02) {
                    List<Block> mushrooms = getBlockTagContentsFromItemTag(Tags.Items.MUSHROOMS);
                    Block randomMushroom = mushrooms.get(random.nextInt(mushrooms.size()));
                    level.setBlock(plantPos, randomMushroom.defaultBlockState(), 2);
                } else if (growPlants && rand < grassChance) {
                    boolean useFern = biome.is(Tags.Biomes.IS_TAIGA) && random.nextFloat() < 0.15f;
                    Block shortPlant = useFern ? Blocks.FERN : Blocks.SHORT_GRASS;
                    level.setBlock(plantPos, shortPlant.defaultBlockState(), 2);
                }
            }
            return;
        }

        if ((existingBlock == Blocks.SHORT_GRASS || existingBlock == Blocks.FERN) &&
                level.getBlockState(plantPos.above()).canBeReplaced()) {

            if (adjustedNoiseValue >= TALL_GRASS_THRESHOLD) {
                Block tallVariant = existingBlock == Blocks.FERN ? Blocks.LARGE_FERN : Blocks.TALL_GRASS;

                level.setBlock(plantPos, tallVariant.defaultBlockState()
                        .setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER), 2);
                level.setBlock(plantPos.above(), tallVariant.defaultBlockState()
                        .setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER), 2);
            } else if (adjustedNoiseValue >= BUSH_THRESHOLD) {
                if (existingBlock == Blocks.SHORT_GRASS) {
                    level.setBlock(plantPos, Blocks.BUSH.defaultBlockState(), 2);
                }
            }
            return;
        }

        if (hasExistingVegetation) return;

        if (plantState.canBeReplaced()) {
            if (adjustedNoiseValue < SHORT_GRASS_ONLY_THRESHOLD) {
                boolean useFern = biome.is(Tags.Biomes.IS_TAIGA) && random.nextFloat() < 0.15f;
                Block shortPlant = useFern ? Blocks.FERN : Blocks.SHORT_GRASS;
                level.setBlock(plantPos, shortPlant.defaultBlockState(), 2);
            } else if (adjustedNoiseValue < BUSH_THRESHOLD) {
                if (rand < 0.7f) {
                    boolean useFern = biome.is(Tags.Biomes.IS_TAIGA) && random.nextFloat() < 0.15f;
                    Block shortPlant = useFern ? Blocks.FERN : Blocks.SHORT_GRASS;
                    level.setBlock(plantPos, shortPlant.defaultBlockState(), 2);
                } else {
                    level.setBlock(plantPos, Blocks.BUSH.defaultBlockState(), 2);
                }
            } else if (adjustedNoiseValue < TALL_GRASS_THRESHOLD) {
                if (rand < 0.6f) {
                    boolean useFern = biome.is(Tags.Biomes.IS_TAIGA) && random.nextFloat() < 0.15f;
                    Block shortPlant = useFern ? Blocks.FERN : Blocks.SHORT_GRASS;
                    level.setBlock(plantPos, shortPlant.defaultBlockState(), 2);
                } else if (rand < 0.8f) {
                    level.setBlock(plantPos, Blocks.BUSH.defaultBlockState(), 2);
                } else {
                    placeFlowerFromBiomeFeature(level, plantPos, random);
                }
            } else {
                if (rand < 0.4f) {
                    boolean useFern = biome.is(Tags.Biomes.IS_TAIGA) && random.nextFloat() < 0.15f;
                    Block shortPlant = useFern ? Blocks.FERN : Blocks.SHORT_GRASS;
                    level.setBlock(plantPos, shortPlant.defaultBlockState(), 2);
                } else if (rand < 0.65f) {
                    level.setBlock(plantPos, Blocks.BUSH.defaultBlockState(), 2);
                } else if (rand < 0.85f) {
                    placeFlowerFromBiomeFeature(level, plantPos, random);
                } else {
                    if (level.getBlockState(plantPos.above()).canBeReplaced()) {
                        boolean useLargeFern = biome.is(Tags.Biomes.IS_TAIGA) && random.nextFloat() < 0.15f;
                        Block tallVariant = useLargeFern ? Blocks.LARGE_FERN : Blocks.TALL_GRASS;

                        level.setBlock(plantPos, tallVariant.defaultBlockState()
                                .setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER), 2);
                        level.setBlock(plantPos.above(), tallVariant.defaultBlockState()
                                .setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER), 2);
                    }
                }
            }

            if (biome.is(Tags.Biomes.IS_JUNGLE) && rand < 0.1f) {
                level.setBlock(plantPos, Blocks.BAMBOO_SAPLING.defaultBlockState(), 2);
            } else if (biome.is(Biomes.PALE_GARDEN) && rand < 0.15f) {
                level.setBlock(plantPos, Blocks.CLOSED_EYEBLOSSOM.defaultBlockState(), 2);
            } else if (biome.is(Biomes.CHERRY_GROVE) && rand < 0.2f) {
                tryPlaceOrIncrementSegmentableBlock(level, plantPos, Blocks.PINK_PETALS.defaultBlockState());
            } else if (biome.is(Tags.Biomes.IS_TAIGA) && rand < 0.04f) {
                level.setBlock(plantPos, Blocks.SWEET_BERRY_BUSH.defaultBlockState(), 2);
            }
        }
    }

    public static void trySpreadPaleMoss(ServerLevel level, BlockPos pos) {
        if (!ModConfig.World.Vegetation.PALE_MOSS.getAsBoolean() || !shouldGrowThisTick(level, pos, 0.03)) return;

        RandomSource random = level.getRandom();
        BlockPos targetPos = getRandomSpreadPosition(pos, random);
        BlockState targetState = level.getBlockState(targetPos);
        if ((!targetState.is(BlockTags.DIRT) && !targetState.is(BlockTags.GRASS_BLOCKS))
                || level.getBlockState(targetPos.above()).is(BlockTags.BLOCKS_MOTION)
                || !level.getBiome(targetPos).is(Biomes.PALE_GARDEN)
                || generatePositionNoise(targetPos.getX(), targetPos.getZ()) < BUSH_THRESHOLD) return;

        level.setBlockAndUpdate(targetPos, Blocks.PALE_MOSS_BLOCK.defaultBlockState());
        if (level.isEmptyBlock(targetPos.above()) && random.nextFloat() < 0.25f) {
            MossyCarpetBlock.placeAt(level, targetPos.above(), random, 3);
        }
    }

    public static void tryOvergrowStone(ServerLevel level, BlockPos pos, BlockState state) {
        if (!ModConfig.World.Vegetation.OVERGROWN_STONE.getAsBoolean() || !shouldGrowThisTick(level, pos, 0.005))
            return;

        Direction side = Direction.getRandom(level.getRandom());
        BlockPos sidePos = pos.relative(side);
        if (level.getBrightness(LightLayer.SKY, sidePos) < 5 || getDownfallAt(level, pos) < 0.85f) return;

        if (MOSSY_BLOCK_MAP.containsKey(state.getBlock())) {
            mossify(level, pos, state.getBlock(), state);
        } else if (side.getAxis().isHorizontal()
                && level.isEmptyBlock(sidePos)
                && shouldGrowVines(level, pos)
                && VineBlock.isAcceptableNeighbour(level, pos, side.getOpposite())) {
            level.setBlockAndUpdate(sidePos, Blocks.VINE.defaultBlockState()
                    .setValue(VineBlock.PROPERTY_BY_DIRECTION.get(side.getOpposite()), true));
        }
    }

    public static void tryGrowNylium(ServerLevel level, BlockPos pos, BlockState state) {
        if (!ModConfig.World.Vegetation.NYLIUM.getAsBoolean() || !shouldGrowThisTick(level, pos, 0.03)) return;

        boolean isCrimson = state.is(Blocks.CRIMSON_NYLIUM);
        RandomSource random = level.getRandom();
        BlockPos targetPos = getRandomSpreadPosition(pos, random);
        if (!level.getBiome(targetPos).is(isCrimson ? Biomes.CRIMSON_FOREST : Biomes.WARPED_FOREST)) return;

        BlockState aboveTarget = level.getBlockState(targetPos.above());
        if (level.getBlockState(targetPos).is(Blocks.NETHERRACK) && !aboveTarget.is(BlockTags.BLOCKS_MOTION)
                && aboveTarget.getFluidState().isEmpty()) {
            level.setBlockAndUpdate(targetPos, state);
            return;
        }

        BlockPos plantPos = pos.above();
        if (!level.isEmptyBlock(plantPos)) return;

        if (random.nextFloat() < 0.05f) {
            if (!isCrimson) {
                tryPlaceNetherVine(level, plantPos, Blocks.TWISTING_VINES, Blocks.TWISTING_VINES_PLANT);
                return;
            }
            BlockPos ceilingPos = plantPos;
            while (ceilingPos.getY() < pos.getY() + 32 && level.isEmptyBlock(ceilingPos)) {
                ceilingPos = ceilingPos.above();
            }
            BlockState ceiling = level.getBlockState(ceilingPos);
            if (ceilingPos.getY() >= pos.getY() + 5 && (ceiling.is(Blocks.NETHERRACK)
                    || ceiling.is(Blocks.NETHER_WART_BLOCK))) {
                tryPlaceNetherVine(level, ceilingPos.below(), Blocks.WEEPING_VINES, Blocks.WEEPING_VINES_PLANT);
            }
            return;
        }

        if (isCrowdedByPlants(level, plantPos)) return;
        float rand = random.nextFloat();
        Block plant;
        if (rand < 0.1f) {
            plant = isCrimson ? Blocks.CRIMSON_FUNGUS : Blocks.WARPED_FUNGUS;
        } else if (rand < 0.5f && !isCrimson) {
            plant = Blocks.NETHER_SPROUTS;
        } else {
            plant = isCrimson ? Blocks.CRIMSON_ROOTS : Blocks.WARPED_ROOTS;
        }
        level.setBlockAndUpdate(plantPos, plant.defaultBlockState());
    }

    private static void tryPlaceNetherVine(ServerLevel level, BlockPos pos, Block vine, Block vineBody) {
        if (BlockPos.betweenClosedStream(pos.offset(-3, -1, -3), pos.offset(3, 1, 3))
                .map(level::getBlockState).anyMatch(s -> s.is(vine) || s.is(vineBody))) return;
        level.setBlockAndUpdate(pos, ((GrowingPlantHeadBlock) vine).getStateForPlacement(level.getRandom()));
    }

    private static BlockPos getRandomSpreadPosition(BlockPos pos, RandomSource random) {
        return pos.offset(random.nextIntBetweenInclusive(-1, 1), random.nextIntBetweenInclusive(-1, 1), random.nextIntBetweenInclusive(-1, 1));
    }

    private static void placeFlowerFromBiomeFeature(ServerLevel level, BlockPos pos, RandomSource random) {
        List<Feature> flowerFeatures = level.getBiome(pos).value()
                .getGenerationSettings()
                .getBoneMealFeatures();

        if (flowerFeatures.isEmpty()
                || !flowerFeatures.get(random.nextInt(flowerFeatures.size()))
                .place(level, level.getChunkSource().getGenerator(), random, pos)) {
            level.setBlock(pos, Blocks.SHORT_GRASS.defaultBlockState(), 2);
        }
    }

    private static float generatePositionNoise(int x, int z) {
        return (float) (0.5 + 0.65 * PATCH_NOISE.get(x / 20.0, z / 20.0));
    }

    private static boolean isValidPlantingSpot(BlockState state) {
        return state.canBeReplaced() && state.getFluidState().isEmpty();
    }

    private static void tryPlaceOrIncrementSegmentableBlock(ServerLevel level, BlockPos pos, BlockState stateToPlace) {
        if (!(stateToPlace.getBlock() instanceof SegmentableBlock block)) {
            return;
        }
        IntegerProperty segmentProperty = block.getSegmentAmountProperty();
        BlockState currentBlockState = level.getBlockState(pos);
        if (currentBlockState.getBlock() == stateToPlace.getBlock()) {
            int currentSegments = currentBlockState.getValue(segmentProperty);
            if (currentSegments < 4) {
                level.setBlockAndUpdate(pos, currentBlockState.setValue(segmentProperty, currentSegments + 1));
            }
        } else if (stateToPlace.canSurvive(level, pos)) {
            if (stateToPlace.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
                stateToPlace = stateToPlace.setValue(BlockStateProperties.HORIZONTAL_FACING, getRandomHorizontalDirection(level.getRandom()));
            }
            level.setBlockAndUpdate(pos, stateToPlace.setValue(segmentProperty, level.getRandom().nextIntBetweenInclusive(1, 4)));
        }
    }

    public static void tryGrowNetherShelfFungus(ServerLevel level, BlockPos pos, boolean isCrimson) {
        if (!ModConfig.World.Vegetation.SHELF_FUNGI.getAsBoolean() || !shouldGrowThisTick(level, pos, 0.005)) return;

        ResourceKey<Biome> biome = isCrimson ? Biomes.CRIMSON_FOREST : Biomes.WARPED_FOREST;
        if (!level.getBiome(pos).is(biome)) {
            return;
        }
        BlockState topState = level.getBlockState(pos.above());
        BlockState bottomState = level.getBlockState(pos.below());
        BlockState state = level.getBlockState(pos);
        if (!state.equals(topState) || !state.equals(bottomState)) {
            return;
        }

        List<Direction> horizontalDirections = new ArrayList<>(List.of(
                Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST));
        Collections.shuffle(horizontalDirections);

        if (!isCrimson && level.getRandom().nextFloat() < 1 / 14f) {
            isCrimson = true;
        } else if (isCrimson && level.getRandom().nextFloat() < 1 / 12f) {
            isCrimson = false;
        }

        NetherShelfFungusBlock fungus = (NetherShelfFungusBlock) (isCrimson ? ModBlocks.CRIMSON_SHELF_FUNGUS.get() :
                ModBlocks.WARPED_SHELF_FUNGUS.get());

        for (Direction direction : horizontalDirections) {
            BlockPos potentialPos = pos.relative(direction);
            if (level.isEmptyBlock(potentialPos)) {
                fungus.placeRandom(level, potentialPos, direction);
                break;
            }
        }
    }

    public static boolean shouldGrowVines(Level level, BlockPos pos) {
        float downfall = getDownfallAt(level, pos);
        float temperature = getTemperatureAt(level, pos);
        return downfall >= 0.85f && temperature >= 0.8f && temperature <= 1.7f;
    }

    public static void mossify(ServerLevel level, BlockPos pos, Block block, BlockState state) {
        switch (block) {
            case StairBlock stairBlock -> level.setBlock(pos, MOSSY_BLOCK_MAP.get(block).defaultBlockState()
                    .setValue(BlockStateProperties.HORIZONTAL_FACING, state.getValue(BlockStateProperties.HORIZONTAL_FACING))
                    .setValue(BlockStateProperties.HALF, state.getValue(BlockStateProperties.HALF))
                    .setValue(BlockStateProperties.WATERLOGGED, state.getValue(BlockStateProperties.WATERLOGGED))
                    .setValue(BlockStateProperties.STAIRS_SHAPE, state.getValue(BlockStateProperties.STAIRS_SHAPE)), 3);
            case SlabBlock slabBlock -> level.setBlock(pos, MOSSY_BLOCK_MAP.get(block).defaultBlockState()
                    .setValue(BlockStateProperties.SLAB_TYPE, state.getValue(BlockStateProperties.SLAB_TYPE))
                    .setValue(BlockStateProperties.WATERLOGGED, state.getValue(BlockStateProperties.WATERLOGGED)), 3);
            case WallBlock wallBlock -> level.setBlock(pos, MOSSY_BLOCK_MAP.get(block).defaultBlockState()
                    .setValue(BlockStateProperties.EAST_WALL, state.getValue(BlockStateProperties.EAST_WALL))
                    .setValue(BlockStateProperties.NORTH_WALL, state.getValue(BlockStateProperties.NORTH_WALL))
                    .setValue(BlockStateProperties.SOUTH_WALL, state.getValue(BlockStateProperties.SOUTH_WALL))
                    .setValue(BlockStateProperties.WEST_WALL, state.getValue(BlockStateProperties.WEST_WALL))
                    .setValue(BlockStateProperties.UP, state.getValue(BlockStateProperties.UP))
                    .setValue(BlockStateProperties.WATERLOGGED, state.getValue(BlockStateProperties.WATERLOGGED)), 3);
            default -> level.setBlockAndUpdate(pos, MOSSY_BLOCK_MAP.get(block).defaultBlockState());
        }
    }

    @FunctionalInterface
    private interface PlacementValidator {
        boolean isValidPlacement(BlockPos groundPos, BlockPos abovePos);
    }

}