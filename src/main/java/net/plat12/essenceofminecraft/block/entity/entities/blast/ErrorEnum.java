package net.plat12.essenceofminecraft.block.entity.entities.blast;

import net.minecraft.network.chat.Component;

import java.util.Locale;

public interface ErrorEnum {

    String name();

    int ordinal();

    String prefix();

    default boolean isValid() {
        return ordinal() == 0;
    }

    default boolean hasComponentWhenValid() {
        return false;
    }

    default Component component(Object... data) {
        return (hasComponentWhenValid() || !isValid()) ? Component.translatable(
                prefix() + name().toLowerCase(Locale.ROOT), data)
                : Component.literal("no problemo");
    }

}
