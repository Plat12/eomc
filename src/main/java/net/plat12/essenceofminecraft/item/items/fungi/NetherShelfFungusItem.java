package net.plat12.essenceofminecraft.item.items.fungi;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.plat12.essenceofminecraft.block.blocks.fungi.NetherShelfFungusBlock;

public abstract class NetherShelfFungusItem extends AbstractShelfFungusItem {

    public NetherShelfFungusItem(Properties properties) {
        super(properties);
    }

    public BooleanProperty getShelf(double hitY) {
        return hitY >= 0.5 ? NetherShelfFungusBlock.TOP : NetherShelfFungusBlock.BOTTOM;
    }

    @Override
    public BlockState getDefaultPlacementState() {
        return getFungusBlock().defaultBlockState().setValue(NetherShelfFungusBlock.TOP, false);
    }
}