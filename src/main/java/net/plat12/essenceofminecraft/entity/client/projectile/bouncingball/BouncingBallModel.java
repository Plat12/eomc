package net.plat12.essenceofminecraft.entity.client.projectile.bouncingball;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;


public class BouncingBallModel extends EntityModel<BouncingBallRenderState> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(EssenceOfMinecraft.modIdentifier("bouncing_ball_glowing"), "main");
    private final ModelPart ball;

    public BouncingBallModel(ModelPart root) {
        super(root);
        this.ball = root.getChild("ball");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition ball = partdefinition.addOrReplaceChild("ball",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-15.0F, -16.0F, -1.0F, 16.0F, 16.0F, 16.0F,
                                new CubeDeformation(0.0F)), PartPose.offset(7.0F, 16.0F, -7.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }
}
