package net.plat12.essenceofminecraft.item.items;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.data.component.components.canvas.Paint;

public class PaintItem extends Item {
    public PaintItem(Properties properties) {
        super(properties);
    }


    @Override
    public Component getName(ItemStack itemStack) {
        String suffix =
                itemStack.get(ModDataComponents.PAINT) instanceof Paint paint && paint.isGlowing() ? "_glowing" : "";
        return Component.translatable("item.essenceofminecraft.paint" + suffix);
    }
}
