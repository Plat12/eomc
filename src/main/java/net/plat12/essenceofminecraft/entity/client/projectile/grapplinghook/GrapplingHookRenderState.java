package net.plat12.essenceofminecraft.entity.client.projectile.grapplinghook;

import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.world.phys.Vec3;


public class GrapplingHookRenderState extends ArrowRenderState {
    int age = 0;
    Vec3 chainStart = Vec3.ZERO;
    Vec3 chainEnd = Vec3.ZERO;


    public GrapplingHookRenderState() {
    }
}

