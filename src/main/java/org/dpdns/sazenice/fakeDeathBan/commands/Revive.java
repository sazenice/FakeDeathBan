package org.dpdns.sazenice.fakeDeathBan.commands;

import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.dpdns.sazenice.fakeDeathBan.FakeDeathBan;
import org.dpdns.sazenice.fakeDeathBan.global.Config;
import org.dpdns.sazenice.fakeDeathBan.other.Messages;
import org.jspecify.annotations.NonNull;

public class Revive implements CommandExecutor {

    private final FakeDeathBan plugin;

    public Revive(FakeDeathBan plugin) {
        this.plugin = plugin;
    }

    public void execute(CommandSender sender, String[] args, boolean output){
        // Resolve the configured revive sound once, if one is set
        Sound sound = null;
        String soundString = Config.getString("revive-sound");
        if (soundString != null) {
            NamespacedKey key = NamespacedKey.fromString(soundString);
            if (key != null) {
                sound = Registry.SOUNDS.get(key);
            }
        }

        // Revived players are switched to the gamemode from the config
        GameMode defaultGamemode = getDefaultGameMode();

        // /fdb revive [player...] - with no arguments, revive every online player
        if (args.length == 0) {

            for (Player player : Bukkit.getOnlinePlayers()) {
                String uuidString = player.getUniqueId().toString();

                if (FakeDeathBan.deathbanned.remove(uuidString)) {
                    // Clear the frozen state and restore the gamemode
                    FakeDeathBan.frozen.remove(uuidString);
                    applyGameMode(player, defaultGamemode);
                    // Teleport and reveal only when a player ran the command
                    if (sender instanceof Player executor) {
                        if (sound != null){
                            executor.getWorld().playSound(executor, sound, 1, 1);
                        }
                        player.teleport(executor.getLocation());
                        for (Player onlinePlayer : Bukkit.getOnlinePlayers()){
                            onlinePlayer.showPlayer(plugin, player);
                        }
                    }
                }
            }

            // Persist both lists and report the bulk result
            plugin.saveDeathbanned();
            plugin.saveFrozen();
            if(output) {
                sender.sendMessage(Messages.prefixed(NamedTextColor.GREEN, "commands.revive.all-success"));
            }
        }

        // With arguments, revive only the named players
        for (String arg : args) {
            Player target = Bukkit.getPlayer(arg);

            // Targets must be online
            if (target == null) {
                sender.sendMessage(Messages.prefixed(NamedTextColor.RED,
                        "common.player-not-found", arg));
                continue;
            }

            String uuidString = target.getUniqueId().toString();

            if (FakeDeathBan.deathbanned.remove(uuidString)) {
                FakeDeathBan.frozen.remove(uuidString);
                applyGameMode(target, defaultGamemode);
                if (sender instanceof Player executor) {
                    if (sound != null){
                        executor.getWorld().playSound(executor, sound, 1, 1);
                    }
                    target.teleport(executor.getLocation());
                    for (Player onlinePlayer : Bukkit.getOnlinePlayers()){
                        onlinePlayer.showPlayer(plugin, target);
                    }
                }
                if (output) {
                    sender.sendMessage(Messages.prefixed(NamedTextColor.GREEN, "commands.revive.success", target.name()));
                }
            } else {
                // Players without a deathban are left untouched
                sender.sendMessage(Messages.prefixed(NamedTextColor.YELLOW, "common.no-deathban-error", target.name()));
            }
        }

        plugin.saveDeathbanned();
        plugin.saveFrozen();

    }

    private static GameMode getDefaultGameMode() {
        String gamemodeString = Config.getString("default-gamemode");
        // Fall back to ADVENTURE when the stored value is missing or invalid
        if (gamemodeString == null) {
            return GameMode.ADVENTURE;
        }
        try {
            return GameMode.valueOf(gamemodeString);
        } catch (IllegalArgumentException e) {
            return GameMode.ADVENTURE;
        }
    }

    private static void applyGameMode(Player player, GameMode gamemode) {
        // Stop spectating before switching to the respawn gamemode
        if (player.getGameMode() == GameMode.SPECTATOR) {
            player.setSpectatorTarget(null);
        }
        player.setGameMode(gamemode);
    }

    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, String @NonNull [] args) {
        execute(sender, args, true);
        return true;
    }
}
