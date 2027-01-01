package net.plat12.essenceofminecraft.block.blocks.functional;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.block.ModPoiTypes;
import net.plat12.essenceofminecraft.data.gen.advancement.ModAdvancements;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import org.jspecify.annotations.Nullable;

import java.util.Comparator;
import java.util.function.Supplier;

import static net.plat12.essenceofminecraft.util.ModUtils.fancyTeleport;
import static net.plat12.essenceofminecraft.util.ModUtils.getPoiInRange;

public class RunestoneBlock extends Block {
    public static final int RUNE_COUNT = 26;
    public static final int LAST_RUNE = RUNE_COUNT - 1;

    public static final IntegerProperty RUNE = IntegerProperty.create("rune", 0, LAST_RUNE);
    public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

    public RunestoneBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(RUNE, 0).setValue(FACING, Direction.NORTH).setValue(ACTIVE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING, RUNE, ACTIVE));
    }

    private static void setActive(Level level, BlockPos pos, boolean active) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof RunestoneBlock) || state.getValue(ACTIVE) == active) return;
        level.setBlockAndUpdate(pos, state.setValue(ACTIVE, active));
        Supplier<SoundEvent> sound = active ? ModSounds.RUNESTONE_ACTIVATE : ModSounds.RUNESTONE_DEACTIVATE;
        SoundHelper.sound(sound).at(pos).play(level);
        if (active) {
            // activation vfx
        } else {
            // deactivation vfx
        }
    }

    private static void cycleRune(Level level, BlockPos pos, BlockState state, boolean backwards) {
        int oldRune = state.getValue(RUNE);

        int newRune = backwards
                ? (oldRune - 1 + RUNE_COUNT) % RUNE_COUNT
                : (oldRune + 1) % RUNE_COUNT;

        level.setBlockAndUpdate(pos, state.setValue(RUNE, newRune));
        SoundHelper.sound(ModSounds.RUNESTONE_CHANGE).at(pos).withVolume(0.5f).play(level);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide()) {
            cycleRune(level, pos, state, player.isShiftKeyDown());
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, @Nullable Orientation orientation, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, orientation, movedByPiston);
        if (!level.isClientSide()) {
            setActive(level, pos, level.hasNeighborSignal(pos));
        }
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState onState, Entity entity) {
        super.stepOn(level, pos, onState, entity);
        if (!(level instanceof ServerLevel serverLevel && onState.getValue(ACTIVE))) return;
        int rune = onState.getValue(RUNE);
        getPoiInRange(serverLevel, ModPoiTypes.RUNESTONE.get(), pos,
                ModConfig.Machines.RUNESTONE_RANGE.getAsInt())
                .filter(p -> !p.equals(pos))
                .sorted(Comparator.<BlockPos>comparingDouble(p -> p.distSqr(pos)).thenComparingLong(BlockPos::asLong))
                .filter(p -> {
                    BlockState state = serverLevel.getBlockState(p);
                    return state.getBlock() instanceof RunestoneBlock && !state.getValue(ACTIVE)
                            && state.getValue(RUNE) == rune;
                })
                .findFirst().ifPresent(telepadPos -> {
                    fancyTeleport(entity, Vec3.atBottomCenterOf(telepadPos.above()), serverLevel, ModSounds.RUNESTONE_TELEPORT.get());
            if (entity instanceof ServerPlayer player) {
                ModAdvancements.grantCriterion(player, "runic_telepad");
            }
                });
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState()
                .setValue(FACING, context.getNearestLookingDirection().getOpposite())
                .setValue(ACTIVE, context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }
}
