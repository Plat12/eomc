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
import net.minecraft.world.level.block.Blocks;

import java.util.List;


public class SoulFireflyParticle extends FireflyParticle {
    public SoulFireflyParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, SpriteSet spriteSet) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed, spriteSet);
    }

    @Override
    protected List<Block> getLikedBlocks() {
        return List.of(Blocks.BONE_BLOCK, Blocks.SKELETON_SKULL, Blocks.WITHER_SKELETON_SKULL, Blocks.SKELETON_WALL_SKULL,
                Blocks.WITHER_SKELETON_WALL_SKULL, Blocks.SOUL_CAMPFIRE, Blocks.SOUL_FIRE, Blocks.SOUL_TORCH, Blocks.SOUL_LANTERN,
                Blocks.SOUL_WALL_TORCH);
    }

    @Override
    protected List<EntityType<?>> getLikedEntities() {
        return List.of(EntityTypes.SKELETON, EntityTypes.WITHER_SKELETON, EntityTypes.GHAST, EntityTypes.HAPPY_GHAST);
    }

    @Override
    protected boolean avoidsBlockLight() {
        return false;
    }


    public record Factory(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level,
                                       double x, double y, double z,
                                       double xSpeed, double ySpeed, double zSpeed, RandomSource randomSource) {
            return new SoulFireflyParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, sprites);
        }
    }
}
