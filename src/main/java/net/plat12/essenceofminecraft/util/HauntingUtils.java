package net.plat12.essenceofminecraft.util;

import com.mojang.authlib.GameProfile;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.plat12.essenceofminecraft.data.attachment.ModDataAttachments;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static net.plat12.essenceofminecraft.event.ModEvents.scheduleAction;
import static net.plat12.essenceofminecraft.util.DynamicVegetationUtils.MOSSY_BLOCK_MAP;
import static net.plat12.essenceofminecraft.util.DynamicVegetationUtils.mossify;
import static net.plat12.essenceofminecraft.util.ModUtils.FAKE_PLAYER_UUID;
import static net.plat12.essenceofminecraft.util.ModUtils.streamBlocks;

public class HauntingUtils {

    private static List<BlockPos> findShuffledPositions(Level level, BlockPos center, int radius, Predicate<BlockState> predicate) {
        List<BlockPos> positions = new ArrayList<>(streamBlocks(level, center, radius, predicate).toList());
        Collections.shuffle(positions);
        return positions;
    }

    private static Stream<BlockPos> streamShuffledCube(BlockPos center, int radius, RandomSource random) {
        int diameter = 2 * radius + 1;
        int volume = diameter * diameter * diameter;
        Int2IntOpenHashMap swappedIndices = new Int2IntOpenHashMap();
        return IntStream.range(0, volume).mapToObj(i -> {
            int pickedSlot = i + random.nextInt(volume - i);
            int index = swappedIndices.getOrDefault(pickedSlot, pickedSlot);
            swappedIndices.put(pickedSlot, swappedIndices.getOrDefault(i, i));
            return center.offset(
                    index % diameter - radius,
                    index / diameter % diameter - radius,
                    index / (diameter * diameter) - radius);
        });
    }

    private static BlockPos findRandomSolidPosition(ServerLevel level, BlockPos center, int radius, RandomSource random) {
        return streamShuffledCube(center, radius, random)
                .filter(p -> level.getBlockState(p).isSolid())
                .findFirst()
                .orElse(center);
    }

    private static boolean canBeDislodged(ServerLevel level, BlockPos pos, BlockState state) {
        return !state.getCollisionShape(level, pos).isEmpty()
                && PistonBaseBlock.isPushable(state, level, pos, Direction.UP, false, Direction.UP);
    }

    public static void poltergeist(ServerLevel level, BlockPos pos, int radius, int count, RandomSource random) {
        int hurlCount = random.nextIntBetweenInclusive(3, 6);
        int floatingTicks = 40 + hurlCount * 15;

        List<Entity> nearbyEntities = level.getEntities((Entity) null, new AABB(pos).inflate(radius),
                e -> (e instanceof ItemEntity || e instanceof LivingEntity living && living.isAffectedByPotions())
                        && !(e instanceof Player player && player.getAbilities().invulnerable)
                        && !e.isNoGravity() && !e.isPassenger());
        Collections.shuffle(nearbyEntities);
        List<Entity> floatingEntities = new ArrayList<>(
                nearbyEntities.subList(0, Math.min(nearbyEntities.size(), count / 2)));
        for (Entity entity : floatingEntities) {
            if (entity instanceof LivingEntity living) {
                living.addEffect(new MobEffectInstance(MobEffects.LEVITATION, floatingTicks, 0, false, false));
            } else {
                entity.addDeltaMovement(new Vec3(0, 0.4, 0));
                entity.syncVelocity = true;
            }
        }

        streamShuffledCube(pos, radius, random).takeWhile(p -> floatingEntities.size() < count).forEach(blockPos -> {
            BlockState state = level.getBlockState(blockPos);
            if (!canBeDislodged(level, blockPos, state)) return;
            Direction exposedFace = level.isEmptyBlock(blockPos.above()) ? Direction.UP
                    : Direction.allShuffled(random).stream()
                    .filter(d -> level.isEmptyBlock(blockPos.relative(d)))
                    .findFirst()
                    .orElse(null);
            if (exposedFace == null) return;
            FallingBlockEntity fallingBlock = FallingBlockEntity.fall(level, blockPos, state);
            fallingBlock.setNoGravity(true);
            fallingBlock.setData(ModDataAttachments.EVENT_TIMESTAMP, level.getGameTime() + floatingTicks);
            fallingBlock.setDeltaMovement(exposedFace.getUnitVec3().scale(0.1));
            floatingEntities.add(fallingBlock);
        });

        for (int i = 0; i < hurlCount; i++) {
            scheduleAction(level, 40 + i * 15, () -> {
                for (Entity entity : floatingEntities) {
                    if (!entity.isAlive() || entity.level() != level) continue;
                    double angle = random.nextDouble() * Math.TAU;
                    entity.addDeltaMovement(new Vec3(Math.cos(angle) * 0.4, 0, Math.sin(angle) * 0.4));
                    entity.syncVelocity = true;
                }
            });
        }
    }


    public static void knockOnWindow(ServerLevel level, BlockPos pos, int radius, int count, RandomSource random) {
        BlockPos windowPos = findShuffledPositions(level, pos, radius, s -> s.getBlock() instanceof StainedGlassBlock
                || s.getBlock() instanceof StainedGlassPaneBlock
                || s.is(Blocks.GLASS) || s.is(Blocks.GLASS_PANE) || s.is(Blocks.TINTED_GLASS)).stream()
                .filter(p -> hasAirOnOppositeSides(level, p))
                .findFirst()
                .orElse(null);
        if (windowPos != null) {
            for (int i = 0; i < count; i++) {
                scheduleAction(level, i * 25, () -> {
                    SoundHelper.sound(ModSounds.WINDOW_TAP).at(windowPos).withSource(SoundSource.HOSTILE)
                            .withVolume(0.6f).withPitch(1.0f, 1.4f).play(level, random);
                });
            }
        } else {
            playCaveNoise(level, pos, radius, random);
        }

    }

    private static boolean hasAirOnOppositeSides(ServerLevel level, BlockPos pos) {
        for (Direction direction : List.of(Direction.UP, Direction.NORTH, Direction.EAST)) {
            if (level.getBlockState(pos.relative(direction)).isAir()
                    && level.getBlockState(pos.relative(direction.getOpposite())).isAir()) {
                return true;
            }
        }
        return false;
    }

    public static void knockOnDoor(ServerLevel level, BlockPos pos, int radius, int count, boolean isAngry, RandomSource random) {
        if (count > 6) {
            count = 6;
        }
        SoundEvent knockSound = isAngry ? ModSounds.DOOR_KNOCK_ANGRY.get() : ModSounds.DOOR_KNOCK.get();
        BlockPos doorPos = findShuffledPositions(level, pos, radius, s -> s.getBlock() instanceof DoorBlock
                && s.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER
                && !s.getValue(BlockStateProperties.OPEN)).stream()
                .findFirst()
                .orElse(null);
        if (doorPos != null) {
            for (int i = 0; i < count; i++) {
                scheduleAction(level, i * 25, () -> {
                    SoundHelper.sound(knockSound).at(doorPos).withSource(SoundSource.HOSTILE).withVolume(0.6f)
                            .withPitch(1.0f, 1.4f).play(level, random);
                });

            }

        } else {
            playCaveNoise(level, pos, radius, random);
        }
    }

    public static void playBuildingSounds(ServerLevel level, BlockPos pos, int radius, int count, RandomSource random) {
        int height = Math.max(2, (int) Math.cbrt(count));
        int length = Math.max(2, (int) Math.sqrt((double) count / height));
        int width = Math.max(2, count / (height * length));

        BlockPos startPos = findRandomSolidPosition(level, pos, radius, random);

        List<BlockPos> buildPositions = new ArrayList<>(count);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < length; x++) {
                for (int z = 0; z < width; z++) {
                    if (buildPositions.size() >= count) break;
                    BlockPos buildPos = startPos.offset(x, y, z);
                    if (level.getBlockState(buildPos).isSolid()) {
                        buildPositions.add(buildPos);
                    }
                }
            }
        }

        int delay = 0;
        for (BlockPos blockPos : buildPositions) {
            BlockState blockState = level.getBlockState(blockPos);
            int currentDelay = delay;
            scheduleAction(level, currentDelay, () -> {
                BlockSoundSet soundSet = blockState.getSounds(level, blockPos, null);
                SoundHelper.sound(soundSet.placeSound()).at(blockPos)
                        .withPitch(soundSet.pitch() - 0.4f, soundSet.pitch()).play(level, random);
            });
            delay += 7;
        }
    }

    public static void dislodgeBlocks(ServerLevel level, BlockPos pos, int radius, int count) {
        streamShuffledCube(pos, radius, level.getRandom())
                .filter(p -> level.getBlockState(p.below()).canBeReplaced()
                        && canBeDislodged(level, p, level.getBlockState(p)))
                .limit(count)
                .forEach(p -> FallingBlockEntity.fall(level, p, level.getBlockState(p)));
    }

    public static void playStepSounds(ServerLevel level, BlockPos pos, int radius, int count, boolean isSprinting, RandomSource random) {
        int delay = isSprinting ? 5 : 8;
        if (count == 10 && !isSprinting) {
            count += 25;
        }
        BlockPos startPos = findRandomSolidPosition(level, pos, radius, random);
        double angle = level.getRandom().nextDouble() * Math.TAU;
        double xOffset = Math.cos(angle);
        double zOffset = Math.sin(angle);
        for (int i = 0; i < count; i++) {
            final BlockPos soundPos = startPos.offset(
                    ModUtils.intRound(i * xOffset),
                    0,
                    ModUtils.intRound(i * zOffset)
            );
            if (!level.hasChunkAt(soundPos)) break;
            final BlockState blockState = level.getBlockState(soundPos);

            scheduleAction(level, delay * i, () -> {
                BlockSoundSet soundSet = blockState.getSounds(level, soundPos, null);
                SoundHelper.sound(soundSet.stepSound()).at(soundPos).withVolume(soundSet.volume() * 0.15f)
                        .withPitch(soundSet.pitch(), soundSet.pitch() + 0.4f).play(level, random);
            });
        }
    }

    public static void playMiningSounds(ServerLevel level, BlockPos pos, int radius, int count, RandomSource random) {
        BlockPos startPos = findRandomSolidPosition(level, pos, radius, random);

        Direction direction = Direction.values()[random.nextIntBetweenInclusive(2, 5)];
        int hitCount = random.nextIntBetweenInclusive(3, 6);
        int hitDelay = 4;
        int singleBlockDuration = hitCount * hitDelay + hitDelay;
        int blockSequenceGap = 6;
        int fullSequenceDuration = (singleBlockDuration + blockSequenceGap) * 2;

        List<BlockPos> tunnelPositions = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            final BlockPos currentPos = startPos.relative(direction, i);
            if (!level.hasChunkAt(currentPos)) break;
            final BlockPos belowPos = currentPos.below();
            int blockPairDelay = i * fullSequenceDuration;
            tunnelPositions.add(belowPos.below());
            playBlockBreakingSounds(level, currentPos, hitCount, blockPairDelay, hitDelay, random);
            playBlockBreakingSounds(level, belowPos, hitCount,
                    blockPairDelay + singleBlockDuration + blockSequenceGap, hitDelay, random);
        }
        int footstepStartDelay = 25;
        int totalDiggingDuration =
                (count - 1) * fullSequenceDuration + 2 * singleBlockDuration + blockSequenceGap + footstepStartDelay;
        int stepDelay = 5;
        for (int i = tunnelPositions.size() - 1; i >= 0; i--) {
            final BlockPos stepPos = tunnelPositions.get(i);
            final BlockState blockState = level.getBlockState(stepPos);
            scheduleAction(level, totalDiggingDuration + ((tunnelPositions.size() - 1 - i) * stepDelay), () -> {
                BlockSoundSet soundSet = blockState.getSounds(level, stepPos, null);
                SoundHelper.sound(soundSet.stepSound()).at(stepPos).withVolume(soundSet.volume() * 0.15f)
                        .withPitch(soundSet.pitch(), soundSet.pitch() + 0.4f).play(level, random);
            });
        }
    }

    private static void playBlockBreakingSounds(ServerLevel level, BlockPos pos, int hitCount, int baseDelay, int hitDelay, RandomSource random) {
        final BlockState state = level.getBlockState(pos);
        BlockSoundSet soundSet = state.getSounds(level, pos, null);
        for (int hit = 0; hit < hitCount; hit++) {
            scheduleAction(level, baseDelay + (hit * hitDelay), () -> {
                SoundHelper.sound(soundSet.hitSound()).at(pos).withVolume(soundSet.volume() * 0.25f)
                        .withPitch(soundSet.pitch() - 0.4f, soundSet.pitch()).play(level, random);
            });
        }

        scheduleAction(level, baseDelay + (hitCount * hitDelay), () -> {
            SoundHelper.sound(soundSet.breakSound()).at(pos).withVolume(soundSet.volume() * 0.25f)
                    .withPitch(soundSet.pitch() - 0.4f, soundSet.pitch()).play(level, random);
        });
    }


    public static void mossifyBlocks(ServerLevel level, BlockPos pos, int radius, int count) {
        findShuffledPositions(level, pos, radius, s -> MOSSY_BLOCK_MAP.containsKey(s.getBlock())).stream()
                .limit(count)
                .forEach(p -> {
                    BlockState state = level.getBlockState(p);
                    mossify(level, p, state.getBlock(), state);
                });
    }


    public static void toggleToggleables(ServerLevel level, BlockPos pos, int radius, int count) {
        FakePlayer interactor = FakePlayerFactory.get(level, new GameProfile(FAKE_PLAYER_UUID, "HerobrineHaunter"));
        List<BlockPos> possiblePositions = findShuffledPositions(level, pos, radius, s ->
                s.getBlock() instanceof DoorBlock
                        && s.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER
                        || s.getBlock() instanceof TrapDoorBlock || s.getBlock() instanceof FenceGateBlock
                        || s.getBlock() instanceof LeverBlock || s.getBlock() instanceof ButtonBlock);
        int processCount = count;
        for (BlockPos possiblePosition : possiblePositions) {
            if (level.getBlockState(possiblePosition).useWithoutItem(level, interactor, new BlockHitResult(
                    Vec3.atCenterOf(possiblePosition), Direction.NORTH, possiblePosition, true)).consumesAction()) {
                processCount--;
            }
            if (processCount == 0) {
                break;
            }
        }
    }

    public static void convertOrToggleCandles(ServerLevel level, BlockPos pos, int radius, int count, boolean convert) {
        Block redCandle = Blocks.DYED_CANDLE.pick(DyeColor.RED);
        findShuffledPositions(level, pos, radius, s -> s.is(BlockTags.CANDLES)).stream().limit(count).forEach(p -> {
            BlockState state = level.getBlockState(p);
            if (convert && !state.is(redCandle)) {
                level.setBlock(p, redCandle.defaultBlockState()
                        .setValue(BlockStateProperties.LIT, true)
                        .setValue(BlockStateProperties.CANDLES, state.getValue(BlockStateProperties.CANDLES))
                        .setValue(BlockStateProperties.WATERLOGGED, state.getValue(BlockStateProperties.WATERLOGGED)), 3);
            } else {
                level.setBlockAndUpdate(p, state.cycle(BlockStateProperties.LIT));
            }
        });
    }

    public static boolean shouldHaunt(ServerLevel level, BlockPos pos) {
        return findShuffledPositions(level, pos, 5, s -> s.is(Blocks.SOUL_SAND) || s.is(Blocks.SOUL_SOIL)).size() < 6;
    }

    public static void removeLeaves(Level level, BlockPos pos, int radius, int count) {
        findShuffledPositions(level, pos, radius, s -> s.is(BlockTags.LEAVES)).stream()
                .limit(count)
                .forEach(p -> level.removeBlock(p, false));
    }

    public static void convertTorches(Level level, BlockPos pos, int radius, int count) {
        List<BlockPos> possiblePositions = findShuffledPositions(level, pos, radius, s -> s.is(Blocks.TORCH)
                || s.is(Blocks.SOUL_TORCH) || s.is(Blocks.WALL_TORCH) || s.is(Blocks.SOUL_WALL_TORCH));
        int processCount = Math.min(count, possiblePositions.size());
        for (BlockPos possiblePosition : possiblePositions) {
            BlockState currentState = level.getBlockState(possiblePosition);
            Block currentBlock = currentState.getBlock();
            boolean isFloorTorch = currentBlock == Blocks.TORCH || currentBlock == Blocks.SOUL_TORCH;
            boolean isWallTorch = currentBlock == Blocks.WALL_TORCH || currentBlock == Blocks.SOUL_WALL_TORCH;
            if (isFloorTorch || isWallTorch) {
                if (isWallTorch) {
                    level.setBlock(possiblePosition, Blocks.REDSTONE_WALL_TORCH.defaultBlockState()
                            .setValue(BlockStateProperties.HORIZONTAL_FACING, currentState.getValue(BlockStateProperties.HORIZONTAL_FACING)), 3);
                } else {
                    level.setBlockAndUpdate(possiblePosition, Blocks.REDSTONE_TORCH.defaultBlockState());
                }
                processCount--;
            }
            if (processCount == 0) {
                break;
            }
        }

    }

    public static void playCaveNoise(Level level, BlockPos pos, int radius, RandomSource random) {
        BlockPos soundPos = pos.offset(
                random.nextIntBetweenInclusive(-radius, radius),
                random.nextIntBetweenInclusive(-radius, radius),
                random.nextIntBetweenInclusive(-radius, radius));
        SoundHelper.sound(SoundEvents.AMBIENT_CAVE).at(soundPos).withSource(SoundSource.AMBIENT)
                .withPitch(0.8f, 1.2f).play(level, random);
    }


}
