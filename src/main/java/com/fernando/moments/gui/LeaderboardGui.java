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
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Map;

/** Liderlik tablosu GUI'si. */
public class LeaderboardGui implements Listener {

    public static final String TITLE_MARKER = "Liderlik Tablosu";

    private final FernandOMoments plugin;

    public LeaderboardGui(FernandOMoments plugin) {
        this.plugin = plugin;
    }

    public void open(Player player, LeaderboardManager.Category category) {
        LeaderboardManager boards = plugin.getLeaderboards();
        if (boards.getCachedCategory() != category || boards.getEntries().isEmpty()) {
            boards.refresh(category);
        }

        String title = TextUtil.color(plugin.getMessages().get("gui.leaderboard.title",
                Map.of("category", category.getDisplayName())));
        Inventory inventory = GuiUtil.create(title, 54);

        List<LeaderboardManager.Entry> entries = boards.getEntries();
        if (boards.isLoading() || entries.isEmpty()) {
            inventory.setItem(22, new ItemBuilder(Material.MAP)
                    .name(plugin.getMessages().get("gui.leaderboard.loading"))
                    .build());
        } else {
            Material[] medals = {Material.GOLD_BLOCK, Material.IRON_BLOCK, Material.BRICKS};
            int slot = 10;
            int rank = 1;
            for (LeaderboardManager.Entry entry : entries) {
                if (slot > 43 || rank > 27) {
                    break;
                }
                if (slot % 9 == 0 || slot % 9 == 8) {
                    slot++;
                    continue;
                }
                Material icon = rank <= 3 ? medals[rank - 1] : Material.PLAYER_HEAD;
                Map<String, String> placeholders = Map.of(
                        "rank", String.valueOf(rank),
                        "player", entry.name(),
                        "value", String.valueOf(entry.value()));
                ItemBuilder builder = new ItemBuilder(icon)
                        .name(plugin.getMessages().get("gui.leaderboard.entry-name", placeholders))
                        .lore(plugin.getMessages().getList("gui.leaderboard.entry-lore", placeholders));
                if (icon == Material.PLAYER_HEAD) {
                    builder.skullOwner(entry.name());
                }
                inventory.setItem(slot, builder.build());
                slot++;
                rank++;
            }
        }

        // Kategori secici (alt orta)
        inventory.setItem(49, new ItemBuilder(Material.COMPASS)
                .name(plugin.getMessages().get("gui.leaderboard.category-name",
                        Map.of("category", category.getDisplayName())))
                .lore(plugin.getMessages().getList("gui.leaderboard.category-lore"))
                .build());
        inventory.setItem(45, GuiUtil.backItem(plugin));
        GuiUtil.fillBorders(inventory, plugin);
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
        int slot = event.getSlot();
        if (slot == 45) {
            plugin.getMainMenu().open(player);
        } else if (slot == 49) {
            // Sonraki kategoriye gec
            LeaderboardManager.Category current = plugin.getLeaderboards().getCachedCategory();
            LeaderboardManager.Category[] values = LeaderboardManager.Category.values();
            LeaderboardManager.Category next = values[(current.ordinal() + 1) % values.length];
            open(player, next);
        }
    }
}
