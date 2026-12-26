package com.fernando.moments.manager;

import com.fernando.moments.FernandOMoments;
import com.fernando.moments.model.PlayerProfile;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Oyuncu profillerinin onbellege alinmasi ve yasam dongusu. */
public class ProfileManager {

    private final FernandOMoments plugin;
    private final Map<UUID, PlayerProfile> cache = new ConcurrentHashMap<>();

    public ProfileManager(FernandOMoments plugin) {
        this.plugin = plugin;
    }

    /** Oyuncu girisinde profili yukler/gunceller. */
    public PlayerProfile loadOnJoin(Player player) {
        PlayerProfile profile = plugin.getStorage().loadProfile(player.getUniqueId());
        profile.setName(player.getName());
        long now = System.currentTimeMillis();
        if (profile.getFirstJoin() <= 0) {
            profile.setFirstJoin(now);
        }
        profile.setJoins(profile.getJoins() + 1);
        profile.setLastJoin(now);
        profile.setLastSeen(now);
        cache.put(player.getUniqueId(), profile);
        plugin.getStorage().saveProfileAsync(profile);
        return profile;
    }

    /** Oncelikle onbellege bakar, yoksa diskten yukler. */
    public PlayerProfile get(UUID uuid) {
        PlayerProfile profile = cache.get(uuid);
        if (profile == null) {
            profile = plugin.getStorage().loadProfile(uuid);
            cache.put(uuid, profile);
        }
        return profile;
    }

    public PlayerProfile getIfCached(UUID uuid) {
        return cache.get(uuid);
    }

    public void unload(UUID uuid) {
        cache.remove(uuid);
    }

    public Collection<PlayerProfile> getCached() {
        return cache.values();
    }

    /** Isimle profil arar (once onbellek, sonra disk). */
    public PlayerProfile findByName(String name) {
        for (PlayerProfile profile : cache.values()) {
            if (name.equalsIgnoreCase(profile.getName())) {
                return profile;
            }
        }
        for (PlayerProfile profile : plugin.getStorage().loadAllProfiles()) {
            if (name.equalsIgnoreCase(profile.getName())) {
                return profile;
            }
        }
        return null;
    }

    /** Tum onbellegi senkron kaydeder (kapanista). */
    public void saveAll() {
        for (PlayerProfile profile : cache.values()) {
            plugin.getStorage().saveProfileSync(profile);
        }
    }

    public void addPlaytime(Player player, long seconds) {
        PlayerProfile profile = cache.get(player.getUniqueId());
        if (profile != null) {
            profile.setPlaytimeSeconds(profile.getPlaytimeSeconds() + seconds);
        }
    }
}
