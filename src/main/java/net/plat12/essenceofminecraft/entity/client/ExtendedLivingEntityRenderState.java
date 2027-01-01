package net.plat12.essenceofminecraft.entity.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.plat12.essenceofminecraft.util.ModUtils;

public class ExtendedLivingEntityRenderState extends LivingEntityRenderState {


    public long ageInMs() {
        return ModUtils.ticksToMs(ageInTicks);
    }


}
