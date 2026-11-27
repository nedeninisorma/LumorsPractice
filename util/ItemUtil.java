package me.arzolk.practice.util;

import java.util.ArrayList;
import java.util.Arrays;
import me.arzolk.practice.kit.Kit;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class ItemUtil {
    public static Kit lastKit;

    public static ItemStack getPracticeMenuItem() {
        ItemStack item = new ItemStack(Material.NETHER_STAR);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("\u00a76\u00a7lPractice Men\u00fcs\u00fc");
            meta.setLore(Arrays.asList("\u00a77Practice men\u00fcs\u00fcn\u00fc a\u00e7ar", "", "\u00a7eSa\u011f t\u0131kla!"));
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack getKitEditorItem() {
        ItemStack item = new ItemStack(Material.ANVIL);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("\u00a7b\u00a7lKit D\u00fczenleyici");
            meta.setLore(Arrays.asList("\u00a77Kitlerini d\u00fczenle", "", "\u00a7eSa\u011f t\u0131kla!"));
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack getRematchItem() {
        ItemStack item = new ItemStack(Material.EMERALD);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("\u00a7a\u00a7lTekrar Ma\u00e7");
            meta.setLore(Arrays.asList("\u00a77Son ma\u00e7\u0131n\u0131 yeniden oyna", "", "\u00a7eSa\u011f t\u0131kla!"));
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack getPartyItem() {
        ItemStack item = new ItemStack(Material.PLAYER_HEAD);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("\u00a7d\u00a7lParti");
            meta.setLore(Arrays.asList("\u00a77Partini y\u00f6net", "", "\u00a7eSa\u011f t\u0131kla!"));
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack getSettingsItem() {
        ItemStack item = new ItemStack(Material.REDSTONE);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("\u00a7c\u00a7lAyarlar");
            meta.setLore(Arrays.asList("\u00a77Ki\u015fisel ayarlar\u0131n\u0131 d\u00fczenle", "", "\u00a7eSa\u011f t\u0131kla!"));
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack getStatsItem() {
        ItemStack item = new ItemStack(Material.BOOK);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("\u00a7e\u00a7l\u0130statistikler");
            meta.setLore(Arrays.asList("\u00a77\u0130statistiklerini g\u00f6r\u00fcnt\u00fcle", "", "\u00a7eSa\u011f t\u0131kla!"));
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack getQueueLeaveItem() {
        ItemStack item = new ItemStack(Material.BARRIER);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("\u00a7c\u00a7lKuyruktan Ayr\u0131l");
            meta.setLore(Arrays.asList("\u00a77Kuyruktan ayr\u0131l", "", "\u00a7eT\u0131kla ve ayr\u0131l!"));
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack getSpectatorItem() {
        ItemStack item = new ItemStack(Material.ENDER_EYE);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("\u00a75\u00a7l\u0130zleyici");
            meta.setLore(Arrays.asList("\u00a77Devam eden ma\u00e7lar\u0131 izle", "", "\u00a7eSa\u011f t\u0131kla ve izle!"));
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack getSpectatorLeaveItem() {
        ItemStack item = new ItemStack(Material.BARRIER);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("\u00a7c\u00a7l\u0130zleyici Modundan \u00c7\u0131k");
            meta.setLore(Arrays.asList("\u00a77\u0130zleyici modundan \u00e7\u0131k", "", "\u00a7eT\u0131kla ve \u00e7\u0131k!"));
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack getUnrankedQueueItem() {
        ItemStack item = new ItemStack(Material.IRON_SWORD);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("\u00a7b\u00a7lNormal Kuyruk");
            meta.setLore(Arrays.asList("\u00a77S\u0131ralamas\u0131z ma\u00e7lara kat\u0131l", "\u00a77ELO etkilenmez", "", "\u00a7eSa\u011f t\u0131kla ve kit se\u00e7!"));
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack getRankedQueueItem() {
        ItemStack item = new ItemStack(Material.DIAMOND_SWORD);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("\u00a76\u00a7lS\u0131ralamal\u0131 Kuyruk");
            meta.setLore(Arrays.asList("\u00a77S\u0131ralamal\u0131 ma\u00e7lara kat\u0131l", "\u00a77Kazan/kaybet ELO", "", "\u00a7eSa\u011f t\u0131kla ve kit se\u00e7!"));
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack getLastKitItem(Kit kit) {
        ItemStack item = kit.getIcon().clone();
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            ArrayList<String> lore = meta.getLore() != null ? new ArrayList<String>(meta.getLore()) : new ArrayList();
            lore.add("");
            lore.add("\u00a77Son oynad\u0131\u011f\u0131n kit");
            lore.add("\u00a7eSa\u011f t\u0131kla ve tekrar kat\u0131l!");
            meta.setLore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack getPartyCreateItem() {
        ItemStack item = new ItemStack(Material.PLAYER_HEAD);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("\u00a7d\u00a7lParti Olu\u015ftur");
            meta.setLore(Arrays.asList("\u00a77Yeni bir parti olu\u015ftur", "", "\u00a7eSa\u011f t\u0131kla ve olu\u015ftur!"));
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack getDuoQueueItem() {
        ItemStack item = new ItemStack(Material.DIAMOND);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("\u00a7b\u00a7l\u00c7iftli Kuyruk");
            meta.setLore(Arrays.asList("\u00a77Parti ile \u00e7iftli kuyru\u011fa kat\u0131l", "", "\u00a7eSa\u011f t\u0131kla ve kit se\u00e7!"));
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack getManagePartyItem() {
        ItemStack item = new ItemStack(Material.BOOK);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("\u00a7d\u00a7lPartiyi Y\u00f6net");
            meta.setLore(Arrays.asList("\u00a77Partini y\u00f6net", "", "\u00a7eSa\u011f t\u0131kla ve y\u00f6net!"));
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack getViewLeaderboardsItem() {
        ItemStack item = new ItemStack(Material.GOLDEN_APPLE);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("\u00a7e\u00a7lLiderlik Tablosu");
            meta.setLore(Arrays.asList("\u00a77Liderlik tablosunu g\u00f6r\u00fcnt\u00fcle", "", "\u00a7eSa\u011f t\u0131kla ve g\u00f6r\u00fcnt\u00fcle!"));
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack getPartyDisbandItem() {
        ItemStack item = new ItemStack(Material.BARRIER);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("\u00a7c\u00a7lPartiyi Da\u011f\u0131t");
            meta.setLore(Arrays.asList("\u00a77Partiyi da\u011f\u0131t", "", "\u00a7eSa\u011f t\u0131kla ve da\u011f\u0131t!"));
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack getPlayAgainItem(Kit kit) {
        ItemStack item = new ItemStack(Material.PAPER);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("\u00a7a\u00a7lTekrar Oyna");
            meta.setLore(Arrays.asList("\u00a77Ayn\u0131 kit ile tekrar oyna", "\u00a77Kit: \u00a7e" + kit.getDisplayName(), "", "\u00a7eSa\u011f t\u0131kla ve kuyru\u011fa kat\u0131l!"));
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack createItem(Material material, String name, String ... lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            if (lore != null && lore.length > 0) {
                meta.setLore(Arrays.asList(lore));
            }
            item.setItemMeta(meta);
        }
        return item;
    }
}

