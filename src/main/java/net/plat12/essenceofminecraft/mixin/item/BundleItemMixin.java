package net.plat12.essenceofminecraft.mixin.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import net.plat12.essenceofminecraft.util.ModUtils;
import org.apache.commons.lang3.math.Fraction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

import static net.plat12.essenceofminecraft.enchantment.EnchantmentUtils.getBundleCapacity;


@Mixin(BundleItem.class)
public class BundleItemMixin {

    private static final int FULL_BAR_COLOR = ARGB.colorFromFloat(1.0F, 1.0F, 0.33F, 0.33F);
    private static final int BAR_COLOR = ARGB.colorFromFloat(1.0F, 0.44F, 0.53F, 1.0F);

    @Redirect(
            method = "removeOneItemFromBundle",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/component/BundleContents;asMutable()Lnet/minecraft/world/item/component/BundleContents$Mutable;"
            )
    )
    private static BundleContents.Mutable eomc$scaleCapacityOnRemove(
            BundleContents contents,
            ItemStack bundle, Player player, BundleContents bundleContents
    ) {
        BundleContents.Mutable mutable = contents.asMutable();
        ((ModUtils.BundleContentsMutableAccessor) mutable)
                .eomc$setMaxCapacity(getBundleCapacity(bundle, player.level()));
        return mutable;
    }

    @Unique
    private static Fraction eomc$getFullness(ItemStack stack) {
        BundleContents contents = stack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
        return contents.weight().result()
                .map(w -> w.divideBy(Fraction.getFraction(getBundleCapacity(stack, ModUtils.MC.getLevel()), 64)))
                .orElse(Fraction.ONE);
    }

    @Redirect(
            method = "overrideStackedOnOther",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/component/BundleContents;asMutable()Lnet/minecraft/world/item/component/BundleContents$Mutable;"
            )
    )
    private BundleContents.Mutable eomc$scaleCapacityOnStack(
            BundleContents contents,
            ItemStack bundle, Slot slot, ClickAction action, Player player
    ) {
        BundleContents.Mutable mutable = contents.asMutable();
        ((ModUtils.BundleContentsMutableAccessor) mutable)
                .eomc$setMaxCapacity(getBundleCapacity(bundle, player.level()));
        return mutable;
    }

    @Redirect(
            method = "overrideOtherStackedOnMe",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/component/BundleContents;asMutable()Lnet/minecraft/world/item/component/BundleContents$Mutable;",
                    ordinal = 0
            )
    )
    private BundleContents.Mutable eomc$scaleCapacityOnInsert(
            BundleContents contents,
            ItemStack bundle, ItemStack other, Slot slot, ClickAction action, Player player, SlotAccess access
    ) {
        BundleContents.Mutable mutable = contents.asMutable();
        ((ModUtils.BundleContentsMutableAccessor) mutable)
                .eomc$setMaxCapacity(getBundleCapacity(bundle, player.level()));
        return mutable;
    }

    @Inject(method = "getTooltipImage", at = @At("HEAD"))
    private void eomc$showEnchantedCapacity(ItemStack bundle, CallbackInfoReturnable<Optional<TooltipComponent>> cir) {
        BundleContents contents = bundle.get(DataComponents.BUNDLE_CONTENTS);
        if (contents != null && !contents.isEmpty()) {
            ((ModUtils.BundleContentsAccessor) (Object) contents)
                    .eomc$setMaxCapacity(getBundleCapacity(bundle, ModUtils.MC.getLevel()));
        }
    }

    @Inject(method = "isBarVisible", at = @At("HEAD"), cancellable = true)
    private void eomc$showBarWhenNotEmpty(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(!stack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY).isEmpty());
    }

    @Inject(method = "getBarWidth", at = @At("HEAD"), cancellable = true)
    private void eomc$scaleBarWidth(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(Math.min(13, Math.round(13.0F * eomc$getFullness(stack).floatValue())));
    }

    @Inject(method = "getBarColor", at = @At("HEAD"), cancellable = true)
    private void eomc$scaleBarColor(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(eomc$getFullness(stack).compareTo(Fraction.ONE) >= 0 ? FULL_BAR_COLOR : BAR_COLOR);
    }
}
