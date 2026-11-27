package me.arzolk.practice.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.gui.SettingsGUI;
import org.bukkit.entity.Player;

@CommandAlias(value="settings|ayarlar")
public class SettingsCommand
extends BaseCommand {
    private final PracticePlugin plugin;

    public SettingsCommand(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    @Default
    public void onDefault(Player player) {
        new SettingsGUI(this.plugin).open(player);
    }
}

