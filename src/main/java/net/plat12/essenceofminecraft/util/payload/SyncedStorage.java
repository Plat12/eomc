package net.plat12.essenceofminecraft.util.payload;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.FurnaceBlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.crafting.ModRecipes;
import net.plat12.essenceofminecraft.crafting.recipe.SuperheatedBlastingRecipe;
import net.plat12.essenceofminecraft.data.gen.datamap.ModDataMaps;
import net.plat12.essenceofminecraft.data.gen.tag.ModTags;
import net.plat12.essenceofminecraft.enchantment.EnchantmentUtils;
import net.plat12.essenceofminecraft.util.ModUtils;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.*;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.LOGGER;
import static net.plat12.essenceofminecraft.util.ModUtils.SMELTING_MANAGERS;
import static net.plat12.essenceofminecraft.util.ModUtils.SMELTING_RECIPES;

public class SyncedStorage {

    private static final SyncedStorage CLIENT = new SyncedStorage(true);
    private static final SyncedStorage SERVER = new SyncedStorage(false);
    private final Map<Item, ItemSmeltingData> smeltingDataCache = new HashMap<>();
    private final Map<ResourceKey<VillagerType>, Set<Holder<Enchantment>>> villagerEnchants = new HashMap<>();
    private List<EffectMix> effectMixes = null;

    private final boolean isClient;


    private SyncedStorage(boolean isClient) {
        this.isClient = isClient;
    }


    public static SyncedStorage get(boolean onClient) {
        return onClient ? CLIENT : SERVER;
    }

    public static SyncedStorage get(Level level) {
        return get(level != null && level.isClientSide());
    }

    public static SyncedStorage getClient() {
        return get(true);
    }

    public static SyncedStorage getServer() {
        return get(false);
    }

    public static ItemSmeltingData getItemSmeltingData(ItemStack stack, Level level) {
        if (level == null) level = ModUtils.MC.getLevel();
        SyncedStorage storage = get(level);
        if (storage.smeltingDataCache.isEmpty()) storage.rebuildSmeltingRecipeMap(level);
        return storage.smeltingDataCache.getOrDefault(stack.getItem(), ItemSmeltingData.DEFAULT);
    }

    public static void filterEnchantmentsForTrader(LootContext context, Collection<Holder<Enchantment>> enchantments, ItemStack stack) {
        ResourceKey<VillagerType> type = context.getOptional(LootContextParams.THIS_ENTITY) instanceof Villager v
                ? v.getVillagerData().type().keyOrNull() : null;
        if (type == null) return;
        SyncedStorage storage = getServer();
        if (storage.villagerEnchants.isEmpty()) {
            storage.rebuildVillagerEnchants(context.getLevel());
        }
        Set<Holder<Enchantment>> allowed = storage.villagerEnchants.getOrDefault(type, Set.of());
        enchantments.removeIf(h -> !allowed.contains(h) || !stack.supportsEnchantment(h));
    }

    public static @NonNull ItemStack getSmeltingResult(ItemStack stack, AbstractCookingRecipe recipe) {
        return recipe == null ? ItemStack.EMPTY : recipe.assemble(new SingleRecipeInput(stack));
    }


    public static int getSuperheatTicks(ItemStack stack, Level level) {
        return getItemSmeltingData(stack, level).superheatTicks();
    }

    public static int getFuelTicks(ItemStack stack, Level level) {
        return getItemSmeltingData(stack, level).fuelValue();
    }


    private static AbstractCookingRecipe getSmeltingRecipe(
            SingleRecipeInput recipeInput,
            boolean isServer,
            ServerLevel serverLevel,
            RecipeMap clientRecipes,
            Level level) {

        if (recipeInput.item().isEmpty()) return null;

        for (RecipeType<? extends AbstractCookingRecipe> recipeType : SMELTING_RECIPES) {
            if (recipeType.equals(ModRecipes.SUPERHEATED_BLASTING_SUPPLIER.get())) continue;
            AbstractCookingRecipe recipe = getRecipe(recipeInput, isServer, serverLevel, clientRecipes, level, recipeType);
            if (recipe != null) return recipe;
        }

        return null;
    }

    private static @Nullable AbstractCookingRecipe getRecipe(SingleRecipeInput recipeInput, boolean isServer, ServerLevel serverLevel, RecipeMap clientRecipes, Level level, RecipeType<? extends AbstractCookingRecipe> recipeType) {
        RecipeHolder<? extends AbstractCookingRecipe> recipe = isServer
                ? SMELTING_MANAGERS.get(recipeType).getRecipeFor(recipeInput, serverLevel).orElse(null)
                : clientRecipes.getRecipesFor(recipeType, recipeInput, level).findFirst().orElse(null);

        return recipe != null ? recipe.value() : null;
    }

    public static boolean isSmeltable(ItemStack stack, Level level) {
        return getItemSmeltingData(stack, level).recipe() != null;
    }

    public static boolean isSuperheatedSmeltable(ItemStack stack, Level level) {
        return getItemSmeltingData(stack, level).superheatedRecipe() != null;
    }

    public static ItemStack getSmelted(ItemStack item, Level level) {
        return getSmeltingResult(item, getItemSmeltingData(item, level).recipe());
    }

    public static int getSmeltTicks(ItemStack stack, Level level) {
        return getSmeltTicks(getItemSmeltingData(stack, level).recipe());
    }

    public static int getSuperheatedSmeltTicks(ItemStack stack, Level level) {
        return getSmeltTicks(getItemSmeltingData(stack, level).superheatedRecipe());
    }

    private static int getSmeltTicks(AbstractCookingRecipe recipe) {
        return recipe == null ? ItemSmeltingData.DEFAULT_COOKING_TIME : recipe.cookingTime();
    }

    public static ItemStack getSuperheatedSmelted(ItemStack item, Level level) {
        return getSmeltingResult(item, getItemSmeltingData(item, level).superheatedRecipe());
    }

    public List<EffectMix> getEffectMixes() {
        if (effectMixes == null) rebuildEffectMixes();
        return effectMixes;
    }

    public void resetSmeltingRecipeMap() {
        smeltingDataCache.clear();
    }


    public void onResourceReload() {
        resetSmeltingRecipeMap();
        villagerEnchants.clear();
        effectMixes = null;
    }

    public void rebuildVillagerEnchants(ServerLevel level) {
        RegistryAccess registries = level.registryAccess();

        List<Holder.Reference<VillagerType>> types = registries.lookupOrThrow(Registries.VILLAGER_TYPE)
                .listElements()
                .sorted(Comparator.comparing(h -> h.key().identifier()))
                .toList();
        if (types.isEmpty()) return;

        List<Holder<Enchantment>> sorted = registries.lookupOrThrow(Registries.ENCHANTMENT)
                .get(EnchantmentTags.TRADEABLE)
                .map(set -> new ArrayList<>(set.stream().toList()))
                .orElseGet(ArrayList::new);
        if (sorted.isEmpty()) return;

        Map<Holder<Enchantment>, Integer> weights = new HashMap<>();
        for (Holder<Enchantment> e : sorted) weights.put(e, EnchantmentUtils.getScaledWeight(e));

        sorted.sort(Comparator
                .<Holder<Enchantment>>comparingInt(weights::get)
                .reversed()
                .thenComparing(Holder::getRegisteredName));

        Random random = new Random(level.getSeed());
        for (int start = 0, end; start < sorted.size(); start = end) {
            int w = weights.get(sorted.get(start));
            end = start + 1;
            while (end < sorted.size() && weights.get(sorted.get(end)) == w) end++;
            Collections.shuffle(sorted.subList(start, end), random);
        }

        for (Holder.Reference<VillagerType> t : types) {
            villagerEnchants.put(t.key(), new HashSet<>());
        }


        List<ResourceKey<VillagerType>> specialPool = new ArrayList<>();
        List<ResourceKey<VillagerType>> normalPool = new ArrayList<>();

        for (Holder<Enchantment> ench : sorted) {
            if (specialPool.isEmpty() && normalPool.isEmpty()) {
                for (Holder.Reference<VillagerType> t : types) {
                    (t.is(ModTags.VillagerTypes.TRADES_POWERFUL_ENCHANTMENTS) ? specialPool : normalPool).add(t.key());
                }
            }
            List<ResourceKey<VillagerType>> pool = specialPool.isEmpty() ? normalPool : specialPool;
            ResourceKey<VillagerType> chosen = pool.remove(random.nextInt(pool.size()));
            villagerEnchants.get(chosen).add(ench);
        }
    }


    public void rebuildSmeltingRecipeMap(Level level) {
        long start = System.currentTimeMillis();
        boolean isServer = isServer();
        ServerLevel serverLevel = isServer ? (ServerLevel) level : null;
        RecipeMap clientRecipes = isServer ? null : ClientStorage.getClientRecipes();
        FurnaceBlockEntity furnace = new FurnaceBlockEntity(BlockPos.ZERO, Blocks.FURNACE.defaultBlockState());
        LootContext fuelContext = isServer ? new LootContext.Builder(new LootParams.Builder(serverLevel)
                .withParameter(LootContextParams.BLOCK_STATE, furnace.getBlockState())
                .withParameter(LootContextParams.BLOCK_ENTITY, furnace)
                .withParameter(LootContextParams.ORIGIN, Vec3.ZERO)
                .withParameter(LootContextParams.CONTAINER, furnace)
                .create(LootContextParamSets.CONTAINER_PROCESS)).create(Optional.empty()) : null;

        ModUtils.getAll(level, Registries.ITEM).forEach(item -> {
            ItemStack dummyStack = new ItemStack(item, 1);
            int fuel = isServer ? ResolvableInt.getFromItem(dummyStack, DataComponents.COOKING_FUEL, CookingFuel::burnTime, fuelContext, 0)
                    : dummyStack.has(DataComponents.COOKING_FUEL) ? 1 : 0;
            SingleRecipeInput input = new SingleRecipeInput(dummyStack);
            AbstractCookingRecipe recipe = getSmeltingRecipe(
                    input, isServer, serverLevel, clientRecipes, level
            );

            SuperheatedBlastingRecipe superheatedRecipe = (SuperheatedBlastingRecipe)
                    getRecipe(input, isServer, serverLevel, clientRecipes, level, ModRecipes.SUPERHEATED_BLASTING_SUPPLIER.get());
            int superheatTicks = Objects.requireNonNullElse(dummyStack.getData(ModDataMaps.SUPERHEAT_TICKS), 0);
            if (recipe != null || fuel > 0 || superheatedRecipe != null || superheatTicks > 0) {
                smeltingDataCache.put(item, new ItemSmeltingData(recipe, fuel, superheatedRecipe, superheatTicks));
            }
        });
        LOGGER.debug("Rebuilding smelting data map took {}ms", System.currentTimeMillis() - start);
    }



    public void rebuildEffectMixes() {
        List<EffectMix> mixes = new ArrayList<>();
        BuiltInRegistries.MOB_EFFECT.listElements().forEach(result -> {
            Pair<Holder<MobEffect>, Holder<MobEffect>> pair = result.getData(ModDataMaps.EFFECT_MIXES);
            if (pair == null) return;
            Holder<MobEffect> a = pair.getFirst();
            Holder<MobEffect> b = pair.getSecond();
            if (a.equals(b)) return;
            mixes.add(new EffectMix(result, a, b));
        });
        effectMixes = List.copyOf(mixes);
    }


    public boolean isClient() {
        return isClient;
    }

    public boolean isServer() {
        return !isClient;
    }


    public record ItemSmeltingData(AbstractCookingRecipe recipe, int fuelValue,
                                   SuperheatedBlastingRecipe superheatedRecipe, int superheatTicks) {
        public static final int DEFAULT_COOKING_TIME = 20;
        public static final ItemSmeltingData DEFAULT = new ItemSmeltingData(null, 0, null, 0);

        @Override
        public String toString() {
            return "ItemSmeltingData{" +
                    "recipe=" + recipe +
                    ", fuelValue=" + fuelValue +
                    ", superheatedRecipe=" + superheatedRecipe +
                    ", superheatTicks=" + superheatTicks +
                    '}';
        }
    }

    public record EffectMix(Holder<MobEffect> result, Holder<MobEffect> first, Holder<MobEffect> second) {}
}
