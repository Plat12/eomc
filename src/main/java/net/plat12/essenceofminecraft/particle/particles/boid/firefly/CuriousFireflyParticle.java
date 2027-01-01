package net.plat12.essenceofminecraft.particle.particles.boid.firefly;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

import java.util.Collections;
import java.util.List;

public abstract class CuriousFireflyParticle extends FireflyParticle {
    public CuriousFireflyParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, SpriteSet spriteSet) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed, spriteSet);
    }

    public List<EntityType<?>> getIgnoredEntities() {
        return Collections.emptyList();
    }

    @Override
    protected boolean isAttractedTo(Entity entity) {
        return entity instanceof LivingEntity && !entity.isSpectator()
                && !getIgnoredEntities().contains(entity.getType());
    }
}
