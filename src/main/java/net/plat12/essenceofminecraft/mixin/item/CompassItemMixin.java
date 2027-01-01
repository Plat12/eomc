package net.plat12.essenceofminecraft.mixin.item;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CompassItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.data.component.components.MultiLodestoneTracker;
import net.plat12.essenceofminecraft.data.gen.advancement.ModAdvancements;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;

@Mixin(CompassItem.class)
public abstract class CompassItemMixin {

    @Inject(method = "inventoryTick", at = @At("TAIL"))
    private void eomc$tickMultiLodestoneTracker(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot, CallbackInfo ci) {
        MultiLodestoneTracker multiTracker = stack.get(ModDataComponents.MULTI_LODESTONE_TRACKER);
        if (multiTracker != null && !multiTracker.trackers().isEmpty()) {
            MultiLodestoneTracker.tick(stack, level);
        }
    }

    @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
    private void eomc$toggleTrackedLodestone(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        BlockPos blockpos = context.getClickedPos();
        Level level = context.getLevel();
        Player player = context.getPlayer();
        ItemStack itemstack = context.getItemInHand();

        if (!level.getBlockState(blockpos).is(Blocks.LODESTONE)) {
            return;
        }

        if (player != null) {
            if (MultiLodestoneTracker.addOrRemove(itemstack, blockpos, level)) {
                SoundHelper.sound(SoundEvents.LODESTONE_COMPASS_LOCK).at(blockpos).withSource(SoundSource.PLAYERS)
                        .withDefaultPitch().serverOnly().play(level);
                if (player instanceof ServerPlayer p &&
                        itemstack.getOrDefault(ModDataComponents.MULTI_LODESTONE_TRACKER, MultiLodestoneTracker.create()).trackers().size()
                                >= 64) {
                    ModAdvancements.grantCriterion(p, "many_lodestones_tracked");
                }
            }

            cir.setReturnValue(InteractionResult.SUCCESS);
        }
    }

}
