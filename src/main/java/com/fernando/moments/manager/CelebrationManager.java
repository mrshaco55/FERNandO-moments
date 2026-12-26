package com.fernando.moments.manager;

import com.fernando.moments.FernandOMoments;
import com.fernando.moments.config.ConfigManager;
import com.fernando.moments.model.MomentDefinition;
import com.fernando.moments.model.PlayerProfile;
import com.fernando.moments.util.TextUtil;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Sound;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/** Kutlama efektleri: title, action bar, ses, havai fisek, duyuru, odul. */
public class CelebrationManager {

    private final FernandOMoments plugin;
    private final Random random = new Random();

    public CelebrationManager(FernandOMoments plugin) {
        this.plugin = plugin;
    }

    /** Standart placeholder seti. */
    public Map<String, String> basePlaceholders(Player player, String value) {
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("player", player.getName());
        placeholders.put("value", value == null ? "" : value);
        placeholders.put("date", TextUtil.formatDate(System.currentTimeMillis(), plugin.getConfigs().getZone()));
        placeholders.put("server", Bukkit.getName());
        return placeholders;
    }

    /** Bir moment tanimina gore tum kutlamayi uygular. */
    public void celebrate(Player player, PlayerProfile profile, MomentDefinition def,
                          String value, Map<String, String> extra) {
        Map<String, String> placeholders = basePlaceholders(player, value);
        if (extra != null) {
            placeholders.putAll(extra);
        }
        ConfigManager cfg = plugin.getConfigs();
        boolean bypass = player.hasPermission("moments.bypass");

        if (!bypass && profile.isCelebrationsEnabled()) {
            if (cfg.isTitleEnabled() && !isBlank(def.getTitle())) {
                player.sendTitle(
                        TextUtil.color(TextUtil.apply(def.getTitle(), placeholders)),
                        TextUtil.color(TextUtil.apply(def.getSubtitle(), placeholders)),
                        cfg.getTitleFadeIn(), cfg.getTitleStay(), cfg.getTitleFadeOut());
            }
            if (cfg.isActionBarEnabled() && !isBlank(def.getDisplay())) {
                String bar = plugin.getMessages().get("celebration.action-bar",
                        Map.of("moment", TextUtil.color(TextUtil.apply(def.getDisplay(), placeholders))));
                sendActionBar(player, bar, cfg.getActionBarDuration());
            }
            if (cfg.isSoundEnabled() && profile.isSoundsEnabled() && def.getSound() != null) {
                player.playSound(player.getLocation(), def.getSound(), cfg.getSoundVolume(), cfg.getSoundPitch());
            }
            if (cfg.isFireworkEnabled() && def.isFirework()) {
                for (int i = 0; i < cfg.getFireworkCount(); i++) {
                    launchFirework(player);
                }
            }
        }

        if (cfg.isBroadcastEnabled() && profile.isBroadcastsEnabled() && !isBlank(def.getBroadcast())) {
            String message = TextUtil.color(TextUtil.apply(def.getBroadcast(), placeholders));
            if (cfg.isBroadcastWorldOnly()) {
                for (Player online : player.getWorld().getPlayers()) {
                    online.sendMessage(message);
                }
            } else {
                Bukkit.broadcastMessage(message);
            }
        }

        giveRewards(player, def, placeholders);
    }

    private void giveRewards(Player player, MomentDefinition def, Map<String, String> placeholders) {
        for (ItemStack item : def.getRewardItems()) {
            Map<Integer, ItemStack> leftover = player.getInventory().addItem(item.clone());
            for (ItemStack rest : leftover.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), rest);
            }
        }
        for (String command : def.getRewardCommands()) {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), TextUtil.apply(command, placeholders));
        }
    }

    /** Action bar mesajini sure boyunca gonderir. */
    public void sendActionBar(Player player, String text, int seconds) {
        new BukkitRunnable() {
            int left = Math.max(1, seconds) * 20;

            @Override
            public void run() {
                if (!player.isOnline() || left <= 0) {
                    cancel();
                    return;
                }
                player.spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacyText(text));
                left -= 20;
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    /** Oyuncunun ustunde rastgele renkli havai fisek patlatir. */
    public void launchFirework(Player player) {
        Firework firework = player.getWorld().spawn(player.getLocation().add(0, 1, 0), Firework.class);
        FireworkMeta meta = firework.getFireworkMeta();
        FireworkEffect.Type[] types = FireworkEffect.Type.values();
        Color c1 = Color.fromRGB(random.nextInt(256), random.nextInt(256), random.nextInt(256));
        Color c2 = Color.fromRGB(random.nextInt(256), random.nextInt(256), random.nextInt(256));
        meta.addEffect(FireworkEffect.builder()
                .with(types[random.nextInt(types.length)])
                .withColor(c1, c2)
                .trail(random.nextBoolean())
                .flicker(random.nextBoolean())
                .build());
        meta.setPower(plugin.getConfigs().getFireworkPower());
        firework.setFireworkMeta(meta);
    }

    /** Basit kutlama (yil donumu, kapsul gibi ozel durumlar icin). */
    public void simpleCelebrate(Player player, String title, String subtitle, Sound sound, boolean firework) {
        ConfigManager cfg = plugin.getConfigs();
        if (player.hasPermission("moments.bypass")) {
            return;
        }
        if (cfg.isTitleEnabled() && !isBlank(title)) {
            player.sendTitle(TextUtil.color(title), TextUtil.color(subtitle),
                    cfg.getTitleFadeIn(), cfg.getTitleStay(), cfg.getTitleFadeOut());
        }
        if (cfg.isSoundEnabled() && sound != null) {
            player.playSound(player.getLocation(), sound, cfg.getSoundVolume(), cfg.getSoundPitch());
        }
        if (firework && cfg.isFireworkEnabled()) {
            launchFirework(player);
        }
    }

    private boolean isBlank(String text) {
        return text == null || text.isBlank();
    }
}

