package net.plat12.essenceofminecraft.particle.particles.boid;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class Flock<T extends BoidParticle<T>> {

    private final double cellSize;
    private final List<Entity> movingEntities = new ArrayList<>();
    private Long2ObjectOpenHashMap<List<T>> cells = new Long2ObjectOpenHashMap<>();
    private Long2ObjectOpenHashMap<List<T>> nextCells = new Long2ObjectOpenHashMap<>();

    public Flock(double cellSize) {
        this.cellSize = cellSize;
    }

    public void clear() {
        cells = new Long2ObjectOpenHashMap<>();
        nextCells = new Long2ObjectOpenHashMap<>();
        movingEntities.clear();
    }

    public void advance(ClientLevel level, Vec3 center) {
        cells = nextCells;
        nextCells = new Long2ObjectOpenHashMap<>();
        movingEntities.clear();
        if (cells.isEmpty()) return;
        for (Entity entity : level.entitiesForRendering()) {
            if (!entity.isSpectator() && getMovement(entity).lengthSqr() > 1.0E-4
                    && entity.position().closerThan(center, 64)) {
                movingEntities.add(entity);
            }
        }
    }

    public static Vec3 getMovement(Entity entity) {
        return new Vec3(entity.getX() - entity.xo, entity.getY() - entity.yo, entity.getZ() - entity.zo);
    }

    public List<Entity> getMovingEntities() {
        return movingEntities;
    }

    public int toCell(double coordinate) {
        return Mth.floor(coordinate / cellSize);
    }

    public List<T> getCell(int x, int y, int z) {
        List<T> cell = cells.get(BlockPos.asLong(x, y, z));
        return cell == null ? List.of() : cell;
    }

    public void add(T boid, double x, double y, double z) {
        nextCells.computeIfAbsent(BlockPos.asLong(toCell(x), toCell(y), toCell(z)), _ -> new ArrayList<>()).add(boid);
    }
}
