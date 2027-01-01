package net.plat12.essenceofminecraft.block.blocks.functional;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.data.attachment.attachments.RescuerPos;
import net.plat12.essenceofminecraft.data.gen.advancement.ModAdvancements;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.ModUtils;

import java.util.Optional;

import static net.plat12.essenceofminecraft.event.ModEvents.scheduleAction;

public class EndRescuerBlock extends Block {

    public static final IntegerProperty CHARGES = BlockStateProperties.RESPAWN_ANCHOR_CHARGES;

    public EndRescuerBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(CHARGES, 0));
    }

    public static int getLightLevel(BlockState state) {
        return state.getValue(CHARGES) * 3;
    }

    public static void tryRescue(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        Optional<GlobalPos> rescuerPos = RescuerPos.get(player);
        if (rescuerPos.isEmpty()) return;

        BlockPos pos = rescuerPos.get().pos();
        ServerLevel rescuerLevel = player.level().getServer().getLevel(rescuerPos.get().dimension());
        if (rescuerLevel == null) return;
        BlockState rescuer = rescuerLevel.getBlockState(pos);

        if (!(rescuer.getBlock() instanceof EndRescuerBlock
                && rescuerLevel.isEmptyBlock(pos.above())
                && rescuerLevel.isEmptyBlock(pos.above(2)))) {
            player.sendSystemMessage(Component.translatable("tooltip.essenceofminecraft.rescuer.missing"));
            RescuerPos.remove(player);
            return;
        }

        int charges = rescuer.getValue(CHARGES);

        if (charges <= 0) {
            player.sendSystemMessage(Component.translatable("tooltip.essenceofminecraft.rescuer.not_charged"));
            return;
        }

        // past this point, the rescue is guaranteed to occur
        event.setCanceled(true);
        ModUtils.makeParticles(player, ParticleTypes.END_ROD);
        SoundHelper.sound(ModSounds.RESCUER_RESCUE).boundTo(player).withPitch(0.7f, 1.7f).predictedBy(player)
                .play(rescuerLevel);
        rescuerLevel.setBlockAndUpdate(pos, rescuer.setValue(CHARGES, charges - 1));
        player.setHealth((float) (player.getMaxHealth() * ModConfig.Machines.END_RESCUER_HEALTH.getAsDouble()));
        Vec3 teleportPos = Vec3.atBottomCenterOf(pos).add(0, 1, 0);
        player.teleportTo(rescuerLevel, teleportPos.x, teleportPos.y, teleportPos.z,
                Relative.ROTATION, 0.0f, 0.0f, true);
        ModUtils.reset(player, true);
        ModAdvancements.grantCriterion(player, "use_rescuer");
        scheduleAction(rescuerLevel, 1, () -> {
            SoundHelper.sound(ModSounds.RESCUER_RESCUE).boundTo(player).withPitch(0.7f, 1.7f).play(rescuerLevel);
            ModUtils.makeParticles(player, ParticleTypes.END_ROD);
        });

    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(CHARGES));
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
        level.getServer().getPlayerList().getPlayers().stream()
                .filter(p -> RescuerPos.matches(p, pos, level.dimension()))
                .forEach(RescuerPos::remove);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (RescuerPos.matches(player, pos, level.dimension())) {
            RescuerPos.remove(player);
            if (level.isClientSide()) {
                player.sendSystemMessage(Component.translatable("tooltip.essenceofminecraft.rescuer.remove"));
            }
            return InteractionResult.SUCCESS;
        }

        RescuerPos.set(player, pos, level);
        if (level.isClientSide()) {
            player.sendSystemMessage(Component.translatable("tooltip.essenceofminecraft.rescuer.set"));
        }
        SoundHelper.sound(ModSounds.RESCUER_SET).at(pos).withPitch(0.7f, 1.7f).clientOnly().play(level);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack itemStack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        int charges = state.getValue(CHARGES);
        if (charges < 4 && itemStack.is(ModBlocks.VOID_GLASS_BLOCK.asItem())) {
            level.setBlockAndUpdate(pos, state.setValue(CHARGES, charges + 1));
            SoundHelper.sound(ModSounds.VOID_GLASS_CHARGE).at(pos).withPitch(0.3f * (charges + 2)).clientOnly()
                    .play(level);
            itemStack.consume(1, player);
            return InteractionResult.SUCCESS;
        }
        return super.useItemOn(itemStack, state, level, pos, player, hand, hitResult);
    }
}