package net.plat12.essenceofminecraft.particle.particles;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.NoRenderParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.particle.particles.options.SplineParticleOption;
import net.plat12.essenceofminecraft.util.spline.SplineGenerator;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Random;
import java.util.stream.Stream;

public class SplineEmitter extends NoRenderParticle {
    private final SpriteSet sprites;
    private final SplineParticleOption option;
    private final int color;
    private final List<List<Vec3>> paths;
    private int emitted;

    private SplineEmitter(ClientLevel level, SpriteSet sprites, Vec3 start, SplineParticleOption option, int color) {
        super(level, start.x, start.y, start.z);
        this.sprites = sprites;
        this.option = option;
        this.color = color;
        Random random = new Random(level.getRandom().nextLong());
        SplineGenerator generator = option.splineGenerator();
        List<Vec3> basePath = generator.generatePath(start, option.target(), random);
        this.paths = Stream.generate(() -> generator.withNaturalOffset(basePath, random.nextInt()))
                .limit(Math.min(3, option.count()))
                .toList();
    }

    public static @Nullable Particle create(ClientLevel level, SpriteSet sprites, Vec3 start, SplineParticleOption option, int color) {
        if (particleStatus() == ParticleStatus.MINIMAL) return null;
        SplineEmitter emitter = new SplineEmitter(level, sprites, start, option, color);
        return option.count() == 1 ? emitter.createNext() : emitter;
    }

    private static ParticleStatus particleStatus() {
        return Minecraft.getInstance().options.particles().get();
    }

    private SplineParticle createNext() {
        List<Vec3> path = paths.get(emitted % paths.size());
        SplineParticle particle = new SplineParticle(level, sprites, option.splineGenerator(), path, option.speed());
        particle.setColor(((color >> 16) & 0xFF) / 255f, ((color >> 8) & 0xFF) / 255f, (color & 0xFF) / 255f);
        return particle;
    }

    @Override
    public void tick() {
        if (this.age++ % option.spacing() != 0) return;
        if (particleStatus() == ParticleStatus.ALL || this.random.nextInt(3) != 0) {
            Minecraft.getInstance().particleEngine.add(createNext());
        }
        if (++emitted >= option.count()) {
            this.remove();
        }
    }
}
