package me.arzolk.practice.gui;

import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.util.SoundUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;
import java.util.List;

public class KillEffectsGUI {
    private final PracticePlugin plugin;
    private static final String GUI_TITLE = "\u00a78\u00d6ld\u00fcrme Efektleri";

    public KillEffectsGUI(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        Inventory gui = Bukkit.createInventory(null, 54, GUI_TITLE);
        ItemStack filler = createItem(Material.GRAY_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < 54; i++) {
            gui.setItem(i, filler);
        }

        gui.setItem(20, createEffectItem(player, Material.IRON_SWORD, SettingsGUI.KillEffect.NONE));
        gui.setItem(21, createEffectItem(player, Material.BLAZE_ROD, SettingsGUI.KillEffect.LIGHTNING));
        gui.setItem(22, createEffectItem(player, Material.NOTE_BLOCK, SettingsGUI.KillEffect.DISCO));
        gui.setItem(23, createEffectItem(player, Material.NETHERITE_BLOCK, SettingsGUI.KillEffect.NETHERITE));
        gui.setItem(24, createEffectItem(player, Material.FLINT_AND_STEEL, SettingsGUI.KillEffect.FIRE));
        gui.setItem(25, createEffectItem(player, Material.PINK_TULIP, SettingsGUI.KillEffect.HEARTS));
        gui.setItem(26, createEffectItem(player, Material.CAMPFIRE, SettingsGUI.KillEffect.SMOKE));

        ItemStack coins = createItem(Material.GOLD_INGOT, "§6§lBakiyen: §e" + plugin.getPlayerDataManager().getCoins(player.getUniqueId()), null);
        gui.setItem(4, coins);

        gui.setItem(49, createItem(Material.BARRIER, "\u00a7cGeri D\u00f6n", null));

        player.openInventory(gui);
    }

    private ItemStack createEffectItem(Player player, Material material, SettingsGUI.KillEffect effect) {
        SettingsGUI.PlayerSettings settings = SettingsGUI.getInstance().getSettings(player);
        boolean selected = settings.getKillEffect() == effect;
        boolean owned = effect == SettingsGUI.KillEffect.NONE || player.hasPermission("practice.kill-effect." + effect.name().toLowerCase());
        
        String name = (selected ? "§a§l" : "§e§l") + effect.getDisplayName();
        java.util.ArrayList<String> lore = new java.util.ArrayList<>();
        lore.add("§7Bu efekti kullanmak için tıkla.");
        lore.add("");
        if (selected) {
            lore.add("§a✔ Şu an seçili");
        } else if (owned) {
            lore.add("§e➤ Seçmek için tıkla");
        } else {
            lore.add("§cFiyat: §6500 Coin");
            lore.add("§e➤ Satın almak için tıkla");
        }
        return createItem(material, name, lore);
    }

    private ItemStack createItem(Material material, String name, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            if (lore != null) meta.setLore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    public void handleClick(Player player, int slot, ItemStack item) {
        if (item == null || item.getType() == Material.GRAY_STAINED_GLASS_PANE) return;

        SettingsGUI.PlayerSettings settings = SettingsGUI.getInstance().getSettings(player);
        
        if (slot == 49) {
            new SettingsGUI(this.plugin).open(player);
            return;
        }

        SettingsGUI.KillEffect selected = null;
        switch (slot) {
            case 20: selected = SettingsGUI.KillEffect.NONE; break;
            case 21: selected = SettingsGUI.KillEffect.LIGHTNING; break;
            case 22: selected = SettingsGUI.KillEffect.DISCO; break;
            case 23: selected = SettingsGUI.KillEffect.NETHERITE; break;
            case 24: selected = SettingsGUI.KillEffect.FIRE; break;
            case 25: selected = SettingsGUI.KillEffect.HEARTS; break;
            case 26: selected = SettingsGUI.KillEffect.SMOKE; break;
        }

        if (selected != null) {
            if (selected != SettingsGUI.KillEffect.NONE && !player.hasPermission("practice.kill-effect." + selected.name().toLowerCase())) {
                int balance = plugin.getPlayerDataManager().getCoins(player.getUniqueId());
                if (balance >= 500) {
                    plugin.getPlayerDataManager().removeCoins(player.getUniqueId(), 500);
                    // In a real plugin we would use a permissions plugin or a database to save ownership.
                    // For now we use metadata or a dummy permission check if it was integrated.
                    // Let's assume the user has a permission manager or we just use player data.
                    // As a quick fix for this session, we give the permission if they buy it.
                    Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "lp user " + player.getName() + " permission set practice.kill-effect." + selected.name().toLowerCase() + " true");
                    player.sendMessage("§a§lBAŞARILI! §e" + selected.getDisplayName() + " §aefektini 500 coine satın aldın!");
                } else {
                    player.sendMessage("§c§lHATA! §7Bu efekti almak için yeterli coinin yok! (§6" + balance + "/500§7)");
                    SoundUtil.playFail(player);
                    return;
                }
            }
            settings.setKillEffect(selected);
            SoundUtil.playSuccess(player);
            player.sendMessage(plugin.getPracticeConfig().getPrefix() + "§aÖldürme efekti güncellendi: " + selected.getDisplayName());
            open(player);
        }
    }
}
