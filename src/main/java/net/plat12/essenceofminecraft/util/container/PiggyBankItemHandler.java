package net.plat12.essenceofminecraft.util.container;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.Containers;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import static net.plat12.essenceofminecraft.util.ModUtils.intRound;


public class PiggyBankItemHandler implements ResourceHandler<ItemResource> {

    public static final Codec<PiggyBankItemHandler> CODEC = RecordCodecBuilder.create(builder -> builder.group(
            ItemStack.CODEC.listOf().fieldOf("stacks").forGetter(PiggyBankItemHandler::getStacks),
            Codec.INT.fieldOf("max_count").forGetter(PiggyBankItemHandler::getMaxCount)
    ).apply(builder, PiggyBankItemHandler::new));

    private final List<ItemStack> stacks = new ArrayList<>();

    private final int maxCount;
    private final SnapshotJournal<List<ItemStack>> journal = new SnapshotJournal<>() {
        @Override
        protected List<ItemStack> createSnapshot() {
            return List.copyOf(stacks);
        }

        @Override
        protected void revertToSnapshot(List<ItemStack> snapshot) {
            setStacks(snapshot);
        }

        @Override
        protected void onRootCommit(List<ItemStack> originalState) {
            onContentsChanged();
        }
    };
    private int itemCount = 0;

    public PiggyBankItemHandler(int maxCount) {
        this.maxCount = maxCount;
    }

    public PiggyBankItemHandler(List<ItemStack> stacks, int maxCount) {
        this(maxCount);
        setStacks(copyStacks(stacks));
    }

    public static boolean canStore(ItemResource resource) {
        return !resource.isEmpty()
                && !resource.is(Tags.Items.SHULKER_BOXES)
                && !resource.has(ModDataComponents.PIGGY_BANK_DATA.get());
    }

    private static List<ItemStack> copyStacks(List<ItemStack> stacks) {
        return stacks.stream().filter(stack -> !stack.isEmpty()).map(ItemStack::copy).toList();
    }

    public void copyFrom(PiggyBankItemHandler other) {
        setStacks(copyStacks(other.stacks));
    }

    public void clear() {
        setStacks(List.of());
    }

    public List<ItemStack> getStacks() {
        return Collections.unmodifiableList(stacks);
    }

    public int getItemCount() {
        return itemCount;
    }

    public int getMaxCount() {
        return maxCount;
    }

    private void setStacks(List<ItemStack> newStacks) {
        stacks.clear();
        stacks.addAll(newStacks);
        itemCount = stacks.stream().mapToInt(ItemStack::getCount).sum();
    }

    public void dropAll(Level level, BlockPos pos) {
        Containers.dropContents(level, pos, NonNullList.copyOf(stacks));
        clear();
        onContentsChanged();
    }

    protected void onContentsChanged() {
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        return o instanceof PiggyBankItemHandler that
                && maxCount == that.maxCount
                && itemCount == that.itemCount
                && ItemStack.listMatches(stacks, that.stacks);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ItemStack.hashStackList(stacks), maxCount, itemCount);
    }

    public String getFormattedFillPercentage() {
        return new DecimalFormat("#.##").format(getFillPercentage() * 100);
    }

    public double getFillPercentage() {
        return maxCount == 0 ? 0 : (double) itemCount / maxCount;
    }

    public String getFillBar(int barLength) {
        int filledBlocks = Math.clamp(intRound(getFillPercentage() * barLength), 0, barLength);
        return "■".repeat(filledBlocks) + "□".repeat(barLength - filledBlocks);
    }

    public PiggyBankItemHandler copy() {
        return new PiggyBankItemHandler(stacks, maxCount);
    }

    public boolean isEmpty() {
        return stacks.isEmpty();
    }

    @Override
    public int size() {
        return itemCount < maxCount ? stacks.size() + 1 : stacks.size();
    }

    @Override
    public ItemResource getResource(int slot) {
        return isOccupied(slot) ? ItemResource.of(stacks.get(slot)) : ItemResource.EMPTY;
    }

    @Override
    public long getAmountAsLong(int slot) {
        return isOccupied(slot) ? stacks.get(slot).getCount() : 0;
    }

    @Override
    public long getCapacityAsLong(int slot, ItemResource resource) {
        if (!resource.isEmpty() && !canStore(resource)) {
            return 0;
        }
        int maxStackSize = resource.isEmpty() ? Item.ABSOLUTE_MAX_STACK_SIZE : resource.getMaxStackSize();
        return Math.min(maxStackSize, getAmountAsLong(slot) + maxCount - itemCount);
    }

    private boolean isOccupied(int slot) {
        return slot >= 0 && slot < stacks.size();
    }

    @Override
    public boolean isValid(int slot, ItemResource resource) {
        return canStore(resource);
    }

    @Override
    public int insert(int slot, ItemResource resource, int amount, TransactionContext transaction) {
        return insert(resource, amount, transaction);
    }

    @Override
    public int insert(ItemResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        int toInsert = Math.min(amount, maxCount - itemCount);
        if (toInsert <= 0 || !canStore(resource)) {
            return 0;
        }

        journal.updateSnapshots(transaction);
        int remaining = toInsert;
        int maxStackSize = resource.getMaxStackSize();

        for (int i = 0; i < stacks.size() && remaining > 0; i++) {
            ItemStack existing = stacks.get(i);
            int added = Math.min(maxStackSize - existing.getCount(), remaining);
            if (added > 0 && resource.matches(existing)) {
                stacks.set(i, existing.copyWithCount(existing.getCount() + added));
                remaining -= added;
            }
        }

        while (remaining > 0) {
            int newStackSize = Math.min(remaining, maxStackSize);
            stacks.add(resource.toStack(newStackSize));
            remaining -= newStackSize;
        }

        itemCount += toInsert;
        return toInsert;
    }

    @Override
    public int extract(int slot, ItemResource resource, int amount, TransactionContext transaction) {
        return 0;
    }

}
