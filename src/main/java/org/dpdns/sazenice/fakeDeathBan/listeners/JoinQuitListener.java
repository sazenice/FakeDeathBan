package org.dpdns.sazenice.fakeDeathBan.listeners;

import org.dpdns.sazenice.fakeDeathBan.FakeDeathBan;
import org.dpdns.sazenice.fakeDeathBan.other.Messages;
import org.dpdns.sazenice.fakeDeathBan.other.UpdateChecker;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class JoinQuitListener implements Listener {
    // Plugin instance
    private final FakeDeathBan plugin;
    public JoinQuitListener(FakeDeathBan plugin) {
        this.plugin = plugin;
    }

    // Join event handler
    @EventHandler
    public void onJoin(PlayerJoinEvent event){
        // Auto-cancel condition: Enabled?
        if (!FakeDeathBan.isEnabled) {return;}

        FakeDeathBan.sendDebug(ChatColor.AQUA + "Handling join event");

        Player player = event.getPlayer();

        // Apply saved immunities
        plugin.immunityManager.applyImmunities(player);

        // Cancel join message if player isn't immune
        if (!plugin.immunityManager.hasImmunity(player, "joinquit")){
            event.setJoinMessage(null);
        }

        // If player is OP and there is an update available, send update message
        if (UpdateChecker.UPDATE_AVAILABLE && player.isOp()) {
            player.sendMessage(UpdateChecker.UPDATE_MESSAGE);
        }

        // If immortality is enabled
        if (FakeDeathBan.isImmortality){
            // Auto-cancel condition: Immune?
            if (plugin.immunityManager.hasImmunity(player, "immortality")){return;}
            // If not in the list, add them
            if (!(FakeDeathBan.immortalityBar.getPlayers().contains(player))){
                FakeDeathBan.immortalityBar.addPlayer(player);
            }
            // Apply saturation
            player.addPotionEffect(new PotionEffect(PotionEffectType.SATURATION, PotionEffect.INFINITE_DURATION, 0));
            // Make player immortal (if Immortality mode 1)
            player.setInvulnerable(!plugin.getConfig().getBoolean("damage-immortal"));
        }
    }

    // Leave event handler
    @EventHandler
    public void onLeave(PlayerQuitEvent event){
        Player player = event.getPlayer();

        // Remove player immunities
        plugin.immunityManager.removeAttachments(player.getUniqueId());
        // Remove player from immortality bar
        FakeDeathBan.immortalityBar.removePlayer(event.getPlayer());
        if (!FakeDeathBan.isEnabled) {return;}
        FakeDeathBan.sendDebug(ChatColor.AQUA + "Handling leave event");

        // If player is immune, cancel leave message
        if (plugin.immunityManager.hasImmunity(player, "joinquit")){
            event.setQuitMessage(null);
        }
    }
}
