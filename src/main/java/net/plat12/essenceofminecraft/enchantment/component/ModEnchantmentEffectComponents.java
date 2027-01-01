package net.plat12.essenceofminecraft.enchantment.component;

import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Unit;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;

import java.util.List;
import java.util.function.Supplier;

public class ModEnchantmentEffectComponents {
    @SuppressWarnings("unchecked")
    public static final DeferredRegister.DataComponents ENCHANTMENT_COMPONENT_TYPES =
            DeferredRegister.createDataComponents((ResourceKey<Registry<DataComponentType<?>>>)
                    BuiltInRegistries.ENCHANTMENT_EFFECT_COMPONENT_TYPE.key(), EssenceOfMinecraft.MOD_ID);

    public static final Supplier<DataComponentType<Unit>> PERSIST_ON_DEATH = registerUnit("persist_on_death");

    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>> RICOCHET_POWER =
            registerValue("ricochet_power");


    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>> ARROW_RETURN_ACCELERATION =
            registerValue("arrow_return_acceleration");

    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>> ARROW_HOMING_POWER =
            registerValue("arrow_homing_power");



    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>> ITEM_DAMAGE_INCREASE =
            registerValue("item_damage_increase");


    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>> BUNDLE_CAPACITY_MULTIPLIER =
            registerValue("bundle_capacity_multiplier");

    public static final Supplier<DataComponentType<Unit>> FALL_DAMAGE_BOUNCE = registerUnit("fall_damage_bounce");

    public static final Supplier<DataComponentType<Unit>> UNBREAKABLE_IF_STILL = registerUnit("unbreakable_if_still");

    public static final Supplier<DataComponentType<Unit>> GROUNDED_UNDERWATER = registerUnit("grounded_underwater");


    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>> EXTRA_GRAPPLING_CHAIN_LENGTH =
            registerValue("extra_grappling_chain_length");

    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>> EXTRA_GRAPPLING_WINDING_SPEED =
            registerValue("extra_grappling_winding_speed");

    public static final Supplier<DataComponentType<Unit>> GRAPPLING_TOW = registerUnit("grappling_tow");


    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>> NATURAL_REGENERATION_MULTIPLIER =
            registerValue("natural_regeneration_multiplier");

    public static final Supplier<DataComponentType<Unit>> BECOME_SCRAP_ON_BREAK = registerUnit("become_scrap_on_break");

    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>> DODGE_CHANCE =
            registerValue("dodge_chance");

    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>> FRACTURE_POWER =
            registerValue("fracture_power");


    public static final Supplier<DataComponentType<Unit>> STORE_OVERKILL_DAMAGE = registerUnit("store_overkill_damage");




    private static DeferredHolder<DataComponentType<?>, DataComponentType<Unit>> registerUnit(String name) {
        return ENCHANTMENT_COMPONENT_TYPES.registerComponentType(name, (p) -> p.persistent(Unit.CODEC));
    }

    private static Supplier<DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>> registerValue(String name) {
        return ENCHANTMENT_COMPONENT_TYPES
                .registerComponentType(name, (p) -> p.persistent(
                        ConditionalEffect.codec(EnchantmentValueEffect.CODEC).listOf()));

    }

    private static Supplier<DataComponentType<List<ConditionalEffect<EnchantmentEntityEffect>>>> registerEntityEffect(String name) {
        return ENCHANTMENT_COMPONENT_TYPES
                .registerComponentType(name, b ->
                        b.persistent(validatedListCodec(ConditionalEffect.codec(EnchantmentEntityEffect.CODEC),
                                LootContextParamSets.ENCHANTED_ITEM)));

    }


    private static <T extends Validatable> Codec<List<T>> validatedListCodec(Codec<T> elementCodec, ContextKeySet paramSet) {
        return elementCodec.listOf().validate(Validatable.listValidatorForContext(paramSet));
    }


    public static void register(IEventBus eventBus) {
        ENCHANTMENT_COMPONENT_TYPES.register(eventBus);
    }


}
