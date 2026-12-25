package org.dpdns.sazenice.fakeDeathBan;

import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bstats.bukkit.Metrics;
import org.bstats.charts.SimplePie;
import org.bukkit.Bukkit;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.dpdns.sazenice.fakeDeathBan.commands.FDBCommand;
import org.dpdns.sazenice.fakeDeathBan.global.Config;
import org.dpdns.sazenice.fakeDeathBan.global.Shared;
import org.dpdns.sazenice.fakeDeathBan.listeners.*;
import org.dpdns.sazenice.fakeDeathBan.other.AutoComplete;
import org.dpdns.sazenice.fakeDeathBan.other.ImmunityManager;
import org.dpdns.sazenice.fakeDeathBan.other.Messages;
import org.dpdns.sazenice.fakeDeathBan.other.UpdateChecker;

import java.util.ArrayList;
import java.util.List;

public final class FakeDeathBan extends JavaPlugin implements Listener {

    // Console instance
    private static final ConsoleCommandSender console = Bukkit.getConsoleSender();
    // Minimessage instance
    private static final MiniMessage mm = MiniMessage.miniMessage();
    // Plugin prefix and a function to send plugin messages
    public static Component prefix = Component.empty();
    public static void sendMessage(Component message){console.sendMessage(prefix.append(message));}
    public static void sendMessage(String message){sendMessage(Component.text(message));}
    // Debug enabled boolean and function to send debug messages
    private static boolean debugEnabled;

    public static FakeDeathBan plugin;

    public static void sendDebug(Component message){
        if(debugEnabled){
            // Build the debug prefix and message as Components instead of concatenating colors
            console.sendMessage(prefix
                    .append(Component.text(" DEBUG ", NamedTextColor.YELLOW))
                    .append(message.colorIfAbsent(NamedTextColor.WHITE)));
        }
    }
    public static void sendDebug(String message){sendDebug(Component.text(message));}

    // Refresh text stored outside of message lookups (GUI title, prefix and boss bar name)
    public static void refreshLocalizedTitles() {
        prefix = mm.deserialize(Config.getString("prefix"));
        Shared.title = Messages.getMessage("gui.title").color(NamedTextColor.AQUA).decorate(TextDecoration.BOLD);
        immortalityBar.name(Messages.getMessage("commands.immortality.title").color(NamedTextColor.GREEN));
    }

    // Immortality/enabled state and the shared immortality boss bar (name is set once messages are loaded)
    public static boolean isImmortality = false;
    public static boolean isEnabled = true;
    public static BossBar immortalityBar = BossBar.bossBar(
            Component.text("Immortality", NamedTextColor.GREEN), 1f,
            BossBar.Color.GREEN, BossBar.Overlay.PROGRESS);

    // Autocomplete class accessor
    private final AutoComplete autoComplete = new AutoComplete();

    // Deathbanned and frozen list
    public static List<String> deathbanned = new ArrayList<>();
    public static List<String> frozen = new ArrayList<>();

    // Immunity manager accessor
    public ImmunityManager immunityManager;

    // Function to save deathbanned players
    public void saveDeathbanned() {
        getConfig().set("deathbanned", deathbanned);
        saveConfig();
    }

    // Function to save frozen players
    public void saveFrozen() {
        getConfig().set("frozen", frozen);
        saveConfig();
    }

    // *** Main onEnable method ***
    @Override
    public void onEnable() {
        // Save plugin default config (if it doesn't exist) and save language files (if enabled)
        saveDefaultConfig();
        if (!getConfig().getBoolean("custom-language")){
            saveResource("lang/cs_cz.yml", true);
            saveResource("lang/sk_sk.yml", true);
            saveResource("lang/en_us.yml", true);
        }

        // Set debugEnabled boolean
        debugEnabled = this.getConfig().getBoolean("debug");

        // Setup config class
        Config.setup(this);

        // Setup messages class
        Messages.setup(this);

        // Use the translated GUI and boss bar titles
        refreshLocalizedTitles();

        sendDebug("Config and language" + Config.get("language") + " loaded");

        // Initalize deathbanned and frozen lists
        deathbanned = new ArrayList<>(getConfig().getStringList("deathbanned"));
        frozen = new ArrayList<>(getConfig().getStringList("frozen"));

        sendDebug("Initial setup done, loading plugin");
        sendMessage(Messages.getMessage("plugin.enabling"));
        sendDebug("===Loading=== 1/5");

        sendMessage("You are using the development version");

        sendDebug("===Loading=== 2/5");
        // Register event listeners
        registerEvent(new MoveListener(this));
        registerEvent(new JoinQuitListener(this));
        registerEvent(new DeathListener(this));
        registerEvent(new InventoryListener());
        registerEvent(new DamageListener(this));

        sendDebug("Event listeners registered");

        sendDebug("===Loading=== 3/5");
        // Register immunity manager
        immunityManager = new ImmunityManager(this);

        // Register commands
        PluginCommand fdb = getCommand("fdb");
        if (fdb != null) {
            fdb.setTabCompleter(autoComplete);
            fdb.setExecutor(new FDBCommand(this));
        }else{
            throw new RuntimeException("Command not found in plugin.yml!");
        }
        sendDebug("Commands and Immunity manager registered");

        if (getConfig().getBoolean("updates")){
            sendDebug("===Loading=== 4/5");
            // Register update notification
            new UpdateChecker(this).check();

            sendDebug("Update notification registered");
        }else{
            sendDebug("Skipped loading step 4/5");
        }

        if (getConfig().getBoolean("analytics")){
            sendDebug("===Loading=== 5/5");
            // Register bStats
            int pluginId = 32939;
            Metrics metrics = new Metrics(this, pluginId);

            metrics.addCustomChart(new SimplePie("language", () -> switch (getConfig().getString("language")) {
                case "en_us" -> "English (US)";
                case "cs_cz" -> "Czech";
                case "sk_sk" -> "Slovak";
                case null, default -> "Unknown";
            }));
            metrics.addCustomChart(new SimplePie("debug_enabled", () -> getConfig().getBoolean("debug") ? "Debug enabled" : "Debug disabled"));
            sendDebug("bStats registered");
        }else{
            sendDebug("Skipped loading step 5/5");
        }
        sendMessage(Messages.getMessage("plugin.loaded"));

        sendMessage(Messages.getMessage("plugin.support"));
    }

    // onDisable method
    @Override
    public void onDisable() {
        // Remove all immunity permission attachments
        if (immunityManager != null) {
            immunityManager.removeAllAttachments();
        }
        // Send disabling message
        sendMessage(Messages.getMessage("plugin.disabling"));
    }

    // Function to register events
    private void registerEvent(Listener listener){
        sendDebug(Messages.getMessage("plugin.register-listener")
                .append(Component.text(listener.getClass().getSimpleName(), NamedTextColor.YELLOW)));
        Bukkit.getPluginManager().registerEvents(listener, this);
    }
}
