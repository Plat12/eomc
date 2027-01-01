package net.plat12.essenceofminecraft.block.blocks.interfaces;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.ParticleUtils;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.sound.SoundHelper;

import static net.plat12.essenceofminecraft.block.blocks.AbstractDustBlock.LEVEL;
import static net.plat12.essenceofminecraft.block.blocks.AbstractDustBlock.MAX_LEVEL;
import static net.plat12.essenceofminecraft.util.ModUtils.*;

public interface IRiddledBlock {
    BooleanProperty PERSISTENT = BlockStateProperties.PERSISTENT;
    IntegerProperty AGE = BlockStateProperties.AGE_2;
    int MINUTES_TO_DECAY = 5;
    double CHANCE = RANDOM_TICK_INTERVAL_SECONDS / (MINUTES_TO_DECAY * 20);

    private static void convertToSawdust(BlockState state, Level level, BlockPos pos) {
        int dustLevel = getResultingDustLevel(state, level, pos);
        level.destroyBlock(pos, false);
        level.setBlockAndUpdate(pos, ModBlocks.SAWDUST.get().defaultBlockState().setValue(LEVEL, dustLevel));
    }

    static int getResultingDustLevel(BlockState state, Level level, BlockPos pos) {
        if (state.isCollisionShapeFullBlock(level, pos)) return MAX_LEVEL;
        VoxelShape shape = state.getCollisionShape(level, pos);
        shape = shape.isEmpty() ? state.getShape(level, pos) : shape;
        if (shape.isEmpty()) return 1;
        double volume = getShapeVolume(shape);
        return Math.clamp(Math.round(MAX_LEVEL * volume), 1, MAX_LEVEL);
    }

    default void IRandomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(PERSISTENT) && random.nextFloat() < CHANCE) {
            int age = state.getValue(AGE);
            if (age < 2) {
                level.setBlockAndUpdate(pos, state.setValue(AGE, age + 1));
            } else {
                convertToSawdust(state, level, pos);
            }
        }

    }

    default void IOnPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (!oldState.is(state.getBlock())) {
            level.setBlockAndUpdate(pos, state.setValue(PERSISTENT, true));
        }
    }

    default void ICreateBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PERSISTENT, AGE);
    }

    default boolean IIsRandomlyTicking(BlockState state) {
        return !state.getValue(PERSISTENT);
    }

    boolean isWaxed();

    Block getUnwaxed();

    Block getWaxed();

    default InteractionResult IUseItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (stack.is(ItemTags.AXES) && isWaxed()) {
            BlockState resultState = copyStateWithProperties(state, getUnwaxed());
            if (resultState != null) {
                level.setBlockAndUpdate(pos, resultState);
                ParticleUtils.spawnParticlesOnBlockFaces(level, pos, ParticleTypes.WAX_OFF, UniformInt.of(3, 5));
                SoundHelper.sound(SoundEvents.AXE_WAX_OFF).at(pos).withDefaultPitch().clientOnly().play(level);
                stack.hurtAndBreak(1, player,
                        hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
                return InteractionResult.SUCCESS;
            }

        } else if (stack.is(Items.HONEYCOMB) && !isWaxed()) {
            BlockState resultState = copyStateWithProperties(state, getWaxed());
            if (resultState != null) {
                level.setBlockAndUpdate(pos, resultState);
                ParticleUtils.spawnParticlesOnBlockFaces(level, pos, ParticleTypes.WAX_ON, UniformInt.of(3, 5));
                SoundHelper.sound(SoundEvents.HONEYCOMB_WAX_ON).at(pos).withDefaultPitch().clientOnly().play(level);
                stack.consume(1, player);
                return InteractionResult.SUCCESS;
            }

        }
        return InteractionResult.FAIL;
    }

    default void IStepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (level.isClientSide() || isWaxed()) return;
        if (level.getRandom().nextFloat() < 0.01f) {
            convertToSawdust(state, level, pos);
        }

    }

    default int IGetFlammability() {
        return 7;
    }

    default int IGetFireSpreadSpeed() {
        return 30;
    }


}
