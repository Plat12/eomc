package net.plat12.essenceofminecraft.gui.screen;

import com.ibm.icu.impl.Pair;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CyclingSlotBackground;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.plat12.essenceofminecraft.gui.ModMenus;
import net.plat12.essenceofminecraft.gui.menu.CaskMenu;
import net.plat12.essenceofminecraft.gui.ui.FixableSlotBackground;
import net.plat12.essenceofminecraft.item.ModItems;

import java.util.List;
import java.util.Set;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.MOD_ID;
import static net.plat12.essenceofminecraft.gui.ModMenus.guiIdentifier;
import static net.plat12.essenceofminecraft.gui.ModMenus.slotIdentifier;
import static net.plat12.essenceofminecraft.gui.menu.CaskMenu.BUTTON_ID;

public class CaskScreen extends AbstractContainerScreen<CaskMenu> {
    public static final Identifier BACKGROUND_TEXTURE = guiIdentifier("cask_ui");
    public static final Identifier BUTTON_TEXTURE_ENABLED = Identifier.fromNamespaceAndPath(MOD_ID, "cask_button_enabled");
    public static final Identifier BUTTON_TEXTURE_ENABLED_FOCUSED = Identifier.fromNamespaceAndPath(MOD_ID, "cask_button_enabled_focused");
    public static final Identifier BUTTON_TEXTURE_DISABLED = Identifier.fromNamespaceAndPath(MOD_ID, "cask_button_disabled");
    public static final List<Identifier> INGREDIENT_SLOT_TEXTURES = List.of(
            slotIdentifier("slot_grapes"),
            slotIdentifier("slot_sweet_berries"),
            slotIdentifier("slot_apple"),
            slotIdentifier("slot_melon_slice"),
            slotIdentifier("slot_glow_berries"),
            slotIdentifier("slot_wanderberries"),
            slotIdentifier("slot_honey")

    );

    public static final List<Set<Item>> INDEXED_INGREDIENTS = List.of(
            Set.of(ModItems.GRAPES.get()),
            Set.of(Items.SWEET_BERRIES),
            Set.of(Items.APPLE, Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE),
            Set.of(Items.MELON_SLICE),
            Set.of(Items.GLOW_BERRIES),
            Set.of(ModItems.WANDERBERRIES.get()),
            Set.of(Items.HONEY_BLOCK)
    );

    public static final List<Identifier> ADDITIVE_SLOT_TEXTURES = List.of(
            slotIdentifier("slot_flower"),
            slotIdentifier("slot_mushroom")
    );
    public static final WidgetSprites BUTTON_SPRITES = new
            WidgetSprites(BUTTON_TEXTURE_ENABLED, BUTTON_TEXTURE_DISABLED, BUTTON_TEXTURE_ENABLED_FOCUSED);
    public FixableSlotBackground ingredientSlot1 = new FixableSlotBackground(0);
    public FixableSlotBackground ingredientSlot2 = new FixableSlotBackground(1);
    public FixableSlotBackground ingredientSlot3 = new FixableSlotBackground(2);
    public FixableSlotBackground ingredientSlot4 = new FixableSlotBackground(3);
    public CyclingSlotBackground additiveSlot1 = new CyclingSlotBackground(4);
    public CyclingSlotBackground additiveSlot2 = new CyclingSlotBackground(5);
    public CyclingSlotBackground additiveSlot3 = new CyclingSlotBackground(6);
    public CyclingSlotBackground additiveSlot4 = new CyclingSlotBackground(7);
    private ImageButton button;

    public CaskScreen(CaskMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 176, 168);

    }

    @Override
    protected void init() {
        super.init();
        Pair<Integer, Integer> buttonPos = ModMenus.getScreenConsistentPosition(1119, 369, 20, 20, this);
        this.button = new ImageButton(buttonPos.first, buttonPos.second, 20, 20, BUTTON_SPRITES, this::onPress);
        button.setTooltip(Tooltip.create(Component.translatable("menu.essenceofminecraft.cask.button_hovertext")));
        addRenderableWidget(button);
    }


    private void onPress(Button button) {
        Minecraft.getInstance().gameMode.handleInventoryButtonClick(this.menu.containerId, BUTTON_ID);
    }


    private int getSlotTextureIndex(Item item) {
        for (int i = 0; i < INDEXED_INGREDIENTS.size(); i++) {
            if (INDEXED_INGREDIENTS.get(i).contains(item)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        Item menuIngredient = this.menu.getIngredient();
        if (menuIngredient != null) {
            int index = getSlotTextureIndex(menuIngredient);
            if (index != -1) {
                ingredientSlot1.setFixedIconIndex(index);
                ingredientSlot2.setFixedIconIndex(index);
                ingredientSlot3.setFixedIconIndex(index);
                ingredientSlot4.setFixedIconIndex(index);
            }
        } else {
            ingredientSlot1.enableCycling();
            ingredientSlot2.enableCycling();
            ingredientSlot3.enableCycling();
            ingredientSlot4.enableCycling();
        }
        ingredientSlot1.tick(INGREDIENT_SLOT_TEXTURES);
        ingredientSlot2.tick(INGREDIENT_SLOT_TEXTURES);
        ingredientSlot3.tick(INGREDIENT_SLOT_TEXTURES);
        ingredientSlot4.tick(INGREDIENT_SLOT_TEXTURES);
        additiveSlot1.tick(ADDITIVE_SLOT_TEXTURES);
        additiveSlot2.tick(ADDITIVE_SLOT_TEXTURES);
        additiveSlot3.tick(ADDITIVE_SLOT_TEXTURES);
        additiveSlot4.tick(ADDITIVE_SLOT_TEXTURES);
    }


    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        graphics.blit(GuiPipeline.TEXTURED, BACKGROUND_TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
        this.button.active = this.menu.canSeal();
        this.button.extractRenderState(graphics);
        Pair<Integer, Integer> slotPos = ModMenus.getScreenConsistentPosition(696, 288, 16, 16, this);
        int slotX = slotPos.first;
        int slotY = slotPos.second;
        ingredientSlot1.extractRenderState(this.menu, graphics, slotX, slotY);
        ingredientSlot2.extractRenderState(this.menu, graphics, slotX, slotY);
        ingredientSlot3.extractRenderState(this.menu, graphics, slotX, slotY);
        ingredientSlot4.extractRenderState(this.menu, graphics, slotX, slotY);
        additiveSlot1.extractRenderState(this.menu, graphics, slotX, slotY);
        additiveSlot2.extractRenderState(this.menu, graphics, slotX, slotY);
        additiveSlot3.extractRenderState(this.menu, graphics, slotX, slotY);
        additiveSlot4.extractRenderState(this.menu, graphics, slotX, slotY);

    }

    @Override
    public boolean isInGameUi() {
        return true;
    }


}
