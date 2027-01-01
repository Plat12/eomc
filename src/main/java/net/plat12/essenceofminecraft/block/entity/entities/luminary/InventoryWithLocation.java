package net.plat12.essenceofminecraft.block.entity.entities.luminary;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static net.plat12.essenceofminecraft.util.ModUtils.pairCodec;

public record InventoryWithLocation(ResourceHandler<ItemResource> inventory, BlockPos pos, Direction direction) {

    public static final Codec<Pair<BlockPos, Direction>> PAIR_CODEC = pairCodec(BlockPos.CODEC, Direction.CODEC);

    public static List<InventoryWithLocation> create(Level level, BlockPos pos) {
        Map<ResourceHandler<ItemResource>, InventoryWithLocation> result = new IdentityHashMap<>();
        for (Direction direction : Direction.values()) {
            ResourceHandler<ItemResource> inventory =
                    level.getCapability(Capabilities.Item.BLOCK, pos, direction);
            if (inventory != null && !result.containsKey(inventory)) {
                result.put(inventory, new InventoryWithLocation(inventory, pos, direction));
            }
        }
        return List.copyOf(result.values());
    }

    public static Optional<InventoryWithLocation> fromPair(Level level, Pair<BlockPos, Direction> pair) {
        BlockPos pos = pair.getFirst();
        Direction direction = pair.getSecond();
        ResourceHandler<ItemResource> inventory = level.getCapability(Capabilities.Item.BLOCK, pos, direction);
        return inventory != null ? Optional.of(new InventoryWithLocation(inventory, pos, direction)) : Optional.empty();
    }

    public Pair<BlockPos, Direction> toPair() {
        return Pair.of(pos, direction);
    }

}
