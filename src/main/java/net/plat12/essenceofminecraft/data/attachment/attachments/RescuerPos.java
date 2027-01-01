package net.plat12.essenceofminecraft.data.attachment.attachments;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.plat12.essenceofminecraft.data.attachment.ModDataAttachments;

import java.util.Optional;

public record RescuerPos(GlobalPos value) {
    public static final RescuerPos NULL = new RescuerPos(null);
    public static final Codec<RescuerPos> CODEC =
            GlobalPos.CODEC.optionalFieldOf("value")
                    .xmap(
                            opt -> opt.map(RescuerPos::new).orElse(NULL),
                            rp -> rp.isNull() ? Optional.empty() : Optional.of(rp.value())
                    )
                    .codec();

    public static final StreamCodec<ByteBuf, RescuerPos> STREAM_CODEC =
            ByteBufCodecs.optional(GlobalPos.STREAM_CODEC)
                    .map(
                            opt -> opt.map(RescuerPos::new).orElse(NULL),
                            rp -> rp.isNull() ? Optional.empty() : Optional.of(rp.value())
                    );

    public static Optional<GlobalPos> get(Player player) {
        RescuerPos pos = player.getData(ModDataAttachments.RESCUER_POSITION);
        return pos.isNull() ? Optional.empty() : Optional.of(pos.value);
    }

    public static void set(Player player, BlockPos pos, Level level) {
        player.setData(ModDataAttachments.RESCUER_POSITION, new RescuerPos(GlobalPos.of(level.dimension(), pos)));
    }

    public static void remove(Player player) {
        player.removeData(ModDataAttachments.RESCUER_POSITION);
    }

    public static boolean matches(Player player, BlockPos pos, ResourceKey<Level> dimension) {
        return get(player).map(p -> p.pos().equals(pos) && p.dimension().equals(dimension)).orElse(false);
    }

    public static boolean has(Player player) {
        return !player.getData(ModDataAttachments.RESCUER_POSITION).isNull();
    }

    public boolean isNull() {
        return this == NULL || value == null;
    }


}
