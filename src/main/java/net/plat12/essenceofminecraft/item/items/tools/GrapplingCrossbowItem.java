package net.plat12.essenceofminecraft.item.items.tools;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.data.component.components.GrapplingCrossbowState;
import net.plat12.essenceofminecraft.enchantment.EnchantmentUtils;
import net.plat12.essenceofminecraft.enchantment.component.ModEnchantmentEffectComponents;
import net.plat12.essenceofminecraft.entity.entities.projectile.GrapplingHookProjectile;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;

import java.util.UUID;

import static net.plat12.essenceofminecraft.util.ModUtils.floatInRange;

public class GrapplingCrossbowItem extends Item {
    public static final float DEFAULT_WINDING_SPEED = 0.35f;
    public static final float SHOOT_SPEED = 0.6f;
    public static final float SHOOT_SPEED_VARIANCE = 0.25f;
    private static final int LOADING_TICKS_PER_STAGE = 5;

    public GrapplingCrossbowItem(Properties properties) {
        super(properties);
    }

    private static void playSound(Entity entity, SoundEvent sound) {
        if (entity instanceof LivingEntity living) {
            SoundHelper.sound(sound).playVoice(living);
        } else if (entity instanceof Projectile projectile && projectile.getOwner() instanceof LivingEntity owner) {
            SoundHelper.sound(sound).playVoice(owner);
        }
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        GrapplingCrossbowState state = getState(stack);

        if (state == null) {
            setState(stack, GrapplingCrossbowState.UNLOADED);
            state = GrapplingCrossbowState.UNLOADED;
        }

        tryRemoveHook(stack, level);

        if (player.isShiftKeyDown() && state == GrapplingCrossbowState.FIRED) {
            reelIn(stack, level);
            return InteractionResult.SUCCESS;
        }

        if (state == GrapplingCrossbowState.LOADED) {
            shoot(stack, player, level, hand == InteractionHand.MAIN_HAND ?
                    EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
            return InteractionResult.CONSUME;
        }

        if (state == GrapplingCrossbowState.FIRED) {
            unwind(stack, level);
            return InteractionResult.SUCCESS;
        }

        if (state == GrapplingCrossbowState.UNLOADED) {
            player.startUsingItem(hand);
            return InteractionResult.CONSUME;
        }

        return InteractionResult.PASS;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseTicks) {
        if (level.isClientSide()) return;

        GrapplingCrossbowState state = getState(stack);
        if (state == null) state = GrapplingCrossbowState.UNLOADED;

        int usedTicks = getUseDuration(stack, entity) - remainingUseTicks;

        if (state == GrapplingCrossbowState.UNLOADED && usedTicks >= LOADING_TICKS_PER_STAGE) {
            setState(stack, GrapplingCrossbowState.LOADING_0);
            playLoadingSound(level, entity, SoundEvents.CROSSBOW_LOADING_START.value());
        } else if (state == GrapplingCrossbowState.LOADING_0 && usedTicks >= LOADING_TICKS_PER_STAGE * 2) {
            setState(stack, GrapplingCrossbowState.LOADING_1);
        } else if (state == GrapplingCrossbowState.LOADING_1 && usedTicks >= LOADING_TICKS_PER_STAGE * 3) {
            setState(stack, GrapplingCrossbowState.LOADING_2);
            playLoadingSound(level, entity, SoundEvents.CROSSBOW_LOADING_MIDDLE.value());
        } else if (state == GrapplingCrossbowState.LOADING_2 && usedTicks >= LOADING_TICKS_PER_STAGE * 4) {
            setState(stack, GrapplingCrossbowState.LOADED);
            playLoadingSound(level, entity, SoundEvents.CROSSBOW_LOADING_END.value());
            entity.stopUsingItem();
        }
    }

    @Override
    public boolean releaseUsing(ItemStack stack, Level level, LivingEntity entity, int remainingUseTicks) {
        GrapplingCrossbowState state = getState(stack);

        if (state != GrapplingCrossbowState.LOADED && state != GrapplingCrossbowState.FIRED) {
            setState(stack, GrapplingCrossbowState.UNLOADED);
            return true;
        }
        return false;

    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.CROSSBOW;
    }

    @Override
    public boolean onEntitySwing(ItemStack stack, LivingEntity entity, InteractionHand hand) {
        if (entity.level().isClientSide()) return false;

        if (getState(stack) == GrapplingCrossbowState.FIRED) {
            wind(stack, entity.level());
            return false;
        }

        return true;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        if (slotChanged) return true;

        GrapplingCrossbowState oldState = oldStack.get(ModDataComponents.GRAPPLING_CROSSBOW_STATE);
        GrapplingCrossbowState newState = newStack.get(ModDataComponents.GRAPPLING_CROSSBOW_STATE);

        if (oldState != null && newState != null) {
            if (isLoadingState(oldState) && isLoadingState(newState)) {
                return false;
            }
        }

        return !ItemStack.isSameItemSameComponents(oldStack, newStack);
    }

    private boolean isLoadingState(GrapplingCrossbowState state) {
        return state == GrapplingCrossbowState.LOADING_0 ||
                state == GrapplingCrossbowState.LOADING_1 ||
                state == GrapplingCrossbowState.LOADING_2;
    }

    @Override
    public boolean useOnRelease(ItemStack stack) {
        return true;
    }

    private void shoot(ItemStack stack, LivingEntity shooter, Level level, EquipmentSlot slot) {
        float speed = floatInRange(SHOOT_SPEED - SHOOT_SPEED_VARIANCE * SHOOT_SPEED,
                SHOOT_SPEED + SHOOT_SPEED_VARIANCE * SHOOT_SPEED, level.getRandom());
        if (EnchantmentHelper.has(stack, ModEnchantmentEffectComponents.GRAPPLING_TOW.get())) {
            speed *= GrapplingHookProjectile.TOWING_CHAIN_MULTIPLIER + 1.0F;
        }
        GrapplingHookProjectile hook = GrapplingHookProjectile.shoot(level, shooter, stack, speed);
        setHook(stack, hook);
        stack.hurtAndBreak(1, shooter, slot);

        if (!level.isClientSide()) {
            playSound(shooter, SoundEvents.CROSSBOW_SHOOT);
        }
    }

    private void setState(ItemStack stack, GrapplingCrossbowState state) {
        stack.set(ModDataComponents.GRAPPLING_CROSSBOW_STATE, state);
    }

    private GrapplingCrossbowState getState(ItemStack stack) {
        return stack.get(ModDataComponents.GRAPPLING_CROSSBOW_STATE);
    }

    private void windOrUnwind(ItemStack stack, Level level, boolean wind) {
        GrapplingHookProjectile hook = getHook(stack, level);
        if (hook == null) return;
        Float extraSpeed = EnchantmentUtils.getEnchantmentComponentValue(stack,
                ModEnchantmentEffectComponents.EXTRA_GRAPPLING_WINDING_SPEED.get(), level);
        float speed = DEFAULT_WINDING_SPEED;
        if (extraSpeed != null) {
            speed += extraSpeed;
        }
        if (wind) {
            speed = -speed;
        }
        if (hook.changeChainLength(speed)) {
            playSound(hook, SoundEvents.AXE_STRIP.value());
        }
    }

    public void wind(ItemStack stack, Level level) {
        windOrUnwind(stack, level, true);
    }

    public void unwind(ItemStack stack, Level level) {
        windOrUnwind(stack, level, false);
    }

    public void reelIn(ItemStack stack, Level level) {
        GrapplingHookProjectile hook = getHook(stack, level);
        if (hook == null) return;
        if (hook.reelIn()) {
            playSound(hook, ModSounds.ARROW_RETURN.get());
        }
    }

    private void playLoadingSound(Level level, LivingEntity entity, SoundEvent sound) {
        SoundHelper.sound(sound).at(entity.position()).withSource(entity.getSoundSource()).withVolume(0.5f)
                .withDefaultPitch().play(level);
    }

    public GrapplingHookProjectile getHook(ItemStack stack, Level level) {
        UUID hookId = stack.get(ModDataComponents.GRAPPLING_CROSSBOW_HOOK);
        if (hookId == null) return null;
        return level.getEntity(hookId) instanceof GrapplingHookProjectile projectile ? projectile : null;
    }

    private void tryRemoveHook(ItemStack stack, Level level) {
        GrapplingHookProjectile hook = getHook(stack, level);
        if (hook == null || (hook.isRemoved()
                && hook.getRemovalReason() != Entity.RemovalReason.UNLOADED_WITH_PLAYER)) {
            removeHook(stack);
        }
    }

    public void removeHook(ItemStack stack) {
        stack.remove(ModDataComponents.GRAPPLING_CROSSBOW_HOOK);
        setState(stack, GrapplingCrossbowState.UNLOADED);
    }

    private void setHook(ItemStack stack, Entity hook) {
        stack.set(ModDataComponents.GRAPPLING_CROSSBOW_HOOK, hook.getUUID());
        setState(stack, GrapplingCrossbowState.FIRED);
    }

    private boolean hasHook(ItemStack stack, Level level) {
        return getHook(stack, level) != null;
    }

}