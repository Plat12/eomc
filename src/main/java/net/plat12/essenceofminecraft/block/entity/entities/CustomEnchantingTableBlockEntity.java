package net.plat12.essenceofminecraft.block.entity.entities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.ChiseledBookShelfBlockEntity;
import net.minecraft.world.level.block.entity.EnchantingTableBlockEntity;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.data.gen.tag.ModTags;
import net.plat12.essenceofminecraft.enchantment.EnchantmentUtils;
import net.plat12.essenceofminecraft.enchantment.LibraryLevels;
import net.plat12.essenceofminecraft.item.ModItems;
import net.plat12.essenceofminecraft.particle.ModParticles;
import net.plat12.essenceofminecraft.particle.particles.options.SplineParticleOption;
import net.plat12.essenceofminecraft.util.ModUtils;
import net.plat12.essenceofminecraft.util.payload.servertoclient.EnchantingTableLibraryDataSyncPacket;
import net.plat12.essenceofminecraft.util.spline.generators.SplineGeneratorType;

import java.util.*;

import static net.plat12.essenceofminecraft.enchantment.EnchantmentUtils.getCompatibleDiscoveredEnchantments;
import static net.plat12.essenceofminecraft.enchantment.EnchantmentUtils.getMaximumEnchantsPossible;
import static net.plat12.essenceofminecraft.util.ModUtils.streamBlocks;

public class CustomEnchantingTableBlockEntity extends EnchantingTableBlockEntity {

    public static final double SELECTED_LIBRARY_PERCENTAGE_FOR_PARTICLES = 1 / 3D;
    public static final int PARTICLE_CHECKING_INTERVAL_TICKS = 45;
    public static final double PARTICLE_CHANCE = 1 / 3D;
    private static int maximumPossibleEnchants = -1;

    private final Set<BlockPos> bookPositions;
    private final Set<BlockPos> cursePositions;
    private final LibraryLevels libraryLevels;
    private int bookCount;

    private int storedEssence;
    private boolean menuOpen;

    private final SnapshotJournal<Integer> essenceJournal = new SnapshotJournal<>() {
        @Override
        protected Integer createSnapshot() {
            return storedEssence;
        }

        @Override
        protected void revertToSnapshot(Integer snapshot) {
            storedEssence = snapshot;
        }

        @Override
        protected void onRootCommit(Integer originalState) {
            setChanged();
        }
    };

    private final ResourceHandler<ItemResource> itemHandler = new ResourceHandler<>() {
        @Override
        public int size() {
            return 1;
        }

        @Override
        public ItemResource getResource(int index) {
            return storedEssence > 0 ? ItemResource.of(ModItems.MYSTIC_ESSENCE.get()) : ItemResource.EMPTY;
        }

        @Override
        public long getAmountAsLong(int index) {
            return storedEssence;
        }

        @Override
        public long getCapacityAsLong(int index, ItemResource resource) {
            return resource.isEmpty()
                    || isValid(index, resource) ? ModConfig.Crafting.Enchanting.Table.MAX_ESSENCE.getAsInt() : 0;
        }

        @Override
        public boolean isValid(int index, ItemResource resource) {
            return resource.is(ModItems.MYSTIC_ESSENCE.get());
        }

        @Override
        public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
            TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
            int inserted = Math.min(amount, ModConfig.Crafting.Enchanting.Table.MAX_ESSENCE.getAsInt() - storedEssence);
            if (inserted <= 0 || !isValid(index, resource)) {
                return 0;
            }
            essenceJournal.updateSnapshots(transaction);
            storedEssence += inserted;
            return inserted;
        }

        @Override
        public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
            return 0;
        }
    };

    public CustomEnchantingTableBlockEntity(BlockPos pos, BlockState blockState) {
        super(pos, blockState);
        this.bookPositions = new HashSet<>();
        this.cursePositions = new HashSet<>();
        this.libraryLevels = LibraryLevels.create();
        this.storedEssence = 0;
        this.bookCount = 0;
    }

    private static void sendParticles(CustomEnchantingTableBlockEntity be, ServerLevel serverLevel, BlockPos pos) {
        Vec3 endPos = Vec3.atBottomCenterOf(pos).add(0, 0.84, 0);
        if (!be.bookPositions.isEmpty()) {
            sendParticles(getParticlePositions(be.bookPositions), serverLevel, ModParticles.ENCHANT_SPLINE.get(), endPos);
        }
        if (!be.cursePositions.isEmpty()) {
            sendParticles(getParticlePositions(be.cursePositions), serverLevel, ModParticles.CURSE_SPLINE.get(), endPos);
        }

    }

    public static BlockEntityTicker<CustomEnchantingTableBlockEntity> getTicker() {
        return ((level, blockPos, blockState, be) -> {
            if (level.isClientSide()) {
                bookAnimationTick(level, blockPos, blockState, be);
                return;
            }
            if (level.getGameTime() % PARTICLE_CHECKING_INTERVAL_TICKS == 0
                    && level.getRandom().nextFloat() < PARTICLE_CHANCE) {
                be.refreshLibrary();
                if (level instanceof ServerLevel serverLevel) {
                    sendParticles(be, serverLevel, blockPos);
                }
            }
        });
    }

    private static void sendParticles(List<BlockPos> startPositions, ServerLevel level, ParticleType<SplineParticleOption> type, Vec3 target) {
        RandomSource random = level.getRandom();
        for (BlockPos pos : startPositions) {
            Vec3 startVector = Vec3.atCenterOf(pos);
            Vec3 endVector = target.add(
                    ModUtils.doubleInRange(-0.4, 0.4, random),
                    0,
                    ModUtils.doubleInRange(-0.4, 0.4, random));
            new SplineParticleOption(endVector, ModUtils.PLAYER_WALKING_SPEED / 60, SplineGeneratorType.WISP, type,
                    random.nextIntBetweenInclusive(8, 16), 3).send(level, startVector);
        }
    }

    private static List<BlockPos> getParticlePositions(Set<BlockPos> positions) {
        List<BlockPos> posList = new ArrayList<>(positions);
        Collections.shuffle(posList);
        return posList.subList(0, (int) Math.ceil(posList.size() * SELECTED_LIBRARY_PERCENTAGE_FOR_PARTICLES));
    }


    public ResourceHandler<ItemResource> getItemHandler() {
        return itemHandler;
    }

    public int getStoredEssence() {
        return storedEssence;
    }

    public int getMaxLevelFor(ResourceKey<Enchantment> enchantment) {
        return level == null ? 1 : libraryLevels.getMaxLevelFor(level.registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(enchantment));
    }

    public int getMaxEnchantsFor(ItemStack stack) {
        return Math.min(libraryLevels.getMaxEnchantmentsFor(stack), ModConfig.Crafting.Enchanting.Table.MAX_ENCHANTMENTS.get());
    }

    public int getLibrarySlots() {
        return (int) (Math.floor(Math.min(
                libraryLevels.getTotalLevels() / ModConfig.Crafting.Enchanting.Table.LIBRARY_LEVELS_PER_EXTRA_LIBRARY_SLOT.get(),
                        getMaximumPossibleEnchants())) + 1);
    }

    public int getRandomEnchantCount(ItemStack stack) {
        return Math.min(getRandomEnchantCount(), getMaxEnchantsFor(stack));
    }

    private int getRandomEnchantCount() {
        return (int) (Math.floor(
                libraryLevels.getTotalLevels() / ModConfig.Crafting.Enchanting.Table.LIBRARY_LEVELS_PER_EXTRA_RANDOM_ENCHANT.get()) + 1);
    }


    public static void resetMaximumPossibleEnchants() {
        maximumPossibleEnchants = -1;
    }

    public int getMaximumPossibleEnchants() {
        if (maximumPossibleEnchants == -1) {
            maximumPossibleEnchants = getMaximumEnchantsPossible(level);
        }
        return maximumPossibleEnchants;
    }


    public double getDiscount() {
        if (getRandomEnchantCount() < ModConfig.Crafting.Enchanting.Table.MAX_ENCHANTMENTS.get()) return 0.0D;
        double extraLevels = libraryLevels.getTotalLevels() - getMaximumPossibleEnchants() * ModConfig.Crafting.Enchanting.Table.LIBRARY_LEVELS_PER_EXTRA_LIBRARY_SLOT.get();
        if (extraLevels <= 0.0D) return 0.0D;
        return Math.min(ModConfig.Crafting.Enchanting.Table.MAX_DISCOUNT.getAsDouble(),
                extraLevels * ModConfig.Crafting.Enchanting.Table.DISCOUNT_PERCENTAGE_PER_EXTRA_LIBRARY_LEVELS.get());
    }

    public Map<ResourceKey<Enchantment>, Integer> getRandomEnchantments(Level level, ItemStack receivingStack, long seed) {
        return EnchantmentUtils.getRandomEnchantments(level, receivingStack, this.getRandomEnchantCount(receivingStack), seed);
    }

    public List<ResourceKey<Enchantment>> getDisplayedEnchantments(Player player, ItemStack stack) {
        if (player == null) return List.of();
        return getCompatibleDiscoveredEnchantments(player, level, stack, this.getLibrarySlots(), this::canEnchant);
    }

    public void addEssence(int essence) {
        this.storedEssence = Math.min(storedEssence + Math.abs(essence), ModConfig.Crafting.Enchanting.Table.MAX_ESSENCE.getAsInt());
        setChanged();
    }

    public void consumeEssence(int essence) {
        this.storedEssence = Math.max(storedEssence - Math.abs(essence), 0);
        setChanged();
    }

    public LibraryLevels getLibraryLevels() {
        return libraryLevels;
    }




    private void dropEssence() {
        if (storedEssence > 0) {
            Containers.dropContents(level, worldPosition, EnchantmentUtils.getEssenceStacks(storedEssence));
            storedEssence = 0;
        }
    }

    @Override
    public void setChanged() {
        if (this.level != null) {
            BlockState existingState = level.getBlockState(this.worldPosition);
            this.level.sendBlockUpdated(this.worldPosition, existingState, existingState, 3);
        }
        super.setChanged();

    }

    public double getEssencePercentage() {
        return (double) storedEssence / ModConfig.Crafting.Enchanting.Table.MAX_ESSENCE.getAsInt();
    }

    @Override
    public void preRemoveSideEffects(BlockPos p_394577_, BlockState p_394161_) {
        super.preRemoveSideEffects(p_394577_, p_394161_);
        this.dropEssence();
    }

    private void refreshLibrary() {
        if (!(this.level instanceof ServerLevel serverLevel) || menuOpen) return;
        bookPositions.clear();
        cursePositions.clear();
        libraryLevels.clear();
        bookCount = 0;
        final Level level = this.level;
        final Block chiseledBookshelf = Blocks.CHISELED_BOOKSHELF;
        final Block lectern = Blocks.LECTERN;
        final Item enchantedBook = Items.ENCHANTED_BOOK;

        streamBlocks(level, this.worldPosition, ModConfig.Crafting.Enchanting.Table.LIBRARY_RADIUS.getAsInt(),
                s -> s.is(chiseledBookshelf) || s.is(lectern)).forEach(pos ->
                processBlockPos(pos, level, chiseledBookshelf, lectern, enchantedBook)
        );
        PacketDistributor.sendToPlayersTrackingChunk(serverLevel, ChunkPos.containing(this.worldPosition),
                new EnchantingTableLibraryDataSyncPacket(this.worldPosition, getLibraryData()));
        setChanged();
    }

    public boolean isMaximal() {
        LibraryLevels levels = libraryLevels;
        return getDiscount() > 0.0D && level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).listElements()
                .filter(e -> !e.is(ModTags.Enchantments.UNOBTAINABLE))
                .allMatch(e -> {
                    int max = e.value().getMaxLevel();
                    return levels.getMaxLevelFor(e, max) == max;
                });
    }

    private void processBlockPos(BlockPos pos, Level level,
                                 Block chiseledBookshelf, Block lectern, Item enchantedBook) {
        Block block = level.getBlockState(pos).getBlock();
        if (block == chiseledBookshelf
                && level.getBlockEntity(pos) instanceof ChiseledBookShelfBlockEntity be
                && !be.isEmpty()) {
            int totalCount = 0;
            int totalLevels = 0;
            for (int i = 0; i < ChiseledBookShelfBlockEntity.MAX_BOOKS_IN_STORAGE; i++) {
                int levels = libraryLevels.addLevels(be.getItem(i));
                if (levels != 0) {
                    totalCount++;
                    totalLevels += levels;
                }
            }
            bookCount += totalCount;
            if (totalLevels != 0) {
                if (totalLevels < 0) {
                    cursePositions.add(pos);
                } else {
                    bookPositions.add(pos);
                }
            }
        } else if (block == lectern
                && level.getBlockEntity(pos) instanceof LecternBlockEntity be
                && be.getBook().is(enchantedBook)) {
            int levels = libraryLevels.addLevels(be.getBook());
            if (levels != 0) {
                if (levels < 0) {
                    cursePositions.add(pos);
                } else {
                    bookPositions.add(pos);
                }
                bookCount++;
            }
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("storedEssence", storedEssence);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.storedEssence = input.getIntOr("storedEssence", 0);
    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
        saveAdditional(output);
        return output.buildResult();
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection net, ValueInput input) {
        super.onDataPacket(net, input);
        loadAdditional(input);
    }


    public int comparatorOutput() {
        return ModUtils.redstoneSignal((double) storedEssence / ModConfig.Crafting.Enchanting.Table.MAX_ESSENCE.get());
    }

    public void openMenu() {
        this.refreshLibrary();
        this.menuOpen = true;
    }

    public void closeMenu() {
        this.menuOpen = false;
    }

    public LibraryData getLibraryData() {
        return new LibraryData(bookCount, libraryLevels);
    }

    public void setLibraryData(LibraryData data) {
        this.bookCount = data.count;
        this.libraryLevels.clear();
        this.libraryLevels.data().putAll(data.libraryLevels().data());
    }

    public int getBookCount() {
        return bookCount;
    }


    public boolean canEnchant(Holder<Enchantment> enchantment) {
        return libraryLevels.getLevelCount(enchantment) > 0;
    }


    public record LibraryData(int count, LibraryLevels libraryLevels) {
        public static final StreamCodec<RegistryFriendlyByteBuf, LibraryData> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.INT,
                LibraryData::count,
                LibraryLevels.STREAM_CODEC,
                LibraryData::libraryLevels,
                LibraryData::new
        );
    }

}