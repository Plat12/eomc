package net.plat12.essenceofminecraft.block.blocks.functional.redstone;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;

public class BrokenAccumulatorBlock extends Block {

    public BrokenAccumulatorBlock(Properties properties) {
        super(properties);
    }

    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (stack.getItem() == Items.HEAVY_CORE) {
            level.setBlockAndUpdate(pos, ModBlocks.ACCUMULATOR.get().defaultBlockState());
            stack.consume(1, player);
            SoundHelper.sound(ModSounds.ACCUMULATOR_REPAIR).at(pos).withPitch(0.8f, 1.2f).serverOnly().play(level);
            return InteractionResult.SUCCESS;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

}
