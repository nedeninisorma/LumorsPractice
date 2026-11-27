package me.arzolk.practice.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Description;
import me.arzolk.practice.PracticePlugin;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

@CommandAlias(value="yukar\u0131")
public class YukariCommand
extends BaseCommand {
    private final PracticePlugin plugin;

    public YukariCommand(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    @Default
    @Description(value="En yak\u0131n y\u00fczeye \u0131\u015f\u0131nlar")
    public void onYukari(final Player player) {
        Location loc = player.getLocation();
        boolean hasRoof = false;
        for (int y = loc.getBlockY() + 1; y < loc.getWorld().getMaxHeight(); ++y) {
            if (loc.getWorld().getBlockAt(loc.getBlockX(), y, loc.getBlockZ()).getType() == Material.AIR) continue;
            hasRoof = true;
            break;
        }
        if (!hasRoof) {
            player.sendMessage("\u00a7c\u00a7lHATA! \u00a7f\u00dcst\u00fcnde seni k\u0131s\u0131tlayan bir yap\u0131 bulunamad\u0131!");
            return;
        }
        player.sendMessage("\u00a7aI\u015f\u0131nlanma ba\u015flat\u0131l\u0131yor...");
        new BukkitRunnable(){
            int countdown = 3;

            public void run() {
                if (!player.isOnline()) {
                    this.cancel();
                    return;
                }
                if (this.countdown > 0) {
                    player.spigot().sendMessage(ChatMessageType.ACTION_BAR, (BaseComponent)new TextComponent("§3Yüzeye Işınlanmaya §b" + this.countdown + " §3Kaldı."));
                    --this.countdown;
                } else {
                    int highestY = player.getWorld().getHighestBlockYAt(player.getLocation());
                    Location target = player.getLocation().clone();
                    target.setY((double)(highestY + 1));
                    player.teleport(target);
                    player.spigot().sendMessage(ChatMessageType.ACTION_BAR, (BaseComponent)new TextComponent("§a§lBAŞARILI! §fYüzeye ışınlandın."));
                    this.cancel();
                }
            }
        }.runTaskTimer((Plugin)this.plugin, 0L, 20L);
    }
}

