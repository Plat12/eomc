package net.plat12.essenceofminecraft.block.tile;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public record TileSlot(Direction face, Direction horizontal, Direction vertical, int index, AABB box, VoxelShape shape,
                       VoxelShape supportShape) {

    public static final double THICKNESS = 1.0 / 16.0;
    public static final double SIZE = 0.5;
    public static final List<TileSlot> ALL = createAll();
    public static final int COUNT = ALL.size();


    private static List<TileSlot> createAll() {
        List<TileSlot> slots = new ArrayList<>();
        for (Direction face : Direction.values()) {
            Direction right = right(face);
            Direction up = up(face);
            for (Direction vertical : List.of(up, up.getOpposite())) {
                for (Direction horizontal : List.of(right.getOpposite(), right)) {
                    AABB quarter = slab(horizontal, SIZE).intersect(slab(vertical, SIZE));
                    AABB box = quarter.intersect(slab(face, THICKNESS));
                    slots.add(new TileSlot(face, horizontal, vertical, slots.size(), box, Shapes.create(box), Shapes.create(quarter)));
                }
            }
        }
        return List.copyOf(slots);
    }

    private static AABB slab(Direction side, double thickness) {
        double cut = 1.0 - thickness;
        return new AABB(0, 0, 0, 1, 1, 1).contract(-side.getStepX() * cut, -side.getStepY() * cut, -side.getStepZ() * cut);
    }

    public static Direction right(Direction face) {
        return face.getAxis().isVertical() ? Direction.EAST : face.getClockWise();
    }

    public static Direction up(Direction face) {
        return switch (face) {
            case DOWN -> Direction.NORTH;
            case UP -> Direction.SOUTH;
            default -> Direction.UP;
        };
    }

    public static double along(Direction direction, double x, double y, double z) {
        double coordinate = direction.getAxis().choose(x, y, z);
        return direction.getAxisDirection() == Direction.AxisDirection.POSITIVE ? coordinate : 1.0 - coordinate;
    }

    public static List<TileSlot> onFace(Direction face) {
        int start = face.ordinal() * 4;
        return ALL.subList(start, start + 4);
    }

    public static TileSlot of(Direction face, Direction firstEdge, Direction secondEdge) {
        for (TileSlot slot : onFace(face)) {
            if ((slot.horizontal == firstEdge && slot.vertical == secondEdge)
                    || (slot.horizontal == secondEdge && slot.vertical == firstEdge)) {
                return slot;
            }
        }
        return null;
    }

    public static TileSlot forPlacement(Direction face, Vec3 local) {
        Direction right = right(face);
        Direction up = up(face);
        return of(face,
                along(right, local.x, local.y, local.z) < SIZE ? right.getOpposite() : right,
                along(up, local.x, local.y, local.z) < SIZE ? up.getOpposite() : up);
    }

    public static @Nullable TileSlot forHit(Direction hitSide, Vec3 local, Predicate<TileSlot> occupied) {
        Vec3 inside = local.subtract(hitSide.getUnitVec3().scale(1.0E-4));
        TileSlot result = null;
        for (TileSlot slot : ALL) {
            if (!occupied.test(slot) || !slot.box.contains(inside)) continue;
            if (slot.face == hitSide.getOpposite()) return slot;
            if (result == null) result = slot;
        }
        return result;
    }

    public static @Nullable TileSlot closestToRay(Vec3 localEye, Vec3 view, Predicate<TileSlot> occupied) {
        TileSlot result = null;
        double best = Double.NEGATIVE_INFINITY;
        for (TileSlot slot : ALL) {
            if (!occupied.test(slot)) continue;
            double alignment = slot.box.getCenter().subtract(localEye).normalize().dot(view);
            if (alignment > best) {
                best = alignment;
                result = slot;
            }
        }
        return result;
    }

    public Direction otherEdge(Direction edge) {
        return edge == horizontal ? vertical : horizontal;
    }

    public TileSlot acrossCorner(Direction edge) {
        return of(edge, face, otherEdge(edge));
    }

    public TileSlot beside(Direction edge) {
        return of(face, edge.getOpposite(), otherEdge(edge));
    }

    public int mask() {
        return 1 << index;
    }
}
