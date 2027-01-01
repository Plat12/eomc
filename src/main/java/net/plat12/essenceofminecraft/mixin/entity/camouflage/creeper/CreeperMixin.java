package net.plat12.essenceofminecraft.mixin.entity.camouflage.creeper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.plat12.essenceofminecraft.util.ModUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

import static net.minecraft.util.Mth.hsvToRgb;
import static net.plat12.essenceofminecraft.util.ClientUtils.collectColorsFromFace;
import static net.plat12.essenceofminecraft.util.ClientUtils.getBlockTextureColor;
import static net.plat12.essenceofminecraft.util.ColorUtils.*;
import static net.plat12.essenceofminecraft.util.ModUtils.*;

@Mixin(Creeper.class)
public abstract class CreeperMixin implements ModUtils.TintableEntity {

    @Unique
    private static final int DEFAULT_TINT_COLOR = 0xBCBCBC;
    @Unique
    private static final int CHECKING_INTERVAL = 20;
    @Unique
    private static final int TRANSITION_DURATION = CHECKING_INTERVAL - CHECKING_INTERVAL / 4;
    @Unique
    private final int GRAY_MAX = 0xBC;
    @Unique
    private final int GRAY_MIN = 0x2A;
    @Unique
    private int eomc$currentTintColor = DEFAULT_TINT_COLOR;
    @Unique
    private int eomc$targetTintColor = eomc$currentTintColor;
    @Unique
    private int eomc$oldTintColor = eomc$currentTintColor;
    @Unique
    private int eomc$tintTickCounter = 0;
    @Unique
    private int eomc$tempTickCounter = 0;
    @Unique
    private int eomc$transitionProgress = 0;
    @Unique
    private int eomc$lastHurtTime = -100;
    @Unique
    private float eomc$biomeTemperature = 0.5f;
    @Unique
    private float eomc$rainbowHue = 0f;

    @Inject(method = "tick", at = @At("TAIL"))
    private void eomc$updateCamouflageColor(CallbackInfo ci) {
        Creeper creeper = (Creeper) (Object) this;
        if (!creeper.level().isClientSide()) return;

        eomc$tintTickCounter++;
        eomc$tempTickCounter++;

        if (isJeb(creeper)) {
            eomc$rainbowHue += 0.005f;
            if (eomc$rainbowHue > 1.0f) {
                eomc$rainbowHue -= 1.0f;
            }


            eomc$currentTintColor = hsvToRgb(eomc$rainbowHue, 0.8f, 0.9f);
        } else {
            int currentHurtTime = creeper.getInvulnerableTime();
            if (isHurt(creeper)) {
                if (currentHurtTime > eomc$lastHurtTime) {
                    eomc$shuffleTintOnHurt(creeper);
                    eomc$lastHurtTime = currentHurtTime;
                }
            } else if (eomc$lastHurtTime > 0) {
                eomc$lastHurtTime = 0;
            }

            if (eomc$tintTickCounter >= CHECKING_INTERVAL) {
                eomc$tintTickCounter = 0;
                if (!isHurt(creeper)) {
                    eomc$oldTintColor = eomc$currentTintColor;
                    eomc$updateTargetTintColor();
                    eomc$transitionProgress = 0;
                }
            }
        }

        if (eomc$tempTickCounter >= CHECKING_INTERVAL * 10) {
            eomc$tempTickCounter = 0;
            eomc$updateTemperature();
        }

        if (eomc$transitionProgress < TRANSITION_DURATION) {
            float progress = (float) eomc$transitionProgress / TRANSITION_DURATION;
            eomc$currentTintColor = interpolateColors(eomc$oldTintColor, eomc$targetTintColor, progress, new Random(eomc$currentTintColor), eomc$biomeTemperature);
            eomc$transitionProgress++;
        }
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void eomc$preventJebSwell(CallbackInfo ci) {
        Creeper creeper = (Creeper) (Object) this;
        if (isJeb(creeper)) {
            if (creeper.getSwellDir() > 0) {
                creeper.setSwellDir(-1);
            }
        }
    }


    @Unique
    private void eomc$shuffleTintOnHurt(Creeper creeper) {
        eomc$oldTintColor = eomc$currentTintColor;
        eomc$targetTintColor = creeper.getRandom().nextInt(16777216);
        eomc$transitionProgress = 0;
    }

    @Unique
    private void eomc$updateTemperature() {
        Creeper creeper = (Creeper) (Object) this;
        Level level = creeper.level();
        BlockPos pos = creeper.blockPosition();
        eomc$biomeTemperature = getTemperatureAt(level, pos);
    }

    @Unique
    private void eomc$updateTargetTintColor() {
        Creeper creeper = (Creeper) (Object) this;
        AABB boundingBox = creeper.getBoundingBox();
        Level level = creeper.level();
        List<List<Integer>> sideFaceColors = new ArrayList<>();
        List<Integer> verticalBlockColors = new ArrayList<>();
        double verticalCheckHeight = 0.1;
        double horizontalCheckWidth = 0.5;

        for (int i = 0; i < 4; i++) {
            sideFaceColors.add(new ArrayList<>());
        }

        collectColorsFromFace(
                level, boundingBox.minX, boundingBox.maxX, boundingBox.minY, boundingBox.maxY,
                boundingBox.minZ - horizontalCheckWidth, boundingBox.minZ - horizontalCheckWidth,
                sideFaceColors.get(0), Direction.SOUTH, GRAY_MIN, GRAY_MAX
        );

        collectColorsFromFace(
                level, boundingBox.minX, boundingBox.maxX, boundingBox.minY, boundingBox.maxY,
                boundingBox.maxZ + horizontalCheckWidth, boundingBox.maxZ + horizontalCheckWidth,
                sideFaceColors.get(1), Direction.NORTH, GRAY_MIN, GRAY_MAX
        );

        collectColorsFromFace(
                level, boundingBox.minX - horizontalCheckWidth, boundingBox.minX - horizontalCheckWidth,
                boundingBox.minY, boundingBox.maxY, boundingBox.minZ, boundingBox.maxZ,
                sideFaceColors.get(2), Direction.EAST, GRAY_MIN, GRAY_MAX
        );

        collectColorsFromFace(
                level, boundingBox.maxX + horizontalCheckWidth, boundingBox.maxX + horizontalCheckWidth,
                boundingBox.minY, boundingBox.maxY, boundingBox.minZ, boundingBox.maxZ,
                sideFaceColors.get(3), Direction.WEST, GRAY_MIN, GRAY_MAX
        );

        collectColorsFromFace(
                level, boundingBox.minX, boundingBox.maxX, boundingBox.minY - verticalCheckHeight,
                boundingBox.minY - verticalCheckHeight, boundingBox.minZ, boundingBox.maxZ,
                verticalBlockColors, Direction.UP, GRAY_MIN, GRAY_MAX
        );

        collectColorsFromFace(
                level, boundingBox.minX, boundingBox.maxX, boundingBox.maxY + verticalCheckHeight,
                boundingBox.maxY + verticalCheckHeight, boundingBox.minZ, boundingBox.maxZ,
                verticalBlockColors, Direction.DOWN, GRAY_MIN, GRAY_MAX
        );

        BlockPos creeperPos = creeper.blockPosition();
        BlockState bottomState = level.getBlockState(creeperPos);
        BlockState topState = level.getBlockState(creeperPos.above());

        if (!bottomState.isAir()) {
            verticalBlockColors.add(getBlockTextureColor(bottomState, level, creeperPos, Direction.UP));
        }

        if (!topState.isAir()) {
            verticalBlockColors.add(getBlockTextureColor(topState, level, creeperPos.above(), Direction.UP));
        }

        boolean useSideColors = sideFaceColors.stream().anyMatch(colors -> colors.size() >= 2);
        boolean isDinnerbone = isDinnerbone(creeper);

        int calculatedColor;
        if (useSideColors) {
            List<Integer> allSideColors = sideFaceColors.stream()
                    .flatMap(List::stream)
                    .collect(Collectors.toList());

            if (!allSideColors.isEmpty()) {
                calculatedColor = averageColors(allSideColors);
            } else if (!verticalBlockColors.isEmpty()) {
                calculatedColor = averageColors(verticalBlockColors);
            } else {
                return;
            }
        } else if (!verticalBlockColors.isEmpty()) {
            calculatedColor = averageColors(verticalBlockColors);
        } else {
            return;
        }

        if (isDinnerbone) {
            calculatedColor = getNegativeColor(calculatedColor);
        }

        this.eomc$targetTintColor = calculatedColor;
    }


    @ModifyArg(method = "explodeCreeper", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerLevel;explode(Lnet/minecraft/world/entity/Entity;"
                    + "DDDFLnet/minecraft/world/level/Level$ExplosionInteraction;)V"))
    private float eomc$scaleExplosionPower(float original) {
        float modifier = eomc$getExplosionPowerModifier();
        return original * modifier;
    }


    @Unique
    private float eomc$getExplosionPowerModifier() {
        Creeper creeper = (Creeper) (Object) this;
        double size = creeper.getAttribute(Attributes.SCALE).getValue();
        return (float) size;
    }


    @Unique
    @Override
    public int eomc$getTintColor() {
        return this.eomc$currentTintColor;
    }
}
