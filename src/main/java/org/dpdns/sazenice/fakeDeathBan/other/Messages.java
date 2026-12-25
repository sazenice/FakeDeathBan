package org.dpdns.sazenice.fakeDeathBan.other;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;
import org.dpdns.sazenice.fakeDeathBan.FakeDeathBan;
import org.dpdns.sazenice.fakeDeathBan.global.Config;

import java.io.File;

public class Messages {

    // Language configuration and the legacy ampersand parser used by the lang files
    private static FileConfiguration configuration;
    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacyAmpersand();

    // Setup function called from plugin main class
    public static void setup(Plugin pl) {
        // Language file
        File file = new File(pl.getDataFolder(), "lang/" + Config.getString("language") + ".yml");

        // If the file doesn't exist, save it
        if (!file.exists()) {
            pl.saveResource("lang/" + Config.get("language") + ".yml", true);
            FakeDeathBan.sendDebug("Language file " + Config.get("language") + " doesn't exist.");
        }

        // Save the configuration as the loaded language
        configuration = YamlConfiguration.loadConfiguration(file);

        FakeDeathBan.sendDebug("Successfully loaded language " + Config.get("language"));
    }

    // Get message function called from plugin classes; returns a parsed Adventure Component
    public static Component getMessage(String path, Object... args) {
        // Get the accessed language value
        String msg = configuration.getString(path);

        // If it doesn't exist, print error and return
        if (msg == null) {
            FakeDeathBan.sendMessage(Component.text("Missing path: ", NamedTextColor.DARK_RED)
                    .append(Component.text(path).decorate(TextDecoration.BOLD)));
            return Component.text("<- Missing Resource ->", NamedTextColor.DARK_RED);
        }

        // Format (e.g. getMessage(leaveMessage, playerName) -> Player <playerName> left the game)
        // Component arguments are reduced to plain text so they can be inserted into the format string
        Object[] plainArgs = new Object[args.length];
        for (int i = 0; i < args.length; i++) {
            plainArgs[i] = args[i] instanceof Component component
                    ? PlainTextComponentSerializer.plainText().serialize(component)
                    : args[i];
        }
        msg = String.format(msg, plainArgs);

        // Parse the legacy & color codes from the language file into a Component
        return LEGACY.deserialize(msg);
    }

    // Message with a fallback color for unstyled text
    public static Component colored(NamedTextColor color, String path, Object... args) {
        return getMessage(path, args).colorIfAbsent(color);
    }

    // Message with the plugin prefix and a fallback color
    public static Component prefixed(NamedTextColor color, String path, Object... args) {
        return FakeDeathBan.prefix.append(colored(color, path, args));
    }

    // Plain-text variant for places that only need the message text (title matching, etc.)
    @SuppressWarnings("unused")
    public static String getPlain(String path, Object... args) {
        return PlainTextComponentSerializer.plainText().serialize(getMessage(path, args));
    }
}
