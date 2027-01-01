package net.plat12.essenceofminecraft.block.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.block.blocks.interfaces.IRiddledBlock;

public class RiddledLogBlock extends RotatedPillarBlock implements IRiddledBlock {

    private final boolean isWaxed;

    public RiddledLogBlock(Properties properties, boolean isWaxed) {
        super(properties);
        this.isWaxed = isWaxed;
        this.registerDefaultState(this.defaultBlockState().setValue(AGE, 0).setValue(PERSISTENT, isWaxed));
    }


    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        ICreateBlockStateDefinition(builder);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return IIsRandomlyTicking(state);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        IRandomTick(state, level, pos, random);
        super.randomTick(state, level, pos, random);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        IOnPlace(state, level, pos, oldState, movedByPiston);
    }

    @Override
    public int getBurnOdds(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return IGetFlammability();
    }

    @Override
    public int getIgniteOdds(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return IGetFireSpreadSpeed();
    }

    @Override
    protected InteractionResult useItemOn(ItemStack p_316304_, BlockState p_316362_, Level p_316459_, BlockPos p_316366_, Player p_316132_, InteractionHand p_316595_, BlockHitResult p_316140_) {
        return IUseItemOn(p_316304_, p_316362_, p_316459_, p_316366_, p_316132_, p_316595_, p_316140_);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        IStepOn(level, pos, state, entity);
    }

    @Override
    public boolean isWaxed() {
        return isWaxed;
    }

    @Override
    public Block getUnwaxed() {
        return ModBlocks.RIDDLED_LOG.get();
    }

    @Override
    public Block getWaxed() {
        return ModBlocks.WAXED_RIDDLED_LOG.get();
    }
}
