package org.dpdns.sazenice.fakeDeathBan.other;

import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

public class AutoComplete implements TabCompleter {
    @SuppressWarnings("deprecation")
    @Override
    public List<String> onTabComplete(@NonNull CommandSender sender, Command cmd, @NonNull String alias, String @NonNull [] args) {
        String name = cmd.getName().toLowerCase();
        if (name.equals("fdb") || name.equals("fakedeathban")) {
            if (args.length == 1) {
                String t = args[0] == null ? "" : args[0].toLowerCase();
                return Stream.of("revive", "res", "rev", "udb", "undeathban", "defaultspectate", "defspec", "defs",
                                "spectate", "spec", "s", "freezebanned", "freeze", "fb", "fr", "freezeb", "fbanned",
                                "unfreezebanned", "unfreeze", "ufb", "unfrb", "unfreezeb", "unfbanned",
                                "defaultgamemode", "defg", "dgamemode", "defaultg", "dg",
                                "setsound", "immortality", "setimmunity", "setimmune", "setim", "simmune", "sim",
                                "togglefdb", "toggle", "fdbui", "ui", "menu", "open", "fdblist", "list", "simulateban", "simb", "simban", "fakeb", "fakeban", "reload", "rl")
                        .filter(s -> s.startsWith(t))
                        .sorted()
                        .distinct()
                        .toList();
            } else if (args.length >= 2) {
                String sub = args[0].toLowerCase();
                switch (sub) {
                    case "setsound":
                        if (args.length == 2) {
                            String t = args[1] == null ? "" : args[1].toLowerCase();
                            return Stream.of("death", "revive")
                                    .filter(s -> s.contains(t))
                                    .sorted()
                                    .toList();
                        } else if (args.length == 3) {
                            String token = args[2] == null ? "" : args[2].toLowerCase();
                            List<String> sounds = new ArrayList<>();
                            try {
                                Iterable<Sound> iterable = List.of(Sound.values());
                                for (Sound s : iterable) {
                                    String soundName;
                                    try {
                                        soundName = s.getKey().toString();
                                    } catch (Throwable t) {
                                        soundName = s.name();
                                    }
                                    if (soundName.toLowerCase().contains(token)) sounds.add(soundName);
                                }
                            } catch (Throwable t) {
                                try {
                                    for (Sound s : Sound.values()) {
                                        String soundName = s.name();
                                        if (soundName.toLowerCase().contains(token)) sounds.add(soundName);
                                    }
                                } catch (Throwable ignored) {}
                            }
                            Collections.sort(sounds);
                            return sounds;
                        }
                        break;
                    case "revive", "res", "rev", "udb", "undeathban", "defaultspectate", "defspectate", "defspec", "defs",
                         "spectate", "spec", "s", "freezebanned", "freeze", "fb", "fr", "freezeb", "fbanned",
                         "unfreezebanned", "unfreeze", "ufb", "unfrb", "unfreezeb", "unfbanned", "simulateban", "simb", "simban", "fakeb", "fakeban":
                        if (args.length == 2) {
                            String t = args[1] == null ? "" : args[1].toLowerCase();
                            List<String> completions = new ArrayList<>();
                            for (Player p : Bukkit.getOnlinePlayers()) {
                                if (p.getDisplayName().toLowerCase().contains(t)) completions.add(p.getDisplayName());
                            }
                            return completions;
                        }
                        break;
                    case "defaultgamemode", "defg", "dgamemode", "defaultg", "dg":
                        if (args.length == 2) {
                            String t = args[1] == null ? "" : args[1].toLowerCase();
                            return Stream.of("survival", "adventure", "creative", "spectator")
                                    .filter(s -> s.contains(t))
                                    .sorted()
                                    .toList();
                        }
                        break;
                    case "setimmunity", "setimmune", "setim", "simmune", "sim":
                        if (args.length == 2) {
                            String t = args[1] == null ? "" : args[1].toLowerCase();
                            List<String> completions = new ArrayList<>();
                            for (Player p : Bukkit.getOnlinePlayers()) {
                                if (p.getDisplayName().toLowerCase().startsWith(t)) completions.add(p.getDisplayName());
                            }
                            return completions;
                        } else if (args.length == 3) {
                            String t = args[2] == null ? "" : args[2].toLowerCase();
                            return Stream.of("deathban", "joinquit", "move", "freeze", "immortality")
                                    .filter(s -> s.contains(t))
                                    .sorted()
                                    .toList();
                        }
                        break;
                }
            }
            return Collections.emptyList();
        }

        switch (name) {
            case "setsound":
                if (args.length == 1) {
                    String t = args[0] == null ? "" : args[0].toLowerCase();
                    return Stream.of("death", "revive")
                            .filter(s -> s.contains(t))
                            .sorted()
                            .toList();
                } else if (args.length == 2) {
                    String token = args[1] == null ? "" : args[1].toLowerCase();
                    List<String> sounds = new ArrayList<>();

                    try {
                        Iterable<Sound> iterable = List.of(Sound.values());
                        for (Sound s : iterable) {
                            String soundName;
                            try {
                                soundName = s.getKey().toString();
                            } catch (Throwable t) {
                                soundName = s.name();
                            }
                            if (soundName.toLowerCase().contains(token)) sounds.add(soundName);
                        }
                    } catch (NoSuchMethodError | NoClassDefFoundError e) {
                        for (Sound s : Sound.values()) {
                            String soundName = s.name();
                            if (soundName.toLowerCase().contains(token)) sounds.add(soundName);
                        }
                    } catch (Throwable t) {
                        t.printStackTrace();
                    }

                    Collections.sort(sounds);
                    return sounds;
                }
                break;

            case "revive":
            case "defaultspectate":
            case "spectate":
            case "unfreezebanned":
            case "freezebanned":
            case "unfreeze":
            case "freeze":
                if (args.length > 0) {
                    String t = args[0] == null ? "" : args[0].toLowerCase();
                    List<String> completions = new ArrayList<>();
                    for (Player p : Bukkit.getOnlinePlayers()) {
                        if (p.getDisplayName().toLowerCase().contains(t)) completions.add(p.getDisplayName());
                    }
                    return completions;
                }
                break;

            case "defaultgamemode":
                if (args.length == 1) {
                    String t = args[0] == null ? "" : args[0].toLowerCase();
                    return Stream.of("survival", "adventure", "creative", "spectator")
                            .filter(s -> s.contains(t))
                            .sorted()
                            .toList();
                }
                break;

            case "setimmunity":
                if (args.length == 1) {
                    String t = args[0] == null ? "" : args[0].toLowerCase();
                    List<String> completions = new ArrayList<>();
                    for (Player p : Bukkit.getOnlinePlayers()) {
                        if (p.getDisplayName().toLowerCase().startsWith(t)) completions.add(p.getDisplayName());
                    }
                    return completions;
                } else if (args.length == 2) {
                    String t = args[1] == null ? "" : args[1].toLowerCase();
                    return Stream.of("deathban", "joinquit", "move", "freeze", "immortality")
                            .filter(s -> s.contains(t))
                            .sorted()
                            .toList();
                }
                break;
        }

        return Collections.emptyList();
    }
}
