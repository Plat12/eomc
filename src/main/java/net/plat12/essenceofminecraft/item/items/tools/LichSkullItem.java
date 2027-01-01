package net.plat12.essenceofminecraft.item.items.tools;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.data.gen.advancement.ModAdvancements;
import net.plat12.essenceofminecraft.entity.entities.raiser.goal.ReviveDeathGoal;
import net.plat12.essenceofminecraft.entity.entities.raiser.util.DeathChangeType;
import net.plat12.essenceofminecraft.entity.entities.raiser.util.DeathQueue;
import net.plat12.essenceofminecraft.particle.ModParticles;
import net.plat12.essenceofminecraft.particle.particles.options.SplineParticleOption;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.spline.generators.SplineGeneratorType;
import org.apache.commons.lang3.mutable.MutableInt;

import java.util.stream.IntStream;

import static net.plat12.essenceofminecraft.util.ModUtils.doubleInRange;

public class LichSkullItem extends Item {
    public static final int CAPACITY = 4;
    private static final double REVIVE_DISTANCE = 2.75;
    public static final Vec3[] REVIVE_OFFSETS = IntStream.range(0, CAPACITY)
            .mapToObj(i -> {
                double angle = i * (Math.TAU / CAPACITY);
                return new Vec3(
                        Math.sin(angle) * REVIVE_DISTANCE,
                        0,
                        Math.cos(angle) * REVIVE_DISTANCE
                );
            })
            .toArray(Vec3[]::new);
    private static final int MAX_REVIVES = 16 * CAPACITY;

    public LichSkullItem(Properties properties) {
        super(properties.rarity(Rarity.RARE)
                .component(ModDataComponents.STORED_DEATHS, new DeathQueue(4))
                .durability(MAX_REVIVES));
    }

    public static void vfx(Level level, LivingEntity wielder, Vec3 deathPos, DeathChangeType changeType) {
        Vec3 skullPos = getSkullPosition(wielder);

        undeadPuff(level, skullPos, 0.05, 8);

        if (changeType == DeathChangeType.ADDED || changeType == DeathChangeType.SWAPPED) {
            undeadPuff(level, deathPos.add(0, 1.5, 0), 0.05, 8);

            undeadSpline(level, deathPos.add(0, 1.5, 0), skullPos, 0.15, 10, 1);
        }

        if (changeType == DeathChangeType.REVIVED) {
            undeadPuff(level, deathPos.add(0, 1.5, 0), 0.05, 8);

            undeadSpline(level, skullPos, deathPos.add(0, 1.5, 0), 0.15, 10, 1);
        }

        SoundEvent wielderSound = null;
        SoundEvent deathSound = null;

        switch (changeType) {
            case ADDED, SWAPPED -> {
                wielderSound = ModSounds.RAISER_ADD_DEATH.get();
                deathSound = ModSounds.RAISER_ADD_DEATH.get();
            }
            case REMOVED -> {
                wielderSound = ModSounds.RAISER_REMOVE_DEATH.get();
            }
            case REVIVED -> {
                wielderSound = ModSounds.RAISER_REMOVE_DEATH.get();
                deathSound = ModSounds.RAISER_REVIVE.get();
            }
        }

        if (wielderSound != null) {
            SoundHelper.sound(wielderSound).at(wielder.blockPosition()).withSource(SoundSource.PLAYERS)
                    .withPitch(0.7f, 1.2f).play(level, wielder.getRandom());
        }

        if (deathSound != null) {
            SoundHelper.sound(deathSound).at(BlockPos.containing(deathPos)).withSource(SoundSource.PLAYERS)
                    .withPitch(0.7f, 1.2f).play(level, wielder.getRandom());
        }
    }

    private static Vec3 getSkullPosition(LivingEntity wielder) {
        Vec3 lookVec = wielder.getLookAngle();
        return wielder.position().add(0, wielder.getEyeHeight() * 0.7, 0)
                .add(lookVec.x * 0.5, 0, lookVec.z * 0.5);
    }

    private static void undeadSpline(Level level, Vec3 start, Vec3 end, double speed, int count, int spacing) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        new SplineParticleOption(end, speed, SplineGeneratorType.ARC, ModParticles.UNDEAD_SPLINE.get(), count, spacing)
                .send(serverLevel, start);
    }

    private static void undeadPuff(Level level, Vec3 location, double speed, int count) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        serverLevel.sendParticles(ModParticles.UNDEAD.get(), location.x, location.y, location.z,
                count, 0, 0, 0, speed);
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.BOW;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return ReviveDeathGoal.REVIVE_DURATION
                * stack.getOrDefault(ModDataComponents.STORED_DEATHS, new DeathQueue(0)).size();
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        DeathQueue deaths = stack.getOrDefault(ModDataComponents.STORED_DEATHS, new DeathQueue(0));

        if (!deaths.isEmpty()) {
            player.startUsingItem(hand);
            return InteractionResult.CONSUME;
        }

        return InteractionResult.FAIL;
    }

    @Override
    public void onUseTick(Level level, LivingEntity wielder, ItemStack stack, int remainingUseDuration) {
        DeathQueue deaths = stack.getOrDefault(ModDataComponents.STORED_DEATHS, new DeathQueue(0));
        if (deaths.isEmpty()) return;

        int totalDuration = getUseDuration(stack, wielder);
        int usedTicks = totalDuration - remainingUseDuration;
        double progress = (double) usedTicks / totalDuration;

        tickWhileCharging(level, wielder, deaths, usedTicks, progress);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity wielder) {
        if (level.isClientSide()) return stack;
        DeathQueue deaths = stack.get(ModDataComponents.STORED_DEATHS);
        if (deaths != null && deaths.capacity() == CAPACITY && !deaths.isEmpty()) {

            int remainingDurability = stack.getMaxDamage() - stack.getDamageValue();
            int deathCount = deaths.size();
            int revivesToPerform = Math.min(deathCount, remainingDurability);

            int newDamage = stack.getDamageValue() + revivesToPerform;
            if (newDamage >= stack.getMaxDamage()) {
                stack.shrink(1);
            } else {
                stack.setDamageValue(newDamage);
            }

            MutableInt i = new MutableInt();
            Vec3 origin = wielder.position();
            deaths.forEach(d -> {
                int index = i.getAndIncrement();
                if (index < revivesToPerform) {
                    Vec3 revivePos = origin.add(REVIVE_OFFSETS[index]);
                    d.revive(revivePos, level, wielder);
                    vfx(level, wielder, revivePos, DeathChangeType.REVIVED);
                }
            });

            stack.set(ModDataComponents.STORED_DEATHS, new DeathQueue(CAPACITY));

            if (wielder instanceof ServerPlayer serverPlayer) {
                ModAdvancements.grantCriterion(serverPlayer, "use_lich_skull");
            }
        }

        return stack;
    }

    private void tickWhileCharging(Level level, LivingEntity wielder, DeathQueue deaths, int chargingTicks, double progress) {


        int splineInterval = (int) Math.max(2, 10 - (progress * 8));

        if (chargingTicks % splineInterval == 0) {
            Vec3 wielderPos = getSkullPosition(wielder);

            MutableInt i = new MutableInt();
            Vec3 origin = wielder.position();
            deaths.forEach(d -> {
                Vec3 targetPos = origin.add(REVIVE_OFFSETS[i.getAndIncrement()]).add(
                        doubleInRange(-0.3, 0.3, wielder.getRandom()),
                        1.5,
                        doubleInRange(-0.3, 0.3, wielder.getRandom())
                );

                double splineSpeed = 0.1 + (progress * 0.2);
                int splineCount = 3 + (int) (progress * 7);
                int splineSpacing = (int) Math.max(1, 3 - (progress * 2));

                undeadSpline(level, wielderPos, targetPos, splineSpeed, splineCount, splineSpacing);
            });

            float pitch = (float) Mth.lerp(progress, 0.7f, 1.3f);
            SoundHelper.sound(ModSounds.RAISER_REVIVE_CHARGE).withPitch(pitch).playFrom(wielder);
        }

        if (chargingTicks % 3 == 0) {
            Vec3 skullPos = getSkullPosition(wielder);
            undeadPuff(level, skullPos, doubleInRange(0.04, 0.06, wielder.getRandom()),
                    wielder.getRandom().nextIntBetweenInclusive(2, 4));
        }
    }

}

