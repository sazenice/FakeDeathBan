package org.dpdns.sazenice.fakeDeathBan.commands;

import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.dpdns.sazenice.fakeDeathBan.FakeDeathBan;
import org.dpdns.sazenice.fakeDeathBan.other.Messages;
import org.jspecify.annotations.NonNull;

public class ToggleFDB implements CommandExecutor {

    public static void execute(CommandSender sender, boolean output){
        // All listeners read this flag to decide whether they should run
        FakeDeathBan.isEnabled = !FakeDeathBan.isEnabled;
        // Report the state that is now active
        if(output) {
            sender.sendMessage(Messages.prefixed(NamedTextColor.GREEN, "commands.toggle." + (FakeDeathBan.isEnabled ? "enabled" : "disabled")));
        }
    }

    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, String @NonNull [] args) {
        execute(sender, true);
        return true;
    }
}
