package org.dpdns.sazenice.fakeDeathBan.listeners;

import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.dpdns.sazenice.fakeDeathBan.FakeDeathBan;
import org.dpdns.sazenice.fakeDeathBan.global.Config;
import org.dpdns.sazenice.fakeDeathBan.other.Messages;

public class MoveListener implements Listener {

    private final FakeDeathBan plugin;

    public MoveListener(FakeDeathBan plugin){
        this.plugin = plugin;
    }

    // Move event handler
    @EventHandler
    public void onMove(PlayerMoveEvent e){
        // Auto-cancel condition: Enabled?
        if (!FakeDeathBan.isEnabled) return;

        Player player = e.getPlayer();

        // Deathbanned and movement bypass booleans
        boolean isDeathbanned = FakeDeathBan.deathbanned.contains(player.getUniqueId().toString());
        boolean canBypassMove = plugin.immunityManager.hasImmunity(player, "move");

        // If deathbanned and can't bypass move
        if (isDeathbanned && !canBypassMove) {
            // If frozen and can't bypass
            if (FakeDeathBan.frozen.contains(player.getUniqueId().toString())
                    && !plugin.immunityManager.hasImmunity(player, "freeze")) {
                // Send message and cancel event
                player.sendMessage(Messages.prefixed(NamedTextColor.RED, "listeners.frozen-error"));
                e.setCancelled(true);
                return;
            }

            // Default spectate target
            String defaultPlayer = Config.getString("default-spectator");
            Player target = defaultPlayer != null ? Bukkit.getPlayer(defaultPlayer) : null;

            // If target exists and the target isn't themselves
            if (target != null && target != player) {
                // Set gamemode to spectator and set spectator target
                player.setGameMode(GameMode.SPECTATOR);
                player.setSpectatorTarget(target);
                e.setCancelled(true);
            // If target doesn't exist or it is themselves
            } else {
                // Send message and cancel event
                player.sendMessage(Messages.prefixed(NamedTextColor.RED, "listeners.spectated-left-error"));
                e.setCancelled(true);
            }
        }
    }
}
