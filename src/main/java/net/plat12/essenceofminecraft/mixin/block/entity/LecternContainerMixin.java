package net.plat12.essenceofminecraft.mixin.block.entity;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.world.level.block.entity.LecternBlockEntity$1")
public class LecternContainerMixin {

    /**
     * Modify canPlaceItem to allow enchanted books
     *
     * @author EssenceDev
     * @reason inject impossible
     */
    @Overwrite
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == 0 && (stack.has(DataComponents.WRITABLE_BOOK_CONTENT) ||
                stack.has(DataComponents.WRITTEN_BOOK_CONTENT) ||
                stack.is(Items.ENCHANTED_BOOK));
    }

    @Inject(method = "stillValid", at = @At("HEAD"), cancellable = true)
    public void eomc$stillValidWithEnchantedBooks(Player player, CallbackInfoReturnable<Boolean> cir) {
        LecternBlockEntity lectern = ((LecternContainerAccessor) this).eomc$getLecternBlockEntity();
        ItemStack book = lectern.getBook();

        boolean hasValidBook = book.has(DataComponents.WRITABLE_BOOK_CONTENT) ||
                book.has(DataComponents.WRITTEN_BOOK_CONTENT) ||
                book.is(Items.ENCHANTED_BOOK);

        if (Container.stillValidBlockEntity(lectern, player) && hasValidBook) {
            cir.setReturnValue(true);
        }
    }
}

