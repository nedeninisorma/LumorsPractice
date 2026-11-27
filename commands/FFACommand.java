package me.arzolk.practice.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Description;
import co.aikar.commands.annotation.HelpCommand;
import co.aikar.commands.annotation.Optional;
import co.aikar.commands.annotation.Subcommand;
import java.util.Arrays;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.arena.FFAArena;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.plugin.Plugin;

@CommandAlias(value="ffa")
public class FFACommand
extends BaseCommand {
    private final PracticePlugin plugin;

    public FFACommand(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    @Default
    @HelpCommand
    @Description(value="FFA sistem yard\u0131m men\u00fcs\u00fcn\u00fc g\u00f6sterir")
    public void onHelp(Player player) {
        player.sendMessage(" ");
        player.sendMessage("\u00a7b\u00a7l\u00a7m---\u00a7r \u00a73\u00a7lFFA S\u0130STEM\u0130 YARDIM \u00a7b\u00a7l\u00a7m---");
        player.sendMessage("\u00a78\u00bb \u00a7b/ffa join <kit> \u00a78- \u00a7fFFA arenas\u0131na kat\u0131l\u0131r.");
        player.sendMessage("\u00a78\u00bb \u00a7b/ffa leave \u00a78- \u00a7fFFA arenas\u0131ndan ayr\u0131l\u0131r.");
        player.sendMessage("\u00a78\u00bb \u00a7b/ffa spawnmenu <kit> \u00a78- \u00a7fSpawn men\u00fcs\u00fcn\u00fc a\u00e7ar.");
        player.sendMessage("\u00a78\u00bb \u00a7b/ffa spawn <no> \u00a78- \u00a7fBelirli bir spawn noktas\u0131na \u0131\u015f\u0131nlar.");
        if (player.hasPermission("practice.admin")) {
            player.sendMessage(" ");
            player.sendMessage("\u00a7c\u00a7lADMIN KOMUTLARI:");
            player.sendMessage("\u00a78\u00bb \u00a7c/ffa setup <kit> \u00a78- \u00a7fKurulum moduna girer.");
            player.sendMessage("\u00a78\u00bb \u00a7c/ffa setlobby <kit> \u00a78- \u00a7fLobi noktas\u0131n\u0131 ayarlar.");
            player.sendMessage("\u00a78\u00bb \u00a7c/ffa addspawn <kit> [region] \u00a78- \u00a7fYeni bir spawn ekler.");
            player.sendMessage("\u00a78\u00bb \u00a7c/ffa setloadout <kit> \u00a78- \u00a7fFFA kitini ayarlar.");
            player.sendMessage("\u00a78\u00bb \u00a7c/ffa create region <kit> <isim> \u00a78- \u00a7fB\u00f6lge olu\u015fturur.");
            player.sendMessage("\u00a78\u00bb \u00a7c/ffa setregion <kit> <no> <isim> \u00a78- \u00a7fSpawna b\u00f6lge atar.");
            player.sendMessage("\u00a78\u00bb \u00a7c/ffa setspawnslot <kit> <no> <slot> \u00a78- \u00a7fMen\u00fc slotunu ayarlar.");
            player.sendMessage("\u00a78\u00bb \u00a7c/ffa setspawnname <kit> <no> <isim> \u00a78- \u00a7fMen\u00fc ismini ayarlar.");
            player.sendMessage("\u00a78\u00bb \u00a7c/ffa setspawnlore <kit> <no> <lore> \u00a78- \u00a7fMen\u00fc loresini ayarlar.");
            player.sendMessage("\u00a78\u00bb \u00a7c/ffa listspawns <kit> \u00a78- \u00a7fSpawnlar\u0131 listeler.");
        }
        player.sendMessage("\u00a7b\u00a7l\u00a7m---------------------------");
        player.sendMessage(" ");
    }

    @Subcommand(value="join")
    @CommandCompletion(value="@kits")
    @Description(value="FFA arenas\u0131na kat\u0131l")
    public void onJoin(Player player, String kitName) {
        if (this.plugin.getKitManager().getKit(kitName) == null) {
            player.sendMessage("\u00a7c\u00a7lHATA! \u00a7f" + kitName + " ad\u0131nda bir kit bulunamad\u0131!");
            return;
        }
        if (this.plugin.getFFAManager().getFFAArena(kitName) == null) {
            player.sendMessage("\u00a7c\u00a7lHATA! \u00a7f" + kitName + " i\u00e7in FFA arenas\u0131 hen\u00fcz ayarlanmam\u0131\u015f!");
            return;
        }
        if (this.plugin.getFFAManager().isInFFA(player) || this.plugin.getFFAManager().isInFFALobby(player)) {
            player.sendMessage("\u00a7c\u00a7lHATA! \u00a7fZaten bir FFA arenas\u0131ndas\u0131n!");
            return;
        }
        this.plugin.getFFAManager().join(player, kitName);
        player.sendMessage("\u00a7a\u00a7lBA\u015eARILI! \u00a7f" + kitName + " FFA lobbyine kat\u0131ld\u0131n.");
    }

    @Subcommand(value="leave")
    @Description(value="FFA arenas\u0131ndan ayr\u0131l")
    public void onLeave(Player player) {
        if (!this.plugin.getFFAManager().isInFFA(player) && !this.plugin.getFFAManager().isInFFALobby(player)) {
            player.sendMessage("\u00a7c\u00a7lHATA! \u00a7f\u015eu an bir FFA arenas\u0131nda de\u011filsin!");
            return;
        }
        this.plugin.getFFAManager().leave(player);
        player.sendMessage("\u00a7c\u00a7lAYRILDIN! \u00a7fFFA arenas\u0131ndan ba\u015far\u0131yla ayr\u0131ld\u0131n.");
    }

    @Subcommand(value="spawn")
    @CommandCompletion(value="1|2|3|4|5|North|South|East|West")
    @Description(value="Belirtilen spawn noktas\u0131na veya b\u00f6lgeye \u0131\u015f\u0131nlan")
    public void onSpawn(Player player, String target) {
        if (!this.plugin.getFFAManager().isInFFALobby(player)) {
            player.sendMessage("\u00a7c\u00a7lHATA! \u00a7fBu komutu sadece FFA lobisinde kullanabilirsin!");
            return;
        }
        try {
            int spawnNum = Integer.parseInt(target);
            if (spawnNum < 1 || spawnNum > 24) {
                player.sendMessage("\u00a7c\u00a7lHATA! \u00a7fSpawn numaras\u0131 1 ile 24 aras\u0131nda olmal\u0131d\u0131r!");
                return;
            }
            this.plugin.getFFAManager().spawnPlayer(player, spawnNum - 1);
        } catch (NumberFormatException e) {
            this.plugin.getFFAManager().spawnPlayerInRegion(player, target);
        }
    }

    @Subcommand(value="setup|edit")
    @CommandPermission(value="practice.admin")
    @CommandCompletion(value="@kits")
    @Description(value="Kurulum moduna gir ve ara\u00e7lar\u0131 al")
    public void onSetup(Player player, String kitName) {
        if (this.plugin.getKitManager().getKit(kitName) == null) {
            player.sendMessage("\u00a7c\u00a7lHATA! \u00a7f" + kitName + " ad\u0131nda bir kit bulunamad\u0131!");
            return;
        }
        FFAArena arena = this.plugin.getFFAManager().getFFAArena(kitName);
        if (arena == null) {
            arena = new FFAArena(kitName);
            arena.setCenter(player.getLocation());
            arena.getKits().add(kitName);
            this.plugin.getArenaManager().registerTemplateArena(arena);
            this.plugin.getFFAManager().addFFAArena(kitName, arena);
        }
        player.getInventory().clear();
        player.setGameMode(GameMode.CREATIVE);
        player.getInventory().setItem(0, this.createTool(Material.BLAZE_ROD, "\u00a76\u00a7lB\u00f6lge Belirleyici", "\u00a77Sa\u011f T\u0131k Blok: \u00a7fNokta ekle", "\u00a77Shift+Sa\u011f T\u0131k: \u00a7eB\u00f6lgeyi (K\u0131r\u0131labilir) KAYDET", "\u00a77Sol T\u0131k Blok: \u00a7cSon noktay\u0131 sil"));
        player.getInventory().setItem(1, this.createTool(Material.GOLDEN_HOE, "\u00a7c\u00a7lDeadline Belirleyici", "\u00a77Sol T\u0131k Blok: \u00a7fPos 1 Belirle", "\u00a77Sa\u011f T\u0131k Blok: \u00a7fPos 2 Belirle", "\u00a77Shift+Sa\u011f T\u0131k: \u00a7eB\u00f6lgeyi (Deadline) KAYDET"));
        player.getInventory().setItem(4, this.createTool(Material.NETHER_STAR, "\u00a7b\u00a7lSpawn Noktas\u0131 Ekle", "\u00a77Sa\u011f T\u0131k: \u00a7fBulundu\u011fun yere spawn ekler"));
        player.getInventory().setItem(5, this.createTool(Material.ENDER_EYE, "\u00a7d\u00a7lLobi Ayarla", "\u00a77Sa\u011f T\u0131k: \u00a7fBulundu\u011fun yeri lobi yapar"));
        player.getInventory().setItem(8, this.createTool(Material.MAGMA_CREAM, "\u00a7a\u00a7lKAYDET VE \u00c7IK", "\u00a77Sa\u011f T\u0131k: \u00a7fT\u00fcm ayarlar\u0131 kaydeder ve moddan \u00e7\u0131kar"));
        player.setMetadata("ffa_setup_mode", (MetadataValue)new FixedMetadataValue((Plugin)this.plugin, (Object)true));
        player.setMetadata("ffa_setup_kit", (MetadataValue)new FixedMetadataValue((Plugin)this.plugin, (Object)kitName));
        player.sendMessage("\u00a73\u00a7lSETUP MODU (" + kitName + "): \u00a7fB\u00f6lge belirleme ara\u00e7lar\u0131 verildi.");
    }

    @Subcommand(value="create region")
    @CommandPermission(value="practice.admin")
    @CommandCompletion(value="@kits")
    @Description(value="Yeni bir FFA b\u00f6lgesi olu\u015ftur")
    public void onCreateRegion(Player player, String kitName, String name) {
        FFAArena arena = this.plugin.getFFAManager().getFFAArena(kitName);
        if (arena == null) {
            player.sendMessage("\u00a7c\u00a7lHATA! \u00a7f" + kitName + " i\u00e7in arena bulunamad\u0131.");
            return;
        }
        if (arena.addRegion(name)) {
            this.plugin.getArenaManager().saveTemplateArenas();
            player.sendMessage("\u00a7a\u00a7lBA\u015eARILI! \u00a7f'" + name + "' b\u00f6lgesi olu\u015fturuldu (" + kitName + ").");
        } else {
            player.sendMessage("\u00a7c\u00a7lHATA! \u00a7fB\u00f6lge olu\u015fturulamad\u0131.");
        }
    }

    @Subcommand(value="setregion")
    @CommandPermission(value="practice.admin")
    @CommandCompletion(value="@kits")
    @Description(value="Belirtilen spawn noktas\u0131na b\u00f6lge ata")
    public void onSetRegion(Player player, String kitName, int spawnNo, String regionName) {
        FFAArena arena = this.plugin.getFFAManager().getFFAArena(kitName);
        if (arena == null) {
            player.sendMessage("\u00a7c\u00a7lHATA! \u00a7f" + kitName + " i\u00e7in arena bulunamad\u0131.");
            return;
        }
        if (!arena.getRegions().contains(regionName)) {
            player.sendMessage("\u00a7c\u00a7lHATA! \u00a7fB\u00f6lge bulunamad\u0131.");
            return;
        }
        if (spawnNo < 1 || spawnNo > arena.getSpawns().size()) {
            player.sendMessage("\u00a7c\u00a7lHATA! \u00a7fGe\u00e7ersiz spawn numaras\u0131.");
            return;
        }
        arena.setSpawn(spawnNo - 1, arena.getSpawn(spawnNo - 1), regionName);
        this.plugin.getArenaManager().saveTemplateArenas();
        player.sendMessage("\u00a7a\u00a7lBA\u015eARILI! \u00a7fSpawn #" + spawnNo + " art\u0131k '" + regionName + "' b\u00f6lgesinde.");
    }

    @Subcommand(value="listspawns")
    @CommandPermission(value="practice.admin")
    @CommandCompletion(value="@kits")
    @Description(value="FFA spawn noktalar\u0131n\u0131 listele")
    public void onListSpawns(Player player, String kitName) {
        FFAArena arena = this.plugin.getFFAManager().getFFAArena(kitName);
        if (arena == null) {
            player.sendMessage("\u00a7c\u00a7lHATA! \u00a7f" + kitName + " i\u00e7in arena bulunamad\u0131.");
            return;
        }
        player.sendMessage(" ");
        player.sendMessage("\u00a7b\u00a7l\u00a7m---\u00a7r \u00a73\u00a7lFFA SPAWNLARI (" + kitName + ") \u00a7b\u00a7l\u00a7m---");
        for (int i = 0; i < arena.getSpawns().size(); ++i) {
            if (arena.getSpawn(i) == null) continue;
            String region = arena.getSpawnRegion(i);
            String info = "\u00a77#" + (i + 1) + (String)(region != null ? " \u00a73(" + region + ")" : " \u00a78(B\u00f6lgesiz)");
            TextComponent tc = new TextComponent(info + " ");
            TextComponent link = new TextComponent("\u00a7a[I\u015f\u0131nlan]");
            link.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/ffa spawn " + (i + 1)));
            player.spigot().sendMessage((BaseComponent)tc);
        }
        player.sendMessage("\u00a7b\u00a7l\u00a7m---------------------------");
    }

    private ItemStack createTool(Material mat, String name, String ... loreLines) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        meta.setLore(Arrays.asList(loreLines));
        item.setItemMeta(meta);
        return item;
    }

    @Subcommand(value="addspawn")
    @CommandPermission(value="practice.admin")
    @CommandCompletion(value="@kits")
    @Description(value="Bulundu\u011fun yere spawn ekle")
    public void onAddSpawn(Player player, String kitName, @Optional String region) {
        FFAArena arena = this.plugin.getFFAManager().getFFAArena(kitName);
        if (arena == null) {
            player.sendMessage("\u00a7c\u00a7lHATA! \u00a7f" + kitName + " i\u00e7in arena bulunamad\u0131.");
            return;
        }
        arena.addSpawn(player.getLocation(), region);
        this.plugin.getArenaManager().saveTemplateArenas();
        player.sendMessage("\u00a7a\u00a7lBA\u015eARILI! \u00a7fSpawn nokt\u0131s\u0131 eklendi (" + kitName + ").");
    }

    @Subcommand(value="setlobby")
    @CommandPermission(value="practice.admin")
    @CommandCompletion(value="@kits")
    @Description(value="FFA lobi noktas\u0131n\u0131 ayarla")
    public void onSetLobby(Player player, String kitName) {
        FFAArena arena = this.plugin.getFFAManager().getFFAArena(kitName);
        if (arena == null) {
            player.sendMessage("\u00a7c\u00a7lHATA! \u00a7f" + kitName + " i\u00e7in arena bulunamad\u0131.");
            return;
        }
        arena.setLobbyLocation(player.getLocation());
        this.plugin.getArenaManager().saveTemplateArenas();
        player.sendMessage("\u00a7a\u00a7lBA\u015eARILI! \u00a7fFFA lobi noktas\u0131 ayarland\u0131 (" + kitName + ").");
    }

    @Subcommand(value="setloadout")
    @CommandPermission(value="practice.admin")
    @CommandCompletion(value="@kits")
    @Description(value="Envanterindeki e\u015fyalar\u0131 FFA kiti yapar")
    public void onSetLoadout(Player player, String kitName) {
        FFAArena arena = this.plugin.getFFAManager().getFFAArena(kitName);
        if (arena == null) {
            player.sendMessage("\u00a7c\u00a7lHATA! \u00a7f" + kitName + " i\u00e7in arena bulunamad\u0131.");
            return;
        }
        arena.setLoadout(player.getInventory().getContents(), player.getInventory().getArmorContents(), player.getInventory().getItemInOffHand());
        this.plugin.getArenaManager().saveTemplateArenas();
        player.sendMessage("\u00a7a\u00a7lBA\u015eARILI! \u00a7fFFA loadoutu g\u00fcncellendi (" + kitName + ").");
    }
    @Subcommand(value="spawnmenu")
    @CommandCompletion(value="@kits")
    @Description(value="FFA spawn men\u00fcs\u00fcn\u00fc a\u00e7")
    public void onSpawnMenu(Player player, String kitName) {
        FFAArena arena = this.plugin.getFFAManager().getFFAArena(kitName);
        if (arena == null) {
            player.sendMessage("\u00a7c\u00a7lHATA! \u00a7f" + kitName + " i\u00e7in arena bulunamad\u0131.");
            return;
        }
        new me.arzolk.practice.gui.FFASpawnMenuGUI(this.plugin, arena).open(player);
    }

    @Subcommand(value="setspawnslot")
    @CommandPermission(value="practice.admin")
    @CommandCompletion(value="@kits")
    @Description(value="Spawn i\u00e7in men\u00fc slotunu ayarla")
    public void onSetSpawnSlot(Player player, String kitName, int spawnNo, int slot) {
        FFAArena arena = this.plugin.getFFAManager().getFFAArena(kitName);
        if (arena == null) {
            player.sendMessage("\u00a7c\u00a7lHATA! \u00a7f" + kitName + " i\u00e7in arena bulunamad\u0131.");
            return;
        }
        if (spawnNo < 1 || spawnNo > arena.getSpawns().size()) {
            player.sendMessage("\u00a7c\u00a7lHATA! \u00a7fGe\u00e7ersiz spawn numaras\u0131.");
            return;
        }
        FFAArena.SpawnConfig config = arena.getSpawnConfig(spawnNo - 1);
        if (config == null) {
            config = new FFAArena.SpawnConfig(slot, "&aSpawn #" + spawnNo, new java.util.ArrayList<>());
            arena.setSpawnConfig(spawnNo - 1, config);
        } else {
            config.setSlot(slot);
        }
        this.plugin.getArenaManager().saveTemplateArenas();
        player.sendMessage("\u00a7a\u00a7lBA\u015eARILI! \u00a7fSpawn #" + spawnNo + " slotu " + slot + " olarak ayarland\u0131.");
    }

    @Subcommand(value="setspawnname")
    @CommandPermission(value="practice.admin")
    @CommandCompletion(value="@kits")
    @Description(value="Spawn i\u00e7in men\u00fc ismini ayarla")
    public void onSetSpawnName(Player player, String kitName, int spawnNo, String name) {
        FFAArena arena = this.plugin.getFFAManager().getFFAArena(kitName);
        if (arena == null) {
            player.sendMessage("\u00a7c\u00a7lHATA! \u00a7f" + kitName + " i\u00e7in arena bulunamad\u0131.");
            return;
        }
        if (spawnNo < 1 || spawnNo > arena.getSpawns().size()) {
            player.sendMessage("\u00a7c\u00a7lHATA! \u00a7fGe\u00e7ersiz spawn numaras\u0131.");
            return;
        }
        FFAArena.SpawnConfig config = arena.getSpawnConfig(spawnNo - 1);
        if (config == null) {
            config = new FFAArena.SpawnConfig(10 + (spawnNo - 1), name, new java.util.ArrayList<>());
            arena.setSpawnConfig(spawnNo - 1, config);
        } else {
            config.setName(name);
        }
        this.plugin.getArenaManager().saveTemplateArenas();
        player.sendMessage("\u00a7a\u00a7lBA\u015eARILI! \u00a7fSpawn #" + spawnNo + " ismi '" + name + "' olarak ayarland\u0131.");
    }

    @Subcommand(value="setspawnlore")
    @CommandPermission(value="practice.admin")
    @CommandCompletion(value="@kits")
    @Description(value="Spawn i\u00e7in men\u00fc loresini ayarla")
    public void onSetSpawnLore(Player player, String kitName, int spawnNo, String lore) {
        FFAArena arena = this.plugin.getFFAManager().getFFAArena(kitName);
        if (arena == null) {
            player.sendMessage("\u00a7c\u00a7lHATA! \u00a7f" + kitName + " i\u00e7in arena bulunamad\u0131.");
            return;
        }
        if (spawnNo < 1 || spawnNo > arena.getSpawns().size()) {
            player.sendMessage("\u00a7c\u00a7lHATA! \u00a7fGe\u00e7ersiz spawn numaras\u0131.");
            return;
        }
        java.util.List<String> loreList = Arrays.asList(lore.split("\\|"));
        FFAArena.SpawnConfig config = arena.getSpawnConfig(spawnNo - 1);
        if (config == null) {
            config = new FFAArena.SpawnConfig(10 + (spawnNo - 1), "&aSpawn #" + spawnNo, loreList);
            arena.setSpawnConfig(spawnNo - 1, config);
        } else {
            config.setLore(loreList);
        }
        this.plugin.getArenaManager().saveTemplateArenas();
        player.sendMessage("\u00a7a\u00a7lBA\u015eARILI! \u00a7fSpawn #" + spawnNo + " loresi ayarland\u0131.");
    }
}

