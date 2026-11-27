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

public class MainMenuGUI {
    private final PracticePlugin plugin;
    private static final String GUI_TITLE = "\u00a78\u00a7l\u00bb \u00a76\u00a7lPractice Men\u00fcs\u00fc";

    public MainMenuGUI(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        int i;
        Inventory gui = Bukkit.createInventory(null, (int)54, (String)GUI_TITLE);
        ItemStack border = this.createItem(Material.GRAY_STAINED_GLASS_PANE, " ", null);
        for (i = 0; i < 9; ++i) {
            gui.setItem(i, border);
            gui.setItem(i + 45, border);
        }
        for (i = 0; i < 54; i += 9) {
            gui.setItem(i, border);
            gui.setItem(i + 8, border);
        }
        ItemStack unrankedQueue = this.createItem(Material.IRON_SWORD, "\u00a77\u00a7lNormal Kuyruk", Arrays.asList("\u00a77Normal ma\u00e7lara kat\u0131l", "\u00a77ELO sistemi kapal\u0131d\u0131r", "", "\u00a7eT\u0131kla ve kit se\u00e7!"));
        gui.setItem(22, unrankedQueue);
        ItemStack stats = this.createItem(Material.PLAYER_HEAD, "\u00a7b\u00a7l\u0130statistikler", Arrays.asList("\u00a77\u0130statistiklerini g\u00f6r\u00fcnt\u00fcle", "", "\u00a77Kazanma: \u00a7a" + this.plugin.getPlayerDataManager().getWins(player.getUniqueId()), "\u00a77Kaybetme: \u00a7c" + this.plugin.getPlayerDataManager().getLosses(player.getUniqueId()), "", "\u00a7eT\u0131kla ve g\u00f6r\u00fcnt\u00fcle!"));
        gui.setItem(24, stats);
        int requestCount = this.plugin.getDuelManager().getRequests(player).size();
        ItemStack duelRequests = this.createItem(Material.PAPER, "\u00a7d\u00a7lD\u00fcello \u0130stekleri", Arrays.asList("\u00a77Bekleyen d\u00fcello istekleri", "\u00a77\u0130stek say\u0131s\u0131: \u00a7e" + requestCount, "", requestCount > 0 ? "\u00a7aT\u0131kla ve g\u00f6r\u00fcnt\u00fcle!" : "\u00a77Bekleyen istek yok"));
        gui.setItem(30, duelRequests);
        ItemStack settings = this.createItem(Material.REDSTONE, "\u00a7c\u00a7lAyarlar", Arrays.asList("\u00a77Ayarlar\u0131n\u0131 d\u00fczenle", "", "\u00a7eT\u0131kla ve d\u00fczenle!"));
        gui.setItem(31, settings);
        int achievementCount = 0;
        ItemStack achievements = this.createItem(Material.GOLD_BLOCK, "\u00a76\u00a7lBa\u015far\u0131lar", Arrays.asList("\u00a77Kazand\u0131\u011f\u0131n ba\u015far\u0131lar\u0131 g\u00f6r\u00fcnt\u00fcle", "", "\u00a77Ba\u015far\u0131lar: \u00a7e" + achievementCount, "", "\u00a7eT\u0131kla ve g\u00f6r\u00fcnt\u00fcle!"));
        gui.setItem(32, achievements);
        if (this.plugin.getPartyManager().isInParty(player)) {
            ItemStack duoQueue = this.createItem(Material.DIAMOND, "\u00a7b\u00a7l\u00c7iftli Kuyruk", Arrays.asList("\u00a77Parti ile \u00e7iftli kuyru\u011fa gir", "", "\u00a7eT\u0131kla ve kit se\u00e7!"));
            gui.setItem(38, duoQueue);
        }
        ItemStack spectator = this.createItem(Material.ENDER_EYE, "\u00a75\u00a7l\u0130zleyici", Arrays.asList("\u00a77Devam eden ma\u00e7lar\u0131 izle", "", "\u00a7eT\u0131kla ve izle!"));
        gui.setItem(40, spectator);
        ItemStack closeButton = this.createItem(Material.BARRIER, "\u00a7c\u00a7lKapat", Arrays.asList("\u00a77Men\u00fcy\u00fc kapatmak i\u00e7in t\u0131kla"));
        gui.setItem(49, closeButton);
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

