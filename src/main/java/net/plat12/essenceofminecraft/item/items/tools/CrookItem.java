package net.plat12.essenceofminecraft.item.items.tools;

import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.BlockAttachedEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.ModUtils;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.MOD_ID;
import static net.plat12.essenceofminecraft.util.ModUtils.doubleInRange;
import static net.plat12.essenceofminecraft.util.ModUtils.getEntityVolume;

public class CrookItem extends Item {
    public static final int BASE_COOLDOWN_TICKS = 10;
    public static final int MAX_COOLDOWN_TICKS = BASE_COOLDOWN_TICKS * 2;
    private static final int MAX_DURABILITY = 300;
    private static final double BASE_STRENGTH = 0.55D;
    private static final double MAX_STRENGTH = BASE_STRENGTH * 2D;
    private static final double RANDOM_VARIANCE = 0.15D;

    public CrookItem(Properties properties) {
        super(properties
                .durability(MAX_DURABILITY)
                .repairable(Items.STICK)
                .stacksTo(1).attributes(ItemAttributeModifiers.builder()
                        .add(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(Identifier.fromNamespaceAndPath(MOD_ID,
                                "crook_reach"), 1f, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                        .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Identifier.fromNamespaceAndPath(MOD_ID,
                                "crook_no_damage"), -0.999999999999999999f, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.MAINHAND)
                        .add(Attributes.ATTACK_KNOCKBACK, new AttributeModifier(Identifier.fromNamespaceAndPath(MOD_ID,
                                "crook_no_knockback"), -1f, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.MAINHAND).build()));
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player,
                                                  LivingEntity interactionTarget, InteractionHand usedHand) {
        if (player.getCooldowns().isOnCooldown(stack)) {
            return InteractionResult.CONSUME;
        }
        Level level = player.level();
        int enchantLevel = ModUtils.getEnchantmentLevel(stack, level, Enchantments.EFFICIENCY);

        int cooldownTicks = applyForceAndGetCooldown(player, interactionTarget, true, enchantLevel);
        damageItemWithUnbreaking(stack, player, usedHand);
        player.getCooldowns().addCooldown(stack, cooldownTicks);
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        if (entity instanceof BlockAttachedEntity || stack.nextDamageWillBreak()
                || player.getCooldowns().isOnCooldown(stack)) {
            return false;
        }

        int enchantLevel = ModUtils.getEnchantmentLevel(stack, player.level(), Enchantments.EFFICIENCY);
        int cooldownTicks = applyForceAndGetCooldown(player, entity, false, enchantLevel);
        player.getCooldowns().addCooldown(stack, cooldownTicks);
        if (shouldTakeDamage(stack, player)) {
            stack.hurtWithoutBreaking(1, player);
        }
        return true;
    }

    private int applyForceAndGetCooldown(Player player, Entity target, boolean pull, int enchantLevel) {
        Vec3 direction = player.getLookAngle();
        if (pull) {
            direction = direction.scale(-1);
        }

        while (target.isPassenger()) {
            target = target.getVehicle();
        }

        double scalingFactor = getEntityVolume(target) / getEntityVolume(player);
        double enchantMultiplier = 0.6D * enchantLevel + 1;
        double strength = (BASE_STRENGTH / scalingFactor) * enchantMultiplier;
        double maxStrength = MAX_STRENGTH * enchantMultiplier;

        Vec3 force = direction.scale(strength);

        RandomSource random = player.getRandom();
        force = new Vec3(
                clampWithVariance(force.x, maxStrength, random),
                clampWithVariance(force.y, maxStrength, random),
                clampWithVariance(force.z, maxStrength, random)
        );

        target.push(force);
        target.syncVelocity = true;

        int cooldownTicks = ModUtils.intRound((BASE_COOLDOWN_TICKS / scalingFactor) / enchantMultiplier);

        SoundEvent sound = pull ? ModSounds.CROOK_PULL.get() : ModSounds.CROOK_PUSH.get();
        SoundHelper.sound(sound).withVolume(0.7f).withPitch(0.8f, 1.2f).playFrom(player, random);

        return Math.clamp(cooldownTicks, 1, MAX_COOLDOWN_TICKS);
    }

    private double clampWithVariance(double value, double maxStrength, RandomSource random) {
        double variance = Math.abs(value) * RANDOM_VARIANCE;
        double randomOffset = doubleInRange(-variance, variance, random);
        return Math.clamp(value + randomOffset, -maxStrength, maxStrength);
    }

    private boolean shouldTakeDamage(ItemStack stack, Player player) {
        int unbreakingLevel = ModUtils.getEnchantmentLevel(stack, player.level(), Enchantments.UNBREAKING);
        float breakingChance = 1F / (unbreakingLevel + 1F);
        return player.getRandom().nextFloat() < breakingChance;
    }

    private void damageItemWithUnbreaking(ItemStack stack, Player player, InteractionHand usedHand) {
        if (shouldTakeDamage(stack, player)) {
            EquipmentSlot slot = usedHand == InteractionHand.MAIN_HAND ?
                    EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
            stack.hurtAndBreak(1, player, slot);
        }
    }
}