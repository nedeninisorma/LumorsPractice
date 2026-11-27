package me.arzolk.practice.gui;

import java.util.Arrays;
import java.util.List;
import me.arzolk.practice.PracticePlugin;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.plugin.Plugin;

public class CustomKitEditorGUI {
    private final PracticePlugin plugin;
    private static final String GUI_TITLE = "\u00a78\u00a7l\u00bb \u00a7d\u00a7l\u00d6zel Kit D\u00fczenleyici";

    public CustomKitEditorGUI(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        int i;
        Inventory gui = Bukkit.createInventory(null, (int)54, (String)GUI_TITLE);
        ItemStack lightBlueGlass = this.createItem(Material.LIGHT_BLUE_STAINED_GLASS_PANE, "\u00a77Armor/Offhand Slot", Arrays.asList("\u00a77Sol t\u0131kla: Kategori se\u00e7", "\u00a77Sa\u011f t\u0131kla: B\u00fcy\u00fc ekle"));
        for (int i2 = 0; i2 < 5; ++i2) {
            gui.setItem(i2, lightBlueGlass);
        }
        ItemStack upGlass = this.createItem(Material.LIGHT_BLUE_STAINED_GLASS_PANE, "\u00a7bYukar\u0131", Arrays.asList("\u00a77T\u0131kla ve Miscelanous kategorisini a\u00e7"));
        gui.setItem(8, upGlass);
        ItemStack border = this.createItem(Material.GRAY_STAINED_GLASS_PANE, " ", null);
        for (i = 5; i < 8; ++i) {
            gui.setItem(i, border);
        }
        for (i = 45; i < 54; ++i) {
            gui.setItem(i, border);
        }
        for (i = 9; i < 54; i += 9) {
            gui.setItem(i, border);
        }
        for (i = 17; i < 54; i += 9) {
            gui.setItem(i, border);
        }
        gui.setItem(8, upGlass);
        player.setMetadata("customkit_editor_inventory", (MetadataValue)new FixedMetadataValue((Plugin)this.plugin, (Object)gui));
        player.openInventory(gui);
    }

    public void open(Player player, ItemStack[] armor, ItemStack[] inventory, ItemStack offHand) {
        int i;
        int i2;
        Inventory gui = Bukkit.createInventory(null, (int)54, (String)GUI_TITLE);
        ItemStack lightBlueGlass = this.createItem(Material.LIGHT_BLUE_STAINED_GLASS_PANE, " ", Arrays.asList("\u00a77Sol t\u0131kla: Kategori se\u00e7", "\u00a77Sa\u011f t\u0131kla: B\u00fcy\u00fc ekle"));
        for (i2 = 0; i2 < 5; ++i2) {
            gui.setItem(i2, lightBlueGlass);
        }
        if (armor != null) {
            for (i2 = 0; i2 < 4 && i2 < armor.length; ++i2) {
                if (armor[i2] != null) {
                    gui.setItem(i2, armor[i2].clone());
                    continue;
                }
                gui.setItem(i2, lightBlueGlass);
            }
        }
        if (offHand != null) {
            gui.setItem(4, offHand.clone());
        }
        if (inventory != null) {
            for (i2 = 0; i2 < 36 && i2 < inventory.length; ++i2) {
                if (inventory[i2] == null) continue;
                gui.setItem(9 + i2, inventory[i2].clone());
            }
        }
        ItemStack border = this.createItem(Material.GRAY_STAINED_GLASS_PANE, " ", null);
        for (i = 5; i < 9; ++i) {
            if (gui.getItem(i) != null) continue;
            gui.setItem(i, border);
        }
        for (i = 45; i < 54; ++i) {
            gui.setItem(i, border);
        }
        for (i = 0; i < 54; i += 9) {
            if (gui.getItem(i) == null) {
                gui.setItem(i, border);
            }
            if (gui.getItem(i + 8) != null) continue;
            gui.setItem(i + 8, border);
        }
        player.setMetadata("customkit_editor_inventory", (MetadataValue)new FixedMetadataValue((Plugin)this.plugin, (Object)gui));
        player.openInventory(gui);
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

