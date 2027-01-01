package net.plat12.essenceofminecraft.enchantment.component.effect.effects;


import com.mojang.serialization.MapCodec;
import net.minecraft.advancements.predicates.entity.EntityPredicate;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.sound.SoundHelper;

public record DisableItem(EntityPredicate condition) implements EnchantmentEntityEffect {

    public static final MapCodec<DisableItem> CODEC = EntityPredicate.CODEC.xmap(DisableItem::new, DisableItem::condition)
            .fieldOf("condition");


    public static DisableItem create(EntityPredicate.Builder predicate) {
        return new DisableItem(predicate.build());
    }

    @Override
    public void apply(ServerLevel serverLevel, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 pos) {
        EquipmentSlot slot = item.inSlot();
        if (slot == null || !(entity instanceof LivingEntity wielder) || !condition.matches(serverLevel, pos, entity))
            return;
        ItemStack stack = item.itemStack();
        wielder.setItemSlot(slot, ItemStack.EMPTY);
        wielder.drop(stack, true, Prediction.SERVER_ONLY);
        SoundEvent sound = SoundEvents.ITEM_PICKUP;
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        if (equippable != null && slot.isArmor()) {
            sound = equippable.equipSound().map(Holder::value).orElse(sound);
        }
        SoundHelper.sound(sound).sourceEntity(entity).play(serverLevel);
    }

    @Override
    public MapCodec<? extends EnchantmentEntityEffect> codec() {
        return CODEC;
    }
}
