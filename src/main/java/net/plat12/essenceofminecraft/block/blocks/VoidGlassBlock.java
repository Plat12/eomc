package net.plat12.essenceofminecraft.block.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.plat12.essenceofminecraft.data.gen.advancement.ModAdvancements;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.misc.AutoStringRepresentable;
import net.plat12.essenceofminecraft.util.savedata.ThinSpotManager;
import org.jspecify.annotations.Nullable;

public class VoidGlassBlock extends TransparentBlock {
    public static final EnumProperty<BeamState> BEAM_X = EnumProperty.create("beam_x", BeamState.class);
    public static final EnumProperty<BeamState> BEAM_Y = EnumProperty.create("beam_y", BeamState.class);
    public static final EnumProperty<BeamState> BEAM_Z = EnumProperty.create("beam_z", BeamState.class);
    public static final int LIGHT_THRESHOLD = 8;

    public VoidGlassBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState()
                .setValue(BEAM_X, BeamState.NONE)
                .setValue(BEAM_Y, BeamState.NONE)
                .setValue(BEAM_Z, BeamState.NONE));
    }

    private static void updateBeams(Level level, BlockPos pos, BlockState state) {
        BlockState newState = state
                .setValue(BEAM_X, computeBeam(level, pos, Direction.Axis.X))
                .setValue(BEAM_Y, computeBeam(level, pos, Direction.Axis.Y))
                .setValue(BEAM_Z, computeBeam(level, pos, Direction.Axis.Z));
        level.setBlockAndUpdate(pos, newState);
        if (newState.getValue(BEAM_Y) == BeamState.POSITIVE) {
            level.scheduleTick(pos, newState.getBlock(), 45);
        }
    }

    private static BeamState computeBeam(Level level, BlockPos pos, Direction.Axis axis) {
        BlockPos posPos = pos.relative(axis, 1);
        BlockPos negPos = pos.relative(axis, -1);
        BlockState positive = level.getBlockState(posPos);
        BlockState negative = level.getBlockState(negPos);

        boolean posLight = positive.getLightEmission(level, posPos) >= LIGHT_THRESHOLD;
        boolean negLight = negative.getLightEmission(level, negPos) >= LIGHT_THRESHOLD;

        return posLight && !negLight && (negative.isEmpty() || negative.liquid()) ? BeamState.NEGATIVE :
                negLight && !posLight && (positive.isEmpty() || positive.liquid()) ? BeamState.POSITIVE
                        : BeamState.NONE;
    }

    public static int getLightLevel(BlockState state) {
        return state.getValue(BEAM_X) != BeamState.NONE
                || state.getValue(BEAM_Y) != BeamState.NONE
                || state.getValue(BEAM_Z) != BeamState.NONE ? LIGHT_THRESHOLD - 1 : 0;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(BEAM_X, BEAM_Y, BEAM_Z));
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        updateBeams(level, pos, state);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, block, orientation, movedByPiston);
        updateBeams(level, pos, state);
    }

    private static boolean isPointedAtEndSky(Level level, BlockPos pos, BlockState state) {
        return state.getValue(BEAM_Y) == BeamState.POSITIVE
                && level.dimension().equals(Level.END)
                && level.canSeeSky(pos.above())
                && ModConfig.Progression.End.SPAWN_VOID_FINGERS.get();
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(2) == 0 && isPointedAtEndSky(level, pos, state)) {
            SoundHelper.sound(ModSounds.VOID_GLASS_HUM).at(pos).withRange(24).withPitch(0.5f, 0.6f).clientOnly().play(level, random);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (isPointedAtEndSky(level, pos, state) && ThinSpotManager.tearOpen(level, pos, random)) {
            level.destroyBlock(pos, false);
            ModAdvancements.grantCriteriaInRange(pos, level, 16, "call_void_finger");
        } else if (state.getValue(BEAM_Y) == BeamState.POSITIVE && level.dimension().equals(Level.END)) {
            level.scheduleTick(pos, this, 45);
        }
    }

    @Override
    public @Nullable Integer getBeaconColorMultiplier(BlockState state, LevelReader level, BlockPos pos, BlockPos beaconPos) {
        return 0xFF96D0A4;
    }

    public enum BeamState implements AutoStringRepresentable {
        NONE,
        POSITIVE,
        NEGATIVE
    }
}
