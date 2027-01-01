package net.plat12.essenceofminecraft.gui;

import com.ibm.icu.impl.Pair;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.plat12.essenceofminecraft.gui.menu.*;
import net.plat12.essenceofminecraft.util.ModUtils;

import java.util.List;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.MOD_ID;
import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;
import static net.plat12.essenceofminecraft.util.ModUtils.addParagraphs;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, MOD_ID);
    public static final int[] DEV_RESOLUTION = new int[]{1920, 1080};
    public static final int DEV_GUI_SCALE = 3;
    public static final int[] DEV_GUI_RESOLUTION = new int[]{
            DEV_RESOLUTION[0] / DEV_GUI_SCALE, DEV_RESOLUTION[1] / DEV_GUI_SCALE};
    public static final int HOTBAR_SLOT_COUNT = 9;
    public static final int PLAYER_INVENTORY_ROW_COUNT = 3;
    public static final int PLAYER_INVENTORY_COLUMN_COUNT = 9;
    public static final int INVENTORY_Y = 154;
    public static final int HOTBAR_Y = 212;
    private static final int PLAYER_INVENTORY_SLOT_COUNT = PLAYER_INVENTORY_COLUMN_COUNT * PLAYER_INVENTORY_ROW_COUNT;
    public static final int VANILLA_SLOT_COUNT = HOTBAR_SLOT_COUNT + PLAYER_INVENTORY_SLOT_COUNT;

    public static Identifier guiIdentifier(String path) {
        return modIdentifier("textures/gui/" + path + ".png");
    }

    public static Identifier slotIdentifier(String path) {
        return modIdentifier("container/slot/" + path);
    }

    public static Pair<Integer, Integer> getScreenConsistentPosition(int posX, int posY, int elementWidth, int elementHeight, Screen screen) {
        int centerX = (screen.width - elementWidth) / 2;
        int centerY = (screen.height - elementHeight) / 2;

        int devCenterX = (DEV_GUI_RESOLUTION[0] - elementWidth) / 2;
        int devCenterY = (DEV_GUI_RESOLUTION[1] - elementHeight) / 2;
        int offsetX = posX / DEV_GUI_SCALE - devCenterX;
        int offsetY = posY / DEV_GUI_SCALE - devCenterY;

        return Pair.of(centerX + offsetX, centerY + offsetY);
    }

    public static boolean isWithinWidget(AbstractWidget widget, double mouseX, double mouseY) {
        int minX = widget.getX();
        int maxX = minX + widget.getWidth();
        int minY = widget.getY();
        int maxY = minY + widget.getHeight();
        return mouseX >= minX && mouseX <= maxX && mouseY >= minY && mouseY <= maxY;
    }

    public static ClientTooltipComponent clientTooltipComponent(Component component) {
        return ClientTooltipComponent.create(component.getVisualOrderText());
    }


    public static void drawItem(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y, int side) {
        float scale = side / 16.0F;

        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(scale, scale);

        graphics.item(stack, 0, 0);

        graphics.pose().popMatrix();
    }
    public static final DeferredHolder<MenuType<?>, MenuType<CaskMenu>> CASK_MENU =
            MENUS.register("cask_menu", () -> new MenuType<>(CaskMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static void renderTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY, Component... lines) {
        renderTooltip(graphics, mouseX, mouseY, List.of(lines));
    }

    public static void renderTooltipSmart(GuiGraphicsExtractor graphics, int mouseX, int mouseY, List<Component> lines) {
        renderTooltip(graphics, mouseX, mouseY, addParagraphs(ChatFormatting.WHITE,
                lines.stream().map(Component::getString).toArray(String[]::new)));
    }

    public static void renderTooltipSmart(GuiGraphicsExtractor graphics, int mouseX, int mouseY, Component... lines) {
        renderTooltipSmart(graphics, mouseX, mouseY, List.of(lines));
    }


    public static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }

    public static boolean isWithinBox(int leftPos, int topPos, int mouseX, int mouseY, int[] origin, int width, int height) {
        int minX = origin[0] + leftPos;
        int minY = origin[1] + topPos;
        return mouseX >= minX && mouseX <= minX + width - 1 && mouseY >= minY && mouseY <= minY + height - 1;
    }
    public static final DeferredHolder<MenuType<?>, MenuType<CustomEnchantingMenu>> CUSTOM_ENCHANTING_TABLE_MENU =
            MENUS.register("custom_enchanting_table_menu",
                    () -> IMenuTypeExtension.create(CustomEnchantingMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<CustomAnvilMenu>> CUSTOM_ANVIL_MENU =
            MENUS.register("custom_anvil_menu", () -> IMenuTypeExtension.create(CustomAnvilMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<BlastCrucibleMenu>> BLAST_CRUCIBLE_MENU =
            MENUS.register("blast_crucible_menu", () -> IMenuTypeExtension.create(BlastCrucibleMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<BlastCoreMenu>> BLAST_CORE_MENU =
            MENUS.register("blast_core_menu", () -> IMenuTypeExtension.create(BlastCoreMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<FletchingMenu>> FLETCHING_MENU =
            MENUS.register("fletching_menu", () -> new MenuType<>(FletchingMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static void renderTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY, List<Component> lines) {
        graphics.tooltip(ModUtils.MC.get().font,
                lines.stream().map(ModMenus::clientTooltipComponent).toList(),
                mouseX,
                mouseY,
                DefaultTooltipPositioner.INSTANCE,
                null,
                1
        );
    }

    public static void renderTextWithBackground(GuiGraphicsExtractor graphics, Component text, int x, int y, Identifier background,
                                                  int backgroundWidth, int color, int horizontalPadding, int verticalPadding) {
        Font font = Minecraft.getInstance().font;
        int textWidth = font.width(text);
        int textHeight = 9;


        int totalBackgroundWidth = textWidth + (horizontalPadding * 2);
        int totalBackgroundHeight = textHeight + (verticalPadding * 2);

        int fullTiles = totalBackgroundWidth / backgroundWidth;
        int remainder = totalBackgroundWidth % backgroundWidth;


        for (int i = 0; i < fullTiles; i++) {
            graphics.blit(
                    GuiPipeline.TEXTURED,
                    background,
                    x - horizontalPadding + (i * backgroundWidth),
                    y - verticalPadding,
                    0.0F,
                    0.0F,
                    backgroundWidth,
                    totalBackgroundHeight,
                    backgroundWidth,
                    totalBackgroundHeight
            );
        }

        if (remainder > 0) {
            graphics.blit(
                    GuiPipeline.TEXTURED,
                    background,
                    x - horizontalPadding + (fullTiles * backgroundWidth),
                    y - verticalPadding,
                    0.0F,
                    0.0F,
                    remainder,
                    totalBackgroundHeight,
                    remainder,
                    totalBackgroundHeight,
                    backgroundWidth,
                    totalBackgroundHeight
            );
        }

        graphics.text(font, text, x, y, color, true);
    }


}
