package net.plat12.essenceofminecraft.mixin.entity.ai;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.Brain;
import net.plat12.essenceofminecraft.entity.goal.FleeCampfireGoal;
import net.plat12.essenceofminecraft.entity.smart.goal.SmartGoal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Brain.class)
public class BrainMixin {

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void eomc$pauseForMovementGoals(ServerLevel level, LivingEntity body, CallbackInfo ci) {
        if (body instanceof Mob mob && (SmartGoal.isMoving(mob) || FleeCampfireGoal.isFleeing(mob))) {
            ci.cancel();
        }
    }
}
