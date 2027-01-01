package net.plat12.essenceofminecraft.data.component.components;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.item.component.TooltipProvider;
import net.minecraft.world.level.Level;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.util.ModUtils;

import java.util.ArrayList;
import java.util.Optional;
import java.util.function.Consumer;

public record MultiLodestoneTracker(int index, ArrayList<NamedLodestoneTracker> trackers) implements TooltipProvider {
    public static final int CAPACITY = 256;

    public static final Codec<MultiLodestoneTracker> CODEC = RecordCodecBuilder.create(builder -> builder.group(
            Codec.INT.fieldOf("index").forGetter(MultiLodestoneTracker::index),
            Codec.list(NamedLodestoneTracker.CODEC).fieldOf("trackers").forGetter(MultiLodestoneTracker::trackers)
    ).apply(builder, (i, l) -> new MultiLodestoneTracker(i, new ArrayList<>(l))));

    public static MultiLodestoneTracker create() {
        return new MultiLodestoneTracker(0, new ArrayList<>());
    }

    public static void tick(ItemStack stack, ServerLevel level) {
        MultiLodestoneTracker original = stack.getOrDefault(ModDataComponents.MULTI_LODESTONE_TRACKER, create());
        MultiLodestoneTracker ticked = original.tick(level);
        if (!original.equals(ticked)) {
            set(stack, ticked);
        }
    }

    public static boolean cycle(ItemStack stack, boolean backwards) {
        LodestoneTracker current = stack.get(DataComponents.LODESTONE_TRACKER);
        if (current == null) return false;
        MultiLodestoneTracker originalMulti = stack.getOrDefault(ModDataComponents.MULTI_LODESTONE_TRACKER, create());
        MultiLodestoneTracker newMulti = originalMulti.cycle(backwards);
        set(stack, newMulti);
        return originalMulti.index != newMulti.index;
    }

    private static void set(ItemStack stack, MultiLodestoneTracker tracker) {
        if (tracker.trackers.isEmpty()) {
            stack.remove(ModDataComponents.MULTI_LODESTONE_TRACKER);
            stack.remove(DataComponents.LODESTONE_TRACKER);
            return;
        }
        stack.set(DataComponents.LODESTONE_TRACKER, tracker.getTracker());
        stack.set(ModDataComponents.MULTI_LODESTONE_TRACKER, tracker);
    }

    public static boolean addOrRemove(ItemStack stack, BlockPos pos, Level level) {
        MultiLodestoneTracker originalMulti = stack.getOrDefault(ModDataComponents.MULTI_LODESTONE_TRACKER, create());
        MultiLodestoneTracker newMulti = originalMulti.addOrRemove(pos, level);
        set(stack, newMulti);
        return newMulti.trackers.size() > originalMulti.trackers.size();
    }

    public LodestoneTracker getTracker() {
        return trackers.get(index).tracker;
    }

    public MultiLodestoneTracker cycle(boolean backwards) {
        int count = trackers.size();
        if (count < 2) {
            return this;
        }
        int direction = backwards ? count - 1 : 1;
        int next = (index + direction) % count;
        return new MultiLodestoneTracker(next, trackers);
    }

    public MultiLodestoneTracker addOrRemove(BlockPos pos, Level level) {
        ArrayList<NamedLodestoneTracker> newTrackers = new ArrayList<>(trackers);
        GlobalPos globalPos = GlobalPos.of(level.dimension(), pos);
        for (int i = 0; i < newTrackers.size(); i++) {
            if (newTrackers.get(i).tracker.target().map(p -> p.equals(globalPos)).orElse(false)) {
                newTrackers.remove(i);
                int newIndex = index;
                if (i < index || (i == index && index >= newTrackers.size())) {
                    newIndex = Math.max(0, index - 1);
                }
                if (newTrackers.isEmpty()) {
                    newIndex = 0;
                }
                return new MultiLodestoneTracker(newIndex, newTrackers);
            }
        }
        int newIndex = index;
        if (newTrackers.size() >= CAPACITY) {
            newTrackers.removeFirst();
            newIndex = Math.max(0, index - 1);
        }
        Component name = ModUtils.getNameFromNearbySigns(level, pos).orElse(Component.empty());
        newTrackers.addLast(new NamedLodestoneTracker(name, new LodestoneTracker(Optional.of(globalPos), true)));
        return new MultiLodestoneTracker(newIndex, newTrackers);
    }

    public MultiLodestoneTracker tick(ServerLevel level) {
        ArrayList<NamedLodestoneTracker> updatedTrackers = new ArrayList<>();
        int newIndex = index;
        for (int i = 0; i < trackers.size(); i++) {
            NamedLodestoneTracker tracker = trackers.get(i);
            LodestoneTracker ticked = tracker.tracker.tick(level);
            if (ticked.target().isPresent()) {
                updatedTrackers.add(new NamedLodestoneTracker(tracker.name, ticked));
            } else if (i < index) {
                newIndex--;
            }
        }
        if (updatedTrackers.equals(trackers)) return this;
        return new MultiLodestoneTracker(Math.clamp(newIndex, 0, Math.max(0,
                updatedTrackers.size() - 1)), updatedTrackers);
    }

    @Override
    public void addToTooltip(Item.TooltipContext context, Consumer<Component> tooltipAdder, TooltipFlag flag, DataComponentGetter componentGetter) {
        Component name = trackers.get(index).name;
        if (name.equals(Component.empty())) {
            tooltipAdder.accept(getFallbackTooltip());
        } else {
            ModUtils.split(name).forEach(tooltipAdder);
        }
    }


    private Component getFallbackTooltip() {
        return Component.translatable("tooltip.essenceofminecraft.numbered_lodestone",
                new ItemStack(Items.LODESTONE).getItemName(), index + 1).withStyle(ChatFormatting.GRAY);
    }


    public record NamedLodestoneTracker(Component name, LodestoneTracker tracker) {
        public static final Codec<NamedLodestoneTracker> CODEC = RecordCodecBuilder.create(builder -> builder.group(
                ComponentSerialization.CODEC.fieldOf("name").forGetter(NamedLodestoneTracker::name),
                LodestoneTracker.CODEC.fieldOf("tracker").forGetter(NamedLodestoneTracker::tracker)
        ).apply(builder, NamedLodestoneTracker::new));
    }
}
