package me.arzolk.practice.gui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.kit.CustomKit;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class CustomKitGUI {
    private final PracticePlugin plugin;
    private static final String GUI_TITLE = "\u00a78\u00a7l\u00bb \u00a7d\u00a7l\u00d6zel Kitler";

    public CustomKitGUI(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        int i;
        Inventory gui = Bukkit.createInventory(null, (int)54, (String)GUI_TITLE);
        ItemStack border = this.createItem(Material.GRAY_STAINED_GLASS_PANE, " ", null);
        for (i = 0; i < 9; ++i) {
            gui.setItem(i, border);
            gui.setItem(i + 45, border);
        }
        for (i = 0; i < 54; i += 9) {
            gui.setItem(i, border);
            gui.setItem(i + 8, border);
        }
        List<CustomKit> customKits = this.plugin.getCustomKitManager().getPlayerKits(player.getUniqueId());
        int slot = 10;
        for (CustomKit kit : customKits) {
            if (slot > 43) break;
            ItemStack kitItem = kit.getIcon().clone();
            ItemMeta meta = kitItem.getItemMeta();
            if (meta != null) {
                List<String> lore = meta.getLore() != null ? new ArrayList<String>(meta.getLore()) : new ArrayList<String>();
                lore.add("");
                lore.add("§7Özel Kit: §e" + kit.getCustomName());
                lore.add("§7Tıklayarak bu kiti seç");
                meta.setLore(lore);
                kitItem.setItemMeta(meta);
            }
            gui.setItem(slot, kitItem);
            if (((slot += 2) - 10) % 9 != 0) continue;
            slot += 2;
        }
        ItemStack createButton = this.createItem(Material.ANVIL, "\u00a7a\u00a7l+ \u00d6zel Kit Olu\u015ftur", Arrays.asList("\u00a77Yeni bir \u00f6zel kit olu\u015ftur", "", "\u00a7eT\u0131kla ve olu\u015ftur!"));
        gui.setItem(49, createButton);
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

