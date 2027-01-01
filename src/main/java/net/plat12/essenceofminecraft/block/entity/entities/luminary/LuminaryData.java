package net.plat12.essenceofminecraft.block.entity.entities.luminary;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.StreamCodec;

import java.util.UUID;

public record LuminaryData(UUID id, BlockPos position) {
    public static final Codec<LuminaryData> CODEC = RecordCodecBuilder.create(i -> i.group(
            UUIDUtil.CODEC.fieldOf("id").forGetter(LuminaryData::id),
            BlockPos.CODEC.fieldOf("position").forGetter(LuminaryData::position)
    ).apply(i, LuminaryData::new));

    public static final StreamCodec<ByteBuf, LuminaryData> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, LuminaryData::id,
            BlockPos.STREAM_CODEC, LuminaryData::position,
            LuminaryData::new
    );

    public static LuminaryData of(LuminaryBlockEntity luminary) {
        return new LuminaryData(luminary.getId(), luminary.getBlockPos());
    }
}
