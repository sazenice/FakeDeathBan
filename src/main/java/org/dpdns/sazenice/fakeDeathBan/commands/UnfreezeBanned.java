package org.dpdns.sazenice.fakeDeathBan.commands;

import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.dpdns.sazenice.fakeDeathBan.FakeDeathBan;
import org.dpdns.sazenice.fakeDeathBan.other.Messages;
import org.jspecify.annotations.NonNull;

public class UnfreezeBanned implements CommandExecutor {

    private final FakeDeathBan plugin;

    public UnfreezeBanned(FakeDeathBan plugin) {
        this.plugin = plugin;
    }

    public void execute(CommandSender sender, String[] args, boolean output){
        // /fdb unfreezebanned [player...] - with no arguments, release every online player
        if (args.length == 0) {

            for (Player player : Bukkit.getOnlinePlayers()) {
                FakeDeathBan.frozen.remove(player.getUniqueId().toString());
            }
            if(output) {
                sender.sendMessage(Messages.prefixed(NamedTextColor.GREEN, "commands.unfreeze.all-success"));
            }
        } else {

            // With arguments, release only the named players
            for (String arg : args) {
                Player target = Bukkit.getPlayer(arg);

                // Targets must be online
                if (target == null) {
                    sender.sendMessage(Messages.prefixed(NamedTextColor.RED, "common.player-not-found", arg));
                    continue;
                }
                String uuid = target.getUniqueId().toString();

                // remove() returns false when the player wasn't frozen
                if (FakeDeathBan.frozen.remove(uuid)) {
                    if(output){
                        sender.sendMessage(Messages.prefixed(NamedTextColor.GREEN, "commands.unfreeze.success", target.name()));
                    }
                } else {
                    sender.sendMessage(Messages.prefixed(NamedTextColor.YELLOW, "commands.unfreeze.not-frozen-error", target.name()));
                }
            }
        }

        // Persist the updated frozen list
        plugin.saveFrozen();
    }

    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, String @NonNull [] args) {
        execute(sender, args, true);
        return true;
    }
}
