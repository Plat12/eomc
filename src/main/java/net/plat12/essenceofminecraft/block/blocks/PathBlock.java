package net.plat12.essenceofminecraft.block.blocks;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import static net.plat12.essenceofminecraft.util.ModUtils.PATH_SPEED;

public class PathBlock extends net.minecraft.world.level.block.PathBlock {
    private final Block resultBlock;

    public PathBlock(BlockBehaviour.Properties properties, Block resultBlock) {
        super(resultBlock, properties);
        this.resultBlock = resultBlock;
    }

    @Override
    public float getSpeedFactor() {
        return PATH_SPEED;
    }

    public Block getResultBlock() {
        return this.resultBlock;
    }
}
