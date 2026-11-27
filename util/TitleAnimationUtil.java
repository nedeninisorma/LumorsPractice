package me.arzolk.practice.util;

import me.arzolk.practice.PracticePlugin;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Oyunculara animasyonlu (döngüsel) title göstermek için yardımcı sınıf.
 * &#RRGGBB hex renk formatını Minecraft'ın §x§R§R§G§G§B§B formatına çevirir.
 */
public class TitleAnimationUtil {

    private static final Map<UUID, Integer> activeTasks = new HashMap<>();

    /**
     * Verilen frame listesini belirli bir interval ile döngüsel olarak oyuncuya title olarak gösterir.
     *
     * @param plugin   plugin instance
     * @param player   title gösterilecek oyuncu
     * @param frames   title frame'lerinin listesi (her index bir frame)
     * @param subtitle sabit alt başlık
     * @param interval frame değişim süresi (tick cinsinden)
     */
    public static void startAnimation(PracticePlugin plugin, Player player, String[] frames, String subtitle, long interval) {
        stopAnimation(player);
        UUID uuid = player.getUniqueId();
        int[] frameIndex = {0};
        int taskId = new BukkitRunnable() {
            @Override
            public void run() {
                if (!player.isOnline()) {
                    this.cancel();
                    activeTasks.remove(uuid);
                    return;
                }
                String title = parseHex(frames[frameIndex[0] % frames.length]);
                String sub = parseHex(subtitle);
                player.sendTitle(title, sub, 0, (int)(interval + 5), 0);
                frameIndex[0]++;
            }
        }.runTaskTimer(plugin, 0L, interval).getTaskId();
        activeTasks.put(uuid, taskId);
    }

    /**
     * Oyuncunun aktif title animasyonunu durdurur.
     */
    public static void stopAnimation(Player player) {
        UUID uuid = player.getUniqueId();
        Integer taskId = activeTasks.remove(uuid);
        if (taskId != null) {
            player.getServer().getScheduler().cancelTask(taskId);
        }
    }

    /**
     * &#RRGGBB formatını §x§R§G§B Minecraft formatına çevirir.
     */
    public static String parseHex(String text) {
        if (text == null) return "";
        StringBuilder result = new StringBuilder();
        int i = 0;
        while (i < text.length()) {
            if (i + 7 < text.length() && text.charAt(i) == '&' && text.charAt(i + 1) == '#') {
                String hex = text.substring(i + 2, i + 8);
                result.append("§x");
                for (char c : hex.toCharArray()) {
                    result.append('§').append(c);
                }
                i += 8;
            } else if (text.charAt(i) == '&') {
                result.append('§');
                i++;
            } else {
                result.append(text.charAt(i));
                i++;
            }
        }
        return result.toString();
    }

    // Galibiyet animasyonu için frame'ler
    public static final String[] WIN_FRAMES = {
        "&#00FF00G&#00FF00a&#00FF00l&#00FF00i&#00FF00b&#00FF00i&#00FF00y&#00FF00e&#00FF00t&#00FF00!",
        "&#1DFF00G&#1DFF00a&#1DFF00l&#1DFF00i&#1DFF00b&#1DFF00i&#1DFF00y&#1DFF00e&#1DFF00t&#1DFF00!",
        "&#3BFF00G&#3BFF00a&#3BFF00l&#3BFF00i&#3BFF00b&#3BFF00i&#3BFF00y&#3BFF00e&#3BFF00t&#3BFF00!",
        "&#58FF00G&#58FF00a&#58FF00l&#58FF00i&#58FF00b&#58FF00i&#58FF00y&#58FF00e&#58FF00t&#58FF00!",
        "&#76FF00G&#76FF00a&#76FF00l&#76FF00i&#76FF00b&#76FF00i&#76FF00y&#76FF00e&#76FF00t&#76FF00!",
        "&#93FF00G&#93FF00a&#93FF00l&#93FF00i&#93FF00b&#93FF00i&#93FF00y&#93FF00e&#93FF00t&#93FF00!",
        "&#B1FF00G&#B1FF00a&#B1FF00l&#B1FF00i&#B1FF00b&#B1FF00i&#B1FF00y&#B1FF00e&#B1FF00t&#B1FF00!",
        "&#CEFF00G&#CEFF00a&#CEFF00l&#CEFF00i&#CEFF00b&#CEFF00i&#CEFF00y&#CEFF00e&#CEFF00t&#CEFF00!",
        "&#ECFF00G&#ECFF00a&#ECFF00l&#ECFF00i&#ECFF00b&#ECFF00i&#00FF00y&#00FF00e&#00FF00t&#00FF00!",
        "&#FFFF00G&#FFFF00a&#FFFF00l&#FFFF00i&#FFFF00b&#FFFF00i&#FFFF00y&#FFFF00e&#00FF00t&#00FF00!"
    };

    // Yenilgi animasyonu için frame'ler
    public static final String[] LOSS_FRAMES = {
        "&#FF0000Y&#FF0000e&#FF0000n&#FF0000i&#FF0000l&#FF0000g&#FF0000i&#FF0000!",
        "&#FF1C00Y&#FF1C00e&#FF1C00n&#FF1C00i&#FF1C00l&#FF1C00g&#FF1C00i&#FF1C00!",
        "&#FF3800Y&#FF3800e&#FF3800n&#FF3800i&#FF3800l&#FF3800g&#FF3800i&#FF3800!",
        "&#FF5500Y&#FF5500e&#FF5500n&#FF5500i&#FF5500l&#FF5500g&#FF5500i&#FF5500!",
        "&#FF7100Y&#FF7100e&#FF7100n&#FF7100i&#FF7100l&#FF7100g&#FF7100i&#FF7100!",
        "&#FF8D00Y&#FF8D00e&#FF8D00n&#FF8D00i&#FF8D00l&#FF8D00g&#FF8D00i&#FF8D00!",
        "&#FFAA00Y&#FFAA00e&#FFAA00n&#FFAA00i&#FFAA00l&#FFAA00g&#FFAA00i&#FFAA00!",
        "&#FFC600Y&#FFC600e&#FFC600n&#FFC600i&#FFC600l&#FFC600g&#FFC600i&#FFC600!",
        "&#FFE200Y&#FFE200e&#FFE200n&#FFE200i&#FFE200l&#FFE200g&#FFE200i&#FFE200!",
        "&#FFFF00Y&#FFFF00e&#FFFF00n&#FFFF00i&#FFFF00l&#FFFF00g&#FFFF00i&#FFFF00!"
    };
}
