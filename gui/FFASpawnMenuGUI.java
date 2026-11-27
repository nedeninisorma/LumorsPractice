package me.arzolk.practice.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.arena.FFAArena;
import me.arzolk.practice.util.SoundUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class FFASpawnMenuGUI {
    private final PracticePlugin plugin;
    private final FFAArena arena;
    private static final String GUI_TITLE = "§8Spawn Noktası Seç";

    public FFASpawnMenuGUI(PracticePlugin plugin, FFAArena arena) {
        this.plugin = plugin;
        this.arena = arena;
    }

    public void open(Player player) {
        Inventory gui = Bukkit.createInventory(null, 54, GUI_TITLE + " - " + arena.getName());
        
        ItemStack border = createItem(Material.GRAY_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < 54; i++) {
            if (i < 9 || i >= 45 || i % 9 == 0 || (i + 1) % 9 == 0) {
                gui.setItem(i, border);
            }
        }

        Map<Integer, FFAArena.SpawnConfig> configs = arena.getSpawnConfigs();
        for (int i = 0; i < arena.getSpawns().size(); i++) {
            if (arena.getSpawn(i) == null) continue;
            
            FFAArena.SpawnConfig config = configs.get(i);
            int slot = (config != null) ? config.getSlot() : (10 + i); 
            // Clamp slot to valid range
            if (slot < 0 || slot >= 54) slot = 10 + i;
            
            String name = (config != null) ? ChatColor.translateAlternateColorCodes('&', config.getName()) : "§aSpawn #" + (i + 1);
            List<String> lore = new ArrayList<>();
            if (config != null && config.getLore() != null) {
                for (String line : config.getLore()) {
                    lore.add(ChatColor.translateAlternateColorCodes('&', line));
                }
            } else {
                lore.add("§7Işınlanmak için tıkla!");
            }
            
            gui.setItem(slot, createItem(Material.ENDER_PEARL, name, lore));
        }

        player.openInventory(gui);
    }

    public void handleClick(Player player, int slot, ClickType clickType, ItemStack item, InventoryClickEvent event) {
        event.setCancelled(true);
        if (item == null || item.getType() == Material.GRAY_STAINED_GLASS_PANE) return;

        Map<Integer, FFAArena.SpawnConfig> configs = arena.getSpawnConfigs();
        for (int i = 0; i < arena.getSpawns().size(); i++) {
            FFAArena.SpawnConfig config = configs.get(i);
            int configSlot = (config != null) ? config.getSlot() : (10 + i);
            
            if (slot == configSlot) {
                player.teleport(arena.getSpawn(i));
                player.sendMessage(plugin.getPracticeConfig().getPrefix() + "§aIşınlandın!");
                SoundUtil.playClick(player);
                player.closeInventory();
                return;
            }
        }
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
