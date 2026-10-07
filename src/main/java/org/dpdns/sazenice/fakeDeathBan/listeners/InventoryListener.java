package org.dpdns.sazenice.fakeDeathBan.listeners;

import org.bukkit.event.inventory.InventoryAction;
import org.dpdns.sazenice.fakeDeathBan.FakeDeathBan;
import org.dpdns.sazenice.fakeDeathBan.global.Shared;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class InventoryListener implements Listener {
    // Inventory click handler
    @EventHandler
    public void onClick(InventoryClickEvent event) {
        // Get player and GUI name
        Player player = (Player) event.getWhoClicked();
        String guiName = event.getView().getTitle();

        // Auto-cancel condition: Didn't pick up? (scroll)
        if (event.getAction().equals(InventoryAction.PICKUP_ONE)){return;}

        // If player has permission to use the GUI
        if (player.hasPermission("fakedeathban.gui")) {
            // If the GUI name is player list GUI
            if (guiName.equals(Shared.title)) {
                FakeDeathBan.sendDebug(ChatColor.AQUA + "Handling GUI #1");
                // Cancel item pickup and get the clicked item
                event.setCancelled(true);
                ItemStack item = event.getCurrentItem();
                // If item is a player head
                if (item != null && item.getType() == Material.PLAYER_HEAD) {
                    // Get player head metadata
                    SkullMeta meta = (SkullMeta) item.getItemMeta();
                    // Auto-cancel condition: Metadata null?
                    if (meta == null) {return;}
                    // Define skullPlayer for usage inside and outside try-catch
                    Player skullPlayer;
                    // Try-Catch for the clicked player head
                    try {
                        // If metadata null or player not online, throw
                        if (meta.getOwningPlayer() == null || !Bukkit.getOnlinePlayers().contains(meta.getOwningPlayer().getPlayer())) { throw new NullPointerException(); }
                        // Get the owner (player) of the clicked head
                        skullPlayer = meta.getOwningPlayer().getPlayer();
                    }catch (NullPointerException npe){
                        FakeDeathBan.sendDebug(ChatColor.RED + "Player was not online");
                        // Set the item to barrier
                        item.setType(Material.BARRIER);
                        // Get metadata
                        ItemMeta fMeta = item.getItemMeta();
                        // Set Lore, display name
                        List<String> lore = new ArrayList<>();
                        lore.add(ChatColor.RED + "Error!");
                        lore.add(ChatColor.YELLOW + "\nPlayer isn't online!");
                        fMeta.setLore(lore);
                        fMeta.setDisplayName(ChatColor.BOLD + "" + ChatColor.RED + "X");
                        // Save metadata
                        item.setItemMeta(fMeta);
                        // Play error sound
                        player.playSound(player, Sound.ENTITY_VILLAGER_NO, 1, 1);
                        return;
                    }
                    // Create a management UI for the player
                    Inventory inventory = Bukkit.createInventory(null, 27, Shared.title + " - " + ChatColor.AQUA + Objects.requireNonNull(skullPlayer).getDisplayName());

                    // Define & set index for the inventory to 0
                    int index = 0;

                    // Define top row list
                    List<ItemStack> topRow = new ArrayList<>();
                    // Top row items (Definition; Get Meta; Set Meta; Add to list;)
                    // Beacon
                    ItemStack beacon = new ItemStack(Material.BEACON);
                    ItemMeta beaconMeta = Shared.getMetaData(beacon);
                    beacon.setItemMeta(beaconMeta);
                    topRow.add(beacon);
                    // Diamond sword
                    ItemStack diamond_sword = new ItemStack(Material.DIAMOND_SWORD);
                    ItemMeta swordMeta = Shared.getMetaData(diamond_sword);
                    diamond_sword.setItemMeta(swordMeta);
                    topRow.add(diamond_sword);
                    // Ender eye
                    ItemStack ender_eye = new ItemStack(Material.ENDER_EYE);
                    ItemMeta eyeMeta = Shared.getMetaData(ender_eye);
                    ender_eye.setItemMeta(eyeMeta);
                    topRow.add(ender_eye);
                    // Snowball
                    ItemStack snowball = new ItemStack(Material.SNOWBALL);
                    ItemMeta snowballMeta = Shared.getMetaData(snowball);
                    snowball.setItemMeta(snowballMeta);
                    topRow.add(snowball);

                    // Define bottom row list
                    List<ItemStack> bottomRow = new ArrayList<>();
                    // Bottom row items (Definition; Get Meta; Set Meta; Add to list;)
                    // Totem of undying
                    ItemStack totem_of_undying = new ItemStack(Material.TOTEM_OF_UNDYING);
                    ItemMeta totemMeta = Shared.getMetaData(totem_of_undying);
                    totem_of_undying.setItemMeta(totemMeta);
                    bottomRow.add(totem_of_undying);
                    // Hay block
                    ItemStack hay_block = new ItemStack(Material.HAY_BLOCK);
                    ItemMeta hayMeta = Shared.getMetaData(hay_block);
                    hay_block.setItemMeta(hayMeta);
                    bottomRow.add(hay_block);
                    // Piston
                    ItemStack piston = new ItemStack(Material.PISTON);
                    ItemMeta pistonMeta = Shared.getMetaData(piston);
                    piston.setItemMeta(pistonMeta);
                    bottomRow.add(piston);
                    // Snow block
                    ItemStack snow_block = new ItemStack(Material.SNOW_BLOCK);
                    ItemMeta snowMeta = Shared.getMetaData(snow_block);
                    snow_block.setItemMeta(snowMeta);
                    bottomRow.add(snow_block);
                    // Oak door
                    ItemStack door = new ItemStack(Material.OAK_DOOR);
                    ItemMeta doorMeta = Shared.getMetaData(door);
                    door.setItemMeta(doorMeta);
                    bottomRow.add(door);

                    // Add top row items to management inventory
                    for (ItemStack stack : topRow) {
                        inventory.setItem(index++, stack);
                    }
                    // Set the index to the end of first row (next item on second row)
                    index = 9;
                    // Add bottom row items to management inventory
                    for (ItemStack stack : bottomRow){
                        inventory.setItem(index++, stack);
                    }

                    FakeDeathBan.sendDebug(ChatColor.AQUA + "Opening management GUI for player " + ChatColor.YELLOW + skullPlayer.getName());
                    // Open management inventory
                    player.openInventory(inventory);
                // If the clicked item is a barrier (player not online
                } else if (item != null && item.getType() == Material.BARRIER) {
                    // Play error sound
                    player.playSound(player, Sound.ENTITY_VILLAGER_NO, 1, 1);
                }
            // If the GUI name is management GUI
            } else if (ChatColor.stripColor(guiName).contains(Shared.title + " - ")) {
                FakeDeathBan.sendDebug(ChatColor.AQUA + "Handling GUI #2");
                // Cancel item pickup and get the managed player
                event.setCancelled(true);
                String title = guiName.replace(Shared.title + " - ", "");
                String playerName = ChatColor.stripColor(title);
                Player managedPlayer = Bukkit.getPlayer(playerName);
                // If managed player is not null and is online
                if (managedPlayer != null && managedPlayer.isOnline()){
                    // Define clicked item
                    ItemStack currentItem = event.getCurrentItem();
                    // Auto-cancel condition: Item null?
                    if (currentItem == null) return;
                    // Get material of the clicked item
                    Material clicked = currentItem.getType();
                    // Define managed player name for usage in switch statement
                    String managedPlayerName = managedPlayer.getDisplayName();
                    FakeDeathBan.sendDebug(ChatColor.AQUA + "Clicked " + ChatColor.YELLOW + clicked);
                    // Switch statement for clicked item
                    // TODO: Make internal invoke functions for commands
                    switch (clicked){
                        // Beacon -> revive player
                        case BEACON:
                            sendCommand(player, "revive", managedPlayerName, "");
                            break;
                        // Diamond sword -> kill the player
                        case DIAMOND_SWORD:
                            sendCommand(player, "kill", managedPlayerName, "");
                            break;
                        // Ender eye -> set the player as default spectator
                        case ENDER_EYE:
                            sendCommand(player, "defaultspectate", managedPlayerName, "");
                            break;
                        // Snowball -> freeze the player
                        case SNOWBALL:
                            sendCommand(player, "freeze", managedPlayerName, "");
                            break;
                        // IMMUNITIES
                        // Totem -> Deathban
                        case TOTEM_OF_UNDYING:
                            sendCommand(player, "setimmunity", managedPlayerName, " deathban");
                            break;
                        // Hay -> Immortality
                        case HAY_BLOCK:
                            sendCommand(player, "setimmunity", managedPlayerName, " immortality");
                            break;
                        // Piston -> Movement
                        case PISTON:
                            sendCommand(player, "setimmunity", managedPlayerName, " move");
                            break;
                        // Snow -> Freeze
                        case SNOW_BLOCK:
                            sendCommand(player, "setimmunity", managedPlayerName, " freeze");
                            break;
                        // Door -> Join & Leave messages
                        case OAK_DOOR:
                            sendCommand(player, "setimmunity", managedPlayerName, " joinquit");
                            break;
                    }
                    // If clicked item is not an empty slot.
                    if (clicked != Material.AIR){
                        // Play click sound
                        player.playSound(player, Sound.ENTITY_PLAYER_LEVELUP, 0.4f, 1);
                    }
                }
            }
        }
    }

    // Shortcut for Bukkit.dispatchCommand
    private static void sendCommand(Player sender, String name, String target, String arg){
        Bukkit.dispatchCommand(sender, name + " " + target + arg);
    }
}
