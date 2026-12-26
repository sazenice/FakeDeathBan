package org.dpdns.sazenice.fakeDeathBan.commands;

import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.dpdns.sazenice.fakeDeathBan.other.Messages;
import org.jspecify.annotations.NonNull;

public class Spectate implements CommandExecutor {

    public static void execute(CommandSender sender, String[] args, boolean output){
        // Only players have a spectator target; the console cannot spectate
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Messages.prefixed(NamedTextColor.RED, "common.console-only-error"));
            return;
        }
        // /fdb spectate <player> - a target name is required
        if(args.length < 1){
            sender.sendMessage(Messages.prefixed(NamedTextColor.RED, "commands.spectate.usage-error"));
            return;
        }

        // Targets must be online
        Player target = Bukkit.getPlayer(args[0]);

        if (target == null) {
            player.sendMessage(Messages.prefixed(NamedTextColor.RED, "common.player-not-found", args[0]));
            return;
        }

        // Only players already in spectator mode can change targets
        if (player.getGameMode() == GameMode.SPECTATOR){
            player.setSpectatorTarget(target);
            if(output){
                player.sendMessage(Messages.prefixed(NamedTextColor.GREEN, "commands.spectate.success", target.name()));
            }
        }else{
            player.sendMessage(Messages.prefixed(NamedTextColor.RED, "commands.spectate.not-spectator-error"));
        }

    }

    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, String @NonNull [] args) {
        execute(sender, args, true);
        return true;
    }
}
