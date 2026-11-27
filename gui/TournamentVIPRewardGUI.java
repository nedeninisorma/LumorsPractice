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

public class TournamentVIPRewardGUI {
    private final PracticePlugin plugin;
    private final Tournament tournament;
    private static final String GUI_TITLE = "\u00a78\u00a7l\u00bb \u00a7b\u00a7lVIP Seviyesi Se\u00e7";

    public TournamentVIPRewardGUI(PracticePlugin plugin, Tournament tournament) {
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
        ItemStack lvip = this.createItem(Material.DIAMOND_BLOCK, "\u00a75\u00a7lLVip", Arrays.asList("\u00a77En y\u00fcksek VIP seviyesi", "", "\u00a7eT\u0131kla ve se\u00e7!"));
        gui.setItem(10, lvip);
        ItemStack mvipPlus = this.createItem(Material.EMERALD_BLOCK, "\u00a7d\u00a7lMVip+", Arrays.asList("\u00a77MVip+ seviyesi", "", "\u00a7eT\u0131kla ve se\u00e7!"));
        gui.setItem(11, mvipPlus);
        ItemStack mvip = this.createItem(Material.GOLD_BLOCK, "\u00a76\u00a7lMVip", Arrays.asList("\u00a77MVip seviyesi", "", "\u00a7eT\u0131kla ve se\u00e7!"));
        gui.setItem(12, mvip);
        ItemStack vipPlus = this.createItem(Material.IRON_BLOCK, "\u00a7b\u00a7lVip+", Arrays.asList("\u00a77Vip+ seviyesi", "", "\u00a7eT\u0131kla ve se\u00e7!"));
        gui.setItem(13, vipPlus);
        ItemStack vip = this.createItem(Material.COAL_BLOCK, "\u00a7a\u00a7lVip", Arrays.asList("\u00a77Vip seviyesi", "", "\u00a7eT\u0131kla ve se\u00e7!"));
        gui.setItem(14, vip);
        ItemStack back = this.createItem(Material.ARROW, "\u00a77\u00a7lGeri", Arrays.asList("\u00a77\u00d6nceki men\u00fcye d\u00f6n"));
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

