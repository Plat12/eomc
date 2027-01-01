package net.plat12.essenceofminecraft.util.misc;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;
import net.plat12.essenceofminecraft.block.blocks.functional.FireflyJarBlock.FireflyVariant;

public record FireflySwarm(int id, long seed, Vec3 home, FireflyVariant variant, int count, float spread, long startTime) {
    public static final int MAX_LIFETIME = 1200;

    public static final StreamCodec<RegistryFriendlyByteBuf, FireflySwarm> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, FireflySwarm::id,
            ByteBufCodecs.LONG, FireflySwarm::seed,
            Vec3.STREAM_CODEC, FireflySwarm::home,
            NeoForgeStreamCodecs.enumCodec(FireflyVariant.class), FireflySwarm::variant,
            ByteBufCodecs.VAR_INT, FireflySwarm::count,
            ByteBufCodecs.FLOAT, FireflySwarm::spread,
            ByteBufCodecs.LONG, FireflySwarm::startTime,
            FireflySwarm::new
    );
}
