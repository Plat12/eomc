package net.plat12.essenceofminecraft.block.blocks.fresco;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.plat12.essenceofminecraft.item.ModItems;

public class CreakingFrescoBlock extends AbstractFrescoBlock {
    public static final IntegerProperty PIECE = IntegerProperty.create("piece", 0, 15);

    public CreakingFrescoBlock(Properties properties) {
        super(properties, PIECE, 4);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(PIECE);
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean flag, Player player) {
        int piece = state.getValue(PIECE);
        Item pieceItem = null;
        switch (piece) {
            case 0 -> pieceItem = ModItems.CREAKING_FRESCO_PIECE_0.get();
            case 1 -> pieceItem = ModItems.CREAKING_FRESCO_PIECE_1.get();
            case 2 -> pieceItem = ModItems.CREAKING_FRESCO_PIECE_2.get();
            case 3 -> pieceItem = ModItems.CREAKING_FRESCO_PIECE_3.get();
            case 4 -> pieceItem = ModItems.CREAKING_FRESCO_PIECE_4.get();
            case 5 -> pieceItem = ModItems.CREAKING_FRESCO_PIECE_5.get();
            case 6 -> pieceItem = ModItems.CREAKING_FRESCO_PIECE_6.get();
            case 7 -> pieceItem = ModItems.CREAKING_FRESCO_PIECE_7.get();
            case 8 -> pieceItem = ModItems.CREAKING_FRESCO_PIECE_8.get();
            case 9 -> pieceItem = ModItems.CREAKING_FRESCO_PIECE_9.get();
            case 10 -> pieceItem = ModItems.CREAKING_FRESCO_PIECE_10.get();
            case 11 -> pieceItem = ModItems.CREAKING_FRESCO_PIECE_11.get();
            case 12 -> pieceItem = ModItems.CREAKING_FRESCO_PIECE_12.get();
            case 13 -> pieceItem = ModItems.CREAKING_FRESCO_PIECE_13.get();
            case 14 -> pieceItem = ModItems.CREAKING_FRESCO_PIECE_14.get();
            case 15 -> pieceItem = ModItems.CREAKING_FRESCO_PIECE_15.get();
        }
        assert pieceItem != null;
        return new ItemStack(pieceItem);
    }
}
