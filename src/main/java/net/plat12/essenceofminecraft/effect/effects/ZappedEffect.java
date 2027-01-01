package net.plat12.essenceofminecraft.effect.effects;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.effect.ModEffects;
import net.plat12.essenceofminecraft.entity.entities.projectile.ZappedSpikeProjectile;
import net.plat12.essenceofminecraft.particle.ModParticles;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.ModUtils;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import static net.plat12.essenceofminecraft.util.ModUtils.intRound;
import static net.plat12.essenceofminecraft.util.ModUtils.secondsToTicks;

public class ZappedEffect extends MobEffect {

    public static final Set<ZappedLine> LINES = ConcurrentHashMap.newKeySet();
    public static final int MAX_LINES_PER_ENTITY = 4;

    public ZappedEffect(MobEffectCategory pCategory, int pColor) {
        super(pCategory, pColor, ModParticles.ZAPPED_SPARK.get());
    }

    public static int getZapDuration(int amplifier) {
        return secondsToTicks(scaleWithAmplifier(25, amplifier));
    }

    public static int getLineRadius(int amplifier) {
        return intRound(scaleWithAmplifier(12, amplifier));
    }

    private static double scaleWithAmplifier(double base, int amplifier) {
        return base * (1 + amplifier / 4D);
    }

    public static boolean addLine(Entity firstEntity, Entity secondEntity) {
        if (firstEntity.equals(secondEntity)) {
            return false;
        }

        ZappedLine newLine = new ZappedLine(firstEntity, secondEntity);

        if (LINES.contains(newLine)) {
            return false;
        }

        long firstEntityLines = LINES.stream().filter(l -> l.contains(firstEntity)).count();
        long secondEntityLines = LINES.stream().filter(l -> l.contains(secondEntity)).count();

        if (firstEntityLines >= MAX_LINES_PER_ENTITY || secondEntityLines >= MAX_LINES_PER_ENTITY) {
            return false;
        }

        return LINES.add(newLine);
    }

    public static Set<ZappedLine> getLinesContaining(Entity entity) {
        return LINES.stream().filter(l -> l.contains(entity)).collect(Collectors.toSet());
    }

    public static boolean isZapped(Entity entity) {
        return (entity instanceof LivingEntity living && living.hasEffect(ModEffects.ZAPPED))
                || (entity instanceof ZappedSpikeProjectile);
    }

    public static boolean shouldBeZapped(Entity entity, Set<ZappedLine> linesToCheck) {
        return linesToCheck.parallelStream().anyMatch(line -> !line.contains(entity) && line.intersects(entity));
    }

    public static Set<ZappedLine> collectValidLines(Entity entity, int searchRadius) {
        Set<ZappedLine> validLines = new HashSet<>();
        Iterator<ZappedLine> iterator = LINES.iterator();
        while (iterator.hasNext()) {
            ZappedLine line = iterator.next();
            if (line.contains(entity)) {
                if (line.isValid(searchRadius)) {
                    validLines.add(line);
                } else {
                    iterator.remove();
                }
            }
        }
        return validLines;
    }

    public static void categorizeNearbyEntities(Level level, AABB searchBox,
                                                List<Entity> zappedEntities,
                                                List<LivingEntity> unzappedEntities) {
        List<LivingEntity> nearbyLivingEntities = level.getEntitiesOfClass(LivingEntity.class, searchBox);
        List<ZappedSpikeProjectile> nearbySpikes = level.getEntitiesOfClass(ZappedSpikeProjectile.class, searchBox);

        zappedEntities.addAll(nearbySpikes);

        for (LivingEntity entity : nearbyLivingEntities) {
            if (isZapped(entity)) {
                zappedEntities.add(entity);
            } else {
                unzappedEntities.add(entity);
            }
        }
    }

    public static void processZappedEffect(Entity sourceEntity, Set<ZappedLine> validLines,
                                           List<Entity> zappedEntities, List<LivingEntity> unzappedEntities,
                                           int duration, int amplifier) {
        for (Entity entity : zappedEntities) {
            addLine(sourceEntity, entity);
        }

        if (!validLines.isEmpty()) {
            for (LivingEntity entity : unzappedEntities) {
                if (shouldBeZapped(entity, validLines)) {
                    entity.addEffect(new MobEffectInstance(ModEffects.ZAPPED, duration, amplifier, false, true));
                    addLine(sourceEntity, entity);
                }
            }
        }
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity pLivingEntity, int pAmplifier) {

        pLivingEntity.hurtServer(level, ModUtils.electricity(level),
                (float) scaleWithAmplifier(0.25, pAmplifier));

        SoundHelper.sound(ModSounds.ACCUMULATOR_AMBIENT).playVoice(pLivingEntity);


        int searchRadius = getLineRadius(pAmplifier);
        Set<ZappedLine> validLines = collectValidLines(pLivingEntity, searchRadius);

        AABB searchBox = pLivingEntity.getBoundingBox().inflate(searchRadius);
        List<Entity> zappedEntities = new ArrayList<>();
        List<LivingEntity> unzappedEntities = new ArrayList<>();

        categorizeNearbyEntities(level, searchBox, zappedEntities, unzappedEntities);

        int duration = getZapDuration(pAmplifier);
        processZappedEffect(pLivingEntity, validLines, zappedEntities, unzappedEntities, duration, pAmplifier);

        return super.applyEffectTick(level, pLivingEntity, pAmplifier);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int pDuration, int pAmplifier) {
        return pDuration % 10 == 0;
    }

    public record ZappedLine(Entity firstEntity, Entity secondEntity) {

        private static Vec3 point(Entity entity, float partialTick) {
            Vec3 position = entity.getPosition(partialTick);
            if (!(entity instanceof AbstractArrow)) {
                position = position.add(0, entity.getBbHeight() / 2, 0);
            }
            return position;
        }

        public boolean intersects(Entity entity) {
            return entity.getBoundingBox().clip(start(), end()).isPresent();
        }

        public Vec3 start() {
            return start(1);
        }

        public Vec3 end() {
            return end(1);
        }

        public Vec3 start(float partialTick) {
            return point(firstEntity, partialTick);
        }

        public Vec3 end(float partialTick) {
            return point(secondEntity, partialTick);
        }

        public boolean isValid(int maxRadius) {
            if (!isValid()) {
                return false;
            }

            Vec3 start = start();
            Vec3 end = end();

            double dx = Math.abs(end.x - start.x);
            double dy = Math.abs(end.y - start.y);
            double dz = Math.abs(end.z - start.z);

            return dx <= maxRadius && dy <= maxRadius && dz <= maxRadius;
        }

        public boolean isValid() {
            return firstEntity.isAlive() && secondEntity.isAlive()
                    && isZapped(firstEntity) && isZapped(secondEntity);
        }

        public boolean contains(Entity entity) {
            return firstEntity.equals(entity) || secondEntity.equals(entity);
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (!(obj instanceof ZappedLine(Entity fEntity, Entity sEntity))) return false;

            return (this.firstEntity.equals(fEntity) && this.secondEntity.equals(sEntity)) ||
                    (this.firstEntity.equals(sEntity) && this.secondEntity.equals(fEntity));
        }

        @Override
        public int hashCode() {
            return firstEntity.hashCode() + secondEntity.hashCode();
        }


    }
}