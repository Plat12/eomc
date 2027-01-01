package net.plat12.essenceofminecraft.crafting.recipe;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.plat12.essenceofminecraft.crafting.ModRecipes;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.data.gen.datamap.ModDataMaps;
import net.plat12.essenceofminecraft.data.gen.tag.ModTags;
import net.plat12.essenceofminecraft.item.ModItems;
import net.plat12.essenceofminecraft.util.payload.SyncedStorage;
import org.jspecify.annotations.NonNull;

import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static net.plat12.essenceofminecraft.util.ModUtils.intRound;

public class UniversalPotionRecipe extends BrewingRecipe {
    public static final String BASE_TRANSLATION_KEY = "potion.essenceofminecraft.";
    public static final Item POTION_BASE = Items.NETHER_WART;
    public static final Item POTION_AMPLIFIER = Items.GLOWSTONE_DUST;
    public static final Item POTION_EXTENDER = Items.REDSTONE;
    public static final Item POTION_CORRUPTOR = Items.FERMENTED_SPIDER_EYE;
    public static final Item POTION_SPLASHIFIER = Items.GUNPOWDER;
    public static final Item POTION_LINGERIFIER = Items.DRAGON_BREATH;
    public static final int MAX_ARROWS_PER_SLOT = 6;
    public static final Comparator<ItemStack> POTION_COMPARATOR = potionComparator();


    public static final List<Item> POTION_ITEMS = List.of(Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION);
    private static final int[] SINGLE_AMPLIFIER = {0};


    public UniversalPotionRecipe() {
        super(PotionIngredient.of(Items.POTION), PotionIngredient.of(POTION_BASE), new ItemStackTemplate(Items.POTION));
    }

    private static ItemStack tryTipArrow(ItemStack arrow, ItemStack reagent) {
        if (!(reagent.getItem() instanceof PotionItem)) return ItemStack.EMPTY;
        PotionContents potion = reagent.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
        if (!potion.hasEffects()) return ItemStack.EMPTY;

        ItemStack result = arrow.is(Items.ARROW) ? arrow.transmuteCopy(Items.TIPPED_ARROW, arrow.getCount()) : arrow.copy();
        result.set(DataComponents.POTION_CONTENTS, potion);
        result.set(DataComponents.POTION_DURATION_SCALE,
                new ItemStack(Items.TIPPED_ARROW).get(DataComponents.POTION_DURATION_SCALE));
        return result;
    }

    private static ItemStack tryCreatePotion(ItemStack input, ItemStack reagent, PotionContents inputPotion, Item reagentItem) {
        if (!(input.getItem() instanceof PotionItem potionItem)) return ItemStack.EMPTY;
        Holder<Potion> potion = inputPotion.potion().orElse(null);
        if (potion == null) return ItemStack.EMPTY;

        if (reagentItem == POTION_SPLASHIFIER || reagentItem == POTION_LINGERIFIER) {
            if (!potion.equals(Potions.WATER)) return ItemStack.EMPTY;
            return tryChangePotionType(inputPotion, potionItem,
                    reagentItem == POTION_SPLASHIFIER, reagentItem == POTION_LINGERIFIER);
        }

        // awkward potion
        if (reagentItem == POTION_BASE) {
            if (!potion.equals(Potions.WATER)) return ItemStack.EMPTY;
            ItemStack result = new ItemStack(potionItem);
            result.set(DataComponents.POTION_CONTENTS, new PotionContents(Potions.AWKWARD));
            return result;
        }

        // base potion
        if (!potion.equals(Potions.AWKWARD)) return ItemStack.EMPTY;

        Holder<MobEffect> reagentEffect = reagent.getData(ModDataMaps.POTION_INGREDIENTS);
        if (reagentEffect == null) return ItemStack.EMPTY;

        Integer duration = Optional.ofNullable(reagentEffect.getData(ModDataMaps.EFFECT_POTION_DATA))
                .map(ModDataMaps.EffectPotionData::defaultDuration)
                .orElse(null);
        if (duration == null) return ItemStack.EMPTY;

        ItemStack result = new ItemStack(potionItem);
        result.set(DataComponents.POTION_CONTENTS, potion(new MobEffectInstance(reagentEffect, duration, 0)));
        return result;
    }

    private static ItemStack tryModifyPotion(ItemStack input, ItemStack reagent, PotionContents inputPotion, Item reagentItem, Level level) {
        if (!(input.getItem() instanceof PotionItem inputItem)) return ItemStack.EMPTY;

        List<MobEffectInstance> inputEffects = getEffects(inputPotion);

        int maxMixEffects = ModConfig.Crafting.Brewing.MAX_MIXED_EFFECTS.getAsInt();
        if (maxMixEffects > 1 && reagentItem == inputItem) {
            return tryMixPotions(reagent, inputEffects, inputItem, maxMixEffects, maxAmplifier(), level);
        }

        if (reagentItem == POTION_SPLASHIFIER || reagentItem == POTION_LINGERIFIER) {
            return tryChangePotionType(inputPotion, inputItem,
                    reagentItem == POTION_SPLASHIFIER, reagentItem == POTION_LINGERIFIER);
        }

        if (reagentItem == POTION_CORRUPTOR) {
            return tryCorrupt(inputItem, inputEffects, level);
        }

        if (inputEffects.size() != 1) return ItemStack.EMPTY;
        MobEffectInstance inputEffect = inputEffects.getFirst();

        if (reagentItem == POTION_AMPLIFIER) {
            int maxAmpl = maxAmplifier();
            return maxAmpl >= 0 ? tryAmplify(inputItem, inputEffect, maxAmpl) : ItemStack.EMPTY;
        }

        if (reagentItem == POTION_EXTENDER) {
            int maxExtensionSteps = ModConfig.Crafting.Brewing.MAX_EXTENSION_STEPS.getAsInt();
            return maxExtensionSteps > 0 ? tryExtend(inputItem, inputEffect, maxExtensionSteps + 1) : ItemStack.EMPTY;
        }

        return ItemStack.EMPTY;
    }

    private static ItemStack tryCorrupt(Item inputItem, List<MobEffectInstance> inputEffects, Level level) {
        int maxAmplifier = maxAmplifier();
        boolean anyCorrupted = false;
        Map<Holder<MobEffect>, MobEffectInstance> resultEffects = new LinkedHashMap<>();
        for (MobEffectInstance effect : inputEffects) {
            ModDataMaps.EffectPotionData data = effect.getEffect().getData(ModDataMaps.EFFECT_POTION_DATA);
            Holder<MobEffect> corrupted = data == null ? null : data.corrupted().orElse(null);
            int corruptedDefaultDuration = corrupted == null ? 0 : getDefaultDuration(corrupted);
            if (corruptedDefaultDuration > 0) {
                int corruptedDuration = intRound(
                        corruptedDefaultDuration * ((double) effect.getDuration() / data.defaultDuration()));
                effect = new MobEffectInstance(corrupted, corruptedDuration, effect.getAmplifier());
                anyCorrupted = true;
            }
            if (!addEffect(resultEffects, effect, maxAmplifier)) return ItemStack.EMPTY;
        }
        if (!anyCorrupted || !applyEffectMixes(resultEffects, maxAmplifier, level)) return ItemStack.EMPTY;

        ItemStack result = new ItemStack(inputItem);
        result.set(DataComponents.POTION_CONTENTS, potion(resultEffects.values().stream().sorted().toList()));
        return result;
    }

    private static ItemStack tryExtend(Item inputItem, MobEffectInstance inputEffect, int maxMult) {
        int duration = inputEffect.getDuration();
        if (duration <= 0) return ItemStack.EMPTY;

        Holder<MobEffect> effect = inputEffect.getEffect();
        if (effect.value().isInstantaneous()) return ItemStack.EMPTY;
        int defaultDuration = getDefaultDuration(effect);
        if (duration >= defaultDuration * maxMult) return ItemStack.EMPTY;

        ItemStack result = new ItemStack(inputItem);
        MobEffectInstance extended = new MobEffectInstance(effect,
                duration + defaultDuration, inputEffect.getAmplifier());
        result.set(DataComponents.POTION_CONTENTS, potion(extended));
        return result;
    }

    private static boolean addEffect(Map<Holder<MobEffect>, MobEffectInstance> map, MobEffectInstance effect, int maxAmplifier) {
        Holder<MobEffect> key = effect.getEffect();
        boolean amplifiable = isAmplifiable(key);
        int effectiveMax = amplifiable ? maxAmplifier : 0;

        if (effect.getAmplifier() > effectiveMax) {
            effect = new MobEffectInstance(key, effect.getDuration(), effectiveMax);
        }

        MobEffectInstance existing = map.get(key);
        if (existing == null) {
            map.put(key, effect);
            return true;
        }

        if (!amplifiable) {
            int merged = existing.getDuration() + effect.getDuration();

            if (!key.value().isInstantaneous()) {
                int maxDuration = (1 + ModConfig.Crafting.Brewing.MAX_EXTENSION_STEPS.getAsInt())
                        * getDefaultDuration(key);
                if (maxDuration > 0 && merged > maxDuration) return false;
            }

            map.put(key, new MobEffectInstance(key, merged, 0));
            return true;
        }

        int amp = existing.getAmplifier();
        if (amp != effect.getAmplifier() || amp >= effectiveMax) return false;
        map.put(key, new MobEffectInstance(key, existing.getDuration() + effect.getDuration(), amp + 1));
        return true;
    }

    private static ItemStack craft(ItemStack input, ItemStack reagent, Level level) {
        if (input.isEmpty() || reagent.isEmpty()) return ItemStack.EMPTY;

        PotionContents inputPotion = input.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
        boolean hasEffects = inputPotion.hasEffects();
        if (!hasEffects && (input.is(Items.ARROW) || input.is(ModItems.FLETCHED_ARROW)))
            return tryTipArrow(input, reagent);
        if (inputPotion.potion().isEmpty() && !hasEffects) return ItemStack.EMPTY;

        Item reagentItem = reagent.getItem();
        return hasEffects
                ? tryModifyPotion(input, reagent, inputPotion, reagentItem, level)
                : tryCreatePotion(input, reagent, inputPotion, reagentItem);
    }

    public static PotionContents randomPotion(Level level) {
        RandomSource random = level.getRandom();
        Holder<MobEffect> effect = Util.getRandomSafe(level.registryAccess()
                .lookupOrThrow(Registries.MOB_EFFECT)
                .listElements()
                .filter(e -> e.getData(ModDataMaps.EFFECT_POTION_DATA) != null)
                .toList(), random).orElse(null);
        if (effect == null) return PotionContents.EMPTY;

        int extensionLevel = 1;
        int amplifier = 0;

        if (!effect.value().isInstantaneous()) {
            for (int i = 0; i < ModConfig.Crafting.Brewing.MAX_EXTENSION_STEPS.getAsInt(); i++) {
                if (random.nextDouble() < 0.25) {
                    extensionLevel++;
                }
            }
        }

        if (isAmplifiable(effect)) {
            for (int i = 0; i < maxAmplifier(); i++) {
                if (random.nextDouble() < 0.25) {
                    amplifier++;
                }
            }
        }

        int duration = extensionLevel * getDefaultDuration(effect);

        if (duration <= 0) return PotionContents.EMPTY;


        return potion(new MobEffectInstance(effect, duration, amplifier));
    }

    private static Stream<PotionContents> allPotionContents(HolderLookup.Provider provider) {
        int maxAmplifier = maxAmplifier();
        int maxExtensionSteps = ModConfig.Crafting.Brewing.MAX_EXTENSION_STEPS.getAsInt();
        int[] amplifiers = maxAmplifier > 2
                ? new int[]{0, maxAmplifier / 2, maxAmplifier}
                : IntStream.rangeClosed(0, maxAmplifier).toArray();
        return provider
                .lookupOrThrow(Registries.MOB_EFFECT)
                .listElements()
                .flatMap(effect -> {
                    ModDataMaps.EffectPotionData data = effect.getData(ModDataMaps.EFFECT_POTION_DATA);
                    if (data == null) return Stream.empty();
                    int[] effectAmplifiers = isAmplifiable(effect) ? amplifiers : SINGLE_AMPLIFIER;
                    int defaultDuration = data.defaultDuration();
                    List<PotionContents> potions = new ArrayList<>();
                    boolean instantaneous = effect.value().isInstantaneous();
                    for (int amplifier : effectAmplifiers) {
                        if (!instantaneous) {
                            int maxDuration = (1 + maxExtensionSteps) * defaultDuration;

                            potions.add(potion(new MobEffectInstance(effect, defaultDuration, amplifier)));
                            if (maxExtensionSteps > 0) {
                                potions.add(potion(new MobEffectInstance(effect, maxDuration, amplifier)));
                            }
                        } else {
                            potions.add(potion(new MobEffectInstance(effect, 1, amplifier)));
                        }
                    }
                    return potions.stream();
                });
    }

    @Override
    public PotionIngredient getInput() {
        return new PotionIngredient(Ingredient.of(Stream.concat(POTION_ITEMS.stream(),
                Stream.of(Items.ARROW, ModItems.FLETCHED_ARROW.get()))), Optional.empty());
    }

    private static int maxAmplifier() {
        return ModConfig.Crafting.Brewing.MAX_AMPLIFIER.getAsInt() - 1;
    }


    private static ItemStack tryChangePotionType(PotionContents inputPotion, PotionItem inputItem, boolean splash, boolean linger) {
        if (linger == splash) return ItemStack.EMPTY;
        if ((inputItem == Items.LINGERING_POTION && linger)
                || (inputItem == Items.SPLASH_POTION && splash)) return ItemStack.EMPTY;

        ItemStack result = new ItemStack(linger ? Items.LINGERING_POTION : Items.SPLASH_POTION);
        result.set(DataComponents.POTION_CONTENTS, inputPotion);
        return result;
    }

    @Override
    public PotionIngredient getReagent() {
        Stream<Item> modifiers = Stream.of(POTION_BASE, POTION_AMPLIFIER, POTION_EXTENDER,
                POTION_CORRUPTOR, POTION_SPLASHIFIER, POTION_LINGERIFIER);
        Stream<Item> effectIngredients = BuiltInRegistries.ITEM.getDataMap(ModDataMaps.POTION_INGREDIENTS)
                .keySet().stream().map(BuiltInRegistries.ITEM::getValue);
        return new PotionIngredient(Ingredient.of(Stream.of(modifiers, POTION_ITEMS.stream(), effectIngredients)
                .flatMap(s -> s).distinct()), Optional.empty());
    }

    @Override
    public boolean matches(BrewingInput brewingInput, Level level) {
        return !craft(brewingInput.input(), brewingInput.reagent(), level).isEmpty();
    }

    private static @NonNull Integer getDefaultDuration(Holder<MobEffect> effect) {
        return Optional.ofNullable(effect.getData(ModDataMaps.EFFECT_POTION_DATA))
                .map(ModDataMaps.EffectPotionData::defaultDuration)
                .orElse(0);
    }

    private static ItemStack tryAmplify(Item inputItem, MobEffectInstance inputEffect, int maxAmplifier) {
        if (!isAmplifiable(inputEffect.getEffect())) return ItemStack.EMPTY;
        int amplifier = inputEffect.getAmplifier();
        if (amplifier >= maxAmplifier) return ItemStack.EMPTY;

        ItemStack result = new ItemStack(inputItem);
        MobEffectInstance amplified = new MobEffectInstance(inputEffect.getEffect(), inputEffect.getDuration(),
                amplifier + 1);
        result.set(DataComponents.POTION_CONTENTS, potion(amplified));
        return result;
    }

    private static ItemStack tryMixPotions(ItemStack reagent, List<MobEffectInstance> inputEffects, PotionItem inputItem,
                                           int maxEffects, int maxAmplifier, Level level) {
        List<MobEffectInstance> reagentEffects = getEffects(reagent.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY));
        if (reagentEffects.isEmpty() || inputEffects.isEmpty()) return ItemStack.EMPTY;

        Map<Holder<MobEffect>, MobEffectInstance> merged = new LinkedHashMap<>();
        for (MobEffectInstance e : inputEffects) merged.put(e.getEffect(), e);
        for (MobEffectInstance reagentEffect : reagentEffects) {
            if (!addEffect(merged, reagentEffect, maxAmplifier)) return ItemStack.EMPTY;
        }

        if (!applyEffectMixes(merged, maxAmplifier, level)) return ItemStack.EMPTY;
        if (merged.size() > maxEffects) return ItemStack.EMPTY;

        ItemStack result = new ItemStack(inputItem);
        result.set(DataComponents.POTION_CONTENTS, potion(merged.values().stream().sorted().toList()));
        return result;
    }

    @Override
    public boolean matches(BrewingInput brewingInput) {
        return this.matches(brewingInput, null);
    }




    private static boolean applyEffectMixes(Map<Holder<MobEffect>, MobEffectInstance> effects, int maxAmplifier, Level level) {
        List<SyncedStorage.EffectMix> mixes = SyncedStorage.get(level).getEffectMixes();
        if (mixes.isEmpty()) return true;

        boolean changed;
        do {
            changed = false;
            for (SyncedStorage.EffectMix mix : mixes) {
                Holder<MobEffect> first = mix.first();
                Holder<MobEffect> second = mix.second();

                MobEffectInstance a = effects.get(first);
                MobEffectInstance b = effects.get(second);
                if (a == null || b == null) continue;

                Holder<MobEffect> result = mix.result();

                int duration = Math.max(1, intRound((a.getDuration() + b.getDuration()) / 2.0));
                int amplifier = Math.max(0, intRound((a.getAmplifier() + b.getAmplifier()) / 2.0));
                amplifier = Math.min(amplifier, isAmplifiable(result) ? maxAmplifier : 0);

                effects.remove(first);
                effects.remove(second);
                if (!addEffect(effects, new MobEffectInstance(result, duration, amplifier), maxAmplifier)) {
                    return false;
                }
                changed = true;
            }
        } while (changed);
        return true;
    }


    private static PotionContents potion(List<MobEffectInstance> effects) {
        return new PotionContents(Optional.empty(), Optional.empty(), effects, Optional.empty());
    }

    private static PotionContents potion(MobEffectInstance effect) {
        return potion(List.of(effect));
    }

    private static List<MobEffectInstance> getEffects(PotionContents potion) {
        List<MobEffectInstance> effects = new ArrayList<>(2);
        potion.getAllEffects().forEach(effects::add);
        return effects;
    }

    public static Component getName(ItemStack stack) {
        PotionContents potion = stack.get(DataComponents.POTION_CONTENTS);
        if (potion == null) return null;
        List<MobEffectInstance> effects = potion.customEffects();
        int size = effects.size();
        if (size < 1) {
            return potion.getName(stack.getItem().getDescriptionId() + ".effect.");
        }
        String key = BASE_TRANSLATION_KEY + "type." + switch (stack.getItem()) {
            case TippedArrowItem _ -> "arrow";
            case LingeringPotionItem _ -> "lingering";
            case SplashPotionItem _ -> "splash";
            default -> "normal";
        };

        if (size > 2) {
            return Component.translatable(key + ".mixed");
        }

        Component firstEffect = getEffectName(effects.getFirst().getEffect());
        if (size == 2) {
            Component secondEffect = getEffectName(effects.get(1).getEffect());
            return Component.translatable(key + ".2mixed", firstEffect, secondEffect);
        }


        return Component.translatable(key, firstEffect);


    }

    private static Component getEffectName(Holder<MobEffect> effect) {
        String altKey = BASE_TRANSLATION_KEY + "effect.alt." + effect.getRegisteredName();
        return Language.getInstance().has(altKey) ? Component.translatable(altKey) : effect.value().getDisplayName();
    }

    private static boolean isAmplifiable(Holder<MobEffect> effect) {
        return !effect.is(ModTags.MobEffects.UNAFFECTED_BY_AMPLIFIER);
    }

    @Override
    public ItemStack assemble(BrewingInput brewingInput) {
        return craft(brewingInput.input(), brewingInput.reagent(), null);
    }

    public static List<ItemStack> allPotions(HolderLookup.Provider provider) {
        return new ArrayList<>(allPotionStacks(provider, POTION_ITEMS));
    }

    public static List<ItemStack> allArrows(HolderLookup.Provider provider) {
        return new ArrayList<>(allPotionStacks(provider, List.of(Items.TIPPED_ARROW)));
    }

    private static List<ItemStack> allPotionStacks(HolderLookup.Provider provider, List<Item> items) {
        return allPotionContents(provider)
                .flatMap(potion -> items.stream().map(item -> {
                    ItemStack stack = new ItemStack(item);
                    stack.set(DataComponents.POTION_CONTENTS, potion);
                    return stack;
                }))
                .sorted(POTION_COMPARATOR)
                .toList();
    }

    @Override
    public RecipeSerializer<BrewingRecipe> getSerializer() {
        return ModRecipes.UNIVERSAL_POTION.get();
    }

    private static Comparator<ItemStack> potionComparator() {
        return (p1, p2) -> {
            int typeCompare = Integer.compare(getTypeOrdinal(p1), getTypeOrdinal(p2));
            if (typeCompare != 0) return typeCompare;

            int catCompare = Integer.compare(getPotionCategory(p1), getPotionCategory(p2));
            if (catCompare != 0) return catCompare;


            PotionContents p1Contents = p1.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
            PotionContents p2Contents = p2.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);

            int p1Col = p1Contents.getColor();
            int p2Col = p2Contents.getColor();

            float[] p1HSB = Color.RGBtoHSB((p1Col >> 16) & 0xFF, (p1Col >> 8) & 0xFF, p1Col & 0xFF, null);
            float[] p2HSB = Color.RGBtoHSB((p2Col >> 16) & 0xFF, (p2Col >> 8) & 0xFF, p2Col & 0xFF, null);

            int colorCompare = Float.compare(p1HSB[0], p2HSB[0]);
            if (colorCompare == 0) colorCompare = Float.compare(p1HSB[1], p2HSB[1]);
            if (colorCompare == 0) colorCompare = Float.compare(p1HSB[2], p2HSB[2]);
            if (p1Col != p2Col && colorCompare != 0) return colorCompare;

            int nameCompare = p1.getHoverName().getString().compareTo(p2.getHoverName().getString());
            if (nameCompare != 0) return nameCompare;


            int p1Amp = p1Contents.customEffects().stream()
                    .mapToInt(MobEffectInstance::getAmplifier).sum();
            int p2Amp = p2Contents.customEffects().stream()
                    .mapToInt(MobEffectInstance::getAmplifier).sum();
            int ampCompare = Integer.compare(p1Amp, p2Amp);
            if (ampCompare != 0) return ampCompare;

            int p1Dur = p1Contents.customEffects().stream()
                    .mapToInt(MobEffectInstance::getDuration).sum();
            int p2Dur = p2Contents.customEffects().stream()
                    .mapToInt(MobEffectInstance::getDuration).sum();
            return Integer.compare(p1Dur, p2Dur);

        };
    }

    private static int getTypeOrdinal(ItemStack stack) {
        return switch (stack.getItem()) {
            case LingeringPotionItem _ -> 2;
            case SplashPotionItem _ -> 1;
            default -> 0;
        };
    }

    private static int getPotionCategory(ItemStack stack) {
        List<MobEffectInstance> effects = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY)
                .customEffects();
        if (effects.isEmpty()) return 1;

        return effects.stream()
                .mapToInt(effect -> effect.getEffect().value().isBeneficial() ? 0 : 1)
                .min()
                .orElse(1);
    }
}
