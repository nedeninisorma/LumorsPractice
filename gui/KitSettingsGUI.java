package me.arzolk.practice.gui;

import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.kit.Kit;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;
import java.util.List;

/**
 * Kit ayarları için GUI sınıfı.
 * /kit ayarlar <kit> komutuyla açılır.
 */
public class KitSettingsGUI {

    private final PracticePlugin plugin;
    private final Kit kit;

    public KitSettingsGUI(PracticePlugin plugin, Kit kit) {
        this.plugin = plugin;
        this.kit = kit;
    }

    public void open(Player player) {
        player.setMetadata("kit_settings", new org.bukkit.metadata.FixedMetadataValue(plugin, kit.getName()));
        Inventory inv = Bukkit.createInventory(null, 54, "§6§lKit Ayarları: §e" + kit.getName());

        // Blok Kırma
        boolean blockBreak = kit.getSetting("AllowBlockBreak");
        inv.setItem(10, createToggleItem(Material.DIAMOND_PICKAXE, "§aBLOK KIRMA",
                blockBreak,
                "§7Kit içinde blok kırma izni",
                "§eKliklayarak aç/kapat"));

        // Blok Koyma
        boolean blockPlace = kit.getSetting("AllowBlockPlace");
        inv.setItem(12, createToggleItem(Material.GRASS_BLOCK, "§aBLOK KOYMA",
                blockPlace,
                "§7Kit içinde blok koyma izni",
                "§eKliklayarak aç/kapat"));

        // İnşa Modu
        boolean build = kit.getSetting("Build");
        inv.setItem(14, createToggleItem(Material.BRICKS, "§eİNŞA MODU",
                build,
                "§7Oyuncular inşa yapabilir mi?",
                "§eKliklayarak aç/kapat"));

        // Düşme Hasarı Yok
        boolean noFall = kit.getSetting("NoFallDamage");
        inv.setItem(16, createToggleItem(Material.FEATHER, "§eDÜŞME HASARI YOK",
                noFall,
                "§7Düşme hasarı devre dışı mı?",
                "§eKliklayarak aç/kapat"));

        // Ranked
        boolean ranked = kit.getSetting("Ranked");
        inv.setItem(20, createToggleItem(Material.GOLD_INGOT, "§6RANKED MODU",
                ranked,
                "§7Bu kit ranked modda oynanabilir mi?",
                "§eKliklayarak aç/kapat"));

        // Açlık Yok
        boolean noHunger = kit.getSetting("NoHunger");
        inv.setItem(22, createToggleItem(Material.COOKED_BEEF, "§eAÇLIK YOK",
                noHunger,
                "§7Açlık barı kapalı mı?",
                "§eKliklayarak aç/kapat"));

        // Void Ölümü
        boolean voidDeath = kit.getSetting("VoidDeath");
        inv.setItem(24, createToggleItem(Material.BLACK_CONCRETE, "§8VOID ÖLÜMÜ",
                voidDeath,
                "§7Void'e düşünce ölüm tetikler mi?",
                "§eKliklayarak aç/kapat"));

        // Hasar Yok
        boolean noDamage = kit.getSetting("NoDamage");
        inv.setItem(28, createToggleItem(Material.SHIELD, "§aSABIT HASAR YOK",
                noDamage,
                "§7PvP hasarı tamamen kapalı mı?",
                "§eKliklayarak aç/kapat"));

        // Eşya Düşürme Yok
        boolean noItemDrop = kit.getSetting("NoItemDrop");
        inv.setItem(30, createToggleItem(Material.HOPPER, "§cEŞYA DÜŞÜRME YOK",
                noItemDrop,
                "§7Öldüğünde eşya düşülsün mü?",
                "§eKliklayarak aç/kapat"));

        // Sumo Modu
        boolean sumo = kit.getSetting("Sumo");
        inv.setItem(32, createToggleItem(Material.IRON_BARS, "§6SUMO MODU",
                sumo,
                "§7Sumo modu aktif mi?",
                "§eKliklayarak aç/kapat"));

        // Boks Modu
        boolean boxing = kit.getSetting("Boxing");
        inv.setItem(34, createToggleItem(Material.WOODEN_SWORD, "§eBOKS MODU",
                boxing,
                "§7Boks modu aktif mi?",
                "§eKliklayarak aç/kapat"));

        // Round Sayısı
        int rounds = kit.getRounds();
        ItemStack roundItem = new ItemStack(Material.CLOCK);
        ItemMeta roundMeta = roundItem.getItemMeta();
        if (roundMeta != null) {
            roundMeta.setDisplayName("§b§lROUND SAYISI: §e" + rounds);
            roundMeta.setLore(Arrays.asList(
                    "§7Kaç round oynanacak?",
                    "§eMevcut: §6" + rounds,
                    "",
                    "§aSol Tık: §7+1",
                    "§cSağ Tık: §7-1",
                    "§eShift+Sol Tık: §7+5",
                    "§eShift+Sağ Tık: §7-5"
            ));
            roundItem.setItemMeta(roundMeta);
        }
        inv.setItem(40, roundItem);

        // Kapat butonu
        ItemStack closeItem = new ItemStack(Material.BARRIER);
        ItemMeta closeMeta = closeItem.getItemMeta();
        if (closeMeta != null) {
            closeMeta.setDisplayName("§cKapat");
            closeItem.setItemMeta(closeMeta);
        }
        inv.setItem(49, closeItem);

        // Boş slotları doldur
        ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta fillerMeta = filler.getItemMeta();
        if (fillerMeta != null) {
            fillerMeta.setDisplayName(" ");
            filler.setItemMeta(fillerMeta);
        }
        for (int i = 0; i < 54; i++) {
            if (inv.getItem(i) == null) {
                inv.setItem(i, filler);
            }
        }

        player.openInventory(inv);
    }

    private ItemStack createToggleItem(Material mat, String name, boolean enabled, String... loreLines) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            List<String> lore = new java.util.ArrayList<>(Arrays.asList(loreLines));
            lore.add("");
            lore.add(enabled ? "§a● AÇIK" : "§c● KAPALI");
            meta.setLore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    public void handleClick(Player player, int slot, org.bukkit.event.inventory.ClickType clickType, ItemStack item, org.bukkit.event.inventory.InventoryClickEvent event) {
        if (item == null || item.getType() == Material.GRAY_STAINED_GLASS_PANE || item.getType() == Material.AIR) return;

        boolean changed = false;

        switch (slot) {
            case 10: kit.setSetting("AllowBlockBreak", !kit.getSetting("AllowBlockBreak")); changed = true; break;
            case 12: kit.setSetting("AllowBlockPlace", !kit.getSetting("AllowBlockPlace")); changed = true; break;
            case 14: kit.setSetting("Build", !kit.getSetting("Build")); changed = true; break;
            case 16: kit.setSetting("NoFallDamage", !kit.getSetting("NoFallDamage")); changed = true; break;
            case 20: kit.setSetting("Ranked", !kit.getSetting("Ranked")); changed = true; break;
            case 22: kit.setSetting("NoHunger", !kit.getSetting("NoHunger")); changed = true; break;
            case 24: kit.setSetting("VoidDeath", !kit.getSetting("VoidDeath")); changed = true; break;
            case 28: kit.setSetting("NoDamage", !kit.getSetting("NoDamage")); changed = true; break;
            case 30: kit.setSetting("NoItemDrop", !kit.getSetting("NoItemDrop")); changed = true; break;
            case 32: kit.setSetting("Sumo", !kit.getSetting("Sumo")); changed = true; break;
            case 34: kit.setSetting("Boxing", !kit.getSetting("Boxing")); changed = true; break;
            case 40: {
                int delta = 0;
                if (clickType.isShiftClick() && clickType.isLeftClick()) delta = 5;
                else if (clickType.isShiftClick() && clickType.isRightClick()) delta = -5;
                else if (clickType.isLeftClick()) delta = 1;
                else if (clickType.isRightClick()) delta = -1;
                kit.setRounds(Math.max(1, Math.min(20, kit.getRounds() + delta)));
                changed = true;
                break;
            }
            case 49: player.closeInventory(); return;
        }

        if (changed) {
            plugin.getKitManager().saveKitToYML(kit);
            me.arzolk.practice.util.SoundUtil.playClick(player);
            // Re-open on next tick to avoid some inventory click issues in some paper versions
            Bukkit.getScheduler().runTask(plugin, () -> open(player));
        }
    }

    public Kit getKit() {
        return kit;
    }
}
