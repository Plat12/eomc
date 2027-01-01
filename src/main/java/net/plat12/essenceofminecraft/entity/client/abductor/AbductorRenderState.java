package net.plat12.essenceofminecraft.entity.client.abductor;

import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.entity.client.ExtendedLivingEntityRenderState;
import net.plat12.essenceofminecraft.entity.entities.abductor.AbductorEntity;
import net.plat12.essenceofminecraft.util.ModUtils;

public class AbductorRenderState extends ExtendedLivingEntityRenderState {
    AbductorEntity.State state = AbductorEntity.State.IDLE;
    int ticksSinceAttackStart = 0;

    AbductorEntity.State transitionFromState = null;
    long transitionStartMs = -1L;
    Vec3 lookAngle = Vec3.ZERO;

    public long msSinceAttackStart() {
        return ModUtils.ticksToMs(ticksSinceAttackStart + partialTick);
    }
}