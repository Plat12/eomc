package net.plat12.essenceofminecraft.block.blocks.functional;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ExplosionParticleInfo;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import net.plat12.essenceofminecraft.data.gen.advancement.ModAdvancements;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.ModUtils;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.function.BiConsumer;

import static net.plat12.essenceofminecraft.event.ModEvents.scheduleAction;
import static net.plat12.essenceofminecraft.util.ModUtils.toSlot;

public class PowderKegBlock extends Block {
    public static final float GUNPOWDER_EXPLOSION_POWER = 0.8f;
    public static final int GUNPOWDER_FUSE_TIME_TICKS = 16;
    public static final float MAX_PITCH = 1.5f;
    public static final float MIN_PITCH = 0.2f;
    public static final BooleanProperty IGNITED = BooleanProperty.create("ignited");
    public static final WeightedList<ExplosionParticleInfo> PARTICLES = WeightedList.<ExplosionParticleInfo>builder()
            .add(new ExplosionParticleInfo(ParticleTypes.CAMPFIRE_COSY_SMOKE, 0.5F, 1.0F))
            .add(new ExplosionParticleInfo(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, 1.0F, 1.0F))
            .build();
    private static final int MAX_POWDER = 20;
    public static final IntegerProperty GUNPOWDER_AMOUNT = IntegerProperty.create("gunpowder_amount", 0, MAX_POWDER);

    public PowderKegBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(IGNITED, false).setValue(GUNPOWDER_AMOUNT, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(IGNITED, GUNPOWDER_AMOUNT));
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(IGNITED)) {
            double x = pos.getX() + 0.3 + random.nextDouble() * 0.4;
            double y = pos.getY() + 1.05;
            double z = pos.getZ() + 0.3 + random.nextDouble() * 0.4;

            double velocityY = 0.02 + random.nextDouble() * 0.03;

            level.addParticle(ParticleTypes.SMOKE, x, y, z, 0.0, velocityY, 0.0);

            if (random.nextInt(5) == 0) {
                level.addParticle(ParticleTypes.LAVA,
                        pos.getX() + 0.4 + random.nextDouble() * 0.2,
                        pos.getY() + 1.05,
                        pos.getZ() + 0.4 + random.nextDouble() * 0.2,
                        0.0, 0.01, 0.0);
            }
        }
        super.animateTick(state, level, pos, random);
    }

    private void ignite(BlockState state, Level level, BlockPos pos) {
        if (state.getValue(IGNITED)) return;
        level.setBlock(pos, state.setValue(IGNITED, true), Block.UPDATE_ALL);
        float pitch = MAX_PITCH - (((float) state.getValue(GUNPOWDER_AMOUNT) / MAX_POWDER) * (MAX_PITCH - MIN_PITCH));
        SoundHelper.sound(ModSounds.POWDER_KEG_FIZZ).at(pos).withPitch(pitch).serverOnly().play(level);
        level.scheduleTick(pos, this, state.getValue(GUNPOWDER_AMOUNT) * GUNPOWDER_FUSE_TIME_TICKS);
    }

    private void explode(BlockState state, ServerLevel level, BlockPos pos) {
        level.removeBlock(pos, false);
        Vec3 explosionPos = Vec3.atCenterOf(pos);
        int gunpowderAmount = state.getValue(GUNPOWDER_AMOUNT);

        ServerExplosion explosion = new ServerExplosion(level, null,
                level.damageSources().explosion(null, null), null, explosionPos,
                gunpowderAmount * GUNPOWDER_EXPLOSION_POWER, false, Explosion.BlockInteraction.DESTROY);

        if (gunpowderAmount == MAX_POWDER) {
            ModAdvancements.grantCriteriaInSight(explosionPos, level, 48, "max_powder_keg");
        }

        ((ModUtils.DroplessExplosion) explosion).eomc$setNoDrops(true);

        if (!EventHooks.onExplosionStart(level, explosion)) {
            int blockCount = explosion.explode();
            sendExplosionToClients(level, explosion, explosionPos, blockCount);
        }
    }

    private void sendExplosionToClients(ServerLevel level, ServerExplosion explosion, Vec3 explosionPos, int blockCount) {
        ParticleOptions particleoptions = explosion.isSmall() ? ParticleTypes.EXPLOSION : ParticleTypes.EXPLOSION_EMITTER;
        for (ServerPlayer serverplayer : level.players()) {
            if (serverplayer.distanceToSqr(explosionPos) < 4096) {
                serverplayer.connection.send(new ClientboundExplodePacket(explosionPos, explosion.radius(), blockCount,
                        Optional.of(particleoptions), Optional.of(SoundEvents.GENERIC_EXPLODE), PARTICLES));
            }
        }
    }

    private boolean hasGunpowder(BlockState state) {
        return state.getValue(GUNPOWDER_AMOUNT) > 0;
    }

    private boolean isMaxGunpowder(BlockState state) {
        return state.getValue(GUNPOWDER_AMOUNT) >= MAX_POWDER;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(IGNITED)) {
            explode(state, level, pos);
        }
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (hasGunpowder(state) && !state.getValue(IGNITED) && stack.is(ItemTags.CREEPER_IGNITERS)) {
            SoundEvent sound = stack.is(Items.FIRE_CHARGE) ? SoundEvents.FIRECHARGE_USE : SoundEvents.FLINTANDSTEEL_USE;
            SoundHelper.sound(sound).at(pos).withPitch(0.7f, 1.5f).predictedBy(player).play(level);
            this.ignite(state, level, pos);

            if (stack.isDamageableItem()) {
                stack.hurtAndBreak(1, player, toSlot(hand));
            } else {
                stack.consume(1, player);
            }
            return InteractionResult.SUCCESS;
        } else if (!state.getValue(IGNITED) && stack.is(Items.GUNPOWDER) && !isMaxGunpowder(state)) {
            if (!player.hasInfiniteMaterials()) {
                stack.shrink(1);
            }

            int currentGunpowder = state.getValue(GUNPOWDER_AMOUNT);
            int newAmount = currentGunpowder + 1;
            BlockState filledState = state.setValue(GUNPOWDER_AMOUNT, newAmount);
            level.setBlock(pos, filledState, Block.UPDATE_ALL);

            float pitch = (MAX_PITCH - MIN_PITCH) * ((float) currentGunpowder / MAX_POWDER) + MIN_PITCH;
            SoundHelper.sound(ModSounds.POWDER_KEG_FILL).at(pos).withVolume(0.5f).withPitch(pitch).predictedBy(player)
                    .play(level);

            if (level.isClientSide()) {
                for (int i = 0; i < 3; i++) {
                    level.addParticle(ParticleTypes.POOF,
                            pos.getX() + 0.5 + (level.getRandom().nextDouble() - 0.5) * 0.3,
                            pos.getY() + 0.8,
                            pos.getZ() + 0.5 + (level.getRandom().nextDouble() - 0.5) * 0.3,
                            0.0, 0.02, 0.0);
                }
            }

            if (level.hasNeighborSignal(pos)) {
                this.ignite(filledState, level, pos);
            }

            return InteractionResult.SUCCESS;
        }

        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!state.getValue(IGNITED) && hasGunpowder(state) && player.isShiftKeyDown()) {
            int currentAmount = state.getValue(GUNPOWDER_AMOUNT);
            level.setBlock(pos, state.setValue(GUNPOWDER_AMOUNT, currentAmount - 1), Block.UPDATE_ALL);

            if (!level.isClientSide()) {
                ItemEntity itemEntity = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5,
                        new ItemStack(Items.GUNPOWDER));
                level.addFreshEntity(itemEntity);
            }

            SoundHelper.sound(ModSounds.POWDER_KEG_EMPTY).at(pos).withVolume(0.5f).withDefaultPitch().predictedBy(player)
                    .play(level);
            return InteractionResult.SUCCESS;
        }

        return super.useWithoutItem(state, level, pos, player, hitResult);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, @Nullable Orientation orientation, boolean movedByPiston) {
        if (hasGunpowder(state) && !state.getValue(IGNITED) && level.hasNeighborSignal(pos)) {
            this.ignite(state, level, pos);
        }
        super.neighborChanged(state, level, pos, neighborBlock, orientation, movedByPiston);
    }

    @Override
    protected void onExplosionHit(BlockState state, ServerLevel level, BlockPos pos, Explosion explosion, BiConsumer<ItemStack, BlockPos> dropConsumer) {
        if (hasGunpowder(state) && !state.getValue(IGNITED)) {
            level.scheduleTick(pos, this, 2 + level.getRandom().nextInt(3));
            level.setBlock(pos, state.setValue(IGNITED, true), Block.UPDATE_ALL);
            return;
        }
        super.onExplosionHit(state, level, pos, explosion, dropConsumer);
    }

    @Override
    public boolean onCaughtFire(BlockState state, Level level, BlockPos pos, @Nullable Direction direction, @Nullable LivingEntity igniter,
                                ItemStack ignitionItem) {
        if (hasGunpowder(state) && !state.getValue(IGNITED)) {
            this.ignite(state, level, pos);
            if (level instanceof ServerLevel serverLevel) {
                BlockPos kegPos = pos.immutable();
                scheduleAction(serverLevel, 1, () -> {
                    if (!serverLevel.getBlockState(kegPos).is(this)) {
                        explode(state, serverLevel, kegPos);
                    }
                });
            }
            return true;
        }
        return super.onCaughtFire(state, level, pos, direction, igniter, ignitionItem);
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return hasGunpowder(state);
    }


}