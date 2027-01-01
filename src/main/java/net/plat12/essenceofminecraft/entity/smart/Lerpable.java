package net.plat12.essenceofminecraft.entity.smart;

import net.minecraft.util.Mth;

public record Lerpable(double lowest, double highest) {

    public double getValueAt(double progress) {
        return Mth.lerp(progress, lowest, highest);
    }
}
