package org.dpdns.sazenice.fakeDeathBan.commands;

import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.dpdns.sazenice.fakeDeathBan.FakeDeathBan;
import org.dpdns.sazenice.fakeDeathBan.global.Config;
import org.dpdns.sazenice.fakeDeathBan.other.Messages;
import org.jspecify.annotations.NonNull;

public class SetSound implements CommandExecutor {
    private static final FakeDeathBan plugin = FakeDeathBan.plugin;

    public static void execute(CommandSender sender, String[] args){
        // /fdb setsound <death|revive> [sound] - at least the sound type is required
        if (args.length < 1) {
            sender.sendMessage(Messages.prefixed(NamedTextColor.RED, "commands.set-sound.usage-error"));
            return;
        }
        // The type decides which config key is changed
        String type = args[0].toLowerCase();
        if (!type.equals("death") && !type.equals("revive")) {
            sender.sendMessage(Messages.prefixed(NamedTextColor.RED, "commands.set-sound.invalid-type-error"));
            return;
        }
        // No sound argument -> remove the key, leaving the plugin silent for that event
        if (args.length == 1) {
            Config.set(type + "-sound", null);
            sender.sendMessage(Messages.prefixed(NamedTextColor.GREEN, "commands.set-sound.removed", type));
            Config.save();
            return;
        }

        // Validate the namespaced ID against Bukkit's sound registry
        String soundName = args[1];
        NamespacedKey key = NamespacedKey.fromString(soundName);
        if (key == null || Registry.SOUNDS.get(key) == null) {
            sender.sendMessage(Messages.prefixed(NamedTextColor.RED, "commands.set-sound.invalid-sound-error", soundName));
            return;
        }

        // Store the sound under <type>-sound for the listeners to play
        Config.set(type + "-sound", soundName);

        // Confirm which of the two sounds was changed
        if (type.equals("death")) {
            sender.sendMessage(Messages.prefixed(NamedTextColor.GREEN, "commands.set-sound.death-set", soundName));
        } else {
            sender.sendMessage(Messages.prefixed(NamedTextColor.GREEN, "commands.set-sound.revive-set", soundName));
        }

        Config.save();
    }

    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, String @NonNull [] args) {
        execute(sender, args);
        return true;
    }
}
