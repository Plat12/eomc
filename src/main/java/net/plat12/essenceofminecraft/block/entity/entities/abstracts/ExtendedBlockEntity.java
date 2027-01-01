package net.plat12.essenceofminecraft.block.entity.entities.abstracts;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.data.gen.advancement.ModAdvancements;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.ModUtils;

import java.util.Objects;
import java.util.function.Predicate;
import java.util.function.Supplier;

public abstract class ExtendedBlockEntity extends BlockEntity {
    protected final RandomSource random = RandomSource.create(worldPosition.asLong());

    public ExtendedBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }

    public static void playSound(BlockEntity be, SoundEvent sound, float volume, float pitch) {
        if (be.getLevel().isClientSide()) return;
        SoundHelper.sound(sound).at(be.getBlockPos()).withVolume(volume).withPitch(pitch)
                .play(be.getLevel(), be instanceof ExtendedBlockEntity ebe ? ebe.random : be.getLevel().getRandom());
    }

    public static void playSound(BlockEntity be, SoundEvent sound) {
        if (be.getLevel().isClientSide()) return;
        SoundHelper.sound(sound).at(be.getBlockPos()).play(be.getLevel(), be instanceof ExtendedBlockEntity sbe
                ? sbe.random : be.getLevel().getRandom());

    }


    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
        saveAdditional(output);
        return output.buildResult();
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection net, ValueInput input) {
        super.onDataPacket(net, input);
        loadAdditional(input);
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (level != null) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, 3);
        }
    }

    public void setChangedNoBlockUpdate() {
        super.setChanged();
    }


    public void playSound(SoundEvent sound, float volume, float pitch) {
        playSound(this, sound, volume, pitch);
    }

    public void playSound(Supplier<SoundEvent> sound, float volume, float pitch) {
        playSound(sound.get(), volume, pitch);
    }

    public void playSound(SoundEvent sound) {
        playSound(this, sound);
    }

    public void playSoundAt(SoundEvent sound, Vec3 location) {
        SoundHelper.sound(sound).at(location).withPitch(0.8f, 1.2f).serverOnly().play(level, random);

    }

    public void playSound(Supplier<SoundEvent> sound) {
        playSound(sound.get());
    }

    public void loadChunks(int radiusInBlocks) {
        ModUtils.loadChunks(level, worldPosition, radiusInBlocks);
    }


    public void grantCriteriaInRange(double range, Predicate<ServerPlayer> test, String... criteria) {
        if (level instanceof ServerLevel serverLevel) {
            ModAdvancements.grantCriteriaInRange(worldPosition, serverLevel, range, test, criteria);
        }
    }

    public void grantCriteriaInRange(double range, String... criteria) {
        if (level instanceof ServerLevel serverLevel) {
            ModAdvancements.grantCriteriaInRange(worldPosition, serverLevel, range, criteria);
        }
    }

    public void grantVanillaAdvancementsInRange(double range, Predicate<ServerPlayer> test, String... advancementIds) {
        if (level instanceof ServerLevel serverLevel) {
            ModAdvancements.grantVanillaAdvancementsInRange(worldPosition, serverLevel, range, test, advancementIds);
        }
    }


    public void grantVanillaAdvancementsInRange(double range, String... advancementIds) {
        if (level instanceof ServerLevel serverLevel) {
            ModAdvancements.grantVanillaAdvancementsInRange(worldPosition, serverLevel, range, advancementIds);
        }
    }

    public int comparatorOutput(BlockState state, Level level, BlockPos pos, Direction direction) {
        return 0;
    }


    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof ExtendedBlockEntity other && other.getClass() == this.getClass())) return false;
        return worldPosition.equals(other.worldPosition) &&
                Objects.equals(level == null ? null : level.dimension(),
                        other.level == null ? null : other.level.dimension());
    }

    @Override
    public int hashCode() {
        return Objects.hash(worldPosition, level == null ? null : level.dimension().toString());
    }


}
