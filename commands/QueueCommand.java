package me.arzolk.practice.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Optional;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.gui.KitSelectionGUI;
import me.arzolk.practice.kit.Kit;
import me.arzolk.practice.util.SoundUtil;
import org.bukkit.entity.Player;

@CommandAlias(value="queue|q")
public class QueueCommand
extends BaseCommand {
    private final PracticePlugin plugin;

    public QueueCommand(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    @Default
    public void onDefault(Player player, @Optional String kitName) {
        if (kitName == null || kitName.isEmpty()) {
            new KitSelectionGUI(this.plugin).open(player);
            SoundUtil.playFenceGateOpen(player);
            return;
        }
        if (this.plugin.getQueueManager().isInQueue(player)) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cZaten bir kuyruktas\u0131n\u0131z!");
            return;
        }
        Kit kit = this.plugin.getKitManager().getKit(kitName);
        if (kit == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cKit bulunamad\u0131: \u00a7e" + kitName);
            return;
        }
        this.plugin.getQueueManager().addToQueue(player, kit, false);
        SoundUtil.playDoorOpen(player);
    }
}

