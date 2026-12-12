package me.sendisz.snchristmas.Calendar;

import me.sendisz.snchristmas.SNChristmas;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.ZoneId;

public final class CalendarTime {
    private CalendarTime() {
    }

    public static LocalDate today() {
        String configured = SNChristmas.getPlugin().getConfig().getString("calendar-settings.timezone", "system");
        try {
            return "system".equalsIgnoreCase(configured) ? LocalDate.now() : LocalDate.now(ZoneId.of(configured));
        } catch (DateTimeException exception) {
            SNChristmas.getPlugin().getLogger().warning("Invalid calendar timezone '" + configured + "'; using the server timezone.");
            return LocalDate.now();
        }
    }

    public static long relationToToday(int day) {
        LocalDate now = today();
        int month = Math.max(1, Math.min(12, SNChristmas.getPlugin().getConfig().getInt("calendar-settings.month", 12)));
        int configuredYear = SNChristmas.getPlugin().getConfig().getInt("calendar-settings.year", 0);
        int year = configuredYear > 0 ? configuredYear : now.getYear();
        LocalDate rewardDate = LocalDate.of(year, month, 1).withDayOfMonth(Math.min(day, LocalDate.of(year, month, 1).lengthOfMonth()));
        return rewardDate.toEpochDay() - now.toEpochDay();
    }

    public static boolean canClaim(int day) {
        long relation = relationToToday(day);
        if (relation == 0) return true;
        if (relation < 0) {
            if (!SNChristmas.getPlugin().getConfig().getBoolean("calendar-settings.allow-after-season", false)
                    && isAfterSeason()) return false;
            var config = SNChristmas.getPlugin().getConfig();
            int window = config.getInt("catch-up-window-days", 0);
            return config.getBoolean("access-previous-rewards", false)
                    && (window <= 0 || -relation <= window);
        }
        return SNChristmas.getPlugin().getConfig().getBoolean("calendar-settings.allow-early-claims", false);
    }

    private static boolean isAfterSeason() {
        LocalDate now = today();
        int month = Math.max(1, Math.min(12, SNChristmas.getPlugin().getConfig().getInt("calendar-settings.month", 12)));
        int configuredYear = SNChristmas.getPlugin().getConfig().getInt("calendar-settings.year", 0);
        int year = configuredYear > 0 ? configuredYear : now.getYear();
        return now.isAfter(LocalDate.of(year, month, 1).withDayOfMonth(LocalDate.of(year, month, 1).lengthOfMonth()));
    }
}
