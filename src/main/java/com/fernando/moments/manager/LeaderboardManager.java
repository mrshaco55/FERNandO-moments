package com.fernando.moments.manager;

import com.fernando.moments.FernandOMoments;
import com.fernando.moments.model.PlayerProfile;
import org.bukkit.Bukkit;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.ToLongFunction;

/**
 * Lider tablosu: tum oyuncu dosyalarini arka planda okuyup siralama uretir.
 * Sonuclar onbellekte tutulur ve periyodik olarak yenilenir.
 */
public class LeaderboardManager {

    /** Lider tablosu kategorileri. */
    public enum Category {
        MOMENTS("Moment Sayisi", profile -> profile.getMoments().size()),
        PLAYTIME("Oyun Suresi", PlayerProfile::getPlaytimeSeconds),
        JOINS("Giris Sayisi", PlayerProfile::getJoins),
        KILLS("Kill Serisi Rekoru", PlayerProfile::getBestKillStreak);

        private final String displayName;
        private final ToLongFunction<PlayerProfile> extractor;

        Category(String displayName, ToLongFunction<PlayerProfile> extractor) {
            this.displayName = displayName;
            this.extractor = extractor;
        }

        public String getDisplayName() {
            return displayName;
        }

        public long extract(PlayerProfile profile) {
            return extractor.applyAsLong(profile);
        }
    }

    /** Tek bir lider tablosu girdisi. */
    public record Entry(String name, long value) {
    }

    private final FernandOMoments plugin;
    private final List<Entry> cached = new ArrayList<>();
    private Category cachedCategory = Category.MOMENTS;
    private volatile boolean loading;

    public LeaderboardManager(FernandOMoments plugin) {
        this.plugin = plugin;
    }

    /** Lider tablosunu arka planda hesaplar. */
    public void refresh(Category category) {
        if (loading) {
            return;
        }
        loading = true;
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                List<PlayerProfile> all = plugin.getStorage().loadAllProfiles();
                all.sort(Comparator.comparingLong(
                        (PlayerProfile p) -> category.extract(p)).reversed());
                List<Entry> entries = new ArrayList<>();
                int limit = plugin.getConfigs().getLeaderboardSize();
                for (PlayerProfile profile : all) {
                    if (entries.size() >= limit) {
                        break;
                    }
                    long value = category.extract(profile);
                    if (value <= 0) {
                        continue;
                    }
                    entries.add(new Entry(profile.getName(), value));
                }
                Bukkit.getScheduler().runTask(plugin, () -> {
                    cached.clear();
                    cached.addAll(entries);
                    cachedCategory = category;
                    loading = false;
                });
            } catch (Exception ex) {
                loading = false;
                plugin.getLogger().warning("Lider tablosu hesaplanamadi: " + ex.getMessage());
            }
        });
    }

    public List<Entry> getEntries() {
        return cached;
    }

    public Category getCachedCategory() {
        return cachedCategory;
    }

    public boolean isLoading() {
        return loading;
    }
}
