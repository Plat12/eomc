package net.plat12.essenceofminecraft.block.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

import java.util.ArrayList;
import java.util.List;

import static net.plat12.essenceofminecraft.particle.particles.TermiteParticle.trySpawnWanderingTermite;

public class TermiteMoundBlock extends Block {
    public static final BooleanProperty TERMITES = BooleanProperty.create("termites");
    public static final IntegerProperty AGE = BlockStateProperties.AGE_2;

    public TermiteMoundBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(TERMITES, false).setValue(AGE, 0));
    }

    public static int getTermiteCount(BlockState state) {
        return state.getValue(TERMITES) ? getTermiteCapacity(state) : 0;
    }

    public static int getTermiteCapacity(BlockState state) {
        return (1 + state.getValue(AGE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(TERMITES, AGE));
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (state.getValue(TERMITES)) {
            int age = state.getValue(AGE);
            int ageFactor = -age * 3 + 9;
            if (random.nextInt(ageFactor) == 0) {
                List<BlockPos> positions = new ArrayList<>();
                positions.add(pos);
                for (Direction dir : Direction.values()) {
                    positions.add(pos.relative(dir));
                }
                for (int i = 0; i < (age + 1) * 5; i++) {
                    trySpawnWanderingTermite(level, positions.get(random.nextInt(7)));
                }
            }
        }
    }
}
