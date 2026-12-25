package org.dpdns.sazenice.fakeDeathBan.commands;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.dpdns.sazenice.fakeDeathBan.FakeDeathBan;
import org.dpdns.sazenice.fakeDeathBan.other.Messages;
import org.jspecify.annotations.NonNull;

import java.util.UUID;

public class List implements CommandExecutor {

    public static void execute(CommandSender sender, String[] args){
        // Start the output with the localized ban list title (/fdb fdblist)
        Component message = Messages.prefixed(NamedTextColor.GREEN, "commands.list.title");

        // Nothing to list -> show a short empty message
        if (FakeDeathBan.deathbanned.isEmpty()) {
            sender.sendMessage(message.appendNewline()
                    .append(Messages.colored(NamedTextColor.YELLOW, "commands.list.empty")));
            return;
        }

        // Resolve stored UUIDs to names where possible; keep the raw value otherwise
        for (Object o : FakeDeathBan.deathbanned) {
            if (!(o instanceof String uuidStr)) continue;
            try {
                UUID uuid = UUID.fromString(uuidStr);
                var offline = Bukkit.getOfflinePlayer(uuid);
                String name = offline.getName() != null ? offline.getName() : uuidStr;
                message = message.appendNewline()
                        .append(Messages.colored(NamedTextColor.YELLOW, "commands.list.entry", name, uuidStr));
            } catch (IllegalArgumentException ex) {
                message = message.appendNewline()
                        .append(Messages.colored(NamedTextColor.YELLOW, "commands.list.entry-unknown", uuidStr));
            }
        }

        // Send the assembled ban list as one Adventure component
        sender.sendMessage(message);
    }

    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, String @NonNull [] args) {
        execute(sender, args);
        return true;
    }
}
