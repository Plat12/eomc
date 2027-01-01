package net.plat12.essenceofminecraft.data.gen.config;


import com.electronwill.nightconfig.core.EnumGetMethod;
import net.neoforged.neoforge.common.ModConfigSpec.*;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;

import static net.plat12.essenceofminecraft.data.gen.config.ModConfig.BUILDER;

public class ConfigBuilder {
    public static final String TITLE_KEY = EssenceOfMinecraft.MOD_ID + ".configuration.%s";
    public static final String COMMENT_KEY = TITLE_KEY + ".tooltip";
    public static final String BUTTON_KEY = TITLE_KEY + ".button";


    public static final Map<String, String> CONFIG_TRANSLATIONS = new HashMap<>();

    public static void registerCategory(String id, String title, String comment) {
        CONFIG_TRANSLATIONS.put(TITLE_KEY.formatted(id), title);
        CONFIG_TRANSLATIONS.put(BUTTON_KEY.formatted(id), title);
        CONFIG_TRANSLATIONS.put(COMMENT_KEY.formatted(id), fixPeriod(comment));
    }

    private static String fixPeriod(String comment) {
        char lastChar = comment.charAt(comment.length() - 1);
        if (lastChar != '.' && lastChar != '!' && lastChar != '?') {
            comment += ".";
        }
        return comment;
    }

    public static <T> T config(String id, String name, String comment, RestartType restartType,
                               Function<Builder, T> definition) {

        String titleKey = TITLE_KEY.formatted(id);
        CONFIG_TRANSLATIONS.put(titleKey, name);
        comment = fixPeriod(comment);
        CONFIG_TRANSLATIONS.put(COMMENT_KEY.formatted(id), comment);

        BUILDER.translation(titleKey).comment(comment.split("\n"));
        if (restartType == RestartType.GAME) {
            BUILDER.gameRestart();
        } else if (restartType == RestartType.WORLD) {
            BUILDER.worldRestart();
        }
        return definition.apply(BUILDER);
    }

    public static BooleanValue config(String id, String name, String comment, RestartType restartType, boolean defaultValue) {
        return config(id, name, comment, restartType, b -> b.define(id, defaultValue));
    }


    public static IntValue config(String id, String name, String comment, RestartType restartType, int defaultValue, int min, int max) {
        return config(id, name, comment, restartType, b -> b.defineInRange(id, defaultValue, min, max));
    }


    public static LongValue config(String id, String name, String comment, RestartType restartType, long defaultValue, long min, long max) {
        return config(id, name, comment, restartType, b -> b.defineInRange(id, defaultValue, min, max));
    }

    public static DoubleValue config(String id, String name, String comment, RestartType restartType, double defaultValue, double min, double max) {
        return config(id, name, comment, restartType, b -> b.defineInRange(id, defaultValue, min, max));
    }


    @SafeVarargs
    public static <T extends Enum<T>> EnumValue<T> config(String id, String name, String comment, RestartType restartType, T defaultValue, Class<T> clazz, T... invalidValues) {
        Predicate<Object> validator = switch (invalidValues.length) {
            case 0 -> Objects::nonNull;
            case 1 -> obj -> obj != null && obj != invalidValues[0];
            default -> obj -> {
                for (T invalidValue : invalidValues) {
                    if (obj == invalidValue) {
                        return false;
                    }
                }
                return obj != null;
            };
        };

        return config(id, name, comment, restartType, b ->
                b.defineEnum(id, () -> defaultValue, EnumGetMethod.ORDINAL_OR_NAME_IGNORECASE, validator, clazz));
    }


}
