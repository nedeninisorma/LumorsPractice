package me.arzolk.practice.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.gui.KitEditorSelectionGUI;
import org.bukkit.entity.Player;

@CommandAlias(value="kiteditor|kitedit\u00f6r|kitd\u00fczenle")
public class KitEditorCommand
extends BaseCommand {
    private final PracticePlugin plugin;

    public KitEditorCommand(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    @Default
    public void onDefault(Player player) {
        new KitEditorSelectionGUI(this.plugin).open(player);
    }
}

