package net.plat12.essenceofminecraft.block.blocks.interfaces;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.plat12.essenceofminecraft.data.gen.tag.ModTags;

public interface ISaltBlock {

    default void dissolveUnderwater(ServerLevel level, BlockPos pos, RandomSource random) {
        int waterCount = 0;
        for (Direction direction : Direction.values()) {
            BlockPos checkPos = pos.relative(direction);
            boolean isWater = level.getFluidState(checkPos).is(FluidTags.WATER);
            if (!(isWater || level.getBlockState(checkPos).isCollisionShapeFullBlock(level, checkPos))) {
                return;
            } else if (isWater) {
                waterCount++;
            }
        }
        if (waterCount < 1) return;
        if (random.nextFloat() < 0.075f * waterCount) {
            level.removeBlock(pos, false);
        }
    }

    default void IRandomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        meltNearbyMeltables(level, pos, random);
        dissolveUnderwater(level, pos, random);
    }

    default void meltNearbyMeltables(ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextFloat() > 0.25f) return;
        int meltCount = random.nextInt(1, 4);
        for (Direction direction : Direction.allShuffled(random)) {
            if (meltCount <= 0) break;
            BlockPos meltPos = pos.relative(direction);
            BlockState meltState = level.getBlockState(meltPos);
            if (meltState.is(ModTags.Blocks.SALT_MELTABLES)) {
                level.removeBlock(meltPos, false);
                if (meltState.is(BlockTags.ICE)) {
                    level.setBlockAndUpdate(meltPos, Fluids.WATER.defaultFluidState().createLegacyBlock());
                }
                meltCount--;
            }
        }
    }

    default void IHurtEntities(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (entity.is(ModTags.Entities.SALT_REPELLED)) {
            entity.hurt(level.damageSources().onFire(), 2f);
        }
    }
}
