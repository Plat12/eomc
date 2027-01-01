package net.plat12.essenceofminecraft.mixin.entity.camouflage.shulker;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.plat12.essenceofminecraft.util.ModUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

import static net.minecraft.util.Mth.hsvToRgb;
import static net.plat12.essenceofminecraft.util.ClientUtils.getBlockTextureColor;
import static net.plat12.essenceofminecraft.util.ColorUtils.getNegativeColor;
import static net.plat12.essenceofminecraft.util.ColorUtils.interpolateColors;
import static net.plat12.essenceofminecraft.util.ModUtils.*;

@Mixin(Shulker.class)
public abstract class ShulkerMixin implements ModUtils.TintableEntity {

    @Unique
    private static final int DEFAULT_TINT_COLOR = 0xD89CC4;
    @Unique
    private static final int CHECKING_INTERVAL = 20;
    @Unique
    private static final int TRANSITION_DURATION = CHECKING_INTERVAL - CHECKING_INTERVAL / 4;
    @Unique
    private int eomc$currentTintColor = DEFAULT_TINT_COLOR;
    @Unique
    private int eomc$targetTintColor = DEFAULT_TINT_COLOR;
    @Unique
    private int eomc$oldTintColor = DEFAULT_TINT_COLOR;
    @Unique
    private int eomc$tintTickCounter = 0;
    @Unique
    private int eomc$transitionProgress = 0;
    @Unique
    private int eomc$lastHurtTime = -100;
    @Unique
    private float eomc$rainbowHue = 0f;

    @Inject(method = "tick", at = @At("TAIL"))
    private void eomc$updateCamouflageColor(CallbackInfo ci) {
        Shulker shulker = (Shulker) (Object) this;
        if (!shulker.level().isClientSide()) return;

        eomc$tintTickCounter++;


        if (isJeb(shulker)) {
            eomc$rainbowHue += 0.005f;
            if (eomc$rainbowHue > 1.0f) {
                eomc$rainbowHue -= 1.0f;
            }

            eomc$currentTintColor = hsvToRgb(eomc$rainbowHue, 0.8f, 0.9f);
        } else {
            int currentHurtTime = shulker.getInvulnerableTime();
            if (isHurt(shulker)) {
                if (currentHurtTime > eomc$lastHurtTime) {
                    eomc$shuffleTintOnHurt(shulker);
                    eomc$lastHurtTime = currentHurtTime;
                }
            } else if (eomc$lastHurtTime > 0) {
                eomc$lastHurtTime = 0;
            }


            if (eomc$tintTickCounter >= CHECKING_INTERVAL) {
                eomc$tintTickCounter = 0;
                if (!isHurt(shulker)) {
                    eomc$oldTintColor = eomc$currentTintColor;
                    eomc$updateTargetTintColor();
                    eomc$transitionProgress = 0;
                }
            }
        }


        if (eomc$transitionProgress < TRANSITION_DURATION) {
            float progress = (float) eomc$transitionProgress / TRANSITION_DURATION;
            eomc$currentTintColor = interpolateColors(eomc$oldTintColor, eomc$targetTintColor, progress, new Random(eomc$currentTintColor), 0.5f);
            eomc$transitionProgress++;
        }
    }

    @Unique
    private void eomc$shuffleTintOnHurt(Shulker shulker) {
        eomc$oldTintColor = eomc$currentTintColor;
        eomc$targetTintColor = shulker.getRandom().nextInt(16777216);
        eomc$transitionProgress = 0;
    }


    @Unique
    private void eomc$updateTargetTintColor() {
        Shulker shulker = (Shulker) (Object) this;
        Level level = shulker.level();
        BlockPos shulkerPos = shulker.blockPosition();
        Direction direction = shulker.getAttachFace();
        BlockPos pos = shulkerPos.relative(direction);
        BlockState state = level.getBlockState(pos);

        int calculatedColor = getBlockTextureColor(state, level, pos, direction.getOpposite());

        if (isDinnerbone(shulker)) {
            calculatedColor = getNegativeColor(calculatedColor);
        }

        this.eomc$targetTintColor = calculatedColor;

    }

    @Unique
    @Override
    public int eomc$getTintColor() {
        return this.eomc$currentTintColor;
    }
}
