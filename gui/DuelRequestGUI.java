package me.arzolk.practice.gui;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.duel.DuelRequest;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

public class DuelRequestGUI {
    private final PracticePlugin plugin;
    private static final String GUI_TITLE = "\u00a78\u00a7l\u00bb \u00a76\u00a7lDuel \u0130stekleri";

    public DuelRequestGUI(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    public void open(Player player, List<DuelRequest> requests) {
        int i;
        Inventory gui = Bukkit.createInventory(null, (int)54, (String)GUI_TITLE);
        ItemStack border = this.createItem(Material.GRAY_STAINED_GLASS_PANE, " ", null);
        for (i = 0; i < 9; ++i) {
            gui.setItem(i, border);
            gui.setItem(i + 45, border);
        }
        for (i = 0; i < 54; i += 9) {
            gui.setItem(i, border);
            gui.setItem(i + 8, border);
        }
        int slot = 10;
        for (DuelRequest request : requests) {
            if (slot > 43) break;
            Player requester = Bukkit.getPlayer((UUID)request.getRequester());
            if (requester == null || !requester.isOnline()) continue;
            ItemStack head = this.createRequestItem(request, requester);
            gui.setItem(slot, head);
            if ((++slot - 10) % 9 != 0) continue;
            slot += 2;
        }
        ItemStack closeButton = this.createItem(Material.BARRIER, "\u00a7c\u00a7lKapat", Arrays.asList("\u00a77Men\u00fcy\u00fc kapatmak i\u00e7in t\u0131kla"));
        gui.setItem(49, closeButton);
        player.openInventory(gui);
    }

    private ItemStack createRequestItem(DuelRequest request, Player requester) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta)head.getItemMeta();
        if (meta != null) {
            meta.setOwningPlayer((OfflinePlayer)requester);
            meta.setDisplayName("\u00a76" + requester.getName());
            List<String> lore = Arrays.asList("\u00a77Kit: " + request.getKit().getDisplayName(), "\u00a77Mod: " + (request.isRanked() ? "\u00a7cS\u0131ralamal\u0131" : "\u00a7aNormal"), "", "\u00a7aSol t\u0131k: \u00a77Kabul et", "\u00a7cSa\u011f t\u0131k: \u00a77Reddet");
            meta.setLore(lore);
            head.setItemMeta((ItemMeta)meta);
        }
        return head;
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

