package com.fernando.moments.listener;

import com.fernando.moments.FernandOMoments;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.inventory.ItemStack;

/** Item toplama olayi: ilk elmas/netherit ve item esikleri. */
public class ItemListener implements Listener {

    private final FernandOMoments plugin;

    public ItemListener(FernandOMoments plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        ItemStack stack = event.getItem().getItemStack();
        Material material = stack.getType();
        if (!isTracked(material)) {
            return;
        }
        int newAmount = countInInventory(player, material) + stack.getAmount();
        plugin.getMoments().handleItemPickup(player, material, newAmount);
    }

    private boolean isTracked(Material material) {
        if (material == Material.DIAMOND || material == Material.NETHERITE_INGOT) {
            return true;
        }
        var def = plugin.getMomentConfigs().get(com.fernando.moments.model.MomentType.ITEM_MILESTONE);
        return def != null && !def.getItemThresholds(material).isEmpty();
    }

    private int countInInventory(Player player, Material material) {
        int count = 0;
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && item.getType() == material) {
                count += item.getAmount();
            }
        }
        return count;
    }
}
