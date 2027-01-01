package net.plat12.essenceofminecraft.block.entity.entities.luminary;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.data.gen.advancement.ModAdvancements;
import net.plat12.essenceofminecraft.util.ModUtils;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public record LuminaryDelivery(UUID id, UUID playerId, LuminaryData senderData, ItemStack stack) {

    public static final Codec<LuminaryDelivery> CODEC = RecordCodecBuilder.create(i -> i.group(
            UUIDUtil.CODEC.fieldOf("id").forGetter(LuminaryDelivery::id),
            UUIDUtil.CODEC.fieldOf("playerId").forGetter(LuminaryDelivery::playerId),
            LuminaryData.CODEC.fieldOf("senderData").forGetter(LuminaryDelivery::senderData),
            ItemStack.CODEC.fieldOf("stack").forGetter(LuminaryDelivery::stack)
    ).apply(i, LuminaryDelivery::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, LuminaryDelivery> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, LuminaryDelivery::id,
            UUIDUtil.STREAM_CODEC, LuminaryDelivery::playerId,
            LuminaryData.STREAM_CODEC, LuminaryDelivery::senderData,
            ItemStack.STREAM_CODEC, LuminaryDelivery::stack,
            LuminaryDelivery::new
    );

    public Optional<Vec3> targetPos(Level level) {
        return target(level).map(p -> {
            Vec3 pos = p.position();
            return pos.add(0, (p.getEyeY() - pos.y) / 2, 0);
        });
    }

    public Optional<Player> target(Level level) {
        return Optional.ofNullable(level.getPlayerByUUID(playerId));
    }

    public void deliver(Level level) {
        target(level).ifPresent(p -> {
            if (p instanceof ServerPlayer player) {
                ModAdvancements.grantCriterion(player, "use_luminary");
            }
            ModUtils.giveOrDrop(p, stack);
        });

    }

    public boolean isStillNeeded(Level level, int otherInFlight) {
        return target(level).map(p -> {
            int totalHeld = p.getInventory().getNonEquipmentItems().stream()
                    .filter(s -> ItemStack.isSameItemSameComponents(s, stack))
                    .mapToInt(ItemStack::getCount)
                    .sum();
            return (totalHeld + otherInFlight) < stack.getMaxStackSize();
        }).orElse(false);
    }

    public LuminaryDelivery withStack(ItemStack newStack) {
        return new LuminaryDelivery(id, playerId, senderData, newStack);
    }


    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        return Objects.equals(id, ((LuminaryDelivery) o).id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}