package net.plat12.essenceofminecraft.data.gen.vanilla;

import net.minecraft.advancements.predicates.DamageSourcePredicate;
import net.minecraft.advancements.predicates.TagPredicate;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.AddValue;
import net.minecraft.world.level.storage.loot.predicates.DamageSourceCondition;
import net.plat12.essenceofminecraft.data.gen.tag.ModTags;

public class EnchantmentOverrides {
    public static void bootstrap(BootstrapContext<Enchantment> context) {
        HolderGetter<DamageType> damageTypes = context.lookup(Registries.DAMAGE_TYPE);
        context.register(Enchantments.PROTECTION, Enchantment.enchantment(Enchantment.definition(
                        context.lookup(Registries.ITEM).getOrThrow(ItemTags.ARMOR_ENCHANTABLE),
                        10,
                        4,
                        Enchantment.dynamicCost(1, 11),
                        Enchantment.dynamicCost(12, 11),
                        1,
                        EquipmentSlotGroup.ARMOR))
                .exclusiveWith(context.lookup(Registries.ENCHANTMENT).getOrThrow(EnchantmentTags.ARMOR_EXCLUSIVE))
                .withEffect(EnchantmentEffectComponents.DAMAGE_PROTECTION, new AddValue(LevelBasedValue.perLevel(1)),
                        DamageSourceCondition.hasDamageSource(DamageSourcePredicate.Builder.damageType()
                                .tag(TagPredicate.isNot(damageTypes, DamageTypeTags.BYPASSES_INVULNERABILITY))
                                .tag(TagPredicate.isNot(damageTypes, DamageTypeTags.BYPASSES_ARMOR))
                                .tag(TagPredicate.isNot(damageTypes, DamageTypeTags.IS_FIRE))
                                .tag(TagPredicate.isNot(damageTypes, DamageTypeTags.IS_EXPLOSION))
                                .tag(TagPredicate.isNot(damageTypes, DamageTypeTags.IS_PROJECTILE))
                                .tag(TagPredicate.isNot(damageTypes, ModTags.DamageTypes.IS_MAGIC))))
                .build(Enchantments.PROTECTION.identifier()));
    }
}
