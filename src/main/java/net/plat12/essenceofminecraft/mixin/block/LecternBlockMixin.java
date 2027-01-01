package net.plat12.essenceofminecraft.mixin.block;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LecternBlock.class)
public class LecternBlockMixin {

    @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
    private void eomc$placeEnchantedBook(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                         InteractionHand hand, BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> cir) {
        if (state.getValue(LecternBlock.HAS_BOOK)) {
            return;
        }

        if (stack.is(Items.ENCHANTED_BOOK)) {
            if (!level.isClientSide()) {
                if (level.getBlockEntity(pos) instanceof LecternBlockEntity lectern) {
                    lectern.setBook(stack.consumeAndReturn(1, player), player);
                    level.setBlockAndUpdate(pos, state.setValue(LecternBlock.HAS_BOOK, true));
                    SoundHelper.sound(SoundEvents.BOOK_PUT).at(pos).withDefaultPitch().play(level);
                    level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, state));
                }
            }
            cir.setReturnValue(InteractionResult.SUCCESS);
        }
    }
}