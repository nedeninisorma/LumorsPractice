package me.arzolk.practice.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Subcommand;
import java.util.Arrays;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.gui.KitSettingsGUI;
import me.arzolk.practice.kit.Kit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

@CommandAlias(value="kit")
@CommandPermission(value="practice.admin")
public class KitCommand
extends BaseCommand {
    private final PracticePlugin plugin;

    public KitCommand(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    @Default
    public void onDefault(Player player) {
        player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a76Kit Komutlar\u0131:");
        player.sendMessage("\u00a7e/kit olu\u015ftur <isim> \u00a77- Envanterinizden kit olu\u015fturur");
        player.sendMessage("\u00a7e/kit getir <isim> \u00a77- Kit e\u015fyalar\u0131n\u0131 verir");
        player.sendMessage("\u00a7e/kit ayarla <isim> \u00a77- Kiti envanterinize g\u00f6re g\u00fcnceller");
        player.sendMessage("\u00a7e/kit yenile \u00a77- Kitleri dosyadan yeniler");
        player.sendMessage("\u00a7e/kit ayarlar <isim> \u00a77- Kit ayarlar\u0131n\u0131 (GameMode, Rounds, etc) a\u00e7ar");
        player.sendMessage("\u00a7e/kit liste \u00a77- Kitleri listeler");
    }

    @Subcommand(value="create|olu\u015ftur")
    public void onKitCreate(Player player, String kitName) {
        if (kitName == null || kitName.isEmpty()) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cKullan\u0131m: /kit olu\u015ftur <isim>");
            return;
        }
        String lowerKitName = kitName.toLowerCase();
        if (this.plugin.getKitManager().kitExists(lowerKitName)) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cKit zaten mevcut: \u00a76" + kitName);
            return;
        }
        ItemStack iconItem = player.getInventory().getItemInMainHand();
        if (iconItem == null || iconItem.getType() == Material.AIR) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cElinizde bir e\u015fya tutun! Bu e\u015fya kitin simgesi olacak.");
            return;
        }
        ItemStack[] armor = player.getInventory().getArmorContents();
        ItemStack[] inventory = player.getInventory().getContents();
        Kit kit = new Kit(lowerKitName, "\u00a7e" + kitName, iconItem.getType(), 0, Arrays.asList("\u00a77Custom kit created by " + player.getName()));
        kit.setArmorContents(armor);
        kit.setInventoryContents(inventory);
        this.plugin.getKitManager().registerKit(kit);
        this.plugin.getKitManager().saveKitToYML(kit);
        player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aKit olu\u015fturuldu: \u00a76" + kitName);
    }

    @Subcommand(value="getloadout|getir")
    public void onKitGetLoadout(Player player, String kitName) {
        if (kitName == null || kitName.isEmpty()) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cKullan\u0131m: /kit getir <isim>");
            return;
        }
        Kit kit = this.plugin.getKitManager().getKit(kitName);
        if (kit == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cKit bulunamad\u0131: \u00a76" + kitName);
            return;
        }
        kit.apply(player, false);
        player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aKit e\u015fyalar\u0131 verildi: \u00a76" + kitName);
    }

    @Subcommand(value="setloadout|ayarla")
    public void onKitSetLoadout(Player player, String kitName) {
        if (kitName == null || kitName.isEmpty()) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cKullan\u0131m: /kit ayarla <isim>");
            return;
        }
        if (this.plugin.getMatchManager().getMatch(player) != null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "§cMaçtayken kit güncelleyemezsiniz!");
            return;
        }
        Kit kit = this.plugin.getKitManager().getKit(kitName);
        if (kit == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cKit bulunamad\u0131: \u00a76" + kitName);
            return;
        }
        ItemStack[] armor = player.getInventory().getArmorContents();
        ItemStack[] fullContents = player.getInventory().getContents();
        ItemStack[] inventory = new ItemStack[36];
        System.arraycopy(fullContents, 0, inventory, 0, 36);
        ItemStack offhand = player.getInventory().getItemInOffHand();
        kit.setArmorContents(armor);
        kit.setInventoryContents(inventory);
        kit.setOffhandItem(offhand);
        this.plugin.getKitManager().saveKitToYML(kit);
        player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aKit g\u00fcncellendi: \u00a76" + kitName);
    }

    @Subcommand(value="reload|yenile")
    public void onKitReload(Player player) {
        this.plugin.getKitManager().loadKits();
        player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aKitler yenilendi!");
    }

    @Subcommand(value="list|liste")
    public void onKitList(Player player) {
        player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a76Kitler:");
        for (Kit kit : this.plugin.getKitManager().getKits()) {
            player.sendMessage("\u00a77- \u00a7e" + kit.getName() + " \u00a77(" + kit.getDisplayName() + "\u00a77)");
        }
    }

    @Subcommand(value="settings|ayarlar_gui")
    public void onKitSettings(Player player, String kitName) {
        if (kitName == null || kitName.isEmpty()) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cKullan\u0131m: /kit ayarlar <isim>");
            return;
        }
        Kit kit = this.plugin.getKitManager().getKit(kitName);
        if (kit == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cKit bulunamad\u0131: \u00a76" + kitName);
            return;
        }
        new KitSettingsGUI(this.plugin, kit).open(player);
    }

    @Subcommand(value="colortheme")
    public void onKitColorTheme(Player player, String kitName, String color) {
        if (kitName == null || color == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "§cKullan\u0131m: /kit colortheme <kit ismi> <hex kodu veya renk ismi>");
            return;
        }
        Kit kit = this.plugin.getKitManager().getKit(kitName);
        if (kit == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "§cKit bulunamad\u0131: §6" + kitName);
            return;
        }
        String hexColor = me.arzolk.practice.util.StringUtil.getColorHex(color);
        kit.setColor(hexColor);
        this.plugin.getKitManager().saveKitToYML(kit);
        player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aKit \u00a76" + kitName + " \u00a7arenk temas\u0131 \u00a77[" + hexColor + "\u00a77] \u00a7aolarak ayarland\u0131!");
    }
}

