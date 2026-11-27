package me.arzolk.practice.gui;

import java.util.Arrays;
import java.util.List;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.data.PlayerDataManager;
import me.arzolk.practice.kit.Kit;
import me.arzolk.practice.util.SoundUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.plugin.Plugin;

public class TrimEditorGUI {
    private final PracticePlugin plugin;
    public static final String GUI_TITLE = "\u00a78\u00bb \u00a7dTrim D\u00fczenleyici: ";

    public TrimEditorGUI(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    public void open(Player player, Kit kit) {
        this.open(player, kit, Page.PATTERNS);
    }

    public void open(Player player, Kit kit, Page page) {
        Inventory gui = Bukkit.createInventory(null, (int)54, (String)(GUI_TITLE + (page == Page.PATTERNS ? "Desenler" : "Materyaller")));
        player.setMetadata("editing_kit", (MetadataValue)new FixedMetadataValue((Plugin)this.plugin, (Object)kit.getName()));
        player.setMetadata("trim_page", (MetadataValue)new FixedMetadataValue((Plugin)this.plugin, (Object)page.name()));
        ItemStack border = this.createItem(Material.GRAY_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < 54; ++i) {
            gui.setItem(i, border);
        }
        PlayerDataManager.PlayerKitData data = this.plugin.getPlayerDataManager().loadPlayerKit(player.getUniqueId(), kit.getName());
        String currentPattern = data != null ? data.getTrimPattern() : kit.getTrimPattern();
        String currentMaterial = data != null ? data.getTrimMaterial() : kit.getTrimMaterial();
        String string = currentMaterial;
        if (page == Page.PATTERNS) {
            int slot = 10;
            String[] patterns = new String[]{"SENTRY", "VEX", "WILD", "COAST", "DUNE", "WAYFINDER", "RAISER", "SHAPER", "HOST", "WARD", "SILENCE", "SNOUT", "RIB", "EYE", "SPIRE", "TIDE"};
            for (String patternName : patterns) {
                Material mat = Material.matchMaterial((String)(patternName + "_ARMOR_TRIM_SMITHING_TEMPLATE"));
                if (mat == null) continue;
                boolean isSelected = currentPattern != null && currentPattern.equalsIgnoreCase(patternName);
                ItemStack item = this.createItem(mat, (isSelected ? "\u00a7a\u00bb " : "\u00a7e") + patternName, Arrays.asList("\u00a77Desen se\u00e7mek i\u00e7in t\u0131kla."));
                if (isSelected) {
                    ItemMeta meta = item.getItemMeta();
                    meta.addEnchant(Enchantment.UNBREAKING, 1, true);
                    meta.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
                    item.setItemMeta(meta);
                }
                gui.setItem(slot++, item);
                if (slot % 9 != 8) continue;
                slot += 2;
            }
            gui.setItem(53, this.createItem(Material.ARROW, "\u00a7aSonraki Sayfa: Materyaller", Arrays.asList("\u00a77Materyal se\u00e7imine ge\u00e7er.")));
        } else {
            int slot = 10;
            String[] materials = new String[]{"NETHERITE", "DIAMOND", "GOLD", "IRON", "EMERALD", "REDSTONE", "LAPIS", "AMETHYST", "QUARTZ", "COPPER"};
            for (String materialName : materials) {
                Material mat = Material.matchMaterial((String)(materialName + "_INGOT"));
                if (mat == null) {
                    mat = Material.matchMaterial((String)(materialName + "_CRYSTAL"));
                }
                if (mat == null) {
                    mat = Material.matchMaterial((String)materialName);
                }
                if (mat == null && materialName.equals("AMETHYST")) {
                    mat = Material.AMETHYST_SHARD;
                }
                if (mat == null && materialName.equals("LAPIS")) {
                    mat = Material.LAPIS_LAZULI;
                }
                if (mat == null) continue;
                boolean isSelected = currentMaterial != null && currentMaterial.equalsIgnoreCase(materialName);
                ItemStack item = this.createItem(mat, (isSelected ? "\u00a7a\u00bb " : "\u00a7e") + materialName, Arrays.asList("\u00a77Materyal se\u00e7mek i\u00e7in t\u0131kla."));
                if (isSelected) {
                    ItemMeta meta = item.getItemMeta();
                    meta.addEnchant(Enchantment.UNBREAKING, 1, true);
                    meta.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
                    item.setItemMeta(meta);
                }
                gui.setItem(slot++, item);
                if (slot % 9 != 8) continue;
                slot += 2;
            }
            gui.setItem(53, this.createItem(Material.ARROW, "\u00a7c\u00d6nceki Sayfa: Desenler", Arrays.asList("\u00a77Desen se\u00e7imine d\u00f6ner.")));
        }
        gui.setItem(46, this.createItem(Material.NETHER_STAR, "\u00a7bT\u00fcm Kitlere Uygula", Arrays.asList("\u00a77Bu trimi t\u00fcm z\u0131rhl\u0131 kitlere kopyalar.")));
        gui.setItem(49, this.createItem(Material.LAVA_BUCKET, "\u00a7cTrimi Kald\u0131r", Arrays.asList("\u00a77Se\u00e7ili trimi siler.")));
        gui.setItem(45, this.createItem(Material.BARRIER, "\u00a7c\u00a7lGeri D\u00f6n", Arrays.asList("\u00a77\u00d6nceki men\u00fcye d\u00f6ner.")));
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

    public static enum Page {
        PATTERNS,
        MATERIALS;

    }
}

