package me.arzolk.practice.gui;

import java.util.Arrays;
import java.util.List;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.data.PlayerDataManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

public class WinsLeaderboardGUI {
    private final PracticePlugin plugin;
    private static final String GUI_TITLE = "\u00a78\u00a7l\u00bb \u00a76\u00a7lKazanma Liderlik Tablosu";

    public WinsLeaderboardGUI(PracticePlugin plugin) {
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
        PlayerDataManager pdm = this.plugin.getPlayerDataManager();
        List<PlayerDataManager.TopPlayer> topPlayers = pdm.getTopPlayers("wins", 10);
        int playerRank = pdm.getPlayerRank(player.getUniqueId(), "wins");
        int playerWins = pdm.getWins(player.getUniqueId());
        int slot = 10;
        for (int i2 = 0; i2 < 10; ++i2) {
            if (i2 < topPlayers.size()) {
                PlayerDataManager.TopPlayer entry = topPlayers.get(i2);
                gui.setItem(slot, this.createPlayerHead(entry.getName(), i2 + 1, entry.getWins()));
            } else {
                gui.setItem(slot, this.createItem(Material.BARRIER, "\u00a77Bo\u015f", Arrays.asList("\u00a77Bu s\u0131rada kimse yok")));
            }
            if (((slot += 2) - 10) % 9 != 0) continue;
            slot += 2;
        }
        if (playerRank > 0) {
            ItemStack close = this.createItem(Material.BARRIER, "\u00a7c\u00a7lKapat", Arrays.asList("\u00a77Men\u00fcy\u00fc kapatmak i\u00e7in t\u0131kla", "", "\u00a77Senin S\u0131ran: \u00a7e#" + playerRank, "\u00a77Senin Kazanman: \u00a7a" + playerWins));
            gui.setItem(49, close);
        } else {
            gui.setItem(49, this.createItem(Material.BARRIER, "\u00a7c\u00a7lKapat", Arrays.asList("\u00a77Men\u00fcy\u00fc kapatmak i\u00e7in t\u0131kla")));
        }
        player.openInventory(gui);
    }

    private ItemStack createPlayerHead(String name, int position, int wins) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta)head.getItemMeta();
        if (meta != null) {
            meta.setOwningPlayer(Bukkit.getOfflinePlayer((String)name));
            meta.setDisplayName(this.getPositionColor(position) + "#" + position + " \u00a77- " + name);
            meta.setLore(Arrays.asList("\u00a77S\u0131ra: \u00a7e#" + position, "\u00a77Kazanma: \u00a7a" + wins));
            head.setItemMeta((ItemMeta)meta);
        }
        return head;
    }

    private String getPositionColor(int position) {
        switch (position) {
            case 1: {
                return "\u00a76\u00a7l";
            }
            case 2: {
                return "\u00a77\u00a7l";
            }
            case 3: {
                return "\u00a7c\u00a7l";
            }
        }
        return "\u00a7e";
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

