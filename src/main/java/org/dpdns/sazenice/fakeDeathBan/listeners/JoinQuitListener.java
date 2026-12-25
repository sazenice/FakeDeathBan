package org.dpdns.sazenice.fakeDeathBan.listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.dpdns.sazenice.fakeDeathBan.FakeDeathBan;
import org.dpdns.sazenice.fakeDeathBan.global.Config;
import org.dpdns.sazenice.fakeDeathBan.other.UpdateChecker;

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
        if (!FakeDeathBan.isEnabled) return;

        FakeDeathBan.sendDebug("Handling join event");

        Player player = event.getPlayer();

        // Apply saved immunities
        plugin.immunityManager.applyImmunities(player);

        // Cancel join message if player isn't immune
        if (!plugin.immunityManager.hasImmunity(player, "joinquit")){
            event.joinMessage(null);
        }

        // If player is OP and there is an update available, send update message
        if (UpdateChecker.UPDATE_AVAILABLE && player.isOp()) {
            player.sendMessage(UpdateChecker.UPDATE_MESSAGE);
        }

        // If immortality is enabled
        if (FakeDeathBan.isImmortality){
            // Auto-cancel condition: Immune?
            if (plugin.immunityManager.hasImmunity(player, "immortality")) return;
            // Show the boss bar to non-immune players
            player.showBossBar(FakeDeathBan.immortalityBar);
            // Apply saturation
            player.addPotionEffect(new PotionEffect(PotionEffectType.SATURATION, PotionEffect.INFINITE_DURATION, 0));
            // Make player immortal (if Immortality mode 1)
            player.setInvulnerable(!Config.getBoolean("damage-immortal"));
        }
    }

    // Leave event handler
    @EventHandler
    public void onLeave(PlayerQuitEvent event){
        Player player = event.getPlayer();

        // Remove player immunities
        plugin.immunityManager.removeAttachments(player);
        // Remove player from immortality bar
        player.hideBossBar(FakeDeathBan.immortalityBar);
        if (!FakeDeathBan.isEnabled) return;
        FakeDeathBan.sendDebug("Handling leave event");

        // If player is immune, cancel leave message
        if (plugin.immunityManager.hasImmunity(player, "joinquit")){
            event.quitMessage(null);
        }
    }
}
