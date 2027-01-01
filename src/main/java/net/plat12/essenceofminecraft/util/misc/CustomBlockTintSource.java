package net.plat12.essenceofminecraft.util.misc;

import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.commons.lang3.function.TriFunction;

import java.util.List;
import java.util.Objects;

public interface CustomBlockTintSource extends BlockTintSource {

    static CustomBlockTintSource create(TriFunction<BlockState, BlockAndTintGetter, BlockPos, Integer> function, int defaultColor) {
        return ((state, level, pos) -> Objects.requireNonNullElse(function.apply(state, level, pos), defaultColor));
    }

    static List<BlockTintSource> createAndWrap(TriFunction<BlockState, BlockAndTintGetter, BlockPos, Integer> function, int defaultColor) {
        return List.of(create(function, defaultColor));
    }

    static List<BlockTintSource> createAndWrap(TriFunction<BlockState, BlockAndTintGetter, BlockPos, Integer> function) {
        return createAndWrap(function, 0xFFFFFFFF);
    }

    int color(BlockState state, BlockAndTintGetter level, BlockPos pos);

    @Override
    default int color(BlockState blockState) {
        return color(blockState, null, null);
    }

    @Override
    default int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
        return color(state, level, pos);
    }
}
