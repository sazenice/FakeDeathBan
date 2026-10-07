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

        // Player definition
        Player player = event.getPlayer();

        // Immortality bar (add player)
        if (!(FakeDeathBan.immortalityBar.getPlayers().contains(player))){
            FakeDeathBan.immortalityBar.addPlayer(player);
        }

        FakeDeathBan.sendDebug(ChatColor.AQUA + "Handling join event");

        //TODO: Complete comments
        if (!player.hasPermission("fakedeathban.bypass.joinquit")){
            event.setJoinMessage(null);
        }

        if(UpdateChecker.UPDATE_AVAILABLE && player.isOp()){
            player.sendMessage(UpdateChecker.UPDATE_MESSAGE);
        }

        plugin.immunityManager.applyImmunities(player);

        if (FakeDeathBan.isImmortality){
            if (player.hasPermission("fakedeathban.bypass.immortality")){return;}
            player.addPotionEffect(new PotionEffect(PotionEffectType.SATURATION, PotionEffect.INFINITE_DURATION, 0));
            player.setInvulnerable(!plugin.getConfig().getBoolean("damage-immortal"));
        }
    }
    @EventHandler
    public void onLeave(PlayerQuitEvent event){
        plugin.immunityManager.removeAttachments(event.getPlayer().getUniqueId());
        FakeDeathBan.immortalityBar.removePlayer(event.getPlayer());
        if (!FakeDeathBan.isEnabled) {return;}
        FakeDeathBan.sendDebug(ChatColor.AQUA + Messages.getMessage("leave-s"));

        if (!event.getPlayer().hasPermission("fakedeathban.bypass.joinquit")){
            event.setQuitMessage(null);
        }
    }
}
