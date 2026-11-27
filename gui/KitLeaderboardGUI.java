package me.arzolk.practice.gui;

import java.util.Arrays;
import java.util.List;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.data.PlayerDataManager;
import me.arzolk.practice.kit.Kit;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class KitLeaderboardGUI {
    private final PracticePlugin plugin;
    private final Kit kit;

    public KitLeaderboardGUI(PracticePlugin plugin, Kit kit) {
        this.plugin = plugin;
        this.kit = kit;
    }

    public void open(Player player) {
        PlayerDataManager.TopPlayer entry;
        int i;
        int i2;
        Inventory gui = Bukkit.createInventory(null, (int)54, (String)("\u00a78\u00a7l\u00bb \u00a76\u00a7l" + this.kit.getDisplayName() + " Liderlik Tablosu"));
        ItemStack border = this.createItem(Material.GRAY_STAINED_GLASS_PANE, " ", null);
        for (i2 = 0; i2 < 9; ++i2) {
            gui.setItem(i2, border);
            gui.setItem(i2 + 45, border);
        }
        for (i2 = 0; i2 < 54; i2 += 9) {
            gui.setItem(i2, border);
            gui.setItem(i2 + 8, border);
        }
        List<PlayerDataManager.TopPlayer> topPlayers = this.plugin.getPlayerDataManager().getTopPlayersByKitWins(this.kit.getName(), 10);
        int playerWins = this.plugin.getPlayerDataManager().getWins(player.getUniqueId());
        int slot = 10;
        for (i = 0; i < 5; ++i) {
            if (i < topPlayers.size()) {
                entry = topPlayers.get(i);
                gui.setItem(slot, this.createLeaderboardItem(i + 1, entry.getName(), entry.getWins()));
            } else {
                gui.setItem(slot, this.createItem(Material.BARRIER, "\u00a77Bo\u015f", Arrays.asList("\u00a77Bu s\u0131rada kimse yok")));
            }
            slot += 2;
        }
        slot = 19;
        for (i = 5; i < 10; ++i) {
            if (i < topPlayers.size()) {
                entry = topPlayers.get(i);
                gui.setItem(slot, this.createLeaderboardItem(i + 1, entry.getName(), entry.getWins()));
            } else {
                gui.setItem(slot, this.createItem(Material.BARRIER, "\u00a77Bo\u015f", Arrays.asList("\u00a77Bu s\u0131rada kimse yok")));
            }
            slot += 2;
        }
        gui.setItem(49, this.createItem(Material.BARRIER, "\u00a7c\u00a7lKapat", Arrays.asList("\u00a77Men\u00fcy\u00fc kapatmak i\u00e7in t\u0131kla")));
        player.openInventory(gui);
    }

    private ItemStack createLeaderboardItem(int position, String name, int wins) {
        Material material = this.getPositionMaterial(position);
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(this.getPositionColor(position) + "#" + position + " " + name);
            meta.setLore(Arrays.asList("\u00a77Kazanma: \u00a7a" + wins));
            item.setItemMeta(meta);
        }
        return item;
    }

    private Material getPositionMaterial(int position) {
        switch (position) {
            case 1: {
                return Material.GOLD_BLOCK;
            }
            case 2: {
                return Material.IRON_BLOCK;
            }
            case 3: {
                return Material.COPPER_BLOCK;
            }
        }
        return Material.STONE;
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

