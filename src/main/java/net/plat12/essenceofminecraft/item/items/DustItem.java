package net.plat12.essenceofminecraft.item.items;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.plat12.essenceofminecraft.block.blocks.AbstractDustBlock;
import net.plat12.essenceofminecraft.sound.SoundHelper;

public abstract class DustItem extends Item {

    public final int amount;

    public DustItem(Properties properties, int amount) {
        super(properties);
        this.amount = amount;
    }

    protected abstract Block getDustBlock();

    protected abstract SoundEvent getPlaceSound();

    protected abstract boolean canPlaceOnFace(Direction face);

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction clickedFace = context.getClickedFace();

        if (!canPlaceOnFace(clickedFace)) {
            return InteractionResult.PASS;
        }

        BlockPos placementPos = pos.relative(clickedFace);
        BlockState dustState = getDustBlock().defaultBlockState()
                .setValue(AbstractDustBlock.LEVEL, amount)
                .setValue(AbstractDustBlock.WATERLOGGED, AbstractDustBlock.isWaterSource(level, placementPos));

        if (level.getBlockState(placementPos).canBeReplaced(new BlockPlaceContext(context))
                && dustState.canSurvive(level, placementPos)) {

            SoundHelper.sound(getPlaceSound()).at(placementPos).withPitch(0.8f, 1.2f).serverOnly().play(level);
            level.setBlockAndUpdate(placementPos, dustState);
            context.getItemInHand().shrink(1);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.FAIL;
    }
}
