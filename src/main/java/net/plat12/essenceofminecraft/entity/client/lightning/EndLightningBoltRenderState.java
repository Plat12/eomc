package net.plat12.essenceofminecraft.entity.client.lightning;

import net.minecraft.client.renderer.entity.state.LightningBoltRenderState;
import net.minecraft.world.phys.Vec3;

public class EndLightningBoltRenderState extends LightningBoltRenderState {
    public Vec3 voidOrigin = Vec3.ZERO;
    public float reach;
}
