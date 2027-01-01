package net.plat12.essenceofminecraft.item.items;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.ModUtils;

import java.util.List;

public class InstrumentItem extends Item {

    private final ItemUseAnimation animation;
    private final int[][] melodies;
    private final List<InstrumentSound> instrumentSounds;


    public InstrumentItem(Properties properties, ItemUseAnimation animation, int[][] melodies, InstrumentSound... instrumentSounds) {
        super(properties);
        this.animation = animation;
        this.melodies = melodies;
        this.instrumentSounds = List.of(instrumentSounds);
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return animation;
    }


    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }


    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide()) {
                stack.set(ModDataComponents.INSTRUMENT_MODE, (getMode(stack) + 1) % instrumentSounds.size());
                SoundHelper.sound(ModSounds.INSTRUMENT_SWITCH).boundTo(player).withSource(SoundSource.PLAYERS)
                        .withPitch(0.9f, 1.1f).play(level);
            }
            return InteractionResult.SUCCESS;
        }

        if (level.isClientSide()) {
            player.startUsingItem(hand);
            return InteractionResult.CONSUME;
        }
        playNote(level, player, stack, getAimedSemitone(player));
        player.getPersistentData().putLong("InstrumentSeed", level.getRandom().nextLong());

        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseDuration) {
        if (!(entity instanceof Player player) || level.isClientSide()) {
            return;
        }

        int elapsedTicks = getUseDuration(stack, entity) - remainingUseDuration - 20;
        if (elapsedTicks < 0 || elapsedTicks % 4 != 0) return;

        int step = elapsedTicks / 4;
        int phrase = step / 16;
        int phraseStep = step % 16;
        long songSeed = player.getPersistentData().getLongOr("InstrumentSeed", 0L) + phrase / 8;
        RandomSource random = RandomSource.create(ModUtils.fmix64(songSeed));

        int melodyIndex = random.nextInt(melodies.length);
        if (phrase % 4 == 2) {
            melodyIndex = (melodyIndex + 1 + random.nextInt(melodies.length - 1)) % melodies.length;
        }

        int[] melody = melodies[melodyIndex];
        int noteStep = 0;
        for (int i = 0; i < melody.length && noteStep <= phraseStep; i += 2) {
            if (noteStep == phraseStep) {
                playNote(level, entity, stack, melody[i]);
                return;
            }
            noteStep += melody[i + 1];
        }
        if (phraseStep == 12) {
            playNote(level, entity, stack, phrase % 2 == 0 ? 7 : 0);
        }
    }


    protected int getAimedSemitone(Player player) {
        return (int) Math.floor(Math.clamp(((player.getLookAngle().y + 1) * 12) / 2, 0, 11)) + 1;
    }

    private int getMode(ItemStack stack) {
        return Math.clamp(stack.getOrDefault(ModDataComponents.INSTRUMENT_MODE, 0), 0, instrumentSounds.size() - 1);
    }

    public void playNote(Level level, LivingEntity entity, ItemStack stack, int baseSemitone) {
        InstrumentSound instrumentSound = instrumentSounds.get(getMode(stack));
        int semitone = baseSemitone + instrumentSound.semitoneShift();
        SoundHelper.sound(instrumentSound.sound()).boundTo(entity).withSource(SoundSource.RECORDS).withVolume(4.0f)
                .withPitch((float) Math.pow(2, (semitone - instrumentSound.soundSemitones()) / 12.0)).play(level);
        Vec3 notePosition = entity.getEyePosition()
                .add(0, -3 / 16f, 0)
                .add(entity.getLookAngle().normalize().scale(9 / 16f));
        ModUtils.addParticle(level, ParticleTypes.NOTE, notePosition.x, notePosition.y, notePosition.z,
                (semitone + 12) / 24.0, 0, 0);
    }

    public record InstrumentSound(SoundEvent sound, double soundSemitones, int semitoneShift) {
    }
}
