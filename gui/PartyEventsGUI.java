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

public class PartyEventsGUI {
    private final PracticePlugin plugin;
    private static final String GUI_TITLE = "\u00a78\u00a7l\u00bb \u00a76\u00a7lParti Olaylar\u0131";

    public PartyEventsGUI(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        Inventory gui = Bukkit.createInventory(null, (int)27, (String)GUI_TITLE);
        ItemStack glass = this.createItem(Material.GRAY_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < 27; ++i) {
            gui.setItem(i, glass);
        }
        ItemStack partySplit = this.createItem(Material.DIAMOND_SWORD, "\u00a7b\u00a7lParti B\u00f6lme", Arrays.asList("\u00a77Partini iki tak\u0131ma b\u00f6l", "", "\u00a7eT\u0131kla ve ba\u015flat!"));
        gui.setItem(11, partySplit);
        ItemStack partyFFA = this.createItem(Material.IRON_SWORD, "\u00a7c\u00a7lParti FFA", Arrays.asList("\u00a77Partideki herkes", "\u00a77birbiriyle sava\u015f\u0131r", "", "\u00a7eT\u0131kla ve ba\u015flat!"));
        gui.setItem(13, partyFFA);
        ItemStack redOver = this.createItem(Material.REDSTONE, "\u00a74\u00a7lK\u0131rm\u0131z\u0131 Bitti", Arrays.asList("\u00a77Bir dizi 1v1 ma\u00e7\u0131", "\u00a77kazanan kalana kadar", "", "\u00a7eT\u0131kla ve ba\u015flat!"));
        gui.setItem(15, redOver);
        ItemStack back = this.createItem(Material.ARROW, "\u00a77\u00a7lGeri", Arrays.asList("\u00a77\u00d6nceki men\u00fcye d\u00f6n", "", "\u00a7eT\u0131kla ve geri d\u00f6n!"));
        gui.setItem(18, back);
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

