package net.plat12.essenceofminecraft.mixin.block;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.plat12.essenceofminecraft.util.ModUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CampfireBlock.class)
public class CampfireBlockMixin {

    @Inject(method = "getTicker", at = @At("RETURN"), cancellable = true)
    private <T extends BlockEntity> void eomc$addCustomCampfireTick(
            Level level,
            BlockState state,
            BlockEntityType<T> blockEntityType,
            CallbackInfoReturnable<BlockEntityTicker<T>> cir) {

        BlockEntityTicker<T> originalTicker = cir.getReturnValue();

        if (originalTicker != null) {
            BlockEntityTicker<T> wrappedTicker = (tickLevel, tickPos, tickState, tickBlockEntity) -> {
                originalTicker.tick(tickLevel, tickPos, tickState, tickBlockEntity);

                if (tickBlockEntity instanceof CampfireBlockEntity campfire) {
                    ModUtils.customCampfireTick(tickLevel, tickPos, tickState, campfire);
                }
            };

            cir.setReturnValue(wrappedTicker);
        }
    }
}