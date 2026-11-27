package me.arzolk.practice.gui;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.gui.KillEffectsGUI;
import me.arzolk.practice.util.SoundUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class SettingsGUI {
    private final PracticePlugin plugin;
    private static final String GUI_TITLE = "\u00a78\u00a7l\u00bb \u00a76\u00a7lAyarlar";
    private final Map<UUID, PlayerSettings> playerSettings;
    private static SettingsGUI instance;

    public SettingsGUI(PracticePlugin plugin) {
        this.plugin = plugin;
        this.playerSettings = new HashMap<UUID, PlayerSettings>();
        instance = this;
    }

    public static SettingsGUI getInstance() {
        return instance;
    }

    public void open(Player player) {
        int i;
        Inventory gui = Bukkit.createInventory(null, (int)54, (String)GUI_TITLE);
        ItemStack border = this.createItem(Material.GRAY_STAINED_GLASS_PANE, " ", null);
        for (i = 0; i < 9; ++i) {
            gui.setItem(i, border);
            gui.setItem(i + 45, border);
        }
        for (i = 0; i < 54; i += 9) {
            gui.setItem(i, border);
            gui.setItem(i + 8, border);
        }
        
        PlayerSettings settings = this.getSettings(player);
        
        String chatVisText = settings.getChatVisibility() == ChatVisibility.GLOBAL ? "\u00a7aGlobal" : (settings.getChatVisibility() == ChatVisibility.MATCH ? "\u00a7eMa\u00e7" : "\u00a7cKapal\u0131");
        ItemStack chatVisibility = this.createItem(Material.BOOK, "\u00a7b\u00a7lSohbet G\u00f6r\u00fcn\u00fcrl\u00fc\u011f\u00fc: " + chatVisText, Arrays.asList("\u00a77Mevcut: " + chatVisText, "", "\u00a7eT\u0131kla ve de\u011fi\u015ftir!"));
        gui.setItem(10, chatVisibility);
        
        ItemStack privateMessages = this.createItem(settings.isPrivateMessages() ? Material.PAPER : Material.BARRIER, settings.isPrivateMessages() ? "\u00a7a\u00a7l\u00d6zel Mesajlar: A\u00e7\u0131k" : "\u00a7c\u00a7l\u00d6zel Mesajlar: Kapal\u0131", Arrays.asList("\u00a77Mevcut: " + (settings.isPrivateMessages() ? "\u00a7aA\u00e7\u0131k" : "\u00a7cKapal\u0131"), "", "\u00a7eT\u0131kla ve de\u011fi\u015ftir!"));
        gui.setItem(13, privateMessages);
        
        ItemStack messageSounds = this.createItem(settings.isMessageSounds() ? Material.NOTE_BLOCK : Material.BARRIER, settings.isMessageSounds() ? "\u00a7a\u00a7lMesaj Sesleri: A\u00e7\u0131k" : "\u00a7c\u00a7lMesaj Sesleri: Kapal\u0131", Arrays.asList("\u00a77Mevcut: " + (settings.isMessageSounds() ? "\u00a7aA\u00e7\u0131k" : "\u00a7cKapal\u0131"), "", "\u00a7eT\u0131kla ve de\u011fi\u015ftir!"));
        gui.setItem(16, messageSounds);

        String partyInvText = settings.getPartyInvites() == PartyInvites.YES ? "\u00a7aEvet" : (settings.getPartyInvites() == PartyInvites.FRIENDS_ONLY ? "\u00a7eSadece Arkada\u015flar" : "\u00a7cHay\u0131r");
        ItemStack partyInvites = this.createItem(Material.PLAYER_HEAD, "\u00a7d\u00a7lParti Davetleri: " + partyInvText, Arrays.asList("\u00a77Mevcut: " + partyInvText, "", "\u00a7eT\u0131kla ve de\u011fi\u015ftir!"));
        gui.setItem(19, partyInvites);

        ItemStack sidebarVisibility = this.createItem(settings.isSidebarVisibility() ? Material.PAINTING : Material.BARRIER, settings.isSidebarVisibility() ? "\u00a7a\u00a7lYan Panel G\u00f6r\u00fcn\u00fcrl\u00fc\u011f\u00fc: A\u00e7\u0131k" : "\u00a7c\u00a7lYan Panel G\u00f6r\u00fcn\u00fcrl\u00fc\u011f\u00fc: Kapal\u0131", Arrays.asList("\u00a77Mevcut: " + (settings.isSidebarVisibility() ? "\u00a7aA\u00e7\u0131k" : "\u00a7cKapal\u0131"), "", "\u00a7eT\u0131kla ve de\u011fi\u015ftir!"));
        gui.setItem(22, sidebarVisibility);

        ItemStack killEffects = this.createItem(Material.TOTEM_OF_UNDYING, "\u00a7a\u00a7l\u00d6ld\u00fcrme Efektleri", Arrays.asList("\u00a77Se\u00e7ili: " + settings.getKillEffect().getDisplayName(), "", "\u00a7eT\u0131kla ve se\u00e7!"));
        gui.setItem(31, killEffects);
        
        ItemStack duelSettings = this.createItem(Material.DIAMOND_SWORD, "\u00a76\u00a7lD\u00fcello Ayarlar\u0131", Arrays.asList("\u00a77D\u00fcello ayarlar\u0131n\u0131 d\u00fczenle", "", "\u00a7eT\u0131kla ve d\u00fczenle!"));
        gui.setItem(40, duelSettings);

        ItemStack closeButton = this.createItem(Material.BARRIER, "\u00a7c\u00a7lKapat", Arrays.asList("\u00a77Men\u00fcy\u00fc kapatmak i\u00e7in t\u0131kla"));
        gui.setItem(49, closeButton);
        
        player.openInventory(gui);
    }

    public void handleClick(Player player, int slot, org.bukkit.event.inventory.ClickType click, ItemStack item, org.bukkit.event.inventory.InventoryClickEvent event) {
        if (item == null || item.getType() == Material.GRAY_STAINED_GLASS_PANE) return;
        
        PlayerSettings settings = this.getSettings(player);
        boolean changed = true;

        switch (slot) {
            case 10: {
                ChatVisibility next = ChatVisibility.values()[(settings.chatVisibility.ordinal() + 1) % ChatVisibility.values().length];
                settings.setChatVisibility(next);
                break;
            }
            case 13: settings.setPrivateMessages(!settings.isPrivateMessages()); break;
            case 16: settings.setMessageSounds(!settings.isMessageSounds()); break;
            case 19: {
                PartyInvites next = PartyInvites.values()[(settings.partyInvites.ordinal() + 1) % PartyInvites.values().length];
                settings.setPartyInvites(next);
                break;
            }
            case 22: settings.setSidebarVisibility(!settings.isSidebarVisibility()); break;
            case 31: {
                new KillEffectsGUI(this.plugin).open(player);
                return;
            }
            case 40: {
                new DuelSettingsGUI(this.plugin).open(player);
                return;
            }
            case 49: player.closeInventory(); return;
            default: changed = false; break;
        }

        if (changed) {
            SoundUtil.playClick(player);
            open(player);
        }
    }

    public PlayerSettings getSettings(Player player) {
        return this.playerSettings.computeIfAbsent(player.getUniqueId(), k -> new PlayerSettings());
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

    public static class PlayerSettings {
        private boolean soundsEnabled = true;
        private boolean autoRematch = false;
        private boolean matchRequestsEnabled = true;
        private boolean nametagHealthEnabled = true;
        private boolean scoreboardEnabled = true;
        private boolean killFeedEnabled = true;
        private boolean comboDisplayEnabled = true;
        private KillEffect killEffect = KillEffect.NONE;
        private ChatVisibility chatVisibility = ChatVisibility.GLOBAL;
        private boolean privateMessages = true;
        private boolean messageSounds = true;
        private boolean profanityFilter = true;
        private PartyInvites partyInvites = PartyInvites.YES;
        private boolean sidebarVisibility = true;
        private PingRange pingRange = PingRange.UNRESTRICTED;
        private CameraFlick cameraFlick = CameraFlick.YES;
        private boolean pearlMomentum = true;
        private WorldTime worldTime = WorldTime.DAY;
        private boolean deathEffects = true;
        private boolean pingRangeEnabled = true;
        private DuelAllowance allowDuels = DuelAllowance.YES;
        private DuelAllowance allowSpectators = DuelAllowance.YES;
        private boolean duelSounds = true;
        private boolean duelFiltering = false;

        public boolean isSoundsEnabled() { return soundsEnabled; }
        public void setSoundsEnabled(boolean soundsEnabled) { this.soundsEnabled = soundsEnabled; }
        public boolean isAutoRematch() { return autoRematch; }
        public void setAutoRematch(boolean autoRematch) { this.autoRematch = autoRematch; }
        public boolean isMatchRequestsEnabled() { return matchRequestsEnabled; }
        public void setMatchRequestsEnabled(boolean matchRequestsEnabled) { this.matchRequestsEnabled = matchRequestsEnabled; }
        public boolean isNametagHealthEnabled() { return nametagHealthEnabled; }
        public void setNametagHealthEnabled(boolean nametagHealthEnabled) { this.nametagHealthEnabled = nametagHealthEnabled; }
        public boolean isScoreboardEnabled() { return scoreboardEnabled; }
        public void setScoreboardEnabled(boolean scoreboardEnabled) { this.scoreboardEnabled = scoreboardEnabled; }
        public boolean isKillFeedEnabled() { return killFeedEnabled; }
        public void setKillFeedEnabled(boolean killFeedEnabled) { this.killFeedEnabled = killFeedEnabled; }
        public boolean isComboDisplayEnabled() { return comboDisplayEnabled; }
        public void setComboDisplayEnabled(boolean comboDisplayEnabled) { this.comboDisplayEnabled = comboDisplayEnabled; }
        public KillEffect getKillEffect() { return killEffect; }
        public void setKillEffect(KillEffect killEffect) { this.killEffect = killEffect; }
        public ChatVisibility getChatVisibility() { return chatVisibility; }
        public void setChatVisibility(ChatVisibility chatVisibility) { this.chatVisibility = chatVisibility; }
        public boolean isPrivateMessages() { return privateMessages; }
        public void setPrivateMessages(boolean privateMessages) { this.privateMessages = privateMessages; }
        public boolean isMessageSounds() { return messageSounds; }
        public void setMessageSounds(boolean messageSounds) { this.messageSounds = messageSounds; }
        public boolean isProfanityFilter() { return profanityFilter; }
        public void setProfanityFilter(boolean profanityFilter) { this.profanityFilter = profanityFilter; }
        public PartyInvites getPartyInvites() { return partyInvites; }
        public void setPartyInvites(PartyInvites partyInvites) { this.partyInvites = partyInvites; }
        public boolean isSidebarVisibility() { return sidebarVisibility; }
        public void setSidebarVisibility(boolean sidebarVisibility) { this.sidebarVisibility = sidebarVisibility; }
        public PingRange getPingRange() { return pingRange; }
        public void setPingRange(PingRange pingRange) { this.pingRange = pingRange; }
        public CameraFlick getCameraFlick() { return cameraFlick; }
        public void setCameraFlick(CameraFlick cameraFlick) { this.cameraFlick = cameraFlick; }
        public boolean isPearlMomentum() { return pearlMomentum; }
        public void setPearlMomentum(boolean pearlMomentum) { this.pearlMomentum = pearlMomentum; }
        public WorldTime getWorldTime() { return worldTime; }
        public void setWorldTime(WorldTime worldTime) { this.worldTime = worldTime; }
        public boolean isDeathEffects() { return deathEffects; }
        public void setDeathEffects(boolean deathEffects) { this.deathEffects = deathEffects; }
        public boolean isPingRangeEnabled() { return pingRangeEnabled; }
        public void setPingRangeEnabled(boolean pingRangeEnabled) { this.pingRangeEnabled = pingRangeEnabled; }

        public DuelAllowance getAllowDuels() { return allowDuels; }
        public void setAllowDuels(DuelAllowance allowDuels) { this.allowDuels = allowDuels; }
        public DuelAllowance getAllowSpectators() { return allowSpectators; }
        public void setAllowSpectators(DuelAllowance allowSpectators) { this.allowSpectators = allowSpectators; }
        public boolean isDuelSounds() { return duelSounds; }
        public void setDuelSounds(boolean duelSounds) { this.duelSounds = duelSounds; }
        public boolean isDuelFiltering() { return duelFiltering; }
        public void setDuelFiltering(boolean duelFiltering) { this.duelFiltering = duelFiltering; }
    }

    public enum ChatVisibility { GLOBAL, MATCH, OFF }
    public enum PartyInvites { YES, FRIENDS_ONLY, NO }
    public enum PingRange { UNRESTRICTED, MS300, MS200, MS150, MS100, MS50 }
    public enum CameraFlick { YES, PROJECTILE_ONLY, NO }
    public enum WorldTime { DAY, SUNSET, NIGHT }
    public enum DuelAllowance {
        YES, FRIENDS_ONLY, NO
    }
    public enum KillEffect {
        NONE("§7Yok"),
        LIGHTNING("§bYıldırım"),
        DISCO("§eDisco"),
        NETHERITE("§8Netherite"),
        FIRE("§6Ateş"),
        HEARTS("§dKalpler"),
        SMOKE("§7Duman");

        private final String displayName;
        KillEffect(String displayName) { this.displayName = displayName; }
        public String getDisplayName() { return displayName; }
    }
}
