package net.plat12.essenceofminecraft.mixin.entity.ai.goal;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PanicGoal.class)
public abstract class PanicGoalMixin {

    @Final
    @Shadow
    protected PathfinderMob mob;

    private long eomc$spreadStartTick = -1L;

    private long eomc$spreadCooldown = 0L;

    @Inject(method = "shouldPanic", at = @At("HEAD"), cancellable = true)
    private void eomc$panicWhenNeighborsPanic(CallbackInfoReturnable<Boolean> cir) {
        long gameTime = mob.level().getGameTime();

        if (mob.getLastDamageSource() != null
                && mob.getLastDamageSource().is(DamageTypeTags.PANIC_CAUSES)) {
            eomc$spreadStartTick = -1L;
            return;
        }

        if (gameTime < eomc$spreadCooldown) {
            return;
        }

        boolean neighborPanicking = mob.level()
                .getEntitiesOfClass(PathfinderMob.class, mob.getBoundingBox().inflate(3))
                .stream()
                .anyMatch(m -> m != mob && m.isPanicking() && mob.hasLineOfSight(m));

        if (!neighborPanicking) {
            eomc$spreadStartTick = -1L;
            return;
        }

        if (eomc$spreadStartTick < 0L) {
            eomc$spreadStartTick = gameTime;
        }

        if (gameTime - eomc$spreadStartTick > 100L) {
            eomc$spreadStartTick = -1L;
            eomc$spreadCooldown = gameTime + 100L;
            return;
        }

        cir.setReturnValue(true);
    }
}
