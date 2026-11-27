package me.arzolk.practice.listener;

import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.gui.CrystalKitEditorGUI;
import me.arzolk.practice.gui.CrystalFFAKitEditorGUI;
import me.arzolk.practice.gui.TrimEditorGUI;
import me.arzolk.practice.gui.CrystalLayoutGUI;
import me.arzolk.practice.kit.Kit;
import me.arzolk.practice.util.SoundUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;

import java.util.UUID;

public class CrystalKitEditorListener implements Listener {

    private final PracticePlugin plugin;

    public CrystalKitEditorListener(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();
        String title = event.getView().getTitle();
        ItemStack clickedItem = event.getCurrentItem();
        int slot = event.getRawSlot();
        Inventory topInventory = event.getView().getTopInventory();

        // --- CRYSTAL KIT EDITOR ---
        if (title.contains("Crystal Düzenleyici:")) {
            event.setCancelled(true);
            if (clickedItem == null) return;

            // Tab Navigation
            if (slot == 8) {
                boolean active = player.hasMetadata("crystal_misc_toggle") && player.getMetadata("crystal_misc_toggle").get(0).asBoolean();
                player.setMetadata("crystal_misc_toggle", new FixedMetadataValue(plugin, !active));
                refreshCrystalEditor(player);
                return;
            }

            if (slot == 17) { refreshCrystalEditor(player, CrystalKitEditorGUI.Tab.MELEE); return; }
            if (slot == 26) { refreshCrystalEditor(player, CrystalKitEditorGUI.Tab.UTILITIES); return; }
            if (slot == 35) { refreshCrystalEditor(player, CrystalKitEditorGUI.Tab.CONSUMABLES); return; }

            // Trim Editor
            if (slot == 45) {
                if (player.hasPermission("practice.trim")) {
                    String kitName = player.getMetadata("editing_kit").get(0).asString();
                    Kit kit = plugin.getKitManager().getKit(kitName);
                    new TrimEditorGUI(plugin).open(player, kit);
                } else {
                    player.sendMessage("§cBu özelliği kullanmak için VIP rütbesine ihtiyacınız var!");
                }
                return;
            }

            // Back to selection
            if (slot == 53) {
                player.removeMetadata("editing_kit_initialized", plugin);
                new CrystalLayoutGUI(plugin).open(player);
                return;
            }

            // Logic for copying/dropping items from top inventory to bottom
            if (slot < topInventory.getSize()) {
                if (event.getClick() == ClickType.RIGHT) {
                    // Copy functionality
                    ItemStack clone = clickedItem.clone();
                    player.getInventory().addItem(clone);
                    SoundUtil.playClick(player);
                } else if (event.getClick() == ClickType.LEFT || event.getClick() == ClickType.SHIFT_LEFT) {
                    // Standard move
                    ItemStack clone = clickedItem.clone();
                    player.getInventory().addItem(clone);
                    SoundUtil.playClick(player);
                }
            } else {
                // Clicking in player inventory
                if (event.getClick() == ClickType.SHIFT_LEFT || event.getClick() == ClickType.SHIFT_RIGHT) {
                    event.setCancelled(false);
                } else {
                    event.setCancelled(false);
                }
            }
        }

        // --- CRYSTAL FFA EDITOR ---
        else if (title.contains("Crystal FFA Düzenleyici:")) {
            event.setCancelled(true);
            if (clickedItem == null) return;

            if (slot == 8) {
                boolean active = player.hasMetadata("crystal_ffa_misc_toggle") && player.getMetadata("crystal_ffa_misc_toggle").get(0).asBoolean();
                player.setMetadata("crystal_ffa_misc_toggle", new FixedMetadataValue(plugin, !active));
                refreshCrystalFFAEditor(player);
                return;
            }

            if (slot == 17) { refreshCrystalFFAEditor(player, CrystalFFAKitEditorGUI.Tab.MELEE); return; }
            if (slot == 26) { refreshCrystalFFAEditor(player, CrystalFFAKitEditorGUI.Tab.UTILITIES); return; }
            if (slot == 35) { refreshCrystalFFAEditor(player, CrystalFFAKitEditorGUI.Tab.CONSUMABLES); return; }

            if (slot == 45) {
                if (player.hasPermission("practice.trim")) {
                    String kitName = player.getMetadata("editing_kit").get(0).asString();
                    Kit kit = plugin.getKitManager().getKit(kitName);
                    new TrimEditorGUI(plugin).open(player, kit);
                } else {
                    player.sendMessage("§cBu özelliği kullanmak için VIP rütbesine ihtiyacınız var!");
                }
                return;
            }

            // Save and Exit
            if (slot == 53) {
                String activeKit = player.getMetadata("editing_kit").get(0).asString();
                plugin.getPlayerDataManager().savePlayerKit(player.getUniqueId(), activeKit, 
                    player.getInventory().getArmorContents(), 
                    player.getInventory().getContents(), 
                    player.getInventory().getItemInOffHand(), 
                    null, null); // Trims are saved separately or loaded from kit
                player.removeMetadata("editing_kit_initialized", plugin);
                player.closeInventory();
                SoundUtil.playSuccess(player);
                player.sendMessage("§aKit düzeni başarıyla kaydedildi!");
                return;
            }

            if (slot < topInventory.getSize()) {
                if (event.getClick() == ClickType.RIGHT) {
                    ItemStack clone = clickedItem.clone();
                    player.getInventory().addItem(clone);
                    SoundUtil.playClick(player);
                } else {
                    ItemStack clone = clickedItem.clone();
                    player.getInventory().addItem(clone);
                    SoundUtil.playClick(player);
                }
            } else {
                event.setCancelled(false);
            }
        }

        // --- TRIM EDITOR ---
        else if (title.contains("Trim Düzenleyici:")) {
            event.setCancelled(true);
            if (clickedItem == null || clickedItem.getType() == Material.GRAY_STAINED_GLASS_PANE) return;

            String kitName = player.getMetadata("editing_kit").get(0).asString();
            String page = player.getMetadata("trim_page").get(0).asString();

            if (slot == 45) { // Back
                Kit kit = plugin.getKitManager().getKit(kitName);
                if (kitName.contains("ffa")) {
                    new CrystalFFAKitEditorGUI(plugin).open(player, kit, CrystalFFAKitEditorGUI.Tab.MELEE);
                } else {
                    new CrystalKitEditorGUI(plugin).open(player, kit, CrystalKitEditorGUI.Tab.MELEE);
                }
                return;
            }

            if (slot == 53) { // Switch Page
                Kit kit = plugin.getKitManager().getKit(kitName);
                new TrimEditorGUI(plugin).open(player, kit, page.equals("PATTERNS") ? TrimEditorGUI.Page.MATERIALS : TrimEditorGUI.Page.PATTERNS);
                return;
            }

            if (slot == 49) { // Reset
                plugin.getPlayerDataManager().updatePlayerKitTrim(player.getUniqueId(), kitName, null, null);
                SoundUtil.playClick(player);
                refreshTrimEditor(player);
                return;
            }

            // Apply Template/Material
            String name = clickedItem.getItemMeta().getDisplayName().replace("§a» ", "").replace("§e", "");
            if (page.equals("PATTERNS")) {
                plugin.getPlayerDataManager().updatePlayerKitTrim(player.getUniqueId(), kitName, name, null);
            } else {
                plugin.getPlayerDataManager().updatePlayerKitTrim(player.getUniqueId(), kitName, null, name);
            }
            SoundUtil.playSuccess(player);
            refreshTrimEditor(player);
        }

        // --- CRYSTAL LAYOUT SELECTION ---
        else if (title.contains("Crystal Kit Seçimi")) {
            event.setCancelled(true);
            if (clickedItem == null || clickedItem.getType() == Material.GRAY_STAINED_GLASS_PANE) return;

            if (slot == 49) {
                player.closeInventory();
                return;
            }

            if (slot >= 10 && slot <= 16 && slot % 2 == 0) {
                int layoutId = (slot - 10) / 2 + 1;
                if (event.getClick() == ClickType.LEFT) {
                    plugin.getPlayerDataManager().setActiveCrystalLayout(player.getUniqueId(), layoutId);
                    SoundUtil.playSuccess(player);
                    new CrystalLayoutGUI(plugin).open(player);
                } else if (event.getClick() == ClickType.RIGHT) {
                    Kit kit = plugin.getKitManager().getKit("crystal");
                    new CrystalKitEditorGUI(plugin).open(player, kit, CrystalKitEditorGUI.Tab.MELEE);
                }
            }
        }
    }

    private void refreshCrystalEditor(Player player) {
        String tabStr = player.getMetadata("crystal_tab").get(0).asString();
        refreshCrystalEditor(player, CrystalKitEditorGUI.Tab.valueOf(tabStr));
    }

    private void refreshCrystalEditor(Player player, CrystalKitEditorGUI.Tab tab) {
        Kit kit = plugin.getKitManager().getKit("crystal");
        new CrystalKitEditorGUI(plugin).open(player, kit, tab);
    }

    private void refreshCrystalFFAEditor(Player player) {
        String tabStr = player.getMetadata("crystal_ffa_tab").get(0).asString();
        refreshCrystalFFAEditor(player, CrystalFFAKitEditorGUI.Tab.valueOf(tabStr));
    }

    private void refreshCrystalFFAEditor(Player player, CrystalFFAKitEditorGUI.Tab tab) {
        Kit kit = plugin.getKitManager().getKit("crystal");
        new CrystalFFAKitEditorGUI(plugin).open(player, kit, tab);
    }

    private void refreshTrimEditor(Player player) {
        String kitName = player.getMetadata("editing_kit").get(0).asString();
        String pageStr = player.getMetadata("trim_page").get(0).asString();
        Kit kit = plugin.getKitManager().getKit(kitName);
        new TrimEditorGUI(plugin).open(player, kit, TrimEditorGUI.Page.valueOf(pageStr));
    }
}
