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

public class CustomKitCategorySelectionGUI {
    private static final String GUI_TITLE = "\u00a78\u00a7l\u00bb \u00a7d\u00a7lKategori Se\u00e7";

    public CustomKitCategorySelectionGUI(PracticePlugin plugin) {
    }

    public void open(Player player) {
        Inventory gui = Bukkit.createInventory(null, (int)27, (String)GUI_TITLE);
        ItemStack border = this.createItem(Material.GRAY_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < 27; ++i) {
            gui.setItem(i, border);
        }
        gui.setItem(10, this.createItem(Material.NETHERITE_SWORD, "\u00a7eWeapons", Arrays.asList("\u00a77Silahlar\u0131 g\u00f6r")));
        gui.setItem(11, this.createItem(Material.NETHERITE_CHESTPLATE, "\u00a7eArmor", Arrays.asList("\u00a77Z\u0131rhlar\u0131 g\u00f6r")));
        gui.setItem(12, this.createItem(Material.NETHERITE_PICKAXE, "\u00a7eTools", Arrays.asList("\u00a77Ara\u00e7lar\u0131 g\u00f6r")));
        gui.setItem(13, this.createItem(Material.OAK_PLANKS, "\u00a7eBlocks", Arrays.asList("\u00a77Bloklar\u0131 g\u00f6r")));
        gui.setItem(14, this.createItem(Material.GOLDEN_APPLE, "\u00a7eConsumables", Arrays.asList("\u00a77T\u00fcketilebilirleri g\u00f6r")));
        gui.setItem(15, this.createItem(Material.POTION, "\u00a7ePotions", Arrays.asList("\u00a77\u0130ksirleri g\u00f6r")));
        gui.setItem(16, this.createItem(Material.END_CRYSTAL, "\u00a7eSpecial", Arrays.asList("\u00a77\u00d6zel e\u015fyalar\u0131 g\u00f6r")));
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

