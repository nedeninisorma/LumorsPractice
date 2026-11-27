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

public class ItemCountGUI {
    private final PracticePlugin plugin;
    private final ItemStack targetItem;
    private final int targetSlot;
    private static final String GUI_TITLE = "\u00a78\u00a7l\u00bb \u00a7d\u00a7lChange Item Count";

    public ItemCountGUI(PracticePlugin plugin, ItemStack targetItem, int targetSlot) {
        this.plugin = plugin;
        this.targetItem = targetItem;
        this.targetSlot = targetSlot;
    }

    public void open(Player player) {
        Inventory gui = Bukkit.createInventory(null, (int)27, (String)GUI_TITLE);
        ItemStack glass = this.createItem(Material.LIGHT_BLUE_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < 27; ++i) {
            gui.setItem(i, glass);
        }
        int[] counts = new int[]{1, 8, 16, 32, 64};
        int[] slots = new int[]{11, 12, 13, 14, 15};
        for (int i = 0; i < counts.length; ++i) {
            ItemStack countItem = this.targetItem.clone();
            countItem.setAmount(counts[i]);
            ItemMeta meta = countItem.getItemMeta();
            if (meta != null) {
                meta.setDisplayName("\u00a7e\u00a7l" + counts[i]);
                meta.setLore(Arrays.asList("\u00a77T\u0131kla ve say\u0131y\u0131 ayarla"));
                countItem.setItemMeta(meta);
            }
            gui.setItem(slots[i], countItem);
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

    public ItemStack getTargetItem() {
        return this.targetItem;
    }

    public int getTargetSlot() {
        return this.targetSlot;
    }
}

