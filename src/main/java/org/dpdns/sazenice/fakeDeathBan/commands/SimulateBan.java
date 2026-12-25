package org.dpdns.sazenice.fakeDeathBan.commands;

import net.kyori.adventure.text.Component;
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

public class SimulateBan implements CommandExecutor {
    private static final FakeDeathBan plugin = FakeDeathBan.plugin;

    public static void execute(CommandSender sender, String[] args){
        // /fdb simulateban <player> <message> - needs a player name and a message
        if (args.length < 2){ sender.sendMessage(Messages.prefixed(NamedTextColor.RED, "commands.simulate-ban.usage-error")); return; }
        // Use the configured death sound for the fake announcement, if one is set
        Sound sound = null;
        String soundString = Config.getString("death-sound");
        if (soundString != null) {
            NamespacedKey key = NamespacedKey.fromString(soundString);
            if (key != null) {
                sound = Registry.SOUNDS.get(key);
            }
        }
        final Sound deathSound = sound;

        // Broadcast the custom message, then a fake leave message
        Bukkit.broadcast(Component.text(String.join(" ", args)));
        Bukkit.broadcast(Component.text(args[0] + " left the game", NamedTextColor.YELLOW));

        // Play the death sound for everyone; no actual state is changed
        for (Player player : Bukkit.getOnlinePlayers()){
            if (deathSound != null){
                player.getWorld().playSound(player.getLocation(), deathSound, 5f, 1);
            }
        }
    }

    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, String @NonNull [] args) {
        execute(sender, args);
        return true;
    }
}
