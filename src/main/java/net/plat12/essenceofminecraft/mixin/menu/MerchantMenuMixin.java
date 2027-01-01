package net.plat12.essenceofminecraft.mixin.menu;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.item.ModItems;
import net.plat12.essenceofminecraft.util.savedata.LostItemsSaveData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MerchantMenu.class)
public abstract class MerchantMenuMixin {

    @WrapOperation(
            method = "quickMoveStack",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/inventory/MerchantMenu;moveItemStackTo(Lnet/minecraft/world/item/ItemStack;IIZ)Z",
                    ordinal = 0
            )
    )
    private boolean eomc$setQuickMovedLostBundleContents(MerchantMenu instance, ItemStack stack, int startSlot, int endSlot, boolean backwards, Operation<Boolean> original, @Local(argsOnly = true) Player player) {
        if (player.level() instanceof ServerLevel serverLevel
                && stack.is(ModItems.LOST_BUNDLE)
                && !stack.has(ModDataComponents.STORED_ITEM)
                && instance.slots.subList(startSlot, endSlot).stream().anyMatch(s -> !s.hasItem())) {
            stack.set(ModDataComponents.STORED_ITEM, LostItemsSaveData.getOrCreate(serverLevel).getItem());
        }
        return original.call(instance, stack, startSlot, endSlot, backwards);
    }
}
