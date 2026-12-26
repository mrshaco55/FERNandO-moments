package com.fernando.moments.gui;

import com.fernando.moments.FernandOMoments;
import com.fernando.moments.model.TimeCapsule;
import com.fernando.moments.util.ItemBuilder;
import com.fernando.moments.util.TextUtil;
import com.fernando.moments.util.TimeUtil;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Zaman kapsulu GUI'si. */
public class CapsuleGui implements Listener {

    public static final String TITLE_MARKER = "Zaman Kapsullerin";

    private final FernandOMoments plugin;
    /** Acik GUI'deki slot -> kapsul id eslemesi (oyuncu bazli). */
    private final Map<String, Map<Integer, String>> openViews = new HashMap<>();

    public CapsuleGui(FernandOMoments plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        List<TimeCapsule> capsules = plugin.getCapsules().getByOwner(player.getUniqueId());
        String title = TextUtil.color(plugin.getMessages().get("gui.capsule.title"));
        Inventory inventory = GuiUtil.create(title, 27);
        Map<Integer, String> slotMap = new HashMap<>();

        if (capsules.isEmpty()) {
            inventory.setItem(13, new ItemBuilder(Material.ENDER_CHEST)
                    .name(plugin.getMessages().get("gui.capsule.empty"))
                    .build());
        } else {
            int slot = 10;
            for (TimeCapsule capsule : capsules) {
                if (slot > 16) {
                    break;
                }
                inventory.setItem(slot, buildCapsuleItem(capsule));
                slotMap.put(slot, capsule.getId());
                slot++;
            }
        }

        inventory.setItem(22, new ItemBuilder(Material.ANVIL)
                .name(plugin.getMessages().get("gui.capsule.create-name"))
                .lore(plugin.getMessages().getList("gui.capsule.create-lore"))
                .build());
        inventory.setItem(4, GuiUtil.backItem(plugin));

        GuiUtil.fill(inventory, plugin);
        openViews.put(player.getName(), slotMap);
        GuiUtil.open(player, inventory);
    }

    private ItemStack buildCapsuleItem(TimeCapsule capsule) {
        long remaining = capsule.getOpenAt() - System.currentTimeMillis();
        Map<String, String> placeholders = Map.of(
                "id", capsule.getId().substring(0, Math.min(4, capsule.getId().length())),
                "message", capsule.getMessage() == null ? "-" : capsule.getMessage(),
                "date", TextUtil.formatDateTime(capsule.getOpenAt(), plugin.getConfigs().getZone()),
                "remaining", remaining > 0 ? TimeUtil.formatRemaining(remaining) : "Hazir!",
                "items", String.valueOf(capsule.getItems().size()));
        boolean ready = remaining <= 0;
        return new ItemBuilder(ready ? Material.ENDER_CHEST : Material.CHEST)
                .name(plugin.getMessages().get("gui.capsule.item-name", placeholders))
                .lore(plugin.getMessages().getList("gui.capsule.item-lore", placeholders))
                .glow(ready)
                .build();
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        if (!event.getView().getTitle().contains(TITLE_MARKER)) {
            return;
        }
        event.setCancelled(true);
        if (event.getClickedInventory() != event.getView().getTopInventory()) {
            return;
        }
        int slot = event.getSlot();

        if (slot == 4) {
            player.closeInventory();
            return;
        }
        if (slot == 22) {
            player.closeInventory();
            plugin.getMessages().send(player, "capsule.usage-create");
            return;
        }

        Map<Integer, String> slotMap = openViews.get(player.getName());
        if (slotMap == null || !slotMap.containsKey(slot)) {
            return;
        }
        TimeCapsule capsule = plugin.getCapsules().get(slotMap.get(slot));
        if (capsule == null) {
            return;
        }

        if (event.isShiftClick()) {
            // Sil: esyalari geri ver
            List<ItemStack> items = plugin.getCapsules().delete(capsule);
            giveItems(player, items);
            player.closeInventory();
            plugin.getMessages().send(player, "capsule.opened");
            return;
        }

        long remaining = capsule.getOpenAt() - System.currentTimeMillis();
        if (remaining > 0) {
            plugin.getMessages().send(player, "capsule.locked",
                    Map.of("remaining", TimeUtil.formatRemaining(remaining)));
            player.playSound(player.getLocation(), Sound.BLOCK_CHEST_LOCKED, 1f, 1f);
            return;
        }

        // Ac: esyalari ver, momenti tetikle
        List<ItemStack> items = plugin.getCapsules().open(capsule);
        giveItems(player, items);
        player.closeInventory();
        plugin.getMoments().handleCapsuleOpened(player, capsule);
        plugin.getMessages().send(player, "capsule.opened",
                Map.of("message", capsule.getMessage() == null ? "" : capsule.getMessage()));
    }

    private void giveItems(Player player, List<ItemStack> items) {
        for (ItemStack item : items) {
            Map<Integer, ItemStack> leftover = player.getInventory().addItem(item);
            for (ItemStack rest : leftover.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), rest);
            }
        }
    }
}
