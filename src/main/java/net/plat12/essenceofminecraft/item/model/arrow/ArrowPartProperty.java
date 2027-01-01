package net.plat12.essenceofminecraft.item.model.arrow;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperty;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.registry.arrow.ArrowPartRegistry;
import net.plat12.essenceofminecraft.registry.arrow.ArrowParts;
import org.jetbrains.annotations.Nullable;

public record ArrowPartProperty(ArrowPartRegistry.Part part) implements SelectItemModelProperty<ResourceKey<Item>> {

    public static final MapCodec<ArrowPartProperty> MAP_CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    StringRepresentable.fromEnum(ArrowPartRegistry.Part::values).fieldOf("part").forGetter(ArrowPartProperty::part)
            ).apply(instance, ArrowPartProperty::new)
    );

    public static final SelectItemModelProperty.Type<ArrowPartProperty, ResourceKey<Item>> TYPE = SelectItemModelProperty.Type.create(
            MAP_CODEC,
            ResourceKey.codec(Registries.ITEM)
    );

    @Override
    public @Nullable ResourceKey<Item> get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed, ItemDisplayContext displayContext) {
        return stack.getOrDefault(ModDataComponents.ARROW_PARTS, ArrowParts.getDefault()).get(part).visualItem().keyOrNull();
    }

    @Override
    public Codec<ResourceKey<Item>> valueCodec() {
        return ResourceKey.codec(Registries.ITEM);
    }

    @Override
    public Type<? extends SelectItemModelProperty<ResourceKey<Item>>, ResourceKey<Item>> type() {
        return TYPE;
    }
}
