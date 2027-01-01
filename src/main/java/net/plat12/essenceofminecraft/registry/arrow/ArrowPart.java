package net.plat12.essenceofminecraft.registry.arrow;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public record ArrowPart(Holder<Item> visualItem, List<Holder<Item>> items, Optional<TagKey<Item>> tag,
                        ArrowPartRegistry.Part partType, ArrowPartRegistry.Effect effect) {

    public static ArrowPart of(Item visualItem, List<Item> items, ArrowPartRegistry.Part partType, ArrowPartRegistry.Effect effect) {
        return of(visualItem, items, Optional.empty(), partType, effect);
    }

    public static ArrowPart of(Item visualItem, TagKey<Item> tag, ArrowPartRegistry.Part partType, ArrowPartRegistry.Effect effect) {
        return of(visualItem, List.of(visualItem), Optional.of(tag), partType, effect);
    }

    private static ArrowPart of(Item visualItem, List<Item> items, Optional<TagKey<Item>> tag, ArrowPartRegistry.Part partType, ArrowPartRegistry.Effect effect) {
        Registry<Item> registry = BuiltInRegistries.ITEM;
        return new ArrowPart(
                registry.getOrThrow(registry.getResourceKey(visualItem).orElseThrow()),
                items.stream()
                        .<Holder<Item>>map(item -> registry.getOrThrow(registry.getResourceKey(item).orElseThrow()))
                        .toList(),
                tag,
                partType,
                effect
        );
    }

    public static ArrowPart of(Item item, ArrowPartRegistry.Part partType, ArrowPartRegistry.Effect effect) {
        return of(item, List.of(item), partType, effect);
    }

    public Item getVisualItem() {
        return visualItem.value();
    }

    public boolean matches(Item item) {
        if (tag.isPresent() && BuiltInRegistries.ITEM.wrapAsHolder(item).is(tag.get())) return true;
        Optional<ResourceKey<Item>> itemKey = BuiltInRegistries.ITEM.getResourceKey(item);
        return itemKey
                .filter(itemResourceKey -> items.stream()
                        .anyMatch(holder -> Objects.equals(holder.keyOrNull(), itemResourceKey))).isPresent();

    }


}
