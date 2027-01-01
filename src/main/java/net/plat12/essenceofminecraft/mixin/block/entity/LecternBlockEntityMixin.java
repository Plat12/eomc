package net.plat12.essenceofminecraft.mixin.block.entity;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.plat12.essenceofminecraft.enchantment.EnchantmentUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LecternBlockEntity.class)
public class LecternBlockEntityMixin {

    @Shadow
    private ItemStack book;


    @Inject(method = "getPageCount", at = @At("HEAD"), cancellable = true)
    private static void eomc$getEnchantedBookPageCount(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        if (stack.is(Items.ENCHANTED_BOOK)) {
            int pageCount = Math.max(1, EnchantmentUtils.getPageCount(stack));
            cir.setReturnValue(pageCount);
        }
    }

    /**
     * @author EssenceDev
     * @reason Inject impossible
     */
    @Overwrite
    public boolean hasBook() {
        return this.book.has(DataComponents.WRITABLE_BOOK_CONTENT) ||
                this.book.has(DataComponents.WRITTEN_BOOK_CONTENT) ||
                this.book.is(Items.ENCHANTED_BOOK);
    }
}