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

public class FreezeBanned implements CommandExecutor {

    private final FakeDeathBan plugin;

    public FreezeBanned(FakeDeathBan plugin) {
        this.plugin = plugin;
    }

    public void execute(CommandSender sender, String[] args, boolean output){
        // /fdb freezebanned [player...] - with no arguments, freeze every eligible online player
        if (args.length == 0) {

            for (Player player : Bukkit.getOnlinePlayers()) {
                String uuid = player.getUniqueId().toString();

                // Skip players already frozen and players with the freeze immunity
                if (FakeDeathBan.deathbanned.contains(uuid) && !FakeDeathBan.frozen.contains(uuid) && !player.hasPermission("fakedeathban.bypass.freeze")) {
                    FakeDeathBan.frozen.add(uuid);
                }
            }

            plugin.saveFrozen();

            if(output) {
                sender.sendMessage(Messages.prefixed(NamedTextColor.GREEN, "commands.freeze.all-success"));
            }
            return;
        }

        // With arguments, handle each named player
        for (String arg : args) {
            Player target = Bukkit.getPlayer(arg);

            // Targets must be online
            if (target == null) {
                sender.sendMessage(Messages.prefixed(NamedTextColor.RED, "common.player-not-found", arg));
                continue;
            }

            // Freeze immunity takes precedence over the deathban check
            if (target.hasPermission("fakedeathban.bypass.freeze")){
                sender.sendMessage(Messages.prefixed(NamedTextColor.RED, "common.immune-error", arg));
                continue;
            }
            String uuid = target.getUniqueId().toString();

            // Only deathbanned players can be frozen
            if (!FakeDeathBan.deathbanned.contains(uuid)) {
                sender.sendMessage(Messages.prefixed(NamedTextColor.RED, "common.no-deathban-error", target.name()));
                continue;
            }

            // Report whether the player was newly frozen or already frozen
            if (!FakeDeathBan.frozen.contains(uuid)) {
                FakeDeathBan.frozen.add(uuid);
                if(output) {
                    sender.sendMessage(Messages.prefixed(NamedTextColor.GREEN, "commands.freeze.success", target.name()));
                }
            } else {
                sender.sendMessage(Messages.prefixed(NamedTextColor.YELLOW, "commands.freeze.already-frozen-error", target.name()));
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
