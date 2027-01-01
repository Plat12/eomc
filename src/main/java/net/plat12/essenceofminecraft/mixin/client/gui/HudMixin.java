package net.plat12.essenceofminecraft.mixin.client.gui;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.Hud;
import net.minecraft.resources.Identifier;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import static net.plat12.essenceofminecraft.util.ClientUtils.doMoveBars;

@Mixin(Hud.class)
public class HudMixin {


    @ModifyVariable(method = "extractArmor", at = @At("HEAD"), argsOnly = true, name = "healthRowHeight")
    private static int eomc$keepArmorOnOneRow(int healthRowHeight) {
        return ModConfig.Hunger.ENABLE_HUNGER_REWORK.getAsBoolean() ? 0 : healthRowHeight;
    }

    @ModifyVariable(method = "extractArmor", at = @At("STORE"), name = "xo")
    private static int eomc$mirrorArmor(int xo, @Local(argsOnly = true, name = "xLeft") int xLeft, @Local(name = "i") int i) {
        return ModConfig.Hunger.ENABLE_HUNGER_REWORK.getAsBoolean() ? (9 - i) * 8 + xLeft : xo;

    }

    @WrapOperation(method = "extractArmor", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private static void eomc$moveArmor(GuiGraphicsExtractor instance, GuiPipeline pipeline, Identifier location, int x, int y, int width, int height, Operation<Void> original) {
        if (!ModConfig.Hunger.ENABLE_HUNGER_REWORK.getAsBoolean()) {
            original.call(instance, pipeline, location, x, y, width, height);
            return;
        }
        int extraY = doMoveBars() ? 6 : 0;
        original.call(instance, pipeline, location, 101 + x, instance.guiHeight() - 39 + extraY, width, height);
    }

    @WrapOperation(method = "extractHearts", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Hud;extractHeart(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Hud$HeartType;IIZZZ)V"))
    private static void eomc$moveHealth(Hud instance, GuiGraphicsExtractor graphics, Hud.HeartType type, int xo, int yo, boolean isHardcore, boolean blinks, boolean half, Operation<Void> original) {
        int extraY = doMoveBars() ? 6 : 0;
        original.call(instance, graphics, type, xo, yo + extraY, isHardcore, blinks, half);
    }


}
