package net.plat12.essenceofminecraft.gui.screen;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.plat12.essenceofminecraft.gui.ModMenus;
import net.plat12.essenceofminecraft.gui.menu.CustomAnvilMenu;
import net.plat12.essenceofminecraft.util.payload.clienttoserver.AnvilNameUpdatePacket;
import net.plat12.essenceofminecraft.util.payload.clienttoserver.PerfectableEnchantUpdatePacket;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;
import static net.plat12.essenceofminecraft.gui.ModMenus.guiIdentifier;
import static net.plat12.essenceofminecraft.gui.screen.CustomEnchantingScreen.INVENTORY_TITLE_OFFSETS;
import static net.plat12.essenceofminecraft.gui.screen.CustomEnchantingScreen.TITLE_OFFSETS;

public class CustomAnvilScreen extends AbstractContainerScreen<CustomAnvilMenu> {

    public static final int MAX_HAMMERBLEND_BAR_SIZE = 40;

    public static final int[] FIRST_BAR_ORIGIN = {4, 85};
    public static final int SECOND_BAR_OFFSET = 10;

    public static final int[] ERROR_GIZMO_POS = {81, 45};
    public static final int BAR_SEGMENT_SIDE = 16;
    public static final int ERROR_GIZMO_SIDE = 15;
    public static final int BAR_SEGMENT_Y_OFFSET = 4;

    public static final int[] PERFECTING_BUTTON_POS = {103, 78};
    public static final int PERFECTING_BUTTON_HEIGHT = 18;
    public static final int PERFECTING_BUTTON_WIDTH = 66;
    public static final Identifier ERROR_GIZMO_TEXTURE = guiIdentifier("error_gizmo");
    public static final Identifier BAR_SEGMENT_TEXTURE = guiIdentifier("anvil_bar_segment");
    public static final Identifier BACKGROUND_TEXTURE = guiIdentifier("anvil_ui");
    public static final int[] RENAME_BOX_POS = {33, 21};
    public static final int RENAME_BOX_WIDTH = 110;
    public static final int RENAME_BOX_HEIGHT = 16;
    public static final int[] HAMMERBLEND_TEXT_POS = {10, 100};
    public static final int[] BAR_TOOLTIP_BOX_ORIGIN = {5, 12};
    public static final int BAR_TOOLTIP_BOX_WIDTH = 22;
    public static final int BAR_TOOLTIP_BOX_HEIGHT = 97;
    private static final Identifier RENAME_BOX_TEXTURE = Identifier.withDefaultNamespace("container/anvil/text_field");
    private static final Identifier RENAME_BOX_TEXTURE_DISABLED = Identifier.withDefaultNamespace("container/anvil/text_field_disabled");
    private static final Identifier COST_TEXT_BACKGROUND_TEXTURE = modIdentifier("textures/block/hammerblend_side.png");


    private CycleButton<Optional<Holder<Enchantment>>> perfectablesButton;
    private EditBox renameBox;
    private List<Holder<Enchantment>> oldPerfectables = List.of();



    public CustomAnvilScreen(CustomAnvilMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 176, 166 + 28);
        this.topPos -= 28;
        this.titleLabelX += TITLE_OFFSETS[0];
        this.titleLabelY += TITLE_OFFSETS[1];
        this.inventoryLabelX += INVENTORY_TITLE_OFFSETS[0];
        this.inventoryLabelY += INVENTORY_TITLE_OFFSETS[1] - 1;
    }

    private CycleButton<Optional<Holder<Enchantment>>> createPerfectablesButton() {
        List<Holder<Enchantment>> values = menu.getPerfectableEnchantments();

        if (values.isEmpty()) {
            oldPerfectables = List.of();
            return null;
        }

        if (values.equals(oldPerfectables)) {
            return perfectablesButton;
        }

        oldPerfectables = new ArrayList<>(values);

        List<Optional<Holder<Enchantment>>> options = new ArrayList<>();
        for (Holder<Enchantment> h : values) {
            options.add(Optional.of(h));
        }
        options.add(Optional.empty());

        Optional<Holder<Enchantment>> first = options.getFirst();
        setSelectedPerfectable(first);

        return CycleButton.builder(
                        (Optional<Holder<Enchantment>> o) ->
                                o.map(h -> h.value().description())
                                        .orElse(Component.translatable("menu.essenceofminecraft.anvil.rename")),
                        first)
                .withValues(options)
                .displayOnlyValue()
                .create(this.leftPos + PERFECTING_BUTTON_POS[0],
                        this.topPos + PERFECTING_BUTTON_POS[1],
                        PERFECTING_BUTTON_WIDTH,
                        PERFECTING_BUTTON_HEIGHT,
                        Component.empty(),
                        (b, o) -> setSelectedPerfectable(o));
    }

    private void setSelectedPerfectable(Optional<Holder<Enchantment>> selection) {
        ClientPacketDistributor.sendToServer(new PerfectableEnchantUpdatePacket(selection));
        menu.setPerfectSelection(selection);
    }


    @Override
    protected void init() {
        super.init();
        String previousName = this.renameBox == null ? "" : this.renameBox.getValue();
        this.renameBox = new EditBox(Minecraft.getInstance().font, this.leftPos + RENAME_BOX_POS[0] + 3,
                this.topPos + RENAME_BOX_POS[1] + 5, RENAME_BOX_WIDTH - 14, RENAME_BOX_HEIGHT,
                Component.translatable("menu.essenceofminecraft.anvil.rename"));
        this.renameBox.setCanLoseFocus(false);
        this.renameBox.setTextColor(-1);
        this.renameBox.setTextColorUneditable(-1);
        this.renameBox.setBordered(false);
        this.renameBox.setMaxLength(50);
        this.renameBox.setValue(previousName);
        this.renameBox.setResponder(this::setItemName);
        this.addRenderableWidget(this.renameBox);
        this.renameBox.setEditable(false);
        if (this.perfectablesButton != null) {
            this.perfectablesButton.setPosition(
                    this.leftPos + PERFECTING_BUTTON_POS[0], this.topPos + PERFECTING_BUTTON_POS[1]);
            this.addRenderableWidget(this.perfectablesButton);
        }
    }

    private void setItemName(String newName) {
        ClientPacketDistributor.sendToServer(new AnvilNameUpdatePacket(newName));
        this.menu.setItemName(newName);
    }



    private void renderBar(GuiGraphicsExtractor GuiGraphicsExtractor) {
        int segmentCount = Math.min(MAX_HAMMERBLEND_BAR_SIZE, menu.getHammerblendCount());
        if (segmentCount <= 0) return;
        int originX = this.leftPos + FIRST_BAR_ORIGIN[0];
        int originY = this.topPos + FIRST_BAR_ORIGIN[1];
        int secondBarX = originX + SECOND_BAR_OFFSET;
        for (int i = 0; i < segmentCount; i++) {
            GuiGraphicsExtractor.blit(
                    GuiPipeline.TEXTURED,
                    BAR_SEGMENT_TEXTURE,
                    i % 2 == 0 ? originX : secondBarX,
                    originY - BAR_SEGMENT_Y_OFFSET * (i / 2),
                    0.0F,
                    BAR_SEGMENT_SIDE,
                    BAR_SEGMENT_SIDE,
                    BAR_SEGMENT_SIDE,
                    BAR_SEGMENT_SIDE,
                    BAR_SEGMENT_SIDE
            );
        }
    }

    private void renderErrorGizmo(GuiGraphicsExtractor GuiGraphicsExtractor) {
        if (this.menu.canExecute()) return;
        GuiGraphicsExtractor.blit(
                GuiPipeline.TEXTURED,
                ERROR_GIZMO_TEXTURE,
                this.leftPos + ERROR_GIZMO_POS[0],
                this.topPos + ERROR_GIZMO_POS[1],
                0.0F,
                ERROR_GIZMO_SIDE,
                ERROR_GIZMO_SIDE,
                ERROR_GIZMO_SIDE,
                ERROR_GIZMO_SIDE,
                ERROR_GIZMO_SIDE
        );

    }

    private void renderRenameBoxBackground(GuiGraphicsExtractor GuiGraphicsExtractor) {
        Identifier texture = menu.hasAnyItem() ? RENAME_BOX_TEXTURE : RENAME_BOX_TEXTURE_DISABLED;
        GuiGraphicsExtractor.blitSprite(
                GuiPipeline.TEXTURED,
                texture,
                this.leftPos + RENAME_BOX_POS[0],
                this.topPos + RENAME_BOX_POS[1],
                RENAME_BOX_WIDTH,
                RENAME_BOX_HEIGHT

        );
    }

    private void renderHammerblendText(GuiGraphicsExtractor GuiGraphicsExtractor) {
        int count = Math.min(99, menu.getHammerblendCount());
        GuiGraphicsExtractor.text(Minecraft.getInstance().font,
                count < 10 ? "0" + count : String.valueOf(count),
                this.leftPos + HAMMERBLEND_TEXT_POS[0],
                this.topPos + HAMMERBLEND_TEXT_POS[1],
                0xFFFFFFFF);
    }




    private void renderBarTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (ModMenus.isWithinBox(this.leftPos, this.topPos, mouseX, mouseY, BAR_TOOLTIP_BOX_ORIGIN, BAR_TOOLTIP_BOX_WIDTH, BAR_TOOLTIP_BOX_HEIGHT)) {
            ModMenus.renderTooltip(graphics, mouseX, mouseY,
                    Component.translatable("menu.essenceofminecraft.anvil.tooltip.hammerblend",
                            menu.getHammerblendCount()));
        }
    }

    private void renderCostText(GuiGraphicsExtractor graphics) {
        int cost = menu.getCurrentCost();
        if (cost == 0 || !menu.canExecute()) return;
        Component text = Component.translatable("menu.essenceofminecraft.anvil.cost", cost);
        int x = this.leftPos + 77 - Minecraft.getInstance().font.width(text);
        ModMenus.renderTextWithBackground(graphics, text, x, this.topPos + 85, COST_TEXT_BACKGROUND_TEXTURE,
                16, getHammerblendTextColor(), 1, 1);
    }

    private int getHammerblendTextColor() {
        int currentCost = menu.getCurrentCost();
        if (currentCost == 0) return 0xFFFFFFFF;
        return currentCost <= menu.getHammerblendCount() ? 0xFF55FF55 : 0xFFFF5555;
    }




    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        graphics.blit(GuiPipeline.TEXTURED, BACKGROUND_TEXTURE,
                this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
        boolean anyItem = menu.hasAnyItem();
        if (menu.isDirty()) {
            if (menu.isInputsDirty()) {
                this.renameBox.setValue(menu.getBaseResultName());
                menu.clearInputsDirty();
            }
            this.renameBox.setVisible(anyItem);
            if (menu.canPerfect()) {
                if (perfectablesButton != null) {
                    this.removeWidget(perfectablesButton);
                }
                this.perfectablesButton = createPerfectablesButton();
                if (perfectablesButton != null) {
                    this.addRenderableWidget(perfectablesButton);
                }
            } else {
                oldPerfectables = List.of();
            }
            menu.clearDirty();
        }

        if (perfectablesButton != null) {
            this.perfectablesButton.setVisible(menu.canPerfect());
        }
        this.renameBox.setEditable(anyItem);
        renderBar(graphics);
        renderErrorGizmo(graphics);
        renderRenameBoxBackground(graphics);
        renderHammerblendText(graphics);
        renderCostText(graphics);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        this.renderBarTooltip(graphics, graphics.mouseX(), graphics.mouseY());
    }

    @Override
    protected void updateSlotWidgets() {
        this.setSlotWidgets(this.menu.slots.stream()
                .map(s -> new SlotWidget(s, this.minecraft, this.imageWidth, this.leftPos, this.topPos,
                        (_, stack) -> Tooltip.createForItem(getSlotTooltip(stack), stack)))
                .toList());
    }

    private List<Component> getSlotTooltip(ItemStack itemStack) {
        List<Component> baseTooltip = getTooltipFromItem(this.minecraft, itemStack);
        if (menu.hasNoBonus() || !menu.isResult(itemStack)) return baseTooltip;
        List<Component> tooltip = new ArrayList<>(baseTooltip);

        if (menu.hasHoningBonus()) {
            tooltip.add(Component.translatable("menu.essenceofminecraft.anvil.bonus.honing").withStyle(ChatFormatting.LIGHT_PURPLE));
        }
        if (menu.hasMaxDamageBonus()) {
            tooltip.add(Component.translatable("menu.essenceofminecraft.anvil.bonus.durability").withStyle(ChatFormatting.YELLOW));
        }
        return tooltip;
    }

    @Override
    public boolean isInGameUi() {
        return true;
    }



    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.isEscape()) {
            this.minecraft.player.closeContainer();
            return true;
        } else {
            return this.renameBox.keyPressed(event) || this.renameBox.canConsumeInput()
                    || super.keyPressed(event);
        }
    }

}