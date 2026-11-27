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

public class PartyManageGUI {
    private final PracticePlugin plugin;
    private static final String GUI_TITLE = "\u00a78\u00a7l\u00bb \u00a7d\u00a7lPartiyi Y\u00f6net";

    public PartyManageGUI(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        Inventory gui = Bukkit.createInventory(null, (int)27, (String)GUI_TITLE);
        ItemStack glass = this.createItem(Material.GRAY_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < 27; ++i) {
            gui.setItem(i, glass);
        }
        ItemStack advertisement = this.createItem(Material.PAPER, "\u00a7e\u00a7lDuyuru", Arrays.asList("\u00a77Parti duyurusunu", "\u00a77sohbete yay\u0131nla", "", "\u00a7eT\u0131kla ve duyur!"));
        gui.setItem(11, advertisement);
        ItemStack partyEvents = this.createItem(Material.FIREWORK_ROCKET, "\u00a76\u00a7lParti Olaylar\u0131", Arrays.asList("\u00a77Parti olaylar\u0131n\u0131 g\u00f6r\u00fcnt\u00fcle", "", "\u00a7eT\u0131kla ve g\u00f6r\u00fcnt\u00fcle!"));
        gui.setItem(13, partyEvents);
        ItemStack otherParties = this.createItem(Material.PLAYER_HEAD, "\u00a7b\u00a7lDi\u011fer Partiler", Arrays.asList("\u00a77Di\u011fer partileri g\u00f6r\u00fcnt\u00fcle", "\u00a77ve d\u00fcello g\u00f6nder", "", "\u00a7eT\u0131kla ve g\u00f6r\u00fcnt\u00fcle!"));
        gui.setItem(15, otherParties);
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

