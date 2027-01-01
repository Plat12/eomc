package net.plat12.essenceofminecraft.block.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.item.ModItems;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;

public class SoulPowderBlock extends AbstractDustBlock {

    public SoulPowderBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void playSpreadSound(Level level, BlockPos pos) {
        SoundHelper.sound(ModSounds.SOUL_POWDER_SPREAD).at(pos.getX(), pos.getY(), pos.getZ()).withPitch(1.0f, 1.4f)
                .play(level);
    }

    @Override
    protected boolean shouldConvertOnContact(Level level, BlockPos pos, BlockState state, BlockState neighborState) {
        return neighborState.getBlock() == ModBlocks.SOULSTONE.get()
                && neighborState.getValue(SoulstoneBlock.ACTIVE)
                || neighborState.getBlock() instanceof BaseFireBlock
                || neighborState.getFluidState().is(FluidTags.LAVA);
    }

    @Override
    protected void convertBlock(Level level, BlockPos pos, int dustLevel) {
        level.setBlockAndUpdate(pos, ModBlocks.SOULSTONE.get().defaultBlockState().setValue(SoulstoneBlock.ACTIVE, true));
        if (level.getBlockState(pos.above()).canBeReplaced()) {
            level.setBlockAndUpdate(pos.above(), Blocks.SOUL_FIRE.defaultBlockState());
        }

        playConversionEffects(level, pos, dustLevel, SoundHelper.sound(SoundEvents.SOUL_ESCAPE), 1, ParticleTypes.SOUL);
    }

    @Override
    protected Item getDustItem() {
        return ModItems.SOUL_POWDER_DUST.get();
    }

    @Override
    protected Item getClumpItem() {
        return ModItems.SOUL_POWDER_CLUMP.get();
    }

    @Override
    protected int getClumpValue() {
        return 9;
    }

    @Override
    protected void playAddDustSound(Level level, BlockPos pos) {
        SoundHelper.sound(SoundEvents.SOUL_SAND.placeSound().orElseThrow().value()).at(pos).withPitch(0.8f, 1.2f).serverOnly().play(level);
    }

    @Override
    protected int getMoundingLimit(ServerLevel serverLevel) {
        return ModConfig.World.SOUL_POWDER_MOUNDING.getAsInt();
    }
}
