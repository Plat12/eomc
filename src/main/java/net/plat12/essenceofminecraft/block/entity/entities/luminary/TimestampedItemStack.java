package net.plat12.essenceofminecraft.block.entity.entities.luminary;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;

public record TimestampedItemStack(ItemStack stack, long timestamp,
                                   Optional<Pair<BlockPos, Direction>> source) {

    public static final Codec<TimestampedItemStack> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ItemStack.CODEC.fieldOf("stack").forGetter(TimestampedItemStack::stack),
            Codec.LONG.fieldOf("timestamp").forGetter(TimestampedItemStack::timestamp),
            InventoryWithLocation.PAIR_CODEC.optionalFieldOf("source").forGetter(TimestampedItemStack::source)
    ).apply(instance, TimestampedItemStack::new));


    public static final Codec<List<TimestampedItemStack>> LIST_CODEC = CODEC.listOf();

    public static TimestampedItemStack create(ItemStack stack, Level level, Pair<BlockPos, Direction> source) {
        return new TimestampedItemStack(stack, level.getGameTime(), Optional.of(source));
    }

    public TimestampedItemStack withStack(ItemStack newStack) {
        return new TimestampedItemStack(newStack, timestamp, source);
    }

    public boolean canMergeWith(TimestampedItemStack other) {
        return timestamp == other.timestamp && source.equals(other.source) && isSameItemSameComponents(other);
    }

    public boolean hasExpired(long currentTime, long maxAge) {
        return currentTime - timestamp > maxAge;
    }


    public boolean isSameItemSameComponents(ItemStack stack) {
        return ItemStack.isSameItemSameComponents(this.stack, stack);
    }

    public boolean isSameItemSameComponents(TimestampedItemStack other) {
        return isSameItemSameComponents(other.stack);
    }

    public boolean isEmpty() {
        return stack.isEmpty();
    }

    public int getCount() {
        return stack.getCount();
    }
}
