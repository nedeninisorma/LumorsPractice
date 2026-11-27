package me.arzolk.practice.gui;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.data.PlayerDataManager;
import me.arzolk.practice.kit.Kit;
import me.arzolk.practice.util.SoundUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ArmorMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.trim.ArmorTrim;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.inventory.meta.trim.TrimPattern;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.plugin.Plugin;

public class KitEditorGUI {
    private final PracticePlugin plugin;
    public static final String GUI_TITLE = "\u00a78\u00a7l\u00bb \u00a7b\u00a7lKit D\u00fczenleyici: \u00a7e";

    public KitEditorGUI(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    public void open(Player player, Kit kit) {
        int i;
        Inventory gui = Bukkit.createInventory(null, (int)54, (String)(GUI_TITLE + kit.getDisplayName()));
        player.setMetadata("editing_kit", (MetadataValue)new FixedMetadataValue((Plugin)this.plugin, (Object)kit.getName()));
        String kitNameLower = kit.getName().toLowerCase();
        boolean isCrystalStyle = kitNameLower.equals("crystal") || kitNameLower.equals("crystal_ffa");
        boolean bl = isCrystalStyle;
        if (isCrystalStyle) {
            player.getInventory().clear();
        }
        ItemStack filler = this.createItem(Material.GRAY_STAINED_GLASS_PANE, " ", null);
        gui.setItem(1, filler);
        gui.setItem(7, filler);
        gui.setItem(0, this.createItem(Material.HEAVY_CORE, "\u00a7d.\u2726 \u00b7\u0323\u0307\u1b2e Desen D\u00fczenleyici", Arrays.asList("\u00a77Z\u0131rh desenlerini ve renklerini", "\u00a77buradan de\u011fi\u015ftirebilirsin.")));
        ItemStack[] armor = kit.getArmor();
        ItemStack h = armor[3] != null ? armor[3].clone() : this.createItem(Material.NETHERITE_HELMET, "\u00a77Kask Bo\u015f", Arrays.asList("\u00a77E\u015fya y\u00fcklemek i\u00e7in", "\u00a77buraya s\u00fcr\u00fckle ve b\u0131rak.", "\u00a7e\u00a7lD\u00fczenle T\u0131kla"));
        ItemStack c = armor[2] != null ? armor[2].clone() : this.createItem(Material.NETHERITE_CHESTPLATE, "\u00a77Z\u0131rh Bo\u015f", Arrays.asList("\u00a77E\u015fya y\u00fcklemek i\u00e7in", "\u00a77buraya s\u00fcr\u00fckle ve b\u0131rak.", "\u00a7e\u00a7lD\u00fczenle T\u0131kla"));
        ItemStack l = armor[1] != null ? armor[1].clone() : this.createItem(Material.NETHERITE_LEGGINGS, "\u00a77Pantolon Bo\u015f", Arrays.asList("\u00a77E\u015fya y\u00fcklemek i\u00e7in", "\u00a77buraya s\u00fcr\u00fckle ve b\u0131rak.", "\u00a7e\u00a7lD\u00fczenle T\u0131kla"));
        ItemStack b = armor[0] != null ? armor[0].clone() : this.createItem(Material.NETHERITE_BOOTS, "\u00a77Bot Bo\u015f", Arrays.asList("\u00a77E\u015fya y\u00fcklemek i\u00e7in", "\u00a77buraya s\u00fcr\u00fckle ve b\u0131rak.", "\u00a7e\u00a7lD\u00fczenle T\u0131kla"));
        ItemStack offhand = kit.getOffhandItem();
        ItemStack o = offhand != null ? offhand.clone() : this.createItem(Material.SHIELD, "\u00a7bSol El Slotu", Arrays.asList("\u00a77Sol El Bo\u015f", "\u00a77E\u015fya y\u00fcklemek i\u00e7in", "\u00a77buraya s\u00fcr\u00fckle ve b\u0131rak."));
        PlayerDataManager.PlayerKitData customKitData = this.plugin.getPlayerDataManager().loadPlayerKit(player.getUniqueId(), kit.getName());
        String p = customKitData != null ? customKitData.getTrimPattern() : kit.getTrimPattern();
        String m = customKitData != null ? customKitData.getTrimMaterial() : kit.getTrimMaterial();
        this.applyTrim(h, p, m);
        this.applyTrim(c, p, m);
        this.applyTrim(l, p, m);
        this.applyTrim(b, p, m);
        this.applyTrim(o, p, m);
        gui.setItem(2, this.addArmorLore(h, kit));
        gui.setItem(3, this.addArmorLore(c, kit));
        gui.setItem(4, this.addArmorLore(l, kit));
        gui.setItem(5, this.addArmorLore(b, kit));
        gui.setItem(6, o);
        gui.setItem(8, this.createItem(Material.BARRIER, "\u00a7c\u00a7lKaydet ve Geri D\u00f6n", Arrays.asList("\u00a77Kit d\u00fczenini kaydeder ve", "\u00a77men\u00fcye geri d\u00f6ner.")));
        ItemStack[] kitContent = kit.getInventory();
        for (int i2 = 9; i2 < 36; ++i2) {
            if (i2 >= kitContent.length || kitContent[i2] == null) continue;
            gui.setItem(i2, kitContent[i2].clone());
        }
        ItemStack separator = this.createItem(Material.LIGHT_BLUE_STAINED_GLASS_PANE, " ", null);
        for (i = 36; i < 45; ++i) {
            gui.setItem(i, separator);
        }
        String p_hotbar = customKitData != null ? customKitData.getTrimPattern() : kit.getTrimPattern();
        String m_hotbar = customKitData != null ? customKitData.getTrimMaterial() : kit.getTrimMaterial();
        for (i = 0; i < 9; ++i) {
            if (i >= kitContent.length || kitContent[i] == null) continue;
            ItemStack item = kitContent[i].clone();
            int slot = 45 + i;
            if (item.getType().name().contains("HELMET") || item.getType().name().contains("CHESTPLATE") || item.getType().name().contains("LEGGINGS") || item.getType().name().contains("BOOTS")) {
                this.applyTrim(item, p_hotbar, m_hotbar);
            }
            if (slot >= 47 && slot <= 50) {
                ItemMeta meta = item.getItemMeta();
                if (meta != null) {
                    item.setItemMeta(meta);
                }
            } else {
                item = this.addArmorLore(item, kit);
            }
            gui.setItem(slot, item);
        }
        player.openInventory(gui);
        SoundUtil.playClick(player);
    }

    private void applyTrim(ItemStack item, String trimPattern, String trimMaterial) {
        if (item == null || trimPattern == null || trimMaterial == null) {
            return;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta instanceof ArmorMeta) {
            ArmorMeta armorMeta = (ArmorMeta)meta;
            try {
                TrimPattern pattern = (TrimPattern)Registry.TRIM_PATTERN.get(NamespacedKey.minecraft((String)trimPattern.toLowerCase(Locale.ENGLISH)));
                TrimMaterial material = (TrimMaterial)Registry.TRIM_MATERIAL.get(NamespacedKey.minecraft((String)trimMaterial.toLowerCase(Locale.ENGLISH)));
                if (pattern != null && material != null) {
                    armorMeta.setTrim(new ArmorTrim(material, pattern));
                    item.setItemMeta((ItemMeta)armorMeta);
                }
            } catch (Exception exception) {
                // empty catch block
            }
        }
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

    private ItemStack addArmorLore(ItemStack item, Kit kit) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            item.setItemMeta(meta);
        }
        return item;
    }
}

