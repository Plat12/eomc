package net.plat12.essenceofminecraft.item.items;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.block.blocks.functional.FireflyJarBlock;
import net.plat12.essenceofminecraft.sound.SoundHelper;

public class FireflyJarItem extends Item {

    public final FireflyJarBlock.FireflyVariant variant;

    public FireflyJarItem(Properties properties, FireflyJarBlock.FireflyVariant variant) {
        super(properties);
        this.variant = variant;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction clickedFace = context.getClickedFace();

        if (!(clickedFace.getAxis().isVertical())) {
            return InteractionResult.PASS;
        }

        BlockPos placementPos = pos.relative(clickedFace);
        BlockState fireflyJarState = ModBlocks.FIREFLY_JAR.get().defaultBlockState()
                .setValue(FireflyJarBlock.VARIANT, variant);

        if (level.getBlockState(placementPos).canBeReplaced(new BlockPlaceContext(context))
                && level.getFluidState(placementPos).isEmpty()
                && fireflyJarState.canSurvive(level, placementPos)) {

            SoundHelper.sound(SoundEvents.GLASS.placeSound().orElseThrow().value()).at(placementPos).withPitch(0.8f, 1.2f).serverOnly().play(level);
            level.setBlockAndUpdate(placementPos, fireflyJarState);
            context.getItemInHand().consume(1, context.getPlayer());
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.FAIL;
    }

}