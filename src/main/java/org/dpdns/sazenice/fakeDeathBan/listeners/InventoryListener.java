package org.dpdns.sazenice.fakeDeathBan.listeners;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.dpdns.sazenice.fakeDeathBan.FakeDeathBan;
import org.dpdns.sazenice.fakeDeathBan.commands.DefaultSpectate;
import org.dpdns.sazenice.fakeDeathBan.commands.FreezeBanned;
import org.dpdns.sazenice.fakeDeathBan.commands.Revive;
import org.dpdns.sazenice.fakeDeathBan.commands.SetImmunity;
import org.dpdns.sazenice.fakeDeathBan.global.Shared;
import org.dpdns.sazenice.fakeDeathBan.other.Messages;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class InventoryListener implements Listener {
    private final FakeDeathBan plugin;

    public InventoryListener(FakeDeathBan plugin) {
        this.plugin = plugin;
    }

    // Inventory click handler
    @EventHandler
    public void onClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        // Compare plain text so legacy colors in the view title cannot break title matching
        String guiName = PlainTextComponentSerializer.plainText().serialize(event.getView().title());
        String sharedTitle = PlainTextComponentSerializer.plainText().serialize(Shared.title);

        // Auto-cancel condition: Didn't pick up? (scroll)
        if (event.getAction().equals(InventoryAction.PICKUP_ONE)) return;

        // If player has permission to use the GUI
        if (player.hasPermission("fakedeathban.gui")) {
            // If the GUI is the player list
            if (guiName.equals(sharedTitle)) {
                FakeDeathBan.sendDebug("Handling GUI #1");
                // Cancel item pickup and get the clicked item
                event.setCancelled(true);
                ItemStack item = event.getCurrentItem();

                // Player head clicked -> open the management GUI for that player
                if (item != null && item.getType() == Material.PLAYER_HEAD) {
                    SkullMeta meta = (SkullMeta) item.getItemMeta();
                    if (meta == null) return;

                    // Owner of the clicked head, kept outside the try-catch
                    Player skullPlayer;
                    try {
                        // If metadata null or player not online, throw
                        if (meta.getOwningPlayer() == null || !Bukkit.getOnlinePlayers().contains(meta.getOwningPlayer().getPlayer())) { throw new NullPointerException(); }
                        skullPlayer = meta.getOwningPlayer().getPlayer();
                    }catch (NullPointerException npe){
                        FakeDeathBan.sendDebug("Player was not online");
                        // Turn the head into an error icon
                        item = item.withType(Material.BARRIER);
                        ItemMeta fMeta = item.getItemMeta();
                        List<Component> lore = new ArrayList<>();
                        lore.add(Messages.colored(NamedTextColor.RED, "gui.error-lore"));
                        lore.add(Component.newline().append(Messages.colored(NamedTextColor.YELLOW, "gui.error-player-offline")));
                        fMeta.lore(lore);
                        fMeta.displayName(Messages.colored(NamedTextColor.RED, "gui.error-icon").decorate(TextDecoration.BOLD));
                        item.setItemMeta(fMeta);
                        player.playSound(player, Sound.ENTITY_VILLAGER_NO, 1, 1);
                        return;
                    }

                    // Management GUI: actions on the top row, immunities on the bottom row
                    Inventory inventory = Bukkit.createInventory(null, 27, Shared.title
                            .append(Component.text(" - ", NamedTextColor.AQUA))
                            .append(Objects.requireNonNull(skullPlayer).name().colorIfAbsent(NamedTextColor.AQUA)));

                    int index = 0;

                    // Top row: revive, kill, default spectator and freeze
                    List<ItemStack> topRow = new ArrayList<>();
                    ItemStack beacon = new ItemStack(Material.BEACON);
                    ItemMeta beaconMeta = Shared.getMetaData(beacon);
                    beacon.setItemMeta(beaconMeta);
                    topRow.add(beacon);
                    ItemStack diamond_sword = new ItemStack(Material.DIAMOND_SWORD);
                    ItemMeta swordMeta = Shared.getMetaData(diamond_sword);
                    diamond_sword.setItemMeta(swordMeta);
                    topRow.add(diamond_sword);
                    ItemStack ender_eye = new ItemStack(Material.ENDER_EYE);
                    ItemMeta eyeMeta = Shared.getMetaData(ender_eye);
                    ender_eye.setItemMeta(eyeMeta);
                    topRow.add(ender_eye);
                    ItemStack snowball = new ItemStack(Material.SNOWBALL);
                    ItemMeta snowballMeta = Shared.getMetaData(snowball);
                    snowball.setItemMeta(snowballMeta);
                    topRow.add(snowball);

                    // Bottom row: the five immunities
                    List<ItemStack> bottomRow = new ArrayList<>();
                    ItemStack totem_of_undying = new ItemStack(Material.TOTEM_OF_UNDYING);
                    ItemMeta totemMeta = Shared.getMetaData(totem_of_undying);
                    totem_of_undying.setItemMeta(totemMeta);
                    bottomRow.add(totem_of_undying);
                    ItemStack hay_block = new ItemStack(Material.HAY_BLOCK);
                    ItemMeta hayMeta = Shared.getMetaData(hay_block);
                    hay_block.setItemMeta(hayMeta);
                    bottomRow.add(hay_block);
                    ItemStack piston = new ItemStack(Material.PISTON);
                    ItemMeta pistonMeta = Shared.getMetaData(piston);
                    piston.setItemMeta(pistonMeta);
                    bottomRow.add(piston);
                    ItemStack snow_block = new ItemStack(Material.SNOW_BLOCK);
                    ItemMeta snowMeta = Shared.getMetaData(snow_block);
                    snow_block.setItemMeta(snowMeta);
                    bottomRow.add(snow_block);
                    ItemStack door = new ItemStack(Material.OAK_DOOR);
                    ItemMeta doorMeta = Shared.getMetaData(door);
                    door.setItemMeta(doorMeta);
                    bottomRow.add(door);

                    // Fill the top row, then continue on the second row
                    for (ItemStack stack : topRow) {
                        inventory.setItem(index++, stack);
                    }
                    index = 9;
                    for (ItemStack stack : bottomRow){
                        inventory.setItem(index++, stack);
                    }

                    FakeDeathBan.sendDebug("Opening management GUI for player " + skullPlayer.getName());
                    player.openInventory(inventory);
                // Error icon clicked -> repeat the error sound
                } else if (item != null && item.getType() == Material.BARRIER) {
                    player.playSound(player, Sound.ENTITY_VILLAGER_NO, 1, 1);
                }
            // If the GUI is the management GUI
            } else if (guiName.contains(sharedTitle + " - ")) {
                FakeDeathBan.sendDebug("Handling GUI #2");
                // Cancel the click and read the managed player from the title
                event.setCancelled(true);
                String playerName = guiName.substring(sharedTitle.length() + 3);
                Player managedPlayer = Bukkit.getPlayer(playerName);

                if (managedPlayer != null && managedPlayer.isOnline()){
                    ItemStack currentItem = event.getCurrentItem();
                    if (currentItem == null) return;
                    Material clicked = currentItem.getType();
                    String managedPlayerName = managedPlayer.getName();
                    FakeDeathBan.sendDebug("Clicked " + clicked);

                    // Run the command matching the clicked icon
                    switch (clicked){
                        // Beacon -> revive player
                        case BEACON:
                            new Revive(plugin).execute(player, new String[]{managedPlayerName}, false);
                            break;
                        // Diamond sword -> kill the player
                        case DIAMOND_SWORD:
                            managedPlayer.setHealth(0);
                            break;
                        // Ender eye -> set the player as default spectator
                        case ENDER_EYE:
                            DefaultSpectate.execute(player, new String[]{managedPlayerName}, false);
                            break;
                        // Snowball -> freeze the player
                        case SNOWBALL:
                            new FreezeBanned(plugin).execute(player, new String[]{managedPlayerName}, false);
                            break;

                        // Immunities

                        // Totem -> deathban
                        case TOTEM_OF_UNDYING:
                            new SetImmunity(plugin).execute(player, new String[]{managedPlayerName, "deathban"}, false);
                            break;
                        // Hay -> immortality
                        case HAY_BLOCK:
                            new SetImmunity(plugin).execute(player, new String[]{managedPlayerName, "immortality"}, false);
                            break;
                        // Piston -> movement
                        case PISTON:
                            new SetImmunity(plugin).execute(player, new String[]{managedPlayerName, "move"}, false);
                            break;
                        // Snow -> freeze
                        case SNOW_BLOCK:
                            new SetImmunity(plugin).execute(player, new String[]{managedPlayerName, "freeze"}, false);
                            break;
                        // Door -> join & leave messages
                        case OAK_DOOR:
                            new SetImmunity(plugin).execute(player, new String[]{managedPlayerName, "joinquit"}, false);
                            break;
                    }
                    // If clicked item is not an empty slot, play click sound
                    if (clicked != Material.AIR){
                        player.playSound(player, Sound.UI_BUTTON_CLICK, 0.4f, 1);
                    }
                }
            }
        }
    }
}
