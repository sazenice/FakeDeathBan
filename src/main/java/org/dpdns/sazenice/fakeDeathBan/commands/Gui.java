package org.dpdns.sazenice.fakeDeathBan.commands;

import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.dpdns.sazenice.fakeDeathBan.global.Shared;
import org.dpdns.sazenice.fakeDeathBan.other.Messages;
import org.jspecify.annotations.NonNull;

public class Gui implements CommandExecutor {

    public static void execute(CommandSender sender){
        // Only players have an inventory to open (/fdb fdbui is player-only)
        if (sender instanceof Player player){
            // One page with one head for each online player
            Inventory inventory = Bukkit.createInventory(null, 27, Shared.title);
            for (Player p : Bukkit.getOnlinePlayers()){
                if (p != null){
                    ItemStack head = new ItemStack(Material.PLAYER_HEAD);
                    SkullMeta meta = (SkullMeta) head.getItemMeta();
                    if (meta != null){
                        // Use the player's skin and display name on the head
                        meta.setPlayerProfile(p.getPlayerProfile());
                        meta.displayName(p.name());
                    }
                    head.setItemMeta(meta);
                    inventory.addItem(head);
                }
            }
            player.openInventory(inventory);
        }else{
            sender.sendMessage(Messages.prefixed(NamedTextColor.RED, "common.console-only-error"));
        }
    }

    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, String @NonNull [] args) {
        execute(sender);
        return true;
    }
}
