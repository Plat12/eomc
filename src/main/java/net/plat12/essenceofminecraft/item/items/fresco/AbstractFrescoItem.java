package net.plat12.essenceofminecraft.item.items.fresco;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.plat12.essenceofminecraft.block.blocks.fresco.AbstractFrescoBlock;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;

import java.util.function.Consumer;


public abstract class AbstractFrescoItem extends Item {

    public final int piece;

    public AbstractFrescoItem(Properties properties, int piece) {
        super(properties);
        this.piece = piece;
    }

    protected abstract Block getFrescoBlock();

    protected abstract String getTooltipTranslationKey();

    protected abstract IntegerProperty getPieceProperty();

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction clickedFace = context.getClickedFace();
        int rotation = 0;
        if (clickedFace.getAxis().isVertical()) {
            rotation = switch (context.getHorizontalDirection()) {
                case EAST -> 1;
                case SOUTH -> 2;
                case WEST -> 3;
                default -> 0;
            };
        }
        BlockPos placementPos = pos.relative(clickedFace);
        BlockState frescoState = getFrescoBlock().defaultBlockState()
                .setValue(AbstractFrescoBlock.FACING, clickedFace.getOpposite())
                .setValue(getPieceProperty(), piece)
                .setValue(AbstractFrescoBlock.ROTATION4, rotation);

        if (level.getBlockState(placementPos).canBeReplaced(new BlockPlaceContext(context))
                && frescoState.canSurvive(level, placementPos)) {

            SoundHelper.sound(ModSounds.FRESCO_PLACE).at(placementPos).withPitch(0.8f, 1.2f).serverOnly()
                    .play(level);
            level.setBlockAndUpdate(placementPos, frescoState);
            if (getFrescoBlock() instanceof AbstractFrescoBlock frescoBlock) {
                frescoBlock.grantCriterionIfComplete(level, placementPos, frescoState, context.getPlayer());
            }
            context.getItemInHand().shrink(1);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.FAIL;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        tooltipComponents.accept(Component.translatable(getTooltipTranslationKey() + "_piece_" + piece)
                .withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
    }
}
