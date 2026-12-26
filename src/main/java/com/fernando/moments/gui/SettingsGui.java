package com.fernando.moments.gui;

import com.fernando.moments.FernandOMoments;
import com.fernando.moments.model.PlayerProfile;
import com.fernando.moments.util.ItemBuilder;
import com.fernando.moments.util.TextUtil;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;

import java.util.Map;

/** Oyuncu kutlama ayarlari GUI'si. */
public class SettingsGui implements Listener {

    public static final String TITLE_MARKER = "Moments Ayarlari";

    private final FernandOMoments plugin;

    public SettingsGui(FernandOMoments plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        PlayerProfile profile = plugin.getProfiles().get(player.getUniqueId());
        String title = TextUtil.color(plugin.getMessages().get("gui.settings.title"));
        Inventory inventory = GuiUtil.create(title, 27);

        inventory.setItem(10, toggleItem("gui.settings.celebrations",
                profile.isCelebrationsEnabled(), Material.FIREWORK_ROCKET));
        inventory.setItem(12, toggleItem("gui.settings.sounds",
                profile.isSoundsEnabled(), Material.NOTE_BLOCK));
        inventory.setItem(14, toggleItem("gui.settings.broadcasts",
                profile.isBroadcastsEnabled(), Material.BOOK));
        inventory.setItem(16, toggleItem("gui.settings.anniversaries",
                profile.isAnniversaryNotificationsEnabled(), Material.CAKE));
        inventory.setItem(4, GuiUtil.backItem(plugin));

        GuiUtil.fill(inventory, plugin);
        GuiUtil.open(player, inventory);
    }

    private org.bukkit.inventory.ItemStack toggleItem(String key, boolean state, Material icon) {
        String stateText = plugin.getMessages().get(state ? "gui.settings.on" : "gui.settings.off");
        return new ItemBuilder(icon)
                .name(plugin.getMessages().get(key + ".name"))
                .lore(plugin.getMessages().getList(key + ".lore", Map.of("state", stateText)))
                .glow(state)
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
        PlayerProfile profile = plugin.getProfiles().get(player.getUniqueId());
        switch (event.getSlot()) {
            case 4 -> player.closeInventory();
            case 10 -> {
                profile.setCelebrationsEnabled(!profile.isCelebrationsEnabled());
                notify(player, "Kutlamalar", profile.isCelebrationsEnabled());
                open(player);
            }
            case 12 -> {
                profile.setSoundsEnabled(!profile.isSoundsEnabled());
                notify(player, "Sesler", profile.isSoundsEnabled());
                open(player);
            }
            case 14 -> {
                profile.setBroadcastsEnabled(!profile.isBroadcastsEnabled());
                notify(player, "Duyurular", profile.isBroadcastsEnabled());
                open(player);
            }
            case 16 -> {
                profile.setAnniversaryNotificationsEnabled(!profile.isAnniversaryNotificationsEnabled());
                notify(player, "Yil Donumu Bildirimleri", profile.isAnniversaryNotificationsEnabled());
                open(player);
            }
            default -> {
            }
        }
        plugin.getStorage().saveProfileAsync(profile);
    }

    private void notify(Player player, String setting, boolean state) {
        plugin.getMessages().send(player, state ? "settings.toggled-on" : "settings.toggled-off",
                Map.of("setting", setting));
        player.playSound(player.getLocation(),
                state ? Sound.BLOCK_NOTE_BLOCK_PLING : Sound.BLOCK_NOTE_BLOCK_BASS, 1f, 1f);
    }
}
