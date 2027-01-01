package net.plat12.essenceofminecraft.block.entity.entities.termite;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.plat12.essenceofminecraft.block.entity.entities.abstracts.IdentifiableBlockEntity;

public class QueenMoundBlockEntity extends IdentifiableBlockEntity {
    public QueenMoundBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }
}
