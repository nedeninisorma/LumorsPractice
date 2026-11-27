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

public class PartyDisbandConfirmGUI {
    private final PracticePlugin plugin;
    private static final String GUI_TITLE = "\u00a78\u00a7l\u00bb \u00a7c\u00a7lPartiden ayr\u0131lmak istedi\u011fine emin misin?";

    public PartyDisbandConfirmGUI(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        Inventory gui = Bukkit.createInventory(null, (int)45, (String)GUI_TITLE);
        ItemStack grayBlock = this.createItem(Material.GRAY_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < 45; ++i) {
            gui.setItem(i, grayBlock);
        }
        ItemStack yesButton = this.createItem(Material.GREEN_CONCRETE, "\u00a7a\u00a7lEvet", Arrays.asList("\u00a77Partiyi da\u011f\u0131tmak i\u00e7in t\u0131kla"));
        ItemStack noButton = this.createItem(Material.RED_CONCRETE, "\u00a7c\u00a7lHay\u0131r", Arrays.asList("\u00a77\u0130ptal etmek i\u00e7in t\u0131kla"));
        gui.setItem(10, yesButton);
        gui.setItem(11, yesButton);
        gui.setItem(12, yesButton);
        gui.setItem(19, yesButton);
        gui.setItem(20, yesButton);
        gui.setItem(21, yesButton);
        gui.setItem(28, yesButton);
        gui.setItem(29, yesButton);
        gui.setItem(30, yesButton);
        gui.setItem(14, noButton);
        gui.setItem(15, noButton);
        gui.setItem(16, noButton);
        gui.setItem(23, noButton);
        gui.setItem(24, noButton);
        gui.setItem(25, noButton);
        gui.setItem(32, noButton);
        gui.setItem(33, noButton);
        gui.setItem(34, noButton);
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

