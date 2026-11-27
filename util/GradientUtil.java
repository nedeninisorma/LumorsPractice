package me.arzolk.practice.util;

public class GradientUtil {
    private static final String[] GRADIENT_COLORS = new String[]{"\u00a7c", "\u00a76", "\u00a7e", "\u00a7a", "\u00a7b", "\u00a79", "\u00a7d"};

    public static String createGradient(String text, String startColor, String endColor) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        StringBuilder result = new StringBuilder();
        int length = text.length();
        String[] colors = new String[]{startColor, endColor};
        for (int i = 0; i < length; ++i) {
            double ratio = (double)i / (double)(length - 1);
            String color = GradientUtil.interpolateColor(colors[0], colors[1], ratio);
            result.append(color).append(text.charAt(i));
        }
        return result.toString();
    }

    public static String createGradient(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        StringBuilder result = new StringBuilder();
        int length = text.length();
        int colorCount = GRADIENT_COLORS.length;
        for (int i = 0; i < length; ++i) {
            double ratio = (double)i / (double)(length - 1);
            int colorIndex = (int)(ratio * (double)(colorCount - 1));
            result.append(GRADIENT_COLORS[colorIndex]).append(text.charAt(i));
        }
        return result.toString();
    }

    private static String interpolateColor(String start, String end, double ratio) {
        if (ratio < 0.5) {
            return start;
        }
        return end;
    }

    public static String goldGradient(String text) {
        return GradientUtil.createGradient(text, "\u00a76", "\u00a7e");
    }

    public static String blueGradient(String text) {
        return GradientUtil.createGradient(text, "\u00a79", "\u00a7b");
    }

    public static String greenGradient(String text) {
        return GradientUtil.createGradient(text, "\u00a7a", "\u00a72");
    }

    public static String purpleGradient(String text) {
        return GradientUtil.createGradient(text, "\u00a75", "\u00a7d");
    }

    public static String rainbowGradient(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        StringBuilder result = new StringBuilder();
        int length = text.length();
        int colorCount = GRADIENT_COLORS.length;
        for (int i = 0; i < length; ++i) {
            int colorIndex = i * colorCount / length % colorCount;
            result.append(GRADIENT_COLORS[colorIndex]).append(text.charAt(i));
        }
        return result.toString();
    }
}

