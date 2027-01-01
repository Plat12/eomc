package net.plat12.essenceofminecraft.util.container;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Containers;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.redstone.Redstone;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.resource.ResourceStack;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntSupplier;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static net.plat12.essenceofminecraft.util.ModUtils.redstoneSignal;

public interface ExtendedItemStackHandler extends ResourceHandler<ItemResource> {


    default void setStackInSlot(int slot, ItemStack stack) {
        try (Transaction tx = Transaction.openRoot()) {
            ItemResource current = this.getResource(slot);
            int currentAmount = this.getAmountAsInt(slot);

            if (!current.isEmpty() && currentAmount > 0
                    && this.extract(slot, current, currentAmount, tx) != currentAmount) {
                return;
            }
            if (!stack.isEmpty()
                    && this.insert(slot, ItemResource.of(stack), stack.getCount(), tx) != stack.getCount()) {
                return;
            }
            tx.commit();
        }
    }

    default ItemStack getStackInSlot(int slot) {
        return this.getResource(slot).toStack(this.getAmountAsInt(slot));
    }

    default int pickUp(ItemStack stack) {
        try (Transaction tx = Transaction.openRoot()) {
            int inserted = insertFirst(stack, tx).count();
            if (inserted > 0) {
                stack.shrink(inserted);
                tx.commit();
                return inserted;
            }
        }
        return 0;
    }

    default void shrink(int slot, int amount) {
        ItemStack stack = this.getStackInSlot(slot);
        if (stack.isEmpty()) return;
        stack.shrink(amount);
        this.setStackInSlot(slot, stack);
    }

    static ItemStack stackFromOp(ItemStack sourceStack, IntSupplier op) {
        return sourceStack.isEmpty() ? ItemStack.EMPTY : sourceStack.copyWithCount(op.getAsInt());
    }


    default ItemStack insert(int slot, ItemStack stack, TransactionContext tx) {
        return stackFromOp(stack, () -> insert(slot, ItemResource.of(stack), stack.getCount(), tx));
    }

    default ItemStack insertFirst(ItemStack stack, TransactionContext tx) {
        return stackFromOp(stack, () -> insert(ItemResource.of(stack), stack.getCount(), tx));
    }

    default ItemStack insertSmart(ItemStack stack, TransactionContext tx) {
        return stackFromOp(stack, () -> ResourceHandlerUtil.insertStacking(this, ItemResource.of(stack), stack.getCount(), tx));
    }

    default ItemStack getRemainder(ItemStack stack, Function<ExtendedItemStackHandler, ItemStack> operation) {
        ItemStack result = operation.apply(this);
        return result.isEmpty() ? stack.copy() : stack.copyWithCount(stack.getCount() - result.getCount());
    }

    default ItemStack transferLastTo(ExtendedItemStackHandler receiver, int count, TransactionContext tx) {
        return receiver.insertFirst(this.extractLast(count, tx), tx);
    }

    default ItemStack transferLastTo(ExtendedItemStackHandler receiver, TransactionContext tx) {
        return receiver.insertFirst(this.extractLast(tx), tx);
    }


    default ItemStack extract(int slot, ItemStack stack, TransactionContext tx) {
        return stack.isEmpty() ? ItemStack.EMPTY
                : stack.copyWithCount(this.extract(slot, ItemResource.of(stack), stack.getCount(), tx));
    }

    default ItemStack extract(int slot, int count, TransactionContext tx) {
        ItemStack existing = getStackInSlot(slot);
        return this.extract(slot, existing.copyWithCount(Math.min(existing.getCount(), count)), tx);
    }

    default ItemStack extract(int slot, TransactionContext tx) {
        return this.extract(slot, this.getStackInSlot(slot), tx);
    }

    private ItemStack extractInDirection(Predicate<ItemStack> test, int count, TransactionContext tx, boolean forward) {
        if (count == 0) return ItemStack.EMPTY;
        int size = size();
        int lastIdx = size - 1;
        boolean hasCount = count >= 0;
        for (int i = 0; i < size; i++) {
            int slot = forward ? i : lastIdx - i;
            if (!test.test(getStackInSlot(slot))) continue;
            ItemStack stack = hasCount ? this.extract(slot, count, tx) : this.extract(slot, tx);
            if (!stack.isEmpty()) return stack;
        }
        return ItemStack.EMPTY;
    }

    default ItemStack extractLast(Predicate<ItemStack> test, int count, TransactionContext tx) {
        return extractInDirection(test, count, tx, false);
    }

    default ItemStack extractLast(Predicate<ItemStack> test, TransactionContext tx) {
        return extractLast(test, -1, tx);
    }

    default ItemStack extractLast(int count, TransactionContext tx) {
        return extractLast(s -> true, count, tx);
    }

    default ItemStack extractLast(TransactionContext tx) {
        return extractLast(s -> true, -1, tx);
    }

    default ItemStack extractFirst(Predicate<ItemStack> test, int count, TransactionContext tx) {
        return extractInDirection(test, count, tx, true);
    }

    default ItemStack extractFirst(Predicate<ItemStack> test, TransactionContext tx) {
        return extractFirst(test, -1, tx);
    }

    default ItemStack extractFirst(int count, TransactionContext tx) {
        return extractFirst(s -> true, count, tx);
    }

    default ItemStack extractFirst(TransactionContext tx) {
        return extractFirst(s -> true, -1, tx);
    }

    default IntStream streamSlots() {
        return IntStream.range(0, size());
    }

    default Stream<ItemStack> stream() {
        return streamSlots().mapToObj(this::getStackInSlot);
    }

    default Stream<ItemStack> streamNonEmpty() {
        return stream().filter(s -> !s.isEmpty());
    }

    default List<ItemStack> getStacks() {
        return stream().collect(Collectors.toList());
    }

    default List<ItemStack> getNonEmptyStacks() {
        return streamNonEmpty().collect(Collectors.toList());
    }

    default List<Integer> getNonEmptySlots() {
        return streamSlots().filter(i -> !isEmpty(i)).boxed().collect(Collectors.toList());
    }

    default void forEach(Consumer<ItemStack> action) {
        stream().forEach(action);
    }

    default void forEachNonEmpty(Consumer<ItemStack> action) {
        streamNonEmpty().forEach(action);
    }

    default void forEachSlot(Consumer<Integer> action) {
        streamSlots().forEach(action::accept);
    }

    default void forEachNonEmptySlot(Consumer<Integer> action) {
        getNonEmptySlots().forEach(action);
    }

    default int getTotalCount() {
        return stream().mapToInt(ItemStack::getCount).sum();
    }

    default boolean isEmpty() {
        return ResourceHandlerUtil.isEmpty(this);
    }

    default boolean isEmpty(int slot) {
        return this.getAmountAsLong(slot) == 0;
    }

    default ItemStack remove(int slot) {
        ItemStack result = this.getStackInSlot(slot);
        clearSlot(slot);
        return result;
    }

    default void clearSlot(int slot) {
        this.setStackInSlot(slot, ItemStack.EMPTY);
    }

    default void clear() {
        forEachSlot(this::clearSlot);
    }


    default boolean contains(Item item) {
        return streamNonEmpty().anyMatch(s -> s.is(item));
    }

    default boolean contains(TagKey<Item> tag) {
        return streamNonEmpty().anyMatch(s -> s.is(tag));
    }

    default boolean contains(ItemStack stack) {
        return contains(stack, false);
    }

    default boolean contains(ItemStack stack, boolean checkComponents) {
        if (!checkComponents) return contains(stack.getItem());
        return !stack.isEmpty() && ResourceHandlerUtil.contains(this, ItemResource.of(stack));
    }

    default boolean isValid(int slot) {
        return this.isValid(slot, getResource(slot));
    }


    static int multiComparatorOutput(ExtendedItemStackHandler... handlers) {
        int slots = 0;
        double filledSlots = 0;
        for (ExtendedItemStackHandler handler : handlers) {
            slots += handler.size();
            filledSlots += handler.getFullness() * handler.size();
        }
        return slots == 0 ? Redstone.SIGNAL_NONE : redstoneSignal(filledSlots / slots);
    }

    default double getFullness() {
        if (isEmpty()) return 0;
        return streamNonEmpty().mapToDouble(s -> (double) s.count() / s.getMaxStackSize()).sum() / size();
    }

    default void dropAll(Level level, BlockPos blockPos) {
        Containers.dropContents(level, blockPos, NonNullList.copyOf(getStacks()));
        clear();
    }

    default int comparatorOutput() {
        return redstoneSignal(getFullness());
    }


    default int moveTo(ResourceHandler<ItemResource> to, Predicate<ItemStack> filter,
                       int amount, TransactionContext tx) {
        return ResourceHandlerUtil.move(this, to, convertPredicate(filter), amount, tx);
    }

    default int moveTo(ResourceHandler<ItemResource> to, int amount, TransactionContext tx) {
        return moveTo(to, r -> true, amount, tx);
    }

    default int moveToSmart(ResourceHandler<ItemResource> to, Predicate<ItemStack> filter,
                               int amount, TransactionContext tx) {
        return ResourceHandlerUtil.moveStacking(this, to, convertPredicate(filter), amount, tx);
    }

    default int moveToSmart(ResourceHandler<ItemResource> to, int amount, TransactionContext tx) {
        return moveToSmart(to, r -> true, amount, tx);
    }


    default ItemStack moveFirstTo(ResourceHandler<ItemResource> to, Predicate<ItemStack> filter,
                                  int amount, TransactionContext tx) {
        return fromResourceStack(ResourceHandlerUtil.moveFirst(this, to, convertPredicate(filter), amount, tx));
    }

    default ItemStack moveFirstTo(ResourceHandler<ItemResource> to, int amount, TransactionContext tx) {
        return moveFirstTo(to, r -> true, amount, tx);
    }

    default ItemStack moveFirstToSmart(ResourceHandler<ItemResource> to, Predicate<ItemStack> filter,
                                          int amount, TransactionContext tx) {
        return fromResourceStack(ResourceHandlerUtil.moveFirstStacking(this, to, convertPredicate(filter), amount, tx));
    }

    default ItemStack moveFirstToSmart(ResourceHandler<ItemResource> to, int amount, TransactionContext tx) {
        return moveFirstToSmart(to, r -> true, amount, tx);
    }
    
    private static Predicate<ItemResource> convertPredicate(Predicate<ItemStack> predicate) {
        return r -> predicate.test(r.toStack());
    }

    private static ItemStack fromResourceStack(ResourceStack<ItemResource> result) {
        return result == null ? ItemStack.EMPTY : result.resource().toStack(result.amount());
    }


}