package net.plat12.essenceofminecraft.data.component.components;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.plat12.essenceofminecraft.enchantment.EnchantmentUtils;
import net.plat12.essenceofminecraft.util.ClientUtils;
import net.plat12.essenceofminecraft.util.ModUtils;

import java.util.function.Consumer;

public record InnateEnchantment(ResourceKey<Enchantment> enchantment, int level) implements TooltipProvider {
    public static final Codec<InnateEnchantment> CODEC = RecordCodecBuilder.create(builder -> builder.group(
            ResourceKey.codec(Registries.ENCHANTMENT).fieldOf("enchantment").forGetter(InnateEnchantment::enchantment),
            Codec.INT.fieldOf("level").forGetter(InnateEnchantment::level)
    ).apply(builder, InnateEnchantment::new));


    @Override
    public void addToTooltip(Item.TooltipContext context, Consumer<Component> tooltipAdder, TooltipFlag flag, DataComponentGetter componentGetter) {
        Level world = context.level();
        if (world == null) world = ModUtils.MC.getLevel();
        Component text = Component.translatable("tooltip.essenceofminecraft.innate_enchantment",
                ClientUtils.getFullName(EnchantmentUtils.toHolder(EnchantmentUtils.getEnchantmentFromKey(
                        enchantment, world).orElse(null), world), level)).withStyle(ChatFormatting.GRAY);
        tooltipAdder.accept(text);
    }
}
