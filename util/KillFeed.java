package me.arzolk.practice.util;

import java.util.ArrayList;
import java.util.List;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.gui.SettingsGUI;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.entity.Player;

public class KillFeed {
    private final PracticePlugin plugin;
    private final List<KillEntry> recentKills;

    public KillFeed(PracticePlugin plugin) {
        this.plugin = plugin;
        this.recentKills = new ArrayList<KillEntry>();
    }

    public void addKill(Player killer, Player victim, String kitName) {
        KillEntry entry = new KillEntry(killer.getName(), victim.getName(), kitName, System.currentTimeMillis());
        this.recentKills.add(entry);
        if (this.recentKills.size() > 10) {
            this.recentKills.remove(0);
        }
        SettingsGUI settingsGUI = SettingsGUI.getInstance();
        for (Player player : this.plugin.getServer().getOnlinePlayers()) {
            SettingsGUI.PlayerSettings settings;
            if (settingsGUI != null && !(settings = settingsGUI.getSettings(player)).isKillFeedEnabled()) continue;
            TextComponent line1 = new TextComponent("\u00a7e\u00a7lMatch Results \u00a77(\u00a7aT\u0131kla g\u00f6rmek i\u00e7in\u00a77)\n");
            TextComponent line2 = new TextComponent("\u00a7aWinner: \u00a7f" + killer.getName() + " \u00a78| \u00a7cLoser: \u00a7f" + victim.getName());
            line1.addExtra((BaseComponent)line2);
            line1.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/stats " + killer.getName()));
            line1.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("\u00a7aKazanan: \u00a7f" + killer.getName() + "\n\u00a7cKaybeden: \u00a7f" + victim.getName()).create()));
            player.spigot().sendMessage((BaseComponent)line1);
        }
    }

    public List<KillEntry> getRecentKills() {
        return new ArrayList<KillEntry>(this.recentKills);
    }

    public static class KillEntry {
        private final String killer;
        private final String victim;
        private final String kit;
        private final long timestamp;

        public KillEntry(String killer, String victim, String kit, long timestamp) {
            this.killer = killer;
            this.victim = victim;
            this.kit = kit;
            this.timestamp = timestamp;
        }

        public String getKiller() {
            return this.killer;
        }

        public String getVictim() {
            return this.victim;
        }

        public String getKit() {
            return this.kit;
        }

        public long getTimestamp() {
            return this.timestamp;
        }
    }
}

