package net.plat12.essenceofminecraft.item.items;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public class FloatingBlockItem extends BlockItem {
    public FloatingBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        return FloatingItem.floating(stack, entity);
    }
}
