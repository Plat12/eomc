package net.plat12.essenceofminecraft.entity.client.raiser;

import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;

public class RaiserModel extends EntityModel<RaiserRenderState> implements HeadedModel {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(modIdentifier("raiser"), "main");
    private final ModelPart head;

    private final KeyframeAnimation walkAnimation;
    private final KeyframeAnimation headAnimation;

    public RaiserModel(ModelPart root) {
        super(root);
        this.head = root.getChild("whole_body").getChild("head");
        walkAnimation = RaiserAnimation.WALK.bake(root);
        headAnimation = RaiserAnimation.HEAD_OPENING.bake(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();

        PartDefinition wholeBody = meshdefinition.getRoot().addOrReplaceChild("whole_body", CubeListBuilder.create(), PartPose.offset(0.0F, 7.0F, 0.0F));

        PartDefinition head = wholeBody.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -6.0F, -4.0F, 8.0F, 6.0F, 8.0F, CubeDeformation.NONE), PartPose.offset(0.0F, -7.0F, 0.0F));

        head.addOrReplaceChild("brain", CubeListBuilder.create().texOffs(32, 2).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 4.0F, 8.0F, CubeDeformation.NONE), PartPose.offset(0.0F, -6.0F, 0.0F));

        PartDefinition body = wholeBody.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 14).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 13.0F, 6.0F, CubeDeformation.NONE), PartPose.offset(0.0F, -7.0F, 0.0F));

        body.addOrReplaceChild("front_left_leg", CubeListBuilder.create().texOffs(0, 33).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 11.0F, 3.0F, CubeDeformation.NONE), PartPose.offset(2.5F, 13.0F, -2.5F));

        body.addOrReplaceChild("front_right_leg", CubeListBuilder.create().texOffs(0, 33).mirror().addBox(-1.5F, 0.0F, -1.5F, 3.0F, 11.0F, 3.0F, CubeDeformation.NONE).mirror(false), PartPose.offset(-2.5F, 13.0F, -2.5F));

        body.addOrReplaceChild("back_left_leg", CubeListBuilder.create().texOffs(0, 33).mirror().addBox(-1.5F, 0.0F, -1.5F, 3.0F, 11.0F, 3.0F, CubeDeformation.NONE).mirror(false), PartPose.offset(2.5F, 13.0F, 2.5F));

        body.addOrReplaceChild("back_right_leg", CubeListBuilder.create().texOffs(0, 33).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 11.0F, 3.0F, CubeDeformation.NONE), PartPose.offset(-2.5F, 13.0F, 2.5F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }
    @Override
    public void setupAnim(RaiserRenderState renderState) {
        super.setupAnim(renderState);
        long timeInMillis = (long) (renderState.headOpenness * RaiserAnimation.HEAD_OPENING_LENGTH_SECONDS * 1000f);
        headAnimation.apply(timeInMillis, 1.0F);
        walkAnimation.applyWalk(renderState.walkAnimationPos, renderState.walkAnimationSpeed, 10.0f, 10.0f);
        applyHeadRotation(renderState.yRot, renderState.xRot);
    }

    @Override
    public ModelPart getHead() {
        return head;
    }

    private void applyHeadRotation(float headYaw, float headPitch) {
        headYaw = Math.clamp(headYaw, -30f, 30f);
        headPitch = Math.clamp(headPitch, -25f, 45);

        head.yRot = headYaw * ((float) Math.PI / 180f);
        head.xRot = headPitch * ((float) Math.PI / 180f);
    }
}
