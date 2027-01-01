package net.plat12.essenceofminecraft.gui.ui;

import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.gui.widget.ExtendedSlider;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;

public class ToggleableSlider extends ExtendedSlider {

    public static final Identifier HANDLE_DISABLED_SPRITE = EssenceOfMinecraft.modIdentifier("slider_handle_disabled");
    public static final Identifier DISABLED_SPRITE = EssenceOfMinecraft.modIdentifier("slider_disabled");

    public ToggleableSlider(int x, int y, int width, int height, Component prefix, Component suffix, double minValue, double maxValue, double currentValue, double stepSize, int precision, boolean drawString) {
        super(x, y, width, height, prefix, suffix, minValue, maxValue, currentValue, stepSize, precision, drawString);
    }

    public ToggleableSlider(int x, int y, int width, int height, Component prefix, Component suffix, double minValue, double maxValue, double currentValue, boolean drawString) {
        super(x, y, width, height, prefix, suffix, minValue, maxValue, currentValue, drawString);
    }

    @Override
    protected final Identifier getSprite() {
        return this.isActive() ? getEnabledSprite() : getDisabledSprite();
    }


    @Override
    protected final Identifier getHandleSprite() {
        return this.isActive() ? getHandleEnabledSprite() : getHandleDisabledSprite();
    }


    protected Identifier getEnabledSprite() {
        return super.getSprite();
    }

    protected Identifier getHandleEnabledSprite() {
        return super.getHandleSprite();
    }


    protected Identifier getDisabledSprite() {
        return DISABLED_SPRITE;
    }

    protected Identifier getHandleDisabledSprite() {
        return HANDLE_DISABLED_SPRITE;
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClicked) {
        if (!this.isActive()) {
            return;
        }
        super.onClick(event, doubleClicked);
    }

    @Override
    protected void onDrag(MouseButtonEvent event, double dragX, double dragY) {
        if (!this.isActive()) {
            return;
        }
        super.onDrag(event, dragX, dragY);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (!this.isActive()) {
            return false;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClicked) {
        if (!this.isActive()) {
            return false;
        }
        return super.mouseClicked(event, doubleClicked);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (!this.isActive()) {
            return false;
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (!this.isActive()) {
            return false;
        }
        return super.mouseDragged(event, dragX, dragY);
    }
}