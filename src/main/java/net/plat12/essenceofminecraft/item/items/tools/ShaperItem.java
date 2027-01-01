package net.plat12.essenceofminecraft.item.items.tools;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.plat12.essenceofminecraft.data.gen.advancement.ModAdvancements;
import net.plat12.essenceofminecraft.data.gen.datamap.ModDataMaps;

public class ShaperItem extends Item {
    public ShaperItem(Properties properties) {
        super(properties.durability(2048));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        BlockPos clickedPos = context.getClickedPos();
        Level level = context.getLevel();
        BlockState originalState = level.getBlockState(clickedPos);
        if (!(ModDataMaps.getShaperConversion(originalState) instanceof Block block)) return InteractionResult.CONSUME;
        level.removeBlock(clickedPos, false);
        BlockState stateToPlace = block.getStateForPlacement(new BlockPlaceContext(context));
        level.setBlock(clickedPos, originalState, Block.UPDATE_NONE);
        if (stateToPlace == null) return InteractionResult.CONSUME;
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        level.destroyBlock(clickedPos, false);
        level.setBlockAndUpdate(clickedPos, stateToPlace);
        if (context.getPlayer() instanceof Player player) {
            context.getItemInHand().hurtAndBreak(1, player, context.getHand());
            if (player instanceof ServerPlayer serverPlayer) {
                ModAdvancements.grantCriterion(serverPlayer, "use_shaper");
            }
        }
        return InteractionResult.SUCCESS;
    }
}
