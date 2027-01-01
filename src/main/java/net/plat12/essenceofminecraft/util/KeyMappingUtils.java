package net.plat12.essenceofminecraft.util;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyModifier;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.mojang.blaze3d.platform.InputConstants.KEY_LALT;
import static net.minecraft.client.KeyMapping.Category.INVENTORY;
import static net.neoforged.neoforge.client.settings.KeyConflictContext.IN_GAME;
import static net.neoforged.neoforge.client.settings.KeyModifier.NONE;
import static net.neoforged.neoforge.client.settings.KeyModifier.SHIFT;
import static net.plat12.essenceofminecraft.EssenceOfMinecraft.MOD_ID;

public class KeyMappingUtils {
    public static final KeyMapping CYCLE_HOTBAR_SLOT = keyMapping(
            "cycle_hotbar_slot",
            IN_GAME,
            KEY_LALT,
            INVENTORY);
    public static final KeyMapping CYCLE_HOTBAR = keyMapping(
            "cycle_hotbar",
            IN_GAME,
            KEY_LALT,
            SHIFT,
            INVENTORY);
    private static final List<Runnable> KEY_CHECKS = new ArrayList<>();

    public static String id(String id) {
        return "key." + MOD_ID + "." + id;
    }


    public static KeyMapping keyMapping(String name, KeyConflictContext context, int defaultKey, KeyModifier modifier, KeyMapping.Category category) {
        return new KeyMapping(id(name), context, modifier, InputConstants.Type.KEYBOARD, defaultKey, category);
    }

    public static KeyMapping keyMapping(String name, KeyConflictContext context, int defaultKey, KeyMapping.Category category) {
        return keyMapping(name, context, defaultKey, NONE, category);
    }

    private static void keyCheck(Runnable... runnable) {
        KEY_CHECKS.addAll(List.of(runnable));
    }


    private static void keyCheck(Runnable runnable, BooleanSupplier condition) {
        KEY_CHECKS.add(() -> {
            if (condition.getAsBoolean()) {
                runnable.run();
            }
        });

    }

    public static void keyChecks() {
        KEY_CHECKS.parallelStream().forEach(Runnable::run);
    }

}
