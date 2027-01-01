package net.plat12.essenceofminecraft.block.blocks.functional.redstone;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Repairable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LightningRodBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.data.gen.advancement.ModAdvancements;
import net.plat12.essenceofminecraft.item.ModItems;
import net.plat12.essenceofminecraft.particle.ModParticles;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.misc.AutoStringRepresentable;

import static net.plat12.essenceofminecraft.event.ModEvents.scheduleAction;
import static net.plat12.essenceofminecraft.util.ModUtils.chargeItem;

public class AccumulatorBlock extends Block {
    public static final int MAX_CHARGE = 10;
    public static final EnumProperty<AccumulatorCharge> CHARGE_STATE = EnumProperty.create("charge_state", AccumulatorCharge.class);
    public static final IntegerProperty CHARGE = IntegerProperty.create("charge", 0, MAX_CHARGE);
    public static final int DISCHARGE_AMOUNT = MAX_CHARGE / 10;
    public static final int ROD_DISCHARGE_AMOUNT = DISCHARGE_AMOUNT * 2;
    public static final int ZAPPED_SPIKE_AMOUNT = 27;
    private static final int LIGHTNING_HEIGHT = 15;
    private static final int LIGHTNING_BRANCHES = 7;


    public AccumulatorBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(CHARGE_STATE, AccumulatorCharge.EMPTY).setValue(CHARGE, 0));
    }

    private static boolean discharge(int amount, BlockState state, Level level, BlockPos pos) {
        int currentCharge = state.getValue(CHARGE);
        int newCharge = currentCharge - amount;
        if (newCharge < 0) {
            return false;
        }
        BlockState newState = state.setValue(CHARGE, newCharge);
        level.setBlockAndUpdate(pos, newState);
        updateChargeState(newState, level, pos);
        SoundHelper.sound(ModSounds.ACCUMULATOR_AMBIENT).at(pos).withVolume(0.3f).withPitch(0.5f, 1.3f).clientOnly()
                .play(level);
        return true;
    }

    private static void updateChargeState(BlockState state, Level level, BlockPos pos) {
        int charge = state.getValue(CHARGE);
        AccumulatorCharge newChargeState = AccumulatorCharge.FULL;
        if (charge <= 0) {
            newChargeState = AccumulatorCharge.EMPTY;
        } else if (charge <= MAX_CHARGE / 4) {
            newChargeState = AccumulatorCharge.QUARTER;
        } else if (charge <= MAX_CHARGE / 2) {
            newChargeState = AccumulatorCharge.HALF;
        }
        level.setBlockAndUpdate(pos, state.setValue(CHARGE_STATE, newChargeState));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(CHARGE_STATE, CHARGE));
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block blockIn, Orientation fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, blockIn, fromPos, isMoving);
        BlockPos abovePos = pos.above();
        BlockState aboveState = level.getBlockState(abovePos);
        if (aboveState.getBlock() instanceof LightningRodBlock
                && aboveState.getValue(BlockStateProperties.POWERED)
                && aboveState.getValue(BlockStateProperties.FACING) == Direction.UP) {
            level.setBlockAndUpdate(pos, state.setValue(CHARGE_STATE, AccumulatorCharge.FULL).setValue(CHARGE, MAX_CHARGE));
            if (level instanceof ServerLevel s) {
                ModAdvancements.grantCriteriaInRange(pos, s, 64, "charge_accumulator");
            }
            return;
        }

        if (state.getValue(CHARGE_STATE) == AccumulatorCharge.FULL
                && level.hasNeighborSignal(pos) && level.getBlockState(pos.above()).isAir()) {
            level.setBlockAndUpdate(pos, ModBlocks.BROKEN_ACCUMULATOR.get().defaultBlockState());
            level.getServer().setWeatherParameters(0, 2000, true, true);
            SoundHelper.sound(ModSounds.ACCUMULATOR_BURST).at(pos).withDefaultPitch().play(level);
            if (level instanceof ServerLevel serverLevel) {
                for (int i = 0; i < 4; i++) {
                    scheduleAction(serverLevel, i * 10, () -> generateLightningBolt(serverLevel, pos));
                }
            }
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        int currentCharge = state.getValue(CHARGE);

        if (currentCharge > 0) {
            float chargePercentage = (float) currentCharge / MAX_CHARGE;

            int soundChance = Math.max(1, (int) (10 / chargePercentage));
            if (random.nextInt(soundChance) == 0) {
                float pitch = 0.5f + (chargePercentage * 0.5f);
                SoundHelper.sound(ModSounds.ACCUMULATOR_AMBIENT).at(pos).withVolume(0.3f).withPitch(pitch).play(level);
            }

            int maxParticles = 10;
            int particleCount = Math.max(1, (int) (maxParticles * chargePercentage));

            for (int i = 0; i < particleCount; i++) {
                double radius = 1.35D;
                double d0 = (double) pos.getX() + 0.5D + (random.nextDouble() * 2 - 1) * radius * 0.5D;
                double d1 = (double) pos.getY() + 0.5D + (random.nextDouble() * 2 - 1) * radius * 0.5D;
                double d2 = (double) pos.getZ() + 0.5D + (random.nextDouble() * 2 - 1) * radius * 0.5D;

                level.addParticle(ModParticles.ZAPPED_SPARK.get(), d0, d1, d2, 0.0D, 0.0D, 0.0D);
            }
        }
    }

    private void generateLightningBolt(ServerLevel level, BlockPos pos) {
        double startX = pos.getX() + 0.5D;
        double startY = pos.getY() + 1.0D;
        double startZ = pos.getZ() + 0.5D;

        generateJaggedLightningTrunk(level, startX, startY, startZ);

        RandomSource random = level.getRandom();
        for (int branch = 0; branch < LIGHTNING_BRANCHES; branch++) {
            double branchHeight = startY + ((double) (LIGHTNING_HEIGHT * (branch + 1)) / (LIGHTNING_BRANCHES + 1));

            double angle = (Math.TAU * branch / LIGHTNING_BRANCHES) + (random.nextDouble() - 0.5) * 0.5;
            double branchLength = LIGHTNING_HEIGHT * 0.4;

            double branchEndX = Math.cos(angle) * branchLength;
            double branchEndY = branchLength * 0.3;
            double branchEndZ = Math.sin(angle) * branchLength;

            generateJaggedLightningSegment(level, startX, branchHeight, startZ,
                    branchEndX, branchEndY, branchEndZ, 15);
        }
    }

    private void generateJaggedLightningTrunk(ServerLevel level, double startX, double startY, double startZ) {
        RandomSource random = level.getRandom();
        double currentX = startX;
        double currentY = startY;
        double currentZ = startZ;

        int trunkSegments = 6;
        double segmentHeight = (double) LIGHTNING_HEIGHT / trunkSegments;

        for (int segment = 0; segment < trunkSegments; segment++) {
            double nextX = currentX + (random.nextDouble() - 0.5) * 1.5;
            double nextY = currentY + segmentHeight;
            double nextZ = currentZ + (random.nextDouble() - 0.5) * 1.5;

            generateJaggedLightningSegment(level, currentX, currentY, currentZ,
                    nextX - currentX, nextY - currentY, nextZ - currentZ, 25);

            currentX = nextX;
            currentY = nextY;
            currentZ = nextZ;
        }
    }

    private void generateJaggedLightningSegment(ServerLevel level, double startX, double startY, double startZ,
                                                double deltaX, double deltaY, double deltaZ, int particleCount) {
        RandomSource random = level.getRandom();

        for (int i = 0; i <= particleCount; i++) {
            double progress = (double) i / particleCount;

            double x = startX + deltaX * progress;
            double y = startY + deltaY * progress;
            double z = startZ + deltaZ * progress;

            x += (random.nextDouble() - 0.5) * 0.3;
            z += (random.nextDouble() - 0.5) * 0.3;

            level.sendParticles(ModParticles.ZAPPED_SPARK.get(), x, y, z, 1, 0, 0, 0, 0);
        }
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
                                          BlockHitResult result) {
        if (stack.getItem() instanceof BlockItem blockItem
                && blockItem.getBlock() instanceof LightningRodBlock rod
                && discharge(ROD_DISCHARGE_AMOUNT, state, level, pos)) {
            Direction hitFace = result.getDirection();
            ItemStack spikes = new ItemStack(ModItems.ZAPPED_SPIKE.get(), ZAPPED_SPIKE_AMOUNT);
            popResourceFromFace(level, pos, hitFace, spikes);
            stack.consume(1, player);
            SoundHelper.sound(ModSounds.LIGHTNING_ROD_SHATTER).at(pos).withVolume(0.5f).withPitch(0.8f, 1.2f).serverOnly()
                    .play(level);
            if (level instanceof ServerLevel serverLevel) {
                int particleCount = 4 + level.getRandom().nextInt(8);
                Vec3 center = result.getLocation();
                BlockParticleOption particle = new BlockParticleOption(ParticleTypes.BLOCK, rod.defaultBlockState());
                for (int i = 0; i < particleCount; i++) {
                    double offsetX = (level.getRandom().nextDouble() - 0.5) * 0.4;
                    double offsetY = (level.getRandom().nextDouble() - 0.5) * 0.4;
                    double offsetZ = (level.getRandom().nextDouble() - 0.5) * 0.4;

                    double velocityX = (level.getRandom().nextDouble() - 0.5) * 0.3;
                    double velocityY = (level.getRandom().nextDouble() - 0.5) * 0.3;
                    double velocityZ = (level.getRandom().nextDouble() - 0.5) * 0.3;

                    serverLevel.sendParticles(particle,
                            center.x + offsetX,
                            center.y + offsetY,
                            center.z + offsetZ,
                            1,
                            velocityX, velocityY, velocityZ,
                            0.1
                    );
                }
            }
            return InteractionResult.SUCCESS;
        } else if (isCopperEquipment(stack)
                && discharge(DISCHARGE_AMOUNT, state, level, pos)) {
            chargeItem(stack, DISCHARGE_AMOUNT * 5);
            return InteractionResult.SUCCESS;
        }

        return super.useItemOn(stack, state, level, pos, player, hand, result);
    }

    private boolean isCopperEquipment(ItemStack stack) {
        Repairable repairable = stack.get(DataComponents.REPAIRABLE);
        return repairable != null && repairable.isValidRepairItem(new ItemStack(Items.COPPER_INGOT));
    }

    public enum AccumulatorCharge implements AutoStringRepresentable {
        FULL,
        HALF,
        QUARTER,
        EMPTY
    }
}
