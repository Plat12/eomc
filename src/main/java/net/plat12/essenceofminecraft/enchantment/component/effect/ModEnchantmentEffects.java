package net.plat12.essenceofminecraft.enchantment.component.effect;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.advancements.predicates.entity.EntitySubPredicate;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.enchantment.component.effect.effects.DisableItem;
import net.plat12.essenceofminecraft.enchantment.component.effect.effects.PerformVault;
import net.plat12.essenceofminecraft.enchantment.component.effect.predicates.InSunlightEntityPredicate;

public class ModEnchantmentEffects {

    public static final DeferredRegister<MapCodec<? extends EnchantmentEntityEffect>> ENCHANTMENT_ENTITY_EFFECTS = DeferredRegister.create(
            Registries.ENCHANTMENT_ENTITY_EFFECT_TYPE, EssenceOfMinecraft.MOD_ID);


    public static final DeferredRegister<Codec<? extends EntitySubPredicate>> ENTITY_SUB_PREDICATES = DeferredRegister.create(
            Registries.ENTITY_SUB_PREDICATE_TYPE, EssenceOfMinecraft.MOD_ID);


    public static final DeferredHolder<MapCodec<? extends EnchantmentEntityEffect>, MapCodec<DisableItem>> DISABLE_ITEM =
            ENCHANTMENT_ENTITY_EFFECTS.register("disable_item", () -> DisableItem.CODEC);

    public static final DeferredHolder<MapCodec<? extends EnchantmentEntityEffect>, MapCodec<PerformVault>> PERFORM_VAULT =
            ENCHANTMENT_ENTITY_EFFECTS.register("perform_vault", () -> PerformVault.CODEC);


    public static final DeferredHolder<Codec<? extends EntitySubPredicate>, Codec<InSunlightEntityPredicate>> IN_SUNLIGHT =
            ENTITY_SUB_PREDICATES.register("in_sunlight", () -> InSunlightEntityPredicate.CODEC);


    public static void register(IEventBus bus) {
        ENCHANTMENT_ENTITY_EFFECTS.register(bus);
        ENTITY_SUB_PREDICATES.register(bus);
    }

}
