package org.dpdns.sazenice.fakeDeathBan.listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.dpdns.sazenice.fakeDeathBan.FakeDeathBan;
import org.dpdns.sazenice.fakeDeathBan.global.Config;

public class DamageListener implements Listener {
    // Plugin instance
    private final FakeDeathBan plugin;
    public DamageListener(FakeDeathBan plugin) {
        this.plugin = plugin;
    }

    // Damage event handler
    @EventHandler
    public void onDamage(EntityDamageEvent event){
        // Auto-cancel conditions: Enabled?, Immortality mode 2?, Immortality?
        if (!FakeDeathBan.isEnabled || !Config.getBoolean("damage-immortal") || !FakeDeathBan.isImmortality){ return; }
        // If is a player
        if (event.getEntity() instanceof Player player){
            // Auto-cancel condition: Immune?
            if (player.hasPermission("fakedeathban.bypass.immortality")) return;
            FakeDeathBan.sendDebug("Handling damaged event");
            // Cancel death
            if (player.getHealth() - event.getDamage() <= 0){
                player.setHealth(1);
                event.setCancelled(true);
            }

            // Heal if low HP
            if (player.getHealth() - event.getDamage() <= 6){
                player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 5 * 20, 4));
                player.addPotionEffect(new PotionEffect(PotionEffectType.SATURATION, 5 * 20, 255));
            }
        }
    }

}
