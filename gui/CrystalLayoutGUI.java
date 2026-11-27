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
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class CrystalLayoutGUI {
   private final PracticePlugin plugin;
   public static final String GUI_TITLE = "§8§l» §dCrystal Kit Seçimi";

   public CrystalLayoutGUI(PracticePlugin plugin) {
      this.plugin = plugin;
   }

   public void open(Player player) {
      Inventory gui = Bukkit.createInventory((InventoryHolder)null, 54, "§8§l» §dCrystal Kit Seçimi");
      ItemStack border = this.createItem(Material.GRAY_STAINED_GLASS_PANE, " ", (List)null, false);

      int activeLayout;
      for(activeLayout = 0; activeLayout < 54; ++activeLayout) {
         gui.setItem(activeLayout, border);
      }

      activeLayout = this.plugin.getPlayerDataManager().getActiveCrystalLayout(player.getUniqueId());
      if (activeLayout <= 0) {
         activeLayout = 1;
      }

      gui.setItem(10, this.createLayoutItem(1, activeLayout == 1));
      gui.setItem(12, this.createLayoutItem(2, activeLayout == 2));
      gui.setItem(14, this.createLayoutItem(3, activeLayout == 3));
      gui.setItem(16, this.createLayoutItem(4, activeLayout == 4));
      ItemStack back = this.createItem(Material.BARRIER, "§c§lGeri Dön", Arrays.asList("§7Kit düzenleyiciye geri döner."), false);
      gui.setItem(49, back);
      player.openInventory(gui);
      SoundUtil.playClick(player);
   }

   private ItemStack createLayoutItem(int id, boolean active) {
      ItemStack item = new ItemStack(active ? Material.ENCHANTED_BOOK : Material.BOOK);
      ItemMeta meta = item.getItemMeta();
      if (meta != null) {
         meta.setDisplayName("§d§lCrystal Kit #" + id);
         meta.setLore(Arrays.asList("§7Bu kristal şablonunu seçmek veya düzenlemek", "§7için tıklayın.", "", "§5➤ Seç: §7Sol Click", "§6⚒ Düzenle: §7Sağ Click", "§d\ud83d\udce6 Sıfırla: §7Shift-Sağ-Click", "", active ? "§a● ŞU AN KULLANILIYOR" : "§e● SEÇMEK İÇİN TIKLA"));
         if (active) {
            meta.addEnchant(Enchantment.PROTECTION, 1, true);
            meta.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
         }

         item.setItemMeta(meta);
      }

      return item;
   }

   private ItemStack createItem(Material material, String name, List<String> lore, boolean enchant) {
      ItemStack item = new ItemStack(material);
      ItemMeta meta = item.getItemMeta();
      if (meta != null) {
         meta.setDisplayName(name);
         if (lore != null) {
            meta.setLore(lore);
         }

         if (enchant) {
            meta.addEnchant(Enchantment.PROTECTION, 1, true);
            meta.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
         }

         item.setItemMeta(meta);
      }

      return item;
   }
}
