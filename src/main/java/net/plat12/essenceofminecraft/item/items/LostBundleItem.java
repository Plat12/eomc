package net.plat12.essenceofminecraft.item.items;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.data.component.components.itemstack.SerializableItemStack;
import net.plat12.essenceofminecraft.data.gen.advancement.ModAdvancements;
import net.plat12.essenceofminecraft.sound.SoundHelper;

public class LostBundleItem extends Item {
    public LostBundleItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        ItemStack stack = player.getItemInHand(hand).getOrDefault(ModDataComponents.STORED_ITEM, SerializableItemStack.EMPTY).value().copy();
        if (!stack.isEmpty() && player instanceof ServerPlayer p) {
            ModAdvancements.grantCriterion(p, "open_lost_bundle");
        }
        SoundHelper.sound(SoundEvents.BUNDLE_DROP_CONTENTS).withPitch(1.1f, 1.5f).sourceEntity(player).play();
        player.setItemInHand(hand, stack);
        return InteractionResult.SUCCESS;
    }
}
