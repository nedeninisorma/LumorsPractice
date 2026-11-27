package me.arzolk.practice.util;

import java.util.regex.Pattern;
import java.util.List;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class StringUtil {
    private static final Pattern STRIP_COLOR_PATTERN = Pattern.compile("(?i)\u00a7[0-9A-FK-OR]");

    public static String stripColor(String input) {
        return input == null ? null : STRIP_COLOR_PATTERN.matcher(input).replaceAll("");
    }

    public static double similarity(String s1, String s2) {
        if (s1 == null || s2 == null) {
            return 0.0;
        }
        if (s1.equals(s2)) {
            return 1.0;
        }
        if (s1.length() == 0 || s2.length() == 0) {
            return 0.0;
        }
        int maxLength = Math.max(s1.length(), s2.length());
        int distance = StringUtil.levenshteinDistance(s1.toLowerCase(), s2.toLowerCase());
        return 1.0 - (double)distance / (double)maxLength;
    }

    private static int levenshteinDistance(String s1, String s2) {
        int j;
        int i;
        int[][] dp = new int[s1.length() + 1][s2.length() + 1];
        for (i = 0; i <= s1.length(); ++i) {
            dp[i][0] = i;
        }
        for (j = 0; j <= s2.length(); ++j) {
            dp[0][j] = j;
        }
        for (i = 1; i <= s1.length(); ++i) {
            for (j = 1; j <= s2.length(); ++j) {
                dp[i][j] = s1.charAt(i - 1) == s2.charAt(j - 1) ? dp[i - 1][j - 1] : Math.min(Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1), dp[i - 1][j - 1] + 1);
            }
        }
        return dp[s1.length()][s2.length()];
    }

    public static boolean isAlphaNumeric(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        for (char c : str.toCharArray()) {
            if (Character.isLetterOrDigit(c)) continue;
            return false;
        }
        return true;
    }

    public static String translateHexColors(String msg) {
        if (msg == null || msg.isEmpty()) {
            return msg;
        }
        StringBuilder out = new StringBuilder();
        int i = 0;
        while (i < msg.length()) {
            char c = msg.charAt(i);
            
            // Match &#RRGGBB
            if (c == '&' && i + 7 < msg.length() && msg.charAt(i + 1) == '#' && isHex(msg.substring(i + 2, i + 8))) {
                out.append("\u00a7x");
                String hex = msg.substring(i + 2, i + 8);
                for (char hc : hex.toCharArray()) {
                    out.append('\u00a7').append(hc);
                }
                i += 8;
                continue;
            }
            
            // Match #RRGGBB
            if (c == '#' && i + 6 < msg.length() && isHex(msg.substring(i + 1, i + 7))) {
                out.append("\u00a7x");
                String hex = msg.substring(i + 1, i + 7);
                for (char hc : hex.toCharArray()) {
                    out.append('\u00a7').append(hc);
                }
                i += 7;
                continue;
            }
            
            out.append(c);
            ++i;
        }
        return out.toString().replace("&", "\u00a7");
    }

    private static boolean isHex(String s) {
        return s.matches("[A-Fa-f0-9]{6}");
    }

    public static String createGradient(String text, String startColor, String endColor) {
        if (text == null || text.isEmpty() || startColor == null || endColor == null) {
            return text;
        }
        int startR = Integer.parseInt(startColor.substring(1, 3), 16);
        int startG = Integer.parseInt(startColor.substring(3, 5), 16);
        int startB = Integer.parseInt(startColor.substring(5, 7), 16);
        int endR = Integer.parseInt(endColor.substring(1, 3), 16);
        int endG = Integer.parseInt(endColor.substring(3, 5), 16);
        int endB = Integer.parseInt(endColor.substring(5, 7), 16);
        StringBuilder result = new StringBuilder();
        int length = text.length();
        for (int i = 0; i < length; ++i) {
            double ratio = length > 1 ? (double)i / (double)(length - 1) : 0.0;
            int r = (int)((double)startR + (double)(endR - startR) * ratio);
            int g = (int)((double)startG + (double)(endG - startG) * ratio);
            int b = (int)((double)startB + (double)(endB - startB) * ratio);
            String hex = String.format("#%02X%02X%02X", r, g, b);
            result.append("&").append(hex).append(text.charAt(i));
        }
        return StringUtil.translateHexColors(result.toString());
    }

    public static void stripEditorLore(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return;
        ItemMeta meta = item.getItemMeta();
        if (meta == null || !meta.hasLore()) return;
        List<String> lore = meta.getLore();
        if (lore == null) return;
        lore.removeIf(line -> line.contains("§6🛠") || line.contains("§9♻") || line.contains("§c❌"));
        meta.setLore(lore);
        item.setItemMeta(meta);
    }

    public static String capitalize(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
    }

    public static String getColorHex(String input) {
        if (input == null || input.isEmpty()) return "#e0e0e0";
        if (input.startsWith("#") && input.length() == 7) return input;
        if (input.startsWith("&") && input.length() == 7) return "#" + input.substring(1);
        
        String lower = input.toLowerCase();
        switch (lower) {
            case "red": case "k\u0131rm\u0131z\u0131": return "#FF0000";
            case "blue": case "mavi": return "#0000FF";
            case "green": case "ye\u015fil": return "#00FF00";
            case "yellow": case "sar\u0131": return "#FFFF00";
            case "aqua": case "turkuaz": return "#00FFFF";
            case "purple": case "mor": return "#A020F0";
            case "pink": case "pembe": return "#FFC0CB";
            case "orange": case "turuncu": return "#FFA500";
            case "white": case "beyaz": return "#FFFFFF";
            case "black": case "siyah": return "#000000";
            case "gray": case "gri": return "#808080";
            case "dark_red": case "koyu_k\u0131rm\u0131z\u0131": return "#8B0000";
            case "dark_blue": case "koyu_mavi": return "#00008B";
            case "dark_green": case "koyu_ye\u015fil": return "#006400";
            case "gold": case "alt\u0131n": return "#FFD700";
            default:
                if (lower.matches("[a-f0-9]{6}")) return "#" + lower;
                return "#e0e0e0";
        }
    }
}

