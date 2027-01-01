package net.plat12.essenceofminecraft.data.component.components.itemstack;

import com.mojang.serialization.Codec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

public record SerializableItemStack(ItemStack value) {

    public static final Codec<SerializableItemStack> CODEC = ItemStack.CODEC.xmap(SerializableItemStack::new, SerializableItemStack::value);
    public static final StreamCodec<RegistryFriendlyByteBuf, SerializableItemStack> STREAM_CODEC = ItemStack.STREAM_CODEC.map(SerializableItemStack::new, SerializableItemStack::value);
    public static final SerializableItemStack EMPTY = new SerializableItemStack(ItemStack.EMPTY);

    public SerializableItemStack {
        value = value.copy();
    }

    public static SerializableItemStack template(ItemStack stack) {
        return new SerializableItemStack(stack.copyWithCount(1));
    }

    @Override
    public ItemStack value() {
        return value.copy();
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        return ItemStack.matches(value, ((SerializableItemStack) o).value);
    }

    @Override
    public int hashCode() {
        return value.getCount() * 31 + ItemStack.hashItemAndComponents(value);
    }

    public boolean isSameItemSameComponents(ItemStack stack) {
        return ItemStack.isSameItemSameComponents(value, stack);
    }

    public boolean matches(ItemStack stack) {
        return ItemStack.matches(value, stack);
    }

    public boolean isEmpty() {
        return this == SerializableItemStack.EMPTY || value.isEmpty();
    }

}
