package me.arzolk.practice.gui;

import java.util.Arrays;
import java.util.List;
import me.arzolk.practice.PracticePlugin;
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

public class ArmorCustomizationGUI {
    private final PracticePlugin plugin;
    public static final String GUI_TITLE = "\u00a78\u00a7l\u00bb \u00a7d\u00a7lE\u015fya D\u00fczenleyici";

    public ArmorCustomizationGUI(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    public void open(Player player, Kit kit, String slotInfo) {
        ItemStack item = null;
        int slot = -1;
        if (slotInfo.startsWith("TOP:")) {
            slot = Integer.parseInt(slotInfo.split(":")[1]);
            item = player.getOpenInventory().getTopInventory().getItem(slot);
        } else if (slotInfo.startsWith("INV:")) {
            slot = Integer.parseInt(slotInfo.split(":")[1]);
            item = player.getInventory().getItem(slot);
        } else if (slotInfo.startsWith("ARMOR:")) {
            String type = slotInfo.split(":")[1];
            ItemStack[] armor = kit.getArmor();
            if (type.equals("HELMET")) {
                item = armor[3];
            } else if (type.equals("CHESTPLATE")) {
                item = armor[2];
            } else if (type.equals("LEGGINGS")) {
                item = armor[1];
            } else if (type.equals("BOOTS")) {
                item = armor[0];
            } else if (type.equals("OFFHAND")) {
                item = kit.getOffhandItem();
            }
        }
        if (item == null || item.getType() == Material.AIR || item.getType() == Material.GRAY_STAINED_GLASS_PANE || item.getType() == Material.ITEM_FRAME || item.getType() == Material.ARMOR_STAND) {
            return;
        }
        Inventory gui = Bukkit.createInventory(null, (int)54, (String)GUI_TITLE);
        player.setMetadata("customizing_item_slot", (MetadataValue)new FixedMetadataValue((Plugin)this.plugin, (Object)slotInfo));
        player.setMetadata("editing_kit", (MetadataValue)new FixedMetadataValue((Plugin)this.plugin, (Object)kit.getName()));
        ItemStack border = this.createItem(Material.GRAY_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < 54; ++i) {
            gui.setItem(i, border);
        }
        gui.setItem(4, this.createItem(Material.WHITE_STAINED_GLASS_PANE, " ", null));
        gui.setItem(12, this.createItem(Material.WHITE_STAINED_GLASS_PANE, " ", null));
        gui.setItem(14, this.createItem(Material.WHITE_STAINED_GLASS_PANE, " ", null));
        gui.setItem(22, this.createItem(Material.WHITE_STAINED_GLASS_PANE, " ", null));
        ItemStack preview = item.clone();
        if (preview.getType().name().contains("HELMET") || preview.getType().name().contains("CHESTPLATE") || preview.getType().name().contains("LEGGINGS") || preview.getType().name().contains("BOOTS")) {
            this.applyTrim(preview, kit);
        }
        gui.setItem(13, preview);
        boolean isArmor = item.getType().name().contains("HELMET") || item.getType().name().contains("CHESTPLATE") || item.getType().name().contains("LEGGINGS") || item.getType().name().contains("BOOTS");
        boolean isWeapon = item.getType().name().contains("SWORD") || item.getType().name().contains("AXE") || item.getType() == Material.BOW || item.getType() == Material.CROSSBOW || item.getType() == Material.TRIDENT || item.getType() == Material.MACE;
        boolean isTool = item.getType().name().contains("PICKAXE") || item.getType().name().contains("SHOVEL") || item.getType().name().contains("HOE");
        boolean isArrow = item.getType() == Material.ARROW || item.getType() == Material.TIPPED_ARROW || item.getType() == Material.SPECTRAL_ARROW;
        boolean bl = isArrow;
        if (isArmor && item.getType() != Material.ELYTRA) {
            gui.setItem(29, this.createItem(Material.HEAVY_CORE, "\u00a7d\u00a7lTrim Ayarlar\u0131", Arrays.asList("\u00a77Z\u0131rh g\u00f6r\u00fcn\u00fcm\u00fcn\u00fc de\u011fi\u015ftir.", "", "\u00a7e(VIP \u00d6zelli\u011fi)")));
        }
        if (isArmor || isWeapon || isTool) {
            gui.setItem(31, this.createItem(Material.ENCHANTING_TABLE, "\u00a7b\u00a7lB\u00fcy\u00fcleri Y\u00f6net", Arrays.asList("\u00a77B\u00fcy\u00fc seviyelerini de\u011fi\u015ftir.")));
        }
        if (isArmor || isWeapon || isTool) {
            gui.setItem(33, this.createItem(Material.NETHERITE_SCRAP, "\u00a7e\u00a7lT\u00fcr De\u011fi\u015ftir", Arrays.asList("\u00a77Materyali de\u011fi\u015ftir (Elmas, Netherite vb.)")));
        }
        if (item.getType().getMaxStackSize() > 1) {
            gui.setItem(30, this.createItem(Material.REPEATER, "\u00a75\u00a7lSay\u0131y\u0131 De\u011fi\u015ftir", Arrays.asList("\u00a77E\u015fyan\u0131n miktar\u0131n\u0131 ayarla.", "\u00a77Maximum: 64")));
        }
        if (item.getType() == Material.FIREWORK_ROCKET) {
            gui.setItem(32, this.createItem(Material.GUNPOWDER, "\u00a7f\u00a7lU\u00e7u\u015f S\u00fcresi", Arrays.asList("\u00a77Roketin u\u00e7u\u015f g\u00fcc\u00fcn\u00fc ayarla.", "\u00a7eSu anki: 3")));
        } else if (isArrow) {
            gui.setItem(32, this.createItem(Material.TIPPED_ARROW, "\u00a7d\u00a7lOk T\u00fcr\u00fc", Arrays.asList("\u00a77Ok efektini ve tipini de\u011fi\u015ftir.")));
        }
        gui.setItem(44, this.createItem(Material.BARRIER, "\u00a7c\u00a7lKaydet ve Geri D\u00f6n", Arrays.asList("\u00a77De\u011fi\u015fiklikleri kaydet ve d\u00f6n.")));
        gui.setItem(45, this.createItem(Material.DIAMOND_SWORD, "\u00a7b\u00a7lMelee Kategorisi", null));
        gui.setItem(46, this.createItem(Material.ENDER_PEARL, "\u00a7d\u00a7lUtilities Kategorisi", null));
        gui.setItem(51, this.createItem(Material.HONEY_BOTTLE, "\u00a76\u00a7lConsumables Kategorisi", null));
        gui.setItem(52, this.createItem(Material.CRAFTING_TABLE, "\u00a7e\u00a7lMiscellaneous Kategorisi", null));
        gui.setItem(53, this.createItem(Material.HEAVY_CORE, "\u00a7a\u00a7lTrim D\u00fczenleyici", null));
        player.openInventory(gui);
        SoundUtil.playClick(player);
    }

    public void openEnchantEditor(Player player, ItemStack item) {
        Inventory gui = Bukkit.createInventory(null, (int)54, (String)"\u00a7b\u00a7lB\u00fcy\u00fc D\u00fczenleyici");
        gui.setItem(49, this.createItem(Material.BARRIER, "\u00a7c\u00a7lGeri D\u00f6n", Arrays.asList("\u00a77E\u015fya men\u00fcs\u00fcne d\u00f6ner.")));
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

    private void applyTrim(ItemStack item, Kit kit) {
        if (item == null || kit.getTrimPattern() == null || kit.getTrimMaterial() == null) {
            return;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta instanceof ArmorMeta) {
            ArmorMeta armorMeta = (ArmorMeta)meta;
            try {
                TrimPattern pattern = (TrimPattern)Registry.TRIM_PATTERN.get(NamespacedKey.minecraft((String)kit.getTrimPattern().toLowerCase()));
                TrimMaterial material = (TrimMaterial)Registry.TRIM_MATERIAL.get(NamespacedKey.minecraft((String)kit.getTrimMaterial().toLowerCase()));
                if (pattern != null && material != null) {
                    armorMeta.setTrim(new ArmorTrim(material, pattern));
                    item.setItemMeta((ItemMeta)armorMeta);
                }
            } catch (Exception exception) {
                // empty catch block
            }
        }
    }
}

