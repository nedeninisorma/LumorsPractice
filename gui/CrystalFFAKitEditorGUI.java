package me.arzolk.practice.gui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.data.PlayerDataManager;
import me.arzolk.practice.kit.Kit;
import me.arzolk.practice.util.SoundUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ArmorMeta;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.inventory.meta.trim.ArmorTrim;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.inventory.meta.trim.TrimPattern;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionType;

public class CrystalFFAKitEditorGUI {
    private final PracticePlugin plugin;
    public static final String GUI_TITLE = "\u00a78\u00a7l\u00bb \u00a7b\u00a7lCrystal FFA D\u00fczenleyici: \u00a7e";

    public CrystalFFAKitEditorGUI(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    public void open(Player player, Kit kit, Tab tab) {
        String activeKit = this.plugin.getFFAManager().getPlayerActiveKit(player.getUniqueId());
        if (activeKit == null) activeKit = "crystal_ffa";
        
        boolean miscActive = player.hasMetadata("crystal_ffa_misc_toggle") && ((MetadataValue)player.getMetadata("crystal_ffa_misc_toggle").get(0)).asBoolean();
        Inventory gui = Bukkit.createInventory(null, (int)54, (String)(GUI_TITLE + (miscActive ? "MISC" : tab.name())));
        player.setMetadata("editing_kit", (MetadataValue)new FixedMetadataValue((Plugin)this.plugin, (Object)activeKit));
        player.setMetadata("crystal_ffa_tab", (MetadataValue)new FixedMetadataValue((Plugin)this.plugin, (Object)tab.name()));
        PlayerDataManager.PlayerKitData customKitData = this.plugin.getPlayerDataManager().loadPlayerKit(player.getUniqueId(), activeKit);
        if (!player.hasMetadata("editing_kit_initialized")) {
            player.getInventory().clear();
            if (customKitData != null) {
                player.getInventory().setContents(customKitData.getInventory());
            } else if (this.plugin.getFFAManager().getFFAArenaByPlayer(player) != null && this.plugin.getFFAManager().getFFAArenaByPlayer(player).getDefaultItems() != null) {
                player.getInventory().setContents(this.plugin.getFFAManager().getFFAArenaByPlayer(player).getDefaultItems());
            } else {
                ItemStack[] defaultKitInv = kit.getInventory();
                player.getInventory().setContents(defaultKitInv);
            }
            player.setMetadata("editing_kit_initialized", (MetadataValue)new FixedMetadataValue((Plugin)this.plugin, (Object)true));
        }
        if (miscActive) {
            gui.setItem(8, this.createItem(Material.PINK_STAINED_GLASS_PANE, "\u00a7c\u00a7lA\u015fa\u011f\u0131", Arrays.asList("\u00a77T\u0131kla ve ana kategorilere d\u00f6n.")));
        } else {
            gui.setItem(8, this.createItem(Material.LIME_STAINED_GLASS_PANE, "\u00a7a\u00a7lYukar\u0131", Arrays.asList("\u00a77T\u0131kla ve di\u011fer e\u015fyalar\u0131 g\u00f6r.")));
        }
        if (miscActive) {
            gui.setItem(17, this.createItem(Material.PURPLE_SHULKER_BOX, "\u00a7d\u00a7lDi\u011fer", Arrays.asList("\u00a77T\u0131kla ve di\u011fer e\u015fyalar\u0131 g\u00f6r.")));
            gui.setItem(26, this.createItem(Material.GRAY_STAINED_GLASS_PANE, " ", null));
            gui.setItem(35, this.createItem(Material.GRAY_STAINED_GLASS_PANE, " ", null));
            this.fillMisc(gui);
        } else {
            gui.setItem(17, this.createItem(Material.DIAMOND_SWORD, "\u00a7b\u00a7lSald\u0131r\u0131", Arrays.asList("\u00a77T\u0131kla ve silahlar\u0131 g\u00f6r.")));
            gui.setItem(26, this.createItem(Material.ENDER_PEARL, "\u00a7d\u00a7lE\u015fyalar", Arrays.asList("\u00a77T\u0131kla ve e\u015fyalar\u0131 g\u00f6r.")));
            gui.setItem(35, this.createItem(Material.HONEY_BOTTLE, "\u00a76\u00a7lYiyecekler", Arrays.asList("\u00a77T\u0131kla ve yiyecekleri g\u00f6r.")));
            switch (tab.ordinal()) {
                case 0: {
                    this.fillMelee(gui);
                    break;
                }
                case 1: {
                    this.fillUtilities(gui);
                    break;
                }
                case 2: {
                    this.fillConsumables(gui);
                    break;
                }
                case 3: {
                    this.fillMisc(gui);
                }
            }
        }
        gui.setItem(44, this.createItem(Material.GRAY_STAINED_GLASS_PANE, " ", null));
        String trimName = "\u00a7d.\u2726 \u00b7\u032e\u0307\u032f Desen D\u00fczenleyici";
        ArrayList<String> trimLore = new ArrayList<String>();
        if (!player.hasPermission("practice.trim")) {
            trimLore.add("\u00a77\u00a7l\u00bb \u00a77\ud83d\udd12\u00a7cBir \u00a76VIP \u00a7cR\u00fctbesiyle bu \u00f6zelli\u011fin kilidini a\u00e7\u0131n");
        } else {
            trimLore.add("\u00a77T\u0131kla ve z\u0131rh trimlerini ayarla.");
        }
        gui.setItem(45, this.createItem(Material.HEAVY_CORE, trimName, trimLore));
        String p = customKitData != null ? customKitData.getTrimPattern() : kit.getTrimPattern();
        String m = customKitData != null ? customKitData.getTrimMaterial() : kit.getTrimMaterial();
        ItemStack[] armor_pieces = customKitData != null ? customKitData.getArmor() : null;
        ItemStack[] itemStackArray = armor_pieces;
        if (armor_pieces == null || armor_pieces.length < 4) {
            ItemStack[] newArmor = new ItemStack[4];
            if (armor_pieces != null && armor_pieces.length > 0) {
                System.arraycopy(armor_pieces, 0, newArmor, 0, Math.min(armor_pieces.length, 4));
            } else {
                newArmor[0] = this.createBestItem(Material.NETHERITE_BOOTS, null);
                newArmor[1] = this.createBestItem(Material.NETHERITE_LEGGINGS, null);
                newArmor[2] = this.createBestItem(Material.NETHERITE_CHESTPLATE, null);
                newArmor[3] = this.createBestItem(Material.NETHERITE_HELMET, null);
            }
            armor_pieces = newArmor;
        }
        for (int i = 0; i < 4; ++i) {
            int slot = 50 - i;
            ItemStack item = armor_pieces[i];
            if (item == null || item.getType() == Material.AIR || item.getType() == Material.ARMOR_STAND) {
                Material defaultMat = i == 3 ? Material.NETHERITE_HELMET : (i == 2 ? Material.NETHERITE_CHESTPLATE : (i == 1 ? Material.NETHERITE_LEGGINGS : Material.NETHERITE_BOOTS));
                item = this.createBestItem(defaultMat, null);
            }
            ItemStack clone = item.clone();
            this.applyTrim(clone, p, m);
            gui.setItem(slot, this.applyKitItemLore(clone, true));
        }
        ItemStack offhand = customKitData != null ? customKitData.getOffhand() : kit.getOffhandItem();
        if (offhand == null || offhand.getType() == Material.AIR || offhand.getType() == Material.ITEM_FRAME) {
            gui.setItem(51, this.createItem(Material.ITEM_FRAME, "\u00a7eSol El Bo\u015f", Arrays.asList("\u00a77Z\u0131rh, Totem veya Kalkan", "\u00a77koymak i\u00e7in t\u0131kla.", "\u00a76\u2699 D\u00fczenle: \u00a77Sol-Click")));
        } else {
            ItemStack clone = offhand.clone();
            this.applyTrim(clone, p, m);
            gui.setItem(51, this.applyKitItemLore(clone, true));
        }
        gui.setItem(53, this.createItem(Material.BARRIER, "\u00a7c\u00a7lKaydet ve Geri D\u00f6n", Arrays.asList("\u00a77D\u00fczeni kaydeder ve \u00e7\u0131kar.")));
        ItemStack border = this.createItem(Material.GRAY_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < 54; ++i) {
            if (i >= 47 && i <= 51 || i == 45 || i == 53 || i == 8 || i == 17 || i == 26 || i == 35 || i == 44 || gui.getItem(i) != null && gui.getItem(i).getType() != Material.AIR) continue;
            gui.setItem(i, border);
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
                TrimPattern pattern = (TrimPattern)Registry.TRIM_PATTERN.get(NamespacedKey.minecraft((String)trimPattern.toLowerCase()));
                TrimMaterial material = (TrimMaterial)Registry.TRIM_MATERIAL.get(NamespacedKey.minecraft((String)trimMaterial.toLowerCase()));
                if (pattern != null && material != null) {
                    armorMeta.setTrim(new ArmorTrim(material, pattern));
                    item.setItemMeta((ItemMeta)armorMeta);
                }
            } catch (Exception exception) {
                // empty catch block
            }
        }
    }

    private void fillMelee(Inventory gui) {
        gui.setItem(10, this.createBestItem(Material.NETHERITE_HELMET, null));
        gui.setItem(11, this.createBestItem(Material.NETHERITE_CHESTPLATE, null));
        gui.setItem(12, this.createBestItem(Material.NETHERITE_LEGGINGS, null));
        gui.setItem(13, this.createBestItem(Material.NETHERITE_BOOTS, null));
        gui.setItem(14, this.createBestItem(Material.TOTEM_OF_UNDYING, null));
        gui.setItem(15, this.createBestItem(Material.SHIELD, null));
        gui.setItem(19, this.createBestItem(Material.NETHERITE_SWORD, null));
        gui.setItem(20, this.createBestItem(Material.NETHERITE_AXE, null));
        gui.setItem(21, this.createBestItem(Material.TRIDENT, null));
        gui.setItem(22, this.createBestItem(Material.MACE, null));
        gui.setItem(23, this.createBestItem(Material.BOW, null));
        gui.setItem(24, this.createBestItem(Material.CROSSBOW, null));
        gui.setItem(28, this.createBestItem(Material.NETHERITE_PICKAXE, null));
        gui.setItem(29, this.createBestItem(Material.NETHERITE_SHOVEL, null));
        gui.setItem(30, this.createBestItem(Material.ELYTRA, null));
        gui.setItem(31, this.createBestItem(Material.FIREWORK_ROCKET, null));
        gui.setItem(32, this.createBestItem(Material.ARROW, null));
        gui.setItem(33, this.createBestItem(Material.TIPPED_ARROW, null));
    }

    private void fillUtilities(Inventory gui) {
        gui.setItem(10, this.createBestItem(Material.END_CRYSTAL, null));
        gui.setItem(11, this.createBestItem(Material.OBSIDIAN, null));
        gui.setItem(12, this.createBestItem(Material.ENDER_PEARL, null));
        gui.setItem(13, this.createBestItem(Material.WATER_BUCKET, null));
        gui.setItem(14, this.createBestItem(Material.OAK_BOAT, null));
        gui.setItem(15, this.createBestItem(Material.FISHING_ROD, null));
        gui.setItem(19, this.createBestItem(Material.RESPAWN_ANCHOR, null));
        gui.setItem(20, this.createBestItem(Material.GLOWSTONE, null));
        gui.setItem(21, this.createBestItem(Material.EXPERIENCE_BOTTLE, null));
        gui.setItem(22, this.createBestItem(Material.COBWEB, null));
        gui.setItem(23, this.createBestItem(Material.SNOWBALL, null));
        gui.setItem(24, this.createBestItem(Material.FLINT_AND_STEEL, null));
        gui.setItem(28, this.createBestItem(Material.TNT_MINECART, null));
        gui.setItem(29, this.createBestItem(Material.TNT, null));
        gui.setItem(30, this.createBestItem(Material.RAIL, null));
        gui.setItem(31, this.createBestItem(Material.COBBLESTONE, null));
        gui.setItem(32, this.createBestItem(Material.SLIME_BLOCK, null));
        gui.setItem(33, this.createBestItem(Material.ANVIL, null));
    }

    private void fillConsumables(Inventory gui) {
        gui.setItem(10, this.createBestItem(Material.ENCHANTED_GOLDEN_APPLE, null));
        gui.setItem(11, this.createBestItem(Material.GOLDEN_APPLE, null));
        gui.setItem(12, this.createBestItem(Material.GOLDEN_CARROT, null));
        gui.setItem(13, this.createBestItem(Material.COOKED_BEEF, null));
        gui.setItem(14, this.createBestItem(Material.CHORUS_FRUIT, null));
        gui.setItem(15, this.createBestItem(Material.CAKE, null));
        gui.setItem(19, this.createBestItem(Material.PUFFERFISH, null));
        gui.setItem(20, this.createBestItem(Material.SWEET_BERRIES, null));
        gui.setItem(21, this.createBestItem(Material.COOKED_PORKCHOP, null));
        gui.setItem(22, this.createBestItem(Material.MUSHROOM_STEW, null));
        gui.setItem(23, this.createBestItem(Material.HONEY_BOTTLE, null));
        gui.setItem(24, this.createBestItem(Material.MILK_BUCKET, null));
        gui.setItem(28, this.createBestItem(Material.POTION, null));
        gui.setItem(29, this.createBestItem(Material.POTION, null));
        gui.setItem(30, this.createBestItem(Material.POTION, null));
        gui.setItem(33, this.createBestItem(Material.SUSPICIOUS_STEW, null));
    }

    private void fillMisc(Inventory gui) {
        gui.setItem(10, this.createBestItem(Material.OAK_LOG, null));
        gui.setItem(11, this.createBestItem(Material.HONEY_BLOCK, null));
        gui.setItem(12, this.createBestItem(Material.BLUE_ICE, null));
        gui.setItem(13, this.createBestItem(Material.SPONGE, null));
        gui.setItem(14, this.createBestItem(Material.SAND, null));
        gui.setItem(15, this.createBestItem(Material.GRAVEL, null));
        gui.setItem(19, this.createBestItem(Material.CRAFTING_TABLE, null));
        gui.setItem(20, this.createBestItem(Material.ANVIL, null));
        gui.setItem(21, this.createBestItem(Material.ENDER_CHEST, null));
        gui.setItem(22, this.createBestItem(Material.REDSTONE_BLOCK, null));
        gui.setItem(23, this.createBestItem(Material.PURPLE_SHULKER_BOX, null));
        gui.setItem(24, this.createBestItem(Material.POINTED_DRIPSTONE, null));
        gui.setItem(28, this.createBestItem(Material.SCAFFOLDING, null));
        gui.setItem(29, this.createBestItem(Material.END_ROD, null));
        gui.setItem(30, this.createBestItem(Material.ARMOR_STAND, null));
        gui.setItem(31, this.createBestItem(Material.SHEARS, null));
    }

    private ItemStack createItem(Material material, String name, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            if (name != null) {
                meta.setDisplayName(name);
            }
            if (lore != null) {
                meta.setLore(lore);
            }
            item.setItemMeta(meta);
        }
        return item;
    }

    private ItemStack createBestItem(Material material, String name) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            if (name != null) {
                meta.setDisplayName(name);
            }
            meta.setLore(Arrays.asList("\u00a76\u24d8 D\u00fczenlemek i\u00e7in envantere ta\u015f\u0131y\u0131n."));
            item.setItemMeta(meta);
        }
        if (material.name().contains("HELMET")) {
            item.addUnsafeEnchantment(Enchantment.PROTECTION, 4);
            item.addUnsafeEnchantment(Enchantment.RESPIRATION, 3);
            item.addUnsafeEnchantment(Enchantment.AQUA_AFFINITY, 1);
            item.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
            item.addUnsafeEnchantment(Enchantment.MENDING, 1);
        } else if (material.name().contains("CHESTPLATE")) {
            item.addUnsafeEnchantment(Enchantment.PROTECTION, 4);
            item.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
            item.addUnsafeEnchantment(Enchantment.MENDING, 1);
        } else if (material.name().contains("LEGGINGS")) {
            item.addUnsafeEnchantment(Enchantment.BLAST_PROTECTION, 4);
            item.addUnsafeEnchantment(Enchantment.SWIFT_SNEAK, 3);
            item.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
            item.addUnsafeEnchantment(Enchantment.MENDING, 1);
        } else if (material.name().contains("BOOTS")) {
            item.addUnsafeEnchantment(Enchantment.PROTECTION, 4);
            item.addUnsafeEnchantment(Enchantment.FEATHER_FALLING, 4);
            item.addUnsafeEnchantment(Enchantment.SOUL_SPEED, 3);
            item.addUnsafeEnchantment(Enchantment.DEPTH_STRIDER, 3);
            item.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
            item.addUnsafeEnchantment(Enchantment.MENDING, 1);
        } else if (material == Material.NETHERITE_SWORD) {
            item.addUnsafeEnchantment(Enchantment.SHARPNESS, 5);
            item.addUnsafeEnchantment(Enchantment.SWEEPING_EDGE, 3);
            item.addUnsafeEnchantment(Enchantment.KNOCKBACK, 1);
            item.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
        } else if (material == Material.NETHERITE_AXE) {
            item.addUnsafeEnchantment(Enchantment.SHARPNESS, 5);
            item.addUnsafeEnchantment(Enchantment.EFFICIENCY, 5);
            item.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
        } else if (material == Material.BOW) {
            item.addUnsafeEnchantment(Enchantment.POWER, 5);
            item.addUnsafeEnchantment(Enchantment.FLAME, 1);
            item.addUnsafeEnchantment(Enchantment.PUNCH, 2);
            item.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
            item.addUnsafeEnchantment(Enchantment.INFINITY, 1);
        } else if (material == Material.CROSSBOW) {
            item.addUnsafeEnchantment(Enchantment.MULTISHOT, 1);
            item.addUnsafeEnchantment(Enchantment.QUICK_CHARGE, 3);
            item.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
        } else if (material == Material.MACE) {
            item.addUnsafeEnchantment(Enchantment.DENSITY, 5);
            item.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
        } else if (material == Material.TRIDENT) {
            item.addUnsafeEnchantment(Enchantment.RIPTIDE, 3);
            item.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
            item.addUnsafeEnchantment(Enchantment.IMPALING, 5);
        } else if (material == Material.SHIELD) {
            item.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
            item.addUnsafeEnchantment(Enchantment.MENDING, 1);
        } else if (material == Material.NETHERITE_PICKAXE || material == Material.NETHERITE_SHOVEL) {
            item.addUnsafeEnchantment(Enchantment.EFFICIENCY, 5);
            item.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
        } else if (material == Material.FIREWORK_ROCKET) {
            if (item.getItemMeta() instanceof FireworkMeta) {
                FireworkMeta fireworkMeta = (FireworkMeta)item.getItemMeta();
                fireworkMeta.setPower(3);
                item.setItemMeta((ItemMeta)fireworkMeta);
            }
        } else if (material == Material.TIPPED_ARROW && item.getItemMeta() instanceof PotionMeta) {
            PotionMeta potionMeta = (PotionMeta)item.getItemMeta();
            potionMeta.setBasePotionType(PotionType.SLOW_FALLING);
            item.setItemMeta((ItemMeta)potionMeta);
        }
        return item;
    }

    private ItemStack applyKitItemLore(ItemStack item, boolean isArmorSlot) {
        if (item == null || item.getType() == Material.AIR) {
            return item;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setLore(Arrays.asList(
                isArmorSlot ? "\u00a76\u2699 D\u00fczenle: \u00a77Sol-Click" : "\u00a76\u2699 D\u00fczenle: \u00a77Shift-Click",
                "\u00a79\u267b Kopyala: \u00a77Sa\u011f-Click",
                "\u00a7c\u274c F\u0131rlat: \u00a77Q"
            ));
            item.setItemMeta(meta);
        }
        return item;
    }

    public static enum Tab {
        MELEE,
        UTILITIES,
        CONSUMABLES,
        MISC;

    }
}

