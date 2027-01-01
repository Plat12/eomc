package net.plat12.essenceofminecraft.mixin.client.gui;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.contextualbar.ExperienceBar;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.plat12.essenceofminecraft.data.attachment.attachments.FoodRegenHandler;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.util.ClientUtils;
import net.plat12.essenceofminecraft.util.ModUtils;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;
import static net.plat12.essenceofminecraft.util.ModUtils.intRound;

@Mixin(ExperienceBar.class)
public class ExperienceBarMixin {


    @Unique
    private static final Identifier HUNGER_BACKGROUND = modIdentifier("hud/experience_bar_background_hunger");

    @Unique
    private static final Identifier SATURATION_BACKGROUND = modIdentifier("hud/experience_bar_background_saturation");

    @Unique
    private static final Identifier HUNGER_PROGRESS = modIdentifier("hud/experience_bar_progress_hunger");

    @Unique
    private static final Identifier SATURATION_PROGRESS = modIdentifier("hud/experience_bar_progress_saturation");

    @Unique
    private static final Identifier EXHAUSTION_BAR = modIdentifier("hud/exhaustion_bar");

    @Unique
    private static Identifier eomc$getEffectSprite(boolean background) {
        if (!ModConfig.Hunger.ENABLE_HUNGER_REWORK.getAsBoolean()) return null;
        Player player = ModUtils.MC.getPlayer();
        boolean sat = player.hasEffect(MobEffects.SATURATION);
        boolean hun = FoodRegenHandler.speedFactor(ModConfig.Hunger.EXHAUSTION_EFFECT.get(),
                ModConfig.Hunger.EXHAUSTION_MULTIPLIER.getAsDouble()) < 1.0D && player.hasEffect(MobEffects.HUNGER);
        if (sat == hun) return null;
        if (background) {
            return sat ? SATURATION_BACKGROUND : HUNGER_BACKGROUND;
        }
        return sat ? SATURATION_PROGRESS : HUNGER_PROGRESS;
    }

    @Inject(method = "extractBackground", at = @At("HEAD"), cancellable = true)
    private void eomc$hideWhenBarsMove(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        boolean hasNothingToShow = !ModConfig.Hunger.ENABLE_HUNGER_REWORK.getAsBoolean()
                && ModConfig.World.REMOVE_EXPERIENCE.getAsBoolean();
        if (hasNothingToShow || ClientUtils.doMoveBars()) {
            ci.cancel();
        }

    }


    @Inject(method = "extractBackground", at = @At("TAIL"))
    private void eomc$renderExhaustionBar(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (!ModConfig.Hunger.ENABLE_HUNGER_REWORK.getAsBoolean()) return;
        double progress = ((ModUtils.FoodRegenHandlerHolder) ModUtils.MC.getPlayer().getFoodData()).eomc$getExhaustionProgress();
        if (progress <= 0) return;
        Window window = ModUtils.MC.get().getWindow();

        int left = (window.getGuiScaledWidth() - 182) / 2;
        int top = window.getGuiScaledHeight() - 29;

        graphics.blitSprite(GuiPipeline.TEXTURED, EXHAUSTION_BAR,
                182, 5, 0, 0, left, top, Mth.ceil(progress * 182), 5);



    }

    @ModifyVariable(
            method = "extractBackground",
            at = @At(
                    value = "STORE",
                    ordinal = 0
            ),
            name = "progress")
    private int eomc$useFoodProgress(int original) {
        if (!ModConfig.Hunger.ENABLE_HUNGER_REWORK.getAsBoolean()) return original;
        return intRound(
                ((ModUtils.FoodRegenHandlerHolder) ModUtils.MC.getPlayer().getFoodData()).eomc$getProgress()
                        * 182.0f);
    }

    @WrapOperation(
            method = "extractBackground",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/gui/contextualbar/ExperienceBar;EXPERIENCE_BAR_BACKGROUND_SPRITE:Lnet/minecraft/resources/Identifier;",
                    opcode = Opcodes.GETSTATIC)
    )
    private Identifier eomc$replaceBackgroundSprite(Operation<Identifier> original) {
        Identifier sprite = eomc$getEffectSprite(true);
        return sprite == null ? original.call() : sprite;
    }

    @WrapOperation(
            method = "extractBackground",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/gui/contextualbar/ExperienceBar;EXPERIENCE_BAR_PROGRESS_SPRITE:Lnet/minecraft/resources/Identifier;",
                    opcode = Opcodes.GETSTATIC)
    )
    private Identifier eomc$replaceProgressSprite(Operation<Identifier> original) {
        Identifier sprite = eomc$getEffectSprite(false);
        return sprite == null ? original.call() : sprite;
    }


}