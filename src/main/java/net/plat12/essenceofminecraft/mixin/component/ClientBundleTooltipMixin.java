package net.plat12.essenceofminecraft.mixin.component;

import com.mojang.serialization.DataResult;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientBundleTooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.component.BundleContents;
import net.plat12.essenceofminecraft.util.ModUtils;
import org.apache.commons.lang3.math.Fraction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ClientBundleTooltip.class)
public class ClientBundleTooltipMixin {

    @Shadow
    private BundleContents contents;

    @Unique
    private int eomc$getMaxCapacity() {
        return ((ModUtils.BundleContentsAccessor) (Object) contents).eomc$getMaxCapacity();
    }

    @Unique
    private Fraction eomc$getMaxFraction() {
        return Fraction.getFraction(eomc$getMaxCapacity(), 64);
    }

    @Redirect(
            method = "extractBundleWithItemsTooltip",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screens/inventory/tooltip/ClientBundleTooltip;extractProgressbar(IILnet/minecraft/client/gui/Font;Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lorg/apache/commons/lang3/math/Fraction;)V"
            )
    )
    private void eomc$useScaledProgressbar(int x, int y, Font font, GuiGraphicsExtractor graphics, Fraction weight) {
        DataResult<Fraction> weightResult = this.contents.weight();
        if (weightResult.isError()) return;

        Fraction maxFraction = eomc$getMaxFraction();
        Fraction ratio = weightResult.getOrThrow().divideBy(maxFraction);

        eomc$extractScaledProgressbar(x, y, font, graphics, ratio, weightResult.getOrThrow(), maxFraction);
    }


    @Unique
    private void eomc$extractScaledProgressbar(int x, int y, Font font, GuiGraphicsExtractor graphics, Fraction ratio, Fraction rawWeight, Fraction maxFraction) {
        int fill = Math.clamp(Mth.mulAndTruncate(ratio, 94), 0, 94);
        Identifier texture = ratio.compareTo(Fraction.ONE) >= 0
                ? Identifier.withDefaultNamespace("container/bundle/bundle_progressbar_full")
                : Identifier.withDefaultNamespace("container/bundle/bundle_progressbar_fill");

        graphics.blitSprite(GuiPipeline.TEXTURED, texture, x + 1, y, fill, 13);
        graphics.blitSprite(GuiPipeline.TEXTURED,
                Identifier.withDefaultNamespace("container/bundle/bundle_progressbar_border"), x, y, 96, 13);

        Component text = eomc$getScaledFillText(rawWeight, maxFraction);
        if (text != null) {
            graphics.centeredText(font, text, x + 48, y + 3, -1);
        }
    }

    @Unique
    private Component eomc$getScaledFillText(Fraction rawWeight, Fraction maxFraction) {
        if (rawWeight.compareTo(Fraction.ZERO) == 0) {
            return Component.translatable("item.minecraft.bundle.empty");
        }
        if (rawWeight.compareTo(maxFraction) >= 0) {
            return Component.translatable("item.minecraft.bundle.full");
        }
        int slotsUsed = rawWeight.multiplyBy(Fraction.getFraction(64, 1)).intValue();
        return Component.translatable("item.minecraft.bundle.fullness", slotsUsed, eomc$getMaxCapacity());
    }
}