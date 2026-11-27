package me.arzolk.practice.gui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.kit.Kit;
import me.arzolk.practice.util.KitFilterUtil;
import me.arzolk.practice.util.KitPopularityUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class KitEditorSelectionGUI {
    private final PracticePlugin plugin;
    private static final String GUI_TITLE = "\u00a78\u00a7l\u00bb \u00a7b\u00a7lKit Se\u00e7imi";

    public KitEditorSelectionGUI(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        Inventory gui = Bukkit.createInventory(null, (int)54, (String)GUI_TITLE);
        ItemStack border = this.createItem(Material.GRAY_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < 54; ++i) {
            if (i >= 9 && i < 45 && i % 9 != 0 && i % 9 != 8) continue;
            gui.setItem(i, border);
        }
        List<Kit> kits = KitFilterUtil.getCasualKits(this.plugin);
        kits = KitPopularityUtil.sortKitsByPopularity(this.plugin, kits);
        int slot = 9;
        for (Kit kit : kits) {
            while (slot < 45 && (slot % 9 == 0 || slot % 9 == 8)) {
                ++slot;
            }
            if (slot >= 45) break;
            ItemStack kitItem = kit.getIcon().clone();
            ItemMeta meta = kitItem.getItemMeta();
            if (meta != null) {
                ArrayList<String> lore = new ArrayList<String>(meta.getLore() != null ? meta.getLore() : new ArrayList());
                lore.add("");
                lore.add("\u00a77Bu kiti d\u00fczenle");
                lore.add("\u00a7eT\u0131kla ve d\u00fczenle!");
                meta.setLore(lore);
                kitItem.setItemMeta(meta);
            }
            gui.setItem(slot, kitItem);
            ++slot;
        }
        ItemStack customKitItem = this.createItem(Material.SCULK_SENSOR, "\u00a7d\u00a7lCustom Kit", Arrays.asList("\u00a77Kendi kitini olu\u015ftur", "", "\u00a7eT\u0131kla ve olu\u015ftur!"));
        gui.setItem(53, customKitItem);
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

