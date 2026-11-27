package me.arzolk.practice.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Subcommand;
import java.util.List;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.gui.CustomKitGUI;
import me.arzolk.practice.kit.CustomKit;
import me.arzolk.practice.util.SoundUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

@CommandAlias(value="customkit|ckit")
public class CustomKitCommand
extends BaseCommand {
    private final PracticePlugin plugin;

    public CustomKitCommand(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    @Default
    public void onDefault(Player player) {
        new CustomKitGUI(this.plugin).open(player);
    }

    @Subcommand(value="save")
    public void onSave(Player player, String kitName) {
        if (kitName == null || kitName.isEmpty()) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cKullan\u0131m: /customkit save <isim>");
            return;
        }
        ItemStack iconItem = player.getInventory().getItemInMainHand();
        if (iconItem == null || iconItem.getType() == Material.AIR) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cElinde bir item tutmal\u0131s\u0131n! Bu item kit ikonu olacak.");
            return;
        }
        CustomKit kit = this.plugin.getCustomKitManager().createCustomKit(player, kitName, "\u00a7d\u00a7l" + kitName, iconItem.getType());
        if (kit == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cBu isimde bir custom kit zaten var!");
            return;
        }
        ItemStack[] armor = (ItemStack[])player.getInventory().getArmorContents().clone();
        kit.setArmorContents(armor);
        ItemStack[] inventory = new ItemStack[36];
        for (int i = 0; i < 36; ++i) {
            ItemStack item = player.getInventory().getItem(i);
            inventory[i] = item != null ? item.clone() : null;
        }
        kit.setInventoryContents(inventory);
        SoundUtil.playKitSave(player);
        player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aCustom kit '" + kitName + "' kaydedildi!");
        Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> {
            if (this.plugin.getPlayerListener() != null) {
                this.plugin.getPlayerListener().givePracticeItems(player);
            }
        }, 1L);
    }

    @Subcommand(value="delete|remove")
    public void onDelete(Player player, String kitName) {
        if (kitName == null || kitName.isEmpty()) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cKullan\u0131m: /customkit delete <isim>");
            return;
        }
        if (this.plugin.getCustomKitManager().deleteCustomKit(player.getUniqueId(), kitName)) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aCustom kit '" + kitName + "' silindi!");
        } else {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cBu isimde bir custom kit bulunamad\u0131!");
        }
    }

    @Subcommand(value="list")
    public void onList(Player player) {
        List<CustomKit> kits = this.plugin.getCustomKitManager().getPlayerKits(player.getUniqueId());
        if (kits.isEmpty()) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cHi\u00e7 custom kit'in yok!");
            return;
        }
        player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7eCustom Kitlerin:");
        for (CustomKit kit : kits) {
            player.sendMessage("\u00a77- \u00a7d" + kit.getCustomName());
        }
    }
}

