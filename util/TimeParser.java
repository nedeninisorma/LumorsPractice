package me.arzolk.practice.util;

public class TimeParser {
    public static long parseTime(String timeString) {
        if (timeString == null || timeString.isEmpty()) {
            return 0L;
        }
        timeString = timeString.toLowerCase().trim();
        StringBuilder numberBuilder = new StringBuilder();
        StringBuilder unitBuilder = new StringBuilder();
        boolean foundNumber = false;
        for (char c : timeString.toCharArray()) {
            if (Character.isDigit(c)) {
                numberBuilder.append(c);
                foundNumber = true;
                continue;
            }
            if (!foundNumber) continue;
            unitBuilder.append(c);
        }
        if (numberBuilder.length() == 0) {
            return 0L;
        }
        long number = Long.parseLong(numberBuilder.toString());
        String unit = unitBuilder.toString();
        if (unit.isEmpty() || unit.equals("s") || unit.equals("saniye") || unit.equals("sn")) {
            return number * 1000L;
        }
        if (unit.equals("d") || unit.equals("g\u00fcn") || unit.equals("gun") || unit.equals("day")) {
            return number * 24L * 60L * 60L * 1000L;
        }
        if (unit.equals("saat") || unit.equals("h") || unit.equals("hour")) {
            return number * 60L * 60L * 1000L;
        }
        if (unit.equals("dk") || unit.equals("dakika") || unit.equals("min") || unit.equals("minute")) {
            return number * 60L * 1000L;
        }
        return number * 1000L;
    }

    public static String formatTime(long milliseconds) {
        if (milliseconds <= 0L) {
            return "0 saniye";
        }
        long seconds = milliseconds / 1000L;
        long minutes = seconds / 60L;
        long hours = minutes / 60L;
        long days = hours / 24L;
        StringBuilder result = new StringBuilder();
        if (days > 0L) {
            result.append(days).append(" g\u00fcn");
            if ((hours %= 24L) > 0L || minutes % 60L > 0L) {
                result.append(" ");
            }
        }
        if (hours > 0L) {
            result.append(hours).append(" saat");
            if ((minutes %= 60L) > 0L) {
                result.append(" ");
            }
        }
        if (minutes > 0L) {
            result.append(minutes).append(" dakika");
            if ((seconds %= 60L) > 0L) {
                result.append(" ");
            }
        }
        if (seconds > 0L && days == 0L && hours == 0L) {
            result.append(seconds).append(" saniye");
        }
        return result.toString().trim();
    }
}

