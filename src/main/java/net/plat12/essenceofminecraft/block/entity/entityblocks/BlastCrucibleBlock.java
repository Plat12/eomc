package net.plat12.essenceofminecraft.block.entity.entityblocks;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.plat12.essenceofminecraft.block.entity.entities.blast.BlastCrucibleBlockEntity;
import net.plat12.essenceofminecraft.sound.ModSounds;
import org.jetbrains.annotations.Nullable;

public class BlastCrucibleBlock extends ExtendedEntityBlock {

    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    public static final BooleanProperty HOT = BooleanProperty.create("hot");



    public BlastCrucibleBlock(Properties p_49224_) {
        super(p_49224_);
        this.registerDefaultState(this.defaultBlockState().setValue(OPEN, false).setValue(HOT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(OPEN, HOT));
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!(level.getBlockEntity(pos) instanceof BlastCrucibleBlockEntity be && be.shouldStayHot())) {
            level.setBlockAndUpdate(pos, state.setValue(HOT, false));
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (state.getValue(HOT)) {
            BlastCoreBlock.emitSmoke(10, level, pos, random);
        }
    }

    @SuppressWarnings("unchecked")
    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        return (BlockEntityTicker<T>) BlastCrucibleBlockEntity.getTicker();
    }


    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof BlastCrucibleBlockEntity be))
            return InteractionResult.CONSUME;
        if (be.openMenu(player, pos)) {
            if (level.getRandom().nextDouble() < 0.0001) {
                be.playSound(ModSounds.CRUCIBLE_OPEN_JOKE);
            } else {
                be.playSound(ModSounds.CRUCIBLE_OPEN);
            }
            level.setBlockAndUpdate(pos, state.setValue(OPEN, true));
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.CONSUME;
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return state.getValue(HOT);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        if (state.getValue(HOT)) {
            entity.hurt(level.damageSources().hotFloor(), 1.0F);
        }
    }


    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new BlastCrucibleBlockEntity(blockPos, blockState);
    }
}
