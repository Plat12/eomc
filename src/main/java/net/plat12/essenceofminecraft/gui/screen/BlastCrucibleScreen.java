package net.plat12.essenceofminecraft.gui.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.plat12.essenceofminecraft.block.entity.entities.blast.BlastCrucibleBlockEntity;
import net.plat12.essenceofminecraft.gui.menu.BlastCrucibleMenu;
import net.plat12.essenceofminecraft.util.ModUtils;

import static net.plat12.essenceofminecraft.gui.ModMenus.guiIdentifier;

public class BlastCrucibleScreen extends SimpleScreen<BlastCrucibleMenu> {
    public static final Identifier PROGRESS_BAR_BG = guiIdentifier("smelt_progress_bar_empty");
    public static final Identifier PROGRESS_BAR = guiIdentifier("smelt_progress_bar_full");
    public static final int BAR_WIDTH = 2;
    public static final int BAR_HEIGHT = 14;


    public BlastCrucibleScreen(BlastCrucibleMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, "blast_crucible_gui");
    }


    @Override
    protected void renderInFrontOfBackgroundBehindTooltip(GuiGraphicsExtractor graphics) {
        double[] smeltingProgress = menu.getSmeltProgress();
        int baseX = 9 + this.leftPos;
        int baseY = 17 + this.topPos;
        for (int slot = 0; slot < BlastCrucibleBlockEntity.INPUT_SIZE; slot++) {
            double progress = smeltingProgress[slot];
            if (progress <= 0) continue;
            int x1 = baseX + 18 * (slot % 4);
            int y1 = baseY + 18 * (slot / 4);
            graphics.blit(GuiPipeline.TEXTURED, PROGRESS_BAR_BG,
                    x1, y1, 0.0F, 0.0F, BAR_WIDTH, BAR_HEIGHT, BAR_WIDTH, BAR_HEIGHT);

            int filledHeight = Math.clamp(ModUtils.intRound(progress * BAR_HEIGHT), 0, BAR_HEIGHT);
            if (filledHeight > 0) {
                int topCutoff = BAR_HEIGHT - filledHeight;
                graphics.blit(
                        GuiPipeline.TEXTURED,
                        PROGRESS_BAR,
                        x1,
                        y1 + topCutoff,
                        0.0F,
                        (float) topCutoff,
                        BAR_WIDTH,
                        filledHeight,
                        BAR_WIDTH,
                        BAR_HEIGHT
                );
            }
        }
    }

}
