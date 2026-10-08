package org.dpdns.sazenice.fakeDeathBan.listeners;

import org.dpdns.sazenice.fakeDeathBan.FakeDeathBan;
import org.dpdns.sazenice.fakeDeathBan.other.Messages;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

public class MoveListener implements Listener {

    private final FakeDeathBan plugin;

    public MoveListener(FakeDeathBan plugin){
        this.plugin = plugin;
    }

    // Move event handler
    @EventHandler
    public void onMove(PlayerMoveEvent e){
        // Auto-cancel condition: Enabled?
        if (!FakeDeathBan.isEnabled) {return;}
        //TODO: Complete
        Player player = e.getPlayer();

        boolean isDeathbanned = FakeDeathBan.deathbanned.contains(player.getUniqueId().toString());
        boolean canBypassMove = player.hasPermission("fakedeathban.bypass.move");

        if (isDeathbanned && !canBypassMove) {
            player.setWalkSpeed(0f);
            player.setFlySpeed(0f);
            if (FakeDeathBan.frozen.contains(player.getUniqueId().toString())
                    && !plugin.immunityManager.hasImmunity(player, "freeze")) {
                player.sendMessage(FakeDeathBan.prefix + ChatColor.RED + Messages.getMessage("freeze-2-f"));
                e.setCancelled(true);
                return;
            }

            String defaultPlayer = plugin.getConfig().getString("default-spectator");
            Player target = defaultPlayer != null ? Bukkit.getPlayer(defaultPlayer) : null;

            if (target != null && target != player) {
                player.setGameMode(GameMode.SPECTATOR);
                player.setSpectatorTarget(target);
            } else {
                player.sendMessage(FakeDeathBan.prefix + ChatColor.RED + Messages.getMessage("move-f"));
                e.setCancelled(true);
            }
        }
    }
}
