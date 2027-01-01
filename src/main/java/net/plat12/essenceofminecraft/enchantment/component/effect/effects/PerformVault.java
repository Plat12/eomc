package net.plat12.essenceofminecraft.enchantment.component.effect.effects;


import com.mojang.serialization.MapCodec;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.valueproviders.ConstantFloat;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.component.AttackRange;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.ApplyExhaustion;
import net.minecraft.world.item.enchantment.effects.ChangeItemDamage;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.item.enchantment.effects.PlaySoundEffect;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.sound.ModSounds;

import java.util.List;

public record PerformVault(LevelBasedValue magnitude) implements EnchantmentEntityEffect {

    public static final MapCodec<PerformVault> CODEC = LevelBasedValue.CODEC.xmap(PerformVault::new, PerformVault::magnitude)
            .fieldOf("magnitude");


    public static final List<EnchantmentEntityEffect> EFFECTS = List.of(
            new ApplyExhaustion(LevelBasedValue.perLevel(4.0F)),
            new PlaySoundEffect(List.of(ModSounds.VAULT_1, ModSounds.VAULT_2, ModSounds.VAULT_3),
                    ConstantFloat.of(1.0F), ConstantFloat.of(0.7F)),
            new ChangeItemDamage(new LevelBasedValue.Constant(1.0F)));




    @Override
    public void apply(ServerLevel serverLevel, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 pos) {
        AttackRange range = item.itemStack().get(DataComponents.ATTACK_RANGE);
        if (range == null) {
            if (!(entity instanceof LivingEntity l)) return;
            range = AttackRange.defaultFor(l);
        }
        double minReach = range.effectiveMinRange(entity);
        double maxReach = range.effectiveMaxRange(entity);
        if (minReach < 0 || maxReach <= 0 || minReach >= maxReach) return;
        Vec3 lookAngle = entity.getLookAngle();
        Vec3 eye = entity.getEyePosition();
        if (serverLevel.clip(new ClipContext(eye.add(lookAngle.scale(minReach)), eye.add(lookAngle.scale(maxReach)),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity)).getType() == HitResult.Type.MISS) return;
        EFFECTS.forEach(e -> e.apply(serverLevel, enchantmentLevel, item, entity, pos));
        entity.addDeltaMovement(lookAngle.scale(-magnitude.calculate(enchantmentLevel)));
        entity.syncVelocity = true;
        entity.needsSync = true;
        if (entity instanceof LivingEntity livingEntity) {
            livingEntity.applyPostImpulseGraceTime(10);
        }
    }

    @Override
    public MapCodec<? extends EnchantmentEntityEffect> codec() {
        return CODEC;
    }
}
