package me.arzolk.practice.listener;

import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.gui.MainMenuGUI;
import me.arzolk.practice.gui.KitEditorSelectionGUI;
import me.arzolk.practice.gui.SettingsGUI;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ArmorMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.trim.ArmorTrim;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.inventory.meta.trim.TrimPattern;

import java.util.Arrays;

public class PlayerListener implements Listener {

    private final PracticePlugin plugin;

    public PlayerListener(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (plugin.getPlayerDataManager() != null) {
            plugin.getPlayerDataManager().loadPlayer(player.getUniqueId());
        }
        
        Location lobby = plugin.getPracticeConfig().getLobbyLocation();
        if (lobby != null) player.teleport(lobby);
        
        givePracticeItems(player);
        if (plugin.getScoreboardManager() != null) {
            plugin.getScoreboardManager().setScoreboardType(player, "lobby");
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        if (plugin.getQueueManager() != null) plugin.getQueueManager().removeFromQueue(player);
        if (plugin.getDuoQueueManager() != null) plugin.getDuoQueueManager().removeFromQueue(player);
        if (plugin.getMatchManager() != null) plugin.getMatchManager().handleQuit(player);
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();
        
        if (item == null || event.getAction() == Action.LEFT_CLICK_AIR || event.getAction() == Action.LEFT_CLICK_BLOCK) return;
        
        if (plugin.getMatchManager().getMatch(player) != null || plugin.getFFAManager().isInFFA(player)) return;

        Material type = item.getType();
        if (type == Material.IRON_SWORD) {
            new MainMenuGUI(plugin).open(player);
        } else if (type == Material.BOOK) {
            new KitEditorSelectionGUI(plugin).open(player);
        } else if (type == Material.REDSTONE) {
            new SettingsGUI(plugin).open(player);
        }
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player) {
            Player player = (Player) event.getEntity();
            if (plugin.getMatchManager().getMatch(player) == null && !plugin.getFFAManager().isInFFA(player)) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onFood(FoodLevelChangeEvent event) {
        if (event.getEntity() instanceof Player) {
            Player player = (Player) event.getEntity();
            if (plugin.getMatchManager().getMatch(player) == null && !plugin.getFFAManager().isInFFA(player)) {
                event.setCancelled(true);
                player.setFoodLevel(20);
            }
        }
    }

    public void givePracticeItems(Player player) {
        player.getInventory().clear();
        player.getInventory().setArmorContents(null);
        player.getInventory().setItemInOffHand(null);

        player.getInventory().setItem(0, createItem(Material.IRON_SWORD, "§a§lMaç Menüsü", "§7Maçlara katılmak için tıklayın."));
        player.getInventory().setItem(1, createItem(Material.BOOK, "§b§lKit Düzenleyici", "§7Kitlerini düzenlemek için tıklayın."));
        player.getInventory().setItem(4, createItem(Material.NAME_TAG, "§d§lParti Menüsü", "§7Parti işlemlerini yönetin."));
        player.getInventory().setItem(7, createItem(Material.PLAYER_HEAD, "§e§lProfil", "§7İstatistiklerini gör."));
        player.getInventory().setItem(8, createItem(Material.REDSTONE, "§c§lAyarlar", "§7Oyun ayarlarını düzenle."));

        player.updateInventory();
    }

    public void applyTrimsToEquippedArmor(Player player, String patternName, String materialName) {
        if (patternName == null || materialName == null) return;
        
        ItemStack[] armor = player.getInventory().getArmorContents();
        boolean changed = false;
        
        for (ItemStack item : armor) {
            if (item != null && !item.getType().isAir()) {
                ItemMeta meta = item.getItemMeta();
                if (meta instanceof ArmorMeta) {
                    ArmorMeta armorMeta = (ArmorMeta) meta;
                    try {
                        TrimPattern pattern = Registry.TRIM_PATTERN.get(NamespacedKey.minecraft(patternName.toLowerCase()));
                        TrimMaterial material = Registry.TRIM_MATERIAL.get(NamespacedKey.minecraft(materialName.toLowerCase()));
                        if (pattern != null && material != null) {
                            armorMeta.setTrim(new ArmorTrim(material, pattern));
                            item.setItemMeta(armorMeta);
                            changed = true;
                        }
                    } catch (Exception ignored) {}
                }
            }
        }
        
        if (changed) {
            player.getInventory().setArmorContents(armor);
        }
    }

    private ItemStack createItem(Material material, String name, String lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            meta.setLore(Arrays.asList(lore));
            item.setItemMeta(meta);
        }
        return item;
    }
}
