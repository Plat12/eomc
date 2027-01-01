package net.plat12.essenceofminecraft.item.items.tools;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.network.PacketDistributor;
import net.plat12.essenceofminecraft.data.gen.advancement.ModAdvancements;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.ModUtils;
import net.plat12.essenceofminecraft.util.payload.servertoclient.EchoBellTimeStampPacket;
import org.jetbrains.annotations.Nullable;

import static net.plat12.essenceofminecraft.util.ModUtils.getClosestBlock;

public class EchoBellItem extends Item {
    public static final int SECONDS_OF_USE_UNTIL_BREAK = 150;
    public static final int MAX_DURABILITY = SECONDS_OF_USE_UNTIL_BREAK * 20;
    public static final int ECHO_BELL_SOUND_MS = 700;

    public EchoBellItem(Properties properties) {
        super(properties.durability(MAX_DURABILITY).rarity(Rarity.UNCOMMON));
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.BRUSH;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        int damage = stack.getDamageValue();
        if (damage > 0 && entity.tickCount % 10 == 0 && level.getBiome(entity.blockPosition()).is(Biomes.DEEP_DARK)) {
            stack.setDamageValue(damage - 10);
        }
    }

    @Override
    public void onUseTick(Level level, LivingEntity livingEntity, ItemStack stack, int remainingUseDuration) {
        if (!(level instanceof ServerLevel) || stack.nextDamageWillBreak()) {
            return;
        }

        stack.setDamageValue(stack.getDamageValue() + 1);

        CompoundTag data = livingEntity.getPersistentData();
        if (remainingUseDuration % 5 == 0) {
            double oreDistance = getClosestBlock(level, livingEntity.blockPosition(), 16,
                    s -> s.is(Tags.BlockItems.ORES.block()));
            data.putDouble("EchoBellDistance", oreDistance);
            if (oreDistance >= 0 && oreDistance <= 3 && livingEntity instanceof ServerPlayer player) {
                ModAdvancements.grantCriterion(player, "find_ore_with_echo_bell");
            }
        }
        double distance = data.getDoubleOr("EchoBellDistance", -1.0D);
        if (distance < 0) return;

        double progress = Math.clamp(1.0 - (distance / 16.0), 0.0, 1.0);

        double interval = Mth.lerp(1.0 - progress, 2.0, 40.0);
        double frequency = 1.0 / interval;

        double phase = data.getDoubleOr("EchoBellPhase", 0.0D);

        phase += frequency;

        if (phase >= 1.0) {
            phase -= 1.0;

            float pitch = (float) Mth.lerp(progress, 0.5D, 2D);
            float volume = (float) Mth.lerp(progress, 0.2D, 1D);

            SoundHelper.sound(ModSounds.ECHO_SHARD_PING).boundTo(livingEntity).withSource(SoundSource.PLAYERS)
                    .withVolume(volume).withPitch(pitch).play(level);
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(livingEntity, new EchoBellTimeStampPacket(
                    ModUtils.intRound((ECHO_BELL_SOUND_MS / pitch) / 50D), livingEntity.getUUID()));
        }

        data.putDouble("EchoBellPhase", phase);
    }

}
