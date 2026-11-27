package me.arzolk.practice.gui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.party.Party;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.plugin.Plugin;

public class OtherPartiesGUI {
    private final PracticePlugin plugin;
    private static final String GUI_TITLE = "\u00a78\u00a7l\u00bb \u00a7b\u00a7lDi\u011fer Partiler";

    public OtherPartiesGUI(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        this.open(player, 0);
    }

    public void open(Player player, int page) {
        int i;
        player.setMetadata("other_parties_page", (MetadataValue)new FixedMetadataValue((Plugin)this.plugin, (Object)page));
        Inventory gui = Bukkit.createInventory(null, (int)36, (String)GUI_TITLE);
        ItemStack glass = this.createItem(Material.GRAY_STAINED_GLASS_PANE, " ", null);
        for (i = 0; i < 9; ++i) {
            gui.setItem(i, glass);
            gui.setItem(i + 27, glass);
        }
        for (i = 9; i < 27; i += 9) {
            gui.setItem(i, glass);
            gui.setItem(i + 8, glass);
        }
        ItemStack back = this.createItem(Material.ARROW, "\u00a77\u00a7lGeri", Arrays.asList("\u00a77\u00d6nceki men\u00fcye d\u00f6n", "", "\u00a7eT\u0131kla ve geri d\u00f6n!"));
        gui.setItem(31, back);
        List<Party> otherParties = this.getOtherParties(player);
        int itemsPerPage = 7;
        int startIndex = page * itemsPerPage;
        int endIndex = Math.min(startIndex + itemsPerPage, otherParties.size());
        int slot = 10;
        for (int i2 = startIndex; i2 < endIndex; ++i2) {
            Party party = otherParties.get(i2);
            UUID leaderUUID = party.getLeader();
            Player leader = Bukkit.getPlayer((UUID)leaderUUID);
            if (leader == null) continue;
            ItemStack partyHead = this.createPartyHead(party, leader);
            gui.setItem(slot, partyHead);
            if (++slot > 16) break;
        }
        if (page > 0) {
            ItemStack previous = this.createItem(Material.ARROW, "\u00a77\u00a7l\u00d6nceki Sayfa", Arrays.asList("\u00a77\u00d6nceki sayfaya git"));
            gui.setItem(27, previous);
        }
        if (endIndex < otherParties.size()) {
            ItemStack next = this.createItem(Material.ARROW, "\u00a77\u00a7lSonraki Sayfa", Arrays.asList("\u00a77Sonraki sayfaya git"));
            gui.setItem(35, next);
        }
        player.openInventory(gui);
    }

    private List<Party> getOtherParties(Player player) {
        ArrayList<Party> otherParties = new ArrayList<Party>();
        Party currentParty = this.plugin.getPartyManager().getParty(player);
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            Party party;
            if (onlinePlayer.equals((Object)player) || (party = this.plugin.getPartyManager().getParty(onlinePlayer)) == null || party.equals(currentParty) || otherParties.contains(party)) continue;
            otherParties.add(party);
        }
        return otherParties;
    }

    private ItemStack createPartyHead(Party party, Player leader) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta)head.getItemMeta();
        if (meta != null) {
            meta.setOwningPlayer((OfflinePlayer)leader);
            meta.setDisplayName("\u00a76" + leader.getName() + "'nin Partisi");
            ArrayList<String> lore = new ArrayList<String>();
            lore.add("§7Lider: §e" + leader.getName());
            lore.add("§7Üyeler: §a" + party.getSize() + "/" + party.getMaxSize());
            lore.add("");
            lore.add("§aSol tık: §7Düello gönder");
            lore.add("§eSağ tık: §7Parti bilgisi");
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

