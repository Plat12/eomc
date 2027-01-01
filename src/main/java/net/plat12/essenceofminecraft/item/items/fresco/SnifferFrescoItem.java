package net.plat12.essenceofminecraft.item.items.fresco;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.block.blocks.fresco.SnifferFrescoBlock;


public class SnifferFrescoItem extends AbstractFrescoItem {

    public SnifferFrescoItem(Properties properties, int piece) {
        super(properties, piece);
    }

    @Override
    protected Block getFrescoBlock() {
        return ModBlocks.SNIFFER_FRESCO.get();
    }

    @Override
    protected String getTooltipTranslationKey() {
        return "tooltip.essenceofminecraft.sniffer_fresco";
    }

    @Override
    protected IntegerProperty getPieceProperty() {
        return SnifferFrescoBlock.PIECE;
    }


}
