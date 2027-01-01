package net.plat12.essenceofminecraft.item.items.fungi;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.plat12.essenceofminecraft.block.blocks.fungi.AbstractShelfFungusBlock;
import net.plat12.essenceofminecraft.sound.SoundHelper;

public abstract class AbstractShelfFungusItem extends Item {
    public AbstractShelfFungusItem(Properties properties) {
        super(properties);
    }

    public abstract Block getFungusBlock();

    public abstract BlockState getDefaultPlacementState();

    public abstract BooleanProperty getShelf(double hitY);

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction clickedFace = context.getClickedFace();
        if (clickedFace.getAxis().isVertical()) {
            return InteractionResult.PASS;
        }
        BlockPos placementPos = pos.relative(clickedFace);
        BlockState state = level.getBlockState(placementPos);
        BooleanProperty shelf = getShelf(context.getClickLocation().y - pos.getY());


        if (state.getBlock() == getFungusBlock()) {
            BlockState newState = state.setValue(shelf, true);
            if (!state.getValue(shelf) && newState.canSurvive(level, placementPos)) {
                level.setBlock(placementPos, newState, 2);
                playPlaceSound(context, level, placementPos);
                context.getItemInHand().shrink(1);
                return InteractionResult.SUCCESS;
            }
        } else {
            BlockState newState = getDefaultPlacementState().setValue(AbstractShelfFungusBlock.FACING, clickedFace)
                    .setValue(shelf, true);
            if (level.getBlockState(placementPos).canBeReplaced() && newState.canSurvive(level, placementPos)) {
                playPlaceSound(context, level, placementPos);
                level.setBlock(placementPos, newState, 2);
                context.getItemInHand().shrink(1);
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.FAIL;
    }


    protected void playPlaceSound(UseOnContext context, Level level, BlockPos placementPos) {
        SoundHelper.sound(getFungusBlock().defaultBlockState().getSounds(level, placementPos, context.getPlayer()).placeSound())
                .at(placementPos).withPitch(0.8f, 1.2f).serverOnly().play(level);
    }
}
