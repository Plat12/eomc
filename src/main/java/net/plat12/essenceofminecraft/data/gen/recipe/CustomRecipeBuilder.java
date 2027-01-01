package net.plat12.essenceofminecraft.data.gen.recipe;

import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.*;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.registries.holdersets.OrHolderSet;
import net.plat12.essenceofminecraft.crafting.ModRecipes;
import net.plat12.essenceofminecraft.crafting.recipe.CustomBlastingRecipe;
import net.plat12.essenceofminecraft.crafting.recipe.SuperheatedBlastingRecipe;

import java.util.*;

import static net.plat12.essenceofminecraft.util.ModUtils.intRound;

public abstract class CustomRecipeBuilder<T extends CustomRecipeBuilder<T>> {
    protected final ModRecipeProvider provider;
    protected ItemLike unlockedByItem;
    protected TagKey<Item> unlockedByTag;
    protected String id = "";
    protected String baseSuffix = "";
    protected ItemStackTemplate result = null;
    protected RecipeCategory category = RecipeCategory.MISC;


    protected CustomRecipeBuilder(ModRecipeProvider provider) {
        this.provider = provider;
    }

    public static Shaped shaped(ModRecipeProvider provider) {
        return new Shaped(provider);
    }

    public static Shapeless shapeless(ModRecipeProvider provider) {
        return new Shapeless(provider);
    }

    public static Stonecutting stonecutting(ModRecipeProvider provider) {
        return new Stonecutting(provider);
    }

    public static Cooking customBlasting(ModRecipeProvider provider) {
        return new Cooking(provider, ModRecipes.CUSTOM_BLASTING.get());
    }

    public static Cooking superheatedBlasting(ModRecipeProvider provider) {
        return new Cooking(provider, ModRecipes.SUPERHEATED_BLASTING.get());
    }

    public static Cooking blasting(ModRecipeProvider provider) {
        return new Cooking(provider, RecipeType.BLASTING);
    }

    public static Cooking smelting(ModRecipeProvider provider) {
        return new Cooking(provider, RecipeType.SMELTING);
    }

    public static Cooking smoking(ModRecipeProvider provider) {
        return new Cooking(provider, RecipeType.SMOKING);
    }

    public static Cooking campfire(ModRecipeProvider provider) {
        return new Cooking(provider, RecipeType.CAMPFIRE_COOKING);
    }

    public static Cooking oreSmeltSuite(ModRecipeProvider provider) {
        return smelting(provider).andAlso(RecipeType.BLASTING);
    }

    public static Cooking foodCookSuite(ModRecipeProvider provider) {
        return smelting(provider).andAlso(RecipeType.SMOKING, RecipeType.CAMPFIRE_COOKING);
    }

    protected abstract RecipeBuilder builder();

    @SuppressWarnings("unchecked")
    protected T thiz() {
        return (T) this;
    }

    public T unlockedBy(ItemLike item) {
        this.unlockedByItem = item;
        return thiz();
    }

    public T unlockedBy(TagKey<Item> tag) {
        this.unlockedByTag = tag;
        return thiz();
    }

    public T unlockedByResult() {
        if (result != null) this.unlockedByItem = result.item().value();
        return thiz();
    }

    public T result(ItemLike item, int count) {
        this.result = new ItemStackTemplate(item.asItem(), count);
        return thiz();
    }

    public T result(ItemLike item) {
        return result(item, 1);
    }

    public <C> T withComponent(DataComponentType<C> type, C value) {
        DataComponentPatch.Builder patchBuilder = DataComponentPatch.builder();
        result.components().keySet().forEach(t -> applyRawEntry(patchBuilder, result.components(), t));
        patchBuilder.set(type, value);
        this.result = new ItemStackTemplate(result.item(), result.count(), patchBuilder.build());
        return thiz();
    }

    public T withoutComponent(DataComponentType<?> type) {
        DataComponentPatch.Builder patchBuilder = DataComponentPatch.builder();
        result.components().keySet().forEach(t -> applyRawEntry(patchBuilder, result.components(), t));
        patchBuilder.remove(type);
        this.result = new ItemStackTemplate(result.item(), result.count(), patchBuilder.build());
        return thiz();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void applyRawEntry(DataComponentPatch.Builder builder, DataComponentPatch patch, DataComponentType type) {
        Object value = patch.getPatch(type);
        if (value != null) {
            builder.set(type, value);
        } else {
            builder.remove(type);
        }
    }

    public T category(RecipeCategory category) {
        this.category = category;
        return thiz();
    }

    public T id(String id) {
        this.id = id;
        return thiz();
    }

    protected Ingredient ingredientOf(TagKey<Item> tag) {
        return Ingredient.of(provider.items.getOrThrow(tag));
    }

    protected Ingredient ingredientOf(TagKey<Item>[] tags) {
        return Ingredient.of(new OrHolderSet<>(Arrays.stream(tags).map(t -> (HolderSet<Item>) provider.items.getOrThrow(t)).toList()));
    }

    protected Ingredient ingredientOf(ItemLike item) {
        return Ingredient.of(item);
    }


    public void build() {
        if (result == null) throw new IllegalStateException("Result must be set before calling build()");
        Item item = result.item().value();
        if (category == RecipeCategory.MISC && item instanceof BlockItem) {
            category = RecipeCategory.BUILDING_BLOCKS;
        }


        String suffix = id.isBlank() ? "" : "_" + id;
        String baseSuffix = this.baseSuffix.isEmpty() ? "" : "_" + this.baseSuffix;
        String fullSuffix = baseSuffix + suffix;

        boolean isUnlockedByItem = unlockedByItem != null;
        if (!isUnlockedByItem && unlockedByTag == null) {
            isUnlockedByItem = true;
            unlockedByItem = item;
        }

        Criterion<?> unlockingCriterion = isUnlockedByItem
                ? provider.has(unlockedByItem)
                : provider.has(unlockedByTag);
        String criterionId = "has_" + (isUnlockedByItem
                ? unlockedByItem.asItem()
                : unlockedByTag.location());

        RecipeBuilder builder = builder().unlockedBy(criterionId, unlockingCriterion);
        Identifier identifier = BuiltInRegistries.ITEM.getKey(item);
        String group = identifier.getNamespace().equals(Identifier.DEFAULT_NAMESPACE) ? identifier.getPath() : identifier.toString();
        builder.group(group);
        if (fullSuffix.isBlank()) {
            builder.save(provider.getOutput());
        } else {
            builder.save(provider.getOutput(), item + fullSuffix);
        }
    }

    protected void buildStonecutting(Collection<Ingredient> ingredients, int ingredientCount) {
        if (ingredients.size() != 1 || result.count() % ingredientCount != 0) {
            throw new IllegalStateException(
                    "The recipe for " + result.item().value() + " cannot be converted to stonecutting");
        }
        stonecutting(provider)
                .category(category)
                .ingredient(ingredients.iterator().next().getValues().get(0).value())
                .result(result.item().value(), result.count() / ingredientCount)
                .build();
    }

    public static class Shaped extends CustomRecipeBuilder<Shaped> {
        private final List<String> pattern = new ArrayList<>();
        private final Map<Character, Ingredient> definitions = new HashMap<>();
        private boolean alsoStonecutting;


        protected Shaped(ModRecipeProvider provider) {
            super(provider);
        }

        public Shaped andStonecutting() {
            this.alsoStonecutting = true;
            return this;
        }


        public Shaped define(char symbol, ItemLike item) {
            definitions.put(symbol, ingredientOf(item));
            return this;
        }

        public Shaped define(char symbol, TagKey<Item> tag) {
            definitions.put(symbol, ingredientOf(tag));
            return this;
        }

        public Shaped define(char symbol, TagKey<Item>... tag) {
            definitions.put(symbol, ingredientOf(tag));
            return this;
        }

        public Shaped pattern(String row) {
            if (pattern.size() < 3 && pattern.stream().allMatch(p -> p.length() == row.length())) {
                pattern.add(row);
            }
            return this;
        }

        private Item getBackupItem() {
            Map<Character, Integer> freq = new HashMap<>();
            for (String s : pattern) {
                for (char c : s.toCharArray()) {
                    if (!Character.isWhitespace(c)) {
                        freq.put(c, freq.getOrDefault(c, 0) + 1);
                    }
                }
            }

            char mostCommon = '\0';
            int maxCount = 0;

            for (Map.Entry<Character, Integer> entry : freq.entrySet()) {
                if (entry.getValue() > maxCount) {
                    maxCount = entry.getValue();
                    mostCommon = entry.getKey();
                }
            }
            return definitions.get(mostCommon).getValues().get(0).value();
        }


        @Override
        protected RecipeBuilder builder() {
            ShapedRecipeBuilder builder = ShapedRecipeBuilder.shaped(provider.items, category, result);
            pattern.forEach(builder::pattern);
            definitions.forEach(builder::define);
            return builder;
        }

        @Override
        public void build() {
            if (unlockedByItem == null && unlockedByTag == null) {
                unlockedByItem = getBackupItem();
            }
            super.build();
            if (alsoStonecutting) {
                buildStonecutting(definitions.values(), pattern.stream().mapToInt(r -> r.replace(" ", "").length()).sum());
            }
        }
    }

    public static class Shapeless extends CustomRecipeBuilder<Shapeless> {
        private final Map<Ingredient, Integer> ingredients = new HashMap<>();
        private boolean alsoStonecutting;

        protected Shapeless(ModRecipeProvider provider) {
            super(provider);
        }

        public Shapeless andStonecutting() {
            this.alsoStonecutting = true;
            return this;
        }


        public Shapeless requires(ItemLike item, int count) {
            ingredients.put(ingredientOf(item), count);
            return this;
        }

        public Shapeless requires(TagKey<Item> item, int count) {
            ingredients.put(ingredientOf(item), count);
            return this;
        }

        @SafeVarargs
        public final Shapeless requires(int count, TagKey<Item>... tags) {
            ingredients.put(ingredientOf(tags), count);
            return this;
        }




        public Shapeless requires(ItemLike item) {
            return requires(item, 1);
        }

        public Shapeless requires(TagKey<Item> item) {
            return requires(item, 1);
        }

        @SafeVarargs
        public final Shapeless requires(TagKey<Item>... item) {
            return requires(1, item);
        }





        @Override
        protected RecipeBuilder builder() {
            ShapelessRecipeBuilder builder = ShapelessRecipeBuilder.shapeless(provider.items, category, result);
            ingredients.entrySet().stream()
                    .sorted(Comparator.comparingInt(e -> -e.getValue()))
                    .forEach(e -> builder.requires(e.getKey(), e.getValue()));
            return builder;
        }

        private ItemLike getBackupItem() {
            return ingredients.entrySet().stream().max(Comparator.comparingInt(Map.Entry::getValue))
                    .get().getKey().getValues().get(0).value();
        }

        @Override
        public void build() {
            if (unlockedByItem == null && unlockedByTag == null) {
                unlockedByItem = getBackupItem();
            }
            super.build();
            if (alsoStonecutting) {
                buildStonecutting(ingredients.keySet(), ingredients.values().stream().mapToInt(Integer::intValue).sum());
            }
        }


    }

    public static class Stonecutting extends CustomRecipeBuilder<Stonecutting> {
        private Ingredient ingredient;

        protected Stonecutting(ModRecipeProvider provider) {
            super(provider);
        }

        public Stonecutting ingredient(ItemLike item) {
            this.ingredient = ingredientOf(item);
            this.unlockedByItem = item;
            this.baseSuffix = "from_" + BuiltInRegistries.ITEM.getKey(item.asItem()).getPath() + "_stonecutting";
            return this;
        }

        @Override
        protected RecipeBuilder builder() {
            return SingleItemRecipeBuilder.stonecutting(ingredient, category, result);
        }
    }

    public static class Cooking extends CustomRecipeBuilder<Cooking> {
        private final RecipeType<? extends AbstractCookingRecipe> type;
        private final List<RecipeType<? extends AbstractCookingRecipe>> alsoBuildTypes = new ArrayList<>();
        private Ingredient ingredient;
        private int cookingTime = 200;
        private CookingBookCategory cookingBookCategory = CookingBookCategory.MISC;

        protected Cooking(ModRecipeProvider provider, RecipeType<? extends AbstractCookingRecipe> type) {
            super(provider);
            this.type = type;
            if (type == ModRecipes.CUSTOM_BLASTING.get()) {
                this.baseSuffix = "eomc_blasting";
            } else if (type == RecipeType.SMELTING) {
                this.baseSuffix = "smelting";
            } else if (type == RecipeType.SMOKING) {
                this.baseSuffix = "smoking";
            } else if (type == RecipeType.BLASTING) {
                this.baseSuffix = "blasting";
            } else if (type == RecipeType.CAMPFIRE_COOKING) {
                this.baseSuffix = "campfire";
                this.cookingTime = 600;
            } else if (type == ModRecipes.SUPERHEATED_BLASTING.get()) {
                this.baseSuffix = "superheated_blasting";
            }
        }


        public Cooking ingredient(TagKey<Item> tag) {
            this.ingredient = ingredientOf(tag);
            this.unlockedByTag = tag;
            return this;
        }

        public Cooking ingredient(ItemLike item) {
            this.ingredient = ingredientOf(item);
            this.unlockedByItem = item;
            return this;
        }

        public Cooking cookingTime(int time) {
            this.cookingTime = time;
            return this;
        }

        public Cooking cookingTime(double mult) {
            return cookingTime(intRound(200 * mult));
        }

        public Cooking cookingBookCategory(CookingBookCategory category) {
            cookingBookCategory = category;
            return this;
        }

        @SafeVarargs
        public final Cooking andAlso(RecipeType<? extends AbstractCookingRecipe>... types) {
            for (RecipeType<? extends AbstractCookingRecipe> type : types) {
                if (type == this.type) continue;
                alsoBuildTypes.add(type);
            }
            return this;
        }

        @Override
        protected RecipeBuilder builder() {
            if (type == RecipeType.SMELTING) {
                return SimpleCookingRecipeBuilder.smelting(ingredient, category, cookingBookCategory, result, 0f, cookingTime);
            }
            if (type == RecipeType.SMOKING) {
                return SimpleCookingRecipeBuilder.smoking(ingredient, category, result, 0f, cookingTime);
            }
            if (type == RecipeType.CAMPFIRE_COOKING) {
                return SimpleCookingRecipeBuilder.campfireCooking(ingredient, category, result, 0f, cookingTime);
            }
            if (type == RecipeType.BLASTING) {
                return SimpleCookingRecipeBuilder.blasting(ingredient, category, cookingBookCategory, result, 0f, cookingTime);
            }
            AbstractCookingRecipe.Factory<?> factory = type == ModRecipes.SUPERHEATED_BLASTING.get()
                    ? SuperheatedBlastingRecipe::new : CustomBlastingRecipe::new;
            return new SimpleCookingRecipeBuilder(category, cookingBookCategory,
                    result, ingredient, 0f, cookingTime, factory);
        }

        @Override
        public void build() {
            super.build();
            if (alsoBuildTypes.isEmpty()) return;
            boolean thisIsFast = isFastSmelter(this.type);
            int halfTime = cookingTime / 2;
            int doubleTime = cookingTime * 2;

            for (RecipeType<? extends AbstractCookingRecipe> type : alsoBuildTypes) {
                boolean otherIsFast = isFastSmelter(type);
                int newCookingTime;
                if (type == RecipeType.CAMPFIRE_COOKING) {
                    newCookingTime = (thisIsFast ? doubleTime : cookingTime) * 3;
                } else if (thisIsFast && !otherIsFast) {
                    newCookingTime = doubleTime;
                } else if (!thisIsFast && otherIsFast) {
                    newCookingTime = halfTime;
                } else {
                    newCookingTime = cookingTime;
                }

                Cooking builder = new Cooking(provider, type);
                builder.ingredient = this.ingredient;
                builder.cookingTime = newCookingTime;
                builder.result = this.result;
                builder.category = this.category;
                builder.cookingBookCategory = this.cookingBookCategory;
                builder.id = this.id;
                builder.unlockedByItem = this.unlockedByItem;
                builder.unlockedByTag = this.unlockedByTag;
                builder.build();
            }
        }

        private boolean isFastSmelter(RecipeType<?> type) {
            return type == RecipeType.BLASTING || type == RecipeType.SMOKING;
        }
    }
}
