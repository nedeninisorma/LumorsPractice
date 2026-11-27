package me.arzolk.practice.commands;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import me.arzolk.practice.PracticePlugin;
import me.arzolk.practice.kit.Kit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

public class AutoPotionCommand
implements CommandExecutor,
TabCompleter {
    private final PracticePlugin plugin;
    private final Map<String, AutoPotionConfig> kitConfigs;
    private final Map<String, AutoPotionConfig> arenaConfigs;

    public AutoPotionCommand(PracticePlugin plugin) {
        this.plugin = plugin;
        this.kitConfigs = new HashMap<String, AutoPotionConfig>();
        this.arenaConfigs = new HashMap<String, AutoPotionConfig>();
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String subCommand;
        if (!(sender instanceof Player)) {
            sender.sendMessage("\u00a7cThis command can only be used by players!");
            return true;
        }
        Player player = (Player)sender;
        if (!player.hasPermission("practice.admin")) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cYou don't have permission!");
            return true;
        }
        if (args.length == 0) {
            this.sendHelp(player);
            return true;
        }
        switch (subCommand = args[0].toLowerCase()) {
            case "set": {
                this.handleSet(player, args);
                break;
            }
            case "remove": {
                this.handleRemove(player, args);
                break;
            }
            case "list": {
                this.handleList(player);
                break;
            }
            case "info": {
                this.handleInfo(player, args);
                break;
            }
            default: {
                this.sendHelp(player);
            }
        }
        return true;
    }

    private void sendHelp(Player player) {
        player.sendMessage("\u00a78\u00a7m----------\u00a7r \u00a76Auto Potion Commands \u00a78\u00a7m----------");
        player.sendMessage("\u00a7e/autopotion set <kit> <potion> <delay> \u00a77- Set auto potion for kit");
        player.sendMessage("\u00a7e/autopotion remove <kit> \u00a77- Remove auto potion for kit");
        player.sendMessage("\u00a7e/autopotion list \u00a77- List all auto potions");
        player.sendMessage("\u00a7e/autopotion info <kit> \u00a77- Show auto potion info for kit");
        player.sendMessage("");
        player.sendMessage("\u00a77Potion types: speed, strength, regen, fire_resistance");
        player.sendMessage("\u00a77Delay: Time in ticks (20 ticks = 1 second)");
    }

    private void handleSet(Player player, String[] args) {
        int delay;
        if (args.length < 4) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cUsage: /autopotion set <kit> <potion> <delay>");
            return;
        }
        String kitName = args[1];
        String potionType = args[2].toLowerCase();
        try {
            delay = Integer.parseInt(args[3]);
        } catch (NumberFormatException e) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cInvalid delay value!");
            return;
        }
        Kit kit = this.plugin.getKitManager().getKit(kitName);
        if (kit == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cKit not found!");
            return;
        }
        PotionEffectType effectType = this.getPotionEffectType(potionType);
        if (effectType == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cInvalid potion type!");
            player.sendMessage("\u00a77Valid types: speed, strength, regen, fire_resistance");
            return;
        }
        int duration = this.getDefaultPotionDuration(effectType, 1);
        AutoPotionConfig config = new AutoPotionConfig(effectType, delay, 1, duration);
        this.kitConfigs.put(kitName, config);
        player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aAuto potion set for kit \u00a7e" + kitName + "\u00a7a!");
        player.sendMessage("\u00a77Potion: \u00a7e" + potionType + " \u00a77Delay: \u00a7e" + delay + " ticks");
    }

    private void handleRemove(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cUsage: /autopotion remove <kit>");
            return;
        }
        String kitName = args[1];
        if (this.kitConfigs.remove(kitName) != null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7aAuto potion removed for kit \u00a7e" + kitName + "\u00a7a!");
        } else {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cNo auto potion configured for kit \u00a7e" + kitName + "\u00a7c!");
        }
    }

    private void handleList(Player player) {
        if (this.kitConfigs.isEmpty()) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cNo auto potions configured!");
            return;
        }
        player.sendMessage("\u00a78\u00a7m----------\u00a7r \u00a76Auto Potions \u00a78\u00a7m----------");
        for (Map.Entry<String, AutoPotionConfig> entry : this.kitConfigs.entrySet()) {
            AutoPotionConfig config = entry.getValue();
            player.sendMessage("\u00a7e" + entry.getKey() + " \u00a77- " + config.getEffectType().getName() + " \u00a77(Delay: " + config.getDelay() + " ticks)");
        }
    }

    private void handleInfo(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cUsage: /autopotion info <kit>");
            return;
        }
        String kitName = args[1];
        AutoPotionConfig config = this.kitConfigs.get(kitName);
        if (config == null) {
            player.sendMessage(this.plugin.getPracticeConfig().getPrefix() + "\u00a7cNo auto potion configured for kit \u00a7e" + kitName + "\u00a7c!");
            return;
        }
        player.sendMessage("\u00a78\u00a7m----------\u00a7r \u00a76Auto Potion Info \u00a78\u00a7m----------");
        player.sendMessage("\u00a7eKit: \u00a77" + kitName);
        player.sendMessage("\u00a7ePotion: \u00a77" + config.getEffectType().getName());
        player.sendMessage("\u00a7eDelay: \u00a77" + config.getDelay() + " ticks \u00a78(\u00a77" + (double)config.getDelay() / 20.0 + " seconds\u00a78)");
    }

    private PotionEffectType getPotionEffectType(String name) {
        switch (name.toLowerCase()) {
            case "speed": {
                return PotionEffectType.SPEED;
            }
            case "strength": {
                return PotionEffectType.STRENGTH;
            }
            case "regen": 
            case "regeneration": {
                return PotionEffectType.REGENERATION;
            }
            case "fire_resistance": 
            case "fireresistance": {
                return PotionEffectType.FIRE_RESISTANCE;
            }
        }
        return null;
    }

    private int getDefaultPotionDuration(PotionEffectType effectType, int level) {
        switch (effectType.getName().toLowerCase()) {
            case "speed": 
            case "strength": 
            case "regeneration": 
            case "fire_resistance": {
                return level == 1 ? 9600 : 1800;
            }
        }
        return 9600;
    }

    public void applyAutoPotion(Player player, String kitName) {
        AutoPotionConfig config = this.kitConfigs.get(kitName);
        if (config == null) {
            return;
        }
        this.plugin.getServer().getScheduler().runTaskLater((Plugin)this.plugin, () -> {
            if (player.isOnline() && player.isValid()) {
                Location loc = player.getLocation().add(0.0, 1.5, 0.0);
                ItemStack potion = new ItemStack(Material.SPLASH_POTION);
                PotionMeta meta = (PotionMeta)potion.getItemMeta();
                if (meta != null) {
                    int amplifier = config.getLevel() - 1;
                    meta.addCustomEffect(new PotionEffect(config.getEffectType(), config.getDuration(), amplifier), true);
                    potion.setItemMeta((ItemMeta)meta);
                }
                ThrownPotion thrownPotion = (ThrownPotion)loc.getWorld().spawn(loc, ThrownPotion.class);
                thrownPotion.setItem(potion);
                Vector velocity = player.getLocation().getDirection().multiply(0.3).setY(0.2);
                thrownPotion.setVelocity(velocity);
            }
        }, 0L);
    }

    public void setArenaPotion(String arenaName, PotionEffectType effectType, int level, int duration) {
        AutoPotionConfig config = new AutoPotionConfig(effectType, 0, level, duration);
        this.arenaConfigs.put(arenaName.toLowerCase(), config);
    }

    public void applyArenaPotion(Player player, String arenaName) {
        AutoPotionConfig config = this.arenaConfigs.get(arenaName.toLowerCase());
        if (config == null) {
            return;
        }
        this.plugin.getServer().getScheduler().runTaskLater((Plugin)this.plugin, () -> {
            if (player.isOnline() && player.isValid()) {
                Location loc = player.getLocation().add(0.0, 1.5, 0.0);
                ItemStack potion = new ItemStack(Material.SPLASH_POTION);
                PotionMeta meta = (PotionMeta)potion.getItemMeta();
                if (meta != null) {
                    int amplifier = config.getLevel() - 1;
                    meta.addCustomEffect(new PotionEffect(config.getEffectType(), config.getDuration(), amplifier), true);
                    potion.setItemMeta((ItemMeta)meta);
                }
                ThrownPotion thrownPotion = (ThrownPotion)loc.getWorld().spawn(loc, ThrownPotion.class);
                thrownPotion.setItem(potion);
                thrownPotion.setVelocity(new Vector(0.0, 0.2, 0.0));
            }
        }, 0L);
    }

    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!(sender instanceof Player)) {
            return new ArrayList<String>();
        }
        if (args.length == 1) {
            return Arrays.asList("set", "remove", "list", "info").stream().filter(cmd -> cmd.toLowerCase().startsWith(args[0].toLowerCase())).collect(Collectors.toList());
        }
        if (args.length == 2 && (args[0].equalsIgnoreCase("set") || args[0].equalsIgnoreCase("remove") || args[0].equalsIgnoreCase("info"))) {
            return this.plugin.getKitManager().getKits().stream().map(kit -> kit.getName()).filter(name -> name.toLowerCase().startsWith(args[1].toLowerCase())).collect(Collectors.toList());
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("set")) {
            return Arrays.asList("speed", "strength", "regen", "fire_resistance").stream().filter(type -> type.toLowerCase().startsWith(args[2].toLowerCase())).collect(Collectors.toList());
        }
        if (args.length == 4 && args[0].equalsIgnoreCase("set")) {
            return Arrays.asList("20", "40", "60");
        }
        return new ArrayList<String>();
    }

    public static class AutoPotionConfig {
        private final PotionEffectType effectType;
        private final int delay;
        private final int level;
        private final int duration;

        public AutoPotionConfig(PotionEffectType effectType, int delay) {
            this.effectType = effectType;
            this.delay = delay;
            this.level = 1;
            this.duration = 9600;
        }

        public AutoPotionConfig(PotionEffectType effectType, int delay, int level, int duration) {
            this.effectType = effectType;
            this.delay = delay;
            this.level = level;
            this.duration = duration;
        }

        public PotionEffectType getEffectType() {
            return this.effectType;
        }

        public int getDelay() {
            return this.delay;
        }

        public int getLevel() {
            return this.level;
        }

        public int getDuration() {
            return this.duration;
        }
    }
}

