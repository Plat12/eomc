package net.plat12.essenceofminecraft.block.blocks.fungi;

import com.ibm.icu.impl.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.plat12.essenceofminecraft.item.ModItems;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CrimsonShelfFungusBlock extends NetherShelfFungusBlock {

    public static final Map<Pair<Integer, Direction>, VoxelShape> SHAPES = createShapeMap();

    public CrimsonShelfFungusBlock(Properties properties) {
        super(properties);
    }

    private static Map<Pair<Integer, Direction>, VoxelShape> createShapeMap() {
        Map<Pair<Integer, Direction>, VoxelShape> shapes = new HashMap<>();
        List<Direction> horizontalDirections = new ArrayList<>(List.of(
                Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST));
        for (int i = 0; i < 2; i++) {
            for (Direction direction : horizontalDirections) {
                shapes.put(Pair.of(i, direction), makeShape(i, direction));
            }
        }
        return shapes;
    }

    private static VoxelShape makeShape(int section, Direction face) {
        return switch (section) {
            case 0 -> getTopShape(face);
            case 1 -> getBottomShape(face);
            default -> Shapes.empty();
        };
    }

    private static VoxelShape getTopShape(Direction face) {
        return switch (face) {
            case NORTH -> Shapes.or(
                    Shapes.box(0.3125, 0.5625, 0.625, 1.3125, 0.8125, 1),
                    Shapes.box(1, 0.5625, 1, 1.3125, 0.8125, 1.3125)
            );
            case SOUTH -> Shapes.or(
                    Shapes.box(-0.3125, 0.5625, 0, 0.6875, 0.8125, 0.375),
                    Shapes.box(-0.3125, 0.5625, -0.3125, 0, 0.8125, 0)
            );
            case EAST -> Shapes.or(
                    Shapes.box(0, 0.5625, 0.3125, 0.375, 0.8125, 1.3125),
                    Shapes.box(-0.3125, 0.5625, 1, 0, 0.8125, 1.3125)
            );
            case WEST -> Shapes.or(
                    Shapes.box(0.625, 0.5625, -0.3125, 1, 0.8125, 0.6875),
                    Shapes.box(1, 0.5625, -0.3125, 1.3125, 0.8125, 0)
            );
            default -> Shapes.empty();
        };
    }

    private static VoxelShape getBottomShape(Direction face) {
        return switch (face) {
            case NORTH -> Shapes.or(
                    Shapes.box(-0.1875, 0.125, 0.75, 0.375, 0.4375, 1),
                    Shapes.box(-0.1875, 0.125, 1, 0, 0.4375, 1.5)
            );
            case SOUTH -> Shapes.or(
                    Shapes.box(0.625, 0.125, 0, 1.1875, 0.4375, 0.25),
                    Shapes.box(1, 0.125, -0.5, 1.1875, 0.4375, 0)
            );
            case EAST -> Shapes.or(
                    Shapes.box(0, 0.125, -0.1875, 0.25, 0.4375, 0.375),
                    Shapes.box(-0.5, 0.125, -0.1875, 0, 0.4375, 0)
            );
            case WEST -> Shapes.or(
                    Shapes.box(0.75, 0.125, 0.625, 1, 0.4375, 1.1875),
                    Shapes.box(1, 0.125, 1, 1.5, 0.4375, 1.1875)
            );
            default -> Shapes.empty();
        };
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape shape = Shapes.empty();
        Direction face = state.getValue(FACING);
        if (state.getValue(TOP)) {
            shape = Shapes.or(shape, SHAPES.get(Pair.of(0, face)));
        }
        if (state.getValue(BOTTOM)) {
            shape = Shapes.or(shape, SHAPES.get(Pair.of(1, face)));
        }
        return shape;
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData, Player player) {
        return new ItemStack(ModItems.CRIMSON_SHELF_FUNGUS.get());
    }
}
