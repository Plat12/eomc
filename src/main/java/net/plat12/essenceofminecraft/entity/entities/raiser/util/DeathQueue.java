package net.plat12.essenceofminecraft.entity.entities.raiser.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;
import net.minecraft.world.level.Level;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.ToDoubleFunction;

public class DeathQueue implements TooltipProvider {
    public static final Component FILLED_SKULL = Component.literal("☠").withStyle(ChatFormatting.GREEN);
    public static final Component EMPTY_SKULL = Component.literal("☠").withStyle(ChatFormatting.DARK_GRAY);
    public static final StreamCodec<ByteBuf, DeathQueue> STREAM_CODEC =
            StreamCodec.composite(
                    Death.STREAM_CODEC.apply(ByteBufCodecs.list()),
                    deathQueue -> new ArrayList<>(deathQueue.queue),
                    ByteBufCodecs.VAR_INT,
                    deathQueue -> deathQueue.capacity,
                    DeathQueue::new
            );
    public static final Codec<DeathQueue> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.INT.fieldOf("capacity").orElse(8).forGetter(dq -> dq.capacity),
                    Codec.list(Death.CODEC).fieldOf("deaths").orElse(List.of()).forGetter(dq -> new ArrayList<>(dq.queue))
            ).apply(instance, (capacity, deaths) -> {
                DeathQueue queue = new DeathQueue(capacity);
                for (Death death : deaths) {
                    queue.add(death);
                }
                return queue;
            })
    );
    private final Deque<Death> queue;
    private int capacity;


    public DeathQueue(int capacity) {
        this.queue = new LinkedList<>();
        this.capacity = capacity;
    }

    private DeathQueue(List<Death> deaths, int capacity) {
        this.queue = new LinkedList<>(deaths);
        this.capacity = capacity;
    }

    public int size() {
        return queue.size();
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public DeathChangeType add(Death death) {
        DeathChangeType result = DeathChangeType.ADDED;
        if (queue.size() == capacity) {
            queue.removeFirst();
            result = DeathChangeType.SWAPPED;
        }
        queue.addLast(death);
        return result;
    }

    public boolean remove(Death death) {
        return queue.remove(death);
    }

    public Optional<Death> getNextToBeSwapped() {
        return queue.size() == capacity ? Optional.ofNullable(queue.peekFirst()) : Optional.empty();
    }

    public List<Death> removeTooFarFrom(LivingEntity reference) {
        List<Death> removed = queue.stream().filter(death -> death.isTooFarFrom(reference)).toList();
        queue.removeAll(removed);
        return removed;
    }

    public Optional<Death> getLowestBy(ToDoubleFunction<Death> cost) {
        return queue.stream().min(Comparator.comparingDouble(cost));
    }

    public Optional<LivingEntity> revive(Death death, Level level, LivingEntity reviver) {
        return queue.remove(death) ? death.revive(level, reviver) : Optional.empty();
    }

    public DeathQueue copy() {
        List<Death> copiedQueue = new ArrayList<>();
        for (Death death : this.queue) {
            copiedQueue.add(death.copy());
        }
        return new DeathQueue(copiedQueue, this.capacity);
    }

    public int capacity() {
        return capacity;
    }

    public void forEach(Consumer<Death> action) {
        queue.forEach(action);
    }


    public boolean isEmpty() {
        return queue.isEmpty();
    }


    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        DeathQueue that = (DeathQueue) o;
        return capacity == that.capacity && Objects.equals(queue, that.queue);
    }

    @Override
    public int hashCode() {
        return Objects.hash(queue, capacity);
    }

    @Override
    public void addToTooltip(Item.TooltipContext context, Consumer<Component> tooltipAdder, TooltipFlag flag, DataComponentGetter componentGetter) {
        if (!(context.level() instanceof Level level)) return;
        int index = 0;

        for (Death death : queue) {
            Component line = Component.empty()
                    .append(FILLED_SKULL)
                    .append(Component.literal(" - ").withStyle(ChatFormatting.DARK_GRAY))
                    .append(death.name(level)).withStyle(ChatFormatting.GRAY);
            tooltipAdder.accept(line);
            index++;
        }


        while (index < capacity) {
            tooltipAdder.accept(EMPTY_SKULL);
            index++;
        }
    }
}
