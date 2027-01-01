package net.plat12.essenceofminecraft.entity.client.projectile;

import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.resources.Identifier;
import net.plat12.essenceofminecraft.entity.entities.projectile.FletchedArrowProjectile;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.MOD_ID;


public class FletchedArrowRenderer extends ArrowRenderer<FletchedArrowProjectile, ArrowRenderState> {


    public FletchedArrowRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ArrowRenderState createRenderState() {
        return new ArrowRenderState();
    }


    @Override
    protected Identifier getTextureLocation(ArrowRenderState renderState) {
        return Identifier.fromNamespaceAndPath(MOD_ID,
                "textures/entity/zapped_spike1.png");
    }
}
