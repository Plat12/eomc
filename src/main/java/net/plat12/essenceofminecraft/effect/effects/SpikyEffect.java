package net.plat12.essenceofminecraft.effect.effects;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;

import java.util.List;

public class SpikyEffect extends BaseEffect {
    public SpikyEffect(MobEffectCategory pCategory, int pColor) {
        super(pCategory, pColor);
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity pLivingEntity, int pAmplifier) {
        if (!(level.getGameTime() % 10 == 0) || pLivingEntity.isDeadOrDying()) {
            return true;
        }
        AABB hurtBox = pLivingEntity.getBoundingBox().inflate(0.5D);
        List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, hurtBox);
        entities.remove(pLivingEntity);
        Entity vehicle = pLivingEntity.getVehicle();
        if (vehicle instanceof LivingEntity) {
            entities.remove(vehicle);
        }
        DamageSource source = pLivingEntity instanceof Player player ? level.damageSources().playerAttack(player)
                : level.damageSources().mobAttack(pLivingEntity);
        entities.forEach(entity -> {
            if (!entity.isDeadOrDying()) {
                entity.hurt(source, pAmplifier + 1f);
                SoundHelper.sound(ModSounds.SPIKY_PRICK).at(pLivingEntity.position())
                        .withSource(SoundSource.HOSTILE).withPitch(0.8f, 1.2f).play(level);
            }
        });
        return true;
    }
}
