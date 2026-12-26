package org.dpdns.sazenice.fakeDeathBan.commands;

import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.dpdns.sazenice.fakeDeathBan.FakeDeathBan;
import org.dpdns.sazenice.fakeDeathBan.global.Config;
import org.dpdns.sazenice.fakeDeathBan.other.Messages;
import org.jspecify.annotations.NonNull;

public class Immortality implements CommandExecutor {
    public static void execute(CommandSender sender, boolean output){
        // Turning immortality on: release deathbans first, then give everyone the effects
        if (!FakeDeathBan.isImmortality){
            Bukkit.dispatchCommand(sender, "revive");
            for (Player player : Bukkit.getOnlinePlayers()) {
                // Players with the immortality immunity are skipped
                if (player.hasPermission("fakedeathban.bypass.immortality")){continue;}
                // Infinite saturation and configurable invulnerability
                player.addPotionEffect(new PotionEffect(PotionEffectType.SATURATION, PotionEffect.INFINITE_DURATION, 0));
                player.setInvulnerable(!Config.getBoolean("damage-immortal"));
                // Title, sound, action bar and boss bar notify everyone of the change
                player.showTitle(Title.title(
                        Messages.colored(NamedTextColor.GREEN, "commands.immortality.title"),
                        Messages.colored(NamedTextColor.GREEN, "commands.immortality.enabled-title"),
                        10, 40, 10));
                player.playSound(player, Sound.BLOCK_BEACON_ACTIVATE, SoundCategory.MASTER,  1, 1);
                player.sendActionBar(Messages.colored(NamedTextColor.GREEN, "commands.immortality.enabled-action-bar"));
                player.showBossBar(FakeDeathBan.immortalityBar);
            }
            if(output) {
                sender.sendMessage(Messages.prefixed(NamedTextColor.GREEN, "commands.immortality.enabled"));
            }
            // Turning immortality off: remove effects and notifications
        }else{
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (player.hasPermission("fakedeathban.bypass.immortality")){continue;}
                // Clear the effects granted when immortality was enabled
                player.removePotionEffect(PotionEffectType.SATURATION);
                player.removePotionEffect(PotionEffectType.REGENERATION);
                player.setInvulnerable(false);
                player.showTitle(Title.title(
                        Messages.colored(NamedTextColor.YELLOW, "commands.immortality.title"),
                        Messages.colored(NamedTextColor.YELLOW, "commands.immortality.disabled-title"),
                        10, 30, 10));
                player.playSound(player, Sound.BLOCK_BEACON_DEACTIVATE, SoundCategory.MASTER,  1, 1);
                player.sendActionBar(Messages.colored(NamedTextColor.RED, "commands.immortality.disabled-action-bar"));
                player.hideBossBar(FakeDeathBan.immortalityBar);
            }
            if (output) {
                sender.sendMessage(Messages.prefixed(NamedTextColor.YELLOW, "commands.immortality.disabled"));
            }
        }

        // Remember the new state for the next run and for the join listener
        FakeDeathBan.isImmortality = !FakeDeathBan.isImmortality;
    }

    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, String @NonNull [] args) {
        execute(sender, true);
        return true;
    }
}
