package net.plat12.essenceofminecraft.mixin.item;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.plat12.essenceofminecraft.enchantment.component.ModEnchantmentEffectComponents;
import net.plat12.essenceofminecraft.item.ModItems;
import net.plat12.essenceofminecraft.item.ModRarities;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.ModUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;
import java.util.function.Consumer;

import static net.minecraft.world.level.block.Block.popResource;
import static net.plat12.essenceofminecraft.enchantment.EnchantmentUtils.toScrap;
import static net.plat12.essenceofminecraft.util.ModUtils.giveOrDrop;

@Mixin(ItemStack.class)
public class ItemStackMixin {

    @Inject(
            method = "applyDamage(ILnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Consumer;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;copy()Lnet/minecraft/world/item/ItemStack;"
            )
    )
    private void eomc$giveBreakRemainder(int newDamage, @Nullable LivingEntity entity, Consumer<ItemStack> onBreak, CallbackInfo ci) {
        ItemStack stack = (ItemStack) (Object) this;
        if (stack.is(ModItems.PAINT)) {
            if (entity instanceof Player player) {
                giveOrDrop(player, new ItemStack(Items.BUCKET));
            } else if (entity != null) {
                popResource(entity.level(), entity.blockPosition(), new ItemStack(Items.BUCKET));
            }
        }
        if (entity != null
                && EnchantmentHelper.has(stack, ModEnchantmentEffectComponents.BECOME_SCRAP_ON_BREAK.get())) {
            ItemStack scrap = toScrap(stack);
            if (entity instanceof Player player) {
                giveOrDrop(player, scrap);
            } else {
                popResource(entity.level(), entity.blockPosition(), scrap);
            }
            SoundHelper.sound(ModSounds.REVENANT_FORM).at(entity.position()).withSource(SoundSource.NEUTRAL)
                    .withPitch(0.8f, 1.2f).play(entity.level(), entity.getRandom());
        }
    }

    @Inject(
            method = "addDetailsToTooltip",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;addDetailsToTooltipTail(Lnet/minecraft/world/item/Item$TooltipContext;Lnet/minecraft/world/item/component/TooltipDisplay;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/TooltipFlag;Ljava/util/function/Consumer;)V"
            )
    )
    private void eomc$addComponentTooltips(Item.TooltipContext context, TooltipDisplay tooltipDisplay,
                                     @Nullable Player player, TooltipFlag tooltipFlag,
                                     Consumer<Component> tooltipAdder, CallbackInfo ci) {
        ItemStack stack = (ItemStack) (Object) this;
        ModUtils.addComponentsToTooltip(stack, context, tooltipDisplay, tooltipFlag, tooltipAdder);
    }

    @Inject(method = "getRarity", at = @At("HEAD"), cancellable = true)
    private void eomc$useModRarity(CallbackInfoReturnable<Rarity> cir) {
        cir.setReturnValue(ModRarities.getRarity((ItemStack) (Object) this));
    }


}
