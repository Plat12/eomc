package net.plat12.essenceofminecraft.mixin.item;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.enchantment.component.ModEnchantmentEffectComponents;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static net.plat12.essenceofminecraft.enchantment.EnchantmentUtils.getEssenceValue;
import static net.plat12.essenceofminecraft.enchantment.EnchantmentUtils.toScrap;

@Mixin(Item.class)
public class ItemMixin {


    @Unique
    private static int eomc$takeFittingEssence(ItemStack stack, int existingEssence) {
        int essencePerItem = getEssenceValue(stack.copyWithCount(1));
        if (essencePerItem <= 0) return 0;
        int count = Math.min(stack.getCount(),
                (ModConfig.Crafting.Enchanting.BOTTLE_ESSENCE_CAPACITY.getAsInt() - existingEssence) / essencePerItem);
        if (count <= 0) return 0;
        stack.shrink(count);
        return count * essencePerItem;
    }

    @Inject(method = "onDestroyed", at = @At("HEAD"))
    public void eomc$dropScrapOnDestroyed(ItemEntity entity, CallbackInfo ci) {
        if (EnchantmentHelper.has(entity.getItem(), ModEnchantmentEffectComponents.BECOME_SCRAP_ON_BREAK.get())) {
            entity.level().addFreshEntity(new ItemEntity(entity.level(),
                    entity.getX(), entity.getY(), entity.getZ(),
                    toScrap(entity.getItem())));
            SoundHelper.sound(ModSounds.REVENANT_FORM).at(entity.position()).withSource(SoundSource.NEUTRAL)
                    .withPitch(0.8f, 1.2f).play(entity.level(), entity.getRandom());
        }
    }

    @Inject(method = "overrideOtherStackedOnMe", at = @At("TAIL"), cancellable = true)
    public void eomc$storeEssenceInBottles(ItemStack stack, ItemStack other, Slot slot, ClickAction action, Player player,
                                      SlotAccess access, CallbackInfoReturnable<Boolean> cir) {
        if (stack.getCount() != 1) return;
        if (stack.is(Items.GLASS_BOTTLE)) {
            int essencePoints = eomc$takeFittingEssence(other, 0);
            if (essencePoints <= 0) return;
            ItemStack mysticBottle = new ItemStack(Items.EXPERIENCE_BOTTLE);
            mysticBottle.set(ModDataComponents.STORED_ESSENCE, essencePoints);
            slot.set(mysticBottle);
            stack.shrink(stack.getCount());
            cir.setReturnValue(true);
        } else if (stack.is(Items.EXPERIENCE_BOTTLE)) {
            Integer existingEssence = stack.get(ModDataComponents.STORED_ESSENCE);
            if (existingEssence == null) return;
            int essencePoints = eomc$takeFittingEssence(other, existingEssence);
            if (essencePoints <= 0) return;
            stack.set(ModDataComponents.STORED_ESSENCE, essencePoints + existingEssence);
            cir.setReturnValue(true);
        }


    }

    @Inject(method = "getName(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/network/chat/Component;", at = @At("RETURN"), cancellable = true)
    public void eomc$prependSalted(ItemStack stack, CallbackInfoReturnable<Component> cir) {
        if (stack.has(ModDataComponents.SALTED)) {
            cir.setReturnValue(Component.translatable("tooltip.essenceofminecraft.salted", cir.getReturnValue()));
        }

    }


    @Inject(method = "getCraftingRemainder", at = @At("HEAD"), cancellable = true)
    public void eomc$keepDragonEgg(CallbackInfoReturnable<ItemStackTemplate> cir) {
        if ((Object) this == Items.DRAGON_EGG) {
            cir.setReturnValue(new ItemStackTemplate(Items.DRAGON_EGG));
        }
    }

}
