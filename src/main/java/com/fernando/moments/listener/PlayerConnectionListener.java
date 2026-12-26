package com.fernando.moments.listener;

import com.fernando.moments.FernandOMoments;
import com.fernando.moments.model.PlayerProfile;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

/** Giris/cikis olaylari: profil yukleme, ilk giris ve giris esikleri. */
public class PlayerConnectionListener implements Listener {

    private final FernandOMoments plugin;

    public PlayerConnectionListener(FernandOMoments plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        PlayerProfile profile = plugin.getProfiles().loadOnJoin(player);
        boolean firstJoin = profile.getJoins() == 1;

        // Moment tetiklemeleri bir tik geciktir (guvenli dunya durumu icin)
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (!player.isOnline()) {
                return;
            }
            if (firstJoin) {
                plugin.getMoments().handleFirstJoin(player);
            }
            plugin.getMoments().handleJoinMilestone(player);
            plugin.getAnniversaries().checkOnJoin(player);
        }, 20L);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        PlayerProfile profile = plugin.getProfiles().getIfCached(player.getUniqueId());
        if (profile != null) {
            profile.setLastSeen(System.currentTimeMillis());
            plugin.getStorage().saveProfileAsync(profile);
        }
        plugin.getProfiles().unload(player.getUniqueId());
    }
}
