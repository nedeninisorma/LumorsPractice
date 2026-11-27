package me.arzolk.practice.gui;

import java.util.Arrays;
import java.util.List;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.tournament.Tournament;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class TournamentRewardGUI {
    private final PracticePlugin plugin;
    private final Tournament tournament;
    private static final String GUI_TITLE = "\u00a78\u00a7l\u00bb \u00a76\u00a7lTurnuva \u00d6d\u00fcl\u00fc Se\u00e7";

    public TournamentRewardGUI(PracticePlugin plugin, Tournament tournament) {
        this.plugin = plugin;
        this.tournament = tournament;
    }

    public void open(Player player) {
        Inventory gui = Bukkit.createInventory(null, (int)27, (String)GUI_TITLE);
        ItemStack border = this.createItem(Material.GRAY_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < 27; ++i) {
            if (i >= 9 && i < 18 && i % 9 != 0 && i % 9 != 8) continue;
            gui.setItem(i, border);
        }
        ItemStack vip = this.createItem(Material.DIAMOND, "\u00a7b\u00a7lVIP", Arrays.asList("\u00a77VIP seviyesi \u00f6d\u00fcl\u00fc se\u00e7", "", "\u00a7eT\u0131kla ve se\u00e7!"));
        gui.setItem(10, vip);
        ItemStack realMoney = this.createItem(Material.GOLD_INGOT, "\u00a76\u00a7lGer\u00e7ek Para", Arrays.asList("\u00a77Ger\u00e7ek para \u00f6d\u00fcl\u00fc se\u00e7", "", "\u00a7eT\u0131kla ve se\u00e7!"));
        gui.setItem(13, realMoney);
        ItemStack gameMoney = this.createItem(Material.EMERALD, "\u00a7a\u00a7lOyun Paras\u0131", Arrays.asList("\u00a77Oyun paras\u0131 \u00f6d\u00fcl\u00fc se\u00e7", "", "\u00a7eT\u0131kla ve se\u00e7!"));
        gui.setItem(16, gameMoney);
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

