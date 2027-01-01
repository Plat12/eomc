package net.plat12.essenceofminecraft.mixin.menu;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MerchantResultSlot;
import net.minecraft.world.item.ItemStack;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.item.ModItems;
import net.plat12.essenceofminecraft.util.savedata.LostItemsSaveData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MerchantResultSlot.class)
public abstract class MerchantResultSlotMixin {

    @Inject(
            method = "onTake",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/trading/Merchant;notifyTrade(Lnet/minecraft/world/item/trading/MerchantOffer;)V"
            )
    )
    private void eomc$setLostBundleContents(Player player, ItemStack carried, CallbackInfo ci) {
        if (!(player.level() instanceof ServerLevel serverLevel)
                || !carried.is(ModItems.LOST_BUNDLE)
                || carried.has(ModDataComponents.STORED_ITEM)) return;

        carried.set(ModDataComponents.STORED_ITEM, LostItemsSaveData.getOrCreate(serverLevel).getItem());

    }
}
