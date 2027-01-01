package net.plat12.essenceofminecraft.registry;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Lifecycle;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.registries.holdersets.AndHolderSet;
import net.neoforged.neoforge.registries.holdersets.NotHolderSet;
import net.neoforged.neoforge.registries.holdersets.OrHolderSet;
import net.plat12.essenceofminecraft.util.ModUtils;
import org.jspecify.annotations.NonNull;

import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public record HolderHelper(
        Either<HolderLookup.Provider, BootstrapContext<?>> provider) implements HolderLookup.Provider {

    public static HolderHelper create(HolderLookup.Provider provider) {
        return new HolderHelper(Either.left(provider));
    }

    public static HolderHelper create(BootstrapContext<?> context) {
        return new HolderHelper(Either.right(context));
    }

    public static HolderHelper create(Level level) {
        return create(level.registryAccess());
    }

    public static HolderHelper create() {
        return create(ModUtils.MC.getLevel());
    }

    public static HolderSet<Item> holderSet(ItemLike... items) {
        return HolderSet.direct(Arrays.stream(items).map(l -> l.asItem().builtInRegistryHolder()).toList());
    }

    @SafeVarargs
    public static <T> HolderSet<T> join(HolderSet<T>... sets) {
        if (sets.length == 1) return sets[0];
        return new OrHolderSet<>(sets);
    }

    @SafeVarargs
    public static <T> HolderSet<T> intersect(HolderSet<T>... sets) {
        if (sets.length == 1) return sets[0];
        return new AndHolderSet<>(sets);
    }

    public static <T> void forEach(HolderSet<T> set, Consumer<T> action) {
        set.forEach(h -> action.accept(h.value()));
    }

    public <T> @NonNull Holder<T> toHolder(ResourceKey<T> key) {
        return holderOrThrow(key);
    }

    public <T> HolderSet<T> holderSet(TagKey<T> key) {
        return provider.map(
                p -> p.lookupOrThrow(key.registry()).getOrThrow(key),
                b -> b.lookup(key.registry()).get(key).orElseThrow()
        );
    }


    public HolderSet<Item> holderSet(ResourceKey<CreativeModeTab> tabKey) {
        return HolderSet.direct(
                toHolder(tabKey).value().getDisplayItems().stream()
                        .map(ItemStack::typeHolder)
                        .distinct()
                        .toList());
    }

    @SafeVarargs
    public final <T> HolderSet<T> holderSet(ResourceKey<T>... key) {
        return HolderSet.direct(Arrays.stream(key).map(this::toHolder).toList());
    }

    @Override
    public Stream<ResourceKey<? extends Registry<?>>> listRegistryKeys() {
        return provider.map(HolderLookup.Provider::listRegistryKeys, b -> {
            throw new IllegalStateException("Cannot list registry keys from a bootstrap context");
        });
    }

    @Override
    public <T> Optional<? extends HolderLookup.RegistryLookup<T>> lookup(
            ResourceKey<? extends Registry<? extends T>> resourceKey) {
        return provider.map(
                p -> p.lookup(resourceKey),
                b -> {
                    HolderGetter<T> getter = b.lookup(resourceKey);
                    return Optional.of(new HolderLookup.RegistryLookup<T>() {
                        @Override
                        public ResourceKey<? extends Registry<T>> key() {
                            //noinspection unchecked
                            return (ResourceKey<? extends Registry<T>>) resourceKey;
                        }

                        @Override
                        public Lifecycle registryLifecycle() {
                            return Lifecycle.stable();
                        }

                        @Override
                        public Optional<Holder.Reference<T>> get(ResourceKey<T> key) {
                            return getter.get(key);
                        }

                        @Override
                        public Optional<HolderSet.Named<T>> get(TagKey<T> key) {
                            return getter.get(key);
                        }

                        @Override
                        public Stream<Holder.Reference<T>> listElements() {
                            return Stream.empty();
                        }

                        @Override
                        public Stream<HolderSet.Named<T>> listTags() {
                            return Stream.empty();
                        }
                    });
                }
        );
    }

    public <T> HolderLookup.RegistryLookup<T> registryLookup(ResourceKey<? extends Registry<? extends T>> key) {
        return lookupOrThrow(key);
    }

    public <T> HolderSetBuilder<T> setBuilder() {
        return new HolderSetBuilder<>(this);
    }

    public <T> HolderSet<T> any(ResourceKey<Registry<T>> registry) {
        return registryLookup(registry).getCompleteHolderSet().orElseThrow();
    }

    public <T> HolderSet<T> xor(HolderSet<T> a, HolderSet<T> b, ResourceKey<Registry<T>> registry) {
        return subtract(new OrHolderSet<>(a, b), new AndHolderSet<>(a, b), registry);
    }

    public <T> HolderSet<T> subtract(HolderSet<T> a, HolderSet<T> b, ResourceKey<Registry<T>> registry) {
        return new AndHolderSet<>(a, negate(b, registry));
    }

    public <T> HolderSet<T> negate(HolderSet<T> set, ResourceKey<Registry<T>> registry) {
        return new NotHolderSet<>(registryLookup(registry), set);
    }

    public <T> void forEach(TagKey<T> tag, Consumer<T> action) {
        forEach(holderSet(tag), action);
    }


    public <T> Set<T> setOf(HolderSet<T> set) {
        return set.stream().map(Holder::value).collect(Collectors.toSet());
    }


    public HolderSet<Enchantment> negate(HolderSet<Enchantment> set) {
        return negate(set, Registries.ENCHANTMENT);
    }


    public HolderSet<Enchantment> subtract(HolderSet<Enchantment> a, HolderSet<Enchantment> b) {
        return subtract(a, b, Registries.ENCHANTMENT);
    }

    @SuppressWarnings("unchecked")
    public <T> HolderSet<T> mixedHolderSet(List<ResourceKey<T>> singletons, List<TagKey<T>> tags, List<HolderSet<T>> holderSets) {
        List<HolderSet<T>> sets = new ArrayList<>(holderSets);
        tags.stream().map(this::holderSet).forEach(sets::add);
        if (!singletons.isEmpty()) {
            sets.add(HolderSet.direct(singletons.stream().map(this::toHolder).toList()));
        }

        if (sets.isEmpty()) return HolderSet.direct();
        if (sets.size() == 1) return sets.getFirst();
        return new OrHolderSet<>(sets.toArray(HolderSet[]::new));
    }

    public static class HolderSetBuilder<T> {
        private final HolderHelper parent;
        private final List<ResourceKey<T>> singletons = new ArrayList<>();
        private final List<TagKey<T>> tags = new ArrayList<>();
        private final List<HolderSet<T>> holderSets = new ArrayList<>();


        public HolderSetBuilder(HolderHelper parent) {
            this.parent = parent;
        }

        public HolderSet<T> build() {
            return parent.mixedHolderSet(singletons, tags, holderSets);
        }

        public HolderSetBuilder<T> add(List<ResourceKey<T>> items) {
            singletons.addAll(items);
            return this;
        }

        public HolderSetBuilder<T> addTags(List<TagKey<T>> items) {
            tags.addAll(items);
            return this;
        }

        @SafeVarargs
        public final HolderSetBuilder<T> add(Collection<ResourceKey<T>>... items) {
            for (Collection<ResourceKey<T>> item : items) {
                singletons.addAll(item);
            }
            return this;
        }

        @SafeVarargs
        public final HolderSetBuilder<T> addTags(Collection<TagKey<T>>... items) {
            for (Collection<TagKey<T>> item : items) {
                tags.addAll(item);
            }
            return this;
        }

        @SafeVarargs
        public final HolderSetBuilder<T> add(ResourceKey<T>... items) {
            singletons.addAll(Arrays.asList(items));
            return this;
        }

        @SafeVarargs
        public final HolderSetBuilder<T> add(TagKey<T>... items) {
            tags.addAll(Arrays.asList(items));
            return this;
        }

        public HolderSetBuilder<T> add(HolderSet<T> holderSet) {
            holderSets.add(holderSet);
            return this;
        }

        @SafeVarargs
        public final HolderSetBuilder<T> add(HolderSet<T>... items) {
            holderSets.addAll(Arrays.asList(items));
            return this;
        }

        public HolderSetBuilder<T> addSets(List<HolderSet<T>> items) {
            holderSets.addAll(items);
            return this;
        }

        @SafeVarargs
        public final HolderSetBuilder<T> addSets(Collection<HolderSet<T>>... items) {
            for (Collection<HolderSet<T>> item : items) {
                holderSets.addAll(item);
            }
            return this;
        }


    }
}
