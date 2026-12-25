package org.dpdns.sazenice.fakeDeathBan.listeners;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.potion.PotionEffectType;
import org.dpdns.sazenice.fakeDeathBan.FakeDeathBan;
import org.dpdns.sazenice.fakeDeathBan.global.Config;
import org.dpdns.sazenice.fakeDeathBan.other.Messages;

public class DeathListener implements Listener {
    // Plugin instance
    private final FakeDeathBan plugin;
    public DeathListener(FakeDeathBan plugin){
        this.plugin = plugin;
    }

    // Death event handler
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onDeath(PlayerDeathEvent e){
        // Auto-cancel conditions: Enabled?, Vexbot bot?, Immune?
        if (!FakeDeathBan.isEnabled) return;
        Player player = e.getEntity();
        if (player.hasMetadata("vexbot") || player.hasPermission("fakedeathban.bypass.deathban")){ return; }

        FakeDeathBan.sendDebug("Handling death event");

        // Player name and location
        String playerName = player.getName();
        Location playerLocation = player.getLocation();


        // Set player gamemode and save to deathbanned list
        player.setGameMode(GameMode.SPECTATOR);
        if (!FakeDeathBan.deathbanned.contains(player.getUniqueId().toString())) {
            FakeDeathBan.deathbanned.add(player.getUniqueId().toString());
            plugin.saveDeathbanned();
        }

        // Set spectator target
        player.setSpectatorTarget(Bukkit.getPlayer(Config.getString("default-spectator")));

        // Resolve death sound
        Sound sound;
        String soundString = Config.getString("death-sound");
        if (soundString != null) {
            NamespacedKey key = NamespacedKey.fromString(soundString);
            if (key != null) {
                sound = Registry.SOUNDS.get(key);
            } else {
                sound = null;
            }
        } else {
            sound = null;
        }

        // Killer name hiding
        Player killer = player.getKiller();
        if (killer != null && Config.getBoolean("hide-invis") && killer.hasPotionEffect(PotionEffectType.INVISIBILITY)){
            // &k is parsed by Messages so the hidden killer name stays obfuscated
            e.deathMessage(Messages.getMessage("listeners.killed-by", playerName, "&k" + killer.getName()));
        }

        // Strike lightning
        if(Config.getBoolean("deathlightning")){
            player.getWorld().strikeLightningEffect(playerLocation);
        }

        // Schedule leave message for 2 ticks so it appears AFTER the death message
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            // Send leave message to all players
            Bukkit.broadcast(Component.text(playerName + " left the game", NamedTextColor.YELLOW));
            // Death sound handling
            if (sound != null){
                // Play sound at death location
                player.getWorld().playSound(playerLocation, sound, 5f, 1);
            }
        }, 2L);
    }
}
