package net.plat12.essenceofminecraft.entity.client.abductor;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.plat12.essenceofminecraft.entity.entities.abductor.AbductorEntity;

public class AbductorRenderer extends MobRenderer<AbductorEntity, AbductorRenderState, AbductorModel> {
    public AbductorRenderer(EntityRendererProvider.Context context, AbductorModel model, float shadow) {
        super(context, model, shadow);
    }

    @Override
    public Identifier getTextureLocation(AbductorRenderState renderState) {
        return null;
    }

    @Override
    public AbductorRenderState createRenderState() {
        return new AbductorRenderState();
    }

    @Override
    public void extractRenderState(AbductorEntity entity, AbductorRenderState renderState, float partialTick) {
        super.extractRenderState(entity, renderState, partialTick);

        renderState.state = entity.getState();
//        renderState.ticksSinceAttackStart = entity.getTicksSinceAttackStart();

        long ageInMs = renderState.ageInMs();
        LivingEntity target = entity.getTarget();
        renderState.lookAngle = target == null ? entity.getLookAngle() :
                target.getBoundingBox().getCenter().subtract(entity.getBoundingBox().getCenter()).normalize();

        if (entity.clientPreviousState != renderState.state) {
            entity.clientTransitionStartMs = ageInMs;
        }

        long elapsedSinceTransition = ageInMs - entity.clientTransitionStartMs;
        if (entity.clientPreviousState != null
                && elapsedSinceTransition < AbductorAnimation.BLEND_LENGTH_MILLISECONDS) {
            renderState.transitionFromState = entity.clientPreviousState;
            renderState.transitionStartMs = entity.clientTransitionStartMs;
        } else {
            renderState.transitionFromState = null;
            renderState.transitionStartMs = -1L;
            entity.clientPreviousState = renderState.state;
        }
    }
}
