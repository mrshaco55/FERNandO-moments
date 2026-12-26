package com.fernando.moments.manager;

import com.fernando.moments.FernandOMoments;
import com.fernando.moments.model.PlayerProfile;
import com.fernando.moments.util.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Yil donumu sistemi:
 * - Oyuncu girisinde tam yil donumu kontrolu (yayin + kutlama).
 * - Her gun yapilandirilan saatte, o gun yil donumu olan oyuncularin duyurusu.
 */
public class AnniversaryManager {

    private final FernandOMoments plugin;

    public AnniversaryManager(FernandOMoments plugin) {
        this.plugin = plugin;
    }

    /** Ilk girisle bugun arasindaki tam yil sayisi. */
    public int yearsSinceJoin(PlayerProfile profile) {
        if (profile.getFirstJoin() <= 0) {
            return 0;
        }
        ZoneId zone = plugin.getConfigs().getZone();
        LocalDate first = Instant.ofEpochMilli(profile.getFirstJoin()).atZone(zone).toLocalDate();
        LocalDate today = LocalDate.now(zone);
        return (int) ChronoUnit.YEARS.between(first, today);
    }

    /** Oyuncu girisinde cagrilir; tam yil donumu varsa kutlar. */
    public void checkOnJoin(Player player) {
        if (!plugin.getConfigs().isAnniversaryEnabled()) {
            return;
        }
        PlayerProfile profile = plugin.getProfiles().get(player.getUniqueId());
        if (profile == null) {
            return;
        }
        int years = yearsSinceJoin(profile);
        if (years < plugin.getConfigs().getAnniversaryMinYears()
                || years > plugin.getConfigs().getAnniversaryMaxYears()) {
            return;
        }
        // Ayni yil icinde birden fazla duyuru yapma
        String yearKey = "anniversary_" + years;
        if (profile.hasFlag(yearKey)) {
            return;
        }
        profile.setFlag(yearKey);

        Map<String, String> placeholders = Map.of("player", player.getName(), "years", String.valueOf(years));
        String broadcast = plugin.getMessages().get("anniversary.broadcast", placeholders);
        if (profile.isBroadcastsEnabled() && plugin.getConfigs().isBroadcastEnabled()) {
            Bukkit.broadcastMessage(broadcast);
        }
        plugin.getCelebrations().simpleCelebrate(player,
                plugin.getMessages().get("anniversary.title", placeholders),
                plugin.getMessages().get("anniversary.subtitle", placeholders),
                Sound.UI_TOAST_CHALLENGE_COMPLETE, true);
        plugin.getStorage().saveProfileAsync(profile);
    }

    /** Gunluk saat kontrolu: o gun yil donumu olan cevrimici oyunculari duyurur. */
    public void dailyBroadcast() {
        if (!plugin.getConfigs().isAnniversaryEnabled()) {
            return;
        }
        List<String> lines = new ArrayList<>();
        for (Player player : Bukkit.getOnlinePlayers()) {
            PlayerProfile profile = plugin.getProfiles().getIfCached(player.getUniqueId());
            if (profile == null || !profile.isAnniversaryNotificationsEnabled()) {
                continue;
            }
            int years = yearsSinceJoin(profile);
            if (years < plugin.getConfigs().getAnniversaryMinYears()
                    || years > plugin.getConfigs().getAnniversaryMaxYears()) {
                continue;
            }
            String dayKey = "anniversary_day_" + LocalDate.now(plugin.getConfigs().getZone());
            if (profile.hasFlag(dayKey)) {
                continue;
            }
            profile.setFlag(dayKey);
            lines.add(TextUtil.color("&d - &f" + player.getName() + " &7(" + years + ". yil)"));
            plugin.getCelebrations().simpleCelebrate(player,
                    "&d&lMutlu Yillar!", "&7Sunucudaki " + years + ". yilin!",
                    Sound.UI_TOAST_CHALLENGE_COMPLETE, true);
        }
        if (!lines.isEmpty()) {
            Bukkit.broadcastMessage(plugin.getMessages().get("anniversary.daily-header"));
            for (String line : lines) {
                Bukkit.broadcastMessage(line);
            }
        }
    }
}
