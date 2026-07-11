package com.d4nger.lavarise.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TimeUtil {

    private static final Pattern TIME_PATTERN = Pattern.compile("(\\d+)([smhSMH])");

    /**
     * Parse a time string like "1s", "10s", "5m", "1h" into seconds.
     */
    public static int parseTime(String input) {
        if (input == null || input.isEmpty()) {
            return -1;
        }

        Matcher matcher = TIME_PATTERN.matcher(input.trim());
        if (!matcher.matches()) {
            // Try pure number (assume seconds)
            try {
                return Integer.parseInt(input.trim());
            } catch (NumberFormatException e) {
                return -1;
            }
        }

        int amount = Integer.parseInt(matcher.group(1));
        String unit = matcher.group(2).toLowerCase();

        return switch (unit) {
            case "s" -> amount;
            case "m" -> amount * 60;
            case "h" -> amount * 3600;
            default -> -1;
        };
    }

    /**
     * Format seconds to readable string (e.g., "5m 30s")
     */
    public static String formatTime(int totalSeconds) {
        if (totalSeconds <= 0) return "0s";

        int hours = totalSeconds / 3600;
        int minutes = (totalSeconds % 3600) / 60;
        int seconds = totalSeconds % 60;

        StringBuilder sb = new StringBuilder();
        if (hours > 0) sb.append(hours).append("h ");
        if (minutes > 0) sb.append(minutes).append("m ");
        if (seconds > 0 || sb.isEmpty()) sb.append(seconds).append("s");

        return sb.toString().trim();
    }

    /**
     * Format seconds to MM:SS display
     */
    public static String formatTimeDisplay(int totalSeconds) {
        if (totalSeconds <= 0) return "00:00";

        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;

        return String.format("%02d:%02d", minutes, seconds);
    }
}