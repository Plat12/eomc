package net.plat12.essenceofminecraft.block.blocks;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Prediction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.ItemAbilities;
import net.plat12.essenceofminecraft.item.items.DustItem;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.helpers.StableInterpolation;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractDustBlock extends Block implements SimpleWaterloggedBlock {
    public static final int MAX_LEVEL = 17;
    public static final IntegerProperty LEVEL = IntegerProperty.create("level", 1, MAX_LEVEL);
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    protected static final int SPREADING_DELAY = 2;
    protected static final int MOUNDING_LIMIT = 2;
    private static final VoxelShape[] SHAPES = Block.boxes(MAX_LEVEL, level ->
            Block.box(0.0D, 0.0D, 0.0D, 16.0D, level <= 1 ? 0.01D : level - 1, 16.0D));

    public AbstractDustBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(LEVEL, MAX_LEVEL).setValue(WATERLOGGED, false));
    }

    private static StableInterpolation conversionCurve(double atOneLayer, double atMaxLevel) {
        return new StableInterpolation(List.of(
                new StableInterpolation.Point(1, atOneLayer),
                new StableInterpolation.Point(MAX_LEVEL, atMaxLevel)));
    }

    protected static void playConversionEffects(Level level, BlockPos pos, int dustLevel, SoundHelper sound, double particleHeight, ParticleOptions... particles) {
        float volume = (float) conversionCurve(2.5, 0.8).evaluate(dustLevel);
        float pitch = (float) conversionCurve(2, 0.3).evaluate(dustLevel);
        sound.at(pos).withVolume(volume).withPitch(pitch, pitch + 0.4f).serverOnly().play(level);

        if (level instanceof ServerLevel serverLevel) {
            int particleCount = (int) conversionCurve(25, 5).evaluate(dustLevel);
            for (ParticleOptions particle : particles) {
                serverLevel.sendParticles(particle,
                        pos.getX() + 0.5, pos.getY() + particleHeight, pos.getZ() + 0.5, particleCount, 0, 0, 0, 0.1);
            }
        }
    }

    protected abstract void playSpreadSound(Level level, BlockPos pos);

    protected abstract boolean shouldConvertOnContact(Level level, BlockPos pos, BlockState state, BlockState neighborState);

    protected abstract void convertBlock(Level level, BlockPos pos, int dustLevel);

    protected abstract Item getDustItem();

    public static boolean isWaterSource(Level level, BlockPos pos) {
        return level.getFluidState(pos).is(Fluids.WATER);
    }

    private static int indexOfLowest(int[] levels) {
        int lowest = 0;
        for (int i = 1; i < levels.length; i++) {
            if (levels[i] < levels[lowest]) {
                lowest = i;
            }
        }
        return lowest;
    }

    protected abstract void playAddDustSound(Level level, BlockPos pos);

    protected Item getClumpItem() {
        return null;
    }

    protected int getClumpValue() {
        return 1;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(LEVEL)];
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        int dustLevel = state.getValue(LEVEL);

        if (stack.getItem() == Items.FLINT_AND_STEEL && canIgnite(state)) {
            convertBlock(level, pos, dustLevel);
            SoundHelper.sound(SoundEvents.FLINTANDSTEEL_USE).at(pos).withPitch(0.8f, 1.2f).serverOnly().play(level);
            EquipmentSlot slot = hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
            stack.hurtAndBreak(1, player, slot);
            return InteractionResult.SUCCESS;
        } else if (stack.getItem() == Items.FIRE_CHARGE && canIgnite(state)) {
            convertBlock(level, pos, dustLevel);
            SoundHelper.sound(SoundEvents.FIRECHARGE_USE).at(pos).withPitch(0.8f, 1.2f).serverOnly().play(level);
            stack.consume(1, player);
            return InteractionResult.SUCCESS;
        } else if (stack.canPerformAction(ItemAbilities.SHOVEL_DIG)) {
            scoopLayer(stack, level, pos, dustLevel, player, hand);
            return InteractionResult.SUCCESS;
        } else {
            int dustToAdd = 0;
            if (stack.getItem() == getDustItem() && dustLevel < MAX_LEVEL) {
                dustToAdd = 1;
            } else if (getClumpItem() != null && stack.getItem() == getClumpItem()
                    && dustLevel <= MAX_LEVEL - getClumpValue()) {
                dustToAdd = getClumpValue();
            }

            if (dustToAdd > 0) {
                setDust(level, pos, dustLevel + dustToAdd);
                playAddDustSound(level, pos);
                stack.consume(1, player);
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }

    private void scoopLayer(ItemStack shovel, Level level, BlockPos pos, int dustLevel, Player player, InteractionHand hand) {
        if (dustLevel == 1) {
            level.removeBlock(pos, false);
        } else {
            setDust(level, pos, dustLevel - 1);
        }
        if (!level.isClientSide()) {
            playSpreadSound(level, pos);
            player.getInventory().placeItemBackInInventory(new ItemStack(getDustItem()), Prediction.SERVER_ONLY);
        }
        shovel.hurtAndBreak(1, player,
                hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
    }

    protected boolean canIgnite(BlockState state) {
        return true;
    }

    @Override
    protected void onProjectileHit(Level level, BlockState state, BlockHitResult hitResult, Projectile projectile) {
        igniteFromProjectile(level, state, hitResult.getBlockPos(), projectile);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext pContext) {
        return state.getValue(LEVEL) == 1 ? Shapes.empty() : this.getShape(state, level, pos, pContext);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier, boolean isPrecise) {
        if (state.getValue(LEVEL) == 1 && entity instanceof Projectile projectile
                && projectile.getY() <= pos.getY() + 0.1) {
            igniteFromProjectile(level, state, pos, projectile);
        }
    }

    private void igniteFromProjectile(Level level, BlockState state, BlockPos pos, Projectile projectile) {
        if (level instanceof ServerLevel serverLevel && projectile.isOnFire() && canIgnite(state)
                && projectile.mayInteract(serverLevel, pos)) {
            convertBlock(level, pos, state.getValue(LEVEL));
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LEVEL, WATERLOGGED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(WATERLOGGED, isWaterSource(context.getLevel(), context.getClickedPos()));
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource() : super.getFluidState(state);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        return state.getValue(LEVEL) == 1 && !(context.getItemInHand().getItem() instanceof DustItem);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        level.scheduleTick(pos, this, SPREADING_DELAY);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block blockIn, Orientation fromPos, boolean isMoving) {
        level.scheduleTick(pos, this, SPREADING_DELAY);
        super.neighborChanged(state, level, pos, blockIn, fromPos, isMoving);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        spreadDust(level, pos, state);
    }

    private void setDust(Level level, BlockPos pos, int dustLevel) {
        BlockState oldState = level.getBlockState(pos);
        BlockState newState;
        if (oldState.is(this)) {
            newState = oldState.setValue(LEVEL, dustLevel);
        } else {
            if (!oldState.isAir() && !oldState.liquid()) {
                level.destroyBlock(pos, true);
            }
            newState = this.defaultBlockState().setValue(LEVEL, dustLevel).setValue(WATERLOGGED, isWaterSource(level, pos));
        }
        if (!level.isClientSide()) {
            pushEntitiesUp(oldState, newState, level, pos);
        }
        level.setBlockAndUpdate(pos, newState);
    }

    protected int getMoundingLimit(ServerLevel serverLevel) {
        return MOUNDING_LIMIT;
    }

    private void spreadDust(ServerLevel level, BlockPos pos, BlockState state) {
        int currentLevel = state.getValue(LEVEL);

        for (Direction direction : Direction.values()) {
            BlockState neighborState = level.getBlockState(pos.relative(direction));
            if (shouldConvertOnContact(level, pos, state, neighborState)) {
                convertBlock(level, pos, currentLevel);
                return;
            }
        }

        if (tryVerticalSpread(level, pos, state, currentLevel)) {
            return;
        }

        if (currentLevel <= 1) {
            return;
        }

        if (spreadHorizontally(level, pos, currentLevel)) {
            playSpreadSound(level, pos);
        }
    }

    private boolean tryVerticalSpread(Level level, BlockPos pos, BlockState state, int currentLevel) {
        BlockPos belowPos = pos.below();
        BlockState belowState = level.getBlockState(belowPos);

        if (belowState.canBeReplaced()) {
            level.removeBlock(pos, false);
            setDust(level, belowPos, currentLevel);
            playSpreadSound(level, pos);
            return true;
        }

        if (belowState.is(this)) {
            int belowLevel = belowState.getValue(LEVEL);
            int transferAmount = Math.min(currentLevel, MAX_LEVEL - belowLevel);

            if (transferAmount > 0) {
                if (transferAmount == currentLevel) {
                    level.removeBlock(pos, false);
                } else {
                    level.setBlockAndUpdate(pos, state.setValue(LEVEL, currentLevel - transferAmount));
                    level.scheduleTick(pos, this, SPREADING_DELAY);
                }
                setDust(level, belowPos, belowLevel + transferAmount);
                level.scheduleTick(belowPos, this, SPREADING_DELAY);
                playSpreadSound(level, pos);
                return true;
            }
        }
        return false;
    }

    private boolean spreadHorizontally(ServerLevel level, BlockPos pos, int currentLevel) {
        RandomSource random = level.getRandom();
        int moundingLimit = Math.max(MOUNDING_LIMIT, getMoundingLimit(level)) + random.nextIntBetweenInclusive(-1, 1);

        List<BlockPos> targets = new ArrayList<>(4);
        IntList targetLevels = new IntArrayList(4);
        for (Direction direction : Direction.Plane.HORIZONTAL.shuffledCopy(random)) {
            BlockPos targetPos = pos.relative(direction);
            BlockState targetState = level.getBlockState(targetPos);
            boolean isDust = targetState.is(this);
            if (isDust || targetState.canBeReplaced()) {
                targets.add(targetPos);
                int targetLevel = isDust ? targetState.getValue(LEVEL) : 0;
                targetLevels.add(targetLevel);
            }
        }
        if (targets.isEmpty()) {
            return false;
        }

        int[] newLevels = targetLevels.toIntArray();
        int remaining = currentLevel;
        int lowest = indexOfLowest(newLevels);
        while (remaining > newLevels[lowest] + moundingLimit) {
            newLevels[lowest]++;
            remaining--;
            lowest = indexOfLowest(newLevels);
        }
        if (remaining == currentLevel) {
            return false;
        }

        setDust(level, pos, remaining);
        level.scheduleTick(pos, this, SPREADING_DELAY);
        for (int i = 0; i < newLevels.length; i++) {
            if (newLevels[i] != targetLevels.getInt(i)) {
                setDust(level, targets.get(i), newLevels[i]);
                level.scheduleTick(targets.get(i), this, SPREADING_DELAY);
            }
        }
        return true;
    }
}
