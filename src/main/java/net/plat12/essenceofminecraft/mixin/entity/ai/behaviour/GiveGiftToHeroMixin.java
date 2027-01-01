package net.plat12.essenceofminecraft.mixin.entity.ai.behaviour;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.behavior.GiveGiftToHero;
import net.minecraft.world.entity.npc.villager.Villager;
import net.plat12.essenceofminecraft.util.ModUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GiveGiftToHero.class)
public abstract class GiveGiftToHeroMixin {

    @Inject(
            method = "throwGift",
            at = @At("HEAD"),
            cancellable = true
    )
    private void eomc$throwCustomGift(ServerLevel level, Villager villager, LivingEntity target, CallbackInfo ci) {
        ModUtils.getGift(villager).ifPresent(gift -> BehaviorUtils.throwItem(villager, gift, target.position()));
        ci.cancel();
    }


    @Inject(
            method = "checkExtraStartConditions(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/npc/villager/Villager;)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private void eomc$requireAvailableGift(ServerLevel level, Villager body, CallbackInfoReturnable<Boolean> cir) {
        if (ModUtils.hasNoGifts(body)) {
            cir.setReturnValue(false);
        }
    }
}
