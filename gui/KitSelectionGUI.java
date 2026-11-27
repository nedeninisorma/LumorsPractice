package me.arzolk.practice.gui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.data.PlayerDataManager;
import me.arzolk.practice.kit.Kit;
import me.arzolk.practice.util.KitFilterUtil;
import me.arzolk.practice.util.KitPopularityUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class KitSelectionGUI {
    private final PracticePlugin plugin;
    private static final String GUI_TITLE = "\u00a78\u00a7l\u00bb \u00a76\u00a7lMa\u00e7 Kuyru\u011fu";

    public KitSelectionGUI(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        String title = "\u00a78\u00a7l\u00bb \u00a7a\u00a7l\ud83d\udde1 S\u0131raya Gir";
        Inventory gui = Bukkit.createInventory(null, (int)54, (String)title);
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
                Object kitName = kit.getName();
                if (((String)kitName).length() > 0) {
                    kitName = ((String)kitName).substring(0, 1).toUpperCase() + ((String)kitName).substring(1).toLowerCase();
                }
                String colorCode = me.arzolk.practice.util.StringUtil.translateHexColors(kit.getColor());
                String displayName = colorCode + "\u00a7l" + (String)kitName;
                meta.setDisplayName(displayName);
                int playingCount = this.plugin.getMatchManager().getPlayersInKitMatches(kit.getName());
                int queuingCount = this.plugin.getQueueManager().getQueueSize(kit.getName(), false);
                kitItem.setAmount(Math.max(1, Math.min(64, playingCount)));
                ArrayList<String> lore = new ArrayList<String>();
                lore.add("");
                lore.add(colorCode + "\u25cf \u00a77Sava\u015fta: \u00a7f" + playingCount);
                lore.add(colorCode + "\u25cf \u00a77S\u0131rada: \u00a7f" + queuingCount);
                lore.add("");
                int dailyStreak = this.plugin.getPlayerDataManager().getKitDailyStreak(player.getUniqueId(), kit.getName());
                lore.add(colorCode + "G\u00fcnl\u00fck Seri: " + colorCode + dailyStreak);
                lore.add("");
                List<PlayerDataManager.TopPlayer> topPlayers = this.plugin.getPlayerDataManager().getTopPlayersByKitDailyWins(kit.getName(), 3);
                for (int i = 0; i < 3; ++i) {
                    if (i < topPlayers.size()) {
                        PlayerDataManager.TopPlayer tp = topPlayers.get(i);
                        lore.add(colorCode + (i + 1) + ". " + colorCode + tp.getName() + " \u00a77(" + colorCode + tp.getWins() + "\u00a77)");
                        continue;
                    }
                    lore.add("\u00a77" + (i + 1) + ". \u00a77Bo\u015f");
                }
                lore.add("");
                lore.add(colorCode + "S\u0131raya girmek i\u00e7in t\u0131kla!");
                meta.setLore(lore);
                kitItem.setItemMeta(meta);
            }
            gui.setItem(slot, kitItem);
            ++slot;
        }
        ItemStack customKitItem = this.createItem(Material.SCULK_SENSOR, "\u00a7d\u00a7l\u00d6zel Kit", Arrays.asList("\u00a77Kendi kitini olu\u015ftur", "", "\u00a7eT\u0131kla ve olu\u015ftur!"));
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

