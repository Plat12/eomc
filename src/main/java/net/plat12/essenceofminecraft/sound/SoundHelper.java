package net.plat12.essenceofminecraft.sound;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.util.ModUtils;
import org.jspecify.annotations.Nullable;

import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

public class SoundHelper {
    private final @Nullable SoundEvent sound;
    private boolean distanceDelay = false;
    private float minPitch = 0.8f;
    private float maxPitch = 1.5f;
    private Function<RandomSource, Float> pitchProvider = null;
    private float volume = 1.0f;
    private SoundSource source = SoundSource.BLOCKS;
    private Entity emitter = null;
    private Entity boundEntity = null;
    private boolean predicted = false;
    private Entity predictingEntity = null;
    private Side side = Side.BOTH;
    private Long seed = null;
    private Vec3 pos;

    private SoundHelper(@Nullable SoundEvent sound) {
        this.sound = sound;
    }

    public static SoundHelper sound(SoundEvent sound) {
        return new SoundHelper(sound);
    }

    public static SoundHelper sound(Holder<SoundEvent> sound) {
        return new SoundHelper(sound.value());
    }

    public static SoundHelper sound(Optional<Holder<SoundEvent>> sound) {
        return new SoundHelper(sound.map(Holder::value).orElse(null));
    }

    public static SoundHelper sound(Supplier<SoundEvent> sound) {
        return new SoundHelper(sound.get());
    }


    public SoundHelper withDistanceDelay() {
        distanceDelay = true;
        return this;
    }


    public SoundHelper emittedBy(Entity entity) {
        emitter = entity;
        return this;
    }

    public SoundHelper withPitch(float pitch) {
        return withPitch(pitch, -1);
    }

    public SoundHelper withDefaultPitch() {
        return withPitch(1.0f);
    }

    public SoundHelper withPitch(float min, float max) {
        maxPitch = max;
        minPitch = min;
        return this;
    }

    public SoundHelper withPitch(Function<RandomSource, Float> provider) {
        pitchProvider = provider;
        return this;
    }

    public SoundHelper withVolume(float volume) {
        this.volume = volume;
        return this;
    }

    public SoundHelper withSource(SoundSource source) {
        this.source = source;
        return this;
    }

    public SoundHelper at(Vec3 pos) {
        this.pos = pos;
        return this;
    }

    public SoundHelper at(double x, double y, double z) {
        return at(new Vec3(x, y, z));
    }

    public SoundHelper at(BlockPos pos) {
        return at(Vec3.atCenterOf(pos));
    }

    public SoundHelper sourceEntity(Entity entity) {
        SoundSource entitySource = SoundSource.NEUTRAL;
        if (entity instanceof Enemy) {
            entitySource = SoundSource.HOSTILE;
        } else if (entity instanceof Player) {
            entitySource = SoundSource.PLAYERS;
        }

        return emittedBy(entity).at(entity.position()).withSource(entitySource);
    }


    public SoundHelper boundTo(Entity entity) {
        boundEntity = entity;
        return emittedBy(entity);
    }

    public SoundHelper predictedBy(@Nullable Entity entity) {
        predicted = true;
        predictingEntity = entity;
        return this;
    }

    public SoundHelper serverOnly() {
        side = Side.SERVER;
        return this;
    }

    public SoundHelper clientOnly() {
        side = Side.CLIENT;
        return this;
    }

    public SoundHelper withSeed(long seed) {
        this.seed = seed;
        return this;
    }

    public SoundHelper withRange(float rangeInBlocks) {
        return withVolume(rangeInBlocks / 16.0f);
    }

    public void play() {
        if (emitter != null) {
            play(emitter.level());
        }
    }

    public void play(Level level) {
        play(level, level.getRandom());
    }

    public void play(LevelAccessor accessor) {
        if (accessor instanceof Level level) {
            play(level);
        }
    }

    public void play(Level level, RandomSource random) {
        if (sound == null || !side.includes(level)) return;
        float pitch = getPitch(random);
        if (level.isClientSide()) {
            playOnClient(level, pitch);
        } else {
            playOnServer(level, pitch);
        }
    }

    public void playFrom(Entity entity) {
        playFrom(entity, entity.getRandom());
    }

    public void playFrom(Entity entity, RandomSource random) {
        if (sound == null || !side.includes(entity.level())) return;
        entity.playSound(sound, volume, getPitch(random));
    }

    public void playVoice(LivingEntity entity) {
        if (sound == null || !side.includes(entity.level())) return;
        entity.makeSound(sound);
    }

    private void playOnClient(Level level, float pitch) {
        if (predicted && !(predictingEntity instanceof Player player && player.isLocalPlayer())) return;
        if (seed != null) {
            ClientPlayback.playSeeded(this, level, pitch);
        } else if (boundEntity != null) {
            level.playLocalSound(boundEntity, sound, source, volume, pitch);
        } else {
            level.playLocalSound(pos.x, pos.y, pos.z, sound, source, volume, pitch, distanceDelay);
        }
    }

    private void playOnServer(Level level, float pitch) {
        Entity except = predicted ? predictingEntity : null;
        if (seed != null) {
            playSeeded(level, except, pitch);
        } else if (boundEntity != null) {
            level.playSound(except, boundEntity, sound, source, volume, pitch);
        } else {
            level.playSound(except, pos.x, pos.y, pos.z, sound, source, volume, pitch);
        }
    }

    private void playSeeded(Level level, @Nullable Entity except, float pitch) {
        Holder<SoundEvent> holder = BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound);
        if (boundEntity != null) {
            level.playSeededSound(except, boundEntity, holder, source, volume, pitch, seed);
        } else {
            level.playSeededSound(except, pos.x, pos.y, pos.z, holder, source, volume, pitch, seed);
        }
    }

    private float getPitch(RandomSource random) {
        return pitchProvider != null ? pitchProvider.apply(random) :
                maxPitch < 0 ? minPitch : ModUtils.floatInRange(minPitch, maxPitch, random);
    }

    public SoundHelper copy() {
        SoundHelper copy = new SoundHelper(this.sound);
        copy.distanceDelay = this.distanceDelay;
        copy.minPitch = this.minPitch;
        copy.maxPitch = this.maxPitch;
        copy.pitchProvider = this.pitchProvider;
        copy.volume = this.volume;
        copy.source = this.source;
        copy.emitter = this.emitter;
        copy.boundEntity = this.boundEntity;
        copy.predicted = this.predicted;
        copy.predictingEntity = this.predictingEntity;
        copy.side = this.side;
        copy.seed = this.seed;
        copy.pos = this.pos;
        return copy;
    }


    public void playForClient() {
        ModUtils.MC.getLevel()
                .playPlayerSound(sound, source, volume,
                        getPitch(ModUtils.MC.getLevel().getRandom()));
    }

    private enum Side {
        BOTH, SERVER, CLIENT;

        private boolean includes(Level level) {
            return this == BOTH || (this == CLIENT) == level.isClientSide();
        }
    }

    private static class ClientPlayback {
        private static void playSeeded(SoundHelper helper, Level level, float pitch) {
            helper.playSeeded(level, ModUtils.MC.getPlayer(), pitch);
        }
    }
}
