package net.plat12.essenceofminecraft.block.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.creaking.Creaking;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.plat12.essenceofminecraft.data.gen.advancement.ModAdvancements;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;

public class FloorboardsBlock extends CarpetBlock {
    public FloorboardsBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean collisionExtendsVertically(BlockState state, BlockGetter level, BlockPos pos, Entity collidingEntity) {
        return true;
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        if (level instanceof ServerLevel serverLevel && entity instanceof LivingEntity && !entity.isSteppingCarefully()
                && entity.getRandom().nextFloat() < entity.getKnownMovement().horizontalDistance() * 0.1) {
            SoundHelper.sound(ModSounds.FLOORBOARD_CREAK).at(pos).withVolume(0.5f).withPitch(0.5f, 0.6f).play(serverLevel);
            if (entity instanceof Creaking) {
                ModAdvancements.grantCriteriaInRange(pos, serverLevel, 16, "creaking_floorboard_creak");
            }
        }
    }
}
