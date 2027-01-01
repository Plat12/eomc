package net.plat12.essenceofminecraft.entity.client.projectile.grapplinghook;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.model.object.projectile.ArrowModel;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;

public class GrapplingHookModel extends ArrowModel {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(modIdentifier("grappling_hook"), "main");

    public GrapplingHookModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition whole_hook = partdefinition.addOrReplaceChild("whole_hook", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -11.0F, -1.0F, 2.0F, 11.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 20.0F, 3.0F, 1.5708F, 0.0F, 0.0F));

        PartDefinition north_hook = whole_hook.addOrReplaceChild("north_hook", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        north_hook.addOrReplaceChild("bottom_r1", CubeListBuilder.create().texOffs(11, 0).addBox(1.0F, -2.0F, 0.0F, 0.0F, 3.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(10, -3).addBox(1.0F, -4.0F, -1.0F, 0.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.0F, -6.25F, -2.0F, 0.0F, 3.1416F, 0.0F));

        whole_hook.addOrReplaceChild("south_hook", CubeListBuilder.create().texOffs(10, -3).addBox(-2.0F, -4.0F, 0.0F, 0.0F, 2.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(11, 0).addBox(-2.0F, -2.0F, 1.0F, 0.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(2.0F, -6.25F, 1.0F));

        PartDefinition west_hook = whole_hook.addOrReplaceChild("west_hook", CubeListBuilder.create(), PartPose.offset(2.0F, -6.25F, 1.0F));

        west_hook.addOrReplaceChild("bottom_r2", CubeListBuilder.create().texOffs(11, 0).addBox(1.0F, -2.0F, 0.0F, 0.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));

        west_hook.addOrReplaceChild("top_r1", CubeListBuilder.create().texOffs(10, -3).addBox(1.0F, -2.0F, -1.0F, 0.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0F, 1.5708F, 0.0F));

        PartDefinition east_hook = whole_hook.addOrReplaceChild("east_hook", CubeListBuilder.create(), PartPose.offset(2.0F, -6.25F, 1.0F));

        east_hook.addOrReplaceChild("bottom_r3", CubeListBuilder.create().texOffs(11, 0).addBox(1.0F, -2.0F, 0.0F, 0.0F, 3.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(10, -3).addBox(1.0F, -4.0F, -1.0F, 0.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-4.0F, 0.0F, -2.0F, 0.0F, -1.5708F, 0.0F));

        return LayerDefinition.create(meshdefinition, 16, 16);
    }

}
