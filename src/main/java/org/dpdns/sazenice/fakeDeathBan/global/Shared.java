package org.dpdns.sazenice.fakeDeathBan.global;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.inventory.ItemRarity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.dpdns.sazenice.fakeDeathBan.other.Messages;

import java.util.ArrayList;
import java.util.List;

public class Shared {
    // GUI title (initialized from the language file in FakeDeathBan.onEnable)
    public static Component title = Component.text("FakeDeathBan", NamedTextColor.AQUA);

    // Function to get metadata (display name, lore, rarity) for a GUI item
    public static ItemMeta getMetaData(ItemStack itemType){
        // Get metadata
        ItemMeta meta = itemType.getItemMeta();
        // If (somehow) the meta is null, throw an IllegalStateException
        if (meta == null) {
            throw new IllegalStateException("Item meta is null");
        }
        // Switch for the provided item type
        switch (itemType.getType()){
            // Template for new GUI items:
            // case ITEM_TYPE:
            //     meta.displayName(Component.text("DISPLAY_NAME"));
            //     List<Component> ITEMLORE = new ArrayList<>();
            //     ITEMLORE.add(Component.text("DESCRIPTION"));
            //     meta.lore(ITEMLORE);
            //     meta.setEnchantmentGlitOverride(true|false);
            //     meta.setRarity(ItemRarity.RARE | UNCOMMON);
            //     break;
            // Immunity: join/quit messages
            case OAK_DOOR:
                meta.displayName(Messages.getMessage("gui.joinquit-name"));
                List<Component> doorLore = new ArrayList<>();
                doorLore.add(Messages.colored(NamedTextColor.GREEN, "gui.joinquit-lore"));
                meta.lore(doorLore);
                meta.setEnchantmentGlintOverride(true);
                meta.setRarity(ItemRarity.RARE);
                break;
            // Immunity: freeze
            case SNOW_BLOCK:
                meta.displayName(Messages.getMessage("gui.freeze-name"));
                List<Component> snowLore = new ArrayList<>();
                snowLore.add(Messages.colored(NamedTextColor.GREEN, "gui.freeze-lore"));
                meta.lore(snowLore);
                meta.setEnchantmentGlintOverride(true);
                meta.setRarity(ItemRarity.RARE);
                break;
            // Immunity: movement
            case PISTON:
                meta.displayName(Messages.getMessage("gui.move-name"));
                List<Component> pistonLore = new ArrayList<>();
                pistonLore.add(Messages.colored(NamedTextColor.GREEN, "gui.move-lore"));
                meta.lore(pistonLore);
                meta.setEnchantmentGlintOverride(true);
                meta.setRarity(ItemRarity.RARE);
                break;
            // Immunity: immortality
            case HAY_BLOCK:
                meta.displayName(Messages.getMessage("gui.immortality-name"));
                List<Component> hayLore = new ArrayList<>();
                hayLore.add(Messages.colored(NamedTextColor.GREEN, "gui.immortality-lore"));
                meta.lore(hayLore);
                meta.setEnchantmentGlintOverride(true);
                meta.setRarity(ItemRarity.RARE);
                break;
            // Immunity: deathban
            case TOTEM_OF_UNDYING:
                meta.displayName(Messages.getMessage("gui.deathban-name"));
                List<Component> totemLore = new ArrayList<>();
                totemLore.add(Messages.colored(NamedTextColor.GREEN, "gui.deathban-lore"));
                meta.lore(totemLore);
                meta.setEnchantmentGlintOverride(true);
                meta.setRarity(ItemRarity.RARE);
                break;
            // Action: freeze the managed player
            case SNOWBALL:
                meta.displayName(Messages.getMessage("gui.freeze-player-name"));
                List<Component> snowballLore = new ArrayList<>();
                snowballLore.add(Messages.colored(NamedTextColor.GREEN, "gui.freeze-player-lore"));
                meta.lore(snowballLore);
                meta.setRarity(ItemRarity.UNCOMMON);
                break;
            // Action: set the default spectator
            case ENDER_EYE:
                meta.displayName(Messages.getMessage("gui.spectator-name"));
                List<Component> eyeLore = new ArrayList<>();
                eyeLore.add(Messages.colored(NamedTextColor.GREEN, "gui.spectator-lore"));
                meta.lore(eyeLore);
                meta.setRarity(ItemRarity.UNCOMMON);
                break;
            // Action: kill the managed player
            case DIAMOND_SWORD:
                meta.displayName(Messages.getMessage("gui.kill-name"));
                List<Component> swordLore = new ArrayList<>();
                swordLore.add(Messages.colored(NamedTextColor.GREEN, "gui.kill-lore"));
                meta.lore(swordLore);
                meta.setRarity(ItemRarity.UNCOMMON);
                break;
            // Action: revive the managed player
            case BEACON:
                meta.displayName(Messages.getMessage("gui.revive-name"));
                List<Component> beaconLore = new ArrayList<>();
                beaconLore.add(Messages.colored(NamedTextColor.GREEN, "gui.revive-lore"));
                beaconLore.add(Messages.colored(NamedTextColor.YELLOW, "gui.revive-lore-2"));
                meta.lore(beaconLore);
                meta.setRarity(ItemRarity.UNCOMMON);
                break;
            default:
                break;
        }
        return meta;
    }
}
