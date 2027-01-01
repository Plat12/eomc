package net.plat12.essenceofminecraft.block.entity.entityblocks;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.plat12.essenceofminecraft.block.entity.entities.CaskBlockEntity;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.data.component.components.CaskData;
import net.plat12.essenceofminecraft.data.gen.advancement.ModAdvancements;
import net.plat12.essenceofminecraft.gui.menu.CaskMenu;
import net.plat12.essenceofminecraft.particle.particles.options.ColoredDripParticleOption;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.misc.AutoStringRepresentable;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

import static net.plat12.essenceofminecraft.util.ModUtils.doubleInRange;
import static net.plat12.essenceofminecraft.util.ModUtils.pluralTranslatable;

public class CaskBlock extends ExtendedEntityBlock {
    public static final EnumProperty<CaskState> CASK_STATE = EnumProperty.create("cask_state", CaskState.class);
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final String TOOLTIP_KEY = "tooltip.essenceofminecraft.cask";
    private static final VoxelShape NORTH_SHAPE = Shapes.or(
            Shapes.box(0.0625, 0, 0.0625, 0.9375, 0.875, 0.9375),    // barrel
            Shapes.box(0.4375, 0.125, 0, 0.5625, 0.25, 0.0625),      // tap neck
            Shapes.box(0.4375, 0, -0.125, 0.5625, 0.25, 0)           // tap
    );

    private static final VoxelShape SOUTH_SHAPE = Shapes.or(
            Shapes.box(0.0625, 0, 0.0625, 0.9375, 0.875, 0.9375),    // barrel
            Shapes.box(0.4375, 0.125, 0.9375, 0.5625, 0.25, 1),      // tap neck
            Shapes.box(0.4375, 0, 1, 0.5625, 0.25, 1.125)            // tap
    );

    private static final VoxelShape WEST_SHAPE = Shapes.or(
            Shapes.box(0.0625, 0, 0.0625, 0.9375, 0.875, 0.9375),    // barrel
            Shapes.box(0, 0.125, 0.4375, 0.0625, 0.25, 0.5625),      // tap neck
            Shapes.box(-0.125, 0, 0.4375, 0, 0.25, 0.5625)           // tap
    );

    private static final VoxelShape EAST_SHAPE = Shapes.or(
            Shapes.box(0.0625, 0, 0.0625, 0.9375, 0.875, 0.9375),    // barrel
            Shapes.box(0.9375, 0.125, 0.4375, 1, 0.25, 0.5625),      // tap neck
            Shapes.box(1, 0, 0.4375, 1.125, 0.25, 0.5625)            // tap
    );

    public CaskBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(CASK_STATE, CaskState.NO_CORKS).setValue(FACING, Direction.NORTH));
    }

    public static void appendHoverText(ItemStack stack, Consumer<Component> tooltipComponents) {
        CaskData caskData = stack.get(ModDataComponents.CASK_DATA);
        if (caskData == null) return;

        if (!caskData.wine().isEmpty() && caskData.wineAmount() > 0) {
            tooltipComponents.accept(pluralTranslatable(TOOLTIP_KEY + ".contains", caskData.wineAmount(),
                    Component.translatable(caskData.wine().getItem().getDescriptionId() + ".contents"))
                    .withStyle(ChatFormatting.GRAY));
        } else if (caskData.sealingTime() != 0L) {
            tooltipComponents.accept(Component.translatable(
                    TOOLTIP_KEY + ".fermenting").withStyle(ChatFormatting.GRAY));
        }
    }

    @Override
    protected MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
        CaskBlockEntity be = (CaskBlockEntity) level.getBlockEntity(pos);
        return new SimpleMenuProvider((containerId, playerInventory, player) ->
                new CaskMenu(containerId, playerInventory, be), Component.translatable("menu.essenceofminecraft.cask.title"));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.getBlockEntity(pos) instanceof CaskBlockEntity be
                && !be.isFermenting() && !be.hasWine()) {
            if (player instanceof ServerPlayer p) {
                p.openMenu(getMenuProvider(state, level, pos));
            }
            SoundHelper.sound(ModSounds.CASK_OPEN).at(pos).withVolume(0.6f).withPitch(0.6f, 1.2f).serverOnly()
                    .play(level);
            return InteractionResult.SUCCESS;
        }
        return super.useWithoutItem(state, level, pos, player, hitResult);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING, CASK_STATE));
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new CaskBlockEntity(blockPos, blockState);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return !state.getValue(CASK_STATE).hasWine();
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof CaskBlockEntity be && be.isFermenting()
                && !state.getValue(CASK_STATE).hasWine()) {
            be.updateFermentation();
            double fermentationProgress = be.getFermentationProgress();

            CaskState currentState = state.getValue(CASK_STATE);
            BlockState newState = state;

            if (fermentationProgress >= 0.25 && currentState == CaskState.NO_CORKS) {
                newState = state.setValue(CASK_STATE, CaskState.ONE_CORK);
            } else if (fermentationProgress >= 0.5 && currentState == CaskState.ONE_CORK) {
                newState = state.setValue(CASK_STATE, CaskState.TWO_CORKS);
            } else if (fermentationProgress >= 0.75 && currentState == CaskState.TWO_CORKS) {
                newState = state.setValue(CASK_STATE, CaskState.THREE_CORKS);
            } else if (fermentationProgress >= 1.0 && currentState == CaskState.THREE_CORKS) {
                newState = state.setValue(CASK_STATE, CaskState.FILLED_100);
            }

            if (newState != state) {
                spawnCorkPopParticles(level, pos, newState.getValue(CASK_STATE), newState.getValue(FACING));
                level.setBlockAndUpdate(pos, newState);
                SoundHelper.sound(ModSounds.CASK_CORK_POP).at(pos).withPitch(0.3f, 0.8f).play(level);
            }
        }
    }

    private void spawnCorkPopParticles(ServerLevel level, BlockPos pos, CaskState state, Direction facing) {
        Direction direction = switch (state) {
            case ONE_CORK -> facing.getOpposite();
            case TWO_CORKS -> facing.getCounterClockWise();
            case THREE_CORKS -> facing.getClockWise();
            default -> Direction.UP;
        };
        Vec3 blockCenter = Vec3.atCenterOf(pos);
        double distanceFromCenter = 0.46875D;
        double corkHalfSide = 0.25D;
        Vec3 corkCenter = switch (direction) {
            case SOUTH -> blockCenter.add(0, 0, distanceFromCenter);
            case WEST -> blockCenter.add(-distanceFromCenter, 0, 0);
            case NORTH -> blockCenter.add(0, 0, -distanceFromCenter);
            case EAST -> blockCenter.add(distanceFromCenter, 0, 0);
            default -> blockCenter.add(0, distanceFromCenter, 0);
        };

        Vec3 up, right;

        switch (direction) {
            case NORTH, SOUTH -> {
                up = new Vec3(0, 1, 0);
                right = new Vec3(1, 0, 0);
            }
            case EAST, WEST -> {
                up = new Vec3(0, 1, 0);
                right = new Vec3(0, 0, 1);
            }
            default -> {
                up = new Vec3(0, 0, 1);
                right = new Vec3(1, 0, 0);
            }
        }

        int particlesPerSide = level.getRandom().nextIntBetweenInclusive(4, 12);

        for (int i = 0; i < particlesPerSide * 4; i++) {
            double perimeterPosition = (double) i / (particlesPerSide * 4);

            Vec3 particlePos;
            if (perimeterPosition < 0.25) {
                double t = perimeterPosition * 4;
                particlePos = corkCenter.add(
                        right.scale((t * 2 - 1) * corkHalfSide).add(
                                up.scale(corkHalfSide)));
            } else if (perimeterPosition < 0.5) {
                double t = (perimeterPosition - 0.25) * 4;
                particlePos = corkCenter.add(
                        right.scale(corkHalfSide).add(
                                up.scale((1 - t * 2) * corkHalfSide)));
            } else if (perimeterPosition < 0.75) {
                double t = (perimeterPosition - 0.5) * 4;
                particlePos = corkCenter.add(
                        right.scale((1 - t * 2) * corkHalfSide).add(
                                up.scale(-corkHalfSide)));
            } else {
                double t = (perimeterPosition - 0.75) * 4;
                particlePos = corkCenter.add(
                        right.scale(-corkHalfSide).add(
                                up.scale((t * 2 - 1) * corkHalfSide)));
            }


            level.sendParticles(
                    ParticleTypes.DUST_PLUME,
                    particlePos.x, particlePos.y, particlePos.z,
                    1,
                    0, 0, 0,
                    0.02
            );
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!(level.getBlockEntity(pos) instanceof CaskBlockEntity be)
                || level.getRandom().nextInt(10) != 0) return;
        if (be.isFermenting() && !be.hasWine()) {
            SoundHelper.sound(ModSounds.CASK_BUBBLE).at(pos.getX() + 0.5f, pos.getY(), pos.getZ() + 0.5f)
                    .withVolume(0.5f).withPitch(0.4f, 0.7f).play(level);
        } else if (be.hasWine()) {
            // this is the center of the tap's hole
            Vec3 tapPos = getTapPos(pos, state.getValue(FACING));
            double tapWidth = 0.03125D;
            int wineColor = be.getWineColor();
            int particleCount = level.getRandom().nextIntBetweenInclusive(1, 3);
            for (int i = 0; i < particleCount; i++) {
                double xOffset = tapPos.x + doubleInRange(-tapWidth, tapWidth, random);
                double zOffset = tapPos.z + doubleInRange(-tapWidth, tapWidth, random);
                ColoredDripParticleOption particle = new ColoredDripParticleOption(wineColor, 0.85f);
                level.addParticle(particle, xOffset, tapPos.y, zOffset, 0.0D, 0.0D, 0.0D);
            }
        }
    }

    private Vec3 getTapPos(BlockPos blockPos, Direction facing) {
        Vec3 pos = Vec3.atBottomCenterOf(blockPos).add(0, -0.0625D, 0);
        double distanceFromCenter = 0.5625D;
        switch (facing) {
            case SOUTH -> pos = pos.add(0, 0, distanceFromCenter);
            case WEST -> pos = pos.add(-distanceFromCenter, 0, 0);
            case NORTH -> pos = pos.add(0, 0, -distanceFromCenter);
            case EAST -> pos = pos.add(distanceFromCenter, 0, 0);
        }
        return pos;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case SOUTH -> SOUTH_SHAPE;
            case WEST -> WEST_SHAPE;
            case EAST -> EAST_SHAPE;
            default -> NORTH_SHAPE;
        };
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (level.getBlockEntity(pos) instanceof CaskBlockEntity be) {
            if (be.hasWine()) {
                updatePercentage(state, level, pos, be.getFillPercentage());
            } else if (be.isFermenting()) {
                CaskState currentState = state.getValue(CASK_STATE);
                CaskState newState = CaskState.getCorksFromPercentage(be.getFermentationProgress());
                if (newState != currentState) {
                    level.setBlockAndUpdate(pos, state.setValue(CASK_STATE, newState));
                }
            }
        }
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (hitResult.getDirection() == state.getValue(FACING)
                && stack.is(Items.GLASS_BOTTLE)
                && state.getValue(CASK_STATE).hasWine()
                && level.getBlockEntity(pos) instanceof CaskBlockEntity be
                && be.hasWine()) {
            ItemStack wine = be.dispenseBottle();
            if (!wine.isEmpty()) {
                updatePercentage(state, level, pos, be.getFillPercentage());
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, wine));
                SoundHelper.sound(ModSounds.CASK_POUR).at(pos).withPitch(0.3f, 1.0f).serverOnly()
                        .play(level);
                if (player instanceof ServerPlayer serverPlayer) {
                    ModAdvancements.grantCriterion(serverPlayer, "ferment_wine");
                }
                return InteractionResult.SUCCESS;
            }

        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);

    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean isMoving) {
        super.affectNeighborsAfterRemoval(state, level, pos, isMoving);
        level.removeBlockEntity(pos);
    }

    private void updatePercentage(BlockState state, Level level, BlockPos pos, double fillPercentage) {
        CaskState currentState = state.getValue(CASK_STATE);
        CaskState newState = CaskState.getFilledFromPercentage(fillPercentage);
        if (newState != currentState) {
            level.setBlockAndUpdate(pos, state.setValue(CASK_STATE, newState));
        }
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    public enum CaskState implements AutoStringRepresentable {
        NO_CORKS,
        ONE_CORK,
        TWO_CORKS,
        THREE_CORKS,
        FILLED_100,
        FILLED_80,
        FILLED_66,
        FILLED_50,
        FILLED_33,
        FILLED_16,
        FILLED_0;

        public static CaskState getFilledFromPercentage(double percentage) {
            if (percentage <= 0) return NO_CORKS;
            percentage = percentage * 100;
            if (percentage >= 100) return FILLED_100;

            int segment = (int) (percentage / (100.0 / 6));

            return switch (segment) {
                case 5 -> FILLED_80;  // 83.33...%
                case 4 -> FILLED_66;  // 66.66...%
                case 3 -> FILLED_50;  // 50%
                case 2 -> FILLED_33;  // 33.33...%
                case 1 -> FILLED_16;  // 16.66...%
                default -> FILLED_0;  // less than 16.66...%
            };
        }

        public static CaskState getCorksFromPercentage(double percentage) {
            if (percentage <= 0) return NO_CORKS;
            percentage = percentage * 100;
            if (percentage >= 100) return FILLED_100;
            if (percentage >= 75) return THREE_CORKS;
            if (percentage >= 50) return TWO_CORKS;
            if (percentage >= 25) return ONE_CORK;
            return NO_CORKS;
        }


        public boolean hasWine() {
            return this.ordinal() > 3;
        }
    }
}
