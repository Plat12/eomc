package net.plat12.essenceofminecraft.item.items.tools;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.block.blocks.ChalkBlock;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;

public class ChalkItem extends Item {
    private final boolean isGlowing;

    public ChalkItem(Properties properties, boolean isGlowing) {
        super(properties);
        this.isGlowing = isGlowing;
    }

    public static int getRotation(double hitX, double hitY) {
        int[][] rotations = {
                {1, 0, 7},
                {2, 0, 6},
                {3, 4, 5}
        };
        int xIndex = hitX < 0.33 ? 0 : hitX > 0.66 ? 2 : 1;
        int yIndex = hitY < 0.33 ? 0 : hitY > 0.66 ? 2 : 1;
        return rotations[xIndex][yIndex];
    }

    public static int getRotation(Vec3 clickLocation, BlockPos pos, Direction clickedFace) {
        double hitX = clickLocation.x - pos.getX();
        double hitY = clickLocation.y - pos.getY();
        double hitZ = clickLocation.z - pos.getZ();

        return switch (clickedFace) {
            case NORTH -> getRotation(hitX, hitY);
            case SOUTH -> getRotation(1 - hitX, hitY);
            case EAST -> getRotation(hitZ, hitY);
            case WEST -> getRotation(1 - hitZ, hitY);
            case UP -> getRotation(1 - hitX, 1 - hitZ);
            case DOWN -> getRotation(1 - hitX, hitZ);
        };
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction clickedFace = context.getClickedFace();
        BlockPos placementPos = pos.relative(clickedFace);


        int rotation = getRotation(context.getClickLocation(), pos, clickedFace);

        BlockState chalkBlockState = ModBlocks.CHALK_MARKING.get().defaultBlockState()
                .setValue(ChalkBlock.FACING, clickedFace.getOpposite())
                .setValue(ChalkBlock.ROTATION, rotation)
                .setValue(ChalkBlock.GLOWING, isGlowing);

        BlockPlaceContext blockPlaceContext = new BlockPlaceContext(context);

        if (level.getBlockState(placementPos).canBeReplaced(blockPlaceContext)) {
            if (chalkBlockState.canSurvive(level, placementPos)) {
                SoundHelper.sound(ModSounds.CHALK_WRITE).at(placementPos).withPitch(0.8f, 1.2f).serverOnly()
                        .play(level);
                level.setBlockAndUpdate(placementPos, chalkBlockState);
                context.getItemInHand().hurtAndBreak(2, context.getPlayer(), context.getHand());
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.FAIL;
    }


}

