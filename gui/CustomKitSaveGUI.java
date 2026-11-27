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

public class CustomKitSaveGUI {
    private final PracticePlugin plugin;
    private static final String GUI_TITLE = "\u00a78\u00a7l\u00bb \u00a7d\u00a7l\u00d6zel Kit Kaydet";

    public CustomKitSaveGUI(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        Inventory gui = Bukkit.createInventory(null, (int)27, (String)GUI_TITLE);
        ItemStack glass = this.createItem(Material.GRAY_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < 27; ++i) {
            gui.setItem(i, glass);
        }
        ItemStack nameItem = this.createItem(Material.NAME_TAG, "\u00a7e\u00a7lKit \u0130smi", Arrays.asList("\u00a77Kit i\u00e7in bir isim girin", "\u00a77Chat'e yaz\u0131n:", "\u00a7e/customkit save <isim>", "", "\u00a77\u00d6rnek: \u00a7e/customkit save MyKit"));
        gui.setItem(11, nameItem);
        ItemStack iconItem = this.createItem(Material.DIAMOND_SWORD, "\u00a7b\u00a7lKit \u0130konu", Arrays.asList("\u00a77Kit ikonu se\u00e7in", "\u00a77Elinde tuttu\u011fun item", "\u00a77kit ikonu olacak", "", "\u00a7eItem'i eline al ve", "\u00a7e/customkit icon <isim> yaz"));
        gui.setItem(15, iconItem);
        ItemStack saveButton = this.createItem(Material.EMERALD_BLOCK, "\u00a7a\u00a7l\u2713 Kaydet", Arrays.asList("\u00a77Kit'i kaydet", "", "\u00a7a\u00d6nce isim ve ikon se\u00e7in!"));
        gui.setItem(22, saveButton);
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

