package net.plat12.essenceofminecraft.block.entity.entities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.level.NoteBlockEvent;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.block.entity.ModBlockEntities;
import net.plat12.essenceofminecraft.block.entity.entities.abstracts.ExtendedBlockEntity;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.data.component.components.song.NoteBlockSong;
import net.plat12.essenceofminecraft.data.gen.advancement.ModAdvancements;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.item.ModItems;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.util.ModUtils;

import java.util.Optional;
import java.util.function.Predicate;

import static net.minecraft.world.level.block.Block.popResourceFromFace;
import static net.plat12.essenceofminecraft.data.component.components.song.NoteBlockSong.MAX_SONG_DURATION_TICKS;

public class RecordingJukeboxBlockEntity extends ExtendedBlockEntity {
    private ItemStack disc = ItemStack.EMPTY;
    private boolean playing = false;
    private long startTimestamp = 0L;
    private int lastComparatorOutput = -1;


    public RecordingJukeboxBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.RECORDING_JUKEBOX.get(), pos, blockState);
    }

    public static boolean create(Level level, BlockPos pos, ItemStack stack, Player player, InteractionHand hand) {
        if (!level.getBlockState(pos).is(Blocks.JUKEBOX) || !stack.is(ModItems.ENGRAVABLE_DISC)) return false;
        level.setBlockAndUpdate(pos, ModBlocks.RECORDING_JUKEBOX.get().defaultBlockState());
        if (!(level.getBlockEntity(pos) instanceof RecordingJukeboxBlockEntity be)) return false;
        be.startTimestamp = level.getGameTime();
        be.playing = stack.has(ModDataComponents.NOTE_BLOCK_SONG);
        be.disc = stack.copyWithCount(1);
        if (be.isRecording()) {
            be.disc.set(ModDataComponents.NOTE_BLOCK_SONG, new NoteBlockSong(player));
            be.playSound(ModSounds.DISC_RECORD);
            be.loadChunks(ModConfig.Machines.RECORDING_JUKEBOX_RANGE.getAsInt());
        } else if (level.isClientSide()) {
            ModUtils.MC.get().gui.hud.setNowPlaying(be.getPlayingText());
        }

        be.playSound(ModSounds.RECORDING_JUKEBOX_INSERT);
        stack.consume(1, player);
        player.setItemInHand(hand, stack);
        return true;
    }

    public static BlockEntityTicker<RecordingJukeboxBlockEntity> getTicker() {
        return RecordingJukeboxBlockEntity::tick;
    }

    private static void tick(Level level, BlockPos pos, BlockState state, RecordingJukeboxBlockEntity be) {
        if (be.isRecording()) {
            long gameTime = level.getGameTime();
            if (!level.isClientSide() && gameTime % 60 == 0) {
                be.playSound(ModSounds.DISC_RECORD);
                be.loadChunks(ModConfig.Machines.RECORDING_JUKEBOX_RANGE.getAsInt());

            }
            if ((gameTime - be.startTimestamp) > MAX_SONG_DURATION_TICKS) {
                // recording lasted too long
                be.turnBackToJukebox();
            }
        } else {
            be.notifyNearbyEntities(true);
            be.getSong().ifPresent(song -> {
                if (!song.tryPlay(level, pos, be.startTimestamp)) {
                    // song is over
                    be.turnBackToJukebox();
                }
            });
        }
        int currentOutput = be.comparatorOutput(state, level, pos, Direction.NORTH);
        if (currentOutput != be.lastComparatorOutput) {
            be.lastComparatorOutput = currentOutput;
            be.setChangedNoBlockUpdate();
        }
    }

    public boolean isRecording() {
        return !playing;
    }

    private boolean isPlaying() {
        return playing;
    }

    private Optional<NoteBlockSong> getSong() {
        return Optional.ofNullable(disc.get(ModDataComponents.NOTE_BLOCK_SONG));
    }

    private Component getPlayingText() {
        return getSong().map(song -> Component.translatable("tooltip.essenceofminecraft.custom_disc.title",
                        song.composer(), disc.getHoverName()))
                .orElseGet(Component::empty);
    }

    public void record(NoteBlockEvent.Play event) {
        record(song -> song.add(event, startTimestamp), "record_disc");
    }

    public void record(NoteBlockSong.Sound sound) {
        record(song -> song.add(sound, level, startTimestamp), "remix_disc");
    }

    private void record(Predicate<NoteBlockSong> adder, String criterion) {
        if (level.isClientSide() || isPlaying()) return;
        getSong().ifPresent(song -> {
            if (adder.test(song) && level instanceof ServerLevel l) {
                String composer = song.composer();
                ModAdvancements.grantCriteriaInRange(worldPosition, l, ModConfig.Machines.RECORDING_JUKEBOX_RANGE.getAsInt(),
                        p -> p.getPlainTextName().equals(composer), criterion);
            }
        });
    }

    public void turnBackToJukebox() {
        level.setBlockAndUpdate(worldPosition, Blocks.JUKEBOX.defaultBlockState());
    }

    @Override
    public int comparatorOutput(BlockState state, Level level, BlockPos pos, Direction direction) {
        if (isRecording()) return 3;
        Optional<NoteBlockSong> song = getSong();
        if (song.isEmpty()) return 0;
        double progress = (double) (level.getGameTime() - startTimestamp) / song.get().duration();
        return Math.clamp(ModUtils.intRound(progress * 15), 0, 15);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level.isClientSide()) return;
        if (getSong().map(NoteBlockSong::isEmpty).orElse(true)) {
            disc.remove(ModDataComponents.NOTE_BLOCK_SONG);
        }
        playSound(SoundEvents.ITEM_PICKUP);
        popResourceFromFace(level, worldPosition, Direction.UP, disc);
        if (isPlaying()) {
            notifyNearbyEntities(false);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putLong("startTimeStamp", startTimestamp);
        output.putBoolean("playing", playing);
        if (!disc.isEmpty()) {
            output.store("disc", ItemStack.CODEC, disc);
        }
    }

    private void notifyNearbyEntities(boolean isPlaying) {
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, (new AABB(worldPosition)).inflate(3.0F))) {
            entity.setRecordPlayingNearby(worldPosition, isPlaying);
        }

    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        startTimestamp = input.getLongOr("startTimeStamp", 0L);
        playing = input.getBooleanOr("playing", false);
        disc = input.read("disc", ItemStack.CODEC).orElse(ItemStack.EMPTY);
    }

    public ItemStack getDisc() {
        return disc;
    }
}



