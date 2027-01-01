package net.plat12.essenceofminecraft.block.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.plat12.essenceofminecraft.item.ModItems;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;

import static net.plat12.essenceofminecraft.util.ModUtils.isUltraWarm;

public class SawdustBlock extends AbstractDustBlock {
    public SawdustBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(LEVEL, 1));
    }

    @Override
    protected void playSpreadSound(Level level, BlockPos pos) {
        SoundHelper.sound(ModSounds.DUST_SPREAD).at(pos.getX(), pos.getY(), pos.getZ()).withPitch(1.0f, 1.4f)
                .play(level);
    }

    @Override
    protected boolean shouldConvertOnContact(Level level, BlockPos pos, BlockState state, BlockState neighborState) {
        return canIgnite(state) && (isUltraWarm(level.dimensionType())
                || neighborState.getBlock() instanceof BaseFireBlock
                || neighborState.getFluidState().is(FluidTags.LAVA)
                || neighborState.is(Blocks.MAGMA_BLOCK));
    }

    @Override
    protected boolean canIgnite(BlockState state) {
        return !state.getValue(WATERLOGGED);
    }

    @Override
    protected void convertBlock(Level level, BlockPos pos, int dustLevel) {
        level.setBlockAndUpdate(pos, Blocks.FIRE.defaultBlockState());
        playConversionEffects(level, pos, dustLevel, SoundHelper.sound(ModSounds.SAWDUST_IGNITE), 0.5, ParticleTypes.FLAME, ParticleTypes.SMOKE);
    }

    @Override
    protected Item getDustItem() {
        return ModItems.SAWDUST.get();
    }

    @Override
    protected void playAddDustSound(Level level, BlockPos pos) {
        SoundHelper.sound(SoundEvents.SAND.placeSound().orElseThrow().value()).at(pos).withPitch(0.8f, 1.2f).serverOnly().play(level);
    }

    @Override
    protected int getMoundingLimit(ServerLevel serverLevel) {
        return 6;
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData, Player player) {
        return new ItemStack(getDustItem());
    }
}
