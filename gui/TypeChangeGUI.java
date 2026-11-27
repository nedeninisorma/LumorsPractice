package me.arzolk.practice.gui;

import java.util.Arrays;
import java.util.List;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.util.SoundUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class TypeChangeGUI {
    public static final String GUI_TITLE = "\u00a78\u00a7l\u00bb \u00a7e\u00a7lT\u00fcr De\u011fi\u015ftir";

    public TypeChangeGUI(PracticePlugin plugin) {
    }

    public void open(Player player, ItemStack item) {
        String[] stringArray;
        Inventory gui = Bukkit.createInventory(null, (int)27, (String)GUI_TITLE);
        Material current = item.getType();
        String currentName = current.name();
        String baseName = "";
        if (currentName.contains("HELMET")) {
            baseName = "HELMET";
        } else if (currentName.contains("CHESTPLATE")) {
            baseName = "CHESTPLATE";
        } else if (currentName.contains("LEGGINGS")) {
            baseName = "LEGGINGS";
        } else if (currentName.contains("BOOTS")) {
            baseName = "BOOTS";
        } else if (currentName.contains("SWORD")) {
            baseName = "SWORD";
        } else if (currentName.contains("AXE")) {
            baseName = "AXE";
        } else if (currentName.contains("PICKAXE")) {
            baseName = "PICKAXE";
        } else if (currentName.contains("SHOVEL")) {
            baseName = "SHOVEL";
        } else {
            player.sendMessage("\u00a7cBu e\u015fyan\u0131n t\u00fcr\u00fc de\u011fi\u015ftirilemez!");
            return;
        }
        ItemStack glass = this.createItem(Material.GRAY_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < 27; ++i) {
            gui.setItem(i, glass);
        }
        if (baseName.equals("SWORD") || baseName.equals("AXE") || baseName.equals("PICKAXE") || baseName.equals("SHOVEL")) {
            String[] stringArray2 = new String[6];
            stringArray2[0] = "WOODEN";
            stringArray2[1] = "STONE";
            stringArray2[2] = "IRON";
            stringArray2[3] = "GOLDEN";
            stringArray2[4] = "DIAMOND";
            stringArray = stringArray2;
            stringArray2[5] = "NETHERITE";
        } else {
            String[] stringArray3 = new String[6];
            stringArray3[0] = "LEATHER";
            stringArray3[1] = "CHAINMAIL";
            stringArray3[2] = "IRON";
            stringArray3[3] = "GOLDEN";
            stringArray3[4] = "DIAMOND";
            stringArray = stringArray3;
            stringArray3[5] = "NETHERITE";
        }
        String[] prefixes = stringArray;
        int[] slots = new int[]{10, 11, 12, 13, 14, 15};
        for (int i = 0; i < prefixes.length; ++i) {
            String matName = prefixes[i] + "_" + baseName;
            Material mat = Material.matchMaterial((String)matName);
            if (mat == null) continue;
            
            String displayPrefix = prefixes[i];
            switch (displayPrefix) {
                case "WOODEN": displayPrefix = "TAHTA"; break;
                case "STONE": displayPrefix = "TA\u015e"; break;
                case "IRON": displayPrefix = "DEM\u0130R"; break;
                case "GOLDEN": displayPrefix = "ALTIN"; break;
                case "DIAMOND": displayPrefix = "ELMAS"; break;
                case "NETHERITE": displayPrefix = "NETHER\u0130T"; break;
                case "LEATHER": displayPrefix = "DER\u0130"; break;
                case "CHAINMAIL": displayPrefix = "Z\u0130NC\u0130R"; break;
            }
            
            String displayBase = baseName;
            switch (displayBase) {
                case "HELMET": displayBase = "KASK"; break;
                case "CHESTPLATE": displayBase = "ZIRH"; break;
                case "LEGGINGS": displayBase = "PANTOLON"; break;
                case "BOOTS": displayBase = "BOT"; break;
                case "SWORD": displayBase = "KILI\u00c7"; break;
                case "AXE": displayBase = "BALTA"; break;
                case "PICKAXE": displayBase = "KAZMA"; break;
                case "SHOVEL": displayBase = "K\u00dcREK"; break;
            }

            ItemStack displayItem = this.createItem(mat, "\u00a7e\u00a7l" + displayPrefix + " " + displayBase, Arrays.asList("\u00a77Bu materyali se\u00e7mek i\u00e7in t\u0131kla."));
            if (mat == current) {
                displayItem.addUnsafeEnchantment(Enchantment.UNBREAKING, 1);
            }
            gui.setItem(slots[i], displayItem);
        }
        gui.setItem(22, this.createItem(Material.BARRIER, "\u00a7c\u00a7lGeri D\u00f6n", Arrays.asList("\u00a77E\u015fya men\u00fcs\u00fcne d\u00f6ner.")));
        player.openInventory(gui);
        SoundUtil.playClick(player);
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

