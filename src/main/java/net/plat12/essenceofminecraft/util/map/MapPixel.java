package net.plat12.essenceofminecraft.util.map;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public record MapPixel(BlockState state, Holder<Biome> biome) {
    public static final Codec<MapPixel> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BlockState.CODEC.fieldOf("state").forGetter(MapPixel::state),
            Biome.CODEC.fieldOf("biome").forGetter(MapPixel::biome)
    ).apply(instance, MapPixel::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, MapPixel> STREAM_CODEC = StreamCodec.composite(
            Block.BLOCK_STATE_REGISTRY_STREAM_CODEC, MapPixel::state,
            ByteBufCodecs.holderRegistry(Registries.BIOME), MapPixel::biome,
            MapPixel::new
    );
}
