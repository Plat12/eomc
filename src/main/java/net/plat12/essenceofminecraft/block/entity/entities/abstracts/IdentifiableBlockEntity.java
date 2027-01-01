package net.plat12.essenceofminecraft.block.entity.entities.abstracts;

import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.UUID;

public abstract class IdentifiableBlockEntity extends ExtendedBlockEntity {
    protected UUID id = UUID.randomUUID();

    public IdentifiableBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }

    public UUID getId() {
        return id;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("uuid", UUIDUtil.CODEC, id);

    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        id = input.read("uuid", UUIDUtil.CODEC).orElseGet(UUID::randomUUID);
    }
}
