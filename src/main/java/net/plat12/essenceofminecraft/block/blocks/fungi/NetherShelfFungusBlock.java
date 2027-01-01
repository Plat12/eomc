package net.plat12.essenceofminecraft.block.blocks.fungi;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.Fluid;

public abstract class NetherShelfFungusBlock extends AbstractShelfFungusBlock {

    public static final BooleanProperty TOP = BooleanProperty.create("top");
    public static final BooleanProperty BOTTOM = BooleanProperty.create("bottom");

    public NetherShelfFungusBlock(Properties properties) {
        super(properties.lightLevel(NetherShelfFungusBlock::getLightLevel).sound(BlockSoundSets.FUNGUS));
        this.registerDefaultState(this.defaultBlockState().setValue(TOP, true).setValue(BOTTOM, false).setValue(FACING, Direction.NORTH));
    }

    public static int getLightLevel(BlockState state) {
        int bottomLight = state.getValue(BOTTOM) ? 6 : 0;
        int topLight = state.getValue(TOP) ? 6 : 0;
        return bottomLight + topLight;
    }

    @Override
    protected boolean canBeReplaced(BlockState state, Fluid fluid) {
        return !state.getValue(TOP) && !state.getValue(BOTTOM);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING, TOP, BOTTOM));
    }

    public void placeRandom(Level level, BlockPos pos, Direction facing) {
        BlockState state = this.defaultBlockState().setValue(FACING, facing);

        boolean topSelected = level.getRandom().nextBoolean();
        boolean bottomSelected = level.getRandom().nextBoolean();

        if (!topSelected && !bottomSelected) {
            if (level.getRandom().nextBoolean()) {
                topSelected = true;
            } else {
                bottomSelected = true;
            }
        }

        state = state.setValue(TOP, topSelected)
                .setValue(BOTTOM, bottomSelected);

        level.setBlockAndUpdate(pos, state);
    }
}
