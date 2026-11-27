package me.arzolk.practice.gui;

import java.util.ArrayList;
import java.util.List;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.kit.Kit;
import me.arzolk.practice.util.SoundUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.plugin.Plugin;

public class DuelKitSelectionGUI {
    private final PracticePlugin plugin;
    public static final String GUI_TITLE = "\u00a78\u00a7l\u00bb \u00a7b\u00a7lD\u00fcello Kit Se\u00e7imi";

    public DuelKitSelectionGUI(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    public void open(Player player, Player target) {
        Inventory gui = Bukkit.createInventory(null, (int)54, (String)GUI_TITLE);
        player.setMetadata("duel_target_player", (MetadataValue)new FixedMetadataValue((Plugin)this.plugin, (Object)target.getName()));
        ItemStack border = this.createItem(Material.GRAY_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < 54; ++i) {
            if (i >= 9 && i < 45 && i % 9 != 0 && i % 9 != 8) continue;
            gui.setItem(i, border);
        }
        ArrayList<Kit> kits = new ArrayList<Kit>(this.plugin.getKitManager().getKits());
        int slot = 9;
        for (Kit kit : kits) {
            while (slot < 45 && (slot % 9 == 0 || slot % 9 == 8)) {
                ++slot;
            }
            if (slot >= 45) break;
            ItemStack item = kit.getIcon().clone();
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                meta.setDisplayName("\u00a7e" + kit.getName());
                ArrayList<String> lore = new ArrayList<String>();
                lore.add("");
                lore.add("§7" + target.getName() + " §eadlı oyuncuya");
                lore.add("§edüello teklif etmek için tıkla!");
                meta.setLore(lore);
                item.setItemMeta(meta);
            }
            gui.setItem(slot, item);
            ++slot;
        }
        player.openInventory(gui);
        SoundUtil.playClick(player);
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

