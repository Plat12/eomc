package net.plat12.essenceofminecraft.crafting;

import com.google.common.base.Suppliers;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.BrewingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.crafting.recipe.*;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

import static net.minecraft.world.item.crafting.AbstractCookingRecipe.cookingMapCodec;
import static net.minecraft.world.item.crafting.AbstractCookingRecipe.cookingStreamCodec;
import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;

public class ModRecipes {

    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, EssenceOfMinecraft.MOD_ID);


    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, EssenceOfMinecraft.MOD_ID);


    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<SaltingRecipe>> SALTING =
            simpleSerializer("salting", new SaltingRecipe());

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<RevenantRepairRecipe>> REVENANT_REPAIR =
            simpleSerializer("revenant_repair", new RevenantRepairRecipe());

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<DuplicateDiscRecipe>> DUPLICATE_DISC =
            simpleSerializer("duplicate_disc", new DuplicateDiscRecipe());

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<AlbumRecipe>> ALBUM =
            simpleSerializer("album", new AlbumRecipe());

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<PaintRecipe>> PAINT =
            simpleSerializer("paint", new PaintRecipe());

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<BrewingRecipe>> UNIVERSAL_POTION =
            simpleSerializer("universal_potion", new UniversalPotionRecipe());


    public static final Supplier<RecipeType<CustomBlastingRecipe>> CUSTOM_BLASTING_SUPPLIER =
            Suppliers.memoize(() -> RecipeType.simple(modIdentifier("custom_blasting")));


    public static final DeferredHolder<RecipeType<?>, RecipeType<CustomBlastingRecipe>> CUSTOM_BLASTING =
            RECIPE_TYPES.register("custom_blasting", CUSTOM_BLASTING_SUPPLIER);


    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<CustomBlastingRecipe>>
            CUSTOM_BLASTING_SERIALIZER = RECIPE_SERIALIZERS.register("custom_blasting",
            () -> new RecipeSerializer<>(cookingMapCodec(CustomBlastingRecipe::new),
                    cookingStreamCodec(CustomBlastingRecipe::new)));


    public static final Supplier<RecipeType<SuperheatedBlastingRecipe>> SUPERHEATED_BLASTING_SUPPLIER =
            Suppliers.memoize(() -> RecipeType.simple(modIdentifier("superheated_blasting")));


    public static final DeferredHolder<RecipeType<?>, RecipeType<SuperheatedBlastingRecipe>> SUPERHEATED_BLASTING =
            RECIPE_TYPES.register("superheated_blasting", SUPERHEATED_BLASTING_SUPPLIER);


    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<SuperheatedBlastingRecipe>>
            SUPERHEATED_BLASTING_SERIALIZER = RECIPE_SERIALIZERS.register("superheated_blasting",
            () -> new RecipeSerializer<>(cookingMapCodec(SuperheatedBlastingRecipe::new),
                    cookingStreamCodec(SuperheatedBlastingRecipe::new)));


    private static <T extends Recipe<?>> @NotNull DeferredHolder<RecipeType<?>, RecipeType<T>> type(String name) {
        return RECIPE_TYPES.register(name, () -> RecipeType.simple(modIdentifier(name)));
    }

    public static <T extends Recipe<?>> DeferredHolder<RecipeSerializer<?>, RecipeSerializer<T>>
    simpleSerializer(String name, T instance) {
        return RECIPE_SERIALIZERS.register(name,
                () -> new RecipeSerializer<>(MapCodec.unit(instance), StreamCodec.unit(instance)));

    }


    public static void register(IEventBus bus) {
        RECIPE_SERIALIZERS.register(bus);
        RECIPE_TYPES.register(bus);
    }


}
