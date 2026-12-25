package org.dpdns.sazenice.fakeDeathBan.commands;

import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.dpdns.sazenice.fakeDeathBan.FakeDeathBan;
import org.dpdns.sazenice.fakeDeathBan.global.Config;
import org.dpdns.sazenice.fakeDeathBan.other.Messages;
import org.jspecify.annotations.NonNull;

public class DefaultSpectate implements CommandExecutor {

    private static final FakeDeathBan plugin = FakeDeathBan.plugin;

    public static void execute(CommandSender sender, String[] args){
        // /fdb defaultspectate <player> - a target name is required
        if (args.length < 1) {
            sender.sendMessage(Messages.prefixed(NamedTextColor.RED, "commands.default-spectate.usage-error"));
            return ;
        }

        // Only online players can be stored; the config keeps a name, not a UUID
        Player target = Bukkit.getPlayer(args[0]);

        if (target == null) {
            sender.sendMessage(Messages.prefixed(NamedTextColor.RED, "common.player-not-found", args[0]));
            return;
        }

        // DeathListener reads this name when a player dies
        Config.set("default-spectator", target.getName());
        Config.save();

        // Confirm the new default spectator
        sender.sendMessage(Messages.prefixed(NamedTextColor.GREEN, "commands.default-spectate.set", target.getDisplayName()));

    }

    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, String[] args) {
        execute(sender, args);
        return true;
    }
}
