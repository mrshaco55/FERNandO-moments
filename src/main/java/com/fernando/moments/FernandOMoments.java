package com.fernando.moments;

import com.fernando.moments.command.CapsuleCommand;
import com.fernando.moments.command.MomentsCommand;
import com.fernando.moments.command.TimelineCommand;
import com.fernando.moments.config.ConfigManager;
import com.fernando.moments.config.MessagesManager;
import com.fernando.moments.config.MomentConfigManager;
import com.fernando.moments.gui.CapsuleGui;
import com.fernando.moments.gui.LeaderboardGui;
import com.fernando.moments.gui.MainMenuGui;
import com.fernando.moments.gui.SettingsGui;
import com.fernando.moments.gui.TimelineGui;
import com.fernando.moments.listener.CombatListener;
import com.fernando.moments.listener.ItemListener;
import com.fernando.moments.listener.PlayerConnectionListener;
import com.fernando.moments.listener.ProgressionListener;
import com.fernando.moments.manager.AnniversaryManager;
import com.fernando.moments.manager.CapsuleManager;
import com.fernando.moments.manager.CelebrationManager;
import com.fernando.moments.manager.LeaderboardManager;
import com.fernando.moments.manager.MomentManager;
import com.fernando.moments.manager.ProfileManager;
import com.fernando.moments.model.PlayerProfile;
import com.fernando.moments.storage.StorageManager;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.time.LocalDateTime;

/**
 * FernandO Moments - Sunucunun canli hafizasi.
 * Anlari yakalar, kutlar ve asla unutturmaz.
 */
public class FernandOMoments extends JavaPlugin {

    private ConfigManager configs;
    private MessagesManager messages;
    private MomentConfigManager momentConfigs;
    private StorageManager storage;
    private ProfileManager profiles;
    private CelebrationManager celebrations;
    private MomentManager moments;
    private AnniversaryManager anniversaries;
    private CapsuleManager capsules;
    private LeaderboardManager leaderboards;

    private TimelineGui timelineGui;
    private CapsuleGui capsuleGui;
    private LeaderboardGui leaderboardGui;
    private SettingsGui settingsGui;
    private MainMenuGui mainMenu;

    @Override
    public void onEnable() {
        // 1) Varsayilan dosyalari olustur
        saveDefaultConfig();
        saveResourceIfAbsent("messages.yml");
        saveResourceIfAbsent("moments.yml");

        // 2) Yapilandirma katmani
        configs = new ConfigManager(this);
        configs.load();
        messages = new MessagesManager(this);
        messages.load();
        momentConfigs = new MomentConfigManager(this);
        momentConfigs.load();

        // 3) Veri ve manager katmani
        storage = new StorageManager(this);
        profiles = new ProfileManager(this);
        celebrations = new CelebrationManager(this);
        moments = new MomentManager(this);
        anniversaries = new AnniversaryManager(this);
        capsules = new CapsuleManager(this);
        capsules.load();
        leaderboards = new LeaderboardManager(this);

        // 4) GUI'ler
        timelineGui = new TimelineGui(this);
        capsuleGui = new CapsuleGui(this);
        leaderboardGui = new LeaderboardGui(this);
        settingsGui = new SettingsGui(this);
        mainMenu = new MainMenuGui(this);

        // 5) Komutlar
        registerCommand("moments", new MomentsCommand(this));
        registerCommand("timeline", new TimelineCommand(this));
        registerCommand("capsule", new CapsuleCommand(this));

        // 6) Dinleyiciler
        getServer().getPluginManager().registerEvents(new PlayerConnectionListener(this), this);
        getServer().getPluginManager().registerEvents(new CombatListener(this), this);
        getServer().getPluginManager().registerEvents(new ProgressionListener(this), this);
        getServer().getPluginManager().registerEvents(new ItemListener(this), this);
        getServer().getPluginManager().registerEvents(new GuiListener(), this);

        // 7) Plugin acikken cevrimici olan oyuncularin profillerini onbellege al
        for (Player player : getServer().getOnlinePlayers()) {
            profiles.get(player.getUniqueId());
        }

        // 8) Zamanlanmis gorevler
        startTasks();

        // 9) Lider tablosunu ilk kez hesapla
        if (configs.isLeaderboardEnabled()) {
            leaderboards.refresh(LeaderboardManager.Category.MOMENTS);
        }

        getLogger().info("FernandO Moments aktif! Anlar yakalaniyor... ✦");
    }

    @Override
    public void onDisable() {
        // Once tum profilleri, sonra kapsulleri senkron kaydet
        if (profiles != null) {
            profiles.saveAll();
        }
        if (capsules != null) {
            capsules.save();
        }
        if (storage != null) {
            storage.shutdown();
        }
        getLogger().info("FernandO Moments kapatildi. Tum veriler kaydedildi.");
    }

    private void saveResourceIfAbsent(String name) {
        File file = new File(getDataFolder(), name);
        if (!file.exists()) {
            saveResource(name, false);
        }
    }

    private void registerCommand(String name, org.bukkit.command.TabExecutor executor) {
        PluginCommand command = getCommand(name);
        if (command == null) {
            getLogger().warning("Komut bulunamadi: " + name);
            return;
        }
        command.setExecutor(executor);
        command.setTabCompleter(executor);
    }


    private void startTasks() {
        // Oynama suresi takibi + kilometre tasi kontrolu
        int trackSeconds = Math.max(5, configs.getPlaytimeTrackInterval());
        getServer().getScheduler().runTaskTimer(this, () -> {
            for (Player player : getServer().getOnlinePlayers()) {
                PlayerProfile profile = profiles.getIfCached(player.getUniqueId());
                if (profile == null) {
                    continue;
                }
                long oldSeconds = profile.getPlaytimeSeconds();
                profiles.addPlaytime(player, trackSeconds);
                profile.setLastSeen(System.currentTimeMillis());
                moments.handlePlaytime(player, oldSeconds, oldSeconds + trackSeconds);
            }
        }, trackSeconds * 20L, trackSeconds * 20L);

        // Otomatik kaydetme
        int autoSave = Math.max(10, configs.getAutoSaveSeconds());
        getServer().getScheduler().runTaskTimer(this, () -> {
            for (PlayerProfile profile : profiles.getCached()) {
                storage.saveProfileAsync(profile);
            }
        }, autoSave * 20L, autoSave * 20L);

        // Zaman kapsulu sure dolumu kontrolu (dakikada bir)
        if (configs.isCapsuleEnabled()) {
            getServer().getScheduler().runTaskTimer(this, capsules::checkExpired, 1200L, 1200L);
        }

        // Yil donumu kontrolu: yapilandirilan saatten sonra her aralikta calisir,
        // gunluk bayrak sayesinde her oyuncu icin gunde en fazla bir kez duyurulur.
        int anniversaryMinutes = Math.max(5, configs.getAnniversaryCheckInterval());
        getServer().getScheduler().runTaskTimer(this, () -> {
            if (!configs.isAnniversaryEnabled()) {
                return;
            }
            LocalDateTime now = LocalDateTime.now(configs.getZone());
            if (now.getHour() >= configs.getAnniversaryHour()) {
                anniversaries.dailyBroadcast();
            }
        }, anniversaryMinutes * 60L * 20L, anniversaryMinutes * 60L * 20L);

        // Lider tablosu yenileme
        if (configs.isLeaderboardEnabled()) {
            int refreshMinutes = Math.max(1, configs.getLeaderboardRefreshMinutes());
            getServer().getScheduler().runTaskTimer(this,
                    () -> leaderboards.refresh(leaderboards.getCachedCategory()),
                    refreshMinutes * 60L * 20L, refreshMinutes * 60L * 20L);
        }
    }

    /** Tum yapilandirmalari ve mesajlari yeniden yukler. */
    public void reloadAll() {
        reloadConfig();
        configs.load();
        messages.load();
        momentConfigs.load();
    }

    /** GUI tiklama olaylarini ilgili GUI siniflarina dagitir. */
    private class GuiListener implements Listener {

        @EventHandler
        public void onClick(InventoryClickEvent event) {
            timelineGui.onClick(event);
            capsuleGui.onClick(event);
            leaderboardGui.onClick(event);
            settingsGui.onClick(event);
            mainMenu.onClick(event);
        }

        @EventHandler
        public void onDrag(InventoryDragEvent event) {
            String title = event.getView().getTitle();
            if (title.contains(TimelineGui.TITLE_MARKER)
                    || title.contains(CapsuleGui.TITLE_MARKER)
                    || title.contains(LeaderboardGui.TITLE_MARKER)
                    || title.contains(SettingsGui.TITLE_MARKER)
                    || title.contains(MainMenuGui.TITLE_MARKER)) {
                event.setCancelled(true);
            }
        }
    }

    // ----------------------------------------------------------
    //  Getter'lar
    // ----------------------------------------------------------

    public ConfigManager getConfigs() {
        return configs;
    }

    public MessagesManager getMessages() {
        return messages;
    }

    public MomentConfigManager getMomentConfigs() {
        return momentConfigs;
    }

    public StorageManager getStorage() {
        return storage;
    }

    public ProfileManager getProfiles() {
        return profiles;
    }

    public CelebrationManager getCelebrations() {
        return celebrations;
    }

    public MomentManager getMoments() {
        return moments;
    }

    public AnniversaryManager getAnniversaries() {
        return anniversaries;
    }

    public CapsuleManager getCapsules() {
        return capsules;
    }

    public LeaderboardManager getLeaderboards() {
        return leaderboards;
    }

    public TimelineGui getTimelineGui() {
        return timelineGui;
    }

    public CapsuleGui getCapsuleGui() {
        return capsuleGui;
    }

    public LeaderboardGui getLeaderboardGui() {
        return leaderboardGui;
    }

    public SettingsGui getSettingsGui() {
        return settingsGui;
    }

    public MainMenuGui getMainMenu() {
        return mainMenu;
    }
}
