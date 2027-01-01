package net.plat12.essenceofminecraft.particle.particles.boid.firefly;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.Block;

import java.util.Collections;
import java.util.List;


public class MushroomFireflyParticle extends CuriousFireflyParticle {
    public MushroomFireflyParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, SpriteSet spriteSet) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed, spriteSet);
    }

    public List<EntityType<?>> getIgnoredEntities() {
        return List.of(EntityTypes.MOOSHROOM, EntityTypes.BOGGED);
    }

    protected List<Block> getLikedBlocks() {
        return Collections.emptyList();
    }


    public record Factory(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level,
                                       double x, double y, double z,
                                       double xSpeed, double ySpeed, double zSpeed, RandomSource randomSource) {
            return new MushroomFireflyParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, sprites);
        }
    }
}
