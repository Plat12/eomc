package net.plat12.essenceofminecraft.particle.particles.boid.firefly;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.util.ModUtils;
import net.plat12.essenceofminecraft.util.misc.FireflySwarm;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClientFireflySwarms {

    private static final Map<Integer, List<FireflyParticle>> SWARMS = new HashMap<>();
    private static ClientLevel currentLevel = null;

    public static void addSwarm(FireflySwarm swarm) {
        clearOnLevelChange();
        if (currentLevel == null || SWARMS.containsKey(swarm.id())) return;
        Minecraft minecraft = ModUtils.MC.get();
        int count = switch (minecraft.options.particles().get()) {
            case ParticleStatus.ALL -> swarm.count();
            case ParticleStatus.DECREASED -> Math.round(swarm.count() * (2 / 3f));
            case ParticleStatus.MINIMAL -> 0;
        };
        List<FireflyParticle> fireflies = new ArrayList<>(count);
        Vec3 home = swarm.home();
        for (int i = 0; i < count; i++) {
            if (minecraft.particleEngine.createParticle(swarm.variant().getFirefly(), home.x, home.y, home.z, 0, 0, 0)
                    instanceof FireflyParticle firefly) {
                firefly.joinSwarm(swarm, i);
                fireflies.add(firefly);
            }
        }
        SWARMS.put(swarm.id(), fireflies);
    }

    public static void dismissSwarm(int id) {
        List<FireflyParticle> fireflies = SWARMS.remove(id);
        if (fireflies != null) {
            fireflies.forEach(FireflyParticle::leaveSwarm);
        }
    }

    public static void tick() {
        clearOnLevelChange();
        Minecraft minecraft = ModUtils.MC.get();
        if (currentLevel == null || minecraft.player == null || minecraft.isPaused()) return;
        FireflyParticle.FLOCK.advance(currentLevel, minecraft.player.position());
        SWARMS.values().removeIf(fireflies -> {
            fireflies.removeIf(firefly -> !firefly.isAlive());
            return fireflies.isEmpty();
        });
        playBuzzSounds();
    }

    private static void playBuzzSounds() {
        int count = SWARMS.values().stream().mapToInt(List::size).sum();
        RandomSource random = currentLevel.getRandom();
        if (random.nextFloat() >= Math.min(1 / 60f, count * (1 / 1500f))) return;
        int index = random.nextInt(count);
        for (List<FireflyParticle> fireflies : SWARMS.values()) {
            if (index < fireflies.size()) {
                fireflies.get(index).buzz();
                return;
            }
            index -= fireflies.size();
        }
    }

    private static void clearOnLevelChange() {
        ClientLevel level = ModUtils.MC.get().level;
        if (level == currentLevel) return;
        currentLevel = level;
        SWARMS.clear();
        FireflyParticle.FLOCK.clear();
    }
}
