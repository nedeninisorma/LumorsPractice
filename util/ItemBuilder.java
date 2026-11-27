package me.arzolk.practice.util;

import java.util.ArrayList;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class ItemBuilder {
    private final ItemStack item;
    private final ItemMeta meta;

    public ItemBuilder(Material material) {
        this.item = new ItemStack(material);
        this.meta = this.item.getItemMeta();
    }

    public ItemBuilder name(String name) {
        if (this.meta != null) {
            this.meta.setDisplayName(ChatColor.translateAlternateColorCodes((char)'&', (String)name));
        }
        return this;
    }

    public ItemBuilder lore(String ... lore) {
        if (this.meta != null) {
            ArrayList<String> loreList = new ArrayList<String>();
            for (String line : lore) {
                loreList.add(ChatColor.translateAlternateColorCodes((char)'&', (String)line));
            }
            this.meta.setLore(loreList);
        }
        return this;
    }

    public ItemStack build() {
        if (this.meta != null) {
            this.item.setItemMeta(this.meta);
        }
        return this.item;
    }
}

