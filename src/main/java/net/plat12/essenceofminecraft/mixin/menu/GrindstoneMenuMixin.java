package net.plat12.essenceofminecraft.mixin.menu;

import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.CommonHooks;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.enchantment.EnchantmentUtils;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static net.plat12.essenceofminecraft.enchantment.EnchantmentUtils.getEssenceStacks;
import static net.plat12.essenceofminecraft.enchantment.EnchantmentUtils.removeEnchantments;

@Mixin(GrindstoneMenu.class)
public class GrindstoneMenuMixin {


    @Inject(method = "computeResult", at = @At("HEAD"), cancellable = true)
    private void eomc$previewDisenchantedItem(ItemStack inputItem, ItemStack additionalItem, CallbackInfoReturnable<ItemStack> cir) {
        boolean isSingleItemDisenchant = (!inputItem.isEmpty() && additionalItem.isEmpty() &&
                EnchantmentUtils.canBeDisenchanted(inputItem)) ||
                (inputItem.isEmpty() && !additionalItem.isEmpty() &&
                        EnchantmentUtils.canBeDisenchanted(additionalItem));

        if (isSingleItemDisenchant) {
            ItemStack itemToDisenchant = !inputItem.isEmpty() ? inputItem : additionalItem;

            ItemStack result = itemToDisenchant.copy();
            removeEnchantments(result, entry -> !entry.getKey().is(EnchantmentTags.CURSE));
            result.remove(ModDataComponents.ESSENCE_USED_TO_ENCHANT);
            if (!EnchantmentHelper.hasAnyEnchantments(result)) {
                result.remove(ModDataComponents.WAS_RANDOMLY_ENCHANTED);
            }

            ItemEnchantments remainingEnchants = EnchantmentHelper.getEnchantmentsForCrafting(result);
            if (result.is(Items.ENCHANTED_BOOK) && remainingEnchants.isEmpty()) {
                result = result.transmuteCopy(Items.BOOK);
            }

            cir.setReturnValue(result);
        }
    }

    @Mixin(targets = "net.minecraft.world.inventory.GrindstoneMenu$4")
    public static class ResultSlotMixin {

        @Shadow(aliases = {"this$0"})
        private GrindstoneMenu grindstoneMenu;


        /**
         * @author Essencedev
         * @reason Overwrite was needed
         */
        @Overwrite
        public void onTake(Player player, ItemStack takenStack) {
            ItemStack inputItem = this.grindstoneMenu.repairSlots.getItem(0);
            ItemStack additionalItem = this.grindstoneMenu.repairSlots.getItem(1);

            boolean isSingleItemDisenchant = (!inputItem.isEmpty() && additionalItem.isEmpty() &&
                    EnchantmentUtils.canBeDisenchanted(inputItem)) ||
                    (inputItem.isEmpty() && !additionalItem.isEmpty() &&
                            EnchantmentUtils.canBeDisenchanted(additionalItem));

            if (isSingleItemDisenchant) {
                ItemStack itemToDisenchant = !inputItem.isEmpty() ? inputItem : additionalItem;

                this.grindstoneMenu.access.execute((level, blockPos) -> {
                    NonNullList<ItemStack> stacks = getEssenceStacks(itemToDisenchant, level,
                            e -> !e.getKey().is(EnchantmentTags.CURSE));
                    Containers.dropContents(level, blockPos, stacks);
                    SoundHelper.sound(SoundEvents.GRINDSTONE_USE).at(blockPos).withPitch(0.9f, 1.0f).serverOnly().play(level);
                });

                this.grindstoneMenu.repairSlots.setItem(0, ItemStack.EMPTY);
                this.grindstoneMenu.repairSlots.setItem(1, ItemStack.EMPTY);
            } else {
                if (!CommonHooks.onGrindstoneTake(this.grindstoneMenu.repairSlots,
                        this.grindstoneMenu.access,
                        player, this::getExperienceAmount)) {
                    this.grindstoneMenu.access.execute((level, blockPos) -> {
                        if (level instanceof ServerLevel) {
                            ExperienceOrb.award((ServerLevel) level, Vec3.atCenterOf(blockPos),
                                    this.getExperienceAmount(level));
                        }
                        SoundHelper.sound(SoundEvents.GRINDSTONE_USE).at(blockPos).withPitch(0.9f, 1.0f).serverOnly().play(level);
                    });
                    this.grindstoneMenu.repairSlots.setItem(0, ItemStack.EMPTY);
                    this.grindstoneMenu.repairSlots.setItem(1, ItemStack.EMPTY);
                }
            }
        }

        @Shadow
        private int getExperienceAmount(Level level) {
            throw new AssertionError();
        }
    }


}