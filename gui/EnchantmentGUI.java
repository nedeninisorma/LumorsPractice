package me.arzolk.practice.gui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import me.arzolk.practice.PracticePlugin;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class EnchantmentGUI {
    private final PracticePlugin plugin;
    public static final String GUI_TITLE = "\u00a78\u00a7l\u00bb \u00a7b\u00a7lB\u00fcy\u00fc D\u00fczenleyici";

    public EnchantmentGUI(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    public void open(Player player, ItemStack item) {
        Inventory gui = Bukkit.createInventory(null, (int)54, (String)GUI_TITLE);
        ItemStack border = this.createItem(Material.GRAY_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < 54; ++i) {
            if (i >= 9 && i < 45 && i % 9 != 0 && i % 9 != 8) continue;
            gui.setItem(i, border);
        }
        gui.setItem(4, item.clone());
        List<Enchantment> enchants = this.getApplicableEnchantments(item.getType());
        int slot = 10;
        for (Enchantment enchant : enchants) {
            int currentLevel = item.getEnchantmentLevel(enchant);
            int maxLevel = enchant.getMaxLevel();
            ItemStack book = new ItemStack(Material.ENCHANTED_BOOK);
            ItemMeta meta = book.getItemMeta();
            if (meta != null) {
                String name = this.formatEnchantmentName(enchant.getKey().getKey());
                meta.setDisplayName("\u00a7d\u00a7l" + name);
                meta.setLore(Arrays.asList("\u00a77Seviye: \u00a7e" + currentLevel + " / " + maxLevel, "", "\u00a7eT\u0131kla: Seviyeyi art\u0131r", "\u00a77(Max seviyede s\u0131f\u0131rlan\u0131r)"));
                book.setItemMeta(meta);
            }
            gui.setItem(slot, book);
            if (++slot % 9 != 8) continue;
            slot += 2;
        }
        gui.setItem(49, this.createItem(Material.BARRIER, "\u00a7c\u00a7lGeri D\u00f6n", Arrays.asList("\u00a77E\u015fya men\u00fcs\u00fcne d\u00f6ner.")));
        player.openInventory(gui);
    }

    private List<Enchantment> getApplicableEnchantments(Material material) {
        ArrayList<Enchantment> enchantments = new ArrayList<Enchantment>();
        String name = material.name();
        if (name.contains("HELMET") || name.contains("CHESTPLATE") || name.contains("LEGGINGS") || name.contains("BOOTS")) {
            enchantments.add(Enchantment.PROTECTION);
            enchantments.add(Enchantment.FIRE_PROTECTION);
            enchantments.add(Enchantment.BLAST_PROTECTION);
            enchantments.add(Enchantment.PROJECTILE_PROTECTION);
            enchantments.add(Enchantment.THORNS);
            enchantments.add(Enchantment.UNBREAKING);
            enchantments.add(Enchantment.MENDING);
            if (name.contains("HELMET")) {
                enchantments.add(Enchantment.RESPIRATION);
                enchantments.add(Enchantment.AQUA_AFFINITY);
            }
            if (name.contains("BOOTS")) {
                enchantments.add(Enchantment.FEATHER_FALLING);
                enchantments.add(Enchantment.DEPTH_STRIDER);
                enchantments.add(Enchantment.SOUL_SPEED);
            }
            if (name.contains("LEGGINGS")) {
                enchantments.add(Enchantment.SWIFT_SNEAK);
            }
        } else if (name.contains("SWORD") || name.contains("AXE")) {
            enchantments.add(Enchantment.SHARPNESS);
            enchantments.add(Enchantment.FIRE_ASPECT);
            enchantments.add(Enchantment.KNOCKBACK);
            enchantments.add(Enchantment.LOOTING);
            enchantments.add(Enchantment.UNBREAKING);
            enchantments.add(Enchantment.MENDING);
            if (name.contains("SWORD")) {
                enchantments.add(Enchantment.SWEEPING_EDGE);
            } else {
                enchantments.add(Enchantment.EFFICIENCY);
            }
        } else if (material == Material.BOW || material == Material.CROSSBOW) {
            enchantments.add(Enchantment.POWER);
            enchantments.add(Enchantment.PUNCH);
            enchantments.add(Enchantment.FLAME);
            enchantments.add(Enchantment.UNBREAKING);
            enchantments.add(Enchantment.MENDING);
            if (material == Material.BOW) {
                enchantments.add(Enchantment.INFINITY);
            } else {
                enchantments.add(Enchantment.MULTISHOT);
                enchantments.add(Enchantment.QUICK_CHARGE);
            }
        } else if (material == Material.TRIDENT) {
            enchantments.add(Enchantment.IMPALING);
            enchantments.add(Enchantment.RIPTIDE);
            enchantments.add(Enchantment.LOYALTY);
            enchantments.add(Enchantment.CHANNELING);
            enchantments.add(Enchantment.UNBREAKING);
            enchantments.add(Enchantment.MENDING);
        } else if (material == Material.MACE) {
            enchantments.add(Enchantment.DENSITY);
            enchantments.add(Enchantment.BREACH);
            enchantments.add(Enchantment.UNBREAKING);
            enchantments.add(Enchantment.MENDING);
        } else if (name.contains("PICKAXE") || name.contains("SHOVEL")) {
            enchantments.add(Enchantment.EFFICIENCY);
            enchantments.add(Enchantment.FORTUNE);
            enchantments.add(Enchantment.SILK_TOUCH);
            enchantments.add(Enchantment.UNBREAKING);
            enchantments.add(Enchantment.MENDING);
        }
        return enchantments;
    }

    private String formatEnchantmentName(String key) {
        String name = key.toLowerCase().replace("_", " ");
        String[] words = name.split(" ");
        StringBuilder result = new StringBuilder();
        for (String word : words) {
            if (word.length() <= 0) continue;
            result.append(Character.toUpperCase(word.charAt(0)));
            if (word.length() > 1) {
                result.append(word.substring(1));
            }
            result.append(" ");
        }
        return result.toString().trim();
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

