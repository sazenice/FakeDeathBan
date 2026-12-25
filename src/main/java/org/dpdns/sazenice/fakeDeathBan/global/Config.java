package org.dpdns.sazenice.fakeDeathBan.global;

import org.bukkit.configuration.Configuration;
import org.bukkit.configuration.file.FileConfiguration;
import org.dpdns.sazenice.fakeDeathBan.FakeDeathBan;

import java.util.Collections;
import java.util.List;

public class Config {

    // Config file
    private static FileConfiguration config;
    private static FakeDeathBan pluginInstance;

    // Setup function called from plugin main class
    public static void setup(FakeDeathBan plugin) {
        pluginInstance = plugin;
        // Set the config variable
        config = plugin.getConfig();
        plugin.saveDefaultConfig();
    }

    public static void reload() {
        if (pluginInstance != null) {
            pluginInstance.reloadConfig();
            config = pluginInstance.getConfig();
        }
    }

    public static void save() {
        if (pluginInstance != null) {
            pluginInstance.saveConfig();
        }
    }

    public static FakeDeathBan getPlugin() {
        return pluginInstance;
    }

    public static FileConfiguration getConfig() {
        return config;
    }

    // Boolean getter; falls back to the bundled default
    public static boolean getBool(String path) {
        if (config.isBoolean(path)) return config.getBoolean(path);

        Configuration defaults = defaults(path, "Boolean");
        return defaults != null && defaults.getBoolean(path);
    }

    // Integer getter; falls back to the bundled default
    @SuppressWarnings("unused")
    public static int getInt(String path) {
        if (config.isInt(path)) return config.getInt(path);

        Configuration defaults = defaults(path, "Integer");
        return defaults != null ? defaults.getInt(path) : 0;
    }

    // String getter; falls back to the bundled default
    public static String getString(String path) {
        if (config.isString(path)) return config.getString(path);

        Configuration defaults = defaults(path, "String");
        return defaults != null ? defaults.getString(path, "") : "";
    }

    // String list getter; falls back to the bundled default
    public static List<String> getStringList(String path) {
        if (config != null && config.isList(path)) return config.getStringList(path);
        if (config != null && config.getList(path) != null) return config.getStringList(path);

        Configuration defaults = config != null ? defaults(path, "List") : null;
        return defaults != null ? defaults.getStringList(path) : Collections.emptyList();
    }

    public static boolean getBoolean(String path) {
        return getBool(path);
    }

    public static String get(String path) {
        return getString(path);
    }

    public static void set(String path, Object value) {
        if (config != null) {
            config.set(path, value);
        }
        if (pluginInstance != null) {
            pluginInstance.saveConfig();
        }
    }

    public static void set(String path, Object value, boolean save) {
        if (config != null) {
            config.set(path, value);
        }
        if (save && pluginInstance != null) {
            pluginInstance.saveConfig();
        }
    }

    // Logs the missing value and returns the bundled defaults if they contain the path
    private static Configuration defaults(String path, String type) {
        FakeDeathBan.sendDebug(type + " doesn't exist: " + path);

        Configuration defaults = config.getDefaults();
        if (defaults != null && defaults.contains(path)) {
            return defaults;
        }
        return null;
    }
}
