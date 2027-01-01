package net.plat12.essenceofminecraft.mixin.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.level.Level;
import net.plat12.essenceofminecraft.data.attachment.ModDataAttachments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(HappyGhast.class)
public abstract class HappyGhastMixin extends Animal {

    protected HappyGhastMixin(EntityType<? extends Animal> type, Level level) {
        super(type, level);
    }

    @Inject(method = "getControllingPassenger", at = @At("HEAD"), cancellable = true)
    private void eomc$suppressControlWhenAutopiloting(CallbackInfoReturnable<LivingEntity> cir) {
        if (this.getData(ModDataAttachments.FORCED_TARGET).isPresent()) {
            cir.setReturnValue(null);
        }
    }
}
