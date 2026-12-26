package com.fernando.moments.util;

import org.bukkit.ChatColor;

import java.awt.Color;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Metin, renk ve formatlama yardimcilari.
 * Desteklenen renk sozdizimleri:
 * <ul>
 *   <li>{@code &a} klasik renk kodlari</li>
 *   <li>{@code &#FF55AA} hex renkler</li>
 *   <li>{@code <gradient:#FF0000:#00FF00>metin</gradient>} gradyan</li>
 * </ul>
 */
public final class TextUtil {

    private static final Pattern HEX_PATTERN = Pattern.compile("&#([0-9a-fA-F]{6})");
    private static final Pattern GRADIENT_PATTERN =
            Pattern.compile("<gradient:(#[0-9a-fA-F]{6}):(#[0-9a-fA-F]{6})>(.*?)</gradient>", Pattern.CASE_INSENSITIVE);
    private static final DecimalFormat NUMBER_FORMAT =
            new DecimalFormat("#,##0", DecimalFormatSymbols.getInstance(Locale.GERMANY));
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("d MMMM yyyy HH:mm", Locale.forLanguageTag("tr-TR"));

    private TextUtil() {
    }

    public static String color(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }
        String text = applyGradients(input);
        text = applyHex(text);
        return ChatColor.translateAlternateColorCodes('&', text);
    }

    public static List<String> color(List<String> input) {
        List<String> out = new ArrayList<>();
        if (input != null) {
            for (String line : input) {
                out.add(color(line));
            }
        }
        return out;
    }

    private static String applyHex(String text) {
        Matcher matcher = HEX_PATTERN.matcher(text);
        StringBuilder sb = new StringBuilder();
        while (matcher.find()) {
            String hex = matcher.group(1);
            StringBuilder replacement = new StringBuilder("\u00A7x");
            for (char c : hex.toCharArray()) {
                replacement.append('\u00A7').append(c);
            }
            matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement.toString()));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    private static String applyGradients(String text) {
        Matcher matcher = GRADIENT_PATTERN.matcher(text);
        StringBuilder sb = new StringBuilder();
        while (matcher.find()) {
            Color from = Color.decode(matcher.group(1));
            Color to = Color.decode(matcher.group(2));
            String content = matcher.group(3);
            StringBuilder out = new StringBuilder();
            int n = content.length();
            for (int i = 0; i < n; i++) {
                float t = n <= 1 ? 0f : (float) i / (n - 1);
                int r = Math.round(from.getRed() + (to.getRed() - from.getRed()) * t);
                int g = Math.round(from.getGreen() + (to.getGreen() - from.getGreen()) * t);
                int b = Math.round(from.getBlue() + (to.getBlue() - from.getBlue()) * t);
                out.append(hexTag(r, g, b)).append(content.charAt(i));
            }
            matcher.appendReplacement(sb, Matcher.quoteReplacement(out.toString()));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    private static String hexTag(int r, int g, int b) {
        String hex = String.format("%02x%02x%02x", r, g, b);
        StringBuilder sb = new StringBuilder("\u00A7x");
        for (char c : hex.toCharArray()) {
            sb.append('\u00A7').append(c);
        }
        return sb.toString();
    }

    /** Metindeki {anahtar} placeholder'larini degistirir. */
    public static String apply(String text, Map<String, String> placeholders) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        String out = text;
        if (placeholders != null) {
            for (Map.Entry<String, String> entry : placeholders.entrySet()) {
                out = out.replace("{" + entry.getKey() + "}", entry.getValue() == null ? "" : entry.getValue());
            }
        }
        return out;
    }

    /** 1234567 -> "1.234.567" */
    public static String formatNumber(long value) {
        return NUMBER_FORMAT.format(value);
    }

    /** Saniyeyi "1g 2s 3dk 4sn" formatina cevirir. */
    public static String formatDuration(long totalSeconds) {
        if (totalSeconds < 0) {
            totalSeconds = 0;
        }
        long days = totalSeconds / 86400L;
        long hours = (totalSeconds % 86400L) / 3600L;
        long minutes = (totalSeconds % 3600L) / 60L;
        long seconds = totalSeconds % 60L;
        StringBuilder sb = new StringBuilder();
        if (days > 0) {
            sb.append(days).append("g ");
        }
        if (hours > 0) {
            sb.append(hours).append("s ");
        }
        if (minutes > 0) {
            sb.append(minutes).append("dk ");
        }
        if (seconds > 0 || sb.isEmpty()) {
            sb.append(seconds).append("sn");
        }
        return sb.toString().trim();
    }

    public static String formatDate(long millis, ZoneId zone) {
        return Instant.ofEpochMilli(millis).atZone(zone).format(DATE_FORMAT);
    }

    /** formatDate ile ayni; okunabilirlik icin takma ad. */
    public static String formatDateTime(long millis, ZoneId zone) {
        return formatDate(millis, zone);
    }

    /** DIAMOND_SWORD -> "Diamond Sword" */
    public static String formatMaterial(org.bukkit.Material material) {
        if (material == null) {
            return "";
        }
        String[] parts = material.name().toLowerCase(Locale.ROOT).split("_");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (part.isEmpty()) {
                continue;
            }
            if (!sb.isEmpty()) {
                sb.append(' ');
            }
            sb.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return sb.toString();
    }

    public static String strip(String input) {
        String stripped = ChatColor.stripColor(color(input));
        return stripped == null ? "" : stripped;
    }
}
