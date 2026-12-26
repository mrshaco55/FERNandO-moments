package com.fernando.moments.manager;

import com.fernando.moments.FernandOMoments;
import com.fernando.moments.config.MomentConfigManager;
import com.fernando.moments.model.Moment;
import com.fernando.moments.model.MomentDefinition;
import com.fernando.moments.model.MomentType;
import com.fernando.moments.model.PlayerProfile;
import com.fernando.moments.model.TimeCapsule;
import com.fernando.moments.util.TextUtil;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Map;
import java.util.function.LongFunction;

/**
 * Moment sisteminin kalbi: an yakalama, esik kontrolu ve tetikleme.
 */
public class MomentManager {

    private final FernandOMoments plugin;

    public MomentManager(FernandOMoments plugin) {
        this.plugin = plugin;
    }

    /** Bir momenti kayit altina alir (kutlama yapmaz). */
    public Moment record(Player player, MomentType type, String display, String description,
                         String value, Material icon) {
        PlayerProfile profile = plugin.getProfiles().get(player.getUniqueId());
        Moment moment = new Moment(type, display, description, value, icon);
        profile.addMoment(moment);
        plugin.getStorage().saveProfileAsync(profile);
        return moment;
    }

    /**
     * moments.yml'deki tanima gore momenti tetikler ve kutlar.
     *
     * @param dedupKey tekrar onleme anahtari; null ise her cagrilir
     */
    public void triggerDefined(Player player, MomentType type, String value,
                               String dedupKey, Map<String, String> extra) {
        MomentConfigManager configs = plugin.getMomentConfigs();
        if (!configs.isReady(type)) {
            return;
        }
        MomentDefinition def = configs.get(type);
        PlayerProfile profile = plugin.getProfiles().get(player.getUniqueId());
        if (profile == null) {
            return;
        }
        if (dedupKey != null) {
            if (profile.hasCelebrated(dedupKey)) {
                return;
            }
            profile.markCelebrated(dedupKey);
        }

        Map<String, String> placeholders = plugin.getCelebrations().basePlaceholders(player, value);
        if (extra != null) {
            placeholders.putAll(extra);
        }
        String display = TextUtil.color(TextUtil.apply(def.getDisplay(), placeholders));
        String description = TextUtil.apply(def.getDescription(), placeholders);
        record(player, type, display, description, value, def.getIcon());
        plugin.getCelebrations().celebrate(player, profile, def, value, extra);

        if (plugin.getConfigs().isDebug()) {
            plugin.getLogger().info("[Moment] " + player.getName() + " -> " + type + " (" + value + ")");
        }
    }

    /** Bir kez kutlanan "ilk" momentleri tetikler (ilk kill, ilk olum...). */
    public void triggerFirst(Player player, MomentType type, String flagKey) {
        PlayerProfile profile = plugin.getProfiles().get(player.getUniqueId());
        if (profile == null || profile.hasFlag(flagKey)) {
            return;
        }
        profile.setFlag(flagKey);
        triggerDefined(player, type, "", null, null);
    }

    /**
     * Eski deger ile yeni deger arasinda kalan esikleri bulup kutlar.
     * Ornek: seviye 8'den 12'ye ciktiysa 10 esigi kutlanir.
     */
    public void checkThresholds(Player player, MomentType type, String keyPrefix,
                                List<Long> thresholds, long oldValue, long newValue,
                                LongFunction<String> valueText, Map<String, String> extra) {
        if (thresholds == null || thresholds.isEmpty()) {
            return;
        }
        if (!plugin.getMomentConfigs().isReady(type)) {
            return;
        }
        for (long threshold : thresholds) {
            if (oldValue < threshold && newValue >= threshold) {
                String value = valueText.apply(threshold);
                triggerDefined(player, type, value, keyPrefix + threshold, extra);
            }
        }
    }

    public void checkThresholds(Player player, MomentType type, String keyPrefix,
                                List<Long> thresholds, long oldValue, long newValue,
                                LongFunction<String> valueText) {
        checkThresholds(player, type, keyPrefix, thresholds, oldValue, newValue, valueText, null);
    }

    /** Ilk giris momenti. */
    public void handleFirstJoin(Player player) {
        triggerFirst(player, MomentType.FIRST_JOIN, "first_join");
    }

    /** Giris sayisi esikleri. */
    public void handleJoinMilestone(Player player) {
        PlayerProfile profile = plugin.getProfiles().get(player.getUniqueId());
        if (profile == null) {
            return;
        }
        MomentDefinition def = plugin.getMomentConfigs().get(MomentType.JOIN_MILESTONE);
        if (def == null) {
            return;
        }
        long joins = profile.getJoins();
        checkThresholds(player, MomentType.JOIN_MILESTONE, "join_", def.getThresholds(),
                joins - 1, joins, String::valueOf);
    }

    /** Oyun suresi esikleri (saniye cinsinden). */
    public void handlePlaytime(Player player, long oldSeconds, long newSeconds) {
        checkThresholds(player, MomentType.PLAYTIME_MILESTONE, "playtime_",
                plugin.getConfigs().getPlaytimeMilestones(), oldSeconds, newSeconds,
                threshold -> TextUtil.formatDuration(threshold));
    }

    /** Seviye esikleri. */
    public void handleLevel(Player player, int oldLevel, int newLevel) {
        MomentDefinition def = plugin.getMomentConfigs().get(MomentType.LEVEL_MILESTONE);
        if (def == null) {
            return;
        }
        checkThresholds(player, MomentType.LEVEL_MILESTONE, "level_", def.getThresholds(),
                oldLevel, newLevel, String::valueOf);
    }

    /** Oyuncu oldurme: ilk kill + seri. */
    public void handleKill(Player killer) {
        PlayerProfile profile = plugin.getProfiles().get(killer.getUniqueId());
        if (profile == null) {
            return;
        }
        triggerFirst(killer, MomentType.FIRST_KILL, "first_kill");

        MomentDefinition def = plugin.getMomentConfigs().get(MomentType.KILL_STREAK);
        if (def == null || !plugin.getMomentConfigs().isReady(MomentType.KILL_STREAK)) {
            return;
        }
        long streak = profile.incrementKillStreak();
        checkThresholds(killer, MomentType.KILL_STREAK, "streak_", def.getThresholds(),
                streak - 1, streak, String::valueOf);
    }

    /** Ilk olum momenti. */
    public void handleDeath(Player player) {
        PlayerProfile profile = plugin.getProfiles().get(player.getUniqueId());
        if (profile != null) {
            profile.resetKillStreak();
        }
        triggerFirst(player, MomentType.FIRST_DEATH, "first_death");
    }



    /** Ilk elmas / netherit ve item sayisi esikleri. */
    public void handleItemPickup(Player player, Material material, int newAmount) {
        PlayerProfile profile = plugin.getProfiles().get(player.getUniqueId());
        if (profile == null) {
            return;
        }
        if (material == Material.DIAMOND) {
            triggerFirst(player, MomentType.FIRST_DIAMOND, "first_diamond");
        } else if (material == Material.NETHERITE_INGOT) {
            triggerFirst(player, MomentType.FIRST_NETHERITE, "first_netherite");
        }

        MomentDefinition def = plugin.getMomentConfigs().get(MomentType.ITEM_MILESTONE);
        if (def == null || !plugin.getMomentConfigs().isReady(MomentType.ITEM_MILESTONE)) {
            return;
        }
        List<Long> thresholds = def.getItemThresholds(material);
        if (thresholds.isEmpty()) {
            return;
        }
        String key = material.name().toLowerCase(java.util.Locale.ROOT);
        long old = profile.getItemCount(key);
        if (newAmount <= old) {
            return;
        }
        profile.setItemCount(key, newAmount);
        checkThresholds(player, MomentType.ITEM_MILESTONE, "item_" + key + "_", thresholds,
                old, newAmount, String::valueOf,
                Map.of("item", TextUtil.formatMaterial(material)));
    }

    /** Ilerleme (advancement) momenti. */
    public void handleAdvancement(Player player, String advancementKey) {
        MomentDefinition def = plugin.getMomentConfigs().get(MomentType.ADVANCEMENT);
        if (def == null || !plugin.getMomentConfigs().isReady(MomentType.ADVANCEMENT)) {
            return;
        }
        if (!def.matchesAdvancement(advancementKey)) {
            return;
        }
        triggerDefined(player, MomentType.ADVANCEMENT, advancementKey,
                "adv_" + advancementKey, Map.of("advancement", advancementKey));
    }

    /** Kapsul acilisi momenti. */
    public void handleCapsuleOpened(Player player, TimeCapsule capsule) {
        triggerDefined(player, MomentType.CAPSULE_OPENED, capsule.getMessage(), null, null);
        plugin.getCelebrations().simpleCelebrate(player,
                "&6&lKapsul Acildi!", "&7" + capsule.getMessage(),
                Sound.ENTITY_PLAYER_LEVELUP, plugin.getConfigs().isCapsuleFirework());
    }
}
