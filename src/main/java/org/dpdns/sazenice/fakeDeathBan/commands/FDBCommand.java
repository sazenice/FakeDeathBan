package org.dpdns.sazenice.fakeDeathBan.commands;

import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.dpdns.sazenice.fakeDeathBan.FakeDeathBan;
import org.dpdns.sazenice.fakeDeathBan.global.Config;
import org.dpdns.sazenice.fakeDeathBan.other.Messages;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;

public class FDBCommand implements CommandExecutor {
    private final FakeDeathBan plugin;

    public FDBCommand(FakeDeathBan plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, String[] args) {
        // No subcommand -> show the localized usage hint
        if (args.length == 0) {
            sender.sendMessage(Messages.prefixed(NamedTextColor.YELLOW, "commands.fdb.usage-error"));
            return true;
        }

        String sub = args[0].toLowerCase();

        // Map subcommands (and their aliases) to their executors
        switch (sub) {
            // /fdb revive [player...] - revive one, several or all deathbanned players
            case "revive", "res", "rev" -> {
                String[] newArgs = new String[args.length - 1];
                System.arraycopy(args, 1, newArgs, 0, args.length - 1);
                return new Revive(this.plugin).onCommand(sender, command, "revive", newArgs);
            }
            // /fdb defaultspectate <player> - set the player spectated by default after death
            case "defaultspectate", "defspectate", "defspec", "defs" -> {
                String[] newArgs = new String[args.length - 1];
                System.arraycopy(args, 1, newArgs, 0, args.length - 1);
                return new DefaultSpectate().onCommand(sender, command, "defaultspectate", newArgs);
            }
            // /fdb spectate <player> - change who you are spectating (spectator mode only)
            case "spectate", "spec", "s" -> {
                String[] newArgs = new String[args.length - 1];
                System.arraycopy(args, 1, newArgs, 0, args.length - 1);
                return new Spectate().onCommand(sender, command, "spectate", newArgs);
            }
            // /fdb freezebanned [player...] - freeze deathbanned players
            case "freezebanned", "freezeb", "fbanned", "fr", "fb", "freeze" -> {
                String[] newArgs = new String[args.length - 1];
                System.arraycopy(args, 1, newArgs, 0, args.length - 1);
                return new FreezeBanned(this.plugin).onCommand(sender, command, "freezebanned", newArgs);
            }
            // /fdb unfreezebanned [player...] - release frozen players
            case "unfreezebanned", "unfreezeb", "unfbanned", "ufb", "unfrb", "unfreeze" -> {
                String[] newArgs = new String[args.length - 1];
                System.arraycopy(args, 1, newArgs, 0, args.length - 1);
                return new UnfreezeBanned(this.plugin).onCommand(sender, command, "unfreezebanned", newArgs);
            }
            // /fdb defaultgamemode <gamemode> - set the gamemode used after a revive
            case "defaultgamemode", "defg", "dgamemode", "defaultg", "dg" -> {
                String[] newArgs = new String[args.length - 1];
                System.arraycopy(args, 1, newArgs, 0, args.length - 1);
                return new DefaultGamemode().onCommand(sender, command, "defaultgamemode", newArgs);
            }
            // /fdb setsound <death|revive> [sound] - set or remove a configured sound
            case "setsound" -> {
                String[] newArgs = new String[args.length - 1];
                System.arraycopy(args, 1, newArgs, 0, args.length - 1);
                return new SetSound().onCommand(sender, command, "setsound", newArgs);
            }
            // /fdb immortality - toggle the immortality mode for everyone
            case "immortality" -> {
                String[] newArgs = new String[args.length - 1];
                System.arraycopy(args, 1, newArgs, 0, args.length - 1);
                return new Immortality().onCommand(sender, command, "immortality", newArgs);
            }
            // /fdb setimmunity <player> <immunity> - grant or revoke a bypass permission
            case "setimmunity", "setimmune", "setim", "simmune", "sim" -> {
                String[] newArgs = new String[args.length - 1];
                System.arraycopy(args, 1, newArgs, 0, args.length - 1);
                return new SetImmunity(this.plugin).onCommand(sender, command, "setimmunity", newArgs);
            }
            // /fdb togglefdb - turn all event listeners on or off
            case "togglefdb", "toggle" -> {
                String[] newArgs = new String[args.length - 1];
                System.arraycopy(args, 1, newArgs, 0, args.length - 1);
                return new ToggleFDB().onCommand(sender, command, "togglefdb", newArgs);
            }
            // /fdb fdbui - open the player management GUI (players only)
            case "fdbui", "gui", "ui", "menu", "open" -> {
                String[] newArgs = new String[args.length - 1];
                System.arraycopy(args, 1, newArgs, 0, args.length - 1);
                return new Gui().onCommand(sender, command, "fdbui", newArgs);
            }
            // /fdb fdblist - list all deathbanned players with their UUIDs
            case "fdblist", "list" -> {
                String[] newArgs = new String[args.length - 1];
                System.arraycopy(args, 1, newArgs, 0, args.length - 1);
                return new List().onCommand(sender, command, "fdblist", newArgs);
            }
            // /fdb simulateban <player> <message> - fake a ban announcement for testing
            case "simulateban", "simb", "simban", "fakeb", "fakeban" -> {
                String[] newArgs = new String[args.length - 1];
                System.arraycopy(args, 1, newArgs, 0, args.length - 1);
                return new SimulateBan().onCommand(sender, command, "simulateban", newArgs);
            }
            // /fdb reload - reload config and language files
            case "reload", "rl" -> {
                plugin.reloadConfig();
                Config.reload();
                Messages.setup(plugin);
                FakeDeathBan.refreshLocalizedTitles();
                plugin.saveDefaultConfig();
                FakeDeathBan.deathbanned = new ArrayList<>(Config.getStringList("deathbanned"));
                FakeDeathBan.frozen = new ArrayList<>(Config.getStringList("frozen"));
                FakeDeathBan.isEnabled = true;
                sender.sendMessage(Messages.prefixed(NamedTextColor.GREEN, "commands.reload.success"));
                return true;
            }
            // Unknown subcommand -> localized hint
            default -> {
                sender.sendMessage(Messages.prefixed(NamedTextColor.RED, "commands.fdb.unknown-subcommand"));
                return true;
            }
        }
    }
}
