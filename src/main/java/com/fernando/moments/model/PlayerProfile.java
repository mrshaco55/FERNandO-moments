package com.fernando.moments.model;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Bir oyuncunun tum moment verisi: gecmisi, sayaclari, kutlanan
 * kilometre taskari ve moment listesi.
 */
public class PlayerProfile {

    /** Bir oyuncuda saklanacak maksimum moment sayisi (en eski anlar silinir). */
    public static final int MAX_MOMENTS = 500;

    private final UUID uuid;
    private String name = "Bilinmiyor";
    private long firstJoin;
    private long lastJoin;
    private long lastSeen;
    private int joins;
    private long playtimeSeconds;

    /** "first-kill", "first-death" gibi bir kez kutlanan bayraklar. */
    private final Map<String, Boolean> flags = new HashMap<>();
    /** Esya sayaclari: "DIAMOND" -> 12 */
    private final Map<String, Long> counters = new HashMap<>();
    /** Kutlanmis esikler: "join:10", "level:20", "item:DIAMOND:1" ... */
    private final Set<String> celebrated = new HashSet<>();
    /** Yakalanan anlar. */
    private final List<Moment> moments = new ArrayList<>();
    /** Yil donumu duyurulari: momentId -> "2026-08-28" (ayni gun tekrar duyurulmasin). */
    private final Map<String, String> anniversaryNotified = new HashMap<>();

    private boolean celebrationsEnabled = true;
    private boolean soundsEnabled = true;
    private boolean broadcastsEnabled = true;

    /** Oturum icindeki kill serisi (kalici degil). */
    private transient int killStreak;
    /** En iyi kill serisi rekoru (kalici). */
    private long bestKillStreak;
    /** Oyuncunun aktif zaman kapsulu id'leri. */
    private final List<String> capsuleIds = new ArrayList<>();
    private boolean anniversaryNotificationsEnabled = true;

    public PlayerProfile(UUID uuid) {
        this.uuid = uuid;
    }

    public UUID getUuid() {
        return uuid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getFirstJoin() {
        return firstJoin;
    }

    public void setFirstJoin(long firstJoin) {
        this.firstJoin = firstJoin;
    }

    public long getLastJoin() {
        return lastJoin;
    }

    public void setLastJoin(long lastJoin) {
        this.lastJoin = lastJoin;
    }

    public long getLastSeen() {
        return lastSeen;
    }

    public void setLastSeen(long lastSeen) {
        this.lastSeen = lastSeen;
    }

    public int getJoins() {
        return joins;
    }

    public void setJoins(int joins) {
        this.joins = joins;
    }

    public long getPlaytimeSeconds() {
        return playtimeSeconds;
    }

    public void setPlaytimeSeconds(long playtimeSeconds) {
        this.playtimeSeconds = playtimeSeconds;
    }

    public boolean hasFlag(String key) {
        return flags.getOrDefault(key, false);
    }

    public void setFlag(String key) {
        flags.put(key, true);
    }

    public long getCounter(String key) {
        return counters.getOrDefault(key, 0L);
    }

    public void setCounter(String key, long value) {
        counters.put(key, value);
    }

    public boolean hasCelebrated(String key) {
        return celebrated.contains(key);
    }

    public void markCelebrated(String key) {
        celebrated.add(key);
    }

    public Map<String, String> getAnniversaryNotified() {
        return anniversaryNotified;
    }

    public List<Moment> getMoments() {
        return moments;
    }

    /** Momentleri yeniden eskiye sirali kopya olarak dondurur. */
    public List<Moment> getMomentsSorted() {
        List<Moment> copy = new ArrayList<>(moments);
        copy.sort(Comparator.comparingLong(Moment::getTimestamp).reversed());
        return copy;
    }

    public void addMoment(Moment moment) {
        moments.add(moment);
        while (moments.size() > MAX_MOMENTS) {
            moments.remove(0);
        }
    }

    public boolean isCelebrationsEnabled() {
        return celebrationsEnabled;
    }

    public void setCelebrationsEnabled(boolean celebrationsEnabled) {
        this.celebrationsEnabled = celebrationsEnabled;
    }

    public boolean isSoundsEnabled() {
        return soundsEnabled;
    }

    public void setSoundsEnabled(boolean soundsEnabled) {
        this.soundsEnabled = soundsEnabled;
    }

    public boolean isBroadcastsEnabled() {
        return broadcastsEnabled;
    }

    public void setBroadcastsEnabled(boolean broadcastsEnabled) {
        this.broadcastsEnabled = broadcastsEnabled;
    }


    public YamlConfiguration serialize() {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.set("name", name);
        yaml.set("first-join", firstJoin);
        yaml.set("last-join", lastJoin);
        yaml.set("last-seen", lastSeen);
        yaml.set("joins", joins);
        yaml.set("playtime-seconds", playtimeSeconds);
        yaml.set("settings.celebrations", celebrationsEnabled);
        yaml.set("settings.sounds", soundsEnabled);
        yaml.set("settings.broadcasts", broadcastsEnabled);
        yaml.set("settings.anniversary-notifications", anniversaryNotificationsEnabled);
        yaml.set("best-kill-streak", bestKillStreak);
        if (!capsuleIds.isEmpty()) {
            yaml.set("capsule-ids", new ArrayList<>(capsuleIds));
        }
        for (Map.Entry<String, Boolean> entry : flags.entrySet()) {
            yaml.set("flags." + entry.getKey(), entry.getValue());
        }
        for (Map.Entry<String, Long> entry : counters.entrySet()) {
            yaml.set("counters." + entry.getKey(), entry.getValue());
        }
        if (!celebrated.isEmpty()) {
            yaml.set("celebrated", new ArrayList<>(celebrated));
        }
        for (Map.Entry<String, String> entry : anniversaryNotified.entrySet()) {
            yaml.set("anniversary-notified." + entry.getKey(), entry.getValue());
        }
        if (!moments.isEmpty()) {
            ConfigurationSection section = yaml.createSection("moments");
            for (Moment moment : moments) {
                moment.serialize(section);
            }
        }
        return yaml;
    }

    public static PlayerProfile deserialize(UUID uuid, YamlConfiguration yaml) {
        PlayerProfile profile = new PlayerProfile(uuid);
        profile.name = yaml.getString("name", "Bilinmiyor");
        profile.firstJoin = yaml.getLong("first-join");
        profile.lastJoin = yaml.getLong("last-join");
        profile.lastSeen = yaml.getLong("last-seen");
        profile.joins = yaml.getInt("joins");
        profile.playtimeSeconds = yaml.getLong("playtime-seconds");
        profile.celebrationsEnabled = yaml.getBoolean("settings.celebrations", true);
        profile.soundsEnabled = yaml.getBoolean("settings.sounds", true);
        profile.broadcastsEnabled = yaml.getBoolean("settings.broadcasts", true);
        profile.anniversaryNotificationsEnabled = yaml.getBoolean("settings.anniversary-notifications", true);
        profile.bestKillStreak = yaml.getLong("best-kill-streak");
        profile.capsuleIds.addAll(yaml.getStringList("capsule-ids"));

        ConfigurationSection flagsSection = yaml.getConfigurationSection("flags");
        if (flagsSection != null) {
            for (String key : flagsSection.getKeys(false)) {
                profile.flags.put(key, flagsSection.getBoolean(key));
            }
        }
        ConfigurationSection countersSection = yaml.getConfigurationSection("counters");
        if (countersSection != null) {
            for (String key : countersSection.getKeys(false)) {
                profile.counters.put(key, countersSection.getLong(key));
            }
        }
        profile.celebrated.addAll(yaml.getStringList("celebrated"));

        ConfigurationSection notifiedSection = yaml.getConfigurationSection("anniversary-notified");
        if (notifiedSection != null) {
            for (String key : notifiedSection.getKeys(false)) {
                profile.anniversaryNotified.put(key, notifiedSection.getString(key, ""));
            }
        }
        ConfigurationSection momentsSection = yaml.getConfigurationSection("moments");
        if (momentsSection != null) {
            for (String id : momentsSection.getKeys(false)) {
                Moment moment = Moment.deserialize(id, momentsSection.getConfigurationSection(id));
                if (moment != null) {
                    profile.moments.add(moment);
                }
            }
        }
        return profile;
    }
    public int getKillStreak() {
        return killStreak;
    }

    public void setKillStreak(int killStreak) {
        this.killStreak = killStreak;
    }

    /** Kill serisini bir artirir, rekora ulastiysa gunceller. */
    public long incrementKillStreak() {
        killStreak++;
        if (killStreak > bestKillStreak) {
            bestKillStreak = killStreak;
        }
        return killStreak;
    }

    public void resetKillStreak() {
        killStreak = 0;
    }

    public long getBestKillStreak() {
        return bestKillStreak;
    }

    /** Esya sayaci (item milestone takibi icin). */
    public long getItemCount(String key) {
        return counters.getOrDefault("item_" + key, 0L);
    }

    public void setItemCount(String key, long value) {
        counters.put("item_" + key, value);
    }

    public List<String> getCapsuleIds() {
        return capsuleIds;
    }

    public void addCapsuleId(String id) {
        if (!capsuleIds.contains(id)) {
            capsuleIds.add(id);
        }
    }

    public void removeCapsuleId(String id) {
        capsuleIds.remove(id);
    }

    public boolean isAnniversaryNotificationsEnabled() {
        return anniversaryNotificationsEnabled;
    }

    public void setAnniversaryNotificationsEnabled(boolean anniversaryNotificationsEnabled) {
        this.anniversaryNotificationsEnabled = anniversaryNotificationsEnabled;
    }
}
