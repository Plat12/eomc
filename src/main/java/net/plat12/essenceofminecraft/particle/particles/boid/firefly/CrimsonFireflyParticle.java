package net.plat12.essenceofminecraft.particle.particles.boid.firefly;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.List;


public class CrimsonFireflyParticle extends FireflyParticle {
    public CrimsonFireflyParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, SpriteSet spriteSet) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed, spriteSet);
    }

    @Override
    protected boolean avoidsBlockLight() {
        return false;
    }

    @Override
    protected List<Block> getLikedBlocks() {
        return List.of(Blocks.SHROOMLIGHT, Blocks.CRIMSON_FUNGUS, Blocks.WARPED_FUNGUS);
    }


    public record Factory(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level,
                                       double x, double y, double z,
                                       double xSpeed, double ySpeed, double zSpeed, RandomSource randomSource) {
            return new CrimsonFireflyParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, sprites);
        }
    }
}
