package net.plat12.essenceofminecraft.entity.entities.projectile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.effect.ModEffects;
import net.plat12.essenceofminecraft.effect.effects.ZappedEffect;
import net.plat12.essenceofminecraft.entity.ModEntities;
import net.plat12.essenceofminecraft.item.ModItems;
import net.plat12.essenceofminecraft.particle.ModParticles;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.ModUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static net.plat12.essenceofminecraft.effect.effects.ZappedEffect.*;

public class ZappedSpikeProjectile extends AbstractArrow implements ModUtils.ArrowWithDisplayItem {
    public ZappedSpikeProjectile(EntityType<? extends AbstractArrow> entityType, Level level) {
        super(entityType, level);
        this.setBaseDamage(0.25);
    }

    public static ZappedSpikeProjectile shoot(Level level, Entity shooter, float velocity) {
        ZappedSpikeProjectile projectile = new ZappedSpikeProjectile(
                ModEntities.ZAPPED_SPIKE.get(), level);

        projectile.setOwner(shooter);

        Vec3 spawnPos = shooter.getEyePosition().add(shooter.getLookAngle().scale(0.5)).subtract(0, 0.25, 0);
        projectile.setPos(spawnPos);

        Vec3 lookVector = shooter.getLookAngle();
        projectile.shoot(lookVector.x, lookVector.y, lookVector.z, velocity, 0.01f);

        level.addFreshEntity(projectile);
        SoundHelper.sound(ModSounds.ZAPPED_SPIKE_THROW).at(shooter.position()).withSource(SoundSource.NEUTRAL)
                .withVolume(0.5f).withPitch(0.8f, 1.6f).serverOnly().play(level);

        return projectile;
    }

    public static void trailParticles(AbstractArrow arrow, Level level, ParticleOptions particle) {
        Vec3 pos = arrow.position();
        Vec3 movement = arrow.getDeltaMovement();
        for (int i = 0; i < 4; ++i) {
            double interpolationFactor = (double) i / 4.0;
            double particleX = pos.x + movement.x * interpolationFactor;
            double particleY = pos.y + movement.y * interpolationFactor;
            double particleZ = pos.z + movement.z * interpolationFactor;

            double velocityX = -movement.x;
            double velocityY = -movement.y + 0.2;
            double velocityZ = -movement.z;

            ModUtils.addParticle(level,
                    particle,
                    particleX, particleY, particleZ,
                    velocityX, velocityY, velocityZ
            );
        }
    }

    @Override
    public void tick() {
        super.tick();
        this.clearFire();
        Level level = this.level();
        if (level.getRandom().nextFloat() < 0.007f) {
            SoundHelper.sound(ModSounds.ACCUMULATOR_AMBIENT).at(BlockPos.containing(this.position()))
                    .withSource(SoundSource.NEUTRAL).withDefaultPitch().serverOnly().play(level);
        }
        if (!this.isInGround()) {
            trailParticles(this, level, ModParticles.ZAPPED_SPARK.get());
        }
        if (!(level.getGameTime() % 10 == 0)) return;

        int searchRadius = ZappedEffect.getLineRadius(0);
        Set<ZappedLine> validLines = collectValidLines(this, searchRadius);

        AABB searchBox = this.getBoundingBox().inflate(searchRadius);
        List<Entity> zappedEntities = new ArrayList<>();
        List<LivingEntity> unzappedEntities = new ArrayList<>();

        categorizeNearbyEntities(level, searchBox, zappedEntities, unzappedEntities);
        processZappedEffect(this, validLines, zappedEntities, unzappedEntities, ZappedEffect.getZapDuration(0), 0);

    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (result.getEntity() instanceof LivingEntity livingEntity) {
            livingEntity.addEffect(new MobEffectInstance(ModEffects.ZAPPED, ZappedEffect.getZapDuration(0),
                    0, false, true));
        }
        SoundHelper.sound(ModSounds.ZAPPED_SPIKE_SHATTER).at(BlockPos.containing(this.position()))
                .withSource(SoundSource.NEUTRAL).withDefaultPitch().serverOnly().play(this.level());
        if (this.level() instanceof ServerLevel level) {
            BlockParticleOption particle = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.COPPER_BLOCK.weathering().unaffected().defaultBlockState());

            Vec3 center = this.getBoundingBox().getCenter();


            int particleCount = 4 + level.getRandom().nextInt(8);

            for (int i = 0; i < particleCount; i++) {
                double offsetX = (level.getRandom().nextDouble() - 0.5) * 0.4;
                double offsetY = (level.getRandom().nextDouble() - 0.5) * 0.4;
                double offsetZ = (level.getRandom().nextDouble() - 0.5) * 0.4;

                double velocityX = (level.getRandom().nextDouble() - 0.5) * 0.3;
                double velocityY = (level.getRandom().nextDouble() - 0.5) * 0.3;
                double velocityZ = (level.getRandom().nextDouble() - 0.5) * 0.3;

                level.sendParticles(particle,
                        center.x + offsetX,
                        center.y + offsetY,
                        center.z + offsetZ,
                        1,
                        velocityX, velocityY, velocityZ,
                        0.1
                );
            }
        }
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(Items.COPPER_NUGGET);
    }

    @Override
    protected SoundEvent getDefaultHitGroundSoundEvent() {
        return ModSounds.ZAPPED_SPIKE_HIT.get();
    }

    @Override
    public void setSoundEvent(SoundEvent soundEvent) {
        super.setSoundEvent(getDefaultHitGroundSoundEvent());
    }

    @Override
    public ItemStack getDisplayItemStack() {
        return new ItemStack(ModItems.ZAPPED_SPIKE.get());
    }
}
