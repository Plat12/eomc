package net.plat12.essenceofminecraft.entity.client.abductor;

import com.mojang.datafixers.util.Pair;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.entity.entities.abductor.AbductorEntity;
import net.plat12.essenceofminecraft.util.ModUtils;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;
import static net.plat12.essenceofminecraft.entity.entities.abductor.AbductorEntity.State.ANGERED;

public class AbductorModel extends EntityModel<AbductorRenderState> implements HeadedModel {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(modIdentifier("abductor"), "main");
    private final ModelPart all;
    private final ModelPart head;

    private final KeyframeAnimation idleAnimation;
    private final KeyframeAnimation attackingIdleAnimation;
    private final KeyframeAnimation pullChargeAnimation;
    private final KeyframeAnimation pushChargeAnimation;
    private final KeyframeAnimation pullPushAnimation;
    private final KeyframeAnimation idleToAttackBlend;
    private final KeyframeAnimation attackToPushBlend;
    private final KeyframeAnimation attackToPullBlend;

    public AbductorModel(ModelPart root) {
        super(root);
        this.all = root.getChild("all");
        this.head = this.all.getChild("head");
        idleAnimation = AbductorAnimation.IDLE.bake(root);
        attackingIdleAnimation = AbductorAnimation.ATTACKING_IDLE.bake(root);
        pullChargeAnimation = AbductorAnimation.PULL_CHARGE.bake(root);
        pushChargeAnimation = AbductorAnimation.PUSH_CHARGE.bake(root);
        pullPushAnimation = AbductorAnimation.PULL_PUSH.bake(root);
        idleToAttackBlend = AbductorAnimation.IDLE_TO_ATTACK_BLEND.bake(root);
        attackToPushBlend = AbductorAnimation.ATTACK_TO_PUSH_BLEND.bake(root);
        attackToPullBlend = AbductorAnimation.ATTACK_TO_PULL_BLEND.bake(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition all = partdefinition.addOrReplaceChild("all", CubeListBuilder.create(), PartPose.offset(0.0F, 1.0F, 0.0F));

        all.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-7.0F, -3.0F, -7.0F, 14.0F, 3.0F, 14.0F, CubeDeformation.NONE), PartPose.offset(0.0F, -10.0F, 0.0F));

        PartDefinition body = all.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 25).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 20.0F, 4.0F, CubeDeformation.NONE), PartPose.offset(0.0F, -10.0F, 1.0F));

        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(20, 25).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 13.0F, 4.0F, CubeDeformation.NONE), PartPose.offset(0.0F, 20.0F, -1.0F));

        PartDefinition rightArm = body.addOrReplaceChild("rightArm", CubeListBuilder.create().texOffs(0, 17).mirror().addBox(-24.0F, -1.0F, -1.0F, 24.0F, 2.0F, 2.0F, CubeDeformation.NONE).mirror(false), PartPose.offset(-3.0F, 3.0F, -1.0F));

        PartDefinition rightLowerArm = rightArm.addOrReplaceChild("rightLowerArm", CubeListBuilder.create().texOffs(0, 21).addBox(-24.0F, -1.0F, -1.0F, 24.0F, 2.0F, 2.0F, CubeDeformation.NONE), PartPose.offset(-24.0F, 0.0F, 0.0F));

        rightLowerArm.addOrReplaceChild("rightBigFinger", CubeListBuilder.create().texOffs(32, 26).addBox(-10.0F, -1.0F, -0.5F, 10.0F, 2.0F, 1.0F, CubeDeformation.NONE), PartPose.offset(-24.0F, 0.0F, -1.0F));

        rightLowerArm.addOrReplaceChild("rightLittleFinger", CubeListBuilder.create().texOffs(36, 29).addBox(-6.0F, -1.0F, -0.5F, 6.0F, 2.0F, 1.0F, CubeDeformation.NONE), PartPose.offset(-24.0F, 0.0F, 1.0F));

        PartDefinition leftArm = body.addOrReplaceChild("leftArm", CubeListBuilder.create().texOffs(0, 17).addBox(0.0F, -1.0F, -1.0F, 24.0F, 2.0F, 2.0F, CubeDeformation.NONE), PartPose.offset(3.0F, 3.0F, -1.0F));

        PartDefinition leftLowerArm = leftArm.addOrReplaceChild("leftLowerArm", CubeListBuilder.create().texOffs(0, 21).mirror().addBox(0.0F, -1.0F, -1.0F, 24.0F, 2.0F, 2.0F, CubeDeformation.NONE).mirror(false), PartPose.offset(24.0F, 0.0F, 0.0F));

        leftLowerArm.addOrReplaceChild("leftBigFinger", CubeListBuilder.create().texOffs(32, 26).mirror().addBox(0.0F, -1.0F, -0.5F, 10.0F, 2.0F, 1.0F, CubeDeformation.NONE).mirror(false), PartPose.offset(24.0F, 0.0F, -1.0F));

        leftLowerArm.addOrReplaceChild("leftLittleFinger", CubeListBuilder.create().texOffs(36, 29).mirror().addBox(0.0F, -1.0F, -0.5F, 6.0F, 2.0F, 1.0F, CubeDeformation.NONE).mirror(false), PartPose.offset(24.0F, 0.0F, 1.0F));

        body.addOrReplaceChild("rightUpperSpike", CubeListBuilder.create().texOffs(36, 32).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 6.0F, CubeDeformation.NONE), PartPose.offset(-2.0F, 4.0F, 1.0F));

        body.addOrReplaceChild("leftUpperSpike", CubeListBuilder.create().texOffs(36, 32).mirror().addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 6.0F, CubeDeformation.NONE).mirror(false), PartPose.offset(2.0F, 4.0F, 1.0F));

        body.addOrReplaceChild("rightLowerSpike", CubeListBuilder.create().texOffs(20, 42).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 4.0F, CubeDeformation.NONE), PartPose.offset(-2.0F, 8.0F, 1.0F));

        body.addOrReplaceChild("leftLowerSpike", CubeListBuilder.create().texOffs(20, 42).mirror().addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 4.0F, CubeDeformation.NONE).mirror(false), PartPose.offset(2.0F, 8.0F, 1.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    private KeyframeAnimation getAnimation(AbductorEntity.State state) {
        return switch (state) {
            case IDLE -> idleAnimation;
            case ANGERED -> attackingIdleAnimation;
            case CHARGING_PULL -> pullChargeAnimation;
            case CHARGING_PUSH -> pushChargeAnimation;
            case PULLING, PUSHING -> pullPushAnimation;
        };
    }


    private Pair<KeyframeAnimation, Boolean> getBlend(AbductorEntity.State from, AbductorEntity.State to) {
        return switch (from) {
            case IDLE -> to == ANGERED ? Pair.of(idleToAttackBlend, false) : null;
            case ANGERED -> switch (to) {
                case IDLE -> Pair.of(idleToAttackBlend, true);
                case CHARGING_PUSH -> Pair.of(attackToPushBlend, false);
                case CHARGING_PULL -> Pair.of(attackToPullBlend, false);
                default -> null;
            };
            case CHARGING_PUSH, PULLING -> to == ANGERED ? Pair.of(attackToPushBlend, true) : null;
            case CHARGING_PULL, PUSHING -> to == ANGERED ? Pair.of(attackToPullBlend, true) : null;
        };
    }


    @Override
    public void setupAnim(AbductorRenderState renderState) {
        super.setupAnim(renderState);
        AbductorEntity.State abductorState = renderState.state;
        if (abductorState.isAngered()) {
            applyWholeBodyRotation(renderState.lookAngle);
        } else {
            applyHeadRotation(renderState.yRot, renderState.xRot);
        }
        applyAnimation(renderState, abductorState);
    }

    private void applyWholeBodyRotation(Vec3 lookAngle) {
        all.yRot = (float) Math.atan2(-lookAngle.x, -lookAngle.z);
        all.xRot = (float) Math.atan2(-lookAngle.y, Math.sqrt(lookAngle.x * lookAngle.x + lookAngle.z * lookAngle.z));
    }

    private void applyAnimation(AbductorRenderState renderState, AbductorEntity.State abductorState) {
        AbductorEntity.State fromState = renderState.transitionFromState;

        if (fromState != null) {
            Pair<KeyframeAnimation, Boolean> blend = getBlend(fromState, abductorState);
            if (blend != null) {
                long elapsed = renderState.ageInMs() - renderState.transitionStartMs;
                elapsed = Math.clamp(elapsed, 0L, AbductorAnimation.BLEND_LENGTH_MILLISECONDS);
                long time = blend.getSecond()
                        ? AbductorAnimation.BLEND_LENGTH_MILLISECONDS - elapsed
                        : elapsed;
                blend.getFirst().apply(time, 1.0f);
                return;
            }

        }

        KeyframeAnimation animation = getAnimation(abductorState);

        if (!abductorState.isAttacking()) {
            animation.apply(renderState.ageInMs(), 1.0f);
        } else {
            long elapsed = renderState.msSinceAttackStart();
            long length = ModUtils.secondsToMs(animation.definition.lengthInSeconds());
            long time = abductorState == AbductorEntity.State.PUSHING ? Math.max(0L, length - elapsed) : elapsed;
            animation.apply(time, 1.0f);
        }
    }

    private void applyHeadRotation(float headYaw, float headPitch) {
        headYaw = Math.clamp(headYaw, -30f, 30f);
        headPitch = Math.clamp(headPitch, -25f, 45);

        head.yRot = headYaw * ((float) Math.PI / 180f);
        head.xRot = headPitch * ((float) Math.PI / 180f);
    }

    @Override
    public ModelPart getHead() {
        return head;
    }
}
