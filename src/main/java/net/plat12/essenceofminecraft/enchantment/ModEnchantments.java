package net.plat12.essenceofminecraft.enchantment;

import net.minecraft.advancements.predicates.*;
import net.minecraft.advancements.predicates.entity.EntityFlagsPredicate;
import net.minecraft.advancements.predicates.entity.EntityPredicate;
import net.minecraft.advancements.predicates.entity.PlayerPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.item.enchantment.effects.AddValue;
import net.minecraft.world.item.enchantment.effects.AllOf;
import net.minecraft.world.item.enchantment.effects.ApplyMobEffect;
import net.minecraft.world.item.enchantment.effects.EnchantmentAttributeEffect;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.*;
import net.neoforged.neoforge.common.Tags;
import net.plat12.essenceofminecraft.data.gen.tag.ModTags;
import net.plat12.essenceofminecraft.enchantment.component.ModEnchantmentEffectComponents;
import net.plat12.essenceofminecraft.enchantment.component.effect.effects.DisableItem;
import net.plat12.essenceofminecraft.enchantment.component.effect.effects.PerformVault;
import net.plat12.essenceofminecraft.enchantment.component.effect.predicates.InSunlightEntityPredicate;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static net.minecraft.world.item.enchantment.Enchantments.*;
import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;


public class ModEnchantments {
    public static final Set<String> ENCHANTMENT_IDS = new HashSet<>();
    public static final Set<ResourceKey<Enchantment>> CURSE_ENCHANTMENTS = new HashSet<>();
    public static final Set<ResourceKey<Enchantment>> TREASURE_ENCHANTMENTS = new HashSet<>();
    public static final Set<ResourceKey<Enchantment>> NON_TREASURE_ENCHANTMENTS = new HashSet<>();
    public static final Set<ResourceKey<Enchantment>> TRADABLE_ENCHANTMENTS = new HashSet<>();
    public static final Set<ResourceKey<Enchantment>> LOOTABLE_ENCHANTMENTS = new HashSet<>();
    public static final Set<ResourceKey<Enchantment>> UNPERFECTABLE_ENCHANTMENTS = new HashSet<>();
    public static final Set<ResourceKey<Enchantment>> UNOBTAINABLE_ENCHANTMENTS = new HashSet<>();


    public static final String ENCHANTMENT_KEY = "enchantment.essenceofminecraft";

    public static final List<CustomEnchantmentDefinition> ENCHANTMENT_DEFINITIONS = new ArrayList<>();

    public static final ResourceKey<Enchantment> PERSISTENCE = CustomEnchantmentBuilder
            .create("persistence")
            .compatibleWith(ItemTags.DURABILITY_ENCHANTABLE)
            .weight(2)
            .flatEssenceCost(128)
            .hammerblendCost(16)
            .affectedSlots(EquipmentSlotGroup.ANY)
            .withEffect(ModEnchantmentEffectComponents.PERSIST_ON_DEATH.get())
            .incompatibleWith(MENDING, Enchantments.VANISHING_CURSE)
            .treasure()
            .register();
    public static final ResourceKey<Enchantment> REVENANT = CustomEnchantmentBuilder
            .create("revenant")
            .compatibleWith(ItemTags.DURABILITY_ENCHANTABLE)
            .weight(1)
            .treasure()
            .flatCost(95, 55)
            .hammerblendCost(16)
            .affectedSlots(EquipmentSlotGroup.ANY)
            .incompatibleWith(PERSISTENCE, MENDING)
            .withEffect(ModEnchantmentEffectComponents.BECOME_SCRAP_ON_BREAK.get())
            .register();
    public static final ResourceKey<Enchantment> RETURNAL = CustomEnchantmentBuilder
            .create("returnal")
            .compatibleWith(ModTags.Items.ENCHANTABLE_ARROW)
            .weight(2)
            .maxLevel(4)
            .flatCost(35, 12)
            .hammerblendCost(16)
            .affectedSlots(EquipmentSlotGroup.MAINHAND)
            .incompatibleWith(Enchantments.INFINITY, Enchantments.PIERCING, Enchantments.MULTISHOT)
            .withEffect(ModEnchantmentEffectComponents.ARROW_RETURN_ACCELERATION.get(), new AddValue(LevelBasedValue.perLevel(1f)))
            .register();
    public static final ResourceKey<Enchantment> GRASP = CustomEnchantmentBuilder
            .create("grasp")
            .compatibleWith(ModTags.Items.ENCHANTABLE_TOOLS_AND_WEAPONS)
            .weight(7)
            .maxLevel(5)
            .flatCost(28, 12)
            .hammerblendCost(6)
            .affectedSlots(EquipmentSlotGroup.MAINHAND)
            .withEffect(EnchantmentEffectComponents.ATTRIBUTES,
                    new EnchantmentAttributeEffect(modIdentifier("grasp_block"),
                            Attributes.BLOCK_INTERACTION_RANGE,
                            LevelBasedValue.perLevel(0.75f),
                            AttributeModifier.Operation.ADD_VALUE))
            .withEffect(EnchantmentEffectComponents.ATTRIBUTES,
                    new EnchantmentAttributeEffect(modIdentifier("grasp_entity"),
                            Attributes.ENTITY_INTERACTION_RANGE,
                            LevelBasedValue.perLevel(0.2f),
                            AttributeModifier.Operation.ADD_VALUE))
            .register();
    public static final ResourceKey<Enchantment> RAPIDITY = CustomEnchantmentBuilder
            .create("rapidity")
            .compatibleWith(ModTags.Items.ENCHANTABLE_TOOLS_AND_WEAPONS)
            .incompatibleWith(GRASP)
            .weight(7)
            .maxLevel(5)
            .flatCost(28, 12)
            .hammerblendCost(8)
            .affectedSlots(EquipmentSlotGroup.MAINHAND)
            .withEffect(EnchantmentEffectComponents.ATTRIBUTES,
                    new EnchantmentAttributeEffect(modIdentifier("rapidity_attack_speed"),
                            Attributes.ATTACK_SPEED,
                            LevelBasedValue.perLevel(0.1f),
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL))
            .register();
    public static final ResourceKey<Enchantment> RICOCHET = CustomEnchantmentBuilder
            .create("ricochet")
            .compatibleWith(Tags.Items.TOOLS_SHIELD)
            .weight(2)
            .maxLevel(EnchantmentUtils.RICOCHET_MAX_LEVEL)
            .flatCost(28, 12)
            .hammerblendCost(12)
            .affectedSlots(EquipmentSlotGroup.HAND)
            .withEffect(ModEnchantmentEffectComponents.RICOCHET_POWER.get(), new AddValue(LevelBasedValue.perLevel(1f)))
            .register();
    public static final ResourceKey<Enchantment> REBOUND = CustomEnchantmentBuilder
            .create("rebound")
            .compatibleWith(Tags.Items.TOOLS_SHIELD)
            .weight(2)
            .minCost(25, 0)
            .maxCost(75, 0)
            .hammerblendCost(4)
            .affectedSlots(EquipmentSlotGroup.HAND)
            .withEffect(ModEnchantmentEffectComponents.FALL_DAMAGE_BOUNCE.get())
            .register();
    public static final ResourceKey<Enchantment> BULWARK = CustomEnchantmentBuilder
            .create("bulwark")
            .compatibleWith(Tags.Items.TOOLS_SHIELD)
            .weight(2)
            .minCost(25, 0)
            .maxCost(75, 0)
            .hammerblendCost(6)
            .affectedSlots(EquipmentSlotGroup.HAND)
            .withEffect(ModEnchantmentEffectComponents.UNBREAKABLE_IF_STILL.get())
            .register();
    public static final ResourceKey<Enchantment> CURSE_OF_BRITTLENESS = CustomEnchantmentBuilder
            .create("curse_of_brittleness")
            .curse()
            .compatibleWith(ItemTags.DURABILITY_ENCHANTABLE)
            .weight(1)
            .maxLevel(3)
            .flatCost(35, 12)
            .hammerblendCost(1)
            .affectedSlots(EquipmentSlotGroup.ANY)
            .withEffect(ModEnchantmentEffectComponents.ITEM_DAMAGE_INCREASE.get(),
                    new AddValue(LevelBasedValue.perLevel(0.15f)))
            .incompatibleWith(Enchantments.UNBREAKING)
            .register();
    public static final ResourceKey<Enchantment> LUCK = CustomEnchantmentBuilder
            .create("luck")
            .compatibleWith(ItemTags.ARMOR_ENCHANTABLE)
            .treasure()
            .weight(3)
            .maxLevel(3)
            .flatCost(28, 12)
            .hammerblendCost(8)
            .affectedSlots(EquipmentSlotGroup.ARMOR)
            .withEffect(EnchantmentEffectComponents.ATTRIBUTES,
                    new EnchantmentAttributeEffect(modIdentifier("luck_enchantment"),
                            Attributes.LUCK,
                            LevelBasedValue.perLevel(0.25f),
                            AttributeModifier.Operation.ADD_VALUE))
            .register();
    public static final ResourceKey<Enchantment> CURSE_OF_UNLUCK = CustomEnchantmentBuilder
            .create("curse_of_unluck")
            .curse()
            .compatibleWith(ItemTags.ARMOR_ENCHANTABLE)
            .weight(1)
            .maxLevel(3)
            .flatCost(35, 12)
            .hammerblendCost(1)
            .affectedSlots(EquipmentSlotGroup.ARMOR)
            .withEffect(EnchantmentEffectComponents.ATTRIBUTES,
                    new EnchantmentAttributeEffect(modIdentifier("unluck_enchantment"),
                            Attributes.LUCK,
                            LevelBasedValue.perLevel(-0.25f),
                            AttributeModifier.Operation.ADD_VALUE))
            .incompatibleWith(ModEnchantments.LUCK)
            .register();
    public static final ResourceKey<Enchantment> MAGIC_PROTECTION = CustomEnchantmentBuilder
            .create("magic_protection")
            .compatibleWith(ItemTags.ARMOR_ENCHANTABLE)
            .weight(5)
            .maxLevel(4)
            .flatCost(7, 9)
            .hammerblendCost(12)
            .affectedSlots(EquipmentSlotGroup.ARMOR)
            .withEffect(EnchantmentEffectComponents.DAMAGE_PROTECTION,
                    new AddValue(LevelBasedValue.perLevel(2.0F)),
                    registries -> DamageSourceCondition.hasDamageSource(DamageSourcePredicate.Builder.damageType()
                            .tag(TagPredicate.is(registries.lookupOrThrow(Registries.DAMAGE_TYPE), ModTags.DamageTypes.IS_MAGIC))
                            .tag(TagPredicate.isNot(registries.lookupOrThrow(Registries.DAMAGE_TYPE), DamageTypeTags.BYPASSES_INVULNERABILITY))))
            .incompatibleWith(EnchantmentTags.ARMOR_EXCLUSIVE)
            .register();
    public static final ResourceKey<Enchantment> BALLAST = CustomEnchantmentBuilder
            .create("ballast")
            .compatibleWith(ItemTags.FOOT_ARMOR_ENCHANTABLE)
            .weight(4)
            .flatCost(6, 8)
            .hammerblendCost(2)
            .affectedSlots(EquipmentSlotGroup.FEET)
            .withEffect(ModEnchantmentEffectComponents.GROUNDED_UNDERWATER.get())
            .register();
    public static final ResourceKey<Enchantment> HOMING = CustomEnchantmentBuilder
            .create("homing")
            .compatibleWith(ModTags.Items.ENCHANTABLE_ARROW)
            .weight(1)
            .treasure()
            .untradable()
            .maxLevel(EnchantmentUtils.HOMING_MAX_LEVEL)
            .flatCost(55, 25)
            .hammerblendCost(16)
            .affectedSlots(EquipmentSlotGroup.MAINHAND)
            .incompatibleWith(Enchantments.INFINITY)
            .withEffect(ModEnchantmentEffectComponents.ARROW_HOMING_POWER.get(), new AddValue(LevelBasedValue.perLevel(1f)))
            .register();
    public static final ResourceKey<Enchantment> REELING = CustomEnchantmentBuilder
            .create("reeling")
            .unobtainable()
            .compatibleWith(ModTags.Items.ENCHANTABLE_GRAPPLING)
            .weight(5)
            .maxLevel(3)
            .flatCost(25, 14)
            .hammerblendCost(4)
            .affectedSlots(EquipmentSlotGroup.HAND)
            .withEffect(ModEnchantmentEffectComponents.EXTRA_GRAPPLING_WINDING_SPEED.get(),
                    new AddValue(LevelBasedValue.perLevel(0.3f)))
            .register();
    public static final ResourceKey<Enchantment> RAPPEL = CustomEnchantmentBuilder
            .create("rappel")
            .unobtainable()
            .compatibleWith(ModTags.Items.ENCHANTABLE_GRAPPLING)
            .weight(5)
            .maxLevel(3)
            .flatCost(25, 14)
            .hammerblendCost(4)
            .affectedSlots(EquipmentSlotGroup.HAND)
            .withEffect(ModEnchantmentEffectComponents.EXTRA_GRAPPLING_CHAIN_LENGTH.get(),
                    new AddValue(LevelBasedValue.perLevel(5f)))
            .register();
    public static final ResourceKey<Enchantment> HEFT = CustomEnchantmentBuilder
            .create("heft")
            .unobtainable()
            .compatibleWith(ModTags.Items.ENCHANTABLE_GRAPPLING)
            .weight(3)
            .treasure()
            .flatCost(35, 24)
            .hammerblendCost(8)
            .affectedSlots(EquipmentSlotGroup.HAND)
            .withEffect(ModEnchantmentEffectComponents.GRAPPLING_TOW.get())
            .register();
    public static final ResourceKey<Enchantment> RESTORATION = CustomEnchantmentBuilder
            .create("restoration")
            .compatibleWith(ItemTags.ARMOR_ENCHANTABLE)
            .weight(4)
            .maxLevel(EnchantmentUtils.RESTORATION_MAX_LEVEL)
            .flatCost(45, 18)
            .hammerblendCost(16)
            .affectedSlots(EquipmentSlotGroup.ARMOR)
            .withEffect(ModEnchantmentEffectComponents.NATURAL_REGENERATION_MULTIPLIER.get(),
                    new AddValue(LevelBasedValue.perLevel((float) EnchantmentUtils.EXTRA_REGEN_PER_LEVEL)))
            .register();
    public static final ResourceKey<Enchantment> EVASION = CustomEnchantmentBuilder
            .create("evasion")
            .compatibleWith(ItemTags.ARMOR_ENCHANTABLE)
            .weight(2)
            .maxLevel(EnchantmentUtils.EVASION_MAX_LEVEL)
            .flatCost(85, 45)
            .hammerblendCost(16)
            .affectedSlots(EquipmentSlotGroup.ARMOR)
            .treasure()
            .withEffect(ModEnchantmentEffectComponents.DODGE_CHANCE.get(),
                    new AddValue(LevelBasedValue.perLevel((float) EnchantmentUtils.EVASION_DODGE_CHANCE_PER_LEVEL)))
            .register();
    public static final ResourceKey<Enchantment> CAPACITY = CustomEnchantmentBuilder
            .create("capacity")
            .compatibleWith(ItemTags.BUNDLES)
            .weight(3)
            .maxLevel(3)
            .flatCost(45, 55)
            .hammerblendCost(8)
            .affectedSlots(EquipmentSlotGroup.ANY)
            .withEffect(ModEnchantmentEffectComponents.BUNDLE_CAPACITY_MULTIPLIER.get(),
                    new AddValue(LevelBasedValue.perLevel(1.0f)))
            .register();
    public static final ResourceKey<Enchantment> FRACTURE = CustomEnchantmentBuilder
            .create("fracture")
            .treasure()
            .unperfectable()
            .compatibleWith(ItemTags.PICKAXES, ItemTags.SHOVELS, ItemTags.AXES, ItemTags.HOES)
            .weight(1)
            .maxLevel(EnchantmentUtils.FRACTURE_MAX_LEVEL)
            .incompatibleWith(Enchantments.FORTUNE, Enchantments.SILK_TOUCH)
            .flatCost(85, 45)
            .hammerblendCost(12)
            .affectedSlots(EquipmentSlotGroup.MAINHAND)
            .withEffect(ModEnchantmentEffectComponents.FRACTURE_POWER.get(),
                    new AddValue(LevelBasedValue.perLevel(1.0f)))
            .register();
    public static final ResourceKey<Enchantment> TEMPER = CustomEnchantmentBuilder
            .create("temper")
            .compatibleWith(ItemTags.ARMOR_ENCHANTABLE)
            .weight(5)
            .maxLevel(2)
            .flatCost(38, 19)
            .hammerblendCost(12)
            .affectedSlots(EquipmentSlotGroup.ARMOR)
            .withEffect(EnchantmentEffectComponents.ATTRIBUTES,
                    new EnchantmentAttributeEffect(modIdentifier("temper_armor_toughness"),
                            Attributes.ARMOR_TOUGHNESS,
                            LevelBasedValue.perLevel(0.5f),
                            AttributeModifier.Operation.ADD_VALUE))
            .register();

    public static final ResourceKey<Enchantment> RAMPART = CustomEnchantmentBuilder
            .create("rampart")
            .compatibleWith(ItemTags.ARMOR_ENCHANTABLE)
            .incompatibleWith(TEMPER)
            .weight(5)
            .maxLevel(3)
            .flatCost(38, 19)
            .hammerblendCost(8)
            .affectedSlots(EquipmentSlotGroup.ARMOR)
            .withEffect(EnchantmentEffectComponents.ATTRIBUTES,
                    new EnchantmentAttributeEffect(modIdentifier("rampart_knockback_resistance"),
                            Attributes.KNOCKBACK_RESISTANCE,
                            LevelBasedValue.perLevel(0.05f),
                            AttributeModifier.Operation.ADD_VALUE))
            .register();


    public static final ResourceKey<Enchantment> ASCENT = CustomEnchantmentBuilder
            .create("ascent")
            .compatibleWith(ItemTags.FOOT_ARMOR_ENCHANTABLE)
            .weight(5)
            .maxLevel(3)
            .flatCost(38, 19)
            .hammerblendCost(4)
            .affectedSlots(EquipmentSlotGroup.FEET)
            .withEffect(EnchantmentEffectComponents.ATTRIBUTES,
                    new EnchantmentAttributeEffect(modIdentifier("ascent_step_height"),
                            Attributes.STEP_HEIGHT,
                            LevelBasedValue.perLevel(0.5f),
                            AttributeModifier.Operation.ADD_VALUE))
            .register();
    public static final ResourceKey<Enchantment> BALLISTA = CustomEnchantmentBuilder
            .create("ballista")
            .compatibleWith(ItemTags.CROSSBOW_ENCHANTABLE)
            .incompatibleWith(QUICK_CHARGE, MULTISHOT)
            .weight(3)
            .maxLevel(3)
            .flatCost(85, 45)
            .hammerblendCost(12)
            .affectedSlots(EquipmentSlotGroup.MAINHAND)
            .withEffect(
                    EnchantmentEffectComponents.DAMAGE,
                    new AddValue(LevelBasedValue.perLevel(1.0F, 1.0F)),
                    ModEnchantments::arrowEntityCheck
            ).withEffect(
                    EnchantmentEffectComponents.KNOCKBACK,
                    new AddValue(LevelBasedValue.perLevel(2.0F)),
                    ModEnchantments::arrowEntityCheck
            )
            .withSpecialEffect(EnchantmentEffectComponents.CROSSBOW_CHARGE_TIME, new AddValue(LevelBasedValue.perLevel(0.75F)))
            .register();
    public static final ResourceKey<Enchantment> OVERKILL = CustomEnchantmentBuilder
            .create("overkill")
            .compatibleWith(ItemTags.MELEE_WEAPON_ENCHANTABLE)
            .weight(1).treasure()
            .maxLevel(1)
            .flatCost(45, 25)
            .hammerblendCost(12)
            .affectedSlots(EquipmentSlotGroup.MAINHAND)
            .withEffect(ModEnchantmentEffectComponents.STORE_OVERKILL_DAMAGE.get())
            .register();
    public static final ResourceKey<Enchantment> FREEZING_ASPECT = CustomEnchantmentBuilder
            .create("freezing_aspect")
            .compatibleWith(ItemTags.FIRE_ASPECT_ENCHANTABLE)
            .primaryItems(ItemTags.MELEE_WEAPON_ENCHANTABLE)
            .incompatibleWith(FIRE_ASPECT)
            .weight(2)
            .maxLevel(2)
            .minCost(10, 20)
            .maxCost(60, 20)
            .anvilCost(4)
            .affectedSlots(EquipmentSlotGroup.MAINHAND)
            .withEffect(EnchantmentEffectComponents.POST_ATTACK, EnchantmentTarget.ATTACKER, EnchantmentTarget.VICTIM,
                    new ApplyMobEffect(HolderSet.direct(MobEffects.FREEZING),
                            LevelBasedValue.perLevel(11.0F, 4.0F), LevelBasedValue.perLevel(11.0F, 4.0F),
                            LevelBasedValue.constant(0.0F), LevelBasedValue.constant(0.0F)),
                    DamageSourceCondition.hasDamageSource(DamageSourcePredicate.Builder.damageType().isDirect(true)))
            .register();
    public static final ResourceKey<Enchantment> FROST = CustomEnchantmentBuilder
            .create("frost")
            .compatibleWith(ItemTags.BOW_ENCHANTABLE)
            .incompatibleWith(FLAME)
            .weight(2)
            .minCost(20, 0)
            .maxCost(50, 0)
            .anvilCost(4)
            .affectedSlots(EquipmentSlotGroup.MAINHAND)
            .withEffect(EnchantmentEffectComponents.POST_ATTACK, EnchantmentTarget.ATTACKER, EnchantmentTarget.VICTIM,
                    new ApplyMobEffect(HolderSet.direct(MobEffects.FREEZING),
                            LevelBasedValue.constant(12.0F), LevelBasedValue.constant(12.0F),
                            LevelBasedValue.constant(0.0F), LevelBasedValue.constant(0.0F)),
                    ModEnchantments::arrowEntityCheck)
            .register();
    public static final ResourceKey<Enchantment> CURSE_OF_DAY = CustomEnchantmentBuilder
            .create("curse_of_day")
            .compatibleWith(ItemTags.DURABILITY_ENCHANTABLE)
            .weight(1).curse()
            .flatCost(45, 25)
            .hammerblendCost(12)
            .affectedSlots(EquipmentSlotGroup.ANY)
            .withEffect(EnchantmentEffectComponents.TICK,
                    DisableItem.create(EntityPredicate.Builder.entity().put(InSunlightEntityPredicate.CODEC, new InSunlightEntityPredicate(true))))
            .register();
    public static final ResourceKey<Enchantment> CURSE_OF_NIGHT = CustomEnchantmentBuilder
            .create("curse_of_night")
            .compatibleWith(ItemTags.DURABILITY_ENCHANTABLE)
            .incompatibleWith(CURSE_OF_DAY)
            .weight(1).curse()
            .flatCost(45, 25)
            .hammerblendCost(12)
            .affectedSlots(EquipmentSlotGroup.ANY)
            .withEffect(EnchantmentEffectComponents.TICK,
                    DisableItem.create(EntityPredicate.Builder.entity().put(InSunlightEntityPredicate.CODEC, new InSunlightEntityPredicate(false))))
            .register();

    public static final ResourceKey<Enchantment> VAULT = CustomEnchantmentBuilder
            .create("vault")
            .compatibleWith(ItemTags.LUNGE_ENCHANTABLE)
            .incompatibleWith(LUNGE)
            .weight(5)
            .maxLevel(3)
            .flatCost(15, 8)
            .anvilCost(2)
            .affectedSlots(EquipmentSlotGroup.HAND)
            .withEffect(
                    EnchantmentEffectComponents.POST_PIERCING_ATTACK,
                    AllOf.entityEffects(
                            new PerformVault(LevelBasedValue.lookup(List.of(0.4f), LevelBasedValue.perLevel(0.3435f)))
                    ),
                    AllOfCondition.allOf(
                            InvertedLootItemCondition.invert(
                                    LootItemEntityPropertyCondition.hasProperties(
                                            LootContext.EntityTarget.THIS, EntityPredicate.Builder.entity().vehicle(EntityPredicate.Builder.entity())
                                    )
                            ),
                            LootItemEntityPropertyCondition.hasProperties(
                                    LootContext.EntityTarget.THIS, EntityPredicate.Builder.entity().flags(EntityFlagsPredicate.Builder.flags().setIsFallFlying(false))
                            ),
                            LootItemEntityPropertyCondition.hasProperties(
                                    LootContext.EntityTarget.THIS, EntityPredicate.Builder.entity().flags(EntityFlagsPredicate.Builder.flags().setIsInWater(false))
                            ),
                            AnyOfCondition.anyOf(
                                    InvertedLootItemCondition.invert(
                                            LootItemEntityPropertyCondition.hasProperties(
                                                    LootContext.EntityTarget.THIS, EntityPredicate.Builder.entity().player(PlayerPredicate.Builder.player().build())
                                            )
                                    ),
                                    LootItemEntityPropertyCondition.hasProperties(
                                            LootContext.EntityTarget.THIS,
                                            EntityPredicate.Builder.entity()
                                                    .player(PlayerPredicate.Builder.player().setGameType(GameTypePredicate.of(GameType.CREATIVE)).build())
                                    ),
                                    LootItemEntityPropertyCondition.hasProperties(
                                            LootContext.EntityTarget.THIS,
                                            EntityPredicate.Builder.entity()
                                                    .player(
                                                            PlayerPredicate.Builder.player()
                                                                    .setFood(FoodPredicate.Builder.food().withLevel(MinMaxBounds.Ints.atLeast(Mth.floor(6.0F) + 1)).build())
                                                                    .build()
                                                    )
                                    )
                            )
                    )
            )
            .register();

    private static LootItemCondition.Builder arrowEntityCheck(HolderLookup.Provider registries) {
        return LootItemEntityPropertyCondition.hasProperties(
                LootContext.EntityTarget.DIRECT_ATTACKER, EntityPredicate.Builder.entity()
                        .of(registries.lookupOrThrow(Registries.ENTITY_TYPE), EntityTypeTags.ARROWS).build());
    }

    public static void bootstrap(BootstrapContext<Enchantment> context) {
        for (CustomEnchantmentDefinition def : ENCHANTMENT_DEFINITIONS.stream().sorted().toList()) {
            def.register(context);
        }
    }


}