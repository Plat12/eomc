package net.plat12.essenceofminecraft.mixin.client.gui;

import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.plat12.essenceofminecraft.util.payload.ClientStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {

    private static final Identifier PANORAMA_ICON = modIdentifier("panorama_button");

    protected TitleScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void eomc$addPanoramaButton(CallbackInfo ci) {

        SpriteIconButton customButton = SpriteIconButton.builder(
                        Component.empty(),
                        _ -> ClientStorage.toggleCustomPanorama(),
                        true)
                .width(20)
                .sprite(PANORAMA_ICON, 15, 15)
                .build();

        int x = this.width / 2 + 104;
        int y = this.height / 4 + 72;

        customButton.setPosition(x, y);
        this.addRenderableWidget(customButton);
    }

}