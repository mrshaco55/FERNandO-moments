package com.fernando.moments.config;

import com.fernando.moments.FernandOMoments;
import com.fernando.moments.model.MomentDefinition;
import com.fernando.moments.model.MomentType;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** moments.yml dosyasini yukleyip moment tanimlarini sunar. */
public class MomentConfigManager {

    private final FernandOMoments plugin;
    private final Map<MomentType, MomentDefinition> definitions = new EnumMap<>(MomentType.class);
    private final Map<String, MomentDefinition> customDefinitions = new HashMap<>();

    public MomentConfigManager(FernandOMoments plugin) {
        this.plugin = plugin;
    }

    public void load() {
        definitions.clear();
        customDefinitions.clear();

        File file = new File(plugin.getDataFolder(), "moments.yml");
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection root = yaml.getConfigurationSection("moments");
        if (root == null) {
            plugin.getLogger().warning("moments.yml icinde 'moments' bolumu bulunamadi!");
            return;
        }

        register(root, "first-join", MomentType.FIRST_JOIN);
        register(root, "join-milestone", MomentType.JOIN_MILESTONE);
        register(root, "playtime-milestone", MomentType.PLAYTIME_MILESTONE);
        register(root, "level-milestone", MomentType.LEVEL_MILESTONE);
        register(root, "first-kill", MomentType.FIRST_KILL);
        register(root, "kill-streak", MomentType.KILL_STREAK);
        register(root, "first-death", MomentType.FIRST_DEATH);
        register(root, "first-diamond", MomentType.FIRST_DIAMOND);
        register(root, "first-netherite", MomentType.FIRST_NETHERITE);
        register(root, "item-milestone", MomentType.ITEM_MILESTONE);
        register(root, "advancement", MomentType.ADVANCEMENT);

        boolean customEnabled = root.getBoolean("custom.enabled", true);
        ConfigurationSection custom = root.getConfigurationSection("custom.definitions");
        if (customEnabled && custom != null) {
            for (String id : custom.getKeys(false)) {
                MomentDefinition def = MomentDefinition.load(id, MomentType.CUSTOM,
                        custom.getConfigurationSection(id));
                if (def.isEnabled()) {
                    customDefinitions.put(id.toLowerCase(Locale.ROOT), def);
                }
            }
        }
    }

    private void register(ConfigurationSection root, String key, MomentType type) {
        definitions.put(type, MomentDefinition.load(key, type, root.getConfigurationSection(key)));
    }

    public MomentDefinition get(MomentType type) {
        return definitions.get(type);
    }

    public MomentDefinition getCustom(String id) {
        return id == null ? null : customDefinitions.get(id.toLowerCase(Locale.ROOT));
    }

    public Set<String> getCustomIds() {
        return customDefinitions.keySet();
    }

    /** Moment turu hem config'den hem moment-types'dan aktif mi? */
    public boolean isReady(MomentType type) {
        MomentDefinition def = get(type);
        return def != null && def.isEnabled() && plugin.getConfigs().isTypeEnabled(type);
    }
}
