package com.fernando.moments.config;

import com.fernando.moments.FernandOMoments;
import com.fernando.moments.model.MomentType;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;

import java.time.DateTimeException;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** config.yml icin okuma kolayligi saglayan sinif. */
public class ConfigManager {

    private final FernandOMoments plugin;

    private String prefix = "&8[&dMoments&8] &7";
    private boolean debug;
    private ZoneId zone = ZoneId.of("Europe/Istanbul");
    private int autoSaveSeconds = 300;

    private boolean titleEnabled = true;
    private int titleFadeIn = 10;
    private int titleStay = 70;
    private int titleFadeOut = 20;
    private boolean actionBarEnabled = true;
    private int actionBarDuration = 5;
    private boolean fireworkEnabled = true;
    private int fireworkPower = 1;
    private int fireworkCount = 1;
    private boolean soundEnabled = true;
    private float soundVolume = 1.0f;
    private float soundPitch = 1.0f;
    private boolean broadcastEnabled = true;
    private boolean broadcastWorldOnly = false;

    private boolean anniversaryEnabled = true;
    private int anniversaryHour = 12;
    private int anniversaryCheckInterval = 15;
    private int anniversaryMinYears = 1;
    private int anniversaryMaxYears = 10;

    private boolean capsuleEnabled = true;
    private int capsuleMaxPerPlayer = 3;
    private long capsuleMinHours = 1;
    private int capsuleMaxDays = 365;
    private boolean capsuleFirework = true;
    private boolean capsuleAllowItems = true;
    private int capsuleMaxItems = 27;

    private boolean leaderboardEnabled = true;
    private int leaderboardSize = 10;
    private int leaderboardRefreshMinutes = 5;

    private final Map<MomentType, Boolean> typeEnabled = new EnumMap<>(MomentType.class);

    private int playtimeTrackInterval = 60;
    private List<Long> playtimeMilestones = new ArrayList<>();

    private Material guiFiller = Material.GRAY_STAINED_GLASS_PANE;

    public ConfigManager(FernandOMoments plugin) {
        this.plugin = plugin;
    }

    public void load() {
        plugin.reloadConfig();
        FileConfiguration c = plugin.getConfig();

        prefix = c.getString("settings.prefix", prefix);
        debug = c.getBoolean("settings.debug", false);
        zone = parseZone(c.getString("settings.timezone", "Europe/Istanbul"));
        autoSaveSeconds = Math.max(30, c.getInt("settings.storage.auto-save-interval", 300));

        titleEnabled = c.getBoolean("effects.title.enabled", true);
        titleFadeIn = c.getInt("effects.title.fade-in", 10);
        titleStay = c.getInt("effects.title.stay", 70);
        titleFadeOut = c.getInt("effects.title.fade-out", 20);
        actionBarEnabled = c.getBoolean("effects.action-bar.enabled", true);
        actionBarDuration = Math.max(1, c.getInt("effects.action-bar.duration", 5));
        fireworkEnabled = c.getBoolean("effects.firework.enabled", true);
        fireworkPower = Math.max(1, Math.min(3, c.getInt("effects.firework.power", 1)));
        fireworkCount = Math.max(1, Math.min(5, c.getInt("effects.firework.count", 1)));
        soundEnabled = c.getBoolean("effects.sound.enabled", true);
        soundVolume = (float) c.getDouble("effects.sound.volume", 1.0);
        soundPitch = (float) c.getDouble("effects.sound.pitch", 1.0);
        broadcastEnabled = c.getBoolean("effects.broadcast.enabled", true);
        broadcastWorldOnly = c.getBoolean("effects.broadcast.world-only", false);

        anniversaryEnabled = c.getBoolean("anniversary.enabled", true);
        anniversaryHour = Math.max(0, Math.min(23, c.getInt("anniversary.daily-broadcast-hour", 12)));
        anniversaryCheckInterval = Math.max(5, c.getInt("anniversary.check-interval-minutes", 15));
        anniversaryMinYears = Math.max(1, c.getInt("anniversary.min-years", 1));
        anniversaryMaxYears = Math.max(anniversaryMinYears, c.getInt("anniversary.max-years", 10));

        capsuleEnabled = c.getBoolean("capsule.enabled", true);
        capsuleMaxPerPlayer = Math.max(1, c.getInt("capsule.max-per-player", 3));
        capsuleMinHours = Math.max(0, c.getLong("capsule.min-hours", 1));
        capsuleMaxDays = Math.max(1, c.getInt("capsule.max-days", 365));
        capsuleFirework = c.getBoolean("capsule.firework", true);
        capsuleAllowItems = c.getBoolean("capsule.allow-items", true);
        capsuleMaxItems = Math.max(1, Math.min(54, c.getInt("capsule.max-items", 27)));

        leaderboardEnabled = c.getBoolean("leaderboard.enabled", true);
        leaderboardSize = Math.max(1, Math.min(50, c.getInt("leaderboard.size", 10)));
        leaderboardRefreshMinutes = Math.max(1, c.getInt("leaderboard.refresh-minutes", 5));

        typeEnabled.clear();
        for (MomentType type : MomentType.values()) {
            String key = type.getConfigKey();
            typeEnabled.put(type, key == null || c.getBoolean("moment-types." + key, true));
        }

        playtimeTrackInterval = Math.max(10, c.getInt("playtime.track-interval", 60));
        playtimeMilestones = new ArrayList<>(c.getLongList("playtime.milestones"));

        Material filler = Material.matchMaterial(c.getString("gui.filler", "GRAY_STAINED_GLASS_PANE"));
        guiFiller = filler == null ? Material.GRAY_STAINED_GLASS_PANE : filler;
    }

    private ZoneId parseZone(String id) {
        try {
            return ZoneId.of(id);
        } catch (DateTimeException ex) {
            plugin.getLogger().warning("Gecersiz saat dilimi: " + id + " -> Europe/Istanbul kullaniliyor.");
            return ZoneId.of("Europe/Istanbul");
        }
    }

    public String getPrefix() {
        return prefix;
    }

    public boolean isDebug() {
        return debug;
    }

    public ZoneId getZone() {
        return zone;
    }

    public int getAutoSaveSeconds() {
        return autoSaveSeconds;
    }

    public boolean isTitleEnabled() {
        return titleEnabled;
    }

    public int getTitleFadeIn() {
        return titleFadeIn;
    }

    public int getTitleStay() {
        return titleStay;
    }

    public int getTitleFadeOut() {
        return titleFadeOut;
    }

    public boolean isActionBarEnabled() {
        return actionBarEnabled;
    }

    public int getActionBarDuration() {
        return actionBarDuration;
    }

    public boolean isFireworkEnabled() {
        return fireworkEnabled;
    }

    public int getFireworkPower() {
        return fireworkPower;
    }

    public int getFireworkCount() {
        return fireworkCount;
    }

    public boolean isSoundEnabled() {
        return soundEnabled;
    }

    public float getSoundVolume() {
        return soundVolume;
    }

    public float getSoundPitch() {
        return soundPitch;
    }

    public boolean isBroadcastEnabled() {
        return broadcastEnabled;
    }

    public boolean isBroadcastWorldOnly() {
        return broadcastWorldOnly;
    }

    public boolean isAnniversaryEnabled() {
        return anniversaryEnabled;
    }

    public int getAnniversaryHour() {
        return anniversaryHour;
    }

    public int getAnniversaryCheckInterval() {
        return anniversaryCheckInterval;
    }

    public int getAnniversaryMinYears() {
        return anniversaryMinYears;
    }

    public int getAnniversaryMaxYears() {
        return anniversaryMaxYears;
    }

    public boolean isCapsuleEnabled() {
        return capsuleEnabled;
    }

    public int getCapsuleMaxPerPlayer() {
        return capsuleMaxPerPlayer;
    }

    public long getCapsuleMinHours() {
        return capsuleMinHours;
    }

    public int getCapsuleMaxDays() {
        return capsuleMaxDays;
    }

    public boolean isCapsuleFirework() {
        return capsuleFirework;
    }

    public boolean isCapsuleAllowItems() {
        return capsuleAllowItems;
    }

    public int getCapsuleMaxItems() {
        return capsuleMaxItems;
    }

    public boolean isLeaderboardEnabled() {
        return leaderboardEnabled;
    }

    public int getLeaderboardSize() {
        return leaderboardSize;
    }

    public int getLeaderboardRefreshMinutes() {
        return leaderboardRefreshMinutes;
    }

    public boolean isTypeEnabled(MomentType type) {
        return typeEnabled.getOrDefault(type, true);
    }

    public int getPlaytimeTrackInterval() {
        return playtimeTrackInterval;
    }

    public List<Long> getPlaytimeMilestones() {
        return playtimeMilestones;
    }

    public Material getGuiFiller() {
        return guiFiller;
    }
}

