package net.plat12.essenceofminecraft.gui.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.enchantment.EnchantmentUtils;
import net.plat12.essenceofminecraft.gui.ModMenus;
import net.plat12.essenceofminecraft.gui.menu.CustomEnchantingMenu;
import net.plat12.essenceofminecraft.gui.ui.EnchantmentSlider;
import net.plat12.essenceofminecraft.util.ModUtils;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;
import static net.plat12.essenceofminecraft.gui.ModMenus.guiIdentifier;
import static net.plat12.essenceofminecraft.gui.ModMenus.isWithinWidget;
import static net.plat12.essenceofminecraft.gui.menu.CustomEnchantingMenu.*;
import static net.plat12.essenceofminecraft.util.ModUtils.pluralTranslatable;

public class CustomEnchantingScreen extends AbstractContainerScreen<CustomEnchantingMenu> {


    public static final Identifier BACKGROUND_TEXTURE = guiIdentifier("enchanting_table_gui");
    public static final Identifier GAUGE_TEXTURE = guiIdentifier("mystic_essence_gauge");
    public static final int WIDGET_HEIGHT = 21;
    public static final int WIDGET_WIDTH = 77;
    public static final int WIDGET_LEFT_X = 11;
    public static final int WIDGET_TOP_Y = 20;
    public static final int WIDGET_RIGHT_X = WIDGET_LEFT_X + WIDGET_WIDTH;
    public static final int WIDGET_BOTTOM_Y = WIDGET_TOP_Y + WIDGET_HEIGHT;
    public static final int[][] WIDGET_POSITIONS = {
            {WIDGET_LEFT_X, WIDGET_TOP_Y},
            {WIDGET_RIGHT_X, WIDGET_TOP_Y},
            {WIDGET_LEFT_X, WIDGET_BOTTOM_Y},
            {WIDGET_RIGHT_X, WIDGET_BOTTOM_Y}
    };
    public static final int CONFIRM_BUTTON_SIDE = 20;
    public static final int[] CONFIRM_BUTTON_POS = {28, 128};
    public static final int SCROLL_BUTTONS_SIDE = 14;
    public static final int[] SCROLL_UP_BUTTON_POS = {143, 71};
    public static final int[] SCROLL_DOWN_BUTTON_POS = {158, 71};
    public static final int BOOK_BUTTON_WIDTH = 55;
    public static final int BOOK_BUTTON_HEIGHT = 40;
    public static final int[] BOOK_BUTTON_POS = {59, 100};
    public static final WidgetSprites RANDOM_ENCHANT_BUTTON_SPRITES = new WidgetSprites(
            modIdentifier("random_enchantment_button"),
            modIdentifier("random_enchantment_button_disabled"),
            modIdentifier("random_enchantment_button_focused"));
    public static final WidgetSprites SCROLL_UP_BUTTON_SPRITES = new WidgetSprites(
            modIdentifier("enchant_scroll_up_button_enabled"),
            modIdentifier("enchant_scroll_up_button_disabled"),
            modIdentifier("enchant_scroll_up_button_enabled_focused"));
    public static final WidgetSprites SCROLL_DOWN_BUTTON_SPRITES = new WidgetSprites(
            modIdentifier("enchant_scroll_down_button_enabled"),
            modIdentifier("enchant_scroll_down_button_disabled"),
            modIdentifier("enchant_scroll_down_button_enabled_focused"));
    public static final WidgetSprites CONFIRM_BUTTON_SPRITES = new WidgetSprites(
            modIdentifier("enchant_confirm_button_enabled"),
            modIdentifier("enchant_confirm_button_disabled"),
            modIdentifier("enchant_confirm_button_enabled_focused"));
    public static final Identifier EFFICIENCY_INFO_BOX = guiIdentifier("efficiency_info_box");
    public static final Identifier ENCHANT_LIMIT_INFO_BOX = guiIdentifier("enchant_limit_info_box");

    static final int[] TITLE_OFFSETS = {-4, -2};
    static final int[] INVENTORY_TITLE_OFFSETS = {55, 2};
    static final int ADDITIONAL_HEIGHT = 69;
    private static final int GAUGE_TEXTURE_SIDE = 36;
    private static final int[] GAUGE_TOP_LEFT_POS = {127, 89};
    private static final int INFO_BOXES_SIDE = 20;
    private static final int[] LIBRARY_INFO_BOX_ORIGIN = {4, 71};
    private static final int[] ENCHANT_LIMIT_INFO_BOX_ORIGIN = {6, 108};
    private static final int[] ENCHANT_LIMIT_TEXT_OFFSET = {11, 6};


    private static final int[] EFFICIENCY_INFO_BOX_ORIGIN = {LIBRARY_INFO_BOX_ORIGIN[0] + INFO_BOXES_SIDE,
            LIBRARY_INFO_BOX_ORIGIN[1]};


    private final ClientLevel level;

    private List<EnchantmentSlider> enchantSliders;
    private ImageButton randomEnchantsButton;
    private ImageButton scrollUpButton;
    private ImageButton scrollDownButton;
    private ImageButton confirmButton;
    private int anchorIndex;
    private ItemStack lastStackInEnchantableSlot;

    private EnchantmentSlider currentlyDraggedSlider = null;

    public CustomEnchantingScreen(CustomEnchantingMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 176, 166 + ADDITIONAL_HEIGHT);
        this.level = Minecraft.getInstance().level;
        this.topPos -= ADDITIONAL_HEIGHT;
        this.titleLabelX += TITLE_OFFSETS[0];
        this.titleLabelY += TITLE_OFFSETS[1];
        this.inventoryLabelX += INVENTORY_TITLE_OFFSETS[0];
        this.inventoryLabelY += INVENTORY_TITLE_OFFSETS[1];
        this.enchantSliders = new ArrayList<>();
        this.lastStackInEnchantableSlot = ItemStack.EMPTY;

    }

    private void buildButtons() {
        this.randomEnchantsButton = new ImageButton(-1, -1, WIDGET_WIDTH, WIDGET_HEIGHT, RANDOM_ENCHANT_BUTTON_SPRITES,
                this::pressRandomEnchantButton);


        this.scrollDownButton = new ImageButton(-1, -1,
                SCROLL_BUTTONS_SIDE, SCROLL_BUTTONS_SIDE, SCROLL_DOWN_BUTTON_SPRITES,
                b -> this.pressScrollButton(b, false));
        this.scrollUpButton = new ImageButton(-1, -1,
                SCROLL_BUTTONS_SIDE, SCROLL_BUTTONS_SIDE, SCROLL_UP_BUTTON_SPRITES,
                b -> this.pressScrollButton(b, true));
        this.confirmButton = new ImageButton(-1, -1,
                CONFIRM_BUTTON_SIDE, CONFIRM_BUTTON_SIDE, CONFIRM_BUTTON_SPRITES,
                this::pressConfirmButton);

    }




    private void pressBookButton() {
        Minecraft.getInstance().gui.setScreen(new DiscoveredEnchantmentsScreen(this));
    }

    private void pressScrollButton(Button button, boolean up) {
        if (!button.active || !button.isVisible()) {
            return;
        }
        if (up) {
            this.scrollUp();
        } else {
            this.scrollDown();
        }
    }

    private void pressRandomEnchantButton(Button button) {
        if (!button.active || !button.isVisible()) {
            return;
        }
        this.pressButton(RANDOM_ENCHANT_ID);
    }

    private void pressConfirmButton(Button button) {
        if (!button.active || !button.isVisible()) {
            return;
        }
        int id = this.menu.hasDiscoverableStack() ? DISCOVER_ID : this.menu.hasEnchantableStack() ? ENCHANT_ID : -1;
        if (id != -1) {
            this.pressButton(id);
        }
    }

    public void refreshSliders() {
        this.anchorIndex = 0;
        this.enchantSliders.forEach(this::removeWidget);
        this.currentlyDraggedSlider = null;
        List<ResourceKey<Enchantment>> enchantments = this.menu.getEnchantmentsToDisplay();
        if (enchantments.isEmpty()) {
            this.enchantSliders = List.of();
            return;
        }
        this.enchantSliders = enchantments.stream().map(e ->
                new EnchantmentSlider(-1, -1, WIDGET_WIDTH, WIDGET_HEIGHT, e,
                        this.menu.getMaxLevelFor(e), level, this)).toList();
        this.enchantSliders.forEach(this::addRenderableWidget);
    }

    private int getWidgetCount() {
        return enchantSliders.size() + 1;
    }

    private int getMaxAnchorIndex() {
        int overflow = Math.max(0, getWidgetCount() - 4);
        return ((overflow + 1) / 2) * 2;
    }

    public boolean cannotIncreaseSlider(EnchantmentSlider slider) {
        List<EnchantmentSlider> otherPositiveSliders = enchantSliders.stream()
                .filter(s -> s.getLevel() > 0 && !s.equals(slider)).toList();
        if (otherPositiveSliders.isEmpty()) return false;
        // violating enchant limit
        if (otherPositiveSliders.size() >= menu.getMaxEnchantsForItem()) return true;
        // violating compatibility
        Enchantment enchantment = slider.getEnchantment();
        return !otherPositiveSliders.stream()
                .allMatch(s -> EnchantmentUtils.areCompatible(enchantment, s.getEnchantment(), level));
    }


    private void scrollUp() {
        anchorIndex = Math.max(0, anchorIndex - 2);
    }

    private void scrollDown() {
        anchorIndex = Math.min(getMaxAnchorIndex(), anchorIndex + 2);
    }


    @Override
    protected void init() {
        super.init();

        buildButtons();
        addRenderableWidget(this.confirmButton);
        addRenderableWidget(this.scrollUpButton);
        addRenderableWidget(this.scrollDownButton);
        addRenderableWidget(this.randomEnchantsButton);
        this.randomEnchantsButton.setVisible(false);
    }


    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClicked) {
        double mouseX = event.x();
        double mouseY = event.y();
        for (EnchantmentSlider slider : enchantSliders) {
            if (isWithinWidget(slider, mouseX, mouseY) && slider.mouseClicked(event, doubleClicked)) {
                this.currentlyDraggedSlider = slider;
                return true;
            }
        }
        if (ModMenus.isWithinBox(this.leftPos, this.topPos, ModUtils.intRound(mouseX), ModUtils.intRound(mouseY), BOOK_BUTTON_POS, BOOK_BUTTON_WIDTH, BOOK_BUTTON_HEIGHT)) {
            this.pressBookButton();
        }
        return super.mouseClicked(event, doubleClicked);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (this.currentlyDraggedSlider != null) {
            boolean result = this.currentlyDraggedSlider.mouseReleased(event);
            this.currentlyDraggedSlider = null;
            return result;
        }

        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        boolean super_ = super.mouseDragged(event, dragX, dragY);
        double mouseX = event.x();
        double mouseY = event.y();
        if (this.currentlyDraggedSlider != null && isWithinWidget(this.currentlyDraggedSlider, mouseX, mouseY)) {
            return this.currentlyDraggedSlider.mouseDragged(event, dragX, dragY) || super_;
        }

        return super_;
    }

    private void pressButton(int id) {
        Minecraft.getInstance().gameMode.handleInventoryButtonClick(this.menu.containerId, id);
        this.menu.clickButton(id);
    }

    private boolean shouldEnableScrollButtons() {
        return this.getWidgetCount() > 4;
    }

    private boolean shouldRenderEfficiencyInfoBox() {
        return this.menu.getDiscount() > 0.0D;
    }


    private boolean isWithinInfoBox(int mouseX, int mouseY, int[] infoBoxOrigin) {
        return ModMenus.isWithinBox(this.leftPos, this.topPos, mouseX, mouseY, infoBoxOrigin, INFO_BOXES_SIDE, INFO_BOXES_SIDE);
    }

    private void renderEfficiencyInfoBox(GuiGraphicsExtractor graphics) {
        if (!shouldRenderEfficiencyInfoBox()) return;
        int[] truePos = {EFFICIENCY_INFO_BOX_ORIGIN[0] + this.leftPos, EFFICIENCY_INFO_BOX_ORIGIN[1] + this.topPos};
        graphics.blit(GuiPipeline.TEXTURED,
                EFFICIENCY_INFO_BOX, truePos[0], truePos[1], 0.0F, 0.0F, INFO_BOXES_SIDE, INFO_BOXES_SIDE,
                INFO_BOXES_SIDE, INFO_BOXES_SIDE);

    }

    private void renderEnchantLimitInfoBox(GuiGraphicsExtractor graphics) {
        if (!shouldRenderEnchantLimitInfoBox()) return;
        int[] truePos = {ENCHANT_LIMIT_INFO_BOX_ORIGIN[0] + this.leftPos, ENCHANT_LIMIT_INFO_BOX_ORIGIN[1] + this.topPos};
        graphics.blit(GuiPipeline.TEXTURED,
                ENCHANT_LIMIT_INFO_BOX, truePos[0], truePos[1], 0.0F, 0.0F, INFO_BOXES_SIDE, INFO_BOXES_SIDE,
                INFO_BOXES_SIDE, INFO_BOXES_SIDE);
        String text = String.valueOf(menu.getMaxEnchantsForItem());
        graphics.text(this.font, text , truePos[0] + ENCHANT_LIMIT_TEXT_OFFSET[0] - font.width(text) / 2,
                truePos[1] + ENCHANT_LIMIT_TEXT_OFFSET[1], 0xFF373737, false);

    }

    public static void renderEnchantmentTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY,
                                                Enchantment enchantment, CustomEnchantingMenu menu, boolean slider) {
        if (!slider && !menu.canEnchant(EnchantmentUtils.toHolder(enchantment, ModUtils.MC.getLevel()))) {
            ModMenus.renderTooltipSmart(graphics, mouseX, mouseY,
                    Component.translatable("menu.essenceofminecraft.enchanting.slider.no_books"));
            return;
        }
        Optional<ResourceKey<Enchantment>> key = EnchantmentUtils.getKeyFromEnchantment(enchantment, ModUtils.MC.getLevel());
        if (key.isEmpty()) return;
        int levelLimit = menu.getMaxLevelFor(key.get());
        int maxLevel = enchantment.getMaxLevel();
        int levelCount = menu.getLevelCountForEnchant(enchantment);
        Component firstLine;
        if (levelLimit >= maxLevel) {
            firstLine = Component.translatable("menu.essenceofminecraft.enchanting.slider.level_limit.max", levelLimit);
        } else {
            firstLine = Component.translatable("menu.essenceofminecraft.enchanting.slider.level_limit", levelLimit, maxLevel);
        }
        Component secondLine = pluralTranslatable("menu.essenceofminecraft.enchanting.slider.level_count", levelCount);
        ModMenus.renderTooltipSmart(graphics, mouseX, mouseY, firstLine, secondLine);
    }

    private boolean shouldRenderEnchantLimitInfoBox() {
        return menu.hasEnchantableStack();
    }


    private void renderGauge(GuiGraphicsExtractor graphics) {
        int gaugeHeight = Math.toIntExact(Math.round(this.menu.getEssencePercentage() * GAUGE_TEXTURE_SIDE));
        int topCutoff = GAUGE_TEXTURE_SIDE - gaugeHeight;

        graphics.blit(
                GuiPipeline.TEXTURED,
                GAUGE_TEXTURE,
                GAUGE_TOP_LEFT_POS[0] + this.leftPos,
                GAUGE_TOP_LEFT_POS[1] + topCutoff + this.topPos,
                0.0F,
                (float) topCutoff,
                GAUGE_TEXTURE_SIDE,
                gaugeHeight,
                GAUGE_TEXTURE_SIDE,
                GAUGE_TEXTURE_SIDE
        );

    }

    private void renderInfoTooltips(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        List<Component> text = new ArrayList<>();
        if (isWithinInfoBox(mouseX, mouseY, LIBRARY_INFO_BOX_ORIGIN)) {
            int librarySlots = menu.getLibrarySlots();
            int bookCount = menu.getBookCount();
            text.add(pluralTranslatable("menu.essenceofminecraft.enchanting.library_slots", librarySlots));
            text.add(pluralTranslatable("menu.essenceofminecraft.enchanting.library_books", bookCount));

        } else if (shouldRenderEnchantLimitInfoBox()
                && isWithinInfoBox(mouseX, mouseY, ENCHANT_LIMIT_INFO_BOX_ORIGIN)) {
            int enchantLimit = menu.getMaxEnchantsForItem();
            int levelCount = menu.getLevelCountForItem();
            boolean isMax = enchantLimit >= ModConfig.Crafting.Enchanting.Table.MAX_ENCHANTMENTS.get();
            text.add(pluralTranslatable(isMax ? "menu.essenceofminecraft.enchanting.enchant_limit.max"
                    : "menu.essenceofminecraft.enchanting.enchant_limit", enchantLimit));
            text.add(pluralTranslatable("menu.essenceofminecraft.enchanting.enchant_limit.level_count", levelCount));

        } else if (shouldRenderEfficiencyInfoBox() && isWithinInfoBox(mouseX, mouseY, EFFICIENCY_INFO_BOX_ORIGIN)) {
            String efficiencyString = new DecimalFormat("###.##").format(menu.getDiscount() * 100D);
            text.add(Component.translatable("menu.essenceofminecraft.enchanting.efficiency", efficiencyString));
        }
        if (text.isEmpty()) return;
        ModMenus.renderTooltipSmart(graphics, mouseX, mouseY, text);
    }

    private List<AbstractWidget> getWidgets() {
        List<AbstractWidget> widgets = new ArrayList<>(enchantSliders);
        widgets.addFirst(randomEnchantsButton);
        return widgets;
    }

    private List<AbstractWidget> getDisplayedWidgets(List<AbstractWidget> widgets) {
        return widgets.subList(anchorIndex, Math.min(widgets.size(), anchorIndex + 4));
    }


    private void renderWidgets(GuiGraphicsExtractor graphics) {
        List<AbstractWidget> widgets = getWidgets();
        List<AbstractWidget> displayedWidgets = getDisplayedWidgets(widgets);
        widgets.forEach(w -> {
                    boolean active = displayedWidgets.contains(w);
            w.setVisible(active);
                    w.active = active;
                }
        );
        for (int i = 0; i < Math.min(displayedWidgets.size(), 4); i++) {
            AbstractWidget widget = displayedWidgets.get(i);
            int[] pos = WIDGET_POSITIONS[i];
            int[] actualPos = {this.leftPos + pos[0], this.topPos + pos[1]};
            widget.setPosition(actualPos[0], actualPos[1]);
            widget.extractRenderState(graphics);
        }
    }

    private void renderGaugeTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (ModMenus.isWithinBox(this.leftPos, this.topPos, mouseX, mouseY, GAUGE_TOP_LEFT_POS, GAUGE_TEXTURE_SIDE, GAUGE_TEXTURE_SIDE)) {
            ModMenus.renderTooltip(graphics, mouseX, mouseY, Component.translatable("menu.essenceofminecraft.enchanting.essence",
                    this.menu.getEssenceAmount(), ModConfig.Crafting.Enchanting.Table.MAX_ESSENCE.getAsInt()));
        }
    }

    private void renderSliderTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (menu.hasEnchantableStack() && !this.enchantSliders.isEmpty()) {
            EnchantmentSlider slider = (EnchantmentSlider) getDisplayedWidgets(getWidgets()).stream()
                    .filter(s -> s instanceof EnchantmentSlider
                            && isWithinWidget(s, mouseX, mouseY)).findFirst().orElse(null);
            if (slider == null) return;
            Enchantment enchantment = slider.getEnchantment();
            renderEnchantmentTooltip(graphics, mouseX, mouseY, enchantment, menu, true);
        }
    }

    private void renderRandomEnchantsTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (menu.hasEnchantableStack() && this.randomEnchantsButton.isVisible()
                && isWithinWidget(this.randomEnchantsButton, mouseX, mouseY)) {
            List<Component> tooltipLines = new ArrayList<>();
            tooltipLines.add(pluralTranslatable("menu.essenceofminecraft.enchanting.button_hovertext.random_enchant", menu.getRandomEnchantCount()));
            if (!menu.canEnchantRandom()) {
                tooltipLines.add(Component.translatable("menu.essenceofminecraft.enchanting.not_enough_essence"));
            }
            ModMenus.renderTooltipSmart(graphics, mouseX, mouseY, tooltipLines);
        }
    }





    private void renderBookTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (ModMenus.isWithinBox(this.leftPos, this.topPos, mouseX, mouseY, BOOK_BUTTON_POS, BOOK_BUTTON_WIDTH, BOOK_BUTTON_HEIGHT)) {
            Component text = Component.translatable("menu.essenceofminecraft.enchanting.button_hovertext.book");
            ModMenus.renderTooltipSmart(graphics, mouseX, mouseY, text);
        }
    }


    private void renderConfirmButtonTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (isWithinWidget(this.confirmButton, mouseX, mouseY)) {
            List<Component> tooltipLines = new ArrayList<>();
            if (menu.hasEnchantableStack()) {
                tooltipLines.add(Component.translatable("menu.essenceofminecraft.enchanting.button_hovertext.enchant"));
                if (menu.canEnchant()) {
                    tooltipLines.add(Component.translatable("menu.essenceofminecraft.enchanting.cost", menu.getNeededEssence()));
                } else {
                    tooltipLines.add(Component.translatable("menu.essenceofminecraft.enchanting.not_enough_essence"));
                    tooltipLines.add(Component.translatable("menu.essenceofminecraft.enchanting.cost.not_enough", menu.getEssenceAmount(), menu.getNeededEssence()));
                }
            } else if (menu.hasDiscoverableStack()) {
                tooltipLines.add(Component.translatable("menu.essenceofminecraft.enchanting.button_hovertext.discover"));
            }
            if (!tooltipLines.isEmpty()) {
                ModMenus.renderTooltipSmart(graphics, mouseX, mouseY, tooltipLines);
            }
        }
    }

    private void updateButtonPositions() {
        this.scrollUpButton.setPosition(this.leftPos + SCROLL_UP_BUTTON_POS[0], this.topPos + SCROLL_UP_BUTTON_POS[1]);
        this.scrollDownButton.setPosition(
                this.leftPos + SCROLL_DOWN_BUTTON_POS[0], this.topPos + SCROLL_DOWN_BUTTON_POS[1]);
        this.confirmButton.setPosition(this.leftPos + CONFIRM_BUTTON_POS[0], this.topPos + CONFIRM_BUTTON_POS[1]);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();
        this.renderRandomEnchantsTooltip(graphics, mouseX, mouseY);
        this.renderInfoTooltips(graphics, mouseX, mouseY);
        this.renderBookTooltip(graphics, mouseX, mouseY);
        this.renderGaugeTooltip(graphics, mouseX, mouseY);
        this.renderConfirmButtonTooltip(graphics, mouseX, mouseY);
        this.renderSliderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        graphics.blit(GuiPipeline.TEXTURED, BACKGROUND_TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
        ItemStack newStack = this.menu.getItemInEnchantableSlot();
        if (!ItemStack.matches(newStack, lastStackInEnchantableSlot)) {
            this.lastStackInEnchantableSlot = newStack;
            this.refreshSliders();
        }
        this.renderEfficiencyInfoBox(graphics);
        this.renderEnchantLimitInfoBox(graphics);
        this.renderGauge(graphics);
        updateButtonPositions();
        this.scrollUpButton.active = this.shouldEnableScrollButtons();
        this.scrollDownButton.active = this.scrollUpButton.active;
        this.confirmButton.active = this.menu.hasAnyUsableItem() && (menu.canEnchant() || menu.canDiscover());
        if (menu.hasEnchantableStack()) {
            this.renderWidgets(graphics);
            this.randomEnchantsButton.active = menu.hasAnyRandomEnchantments() && menu.canEnchantRandom();
        } else {
            this.randomEnchantsButton.setVisible(false);
        }
    }

    @Override
    public boolean isInGameUi() {
        return true;
    }


    @Override
    public boolean mouseScrolled(double x, double y, double deltaX, double deltaY) {
        if (deltaY != 0) {
            if (!shouldEnableScrollButtons()) return true;
            int oldIndex = anchorIndex;
            if (deltaY > 0) scrollUp();
            else scrollDown();
            return oldIndex != anchorIndex;
        }
        return super.mouseScrolled(x, y, deltaX, deltaY);
    }
}