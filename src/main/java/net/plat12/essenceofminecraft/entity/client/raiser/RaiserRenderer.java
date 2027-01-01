package net.plat12.essenceofminecraft.entity.client.raiser;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.entity.entities.raiser.RaiserEntity;

public class RaiserRenderer extends MobRenderer<RaiserEntity, RaiserRenderState, RaiserModel> {

    public RaiserRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new RaiserModel(ctx.bakeLayer(RaiserModel.LAYER_LOCATION)), 0.5f);
    }

    @Override
    public Identifier getTextureLocation(RaiserRenderState renderState) {
        return EssenceOfMinecraft.modIdentifier("textures/entity/raiser.png");
    }

    @Override
    public void extractRenderState(RaiserEntity raiser, RaiserRenderState state, float progress) {
        super.extractRenderState(raiser, state, progress);
        state.headOpenness = raiser.getHeadOpenness(progress);
    }

    @Override
    public RaiserRenderState createRenderState() {
        return new RaiserRenderState();
    }
}
