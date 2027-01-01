package net.plat12.essenceofminecraft.mixin.client.gui;

import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.plat12.essenceofminecraft.util.ClientUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import static net.plat12.essenceofminecraft.enchantment.EnchantmentUtils.PAGES_PER_ENCHANT_LEVEL;

@Mixin(BookViewScreen.BookAccess.class)
public class BookAccessMixin {


    @Inject(method = "fromItem", at = @At("HEAD"), cancellable = true)
    private static void eomc$readEnchantedBook(ItemStack stack, CallbackInfoReturnable<BookViewScreen.BookAccess> cir) {
        if (stack.is(Items.ENCHANTED_BOOK)) {
            List<Holder<Enchantment>> enchantsByPage = new ArrayList<>();

            Stream.of(stack.get(DataComponents.STORED_ENCHANTMENTS),
                            stack.get(DataComponents.ENCHANTMENTS))
                    .filter(Objects::nonNull)
                    .flatMap(enchantments -> enchantments.entrySet().stream())
                    .forEach(entry -> {
                        Holder<Enchantment> enchant = entry.getKey();
                        int level = entry.getIntValue();
                        for (int i = 0; i < level * PAGES_PER_ENCHANT_LEVEL; i++) {
                            enchantsByPage.add(enchant);
                        }
                    });

            int pageCount = Math.max(1, enchantsByPage.size());
            List<Component> pages = new ArrayList<>();
            for (int i = 0; i < pageCount; i++) {
                Component pageText = ClientUtils.getPageText(enchantsByPage, i);
                pages.add(pageText);
            }

            cir.setReturnValue(new BookViewScreen.BookAccess(pages));
        }
    }
}
