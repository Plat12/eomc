package net.plat12.essenceofminecraft.gui.screen;

import com.ibm.icu.impl.Pair;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.block.entity.entities.blast.BlastCoreBlockEntity;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.data.gen.tag.ModTags;
import net.plat12.essenceofminecraft.gui.ModMenus;
import net.plat12.essenceofminecraft.gui.menu.BlastCoreMenu;
import net.plat12.essenceofminecraft.util.ModUtils;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;
import static net.plat12.essenceofminecraft.gui.ModMenus.guiIdentifier;
import static net.plat12.essenceofminecraft.util.ModUtils.pluralTranslatable;

public class BlastCoreScreen extends AbstractContainerScreen<BlastCoreMenu> {
    private static final Identifier BACKGROUND = guiIdentifier("blast_core_gui");
    private static final Identifier RIGHT_BOX_INVALID = guiIdentifier("blast_core_infobox_right_invalid");
    private static final Identifier RIGHT_BOX_TOO_SMALL = guiIdentifier("blast_core_infobox_right_chamber_too_small");
    private static final Identifier RIGHT_BOX_NOT_ENCLOSED = guiIdentifier("blast_core_infobox_right_chamber_not_enclosed");
    private static final Identifier RIGHT_BOX_MORE_CORES = guiIdentifier("blast_core_infobox_right_more_than_one_core");
    private static final Identifier RIGHT_BOX_TOO_MANY_PARTIALS = guiIdentifier("blast_core_infobox_right_too_many_partial_wall_blocks");
    private static final Identifier RIGHT_BOX_INVALID_WALL = guiIdentifier("blast_core_infobox_right_wall_invalid");


    private static final Identifier RIGHT_BOX = guiIdentifier("blast_core_infobox_right");
    private static final Identifier LEFT_BOX_INVALID = guiIdentifier("blast_core_infobox_left");
    private static final WidgetSprites BUTTON_SPRITES = new WidgetSprites(
            modIdentifier("blast_core_button_enabled"),
            modIdentifier("blast_core_button_disabled"),
            modIdentifier("blast_core_button_enabled_focused")
    );
    private static final Identifier FUEL_BAR = guiIdentifier("blast_core_bar");
    private static final Identifier WALL_BAR = guiIdentifier("blast_core_wall_bar");
    private static final Identifier HEAVY_CORE_INDICATOR = guiIdentifier("blast_core_heavy_core_indicator");
    private static final Identifier SUPERHEAT_BAR_DISABLED = guiIdentifier("blast_core_cannot_superheat");
    private static final Identifier SUPERHEAT_BAR = Identifier.withDefaultNamespace("textures/gui/sprites/container/brewing_stand/fuel_length.png");


    private static final DecimalFormat PERCENTAGE_FORMAT = new DecimalFormat("###.##");

    private static final int INFO_BOX_SIDE = 52;

    private static final int[] INFO_BOX_LEFT_ORIGIN = new int[]{6, 7};

    private static final int[] INFO_BOX_RIGHT_ORIGIN = new int[]{118, 7};

    private static final int[] SUPERHEAT_BAR_ORIGIN = new int[]{22, 66};
    private static final int SUPERHEAT_BAR_WIDTH = 18;
    private static final int SUPERHEAT_BAR_HEIGHT = 4;


    private static final int ITEM_DISPLAY_COUNT = 4;
    private static final int ITEM_DISPLAY_COUNT_TOOLTIP = 8;
    private static final int ITEM_DISPLAY_SIDE = 10;
    private static final int[] ITEM_DISPLAY_ORIGIN = new int[]{
            INFO_BOX_LEFT_ORIGIN[0] + 1, INFO_BOX_LEFT_ORIGIN[1] + 1};
    private static final int ITEM_DISPLAY_SPACING = ITEM_DISPLAY_SIDE + 3;
    private static final int ITEM_TEXT_SPACING = ITEM_DISPLAY_SIDE + 3;

    private static final int FUEL_BAR_WIDTH = 13;
    private static final int FUEL_BAR_HEIGHT = 26;
    private static final int[] FUEL_BAR_ORIGIN = {82, 28};

    private static final int HEAVY_CORE_INDICATOR_SIDE = 8;
    private static final int[] HEAVY_CORE_INDICATOR_ORIGIN = {140, 64};

    private ImageButton button;
    private int itemListAnchorIndex = 0;


    public BlastCoreScreen(BlastCoreMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 176, 257);
        this.titleLabelX += 54;
        this.inventoryLabelY -= 34;
        this.topPos -= 91;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        graphics.blit(GuiPipeline.TEXTURED, BACKGROUND,
                this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);

        button.active = menu.getBlastStartErrorState().isValid();

        renderLeftBox(graphics);
        renderRightBox(graphics);
        renderFuelBar(graphics);
        renderHeavyCoreIndicator(graphics);
        renderSuperheatBar(graphics);
    }


    private boolean isWithinInfoBox(int mouseX, int mouseY, int[] origin) {
        return ModMenus.isWithinBox(this.leftPos, this.topPos, mouseX, mouseY, origin, INFO_BOX_SIDE, INFO_BOX_SIDE);
    }

    private boolean isWithinLeftInfoBox(int mouseX, int mouseY) {
        return isWithinInfoBox(mouseX, mouseY, INFO_BOX_LEFT_ORIGIN);
    }

    private List<Block> getAllowedWallBlocks() {
        List<Block> blocks = new ArrayList<>(BlastCoreBlockEntity.FULLY_ALLOWED_WALL_BLOCKS);
        blocks.addAll(ModUtils.getBlockTagContents(ModTags.Blocks.PARTIALLY_ALLOWED_BLAST_FURNACE_WALL_BLOCKS));
        return blocks;
    }


    private void renderLeftBox(GuiGraphicsExtractor graphics) {
        Map<Item, Integer> itemCounts = menu.getItemCounts();
        if (itemCounts.isEmpty()) {
            graphics.blit(GuiPipeline.TEXTURED, LEFT_BOX_INVALID,
                    this.leftPos + INFO_BOX_LEFT_ORIGIN[0],
                    this.topPos + INFO_BOX_LEFT_ORIGIN[1],
                    0.0f, INFO_BOX_SIDE,
                    INFO_BOX_SIDE, INFO_BOX_SIDE, INFO_BOX_SIDE, INFO_BOX_SIDE);
            return;
        }
        itemListAnchorIndex = Math.clamp(itemListAnchorIndex, 0, Math.max(0, itemCounts.size() - ITEM_DISPLAY_COUNT));
        List<Pair<Item, String>> countsToDisplay = itemCounts.entrySet().stream()
                .sorted((e1, e2) -> Integer.compare(e2.getValue(), e1.getValue()))
                .skip(itemListAnchorIndex)
                .limit(ITEM_DISPLAY_COUNT)
                .map(e -> Pair.of(e.getKey(), "x" + e.getValue()))
                .toList();
        int x = ITEM_DISPLAY_ORIGIN[0] + leftPos;
        int textX = x + ITEM_TEXT_SPACING;
        int baseY = ITEM_DISPLAY_ORIGIN[1] + topPos;
        for (int i = 0; i < countsToDisplay.size(); i++) {
            Pair<Item, String> current = countsToDisplay.get(i);
            int y = baseY + i * ITEM_DISPLAY_SPACING;
            ModMenus.drawItem(graphics, new ItemStack(current.first), x, y, ITEM_DISPLAY_SIDE);
            graphics.text(this.font, current.second, textX, y, 0xFFFFFFFF);
        }
    }

    private void renderLeftBoxTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (!isWithinLeftInfoBox(mouseX, mouseY)) return;
        Map<Item, Integer> itemCounts = menu.getItemCounts();
        if (itemCounts.isEmpty()) {
            ModMenus.renderTooltipSmart(graphics, mouseX, mouseY, Component.translatable("menu.essenceofminecraft.blast_core.no_items"));
            return;
        }


        List<Map.Entry<Item, Integer>> sortedEntries = itemCounts.entrySet().stream()
                .sorted((e1, e2) -> Integer.compare(e2.getValue(), e1.getValue()))
                .toList();

        List<Component> lines = sortedEntries.stream()
                .limit(ITEM_DISPLAY_COUNT_TOOLTIP)
                .map(e -> (Component) Component.translatable("item.container.item_count",
                        new ItemStack(e.getKey()).getHoverName(), e.getValue()))
                .collect(Collectors.toList());

        int lineCount = lines.size();
        int itemCount = itemCounts.size();
        if (itemCount > lineCount) {
            int leftOverItems = sortedEntries.stream()
                    .skip(ITEM_DISPLAY_COUNT_TOOLTIP)
                    .mapToInt(Map.Entry::getValue)
                    .sum();
            lines.add(Component.translatable("item.container.more_items", leftOverItems));
        }
        ModMenus.renderTooltip(graphics, mouseX, mouseY, lines);

    }

    private void renderRightBox(GuiGraphicsExtractor graphics) {
        int x = this.leftPos + INFO_BOX_RIGHT_ORIGIN[0];
        int y = this.topPos + INFO_BOX_RIGHT_ORIGIN[1];
        BlastCoreBlockEntity.ChamberError error = menu.getChamberErrorState();
        if (!error.isValid()) {
            Identifier texture = switch (error) {
                case CHAMBER_NOT_ENCLOSED -> RIGHT_BOX_NOT_ENCLOSED;
                case WALL_INVALID -> RIGHT_BOX_INVALID_WALL;
                case MORE_THAN_ONE_CORE -> RIGHT_BOX_MORE_CORES;
                case CHAMBER_TOO_SMALL -> RIGHT_BOX_TOO_SMALL;
                case TOO_MANY_PARTIAL_WALL_BLOCKS -> RIGHT_BOX_TOO_MANY_PARTIALS;
                default -> RIGHT_BOX_INVALID;
            };

            graphics.blit(GuiPipeline.TEXTURED, texture,
                    x,
                    y,
                    0.0f, INFO_BOX_SIDE,
                    INFO_BOX_SIDE, INFO_BOX_SIDE, INFO_BOX_SIDE, INFO_BOX_SIDE);
            return;
        }

        graphics.blit(GuiPipeline.TEXTURED, RIGHT_BOX,
                x,
                y,
                0.0f, INFO_BOX_SIDE,
                INFO_BOX_SIDE, INFO_BOX_SIDE, INFO_BOX_SIDE, INFO_BOX_SIDE);

        int[] barHeights = menu.getWallBarsHeights();
        int baseX = x + 3;
        int baseY = y + 13;
        for (int i = 0; i < 3; i++) {
            int height = barHeights[i];
            if (height <= 0) continue;
            int currentX = baseX + 19 * i;
            int cutoff = 14 - height;
            graphics.blit(
                    GuiPipeline.TEXTURED,
                    WALL_BAR,
                    currentX,
                    baseY + cutoff,
                    0.0F,
                    (float) cutoff,
                    8,
                    height,
                    8,
                    14
            );

        }
    }

    private void renderRightBoxTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (!isWithinInfoBox(mouseX, mouseY, INFO_BOX_RIGHT_ORIGIN)) return;
        BlastCoreBlockEntity.ChamberError error = menu.getChamberErrorState();
        if (!error.isValid()) {
            ModMenus.renderTooltipSmart(graphics, mouseX, mouseY,
                    Component.translatable("menu.essenceofminecraft.blast_core.error"),
                    getErrorComponent(error));
            return;
        }

        int relativeX = mouseX - INFO_BOX_RIGHT_ORIGIN[0] - leftPos;
        int relativeY = mouseY - INFO_BOX_RIGHT_ORIGIN[1] - topPos;

        int horizontalSlice = relativeX <= 16 ? 1 : relativeX <= 35 ? 2 : 3;

        if (relativeY <= 28) {
            double[] percentages = menu.getWallPercentages();

            Component material = switch (horizontalSlice) {
                case 1 -> Component.translatable("menu.essenceofminecraft.blast_core.percentage.leftover");
                case 2 -> ModBlocks.NETHER_BLAST_BRICKS.get().getName();
                default -> ModBlocks.OBSIDIAN_BLAST_BRICKS.get().getName();
            };
            Component tooltip = Component.translatable("menu.essenceofminecraft.blast_core.percentage",
                    PERCENTAGE_FORMAT.format(percentages[horizontalSlice - 1]), material);

            ModMenus.renderTooltipSmart(graphics, mouseX, mouseY, tooltip);
        } else if (relativeY <= 45) {
            switch (horizontalSlice) {
                case 1 ->
                        ModMenus.renderTooltipSmart(graphics, mouseX, mouseY, pluralTranslatable("menu.essenceofminecraft.blast_core.stacks", menu.getConcurrentStacks()),
                                Component.translatable("menu.essenceofminecraft.blast_core.stacks.hint"));
                case 2 ->
                        ModMenus.renderTooltipSmart(graphics, mouseX, mouseY, Component.translatable("menu.essenceofminecraft.blast_core.speed",
                                PERCENTAGE_FORMAT.format(menu.getSmeltingSpeed())), Component.translatable("menu.essenceofminecraft.blast_core.speed.hint"));
                default ->
                        ModMenus.renderTooltipSmart(graphics, mouseX, mouseY, Component.translatable("menu.essenceofminecraft.blast_core.efficiency",
                                PERCENTAGE_FORMAT.format(menu.getFuelEfficiency())), Component.translatable("menu.essenceofminecraft.blast_core.efficiency.hint"));
            }
        }
    }

    private Component getErrorComponent(BlastCoreBlockEntity.ChamberError error) {
        return switch (error) {
            case CHAMBER_NOT_ENCLOSED -> error.component(ModConfig.Crafting.BlastFurnace.MAX_CHAMBER_VOLUME.getAsInt());
            case CHAMBER_TOO_SMALL -> error.component(ModConfig.Crafting.BlastFurnace.MIN_CHAMBER_VOLUME.getAsInt());
            case WALL_INVALID -> {
                List<Block> allowedWallBlocks = getAllowedWallBlocks();
                int index = (int) ((System.currentTimeMillis() / 1000) % allowedWallBlocks.size());
                yield error.component(allowedWallBlocks.get(index).getName());
            }
            case TOO_MANY_PARTIAL_WALL_BLOCKS -> {
                double maxPartial = BlastCoreBlockEntity.MAX_ALLOWED_PARTIAL_WALL_BLOCK_PERCENTAGE * 100D;
                yield error.component(PERCENTAGE_FORMAT.format(maxPartial), PERCENTAGE_FORMAT.format(
                        100D - maxPartial));
            }
            default -> error.component();
        };
    }

    private void renderFuelBar(GuiGraphicsExtractor graphics) {
        int barHeight = Math.min(FUEL_BAR_HEIGHT, ModUtils.intRound(menu.getBarProgress() * FUEL_BAR_HEIGHT));
        if (barHeight <= 0) return;
        int cutoff = FUEL_BAR_HEIGHT - barHeight;
        graphics.blit(
                GuiPipeline.TEXTURED,
                FUEL_BAR,
                leftPos + FUEL_BAR_ORIGIN[0],
                topPos + FUEL_BAR_ORIGIN[1] + cutoff,
                0.0F,
                (float) cutoff,
                FUEL_BAR_WIDTH,
                barHeight,
                FUEL_BAR_WIDTH,
                FUEL_BAR_HEIGHT
        );
    }


    private void renderButtonTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (!ModMenus.isWithinWidget(button, mouseX, mouseY)) return;

        Component firstLine;
        Component errorLine = null;

        if (menu.getBlastingState() == BlastCoreBlockEntity.BlastingState.IDLE) {
            BlastCoreBlockEntity.BlastingStartError error = menu.getBlastStartErrorState();
            boolean valid = error.isValid();
            firstLine = Component.translatable(valid ?
                    "menu.essenceofminecraft.blast_core.button.start" :
                    "menu.essenceofminecraft.blast_core.button.error");
            if (!valid) {
                errorLine = error.component();
            }
        } else {
            firstLine = Component.translatable("menu.essenceofminecraft.blast_core.button.abort");
        }

        if (errorLine == null) {
            ModMenus.renderTooltipSmart(graphics, mouseX, mouseY, firstLine);
        } else {
            ModMenus.renderTooltipSmart(graphics, mouseX, mouseY, firstLine, errorLine);
        }
    }


    private void renderHeavyCoreIndicator(GuiGraphicsExtractor graphics) {
        if (!menu.hasHeavyCore()) return;
        graphics.blit(
                GuiPipeline.TEXTURED,
                HEAVY_CORE_INDICATOR,
                leftPos + HEAVY_CORE_INDICATOR_ORIGIN[0],
                topPos + HEAVY_CORE_INDICATOR_ORIGIN[1],
                0.0F,
                0.0F,
                HEAVY_CORE_INDICATOR_SIDE,
                HEAVY_CORE_INDICATOR_SIDE,
                HEAVY_CORE_INDICATOR_SIDE,
                HEAVY_CORE_INDICATOR_SIDE
        );
    }

    private void renderSuperheatBar(GuiGraphicsExtractor graphics) {
        if (menu.getSuperheatError().isValid()) {
            int barLength = Math.clamp(ModUtils.intRound(
                    menu.getSuperheatBarProgress() * SUPERHEAT_BAR_WIDTH), 0, SUPERHEAT_BAR_WIDTH);
            if (barLength <= 0) return;
            graphics.blit(
                    GuiPipeline.TEXTURED,
                    SUPERHEAT_BAR,
                    leftPos + SUPERHEAT_BAR_ORIGIN[0],
                    topPos + SUPERHEAT_BAR_ORIGIN[1],
                    0.0F,
                    0.0F,
                    barLength,
                    SUPERHEAT_BAR_HEIGHT,
                    SUPERHEAT_BAR_WIDTH,
                    SUPERHEAT_BAR_HEIGHT
            );
        } else {
            graphics.blit(
                    GuiPipeline.TEXTURED,
                    SUPERHEAT_BAR_DISABLED,
                    leftPos + SUPERHEAT_BAR_ORIGIN[0],
                    topPos + SUPERHEAT_BAR_ORIGIN[1],
                    0.0F,
                    0.0F,
                    SUPERHEAT_BAR_WIDTH,
                    SUPERHEAT_BAR_HEIGHT,
                    SUPERHEAT_BAR_WIDTH,
                    SUPERHEAT_BAR_HEIGHT
            );
        }
    }

    private void renderHeavyCoreIndicatorTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (!ModMenus.isWithinBox(leftPos, topPos, mouseX, mouseY, HEAVY_CORE_INDICATOR_ORIGIN,
                HEAVY_CORE_INDICATOR_SIDE, HEAVY_CORE_INDICATOR_SIDE)) {
            return;
        }
        String key = menu.hasHeavyCore() ? "present" : "not_present";
        Component firstLine = Component.translatable("menu.essenceofminecraft.blast_core.heavy_core." + key);
        Component secondLine = Component.translatable("menu.essenceofminecraft.blast_core.heavy_core.hint");
        ModMenus.renderTooltipSmart(graphics, mouseX, mouseY, firstLine, secondLine);
    }

    private void renderSuperheatBarTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (!ModMenus.isWithinBox(leftPos, topPos, mouseX, mouseY, SUPERHEAT_BAR_ORIGIN,
                SUPERHEAT_BAR_WIDTH, SUPERHEAT_BAR_HEIGHT)) {
            return;
        }
        Component firstLine;
        if (menu.isSuperheated()) {
            firstLine = Component.translatable("menu.essenceofminecraft.blast_core.superheat.active");
        } else {
            firstLine = menu.getSuperheatError()
                    .component(
                            ModConfig.Crafting.BlastFurnace.SUPERHEAT_MIN_VOLUME.getAsInt() - menu.getChamberVolume());
        }
        Component secondLine = Component.translatable("menu.essenceofminecraft.blast_core.superheat.hint",
                PERCENTAGE_FORMAT.format(ModConfig.Crafting.BlastFurnace.SUPERHEAT_SPEED.getAsDouble()));
        ModMenus.renderTooltipSmart(graphics, mouseX, mouseY, firstLine, secondLine);
    }

    private void pressButton() {
        menu.clickMenuButton(ModUtils.MC.getPlayer(), -1);
        Minecraft.getInstance().gameMode.handleInventoryButtonClick(this.menu.containerId, -1);
    }


    @Override
    protected void init() {
        super.init();
        this.button = new ImageButton(this.leftPos + 61, this.topPos + 126, 54, 11, BUTTON_SPRITES, b -> pressButton());
        addRenderableWidget(button);
    }


    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();
        renderLeftBoxTooltip(graphics, mouseX, mouseY);
        renderRightBoxTooltip(graphics, mouseX, mouseY);
        renderButtonTooltip(graphics, mouseX, mouseY);
        renderHeavyCoreIndicatorTooltip(graphics, mouseX, mouseY);
        renderSuperheatBarTooltip(graphics, mouseX, mouseY);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double deltaX, double deltaY) {
        if (deltaY != 0 && isWithinLeftInfoBox((int) x, (int) y)) {
            int oldIndex = itemListAnchorIndex;
            if (deltaY > 0) {
                itemListAnchorIndex = Math.max(0, itemListAnchorIndex - 1);
            } else {
                itemListAnchorIndex = Math.clamp(itemListAnchorIndex + 1, 0,
                        Math.max(0, menu.getItemCounts().size() - ITEM_DISPLAY_COUNT));
            }
            return oldIndex != itemListAnchorIndex;
        }
        return super.mouseScrolled(x, y, deltaX, deltaY);
    }

    @Override
    public boolean isInGameUi() {
        return true;
    }
}
