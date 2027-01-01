package net.plat12.essenceofminecraft.registry.arrow;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;

import java.util.function.Consumer;

public record ArrowParts(Holder<ArrowPart> fin, Holder<ArrowPart> shaft,
                         Holder<ArrowPart> head) implements TooltipProvider {
    public static final Codec<ArrowParts> CODEC = RecordCodecBuilder.create(builder -> builder.group(
            ArrowPartRegistry.ARROW_PART_REGISTRY.holderByNameCodec().fieldOf("fin").forGetter(ArrowParts::fin),
            ArrowPartRegistry.ARROW_PART_REGISTRY.holderByNameCodec().fieldOf("shaft").forGetter(ArrowParts::shaft),
            ArrowPartRegistry.ARROW_PART_REGISTRY.holderByNameCodec().fieldOf("head").forGetter(ArrowParts::head)
    ).apply(builder, ArrowParts::new));

    public static ArrowParts getDefault() {
        return of(Items.FEATHER, Items.STICK, Items.FLINT);
    }


    public static ArrowParts getSpectral() {
        return of(Items.FEATHER, Items.STICK, Items.GLOWSTONE_DUST);
    }


    public static ArrowParts of(Item fin, Item shaft, Item head) {
        return new ArrowParts(
                ArrowPartRegistry.findArrowPartForItem(fin, ArrowPartRegistry.Part.FIN),
                ArrowPartRegistry.findArrowPartForItem(shaft, ArrowPartRegistry.Part.SHAFT),
                ArrowPartRegistry.findArrowPartForItem(head, ArrowPartRegistry.Part.HEAD)
        );
    }

    public ArrowPart getFin() {
        return fin.value();
    }

    public ArrowPart getShaft() {
        return shaft.value();
    }

    public ArrowPart getHead() {
        return head.value();
    }

    public ArrowPart get(ArrowPartRegistry.Part part) {
        return switch (part) {
            case FIN -> getFin();
            case SHAFT -> getShaft();
            case HEAD -> getHead();
        };
    }

    @Override
    public void addToTooltip(Item.TooltipContext context, Consumer<Component> tooltipAdder, TooltipFlag flag, DataComponentGetter componentGetter) {
        if (this.equals(getDefault()) || this.equals(getSpectral())) return;
        tooltipAdder.accept(Component.translatable("tooltip.essenceofminecraft.arrow_part.head",
                new ItemStack(head.value().visualItem().value()).getItemName()).withStyle(ChatFormatting.GRAY));
        tooltipAdder.accept(Component.translatable("tooltip.essenceofminecraft.arrow_part.shaft",
                new ItemStack(shaft.value().visualItem().value()).getItemName()).withStyle(ChatFormatting.GRAY));
        tooltipAdder.accept(Component.translatable("tooltip.essenceofminecraft.arrow_part.fin",
                new ItemStack(fin.value().visualItem().value()).getItemName()).withStyle(ChatFormatting.GRAY));
    }
}
