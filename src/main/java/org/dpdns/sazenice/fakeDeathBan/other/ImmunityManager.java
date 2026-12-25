package org.dpdns.sazenice.fakeDeathBan.other;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.permissions.PermissionAttachment;
import org.dpdns.sazenice.fakeDeathBan.FakeDeathBan;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class ImmunityManager {

    // Immunity types list (deathban, freeze, move,...)
    public static final String[] IMMUNITY_TYPES = {"deathban", "freeze", "move", "joinquit", "immortality"};

    // Plugin instance, folder definition, files definition, attachments defintion
    private final FakeDeathBan plugin;
    private final File folder;
    private final Map<String, YamlConfiguration> files = new HashMap<>();
    private final Map<UUID, Map<String, PermissionAttachment>> attachments = new HashMap<>();

    public ImmunityManager(FakeDeathBan plugin) {
        // Set plugin
        this.plugin = plugin;
        // Get the folder "immunity"
        this.folder = new File(plugin.getDataFolder(), "immunity");
        // If it doesn't exist, make it
        if (!folder.exists()) {
            if (folder.mkdirs()){
                FakeDeathBan.sendDebug("Created folder immunity");
            }
        }
        // Add a YAML configuration inside the folder for every immunity type
        for (String type : IMMUNITY_TYPES) {
            files.put(type, YamlConfiguration.loadConfiguration(new File(folder, type + ".yml")));
        }
    }

    // Function to check if a player has immunity
    public boolean hasImmunity(Player player, String type) {
        UUID uuid = player.getUniqueId();
        YamlConfiguration data = files.get(type);
        if (data == null) return false;
        return data.getStringList("immune").contains(uuid.toString());
    }

    // Function to set immunity to a player
    public void setImmunity(Player player, String type, boolean value) {
        UUID uuid = player.getUniqueId();
        YamlConfiguration data = files.get(type);
        if (data == null) return;
        List<String> list = new ArrayList<>(data.getStringList("immune"));
        if (value) {
            if (!list.contains(uuid.toString())) list.add(uuid.toString());
        } else {
            list.remove(uuid.toString());
        }
        data.set("immune", list);
        save(type);
    }

    // Function to apply immunities to a player
    public void applyImmunities(Player player) {
        removeAttachments(player);
        for (String type : IMMUNITY_TYPES) {
            String node = "fakedeathban.bypass." + type;
            if (hasImmunity(player, type) && !player.hasPermission(node)) {
                attach(player, node);
            }
        }
    }

    // Function to remove permission attachments from a player
    public void removeAttachments(Player player) {
        UUID uuid = player.getUniqueId();
        Map<String, PermissionAttachment> map = attachments.remove(uuid);
        if (map == null) return;
        for (PermissionAttachment attachment : map.values()) {
            player.removeAttachment(attachment);
        }
    }

    // Function to remove ALL permission attachments
    public void removeAllAttachments() {
        for (UUID uuid : new ArrayList<>(attachments.keySet())) {
            Player player;
            if (Bukkit.getPlayer(uuid) == null){
                player = Bukkit.getOfflinePlayer(uuid).getPlayer();
            }else{
                player = Bukkit.getPlayer(uuid);
            }
            if(player == null) continue;
            removeAttachments(player);
        }
    }

    // Function to add permission attachments to a player
    private void attach(Player player, String node) {
        PermissionAttachment attachment = player.addAttachment(plugin);
        attachment.setPermission(node, true);
        attachments.computeIfAbsent(player.getUniqueId(), k -> new HashMap<>()).put(node, attachment);
    }

    // Function to save permission files
    private void save(String type) {
        YamlConfiguration data = files.get(type);
        if (data == null) return;
        try {
            data.save(new File(folder, type + ".yml"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
