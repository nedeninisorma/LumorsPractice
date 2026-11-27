package me.arzolk.practice.gui;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.kit.Kit;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.plugin.Plugin;

public class PartyEventKitSelectionGUI {
    private final PracticePlugin plugin;
    private static final String GUI_TITLE_PREFIX = "\u00a78\u00a7l\u00bb \u00a76\u00a7lKit Se\u00e7 - ";

    public PartyEventKitSelectionGUI(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    public void open(Player player, String eventType) {
        String title = GUI_TITLE_PREFIX + this.getEventDisplayName(eventType);
        Inventory gui = Bukkit.createInventory(null, (int)36, (String)title);
        ItemStack glass = this.createItem(Material.GRAY_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < 36; ++i) {
            gui.setItem(i, glass);
        }
        Collection<Kit> kits = this.plugin.getKitManager().getKits();
        int slot = 10;
        for (Kit kit : kits) {
            if (slot > 16) {
                slot = 19;
            }
            if (slot > 25) break;
            ItemStack kitItem = kit.getIcon().clone();
            ItemMeta meta = kitItem.getItemMeta();
            if (meta != null) {
                meta.setDisplayName("\u00a7e\u00a7l" + kit.getDisplayName());
                meta.setLore(Arrays.asList("", "\u00a77Bu kit ile event ba\u015flat", "", "\u00a7aT\u0131kla ve se\u00e7!"));
                kitItem.setItemMeta(meta);
            }
            gui.setItem(slot, kitItem);
            ++slot;
        }
        ItemStack back = this.createItem(Material.ARROW, "\u00a7c\u00a7lGeri", Arrays.asList("\u00a77\u00d6nceki men\u00fcye d\u00f6n", "", "\u00a7eT\u0131kla!"));
        gui.setItem(27, back);
        player.setMetadata("party_event_type", (MetadataValue)new FixedMetadataValue((Plugin)this.plugin, (Object)eventType));
        player.openInventory(gui);
    }

    private String getEventDisplayName(String eventType) {
        switch (eventType.toLowerCase()) {
            case "split": {
                return "Parti B\u00f6lme";
            }
            case "ffa": {
                return "FFA";
            }
            case "redover": {
                return "Redover";
            }
        }
        return "Event";
    }

    private ItemStack createItem(Material material, String name, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            if (lore != null) {
                meta.setLore(lore);
            }
            item.setItemMeta(meta);
        }
        return item;
    }
}

