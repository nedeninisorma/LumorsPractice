package me.arzolk.practice.gui;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.data.MatchHistory;
import me.arzolk.practice.kit.Kit;
import me.arzolk.practice.util.SoundUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class RematchGUI {
    private final PracticePlugin plugin;
    private static final String GUI_TITLE = "\u00a78\u00a7l\u00bb \u00a76\u00a7lTekrar Ma\u00e7";

    public RematchGUI(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        MatchHistory lastMatch = this.plugin.getPlayerMatchHistory().getLastMatch(player);
        if (lastMatch == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cSon oynad\u0131\u011f\u0131n bir ma\u00e7 bulunamad\u0131!");
            return;
        }
        UUID opponentUUID = lastMatch.getOpponent(player.getUniqueId());
        if (opponentUUID == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cRakip bulunamad\u0131!");
            return;
        }
        Player opponent = Bukkit.getPlayer((UUID)opponentUUID);
        if (opponent == null || !opponent.isOnline()) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cRakip \u00e7evrimd\u0131\u015f\u0131!");
            return;
        }
        Kit kit = this.plugin.getKitManager().getKit(lastMatch.getKitName());
        if (kit == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cKit bulunamad\u0131!");
            return;
        }
        Inventory gui = Bukkit.createInventory(null, (int)27, (String)GUI_TITLE);
        ItemStack glass = this.createItem(Material.GRAY_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < 27; ++i) {
            if (i >= 9 && i <= 17 && i % 9 != 0 && i % 9 != 8) continue;
            gui.setItem(i, glass);
        }
        ItemStack rematchButton = this.createItem(Material.DIAMOND_SWORD, "\u00a7a\u00a7lTekrar Ma\u00e7", Arrays.asList("\u00a77Rakip: \u00a7e" + opponent.getName(), "\u00a77Kit: " + kit.getDisplayName(), "\u00a77Mod: " + (lastMatch.isRanked() ? "\u00a7cS\u0131ralamal\u0131" : "\u00a7aNormal"), "", "\u00a7eT\u0131kla ve tekrar ma\u00e7 yap!"));
        gui.setItem(11, rematchButton);
        ItemStack sameQueueButton = this.createItem(Material.EMERALD, "\u00a7a\u00a7lAyn\u0131 Kuyru\u011fa Gir", Arrays.asList("\u00a77Kit: " + kit.getDisplayName(), "\u00a77Mod: " + (lastMatch.isRanked() ? "\u00a7cS\u0131ralamal\u0131" : "\u00a7aNormal"), "", "\u00a7eT\u0131kla ve ayn\u0131 kuyru\u011fa gir!"));
        gui.setItem(13, sameQueueButton);
        ItemStack closeButton = this.createItem(Material.BARRIER, "\u00a7c\u00a7lKapat", Arrays.asList("\u00a77Men\u00fcy\u00fc kapatmak i\u00e7in t\u0131kla"));
        gui.setItem(15, closeButton);
        player.openInventory(gui);
        SoundUtil.playRematch(player);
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

