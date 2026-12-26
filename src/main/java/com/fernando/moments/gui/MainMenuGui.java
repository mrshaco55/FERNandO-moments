package com.fernando.moments.gui;

import com.fernando.moments.FernandOMoments;
import com.fernando.moments.manager.LeaderboardManager;
import com.fernando.moments.util.ItemBuilder;
import com.fernando.moments.util.TextUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;

/** /moments ana menu GUI'si. */
public class MainMenuGui implements Listener {

    public static final String TITLE_MARKER = "Ana Menu";

    private final FernandOMoments plugin;

    public MainMenuGui(FernandOMoments plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        String title = TextUtil.color(plugin.getMessages().get("gui.main.title"));
        Inventory inventory = GuiUtil.create(title, 27);

        inventory.setItem(10, new ItemBuilder(Material.CLOCK)
                .name(plugin.getMessages().get("gui.main.timeline.name"))
                .lore(plugin.getMessages().getList("gui.main.timeline.lore"))
                .build());
        inventory.setItem(12, new ItemBuilder(Material.ENDER_CHEST)
                .name(plugin.getMessages().get("gui.main.capsule.name"))
                .lore(plugin.getMessages().getList("gui.main.capsule.lore"))
                .build());
        inventory.setItem(14, new ItemBuilder(Material.GOLD_BLOCK)
                .name(plugin.getMessages().get("gui.main.leaderboard.name"))
                .lore(plugin.getMessages().getList("gui.main.leaderboard.lore"))
                .build());
        inventory.setItem(16, new ItemBuilder(Material.COMPARATOR)
                .name(plugin.getMessages().get("gui.main.settings.name"))
                .lore(plugin.getMessages().getList("gui.main.settings.lore"))
                .build());

        GuiUtil.fill(inventory, plugin);
        GuiUtil.open(player, inventory);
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
        switch (event.getSlot()) {
            case 10 -> plugin.getTimelineGui().open(player, 0);
            case 12 -> plugin.getCapsuleGui().open(player);
            case 14 -> plugin.getLeaderboardGui().open(player, LeaderboardManager.Category.MOMENTS);
            case 16 -> plugin.getSettingsGui().open(player);
            default -> {
            }
        }
    }
}
