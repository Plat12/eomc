package net.plat12.essenceofminecraft.gui.ui;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.enchantment.EnchantmentUtils;
import net.plat12.essenceofminecraft.gui.screen.CustomEnchantingScreen;
import net.plat12.essenceofminecraft.util.ModUtils;
import net.plat12.essenceofminecraft.util.payload.clienttoserver.EnchantmentUpdatePacket;

import java.util.Objects;

public class EnchantmentSlider extends ToggleableSlider {

    public static final Identifier ENABLED_SPRITE = EssenceOfMinecraft.modIdentifier("enchantment_slider");
    public static final Identifier HANDLE_ENABLED_SPRITE = EssenceOfMinecraft.modIdentifier("enchantment_slider_handle");
    public static final Identifier HIGHLIGHTED_SPRITE = EssenceOfMinecraft.modIdentifier("enchantment_slider_highlighted");
    public static final Identifier HANDLE_HIGHLIGHTED_SPRITE = EssenceOfMinecraft.modIdentifier("enchantment_slider_handle_highlighted");
    public static final Identifier DISABLED_SPRITE = EssenceOfMinecraft.modIdentifier("enchantment_slider_disabled");
    public static final Identifier HANDLE_DISABLED_SPRITE = EssenceOfMinecraft.modIdentifier("enchantment_slider_handle_disabled");
    private final Enchantment enchantment;
    private final CustomEnchantingScreen screen;

    public EnchantmentSlider(int x, int y, int width, int height, Enchantment enchantment, double currentValue, double maxLevel, CustomEnchantingScreen screen) {
        super(x, y, width, height, enchantment.description(), Component.empty(), 0,
                Math.min(enchantment.getMaxLevel(), maxLevel), currentValue, true);
        this.enchantment = enchantment;
        this.screen = screen;
    }

    public EnchantmentSlider(int x, int y, int width, int height, ResourceKey<Enchantment> enchantment, double maxLevel, Level level, CustomEnchantingScreen screen) {
        this(x, y, width, height, Objects.requireNonNull(EnchantmentUtils.getEnchantmentFromKey(enchantment, level).orElse(null)),
                0, maxLevel, screen);
    }

    public ResourceKey<Enchantment> getEnchantmentKey(Level level) {
        return EnchantmentUtils.getKeyFromEnchantment(this.enchantment, level).orElse(null);
    }

    public Enchantment getEnchantment() {
        return enchantment;
    }

    @Override
    protected void applyValue() {
        EnchantmentUpdatePacket packet = new EnchantmentUpdatePacket(
                getEnchantmentKey(ModUtils.MC.getLevel()),
                getLevel());
        ClientPacketDistributor.sendToServer(packet);
        screen.getMenu().updateEnchantment(packet);
    }

    public int getLevel() {
        return this.getValueInt();
    }

    @Override
    public String getValueString() {
        int level = this.getLevel();
        return level > 0 ? " " + ModUtils.romanNumeral(level) : "";
    }

    @Override
    protected Identifier getDisabledSprite() {
        return DISABLED_SPRITE;
    }

    @Override
    protected Identifier getHandleDisabledSprite() {
        return HANDLE_DISABLED_SPRITE;
    }

    @Override
    protected Identifier getEnabledSprite() {
        return this.isActive() && this.isFocused() && !this.canChangeValue ? HIGHLIGHTED_SPRITE : ENABLED_SPRITE;
    }

    @Override
    protected Identifier getHandleEnabledSprite() {
        return this.isActive() && (this.isHovered
                || this.canChangeValue) ? HANDLE_HIGHLIGHTED_SPRITE : HANDLE_ENABLED_SPRITE;
    }

    @Override
    public void setValue(double value) {
        if (cannotIncrease() && value > this.getValue()) {
            return;
        }
        super.setValue(value);
    }

    public boolean cannotIncrease() {
        return screen.cannotIncreaseSlider(this);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClicked) {
        if (!this.isActive()) {
            return;
        }

        double newValue = getNewValue(event.x());

        if (cannotIncrease() && newValue > this.getValue()) {
            return;
        }

        super.onClick(event, doubleClicked);
    }

    private double getNewValue(double mouseX) {
        return (mouseX - (double) (this.getX() + 4)) / (double) (this.width - 8) * (this.maxValue - this.minValue)
                + this.minValue;
    }

    @Override
    protected void onDrag(MouseButtonEvent event, double dragX, double dragY) {
        if (!this.isActive()) {
            return;
        }

        double newValue = getNewValue(event.x());

        if (cannotIncrease() && newValue > this.getValue()) {
            return;
        }

        super.onDrag(event, dragX, dragY);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (!this.isActive()) {
            return false;
        }

        if (cannotIncrease() && event.key() == InputConstants.KEY_RIGHT) {
            return false;
        }

        return super.keyPressed(event);
    }

    @Override
    public String toString() {
        return "EnchantmentSlider{" +
                "enchantment=" + enchantment +
                ", screen=" + screen +
                '}';
    }
}