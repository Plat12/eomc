package net.plat12.essenceofminecraft.block.entity.entities;

import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.Redstone;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.plat12.essenceofminecraft.block.entity.ModBlockEntities;
import net.plat12.essenceofminecraft.block.entity.entities.abstracts.ExtendedBlockEntity;
import net.plat12.essenceofminecraft.block.entity.entityblocks.FilterBlock;
import net.plat12.essenceofminecraft.sound.ModSounds;

import java.util.List;

public class FilterBlockEntity extends ExtendedBlockEntity {

    private static final Codec<List<Item>> ITEMS_CODEC = BuiltInRegistries.ITEM.byNameCodec().listOf();

    private ReferenceOpenHashSet<Item> filteredItems = new ReferenceOpenHashSet<>();
    private boolean dirty = true;

    public FilterBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.FILTER.get(), pos, blockState);
    }

    public static BlockEntityTicker<FilterBlockEntity> getTicker() {
        return FilterBlockEntity::tick;
    }

    private static void tick(Level level, BlockPos pos, BlockState state, FilterBlockEntity be) {
        if (be.dirty) {
            be.dirty = false;
            be.updateFilteredItems();
        }

        boolean shouldOpen = level.getEntitiesOfClass(ItemEntity.class, new AABB(pos)).stream()
                .anyMatch(entity -> be.canPassThrough(entity, state));
        if (shouldOpen != state.getValue(FilterBlock.OPEN)) {
            level.setBlockAndUpdate(pos, state.setValue(FilterBlock.OPEN, shouldOpen));
            be.playSound(shouldOpen ? ModSounds.FILTER_OPEN : ModSounds.FILTER_CLOSE, 1.0f, 1.0f);
        }
    }

    public void markDirty() {
        dirty = true;
    }

    public boolean canPassThrough(ItemEntity entity, BlockState state) {
        return state.getValue(FilterBlock.INVERTED) != filteredItems.contains(entity.getItem().getItem());
    }

    private void updateFilteredItems() {
        ReferenceOpenHashSet<Item> found = new ReferenceOpenHashSet<>();
        for (Direction facing : Direction.values()) {
            BlockPos neighborPos = worldPosition.relative(facing);
            ResourceHandler<ItemResource> handler = level.getCapability(Capabilities.Item.BLOCK, neighborPos,
                    level.getBlockState(neighborPos), level.getBlockEntity(neighborPos), facing.getOpposite());
            if (handler == null) continue;
            for (int i = 0; i < handler.size(); i++) {
                ItemResource resource = handler.getResource(i);
                if (!resource.isEmpty()) {
                    found.add(resource.getItem());
                }
            }
        }
        if (!found.equals(filteredItems)) {
            filteredItems = found;
            setChanged();
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("filteredItems", ITEMS_CODEC, List.copyOf(filteredItems));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        filteredItems = new ReferenceOpenHashSet<>(input.read("filteredItems", ITEMS_CODEC).orElse(List.of()));
    }

    @Override
    public int comparatorOutput(BlockState state, Level level, BlockPos pos, Direction direction) {
        return Math.min(filteredItems.size(), Redstone.SIGNAL_MAX);
    }
}
