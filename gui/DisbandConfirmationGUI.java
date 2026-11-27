package me.arzolk.practice.gui;

import java.util.Arrays;
import java.util.List;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.util.SoundUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class DisbandConfirmationGUI {
    public static final String GUI_TITLE = "\u00a78\u00a7l\u00bb \u00a7c\u00a7lPartiyi Da\u011f\u0131t?";

    public DisbandConfirmationGUI(PracticePlugin plugin) {
    }

    public void open(Player player) {
        Inventory gui = Bukkit.createInventory(null, (int)27, (String)GUI_TITLE);
        ItemStack glass = this.createItem(Material.GRAY_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < 27; ++i) {
            gui.setItem(i, glass);
        }
        ItemStack confirm = this.createItem(Material.LIME_WOOL, "\u00a7a\u00a7lEVET", Arrays.asList("\u00a77Partiyi da\u011f\u0131tmak istedi\u011fine", "\u00a77emin misin?", "", "\u00a7eT\u0131kla ve da\u011f\u0131t!"));
        ItemStack cancel = this.createItem(Material.RED_WOOL, "\u00a7c\u00a7lHAYIR", Arrays.asList("\u00a77Vazge\u00e7 ve geri d\u00f6n.", "", "\u00a7eT\u0131kla ve vazge\u00e7!"));
        gui.setItem(11, confirm);
        gui.setItem(15, cancel);
        player.openInventory(gui);
        SoundUtil.playClick(player);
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

