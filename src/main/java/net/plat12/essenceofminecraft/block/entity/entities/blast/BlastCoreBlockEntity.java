package net.plat12.essenceofminecraft.block.entity.entities.blast;

import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.longs.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HeavyCoreBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.block.entity.entityblocks.BlastCoreBlock;
import net.plat12.essenceofminecraft.block.entity.entityblocks.BlastCrucibleBlock;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.data.gen.tag.ModTags;
import net.plat12.essenceofminecraft.gui.menu.BlastCoreMenu;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.ModUtils;
import net.plat12.essenceofminecraft.util.container.ItemStackContainer;
import net.plat12.essenceofminecraft.util.container.RestrictedItemHandler;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import static net.plat12.essenceofminecraft.block.entity.ModBlockEntities.BLAST_CORE;
import static net.plat12.essenceofminecraft.util.ModUtils.*;

public class BlastCoreBlockEntity extends BlastFurnaceComponentBlockEntity {
    public static final int PARTIAL_VALIDATION_INTERVAL_TICKS = 5;
    public static final int FULL_VALIDATION_INTERVAL_TICKS = 200;
    public static final int DAMAGE_INTERVAL_TICKS_BASE = 15;
    public static final double MAX_ALLOWED_PARTIAL_WALL_BLOCK_PERCENTAGE = 0.25;
    public static final int BOOTUP_SFX_COUNT = 15;
    public static final float BOOTUP_SFX_MIN_PITCH = 0.3f;
    public static final float BOOTUP_SFX_MAX_PITCH = 1.8f;
    public static final int BOOTUP_SPARKS_MIN = 1;
    public static final int BOOTUP_SPARKS_MAX = 8;
    public static final Set<Block> FULLY_ALLOWED_WALL_BLOCKS = Set.of(
            ModBlocks.BLAST_BRICKS.get(),
            ModBlocks.NETHER_BLAST_BRICKS.get(),
            ModBlocks.OBSIDIAN_BLAST_BRICKS.get());
    public static final int SUPERHEAT_UNIT = 3 * 180 * 20;
    private static final int[][] DIRECTION_OFFSETS = {
            {1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}
    };
    private static final Codec<List<BlockPos>> POSITIONS_CODEC = Codec.list(BlockPos.CODEC);
    private static final Codec<Long> PACKED_POSITION_CODEC = BlockPos.CODEC.xmap(BlockPos::asLong, BlockPos::of);
    private static final Codec<List<Long>> PACKED_POSITIONS_CODEC = PACKED_POSITION_CODEC.listOf();
    private static final Codec<Map<Long, BlockState>> WALL_CODEC = mapCodec(PACKED_POSITION_CODEC, BlockState.CODEC);

    private final ItemStackContainer fuelStorage = new ItemStackContainer(9) {
        @Override
        protected void onContentsChanged(int index, ItemStack previousContents) {
            super.onContentsChanged(index, previousContents);
            setChangedNoBlockUpdate();
        }
    };
    private final ResourceHandler<ItemResource> itemHandler = new RestrictedItemHandler(fuelStorage,
            r -> isAcceptableFuel(r.toStack()),
            r -> getFuelTicks(r.toStack()) <= 0 && getSuperheatTicks(r.toStack()) <= 0);
    private final Set<BlastCrucibleBlockEntity> crucibles = new HashSet<>();
    private final LongOpenHashSet chamberPositions = new LongOpenHashSet();
    private final LongArrayList chamberPositionList = new LongArrayList();
    private final Long2ObjectOpenHashMap<BlockState> wallBlocks = new Long2ObjectOpenHashMap<>();
    private final BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
    private final LongArrayFIFOQueue bfsQueue = new LongArrayFIFOQueue(256);
    private final LongOpenHashSet visitedSet = new LongOpenHashSet(512);
    private final StoredTicks storedFuelTicks = new StoredTicks();
    private final StoredTicks accumulatedSmeltingTicks = new StoredTicks();
    private int loadRadius = 0;
    private BlastingState state = BlastingState.IDLE;
    private boolean needsChamberScan = false;
    private ChamberError errorState = ChamberError.GENERIC_INVALID;
    private long blastStartTime = -1L;
    private int lastSfxPlayed = 0;
    private long superheatedTicks = 0;
    private int fuelBarMaximum = 0;
    private int superheatBarMaximum = 0;
    private boolean oldSuperheated = false;

    private AABB boundingBox;
    private double smeltingSpeed = 1.0D;
    private double fuelEfficiency = 1.0D;
    private BlockPos topmostWallPos;
    private double netherBricksPercentage = 0.0D;
    private double obsidianBricksPercentage = 0.0D;

    public BlastCoreBlockEntity(BlockPos pos, BlockState state) {
        super(BLAST_CORE.get(), pos, state);
    }

    public static BlockEntityTicker<BlastCoreBlockEntity> getTicker() {
        return BlastCoreBlockEntity::tick;
    }

    private static void tick(Level level, BlockPos pos, BlockState state, BlastCoreBlockEntity be) {
        long gameTime = level.getGameTime();
        boolean shouldValidate = gameTime % PARTIAL_VALIDATION_INTERVAL_TICKS == 0;
        boolean menuOpen = be.menuOpen;
        if (be.needsChamberScan) {
            be.needsChamberScan = false;
            be.refreshErrorState();
        }
        if (level.isClientSide() && gameTime % 5 == 0
                && state.getValue(BlastCoreBlock.STATE) == BlastCoreBlock.BlastCoreState.COOLING) {
            BlastCoreBlock.emitSmokeFromTop(be.random.nextIntBetweenInclusive(1, 3), level, pos, be.random, 0.02);
        }
        be.tickSuperheated();
        if (be.state != BlastingState.BLASTING) {
            be.storedFuelTicks.addClamped(-1);
            be.addSuperheatedTicks(-1);
            be.crucibles.forEach(BlastCrucibleBlockEntity::cool);
        } else {
            be.heatCrucibles();
        }

        if (menuOpen && shouldValidate) {
            be.refreshErrorState();
        }

        if (gameTime % FULL_VALIDATION_INTERVAL_TICKS == 0) {
            if (!menuOpen) {
                be.refreshErrorState();
            }
            if (be.state != BlastingState.IDLE) {
                be.loadChunks(be.loadRadius);
            }
        }

        if (!level.isClientSide()) {
            if (!be.errorState.isValid()) {
                be.abort();
            }
            if (be.state != BlastingState.IDLE || !be.shouldCoolDown()) {
                be.setChangedNoBlockUpdate();
            }
        }

        if (!be.errorState.isValid()) return;

        if (be.state == BlastingState.BOOTUP) {
            tickBootup(level, be, gameTime, shouldValidate);
        } else if (be.state == BlastingState.BLASTING) {
            tickBlasting(level, gameTime, be, shouldValidate);
            if (!level.isClientSide() && gameTime % 20 == 0) {
                be.setChanged();
            }
        }
    }

    private static void tickBlasting(Level level, long gameTime, BlastCoreBlockEntity be, boolean shouldValidate) {
        if (level.isClientSide()) {
            be.tickSmelt();
        } else if (shouldValidate && !be.isChamberValid()) {
            be.endBlasting(true);
        } else if (!be.tickSmelt()) {
            be.endBlasting(false);
        }

        if (!level.isClientSide() && gameTime % DAMAGE_INTERVAL_TICKS_BASE == 0) {
            DamageSource source = level.damageSources().inFire();
            float damage = (float) ModConfig.Crafting.BlastFurnace.CHAMBER_DAMAGE.getAsDouble();
            level.getEntities((Entity) null, be.boundingBox, be::isWithinChamber)
                    .forEach(e -> {
                        e.hurt(source, damage);
                        e.igniteForSeconds(6.5f);
                    });
        }

        if (gameTime % 80 == 0) {
            be.playSound(ModSounds.BLAST_FURNACE_BLASTING);
            if (be.isSuperheated()) {
                be.playSound(ModSounds.BLAST_FURNACE_BLASTING_SUPERHEATED);
            }
        }

        if (gameTime % 3 == 0) {
            be.addBlastingParticles(gameTime % 30 == 0);
        }
    }

    private static int getStartupTicks() {
        return Math.max(1, secondsToTicks(ModConfig.Crafting.BlastFurnace.STARTUP_SECONDS.getAsDouble()));
    }

    private static void tickBootup(Level level, BlastCoreBlockEntity be, long gameTime, boolean shouldValidate) {
        if (!level.isClientSide()) {
            if (shouldValidate && !be.isChamberValid()) {
                be.abortBootup();
            } else if (gameTime >= be.blastStartTime) {
                if (be.isChamberValid()) {
                    be.startBlasting();
                } else {
                    be.abortBootup();
                }
            }
        }

        int startupTicks = getStartupTicks();
        double progress = Math.max(0, (double) (gameTime - (be.blastStartTime - startupTicks)) / startupTicks);
        if (be.shouldPlayBootupSfx(progress)) {
            be.addBootupSparks(progress);
            float pitch = (float) Mth.lerp(progress, BOOTUP_SFX_MIN_PITCH, BOOTUP_SFX_MAX_PITCH);
            be.playSound(ModSounds.BLAST_FURNACE_IGNITION, 1.0f, pitch);

        }
    }

    private void addSuperheatedTicks(long ticks) {
        superheatedTicks = Math.max(0, superheatedTicks + ticks);
    }

    @Override
    public void playSound(Supplier<SoundEvent> sound) {
        if (level.isClientSide()) return;
        SoundHelper.sound(sound).at(worldPosition).withRange(loadRadius + 16).play(level);
    }

    private void heatCrucibles() {
        crucibles.forEach(BlastCrucibleBlockEntity::heat);
    }

    private static int getStackCount(int chamberVolume) {
        if (chamberVolume <= 0) return 0;
        return Math.max(1, chamberVolume
                / ModConfig.Crafting.BlastFurnace.VOLUME_PER_EXTRA_CONCURRENT_STACK.getAsInt());
    }

    public void refreshErrorState() {
        boolean wasValid = errorState.isValid();
        ChamberError oldErrorState = errorState;
        LongOpenHashSet oldChamberPositions = new LongOpenHashSet(chamberPositions);
        Set<BlastCrucibleBlockEntity> oldCrucibles = new HashSet<>(crucibles);
        double oldNetherBricksPercentage = netherBricksPercentage;
        double oldObsidianBricksPercentage = obsidianBricksPercentage;
        errorState = updateAndValidateChamber();
        if (wasValid && !errorState.isValid()) {
            crucibles.forEach(BlastCrucibleBlockEntity::clearCore);
            crucibles.clear();
            loadRadius = 0;
        }
        if (level != null && !level.isClientSide() && (errorState != oldErrorState
                || !chamberPositions.equals(oldChamberPositions)
                || !crucibles.equals(oldCrucibles)
                || netherBricksPercentage != oldNetherBricksPercentage
                || obsidianBricksPercentage != oldObsidianBricksPercentage)) {
            setChanged();
        }
    }

    public ChamberError updateAndValidateChamber() {
        if (level == null) return ChamberError.GENERIC_INVALID;

        clearChamberPositions();
        wallBlocks.clear();
        crucibles.forEach(BlastCrucibleBlockEntity::clearCore);
        crucibles.clear();
        bfsQueue.clear();
        visitedSet.clear();
        fuelEfficiency = 1.0D;
        smeltingSpeed = 1.0D;
        boundingBox = null;
        loadRadius = 0;
        topmostWallPos = null;
        netherBricksPercentage = 0.0D;
        obsidianBricksPercentage = 0.0D;

        final long startPos = worldPosition.asLong();
        bfsQueue.enqueue(startPos);
        visitedSet.add(startPos);

        ChamberError earlyError = null;
        boolean hasInvalidWall = false;
        final long above = worldPosition.above().asLong();
        final BlockPos.MutableBlockPos current = new BlockPos.MutableBlockPos();
        final int maxChamberVolume = ModConfig.Crafting.BlastFurnace.MAX_CHAMBER_VOLUME.getAsInt();
        while (!bfsQueue.isEmpty() && chamberPositions.size() < maxChamberVolume) {
            long currentKey = bfsQueue.dequeueLong();
            current.set(currentKey);
            BlockState state = level.getBlockState(current);
            Block block = state.getBlock();
            addChamberPosition(currentKey);

            if (block instanceof BlastCrucibleBlock
                    && level.getBlockEntity(current) instanceof BlastCrucibleBlockEntity crucible) {
                addCrucible(crucible);
            }

            if (chamberPositions.size() >= maxChamberVolume) continue;

            int cx = current.getX();
            int cy = current.getY();
            int cz = current.getZ();

            for (int[] dir : DIRECTION_OFFSETS) {
                mutablePos.set(cx + dir[0], cy + dir[1], cz + dir[2]);
                long next = mutablePos.asLong();
                if (!visitedSet.add(next)) continue;

                BlockState nextState = level.getBlockState(mutablePos);
                Block nextBlock = nextState.getBlock();

                if (nextBlock instanceof BlastCoreBlock) {
                    earlyError = ChamberError.MORE_THAN_ONE_CORE;
                    break;
                }

                if (nextBlock instanceof BlastCrucibleBlock
                        || nextState.isAir()
                        || nextState.getCollisionShape(level, mutablePos).isEmpty()
                        || (nextBlock instanceof HeavyCoreBlock && next == above)) {
                    bfsQueue.enqueue(next);
                } else {
                    if (!hasInvalidWall && !isAllowedWallBlock(nextBlock)) {
                        hasInvalidWall = true;
                        if (!menuOpen) {
                            earlyError = ChamberError.WALL_INVALID;
                        }
                    }
                    wallBlocks.put(next, nextState);
                }
            }

            if (earlyError != null) break;
        }

        if (earlyError != null) {
            removeInvalidCrucibles();
            return earlyError;
        }

        if (chamberPositions.size() < ModConfig.Crafting.BlastFurnace.MIN_CHAMBER_VOLUME.getAsInt()) {
            removeInvalidCrucibles();
            return ChamberError.CHAMBER_TOO_SMALL;
        }

        for (int i = 0; i < chamberPositionList.size(); i++) {
            long chamberPos = chamberPositionList.getLong(i);
            int x = BlockPos.getX(chamberPos);
            int y = BlockPos.getY(chamberPos);
            int z = BlockPos.getZ(chamberPos);

            for (int[] dir : DIRECTION_OFFSETS) {
                mutablePos.set(x + dir[0], y + dir[1], z + dir[2]);
                long nextPos = mutablePos.asLong();
                if (chamberPositions.contains(nextPos)) continue;

                if (!wallBlocks.containsKey(nextPos)) {
                    removeInvalidCrucibles();
                    return ChamberError.CHAMBER_NOT_ENCLOSED;
                }
            }
        }

        if (hasInvalidWall) {
            removeInvalidCrucibles();
            return ChamberError.WALL_INVALID;
        }

        if (getPartialWallBlockRatio() > MAX_ALLOWED_PARTIAL_WALL_BLOCK_PERCENTAGE) {
            return ChamberError.TOO_MANY_PARTIAL_WALL_BLOCKS;
        }


        calculateWallPercentages();
        smeltingSpeed = 1.0D + netherBricksPercentage
                * ModConfig.Crafting.BlastFurnace.MAX_SMELTING_SPEED_INCREASE.getAsDouble();
        fuelEfficiency = 1.0D + obsidianBricksPercentage
                * ModConfig.Crafting.BlastFurnace.MAX_FUEL_EFFICIENCY_INCREASE.getAsDouble();
        boundingBox = calculateBoundingBox();
        topmostWallPos = calculateTopmostWallPos();
        loadRadius = calculateLoadRadius();
        removeInvalidCrucibles();

        return ChamberError.VALID;
    }

    private int calculateLoadRadius() {
        final int x = worldPosition.getX();
        final int z = worldPosition.getZ();
        return (int) Math.ceil(Math.sqrt(
                wallBlocks.keySet().longStream()
                        .mapToDouble(p -> {
                            int dx = BlockPos.getX(p) - x;
                            int dz = BlockPos.getZ(p) - z;
                            return dx * dx + dz * dz;
                        })
                        .max()
                        .orElse(0D)
        ));
    }

    private boolean isAllowedWallBlock(Block block) {
        return FULLY_ALLOWED_WALL_BLOCKS.contains(block) || block.builtInRegistryHolder()
                .is(ModTags.Blocks.PARTIALLY_ALLOWED_BLAST_FURNACE_WALL_BLOCKS);
    }

    private void calculateWallPercentages() {
        if (wallBlocks.isEmpty()) {
            netherBricksPercentage = 0.0D;
            obsidianBricksPercentage = 0.0D;
            return;
        }

        int totalWalls = wallBlocks.size();
        long netherCount = wallBlocks.values().stream()
                .filter(s -> s.is(ModBlocks.NETHER_BLAST_BRICKS.get()))
                .count();
        long obsidianCount = wallBlocks.values().stream()
                .filter(s -> s.is(ModBlocks.OBSIDIAN_BLAST_BRICKS.get()))
                .count();

        netherBricksPercentage = (double) netherCount / totalWalls;
        obsidianBricksPercentage = (double) obsidianCount / totalWalls;
    }


    private double getPartialWallBlockRatio() {
        return (double) wallBlocks.values().stream()
                .filter(s -> s.is(ModTags.Blocks.PARTIALLY_ALLOWED_BLAST_FURNACE_WALL_BLOCKS))
                .count() / wallBlocks.size();
    }

    public boolean isChamberValid() {
        if (level == null
                || chamberPositions.size() < ModConfig.Crafting.BlastFurnace.MIN_CHAMBER_VOLUME.getAsInt()
                || chamberPositions.size() > ModConfig.Crafting.BlastFurnace.MAX_CHAMBER_VOLUME.getAsInt()) {
            return false;
        }


        BlockPos startPos = this.getBlockPos();
        int above = startPos.getY() + 1;
        BlockPos.MutableBlockPos chamberPos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < chamberPositionList.size(); i++) {
            chamberPos.set(chamberPositionList.getLong(i));
            BlockState state = level.getBlockState(chamberPos);
            Block block = state.getBlock();

            if (!chamberPos.equals(startPos) && block instanceof BlastCoreBlock) {
                return false;
            }

            if (block instanceof BlastCrucibleBlock) {
                if (!(level.getBlockEntity(chamberPos) instanceof BlastCrucibleBlockEntity crucible)) {
                    return false;
                }
                if (!crucibles.contains(crucible)) {
                    this.addCrucible(crucible);
                }
            }

            int x = chamberPos.getX();
            int y = chamberPos.getY();
            int z = chamberPos.getZ();

            for (int[] dir : DIRECTION_OFFSETS) {
                mutablePos.set(x + dir[0], y + dir[1], z + dir[2]);
                if (chamberPositions.contains(mutablePos.asLong())) continue;

                BlockState wallState = level.getBlockState(mutablePos);
                Block wallBlock = wallState.getBlock();
                if (mutablePos.getY() == above && wallBlock instanceof HeavyCoreBlock) continue;

                if (wallState.isAir() || wallState.getCollisionShape(level, mutablePos).isEmpty()
                        || wallBlock instanceof BlastCrucibleBlock
                        || !isAllowedWallBlock(wallBlock)) {
                    return false;
                }
            }
        }

        removeInvalidCrucibles();
        return getPartialWallBlockRatio() <= MAX_ALLOWED_PARTIAL_WALL_BLOCK_PERCENTAGE;
    }

    private AABB calculateBoundingBox() {
        return ModUtils.createBoundingBoxFromPositions(wallBlocks.keySet());
    }

    private BlockPos calculateTopmostWallPos() {
        if (wallBlocks.isEmpty()) {
            return null;
        }

        BlockPos thisPos = this.getBlockPos();
        int maxY = Integer.MIN_VALUE;
        long closest = 0L;
        double minDistSq = Double.MAX_VALUE;

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        LongIterator iterator = wallBlocks.keySet().iterator();
        while (iterator.hasNext()) {
            long key = iterator.nextLong();
            pos.set(key);
            int y = pos.getY();
            if (y > maxY) {
                maxY = y;
                closest = key;
                minDistSq = thisPos.distSqr(pos);
            } else if (y == maxY) {
                double distSq = thisPos.distSqr(pos);
                if (distSq < minDistSq) {
                    closest = key;
                    minDistSq = distSq;
                }
            }
        }
        return BlockPos.of(closest);
    }

    private void addChamberPosition(long pos) {
        if (chamberPositions.add(pos)) {
            chamberPositionList.add(pos);
        }
    }

    public int getChamberVolume() {
        return chamberPositions.size();
    }

    private void addCrucible(BlastCrucibleBlockEntity crucible) {
        crucible.setCore(this);
        crucibles.add(crucible);
    }


    private void removeCrucible(BlastCrucibleBlockEntity crucible) {
        if (crucible.isCore(this) && crucibles.contains(crucible)) {
            crucible.clearCore();
            crucibles.remove(crucible);
        }
    }

    private void clearChamberPositions() {
        chamberPositions.clear();
        chamberPositionList.clear();
    }

    private void removeInvalidCrucibles() {
        crucibles.stream().filter(c -> c.isRemoved()
                || !chamberPositions.contains(c.getBlockPos().asLong())).collect(Collectors.toSet()).forEach(this::removeCrucible);
    }

    public void abortBootup() {
        this.state = BlastingState.IDLE;
        this.blastStartTime = -1L;
        this.lastSfxPlayed = 0;
        setChanged();
        playSound(ModSounds.BLAST_FURNACE_ABORT);
    }

    public void startBlasting() {
        this.lastSfxPlayed = 0;
        this.heatCrucibles();
        this.state = BlastingState.BLASTING;
        if (level != null) {
            level.setBlockAndUpdate(getBlockPos(), level.getBlockState(getBlockPos()).setValue(BlastCoreBlock.STATE, BlastCoreBlock.BlastCoreState.ACTIVE_FIRE));
        }
        setChanged();
        playSound(ModSounds.BLAST_FURNACE_START_SOUL);
        playSound(ModSounds.BLAST_FURNACE_BLASTING_SOUL);
        grantCriteria("activate_blast_furnace");
        if (hasHeavyCore()) {
            grantCriteria("heavy_core_on_blast_furnace");
        }


    }

    public void grantCriteria(String... criteria) {
        grantCriteriaInRange(loadRadius + 16, criteria);
    }

    public void endBlasting(boolean aborted) {
        this.blastStartTime = -1L;
        this.lastSfxPlayed = 0;
        this.crucibles.forEach(BlastCrucibleBlockEntity::cool);
        this.state = BlastingState.IDLE;
        accumulatedSmeltingTicks.reset();
        if (level != null) {
            BlockState blockState = level.getBlockState(getBlockPos());
            if (!(blockState.getBlock() instanceof BlastCoreBlock)) return;
            level.setBlockAndUpdate(getBlockPos(), blockState.setValue(BlastCoreBlock.STATE, BlastCoreBlock.BlastCoreState.COOLING));
        }
        setChanged();
        playSound(aborted ? ModSounds.BLAST_FURNACE_ABORT : ModSounds.BLAST_FURNACE_STOP);
    }

    public void abort() {
        if (state == BlastingState.BOOTUP) {
            abortBootup();
        } else if (state == BlastingState.BLASTING) {
            endBlasting(true);
        }
    }

    public void startBootup() {
        refreshErrorState();
        if (!getBlastingStartError().isValid() || level == null) {
            setChanged();
            return;
        }
        this.state = BlastingState.BOOTUP;
        this.blastStartTime = level.getGameTime() + getStartupTicks();
        this.lastSfxPlayed = 0;
        setChanged();
        addBootupSparks(0.1);
        playSound(ModSounds.BLAST_FURNACE_BOOTUP);
    }

    private boolean consumeFuelTicks(long ticksToConsume) {
        double adjustedTicks = ((double) ticksToConsume) / fuelEfficiency;

        if (storedFuelTicks.value() < adjustedTicks) {
            consumeFuelItems((long) Math.ceil(adjustedTicks - storedFuelTicks.value()));
        }

        if (storedFuelTicks.value() < adjustedTicks) {
            return false;
        }

        storedFuelTicks.subtract(adjustedTicks);
        refillSuperheatIfNeeded(ticksToConsume);
        return true;
    }

    private void refillSuperheatIfNeeded(long ticksToConsume) {
        if (!canBeSuperheated() || superheatedTicks > ticksToConsume) return;

        int superheatTicksAdded = consumeSuperheatTicks(fuelStorage.size());
        if (superheatTicksAdded > 0) {
            addSuperheatedTicks(superheatTicksAdded);
        }
    }

    private List<CrucibleSlot> collectAllSmeltableSlots() {
        List<CrucibleSlot> allSlots = new ArrayList<>();
        boolean canBeSuperheated = canBeSuperheated();
        for (BlastCrucibleBlockEntity crucible : crucibles) {
            if (!crucible.hasAnyInputAndCanSmelt(canBeSuperheated)) continue;

            for (int slot : crucible.getSmeltableSlots(canBeSuperheated)) {
                allSlots.add(new CrucibleSlot(crucible, slot));
            }
        }

        return allSlots;
    }

    private long distributeTicksToSlots(long ticksToDistribute, List<CrucibleSlot> slots, boolean doSplit) {
        if (slots.isEmpty()) {
            return ticksToDistribute;
        }

        int slotCount = slots.size();
        long ticksPerSlot = ticksToDistribute / slotCount;
        long remainingTicks = ticksToDistribute % slotCount;

        long leftOverTicks = 0;

        for (int i = 0; i < slotCount; i++) {
            long ticksForThisSlot = ticksPerSlot + (i < remainingTicks ? 1 : 0);
            leftOverTicks += slots.get(i).process((int) ticksForThisSlot, doSplit);
        }

        return leftOverTicks;
    }


    private boolean cruciblesCannotSmelt() {
        boolean canBeSuperheated = canBeSuperheated();
        return crucibles.stream().noneMatch(c -> c.hasAnyInputAndCanSmelt(canBeSuperheated));
    }

    private boolean tickSmelt() {
        if (cruciblesCannotSmelt()) return false;
        List<CrucibleSlot> availableSlots = collectAllSmeltableSlots();
        if (availableSlots.isEmpty()) return false;
        boolean hasHeavyCore = hasHeavyCore();
        int availableSlotCount = availableSlots.size();
        int maxStackCount = getStackCount();
        int totalStackCount = hasHeavyCore
                ? maxStackCount
                : Math.min(maxStackCount, availableSlotCount);
        if (totalStackCount >= getStackCount(ModConfig.Crafting.BlastFurnace.MAX_CHAMBER_VOLUME.getAsInt())
                && level.getGameTime() % 20 == 0) {
            grantCriteria("max_items_in_blast_furnace");
        }

        boolean superheatedThisTick = isSuperheated();
        double smeltingTicks =
                totalStackCount * smeltingSpeed * (superheatedThisTick
                        ? ModConfig.Crafting.BlastFurnace.SUPERHEAT_SPEED.getAsDouble() : 1.0D);

        accumulatedSmeltingTicks.add(smeltingTicks);
        long wholeSmeltingTicks = accumulatedSmeltingTicks.extractLong();

        if (!consumeFuelTicks(wholeSmeltingTicks)) {
            return false;
        }

        long leftOverTicks = wholeSmeltingTicks;

        while (leftOverTicks > 0) {
            List<CrucibleSlot> targetSlots = availableSlots.stream()
                    .sorted()
                    .limit(hasHeavyCore ? availableSlots.size() : totalStackCount)
                    .collect(Collectors.toList());
            long newLeftOverTicks = distributeTicksToSlots(leftOverTicks, targetSlots, !hasHeavyCore);

            if (newLeftOverTicks >= leftOverTicks) {
                break;
            }

            leftOverTicks = newLeftOverTicks;
            availableSlots = collectAllSmeltableSlots();
            if (cruciblesCannotSmelt() || availableSlots.isEmpty()) {
                break;
            }
            totalStackCount = hasHeavyCore
                    ? maxStackCount
                    : Math.min(maxStackCount, availableSlots.size());
        }

        if (leftOverTicks > 0) {
            storedFuelTicks.addClamped(leftOverTicks);
        }

        long consumedTicks = wholeSmeltingTicks - leftOverTicks;
        if (consumedTicks > 0 && superheatedThisTick) {
            addSuperheatedTicks(-consumedTicks);
        }

        return true;
    }

    public int getStackCount() {
        return getStackCount(getChamberVolume());
    }


    private void consumeFuelItems(long minTicksToAdd) {
        if (minTicksToAdd <= 0) return;
        int totalTicks = 0;
        long remainingTicks = minTicksToAdd;
        int storageSize = fuelStorage.size();

        while (remainingTicks > 0 && !fuelStorage.isEmpty()) {
            int minFuelValue = Integer.MAX_VALUE;
            ItemStack selectedStack = null;
            int selectedSlot = -1;

            for (int slot = 0; slot < storageSize; slot++) {
                ItemStack stack = fuelStorage.getStackInSlot(slot);
                if (stack.isEmpty()) {
                    continue;
                }

                int fuelValue = getFuelTicks(stack);
                if (fuelValue > 0 && fuelValue < minFuelValue) {
                    minFuelValue = fuelValue;
                    selectedStack = stack;
                    selectedSlot = slot;
                }
            }

            if (selectedSlot >= 0) {
                int toConsume = Math.toIntExact(Math.min(
                        selectedStack.getCount(),
                        Math.ceilDiv(remainingTicks, minFuelValue)
                ));
                int ticksAdded = toConsume * minFuelValue;
                totalTicks += ticksAdded;
                remainingTicks -= ticksAdded;
                shrinkFuel(selectedSlot, selectedStack, toConsume);
                fuelBarMaximum = minFuelValue;
            } else {
                break;
            }
        }

        storedFuelTicks.addClamped(totalTicks);
    }


    private void shrinkFuel(int slot, ItemStack stack, int count) {
        ItemStackTemplate remainder = stack.getCraftingRemainder();
        stack.shrink(count);
        ItemStack leftover =
                remainder == null ? ItemStack.EMPTY : remainder.withCount(remainder.count() * count).create();
        if (stack.isEmpty()) {
            fuelStorage.setStackInSlot(slot, leftover);
            return;
        }
        fuelStorage.setStackInSlot(slot, stack);
        if (!level.isClientSide()) {
            Block.popResource(level, worldPosition.relative(getBlockState().getValue(BlastCoreBlock.FACING)), leftover);
        }
    }

    private int consumeSuperheatTicks(int storageSize) {
        int maxSuperheatValue = 0;
        ItemStack superheatStack = null;
        int superheatSlot = -1;

        for (int slot = 0; slot < storageSize; slot++) {
            ItemStack stack = fuelStorage.getStackInSlot(slot);
            if (stack.isEmpty()) {
                continue;
            }

            int superheatFuelValue = getSuperheatTicks(stack);
            if (superheatFuelValue > maxSuperheatValue) {
                maxSuperheatValue = superheatFuelValue;
                superheatStack = stack;
                superheatSlot = slot;
            }
        }

        if (superheatSlot >= 0) {
            shrinkFuel(superheatSlot, superheatStack, 1);
            superheatBarMaximum = maxSuperheatValue;
            return maxSuperheatValue;
        }
        return 0;
    }


    private long getFuelTicksInStorage() {
        return this.fuelStorage.stream().mapToLong(s -> (long) getFuelTicks(s)
                * s.getCount()).sum();
    }

    public boolean shouldCoolDown() {
        return !(storedFuelTicks.value() > 0 || superheatedTicks > 0);
    }

    public BlastingStartError getBlastingStartError() {
        if (!this.errorState.isValid()) {
            return BlastingStartError.CHAMBER_INVALID;
        }
        if (crucibles.isEmpty()) {
            return BlastingStartError.NO_CRUCIBLES;
        }

        boolean canSmeltNormally = crucibles.stream().anyMatch(c -> c.hasAnyInputAndCanSmelt(false));
        boolean canSmeltViaSuperheat = canBeSuperheated()
                && crucibles.stream().anyMatch(c -> c.hasAnyInputAndCanSmelt(true));

        if (!canSmeltNormally && !canSmeltViaSuperheat) {
            return BlastingStartError.ALL_CRUCIBLES_EMPTY;
        }

        if (!(this.getFuelTicksInStorage() > 0 || this.storedFuelTicks.value() > getStartupTicks())) {
            return BlastingStartError.NO_FUEL;
        }

        if (!canSmeltNormally && !hasSuperheatingFuel()) {
            return BlastingStartError.NO_FUEL;
        }

        return BlastingStartError.VALID;
    }


    private boolean isWithinChamber(BlockPos pos) {
        return chamberPositions.contains(pos.asLong());
    }

    private boolean isWithinChamber(Entity entity) {
        if (level == null) return false;
        AABB boundingBox = entity.getBoundingBox();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < chamberPositionList.size(); i++) {
            if (boundingBox.intersects(pos.set(chamberPositionList.getLong(i)))) {
                return true;
            }
        }
        for (Long2ObjectMap.Entry<BlockState> entry : Long2ObjectMaps.fastIterable(wallBlocks)) {
            pos.set(entry.getLongKey());
            if (boundingBox.intersects(pos) && !entry.getValue().isCollisionShapeFullBlock(level, pos)) {
                return true;
            }
        }
        return false;
    }

    private List<BlockPos> getEmptyFloorPositions() {
        if (level == null) return List.of();
        List<BlockPos> result = new ArrayList<>();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (Long2ObjectMap.Entry<BlockState> entry : Long2ObjectMaps.fastIterable(wallBlocks)) {
            pos.set(entry.getLongKey());
            BlockPos above = pos.above();
            if (isWithinChamber(above) && entry.getValue().isCollisionShapeFullBlock(level, pos)
                    && level.isEmptyBlock(above)) {
                result.add(above);
            }
        }
        return result;
    }

    public Map<Item, Integer> getItemCounts() {
        return crucibles.stream()
                .map(BlastCrucibleBlockEntity::getInputStacks)
                .flatMap(List::stream)
                .collect(Collectors.toMap(ItemStack::getItem, ItemStack::getCount, Integer::sum));
    }

    public int[] getWallBarsHeights() {
        int netherHeight = intRound(netherBricksPercentage * 14);
        int obsidianHeight = intRound(obsidianBricksPercentage * 14);
        int regularHeight = 14 - netherHeight - obsidianHeight;
        return new int[]{regularHeight, netherHeight, obsidianHeight};
    }

    public double[] getWallPercentages() {
        double nether = ModUtils.roundToPlaces(netherBricksPercentage * 100D, 2);
        double obsidian = ModUtils.roundToPlaces(obsidianBricksPercentage * 100D, 2);
        double regular = Math.max(0, 100D - nether - obsidian);
        return new double[]{regular, nether, obsidian};
    }

    public double getFuelEfficiencyDisplayPercentage() {
        return 100D * (1D - 1D / fuelEfficiency);
    }

    public double getSmeltingSpeedDisplayPercentage() {
        return Math.max(0, 100D * (smeltingSpeed - 1D));
    }

    public double getFuelProgress() {
        int max = fuelBarMaximum <= 0 ? 200 : fuelBarMaximum;
        return Math.clamp(storedFuelTicks.value() / max, 0D, 1D);
    }


    public double getSuperheatProgress() {
        int max = superheatBarMaximum <= 0 ? SUPERHEAT_UNIT : superheatBarMaximum;
        return Math.clamp((double) superheatedTicks / max, 0D, 1D);
    }


    public boolean openMenu(Player player, BlockPos pos) {
        if (menuOpen) return false;
        OptionalInt openedMenu = player.openMenu(menuProviderAt(pos, Component.translatable("menu.essenceofminecraft.blast_core"), (id, inventory, p) -> new BlastCoreMenu(id, inventory, this)));
        if (openedMenu.isEmpty() && !player.level().isClientSide()) return false;

        this.menuOpen = true;
        refreshErrorState();
        setChanged();
        return true;
    }


    public ResourceHandler<ItemResource> getItemHandler() {
        return itemHandler;
    }

    public boolean isAcceptableFuel(ItemStack stack) {
        return getFuelTicks(stack) > 0 || (canBeSuperheated() && getSuperheatTicks(stack) > 0);
    }

    public ItemStackContainer getFuelStorage() {
        return fuelStorage;
    }

    public BlastingState getState() {
        return state;
    }

    public ChamberError getErrorState() {
        return errorState;
    }

    private boolean shouldPlayBootupSfx(double progress) {
        if (progress >= 1.0 || lastSfxPlayed >= BOOTUP_SFX_COUNT) {
            return false;
        }

        int nextSfx = lastSfxPlayed + 1;
        double sfxTime = 1.0 - Math.pow(0.7, nextSfx);

        if (progress >= sfxTime) {
            lastSfxPlayed = nextSfx;
            return true;
        }

        return false;
    }

    private void addBootupSparks(double progress) {
        if (level == null) return;
        int sparkCount = intRound(Mth.lerp(progress, BOOTUP_SPARKS_MIN, BOOTUP_SPARKS_MAX));
        double speed = Mth.lerp(progress, 0.01, 0.035);
        Vec3 origin = Vec3.atBottomCenterOf(this.getBlockPos()).add(0, 1.1, 0);
        for (int i = 0; i < sparkCount; i++) {
            level.addParticle(ParticleTypes.LAVA, origin.x, origin.y, origin.z, speed, speed, speed);
        }
    }

    private void addBlastingParticles(boolean andFire) {
        this.fireParticles(random.nextIntBetweenInclusive(3, 6));
        if (andFire && level instanceof ServerLevel) {
            this.placeFire();
        }
        BlastCoreBlock.emitSmokeFromTop(random.nextIntBetweenInclusive(2, 6), level, this.getBlockPos(), random, 0.1);
        BlastCoreBlock.emitSmokeFromTop(random.nextIntBetweenInclusive(4, 8), level, topmostWallPos, random, 0.05);
    }

    private void placeFire() {
        if (level == null) return;
        List<BlockPos> positions = getEmptyFloorPositions();
        positions.sort(Comparator.comparingLong(p -> {
            long x = p.asLong() ^ p.hashCode();

            x ^= x >>> 33;
            x *= 0xff51afd7ed558ccdL;
            x ^= x >>> 33;
            x *= 0xc4ceb9fe1a85ec53L;
            x ^= x >>> 33;

            return x;

        }));
        int limit = positions.size() / 4;
        BlockState state = Blocks.FIRE.defaultBlockState();
        for (int i = 0; i < limit; i++) {
            level.setBlockAndUpdate(positions.get(i), state);
        }
    }

    private void fireParticles(int count) {
        if (level == null) return;
        int volume = getChamberVolume();
        int limit = volume / 16;
        for (int i = 0; i < limit; i++) {
            long randomPos = chamberPositionList.getLong(random.nextInt(volume));
            for (int j = 0; j < count; j++) {
                double x = BlockPos.getX(randomPos) + random.nextDouble();
                double y = BlockPos.getY(randomPos) + random.nextDouble();
                double z = BlockPos.getZ(randomPos) + random.nextDouble();

                ParticleOptions particle = random.nextBoolean() ?
                        ParticleTypes.FLAME : ParticleTypes.ASH;

                level.addParticle(particle, true, true,
                        x, y, z, doubleInRange(-0.05, 0.05, random),
                        doubleInRange(-0.08, 0.08, random),
                        doubleInRange(-0.05, 0.05, random));
            }
        }
    }

    public boolean hasHeavyCore() {
        return level != null && level.getBlockState(worldPosition.above()).getBlock() instanceof HeavyCoreBlock;
    }

    private void tickSuperheated() {
        boolean newSuperheated = isSuperheated();
        if (oldSuperheated != newSuperheated) {
            playSound(newSuperheated ? ModSounds.BLAST_FURNACE_SUPERHEAT : ModSounds.BLAST_FURNACE_SUPERHEAT_END);
            oldSuperheated = newSuperheated;
            if (newSuperheated) {
                grantCriteria("superheat_blast_furnace");
            }
        }
    }


    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        crucibles.forEach(BlastCrucibleBlockEntity::clearCore);
        if (level != null) {
            fuelStorage.dropAll(level, pos);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        fuelStorage.serialize(output);
        output.putInt("state", state.ordinal());
        output.store("crucibles", POSITIONS_CODEC, crucibles.stream().map(BlockEntity::getBlockPos).toList());
        output.store("chamberPositions", PACKED_POSITIONS_CODEC, chamberPositionList);
        output.store("wallBlocks", WALL_CODEC, wallBlocks);
        output.putDouble("smeltingSpeed", smeltingSpeed);
        output.putDouble("fuelEfficiency", fuelEfficiency);
        output.putLong("blastStartTime", blastStartTime);
        output.storeNullable("boundingBox", ModUtils.BOUNDING_BOX_CODEC, boundingBox);
        output.putInt("errorState", errorState.ordinal());
        output.storeNullable("topmostWallPos", BlockPos.CODEC, topmostWallPos);
        output.putDouble("netherBricksPercentage", netherBricksPercentage);
        output.putDouble("obsidianBricksPercentage", obsidianBricksPercentage);
        output.putInt("fuelBarMaximum", fuelBarMaximum);
        output.putInt("superheatBarMaximum", superheatBarMaximum);
        output.putBoolean("oldSuperheated", oldSuperheated);
        output.store("storedFuelTicks", StoredTicks.CODEC, storedFuelTicks);
        output.store("accumulatedSmeltingTicks", StoredTicks.CODEC, accumulatedSmeltingTicks);
        output.putLong("superheatedTicks", superheatedTicks);

    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.remove("wallBlocks");
        tag.remove("boundingBox");
        return tag;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        fuelStorage.deserialize(input);
        state = BlastingState.values()[input.getIntOr("state", 0)];
        if (state != BlastingState.BOOTUP) {
            lastSfxPlayed = 0;
        }
        crucibles.clear();
        if (level != null) {
            crucibles.addAll(input.read("crucibles", POSITIONS_CODEC).orElse(List.of()).stream()
                    .map(level::getBlockEntity)
                    .filter(BlastCrucibleBlockEntity.class::isInstance)
                    .map(BlastCrucibleBlockEntity.class::cast).toList());
        } else {
            needsChamberScan = true;
        }
        clearChamberPositions();
        input.read("chamberPositions", PACKED_POSITIONS_CODEC).orElse(List.of()).forEach(this::addChamberPosition);
        wallBlocks.clear();
        wallBlocks.putAll(input.read("wallBlocks", WALL_CODEC).orElse(Map.of()));
        storedFuelTicks.set(input, "storedFuelTicks");
        smeltingSpeed = input.getDoubleOr("smeltingSpeed", 1.0D);
        fuelEfficiency = input.getDoubleOr("fuelEfficiency", 1.0D);
        accumulatedSmeltingTicks.set(input, "accumulatedSmeltingTicks");
        blastStartTime = input.getLongOr("blastStartTime", -1L);
        boundingBox = input.read("boundingBox", ModUtils.BOUNDING_BOX_CODEC).orElse(null);

        errorState = ChamberError.values()[input.getIntOr("errorState", 0)];
        topmostWallPos = input.read("topmostWallPos", BlockPos.CODEC).orElse(null);
        netherBricksPercentage = input.getDoubleOr("netherBricksPercentage", 0.0D);
        obsidianBricksPercentage = input.getDoubleOr("obsidianBricksPercentage", 0.0D);
        fuelBarMaximum = input.getIntOr("fuelBarMaximum", 0);
        superheatedTicks = input.getLongOr("superheatedTicks", 0);
        superheatBarMaximum = input.getIntOr("superheatBarMaximum", 0);
        oldSuperheated = input.getBooleanOr("oldSuperheated", false);
    }

    @Override
    public boolean isSuperheated() {
        return state == BlastingState.BLASTING && superheatedTicks > 0 && canBeSuperheated();
    }

    public boolean canBeSuperheated() {
        return getSuperheatError().isValid();
    }

    public boolean hasSuperheatingFuel() {
        return canBeSuperheated() && fuelStorage.stream().anyMatch(s -> this.getSuperheatTicks(s) > 0);
    }

    public SuperheatError getSuperheatError() {
        return !errorState.isValid() ? SuperheatError.CHAMBER_INVALID :
                getChamberVolume() < ModConfig.Crafting.BlastFurnace.SUPERHEAT_MIN_VOLUME.getAsInt()
                        ? SuperheatError.CHAMBER_TOO_SMALL
                        : SuperheatError.VALID;
    }

    @Override
    public int comparatorOutput(BlockState state, Level level, BlockPos pos, Direction direction) {
        return fuelStorage.comparatorOutput();
    }

    public enum ChamberError implements ErrorEnum {
        VALID,
        GENERIC_INVALID,
        CHAMBER_NOT_ENCLOSED,
        WALL_INVALID,
        MORE_THAN_ONE_CORE,
        CHAMBER_TOO_SMALL,
        TOO_MANY_PARTIAL_WALL_BLOCKS;

        @Override
        public String prefix() {
            return "menu.essenceofminecraft.blast_core.error.";
        }
    }

    public enum BlastingStartError implements ErrorEnum {
        VALID,
        CHAMBER_INVALID,
        NO_CRUCIBLES,
        ALL_CRUCIBLES_EMPTY,
        NO_FUEL;


        @Override
        public String prefix() {
            return "menu.essenceofminecraft.blast_core.button.error.";
        }
    }

    public enum SuperheatError implements ErrorEnum {
        VALID,
        CHAMBER_TOO_SMALL,
        CHAMBER_INVALID;

        @Override
        public boolean hasComponentWhenValid() {
            return true;
        }

        @Override
        public String prefix() {
            return "menu.essenceofminecraft.blast_core.superheat.error.";
        }
    }

    public enum BlastingState {
        IDLE,
        BOOTUP,
        BLASTING
    }

    private record CrucibleSlot(BlastCrucibleBlockEntity crucible, int slot) implements Comparable<CrucibleSlot> {

        double getProgress() {
            return crucible.getSmeltProgress(slot);
        }

        double getDistance() {
            return crucible.getDistanceFromCore();
        }

        int process(int ticks, boolean doSplit) {
            return crucible.processSlotTicks(slot, ticks, doSplit);
        }

        @Override
        public int compareTo(@NotNull BlastCoreBlockEntity.CrucibleSlot other) {
            int progressCompare = Double.compare(other.getProgress(), this.getProgress());
            if (progressCompare != 0) return progressCompare;
            BlockPos thisPos = this.crucible.getBlockPos();
            BlockPos otherPos = other.crucible.getBlockPos();
            if (thisPos.equals(otherPos)) {
                return Integer.compare(this.slot, other.slot);
            }

            int heightCompare = Double.compare(otherPos.getY(), thisPos.getY());
            if (heightCompare != 0) return heightCompare;

            int distCompare = Double.compare(this.getDistance(), other.getDistance());
            return distCompare != 0 ? distCompare : Integer.compare(this.slot, other.slot);
        }
    }
}