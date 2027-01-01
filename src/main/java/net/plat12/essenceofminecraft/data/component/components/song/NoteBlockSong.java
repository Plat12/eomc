package net.plat12.essenceofminecraft.data.component.components.song;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectRBTreeMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectSortedMap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.neoforged.neoforge.event.level.NoteBlockEvent;
import net.plat12.essenceofminecraft.block.ModPoiTypes;
import net.plat12.essenceofminecraft.block.entity.entities.RecordingJukeboxBlockEntity;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.ModUtils;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Consumer;

import static net.plat12.essenceofminecraft.util.ModUtils.*;

public class NoteBlockSong implements TooltipProvider {
    public static final int MAX_SONG_DURATION_TICKS = 120780;
    public static final int MAX_NOTES_PER_TICK = 247;
    public static final int MAX_NOTES = 1_000_000;

    public static final Codec<NoteBlockSong> CODEC = RecordCodecBuilder.create(i -> i.group(
            ModUtils.mapCodec(Codec.LONG, Sound.CODEC.listOf())
                    .fieldOf("notes_by_tick").forGetter(NoteBlockSong::notesByTick),
            Codec.STRING
                    .fieldOf("composer").forGetter(NoteBlockSong::composer),
            ComponentSerialization.CODEC.listOf().optionalFieldOf("titles", List.of())
                    .forGetter(s -> s instanceof NoteBlockSongAlbum a ? a.titles() : List.of())
    ).apply(i, (notesByTick, composer, titles) ->
            titles.isEmpty()
                    ? new NoteBlockSong(notesByTick, composer)
                    : new NoteBlockSongAlbum(notesByTick, composer, titles)
    ));
    public static final StreamCodec<RegistryFriendlyByteBuf, NoteBlockSong> STREAM_CODEC =
            new StreamCodec<>() {
                private static final StreamCodec<RegistryFriendlyByteBuf, Map<Long, List<Sound>>> NOTES_CODEC =
                        ByteBufCodecs.map(
                                HashMap::new,
                                ByteBufCodecs.VAR_LONG,
                                Sound.STREAM_CODEC.apply(ByteBufCodecs.list())
                        );

                @Override
                public NoteBlockSong decode(RegistryFriendlyByteBuf buf) {
                    Map<Long, List<Sound>> notesByTick = NOTES_CODEC.decode(buf);
                    String composer = ByteBufCodecs.STRING_UTF8.decode(buf);
                    List<Component> titles = TITLE_LIST_CODEC.decode(buf);
                    return titles.isEmpty()
                            ? new NoteBlockSong(notesByTick, composer)
                            : new NoteBlockSongAlbum(notesByTick, composer, titles);
                }

                @Override
                public void encode(RegistryFriendlyByteBuf buf, NoteBlockSong song) {
                    NOTES_CODEC.encode(buf, song.notesByTick());
                    ByteBufCodecs.STRING_UTF8.encode(buf, song.composer());
                    TITLE_LIST_CODEC.encode(buf,
                            song instanceof NoteBlockSongAlbum a ? a.titles() : List.of());
                }
            };
    private static final StreamCodec<RegistryFriendlyByteBuf, List<Component>> TITLE_LIST_CODEC =
            ComponentSerialization.STREAM_CODEC.apply(ByteBufCodecs.list());
    protected final Long2ObjectSortedMap<List<Sound>> notesByTick;
    protected final String composer;
    private int noteCount;
    private @Nullable Long colorSeed;


    public NoteBlockSong(Map<Long, List<Sound>> notesByTick, String composer) {
        this.notesByTick = new Long2ObjectRBTreeMap<>(notesByTick);
        this.composer = composer;
        this.noteCount = notesByTick.values().stream().mapToInt(List::size).sum();
    }

    public NoteBlockSong(Player composer) {
        this(new HashMap<>(), composer.getPlainTextName());
    }

    public Long2ObjectSortedMap<List<Sound>> notesByTick() {
        return notesByTick;
    }

    public String composer() {
        return composer;
    }

    public boolean add(NoteBlockEvent.Play event, long recordingStart) {
        NoteBlockInstrument instrument = event.getInstrument();
        return add(new Sound(
                instrument.getSoundEvent(),
                instrument.isTunable() ? event.getVanillaNoteId() : 12), event.getLevel(), recordingStart);
    }

    public boolean add(Sound sound, LevelAccessor level, long recordingStart) {
        if (noteCount() >= MAX_NOTES) return false;
        List<Sound> sounds = notesByTick
                .computeIfAbsent(level.getGameTime() - recordingStart, _ -> new ArrayList<>());
        if (sounds.size() < MAX_NOTES_PER_TICK) {
            sounds.add(sound);
            noteCount++;
            colorSeed = null;
        }
        return true;
    }

    public long duration() {
        return notesByTick.isEmpty() ? 0L : notesByTick.lastLongKey();
    }

    public MutableComponent formattedDuration() {
        int seconds = intRound(duration() / 20D);
        return Component.literal(String.format("%02d:%02d", seconds / 60, seconds % 60));
    }

    public int noteCount() {
        return noteCount;
    }

    public boolean tryPlay(Level level, BlockPos pos, long start) {
        long currentTime = level.getGameTime() - start;
        List<Sound> toPlay = notesByTick.get(currentTime);
        if (toPlay != null) {
            toPlay.forEach(note -> note.play(level, pos));
        }
        return currentTime <= duration() + 20;
    }

    private long colorSeed() {
        if (colorSeed != null) return colorSeed;
        long seed = ModUtils.fmix64(composer.hashCode());

        for (Long2ObjectMap.Entry<List<Sound>> entry : notesByTick.long2ObjectEntrySet()) {
            seed = fmix64(seed + entry.getLongKey() * 0x9e3779b97f4a7c15L);
            for (Sound sound : entry.getValue()) {
                seed = ModUtils.fmix64(seed + sound.note * 0x6c62272e07bb0142L);
                seed = ModUtils.fmix64(seed + sound.sound.getRegisteredName().hashCode() * 0xbf58476d1ce4e5b9L);
            }
        }

        colorSeed = seed;
        return seed;
    }

    public int color() {
        return 0xFF000000 | (int) (colorSeed() & 0xFFFFFF);
    }

    public int complementaryColor() {
        return 0xFF000000 | (int) (colorSeed() >>> 24 & 0xFFFFFF);
    }

    @Override
    public void addToTooltip(Item.TooltipContext tooltipContext, Consumer<Component> consumer, TooltipFlag tooltipFlag, DataComponentGetter dataComponentGetter) {
        if (this instanceof NoteBlockSongAlbum album) {
            album.addToTooltip(tooltipContext, consumer, tooltipFlag, dataComponentGetter);
            return;
        }
        addTextSmart(Component.translatable("tooltip.essenceofminecraft.by", composer), consumer, ChatFormatting.GRAY);

        consumer.accept(formattedDuration().withStyle(ChatFormatting.GRAY));

        consumer.accept(pluralTranslatable("tooltip.essenceofminecraft.custom_disc.notes", noteCount())
                .withStyle(ChatFormatting.GRAY));
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        NoteBlockSong that = (NoteBlockSong) o;
        return Objects.equals(notesByTick, that.notesByTick) && Objects.equals(composer, that.composer);
    }

    @Override
    public int hashCode() {
        return Objects.hash(notesByTick, composer);
    }

    @Override
    public String toString() {
        return "NoteBlockSong[composer=" + composer + ", notes=" + noteCount() + ", duration=" + duration() + "]";
    }

    public boolean isEmpty() {
        return notesByTick.isEmpty();
    }

    public record Sound(Holder<SoundEvent> sound, int note) {
        public static final StreamCodec<RegistryFriendlyByteBuf, Sound> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.holderRegistry(Registries.SOUND_EVENT), Sound::sound,
                        ByteBufCodecs.INT, Sound::note,
                        Sound::new
                );
        public static Codec<Sound> CODEC = RecordCodecBuilder.create(i -> i.group(
                BuiltInRegistries.SOUND_EVENT.holderByNameCodec().fieldOf("sound").forGetter(Sound::sound),
                Codec.INT.fieldOf("note").forGetter(Sound::note)
        ).apply(i, Sound::new));

        public void play(Level level, BlockPos pos) {
            double x = pos.getX() + 0.5;
            double y = pos.getY() + 1;
            double z = pos.getZ() + 0.0260417 * note + 0.1875;
            SoundHelper.sound(sound).at(x, y, z).withSource(SoundSource.RECORDS).withVolume(4.0f)
                    .withPitch(NoteBlock.getPitchFromNote(note)).withSeed(level.getRandom().nextLong())
                    .serverOnly().play(level);
            if (level instanceof ServerLevel serverLevel) {
                ModUtils.addParticle(level, ParticleTypes.NOTE, x, y, z, note / 24.0, 0.0, 0.0);
                getPoiInRange(serverLevel, ModPoiTypes.RECORDING_JUKEBOX.get(), pos,
                        ModConfig.Machines.RECORDING_JUKEBOX_RANGE.getAsInt())
                        .forEach(poi -> {
                            if (level.getBlockEntity(poi) instanceof RecordingJukeboxBlockEntity be) {
                                be.record(this);
                            }
                        });
            }
        }
    }



}