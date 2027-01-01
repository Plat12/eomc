package net.plat12.essenceofminecraft.data.component.components.song;

import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;

import java.util.*;
import java.util.function.Consumer;

import static net.plat12.essenceofminecraft.util.ModUtils.addTextSmart;
import static net.plat12.essenceofminecraft.util.ModUtils.pluralTranslatable;

public class NoteBlockSongAlbum extends NoteBlockSong {

    public static final String SEPARATOR = ", ";
    public static final int MAX_TOOLTIP_SONGS = 16;


    private final List<Component> titles;

    public NoteBlockSongAlbum(Map<Long, List<Sound>> notesByTick, String composer, List<Component> titles) {
        super(notesByTick, composer);
        this.titles = List.copyOf(titles);
    }

    public static boolean canCreate(List<ItemStack> stacks) {
        if (stacks.size() < 2) return false;

        List<NoteBlockSong> songs = new ArrayList<>();

        for (ItemStack stack : stacks) {
            if (stack.isEmpty()) continue;
            NoteBlockSong song = stack.get(ModDataComponents.NOTE_BLOCK_SONG);
            if (song == null) return false;
            songs.add(song);
        }

        int totalNotes = 0;
        long totalDuration = 0;

        for (NoteBlockSong song : songs) {
            totalNotes += song.noteCount();
            totalDuration += song.duration();
        }
        totalDuration += 20L * (songs.size() - 1);

        return totalNotes <= MAX_NOTES && totalDuration <= MAX_SONG_DURATION_TICKS;
    }

    public static NoteBlockSongAlbum createTrusted(List<ItemStack> stacks) {
        List<NoteBlockSong> songs = new ArrayList<>();
        List<Component> titles = new ArrayList<>();

        for (ItemStack stack : stacks) {
            if (stack.isEmpty()) continue;
            NoteBlockSong song = stack.get(ModDataComponents.NOTE_BLOCK_SONG);
            songs.add(song);
            if (song instanceof NoteBlockSongAlbum album) {
                titles.addAll(album.titles());
            } else {
                titles.add(stack.getHoverName());
            }
        }

        Set<String> composers = new LinkedHashSet<>();
        for (NoteBlockSong song : songs) {
            if (song instanceof NoteBlockSongAlbum album) {
                composers.addAll(Arrays.asList(album.composer.split(SEPARATOR)));
            } else {
                composers.add(song.composer);
            }
        }
        String composer = String.join(SEPARATOR, composers);

        Long2ObjectMap<List<Sound>> notesByTick = new Long2ObjectOpenHashMap<>();
        long offset = 0;
        for (NoteBlockSong song : songs) {
            for (Long2ObjectMap.Entry<List<Sound>> entry : song.notesByTick().long2ObjectEntrySet()) {
                notesByTick.computeIfAbsent(entry.getLongKey() + offset, _ -> new ArrayList<>())
                        .addAll(entry.getValue());
            }
            offset += song.duration() + 20;
        }

        return new NoteBlockSongAlbum(notesByTick, composer, titles);
    }

    public List<Component> titles() {
        return titles;
    }

    @Override
    public void addToTooltip(Item.TooltipContext tooltipContext, Consumer<Component> consumer, TooltipFlag tooltipFlag, DataComponentGetter dataComponentGetter) {
        addTextSmart(Component.translatable("tooltip.essenceofminecraft.by", composer()), consumer, ChatFormatting.GRAY);

        consumer.accept(formattedDuration().withStyle(ChatFormatting.GRAY));
        int songCount = titles.size();
        consumer.accept(pluralTranslatable("tooltip.essenceofminecraft.custom_disc.songs", songCount)
                .withStyle(ChatFormatting.GRAY));
        Pair<List<Component>, Integer> compressedTitlesAndCount = compressTitles();
        List<Component> compressedTitles = compressedTitlesAndCount.getFirst();
        addTextSmart(ComponentUtils.formatList(compressedTitles, ComponentUtils.DEFAULT_SEPARATOR), consumer, ChatFormatting.GRAY);
        int leftoverCount = songCount - compressedTitlesAndCount.getSecond();
        if (leftoverCount > 0) {
            consumer.accept(Component.translatable("item.container.more_items", leftoverCount));
        }

    }

    private Pair<List<Component>, Integer> compressTitles() {
        List<Component> compressed = new ArrayList<>();
        int i = 0;

        while (i < titles.size()) {
            Component current = titles.get(i);
            int count = 1;

            while (i + count < titles.size() && titles.get(i + count).equals(current)) {
                count++;
            }

            compressed.add(count > 1 ? Component.translatable("item.container.item_count", current, count) : current);
            i += count;
            if (compressed.size() == MAX_TOOLTIP_SONGS) break;

        }

        return Pair.of(compressed, i);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof NoteBlockSongAlbum other)) return false;
        return Objects.equals(notesByTick, other.notesByTick)
                && Objects.equals(composer, other.composer)
                && Objects.equals(titles, other.titles);
    }

    @Override
    public int hashCode() {
        return Objects.hash(notesByTick, composer, titles);
    }

    @Override
    public String toString() {
        return "NoteBlockSongAlbum[tracks=" + titles.size() + ", composer=" + composer() + ", duration=" + duration()
                + "]";
    }
}
