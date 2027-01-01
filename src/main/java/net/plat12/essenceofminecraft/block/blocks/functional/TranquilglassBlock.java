package net.plat12.essenceofminecraft.block.blocks.functional;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LightEngine;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import org.jspecify.annotations.Nullable;

public class TranquilglassBlock extends TransparentBlock {
    public TranquilglassBlock(Properties properties) {
        super(properties);
    }

    public static int getMaxRadius() {
        return Math.max(ModConfig.Machines.TRANQUIL_GLASS_RANGE.getAsInt(), LightEngine.MAX_LEVEL);
    }

    public static int getRadius(BlockPos pos, ServerLevel level) {
        BlockPos belowPos = pos.below();
        if (level.getBlockEntity(belowPos) instanceof BeaconBlockEntity beacon
                && !beacon.getBeamSections().isEmpty()) {
            return ModConfig.Machines.TRANQUIL_GLASS_RANGE.getAsInt();
        }
        return level.getBlockState(belowPos).getLightEmission(level, belowPos);
    }

    @Override
    public @Nullable Integer getBeaconColorMultiplier(BlockState state, LevelReader level, BlockPos pos, BlockPos beaconPos) {
        return 0xFF6786D0;
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level instanceof ServerLevel
                && level.isEmptyBlock(pos.above())
                && level.getBlockEntity(pos.below()) instanceof BeaconBlockEntity beacon
                && !beacon.getBeamSections().isEmpty()) {
            SoundHelper.sound(ModSounds.TRANQUILGLASS_HUM).at(pos).withRange(ModConfig.Machines.TRANQUIL_GLASS_RANGE.getAsInt()).play(level);
        }
    }
}
