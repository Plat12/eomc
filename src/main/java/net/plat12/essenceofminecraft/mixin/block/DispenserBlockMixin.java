package net.plat12.essenceofminecraft.mixin.block;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.DropperBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.plat12.essenceofminecraft.block.dispenser.PlaceOrUseDispenseBehavior;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DispenserBlock.class)
public class DispenserBlockMixin {

    @Inject(
            method = "dispenseFrom",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;levelEvent(ILnet/minecraft/core/BlockPos;I)V"),
            cancellable = true
    )
    private void eomc$useEmptyHandWhenEmpty(ServerLevel level, BlockState state, BlockPos pos, CallbackInfo ci, @Local BlockSource source) {
        if (!((Object) this instanceof DropperBlock)
                && PlaceOrUseDispenseBehavior.INSTANCE.execute(source, ItemStack.EMPTY).shouldStop()) {
            PlaceOrUseDispenseBehavior.INSTANCE.playSuccessSound(source);
            PlaceOrUseDispenseBehavior.INSTANCE.playAnimation(source, state.getValue(DispenserBlock.FACING));
            ci.cancel();
        }
    }
}
