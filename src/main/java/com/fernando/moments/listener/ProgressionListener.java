package com.fernando.moments.listener;

import com.fernando.moments.FernandOMoments;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerLevelChangeEvent;
import org.bukkit.event.player.PlayerAdvancementDoneEvent;

/** Seviye degisimi ve advancement olaylari. */
public class ProgressionListener implements Listener {

    private final FernandOMoments plugin;

    public ProgressionListener(FernandOMoments plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onLevelChange(PlayerLevelChangeEvent event) {
        Player player = event.getPlayer();
        int oldLevel = event.getOldLevel();
        int newLevel = event.getNewLevel();
        if (newLevel > oldLevel) {
            plugin.getMoments().handleLevel(player, oldLevel, newLevel);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onAdvancement(PlayerAdvancementDoneEvent event) {
        String key = event.getAdvancement().getKey().getKey();
        // Tarif (recipe) advancement'lari moment sayilmaz
        if (key.startsWith("recipes/")) {
            return;
        }
        plugin.getMoments().handleAdvancement(event.getPlayer(), key);
    }
}
