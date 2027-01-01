package net.plat12.essenceofminecraft.util.misc;

import net.minecraft.util.StringRepresentable;

public interface AutoStringRepresentable extends StringRepresentable {
    String name();

    @Override
    default String getSerializedName() {
        return name().toLowerCase();
    }
}
