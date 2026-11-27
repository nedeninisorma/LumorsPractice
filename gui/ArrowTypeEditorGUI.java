package me.arzolk.practice.gui;

import java.util.Arrays;
import java.util.List;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.kit.Kit;
import me.arzolk.practice.util.SoundUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionType;

public class ArrowTypeEditorGUI {
    private final PracticePlugin plugin;
    public static final String GUI_TITLE = "\u00a78\u00bb \u00a7dOk T\u00fcr\u00fc D\u00fczenleyici";

    public ArrowTypeEditorGUI(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    public void open(Player player, Kit kit, String slotInfo) {
        Inventory gui = Bukkit.createInventory(null, (int)36, (String)GUI_TITLE);
        player.setMetadata("customizing_item_slot", (MetadataValue)new FixedMetadataValue((Plugin)this.plugin, (Object)slotInfo));
        player.setMetadata("editing_kit", (MetadataValue)new FixedMetadataValue((Plugin)this.plugin, (Object)kit.getName()));
        ItemStack border = this.createItem(Material.GRAY_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < 36; ++i) {
            gui.setItem(i, border);
        }
        gui.setItem(10, this.createItem(Material.ARROW, "\u00a7fNormal Ok", Arrays.asList("\u00a77Standart ok t\u00fcr\u00fc.")));
        gui.setItem(11, this.createItem(Material.SPECTRAL_ARROW, "\u00a7eSpectral Ok", Arrays.asList("\u00a77Vurulan hedefi parlat\u0131r.")));
        gui.setItem(12, this.createTippedArrow("\u00a7cAn\u0131nda Hasar II", PotionType.HARMING));
        gui.setItem(13, this.createTippedArrow("\u00a7aAn\u0131nda Sa\u011fl\u0131k II", PotionType.HEALING));
        gui.setItem(14, this.createTippedArrow("\u00a72Zehir II", PotionType.POISON));
        gui.setItem(15, this.createTippedArrow("\u00a77Yava\u015fl\u0131k II", PotionType.SLOWNESS));
        gui.setItem(16, this.createTippedArrow("\u00a7bZay\u0131fl\u0131k", PotionType.WEAKNESS));
        gui.setItem(19, this.createTippedArrow("\u00a79G\u00fc\u00e7", PotionType.STRENGTH));
        gui.setItem(20, this.createTippedArrow("\u00a7bH\u0131z II", PotionType.SWIFTNESS));
        gui.setItem(21, this.createTippedArrow("\u00a7dS\u0131\u00e7rama II", PotionType.LEAPING));
        gui.setItem(22, this.createTippedArrow("\u00a76Ate\u015f Direnci", PotionType.FIRE_RESISTANCE));
        gui.setItem(23, this.createTippedArrow("\u00a73Sualt\u0131 Nefesi", PotionType.WATER_BREATHING));
        gui.setItem(24, this.createTippedArrow("\u00a78G\u00f6r\u00fcnmezlik", PotionType.INVISIBILITY));
        gui.setItem(25, this.createTippedArrow("\u00a7eGece G\u00f6r\u00fc\u015f\u00fc", PotionType.NIGHT_VISION));
        gui.setItem(31, this.createItem(Material.BARRIER, "\u00a7c\u00a7lGeri D\u00f6n", Arrays.asList("\u00a77E\u015fya men\u00fcs\u00fcne d\u00f6ner.")));
        player.openInventory(gui);
        SoundUtil.playClick(player);
    }

    private ItemStack createTippedArrow(String name, PotionType type) {
        ItemStack item = new ItemStack(Material.TIPPED_ARROW);
        PotionMeta meta = (PotionMeta)item.getItemMeta();
        if (meta != null) {
            meta.setBasePotionType(type);
            meta.setDisplayName(name);
            meta.setLore(Arrays.asList("\u00a77\u00d6zel efektli ok t\u00fcr\u00fc."));
            item.setItemMeta((ItemMeta)meta);
        }
        return item;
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

