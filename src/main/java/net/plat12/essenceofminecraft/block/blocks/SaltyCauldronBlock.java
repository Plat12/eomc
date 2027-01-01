package net.plat12.essenceofminecraft.block.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.sound.SoundHelper;

public class SaltyCauldronBlock extends AbstractCauldronBlock {

    public SaltyCauldronBlock(Properties properties) {
        super(properties, new CauldronInteraction.Dispatcher());
    }

    @Override
    public boolean isFull(BlockState state) {
        return true;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level instanceof ServerLevel) {
            level.setBlockAndUpdate(pos, Blocks.CAULDRON.defaultBlockState());
            popResourceFromFace(level, pos, Direction.UP, new ItemStack(ModBlocks.SALT_DUST, 3));
            SoundHelper.sound(SoundEvents.ITEM_PICKUP).at(pos).play(level);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData, Player player) {
        return new ItemStack(Items.CAULDRON);
    }
}
