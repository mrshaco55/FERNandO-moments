package com.fernando.moments.listener;

import com.fernando.moments.FernandOMoments;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

/** Olum ve oyuncu oldurme olaylari. */
public class CombatListener implements Listener {

    private final FernandOMoments plugin;

    public CombatListener(FernandOMoments plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        plugin.getMoments().handleDeath(victim);

        Player killer = victim.getKiller();
        if (killer != null && !killer.getUniqueId().equals(victim.getUniqueId())) {
            plugin.getMoments().handleKill(killer);
        }
    }
}
