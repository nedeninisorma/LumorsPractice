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

public class TournamentRealMoneyRewardGUI {
    private final PracticePlugin plugin;
    private final Tournament tournament;
    private static final String GUI_TITLE = "\u00a78\u00a7l\u00bb \u00a76\u00a7lGer\u00e7ek Para Se\u00e7";

    public TournamentRealMoneyRewardGUI(PracticePlugin plugin, Tournament tournament) {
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
        ItemStack amount250 = this.createItem(Material.GOLD_INGOT, "\u00a76\u00a7l250 TL", Arrays.asList("\u00a77250 TL \u00f6d\u00fcl", "", "\u00a7eT\u0131kla ve se\u00e7!"));
        gui.setItem(10, amount250);
        ItemStack amount500 = this.createItem(Material.GOLD_BLOCK, "\u00a76\u00a7l500 TL", Arrays.asList("\u00a77500 TL \u00f6d\u00fcl", "", "\u00a7eT\u0131kla ve se\u00e7!"));
        gui.setItem(11, amount500);
        ItemStack amount100 = this.createItem(Material.GOLD_NUGGET, "\u00a76\u00a7l100 TL", Arrays.asList("\u00a77100 TL \u00f6d\u00fcl", "", "\u00a7eT\u0131kla ve se\u00e7!"));
        gui.setItem(12, amount100);
        ItemStack custom = this.createItem(Material.ANVIL, "\u00a7e\u00a7l\u00d6zel Miktar", Arrays.asList("\u00a77\u00d6zel miktar girin", "", "\u00a7eT\u0131kla ve miktar girin!"));
        gui.setItem(13, custom);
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

