package net.plat12.essenceofminecraft.data.gen.config;

import net.neoforged.neoforge.common.ModConfigSpec.*;

public class ConfigCategory {

    private final String id;

    private ConfigCategory(String parentId, String id, String name, String comment) {
        this.id = (parentId == null || parentId.isBlank() ? "" : parentId + ".") + id;
        ConfigBuilder.registerCategory(id, name, comment);
    }

    public ConfigCategory(ConfigCategory parent, String id, String name, String comment) {
        this(parent.id, id, name, comment);
    }

    public ConfigCategory(String id, String name, String comment) {
        this("", id, name, comment);
    }


    private String id(String id) {
        return this.id + "." + id;
    }

    public BooleanValue config(String id, String name, String comment, RestartType restartType, boolean defaultValue) {
        return ConfigBuilder.config(id(id), name, comment, restartType, defaultValue);
    }

    public IntValue config(String id, String name, String comment, RestartType restartType, int defaultValue, int min, int max) {
        return ConfigBuilder.config(id(id), name, comment, restartType, defaultValue, min, max);
    }

    public LongValue config(String id, String name, String comment, RestartType restartType, long defaultValue, long min, long max) {
        return ConfigBuilder.config(id(id), name, comment, restartType, defaultValue, min, max);
    }

    public DoubleValue config(String id, String name, String comment, RestartType restartType, double defaultValue, double min, double max) {
        return ConfigBuilder.config(id(id), name, comment, restartType, defaultValue, min, max);
    }

    @SafeVarargs
    public final <T extends Enum<T>> EnumValue<T> config(String id, String name, String comment, RestartType restartType, T defaultValue, Class<T> clazz, T... invalidValues) {
        return ConfigBuilder.config(id(id), name, comment, restartType, defaultValue, clazz, invalidValues);
    }
}
