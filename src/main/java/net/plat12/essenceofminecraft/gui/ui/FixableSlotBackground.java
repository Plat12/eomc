package net.plat12.essenceofminecraft.gui.ui;

import net.minecraft.client.gui.screens.inventory.CyclingSlotBackground;
import net.minecraft.resources.Identifier;

import java.util.List;


public class FixableSlotBackground extends CyclingSlotBackground {
    private boolean isCyclingEnabled = true;
    private List<Identifier> icons = List.of();
    private int fixedIconIndex = 0;

    public FixableSlotBackground(int slotIndex) {
        super(slotIndex);
    }

    @Override
    public void tick(List<Identifier> icons) {
        if (!this.icons.equals(icons)) {
            this.icons = icons;
            if (isCyclingEnabled || fixedIconIndex >= icons.size()) {
                fixedIconIndex = 0;
            }
        }

        if (isCyclingEnabled) {
            super.tick(icons);
        } else {
            super.tick(List.of(icons.get(fixedIconIndex)));
        }
    }

    public void setFixedIconIndex(int index) {
        if (!this.icons.isEmpty()) {
            this.fixedIconIndex = Math.max(0, Math.min(index, this.icons.size() - 1));
            this.isCyclingEnabled = false;
        }
    }

    public void enableCycling() {
        this.isCyclingEnabled = true;
    }

    public int getCurrentIconIndex() {
        return this.fixedIconIndex;
    }

    public boolean isCyclingEnabled() {
        return this.isCyclingEnabled;
    }
}
