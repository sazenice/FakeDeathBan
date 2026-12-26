package org.dpdns.sazenice.fakeDeathBan.commands;

import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.dpdns.sazenice.fakeDeathBan.FakeDeathBan;
import org.dpdns.sazenice.fakeDeathBan.other.ImmunityManager;
import org.dpdns.sazenice.fakeDeathBan.other.Messages;
import org.jspecify.annotations.NonNull;

public class SetImmunity implements CommandExecutor {
    private final FakeDeathBan plugin;

    public SetImmunity(FakeDeathBan plugin) {
        this.plugin = plugin;
    }

    public void execute(CommandSender sender, String[] args, boolean output){
        // /fdb setimmunity <player> <immunity> - both arguments are required
        if (args.length < 2) {
            sender.sendMessage(Messages.prefixed(NamedTextColor.RED, "commands.set-immunity.usage-error"));
            return;
        }

        // Immunities are held by online players, so the target must be online
        Player player = Bukkit.getPlayer(args[0]);
        if (player == null) {
            sender.sendMessage(Messages.prefixed(NamedTextColor.RED, "common.player-not-found", args[0]));
            return;
        }

        String nodePart = args[1].toLowerCase();

        // Only the immunity types tracked by ImmunityManager are accepted
        boolean valid = false;
        for (String type : ImmunityManager.IMMUNITY_TYPES) {
            if (type.equals(nodePart)) {
                valid = true;
                break;
            }
        }
        if (!valid) {
            sender.sendMessage(Messages.prefixed(NamedTextColor.RED, "commands.set-immunity.invalid-immunity-error"));
            return;
        }

        // The full permission node is stored in the immunity file and shown in the reply
        String node = "fakedeathban.bypass." + nodePart;

        // Running the command twice with the same immunity revokes it
        if (plugin.immunityManager.hasImmunity(player, nodePart)) {
            plugin.immunityManager.setImmunity(player, nodePart, false);
            plugin.immunityManager.applyImmunities(player);
            if(output) {
                sender.sendMessage(Messages.prefixed(NamedTextColor.GREEN, "commands.set-immunity.removed", player.name(), node));
            }
            // Players without immortality immunity also lose the boss bar
            if (nodePart.equals("immortality")){
                player.hideBossBar(FakeDeathBan.immortalityBar);
            }
        } else {
            plugin.immunityManager.setImmunity(player, nodePart, true);
            plugin.immunityManager.applyImmunities(player);
            if(output){
                sender.sendMessage(Messages.prefixed(NamedTextColor.GREEN, "commands.set-immunity.granted", player.name(), node));
            }
            // Immortality immunity adds the player to the boss bar
            if (nodePart.equals("immortality") && FakeDeathBan.isImmortality){
                player.showBossBar(FakeDeathBan.immortalityBar);
            }
        }
    }

    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, String @NonNull [] args) {
        execute(sender, args, true);
        return true;
    }
}
