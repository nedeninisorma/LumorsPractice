package me.arzolk.practice.listener;

import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.gui.CustomKitCategoryGUI;
import me.arzolk.practice.gui.EnchantmentGUI;
import me.arzolk.practice.util.SoundUtil;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;

public class CustomKitEditorHandler
implements Listener {
    private final PracticePlugin plugin;

    public CustomKitEditorHandler(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }
        Player player = (Player)event.getWhoClicked();
        String title = event.getView().getTitle();
        if (title.contains("Custom Kit Editor")) {
            event.setCancelled(true);
            int slot = event.getSlot();
            ItemStack clickedItem = event.getCurrentItem();
            if (slot >= 0 && slot <= 4) {
                if (event.isLeftClick()) {
                    SoundUtil.playClick(player);
                    if (slot == 4) {
                        new CustomKitCategoryGUI(this.plugin, "Special").open(player);
                    } else {
                        new CustomKitCategoryGUI(this.plugin, "Armor").open(player);
                    }
                } else if (event.isRightClick() && clickedItem != null && clickedItem.getType() != Material.LIGHT_BLUE_STAINED_GLASS_PANE) {
                    SoundUtil.playClick(player);
                    new EnchantmentGUI(this.plugin).open(player, clickedItem);
                }
            } else if (slot >= 9 && slot <= 44) {
                event.setCancelled(false);
            }
        } else if (title.contains("Add Enchantments")) {
            event.setCancelled(true);
            ItemStack clickedItem = event.getCurrentItem();
            if (clickedItem == null || clickedItem.getType() != Material.ENCHANTED_BOOK) {
                return;
            }
            ItemMeta meta = clickedItem.getItemMeta();
            if (meta == null) {
                return;
            }
            String displayName = meta.getDisplayName();
            if (displayName == null || displayName.contains("Geri")) {
                SoundUtil.playClick(player);
                player.closeInventory();
                return;
            }
            Enchantment enchant = this.getEnchantmentFromName(displayName);
            if (enchant == null) {
                return;
            }
            ItemStack targetItem = this.getTargetItemFromEditor(player);
            int targetSlot = this.getTargetSlotFromEditor(player);
            if (targetItem == null) {
                player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cHedef item bulunamad\u0131!");
                return;
            }
            int level = event.isLeftClick() ? 1 : enchant.getMaxLevel();
            ItemMeta targetMeta = targetItem.getItemMeta();
            if (targetMeta != null) {
                if (targetItem.getType() == Material.ENCHANTED_BOOK) {
                    EnchantmentStorageMeta bookMeta = (EnchantmentStorageMeta)targetMeta;
                    bookMeta.addStoredEnchant(enchant, level, true);
                    targetItem.setItemMeta((ItemMeta)bookMeta);
                } else {
                    targetMeta.addEnchant(enchant, level, true);
                    targetItem.setItemMeta(targetMeta);
                }
                player.getOpenInventory().getTopInventory().setItem(targetSlot, targetItem);
                SoundUtil.playSuccess(player);
                player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7a" + this.formatEnchantmentName(enchant.getKey().getKey()) + " \u00a77Level " + level + " eklendi!");
            }
        } else if (title.contains("Change Item Count")) {
            event.setCancelled(true);
            ItemStack clickedItem = event.getCurrentItem();
            if (clickedItem == null) {
                return;
            }
            ItemMeta meta = clickedItem.getItemMeta();
            if (meta == null) {
                return;
            }
            String displayName = meta.getDisplayName();
            if (displayName == null || !displayName.matches("\u00a7e\u00a7l\\d+")) {
                return;
            }
            int count = Integer.parseInt(displayName.replace("\u00a7e\u00a7l", ""));
            ItemStack targetItem = this.getTargetItemFromEditor(player);
            int targetSlot = this.getTargetSlotFromEditor(player);
            if (targetItem == null) {
                player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cHedef item bulunamad\u0131!");
                return;
            }
            targetItem.setAmount(count);
            player.getOpenInventory().getTopInventory().setItem(targetSlot, targetItem);
            SoundUtil.playSuccess(player);
            player.closeInventory();
        } else if (title.contains("Custom Kit -")) {
            String displayName;
            event.setCancelled(true);
            ItemStack clickedItem = event.getCurrentItem();
            if (clickedItem == null) {
                return;
            }
            String string = displayName = clickedItem.getItemMeta() != null ? clickedItem.getItemMeta().getDisplayName() : "";
            if (displayName.contains("Geri")) {
                SoundUtil.playClick(player);
                player.closeInventory();
                return;
            }
            int targetSlot = this.getTargetSlotFromEditor(player);
            ItemStack itemToAdd = clickedItem.clone();
            itemToAdd.setAmount(1);
            if (player.getOpenInventory().getTopInventory() != null) {
                player.getOpenInventory().getTopInventory().setItem(targetSlot, itemToAdd);
                SoundUtil.playSuccess(player);
                player.closeInventory();
            }
        }
    }

    private ItemStack getTargetItemFromEditor(Player player) {
        if (player.getOpenInventory().getTopInventory() != null) {
            for (int i = 0; i <= 4; ++i) {
                ItemStack item = player.getOpenInventory().getTopInventory().getItem(i);
                if (item == null || item.getType() == Material.LIGHT_BLUE_STAINED_GLASS_PANE) continue;
                return item;
            }
        }
        return null;
    }

    private int getTargetSlotFromEditor(Player player) {
        return 0;
    }

    private Enchantment getEnchantmentFromName(String displayName) {
        String name = displayName.replace("\u00a7d\u00a7l", "").replace(" ", "_").toUpperCase();
        try {
            return Enchantment.getByKey((NamespacedKey)NamespacedKey.minecraft((String)name.toLowerCase()));
        } catch (Exception e) {
            return null;
        }
    }

    private String formatEnchantmentName(String key) {
        String name = key.toLowerCase().replace("_", " ");
        String[] words = name.split(" ");
        StringBuilder result = new StringBuilder();
        for (String word : words) {
            if (word.length() <= 0) continue;
            result.append(Character.toUpperCase(word.charAt(0)));
            if (word.length() > 1) {
                result.append(word.substring(1));
            }
            result.append(" ");
        }
        return result.toString().trim();
    }
}

