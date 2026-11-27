package me.arzolk.practice.gui;

import java.util.Arrays;
import java.util.List;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.gui.SettingsGUI;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class DuelSettingsGUI {
    private final PracticePlugin plugin;
    private static final String GUI_TITLE = "\u00a78\u00a7l\u00bb \u00a76\u00a7lD\u00fcello Ayarlar\u0131";

    public DuelSettingsGUI(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        Inventory gui = Bukkit.createInventory(null, (int)27, (String)GUI_TITLE);
        ItemStack glass = this.createItem(Material.GRAY_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < 27; ++i) {
            gui.setItem(i, glass);
        }
        SettingsGUI.PlayerSettings settings = SettingsGUI.getInstance().getSettings(player);
        String allowDuelsText = settings.getAllowDuels() == SettingsGUI.DuelAllowance.YES ? "\u00a7aEvet" : (settings.getAllowDuels() == SettingsGUI.DuelAllowance.FRIENDS_ONLY ? "\u00a7eSadece Arkada\u015flar" : "\u00a7cHay\u0131r");
        ItemStack allowDuels = this.createItem(Material.PAPER, "\u00a7b\u00a7lD\u00fcello \u0130zinleri: " + allowDuelsText, Arrays.asList("\u00a77D\u00fcello isteklerini kabul et", "", "\u00a77Mevcut: " + allowDuelsText, "", "\u00a7eT\u0131kla ve de\u011fi\u015ftir!"));
        gui.setItem(10, allowDuels);
        String allowSpectatorsText = settings.getAllowSpectators() == SettingsGUI.DuelAllowance.YES ? "\u00a7aEvet" : (settings.getAllowSpectators() == SettingsGUI.DuelAllowance.FRIENDS_ONLY ? "\u00a7eSadece Arkada\u015flar" : "\u00a7cHay\u0131r");
        ItemStack allowSpectators = this.createItem(Material.ENDER_EYE, "\u00a7d\u00a7l\u0130zleyici \u0130zinleri: " + allowSpectatorsText, Arrays.asList("\u00a77D\u00fcellolar\u0131n\u0131 izlemesine izin ver", "", "\u00a77Mevcut: " + allowSpectatorsText, "", "\u00a7eT\u0131kla ve de\u011fi\u015ftir!"));
        gui.setItem(13, allowSpectators);
        ItemStack duelSounds = this.createItem(settings.isDuelSounds() ? Material.NOTE_BLOCK : Material.BARRIER, settings.isDuelSounds() ? "\u00a7a\u00a7lD\u00fcello Sesleri: A\u00e7\u0131k" : "\u00a7c\u00a7lD\u00fcello Sesleri: Kapal\u0131", Arrays.asList("\u00a77D\u00fcello seslerini a\u00e7/kapat", "", settings.isDuelSounds() ? "\u00a7a\u2713 Aktif" : "\u00a7c\u2717 Pasif", "", "\u00a7eT\u0131kla ve de\u011fi\u015ftir!"));
        gui.setItem(16, duelSounds);
        ItemStack duelFiltering = this.createItem(settings.isDuelFiltering() ? Material.HOPPER : Material.BARRIER, settings.isDuelFiltering() ? "\u00a7a\u00a7lD\u00fcello Filtreleme: A\u00e7\u0131k" : "\u00a7c\u00a7lD\u00fcello Filtreleme: Kapal\u0131", Arrays.asList("\u00a77D\u00fcello filtrelemeyi a\u00e7/kapat", "", settings.isDuelFiltering() ? "\u00a7a\u2713 Aktif" : "\u00a7c\u2717 Pasif", "", "\u00a7eT\u0131kla ve de\u011fi\u015ftir!"));
        gui.setItem(22, duelFiltering);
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
}

