package net.plat12.essenceofminecraft.gui.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

import static net.plat12.essenceofminecraft.gui.ModMenus.guiIdentifier;

public class SimpleScreen<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> implements MenuAccess<T> {

    private final Identifier background;

    public SimpleScreen(T menu, Inventory playerInventory, Component title, String backgroundTexture) {
        super(menu, playerInventory, title);
        background = guiIdentifier(backgroundTexture);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        graphics.blit(GuiPipeline.TEXTURED, background,
                this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        renderInFrontOfBackgroundBehindTooltip(graphics);
    }


    protected void renderInFrontOfBackgroundBehindTooltip(GuiGraphicsExtractor graphics) {
    }

    @Override
    public boolean isInGameUi() {
        return true;
    }
}
