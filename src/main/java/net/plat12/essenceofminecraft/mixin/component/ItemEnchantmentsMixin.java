package net.plat12.essenceofminecraft.mixin.component;

import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.function.Consumer;

import static net.plat12.essenceofminecraft.enchantment.EnchantmentUtils.sortTooltipEnchantments;
import static net.plat12.essenceofminecraft.util.ClientUtils.getFullName;

@Mixin(ItemEnchantments.class)
public class ItemEnchantmentsMixin {

    @Shadow
    @Final
    public Object2IntOpenHashMap<Holder<Enchantment>> enchantments;

    @Inject(method = "addToTooltip", at = @At("HEAD"), cancellable = true)
    public void eomc$addSortedTooltip(Item.TooltipContext context, Consumer<Component> tooltipAdder, TooltipFlag tooltipFlag, DataComponentGetter components, CallbackInfo ci) {

        List<Holder<Enchantment>> sortedEnchantments = sortTooltipEnchantments(this.enchantments);

        for (Holder<Enchantment> holder : sortedEnchantments) {
            int level = this.enchantments.getInt(holder);
            if (level > 0) {
                tooltipAdder.accept(getFullName(holder, level));
            }
        }

        ci.cancel();
    }


}