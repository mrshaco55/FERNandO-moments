package com.fernando.moments.gui;

import com.fernando.moments.FernandOMoments;
import com.fernando.moments.model.Moment;
import com.fernando.moments.model.PlayerProfile;
import com.fernando.moments.util.ItemBuilder;
import com.fernando.moments.util.TextUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Zaman cizelgesi GUI'si: oyuncunun momentlerini sayfali gosterir. */
public class TimelineGui implements Listener {

    public static final String TITLE_MARKER = "Zaman Cizelgesi";
    private static final int ITEMS_PER_PAGE = 45;

    private final FernandOMoments plugin;

    public TimelineGui(FernandOMoments plugin) {
        this.plugin = plugin;
    }

    public void open(Player player, int page) {
        openFor(player, plugin.getProfiles().get(player.getUniqueId()), page);
    }

    /** Baska bir oyuncunun zaman cizelgesini gosterir (admin). */
    public void openFor(Player viewer, PlayerProfile target) {
        openFor(viewer, target, 0);
    }

    public void openFor(Player viewer, PlayerProfile profile, int page) {
        List<Moment> moments = new ArrayList<>(profile.getMoments());
        // En yenisi en ustte
        moments.sort((a, b) -> Long.compare(b.getTimestamp(), a.getTimestamp()));

        int totalPages = Math.max(1, (moments.size() + ITEMS_PER_PAGE - 1) / ITEMS_PER_PAGE);
        page = Math.max(0, Math.min(page, totalPages - 1));

        String title = TextUtil.color(plugin.getMessages().get("gui.timeline.title",
                Map.of("page", String.valueOf(page + 1), "pages", String.valueOf(totalPages))));
        Inventory inventory = GuiUtil.create(title, 54);

        if (moments.isEmpty()) {
            inventory.setItem(22, new ItemBuilder(Material.BOOK)
                    .name(plugin.getMessages().get("gui.timeline.empty"))
                    .build());
        } else {
            int start = page * ITEMS_PER_PAGE;
            int end = Math.min(moments.size(), start + ITEMS_PER_PAGE);
            for (int i = start; i < end; i++) {
                inventory.setItem(i - start, buildMomentItem(moments.get(i)));
            }
        }

        if (page > 0) {
            inventory.setItem(45, GuiUtil.previousItem(plugin));
        }
        if (page < totalPages - 1) {
            inventory.setItem(53, GuiUtil.nextItem(plugin));
        }
        inventory.setItem(49, new ItemBuilder(Material.CLOCK)
                .name(plugin.getMessages().get("gui.timeline.info-name"))
                .lore(plugin.getMessages().getList("gui.timeline.info-lore",
                        Map.of("count", String.valueOf(moments.size()))))
                .build());
        GuiUtil.fillBorders(inventory, plugin);
        GuiUtil.open(viewer, inventory);
    }

    private ItemStack buildMomentItem(Moment moment) {
        Material icon = moment.getIcon() == null ? Material.PAPER : moment.getIcon();
        ItemBuilder builder = new ItemBuilder(icon)
                .name(moment.getDisplay())
                .loreLine("&8" + TextUtil.formatDateTime(moment.getTimestamp(), plugin.getConfigs().getZone()));
        if (moment.getDescription() != null && !moment.getDescription().isBlank()) {
            builder.loreLine("&7" + moment.getDescription());
        }
        if (moment.getValue() != null && !moment.getValue().isBlank()) {
            builder.loreLine("&f" + moment.getValue());
        }
        return builder.build();
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        String title = event.getView().getTitle();
        if (!title.contains(TITLE_MARKER)) {
            return;
        }
        event.setCancelled(true);
        if (event.getClickedInventory() != event.getView().getTopInventory()) {
            return;
        }
        int slot = event.getSlot();
        if (slot == 45) {
            open(player, currentPage(title) - 1);
        } else if (slot == 53) {
            open(player, currentPage(title) + 1);
        }
    }

    /** Basliktan mevcut sayfayi cikarir. */
    private int currentPage(String title) {
        // Baslik "... (1/5)" formatinda biter
        int open = title.lastIndexOf('(');
        int slash = title.lastIndexOf('/');
        if (open >= 0 && slash > open) {
            try {
                return Integer.parseInt(title.substring(open + 1, slash).trim()) - 1;
            } catch (NumberFormatException ignored) {
            }
        }
        return 0;
    }
}
