package me.arzolk.practice.gui;

import java.util.Arrays;
import java.util.List;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.arena.ArenaGameMode;
import me.arzolk.practice.arena.TemplateArena;
import me.arzolk.practice.util.SoundUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class ArenaSettingsGUI {
    private final PracticePlugin plugin;
    private final TemplateArena arena;

    public ArenaSettingsGUI(PracticePlugin plugin, TemplateArena arena) {
        this.plugin = plugin;
        this.arena = arena;
    }

    public void open(Player player) {
        Inventory gui = Bukkit.createInventory(null, (int)54, (String)("\u00a78\u00a7l\u00bb \u00a76\u00a7lArena Ayarlar\u0131: \u00a7e" + this.arena.getName()));
        ArenaGameMode mode = this.arena.getGameMode();
        if (mode == null) {
            mode = new ArenaGameMode();
            this.arena.setGameMode(mode);
        }
        gui.setItem(10, this.createModeItem(Material.IRON_SWORD, "\u00a7f\u00a7lNormal Mod", mode.getType() == ArenaGameMode.GameModeType.NORMAL, "Standart 1v1 d\u00fcello"));
        gui.setItem(11, this.createModeItem(Material.RED_BED, "\u00a7c\u00a7lBedFight", mode.getType() == ArenaGameMode.GameModeType.BEDFIGHT, "Rakibin yata\u011f\u0131n\u0131 k\u0131rarak kazan"));
        gui.setItem(12, this.createModeItem(Material.END_PORTAL_FRAME, "\u00a7d\u00a7lThe Bridge", mode.getType() == ArenaGameMode.GameModeType.THEBRIDGE, "Portallara atla - 5 skora ula\u015fan kazan\u0131r"));
        gui.setItem(13, this.createModeItem(Material.WATER_BUCKET, "\u00a7b\u00a7lSumo", mode.getType() == ArenaGameMode.GameModeType.SUMO, "Suya de\u011fen kaybeder"));
        gui.setItem(14, this.createModeItem(Material.ENDER_PEARL, "\u00a75\u00a7lPearlFight", mode.getType() == ArenaGameMode.GameModeType.PEARLFIGHT, "5 kez d\u00fc\u015fen kaybeder"));
        gui.setItem(15, this.createModeItem(Material.GOLDEN_APPLE, "\u00a76\u00a7lBoks", mode.getType() == ArenaGameMode.GameModeType.BOXING, "100 vuru\u015fa ula\u015fan kazan\u0131r"));
        gui.setItem(16, this.createModeItem(Material.FIRE_CHARGE, "\u00a7e\u00a7lFireballFight", mode.getType() == ArenaGameMode.GameModeType.FIREBALLFIGHT, "Fireball f\u0111rlatma + yatak sistemi"));
        gui.setItem(28, this.createToggleItem(Material.GRASS_BLOCK, "\u00a7a\u00a7lBlok Koyma", mode.canPlaceBlocks()));
        gui.setItem(29, this.createToggleItem(Material.DIAMOND_PICKAXE, "\u00a7c\u00a7lBlok K\u0131rma", mode.canBreakBlocks()));
        gui.setItem(30, this.createToggleItem(Material.DIAMOND_SWORD, "\u00a76\u00a7lPvP", mode.isPvp()));
        gui.setItem(31, this.createToggleItem(Material.ZOMBIE_HEAD, "\u00a7e\u00a7lYarat\u0131klar", mode.isMobs()));
        gui.setItem(37, this.createToggleItem(Material.COOKED_BEEF, "\u00a76\u00a7lA\u00e7l\u0131k", mode.isHunger()));
        gui.setItem(38, this.createToggleItem(Material.GOLDEN_APPLE, "\u00a7c\u00a7lDo\u011fal Yenilenme", mode.isNaturalRegen()));
        gui.setItem(39, this.createToggleItem(Material.LEATHER_BOOTS, "\u00a77\u00a7lD\u00fc\u015fme Hasar\u0131", mode.isFallDamage()));
        gui.setItem(40, this.createRoundItem(mode.getRounds()));
        gui.setItem(49, this.createItem(Material.EMERALD, "\u00a7a\u00a7lAyarlar\u0131 Kaydet", Arrays.asList("\u00a77Kaydetmek ve kapatmak i\u00e7in t\u0131kla")));
        gui.setItem(53, this.createItem(Material.BARRIER, "\u00a7c\u00a7l\u0130ptal", Arrays.asList("\u00a77Kaydetmeden kapat")));
        ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta fillerMeta = filler.getItemMeta();
        fillerMeta.setDisplayName(" ");
        filler.setItemMeta(fillerMeta);
        for (int i = 0; i < 54; ++i) {
            if (gui.getItem(i) != null) continue;
            gui.setItem(i, filler);
        }
        player.openInventory(gui);
        SoundUtil.playClick(player);
    }

    private ItemStack createModeItem(Material mat, String name, boolean selected, String desc) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        List<String> lore = Arrays.asList("\u00a77" + desc, "", selected ? "\u00a7a\u00a7l\u2714 SE\u00c7\u0130LD\u0130" : "\u00a77Se\u00e7mek i\u00e7in t\u0131kla");
        meta.setLore(lore);
        if (selected) {
            meta.setEnchantmentGlintOverride(Boolean.valueOf(true));
        }
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createToggleItem(Material mat, String name, boolean enabled) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        meta.setLore(Arrays.asList("", enabled ? "\u00a7a\u00a7lAKT\u0130F" : "\u00a7c\u00a7lDEVRE DI\u015eI", "\u00a77De\u011fi\u015ftirmek i\u00e7in t\u0131kla"));
        if (enabled) {
            meta.setEnchantmentGlintOverride(Boolean.valueOf(true));
        }
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createRoundItem(int rounds) {
        ItemStack item = new ItemStack(Material.NETHER_STAR);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName("\u00a7e\u00a7lRoundlar: \u00a76" + rounds);
        meta.setLore(Arrays.asList("\u00a77Mevcut: \u00a7e" + rounds + " round", "", "\u00a7a\u00a7l\u25b2 \u00a77Sol T\u0131k: +1", "\u00a7c\u00a7l\u25bc \u00a77Sa\u011f T\u0131k: -1"));
        item.setItemMeta(meta);
        item.setAmount(Math.min(64, Math.max(1, rounds)));
        return item;
    }

    private ItemStack createItem(Material mat, String name, List<String> lore) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        if (lore != null) {
            meta.setLore(lore);
        }
        item.setItemMeta(meta);
        return item;
    }

    public TemplateArena getArena() {
        return this.arena;
    }
}

