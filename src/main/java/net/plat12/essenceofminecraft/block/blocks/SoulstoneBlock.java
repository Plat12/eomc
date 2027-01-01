package net.plat12.essenceofminecraft.block.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoulFireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;

public class SoulstoneBlock extends Block {
    public static final BooleanProperty ACTIVE = BlockStateProperties.POWERED;
    public static final BooleanProperty TRIGGERED = BlockStateProperties.TRIGGERED;


    public SoulstoneBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(ACTIVE, false).setValue(TRIGGERED, false));

    }


    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ACTIVE);
        builder.add(TRIGGERED);
    }


    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block blockIn, Orientation fromPos, boolean isMoving) {
        int iceCount = 0;
        for (Direction direction : Direction.values()) {
            BlockState checkBlock = level.getBlockState(pos.relative(direction));
            if (checkBlock.is(BlockTags.ICE)) {
                iceCount++;
                if (iceCount == 2) break;
            }
        }

        if (iceCount == 2 && !state.getValue(TRIGGERED)) {
            level.setBlockAndUpdate(pos, state.setValue(TRIGGERED, true));
            level.scheduleTick(pos, this, 3);
            return;
        }
        Block belowBlock = level.getBlockState(pos.below()).getBlock();
        boolean hasFire = belowBlock instanceof BaseFireBlock;
        if (state.getValue(ACTIVE) && !hasFire) {
            level.scheduleTick(pos, this, 10);
        } else if (hasFire) {
            level.setBlockAndUpdate(pos, state.setValue(ACTIVE, true));
        }

        super.neighborChanged(state, level, pos, blockIn, fromPos, isMoving);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(TRIGGERED)) {
            for (Direction dir : Direction.values()) {
                BlockPos neighborPos = pos.relative(dir);
                BlockState neighborState = level.getBlockState(neighborPos);
                if (neighborState.is(this) && !neighborState.getValue(TRIGGERED) && !neighborState.getValue(ACTIVE)) {
                    level.setBlockAndUpdate(neighborPos, neighborState.setValue(TRIGGERED, true));
                    level.scheduleTick(neighborPos, this, 5);
                }
            }
            SoundHelper.sound(ModSounds.SOULSTONE_CRUMBLE).at(pos).withPitch(0.3f, 0.7f).play(level);
            level.destroyBlock(pos, false);
        } else if (level.getBlockState(pos.below()).getBlock() instanceof BaseFireBlock) {
            return;
        } else {
            level.setBlockAndUpdate(pos, state.setValue(ACTIVE, false));

        }
        if (level.getBlockState(pos.above()).getBlock() instanceof SoulFireBlock) {
            level.removeBlock(pos.above(), false);
        }
    }


}
