package net.plat12.essenceofminecraft.util.container;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;

public class ItemStackContainer extends ItemStacksResourceHandler implements ExtendedItemStackHandler {

    public ItemStackContainer(int size) {
        super(size);
    }

    public ItemStackContainer(NonNullList<ItemStack> stacks) {
        super(stacks);
    }

    public void serialize(String id, ValueOutput output) {
        output.store(id, this.codec, this.stacks);
    }

    public void deserialize(String id, ValueInput input) {
        input.read(id, this.codec).ifPresent(s -> this.stacks = s);
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        this.set(slot, ItemResource.of(stack), stack.getCount());
    }
}
