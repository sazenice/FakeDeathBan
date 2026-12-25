package org.dpdns.sazenice.fakeDeathBan.commands;

import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.dpdns.sazenice.fakeDeathBan.FakeDeathBan;
import org.dpdns.sazenice.fakeDeathBan.global.Config;
import org.dpdns.sazenice.fakeDeathBan.other.Messages;
import org.jspecify.annotations.NonNull;

import java.util.Objects;

public class DefaultGamemode implements CommandExecutor {
    private static final FakeDeathBan plugin = FakeDeathBan.plugin;

    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, String @NonNull [] args) {
        execute(sender, args);
        return true;
    }

    public static void execute(CommandSender sender, String[] args){
        // /fdb defaultgamemode <gamemode> - a gamemode argument is required
        if (args.length < 1){
            sender.sendMessage(Messages.prefixed(NamedTextColor.RED, "commands.default-gamemode.usage-error"));
            return;
        }
        // Only the four known gamemode names are accepted (lowercase)
        if (!Objects.equals(args[0], "survival") && !Objects.equals(args[0], "creative") && !Objects.equals(args[0], "spectator") && !Objects.equals(args[0], "adventure")){
            sender.sendMessage(Messages.prefixed(NamedTextColor.RED, "commands.default-gamemode.invalid-gamemode-error"));
            return;
        }

        // Confirm the new value to the sender
        sender.sendMessage(Messages.prefixed(NamedTextColor.GREEN, "commands.default-gamemode.set", args[0]));

        // Store it uppercase; Revive reads this value when respawning players
        Config.set("default-gamemode", args[0].toUpperCase());
        Config.save();
    }
}
