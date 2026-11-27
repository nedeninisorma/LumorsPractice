package me.arzolk.practice.gui;

import java.util.ArrayList;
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

public class LeaderboardSelectionGUI {
    private final PracticePlugin plugin;
    private static final String GUI_TITLE = "\u00a78\u00a7l\u00bb \u00a7e\u00a7lNormal Liderlik Tablosu";

    public LeaderboardSelectionGUI(PracticePlugin plugin) {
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
        PlayerDataManager pdm = this.plugin.getPlayerDataManager();
        int slot = 9;
        for (Kit kit : kits) {
            while (slot < 45 && (slot % 9 == 0 || slot % 9 == 8)) {
                ++slot;
            }
            if (slot >= 45) break;
            ItemStack kitItem = kit.getIcon().clone();
            ItemMeta meta = kitItem.getItemMeta();
            if (meta != null) {
                ArrayList<String> lore = new ArrayList<String>();
                lore.add("");
                List<PlayerDataManager.TopPlayer> topPlayers = pdm.getTopPlayersByKitWins(kit.getName(), 10);
                for (int i = 0; i < 10; ++i) {
                    if (i < topPlayers.size()) {
                        PlayerDataManager.TopPlayer entry = topPlayers.get(i);
                        lore.add("§7" + (i + 1) + ". §e" + entry.getName() + " §7- §d" + entry.getWins() + " kazanma");
                        continue;
                    }
                    lore.add("§7" + (i + 1) + ". §7Boş");
                }
                int playerWins = pdm.getKitWins(player.getUniqueId(), kit.getName());
                int playerRank = pdm.getPlayerKitRank(player.getUniqueId(), kit.getName());
                lore.add("");
                lore.add("§7Senin Kazanman: §d" + playerWins + " §7(#" + String.valueOf(playerRank > 0 ? Integer.valueOf(playerRank) : "?") + ")");
                meta.setLore(lore);
                kitItem.setItemMeta(meta);
            }
            gui.setItem(slot, kitItem);
            ++slot;
        }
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

