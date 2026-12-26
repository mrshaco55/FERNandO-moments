package com.fernando.moments.storage;

import com.fernando.moments.FernandOMoments;
import com.fernando.moments.model.PlayerProfile;
import com.fernando.moments.model.TimeCapsule;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * YAML dosya tabanli veri katmani.
 * Oyuncu profilleri: plugins/FernandOMoments/players/&lt;uuid&gt;.yml
 * Kapsuller:        plugins/FernandOMoments/capsules.yml
 * Yazma islemleri tek is parcacli arka plan executor'unda yapilir.
 */
public class StorageManager {

    private final FernandOMoments plugin;
    private final File playerDir;
    private final File capsuleFile;
    private final ExecutorService io = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "FernandOMoments-IO");
        thread.setDaemon(true);
        return thread;
    });

    public StorageManager(FernandOMoments plugin) {
        this.plugin = plugin;
        this.playerDir = new File(plugin.getDataFolder(), "players");
        this.capsuleFile = new File(plugin.getDataFolder(), "capsules.yml");
        if (!playerDir.exists()) {
            playerDir.mkdirs();
        }
    }

    public File getPlayerFile(UUID uuid) {
        return new File(playerDir, uuid + ".yml");
    }

    public PlayerProfile loadProfile(UUID uuid) {
        File file = getPlayerFile(uuid);
        if (!file.exists()) {
            return new PlayerProfile(uuid);
        }
        try {
            return PlayerProfile.deserialize(uuid, YamlConfiguration.loadConfiguration(file));
        } catch (Exception ex) {
            plugin.getLogger().warning("Profil yuklenemedi: " + uuid + " -> " + ex.getMessage());
            return new PlayerProfile(uuid);
        }
    }

    public void saveProfileAsync(PlayerProfile profile) {
        io.submit(() -> writeProfile(profile));
    }

    public void saveProfileSync(PlayerProfile profile) {
        writeProfile(profile);
    }

    private synchronized void writeProfile(PlayerProfile profile) {
        try {
            profile.serialize().save(getPlayerFile(profile.getUuid()));
        } catch (IOException ex) {
            plugin.getLogger().severe("Profil kaydedilemedi: " + profile.getUuid() + " -> " + ex.getMessage());
        }
    }

    /** Tum oyuncu dosyalarini okur (async gorevlerde kullanilmali). */
    public List<PlayerProfile> loadAllProfiles() {
        List<PlayerProfile> out = new ArrayList<>();
        File[] files = playerDir.listFiles((dir, name) -> name.endsWith(".yml"));
        if (files == null) {
            return out;
        }
        for (File file : files) {
            String base = file.getName().substring(0, file.getName().length() - 4);
            try {
                UUID uuid = UUID.fromString(base);
                out.add(PlayerProfile.deserialize(uuid, YamlConfiguration.loadConfiguration(file)));
            } catch (Exception ignored) {
                // Bozuk dosyalari sessizce atla
            }
        }
        return out;
    }

    public Map<String, TimeCapsule> loadCapsules() {
        Map<String, TimeCapsule> map = new LinkedHashMap<>();
        if (!capsuleFile.exists()) {
            return map;
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(capsuleFile);
        ConfigurationSection section = yaml.getConfigurationSection("capsules");
        if (section != null) {
            for (String id : section.getKeys(false)) {
                TimeCapsule capsule = TimeCapsule.deserialize(id, section.getConfigurationSection(id));
                if (capsule != null) {
                    map.put(id, capsule);
                }
            }
        }
        return map;
    }

    public void saveCapsulesAsync(Map<String, TimeCapsule> capsules) {
        io.submit(() -> writeCapsules(capsules));
    }

    public void saveCapsulesSync(Map<String, TimeCapsule> capsules) {
        writeCapsules(capsules);
    }

    private synchronized void writeCapsules(Map<String, TimeCapsule> capsules) {
        try {
            YamlConfiguration yaml = new YamlConfiguration();
            ConfigurationSection section = yaml.createSection("capsules");
            for (TimeCapsule capsule : capsules.values()) {
                capsule.serialize(section);
            }
            yaml.save(capsuleFile);
        } catch (IOException ex) {
            plugin.getLogger().severe("Kapsuller kaydedilemedi: " + ex.getMessage());
        }
    }

    public void shutdown() {
        io.shutdown();
        try {
            if (!io.awaitTermination(5, TimeUnit.SECONDS)) {
                io.shutdownNow();
            }
        } catch (InterruptedException ex) {
            io.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
