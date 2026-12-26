package com.fernando.moments.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Sure parse ve format yardimcilari. */
public final class TimeUtil {

    private static final Pattern PART = Pattern.compile("(\\d+)\\s*([dhms])", Pattern.CASE_INSENSITIVE);

    private TimeUtil() {
    }

    /**
     * "1d2h30m", "24h", "90m" gibi ifadeleri milisaniyeye cevirir.
     *
     * @return milisaniye; ifade gecersizse -1
     */
    public static long parseToMillis(String input) {
        if (input == null || input.isBlank()) {
            return -1;
        }
        Matcher matcher = PART.matcher(input.toLowerCase());
        long total = 0;
        boolean found = false;
        while (matcher.find()) {
            found = true;
            long amount;
            try {
                amount = Long.parseLong(matcher.group(1));
            } catch (NumberFormatException ex) {
                continue;
            }
            char unit = matcher.group(2).charAt(0);
            total += switch (unit) {
                case 'd' -> amount * 86_400_000L;
                case 'h' -> amount * 3_600_000L;
                case 'm' -> amount * 60_000L;
                case 's' -> amount * 1_000L;
                default -> 0L;
            };
        }
        return found ? total : -1;
    }

    /** Kalan sureyi okunakli yazar: "2g 3s", "12dk 5sn", gecmisse "simdi". */
    public static String formatRemaining(long millis) {
        if (millis <= 0) {
            return "simdi";
        }
        return TextUtil.formatDuration(millis / 1000L);
    }
}
