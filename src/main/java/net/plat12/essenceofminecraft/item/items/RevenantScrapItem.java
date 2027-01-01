package net.plat12.essenceofminecraft.item.items;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.enchantment.Repairable;
import net.plat12.essenceofminecraft.item.ModItems;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import static net.plat12.essenceofminecraft.util.ModUtils.addTextSmart;
import static net.plat12.essenceofminecraft.util.ModUtils.emptyLine;

public class RevenantScrapItem extends IndestructibleItem {
    public RevenantScrapItem(Properties properties) {
        super(properties);
    }

    private static Optional<Component> getCyclingMaterial(Repairable repairable) {
        if (repairable == null) return Optional.empty();
        List<Item> items = repairable.items().stream().map(Holder::value).distinct().toList();
        if (items.isEmpty()) return Optional.empty();
        int index = (int) ((System.currentTimeMillis() / 1000) % items.size());
        return Optional.of(new ItemStack(items.get(index)).getItemName());
    }

    @Override
    public void appendHoverText(ItemStack itemStack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag tooltipFlag) {
        Component essence = new ItemStack(ModItems.MYSTIC_ESSENCE.get()).getItemName();
        Component firstLine = getCyclingMaterial(itemStack.get(DataComponents.REPAIRABLE))
                .map(material -> Component.translatable("tooltip.essenceofminecraft.revenant.materials", essence, material))
                .orElseGet(() -> Component.translatable("tooltip.essenceofminecraft.revenant.material", essence));
        addTextSmart(firstLine, builder, ChatFormatting.GRAY);
        emptyLine(builder);
        Component secondLine = Component.translatable("tooltip.essenceofminecraft.revenant.restore",
                itemStack.getHoverName());
        addTextSmart(secondLine, builder, ChatFormatting.GRAY);
    }
}
