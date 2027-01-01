package net.plat12.essenceofminecraft.loot;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.loot.condition.LostItemsExistCondition;
import net.plat12.essenceofminecraft.loot.function.*;
import net.plat12.essenceofminecraft.loot.modifier.*;

import java.util.Optional;
import java.util.function.Supplier;

public class ModLootOperators {


    public static final DeferredRegister<MapCodec<? extends LootItemCondition>> LOOT_CONDITIONS =
            DeferredRegister.create(Registries.LOOT_CONDITION_TYPE, EssenceOfMinecraft.MOD_ID);


    public static final Supplier<MapCodec<LostItemsExistCondition>> LOST_ITEMS_EXIST =
            LOOT_CONDITIONS.register("lost_items_exist", () -> LostItemsExistCondition.CODEC);


    public static final DeferredRegister<MapCodec<? extends LootItemFunction>> LOOT_FUNCTIONS =
            DeferredRegister.create(Registries.LOOT_FUNCTION_TYPE, EssenceOfMinecraft.MOD_ID);
    public static final Supplier<MapCodec<SetArrowPartsFunction>> SET_ARROW_PARTS =
            LOOT_FUNCTIONS.register("set_arrow_parts", () -> SetArrowPartsFunction.CODEC);
    public static final Supplier<MapCodec<SetAxolotlVariantFunction>> SET_AXOLOTL_VARIANT =
            LOOT_FUNCTIONS.register("set_axolotl_variant", () -> SetAxolotlVariantFunction.CODEC);
    public static final Supplier<MapCodec<SetEnchantmentsFromSlotFractionFunction>> SET_ENCHANTMENTS_FROM_BOOK_POWER =
            LOOT_FUNCTIONS.register("set_enchantments_from_book_power", () -> SetEnchantmentsFromSlotFractionFunction.CODEC);
    public static final Supplier<MapCodec<SetItemFromHolderSetFunction>> SET_ITEM_FROM_HOLDER_SET =
            LOOT_FUNCTIONS.register("set_item_from_holder_set", () -> SetItemFromHolderSetFunction.CODEC);
    public static final Supplier<MapCodec<SetStoredEssenceFunction>> SET_STORED_ESSENCE =
            LOOT_FUNCTIONS.register("set_stored_essence", () -> SetStoredEssenceFunction.CODEC);
    public static final Supplier<MapCodec<SetPotionContentsFunction>> SET_POTION_CONTENTS =
            LOOT_FUNCTIONS.register("set_potion_contents", () -> SetPotionContentsFunction.CODEC);
    public static final Supplier<MapCodec<SetTropicalFishVariantFunction>> SET_TROPICAL_FISH_VARIANT =
            LOOT_FUNCTIONS.register("set_tropical_fish_variant", () -> SetTropicalFishVariantFunction.CODEC);
    public static final Supplier<MapCodec<SetWineDataFunction>> SET_WINE_DATA =
            LOOT_FUNCTIONS.register("set_wine_data", () -> SetWineDataFunction.CODEC);
    public static final Supplier<MapCodec<TraderEnchantRandomlyFunction>> TRADER_ENCHANT_RANDOMLY =
            LOOT_FUNCTIONS.register("trader_enchant_randomly", () -> TraderEnchantRandomlyFunction.CODEC);
    public static final Supplier<MapCodec<SetPaintFunction>> SET_PAINT =
            LOOT_FUNCTIONS.register("set_paint", () -> SetPaintFunction.CODEC);


    public static DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, EssenceOfMinecraft.MOD_ID);
    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<AddLootModifier>> ADD_ITEM_MODIFIER =
            LOOT_MODIFIERS.register("add_item", AddLootModifier.CODEC_SUPPLIER);
    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<ReplaceLootModifier>> REPLACE_LOOT_MODIFIER =
            LOOT_MODIFIERS.register("replace_loot", ReplaceLootModifier.CODEC_SUPPLIER);
    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<AddEssenceLootModifier>> ADD_ESSENCE_LOOT_MODIFIER =
            LOOT_MODIFIERS.register("add_essence", AddEssenceLootModifier.CODEC_SUPPLIER);
    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<ReplaceSpecificLootModifier>> REPLACE_SPECIFIC_LOOT_MODIFIER =
            LOOT_MODIFIERS.register("replace_specific", ReplaceSpecificLootModifier.CODEC_SUPPLIER);
    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<AddFletchedArrowLootModifier>> ADD_FLETCHED_ARROW =
            LOOT_MODIFIERS.register("add_fletched_arrow", AddFletchedArrowLootModifier.CODEC_SUPPLIER);
    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<AddPotionLootModifier>> ADD_POTION =
            LOOT_MODIFIERS.register("add_potion", AddPotionLootModifier.CODEC_SUPPLIER);

    public static boolean hasSilkTouch(LootContext ctx) {
        return Optional.ofNullable(ctx.getOptional(LootContextParams.TOOL))
                .map(i ->
                        i.getEnchantmentLevel(ctx.getLevel().holderLookup(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH))
                                > 0)
                .orElse(false);

    }

    public static void register(IEventBus bus) {
        LOOT_MODIFIERS.register(bus);
        LOOT_FUNCTIONS.register(bus);
        LOOT_CONDITIONS.register(bus);
    }
}
