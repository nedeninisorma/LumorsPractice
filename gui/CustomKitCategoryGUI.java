package me.arzolk.practice.gui;

import java.util.Arrays;
import java.util.List;
import me.arzolk.practice.PracticePlugin;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class CustomKitCategoryGUI {
    private final PracticePlugin plugin;
    private final String category;
    private static final String GUI_TITLE = "\u00a78\u00a7l\u00bb \u00a7d\u00a7lCustom Kit - ";

    public CustomKitCategoryGUI(PracticePlugin plugin, String category) {
        this.plugin = plugin;
        this.category = category;
    }

    public void open(Player player) {
        int i;
        Inventory gui = Bukkit.createInventory(null, (int)54, (String)(GUI_TITLE + this.category));
        ItemStack border = this.createItem(Material.GRAY_STAINED_GLASS_PANE, " ", null);
        for (i = 0; i < 9; ++i) {
            gui.setItem(i, border);
            gui.setItem(i + 45, border);
        }
        for (i = 0; i < 54; i += 9) {
            gui.setItem(i, border);
            gui.setItem(i + 8, border);
        }
        int slot = 9;
        List<Material> items = this.getCategoryItems(this.category);
        for (Material material : items) {
            if (slot > 44) break;
            ItemStack item = new ItemStack(material);
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                meta.setDisplayName("\u00a7e" + this.formatMaterialName(material));
                meta.setLore(Arrays.asList("\u00a77T\u0131kla ve envanterine ekle"));
            }
            item.setItemMeta(meta);
            gui.setItem(slot, item);
            if ((++slot - 9) % 9 != 0) continue;
            slot += 2;
        }
        ItemStack backButton = this.createItem(Material.ARROW, "\u00a7c\u00a7l\u2190 Geri", Arrays.asList("\u00a77\u00d6nceki men\u00fcye d\u00f6n"));
        gui.setItem(49, backButton);
        player.openInventory(gui);
    }

    private List<Material> getCategoryItems(String category) {
        switch (category.toLowerCase()) {
            case "weapons": {
                return Arrays.asList(Material.WOODEN_SWORD, Material.STONE_SWORD, Material.IRON_SWORD, Material.GOLDEN_SWORD, Material.DIAMOND_SWORD, Material.NETHERITE_SWORD, Material.WOODEN_AXE, Material.STONE_AXE, Material.IRON_AXE, Material.GOLDEN_AXE, Material.DIAMOND_AXE, Material.NETHERITE_AXE, Material.MACE, Material.BOW, Material.CROSSBOW, Material.TRIDENT);
            }
            case "armor": {
                return Arrays.asList(Material.LEATHER_HELMET, Material.LEATHER_CHESTPLATE, Material.LEATHER_LEGGINGS, Material.LEATHER_BOOTS, Material.IRON_HELMET, Material.IRON_CHESTPLATE, Material.IRON_LEGGINGS, Material.IRON_BOOTS, Material.GOLDEN_HELMET, Material.GOLDEN_CHESTPLATE, Material.GOLDEN_LEGGINGS, Material.GOLDEN_BOOTS, Material.DIAMOND_HELMET, Material.DIAMOND_CHESTPLATE, Material.DIAMOND_LEGGINGS, Material.DIAMOND_BOOTS, Material.NETHERITE_HELMET, Material.NETHERITE_CHESTPLATE, Material.NETHERITE_LEGGINGS, Material.NETHERITE_BOOTS, Material.TURTLE_HELMET, Material.ELYTRA);
            }
            case "tools": {
                return Arrays.asList(Material.WOODEN_PICKAXE, Material.STONE_PICKAXE, Material.IRON_PICKAXE, Material.GOLDEN_PICKAXE, Material.DIAMOND_PICKAXE, Material.NETHERITE_PICKAXE, Material.WOODEN_SHOVEL, Material.STONE_SHOVEL, Material.IRON_SHOVEL, Material.GOLDEN_SHOVEL, Material.DIAMOND_SHOVEL, Material.NETHERITE_SHOVEL, Material.WOODEN_HOE, Material.STONE_HOE, Material.IRON_HOE, Material.GOLDEN_HOE, Material.DIAMOND_HOE, Material.NETHERITE_HOE, Material.SHEARS, Material.FLINT_AND_STEEL);
            }
            case "blocks": {
                return Arrays.asList(Material.OBSIDIAN, Material.CRYING_OBSIDIAN, Material.CHEST, Material.ENDER_CHEST, Material.WHITE_WOOL, Material.OAK_PLANKS, Material.STONE, Material.COBBLESTONE, Material.GLASS, Material.GLASS_PANE, Material.LADDER, Material.WATER_BUCKET, Material.LAVA_BUCKET);
            }
            case "consumables": {
                return Arrays.asList(Material.GOLDEN_APPLE, Material.ENCHANTED_GOLDEN_APPLE, Material.BREAD, Material.COOKED_BEEF, Material.COOKED_PORKCHOP, Material.COOKED_CHICKEN, Material.COOKED_MUTTON, Material.COOKED_RABBIT, Material.CARROT, Material.POTATO, Material.BEETROOT, Material.MILK_BUCKET, Material.CAKE);
            }
            case "potions": {
                return Arrays.asList(Material.SPLASH_POTION, Material.TIPPED_ARROW, Material.EXPERIENCE_BOTTLE);
            }
            case "special": {
                return Arrays.asList(Material.ENDER_PEARL, Material.ENDER_EYE, Material.ENDER_CHEST, Material.TOTEM_OF_UNDYING, Material.GOLDEN_APPLE, Material.ENCHANTED_GOLDEN_APPLE, Material.FIRE_CHARGE, Material.FIREWORK_ROCKET, Material.TNT, Material.END_CRYSTAL, Material.RESPAWN_ANCHOR, Material.SHIELD);
            }
        }
        return Arrays.asList(new Material[0]);
    }

    private String formatMaterialName(Material material) {
        String name = material.name().toLowerCase().replace("_", " ");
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

