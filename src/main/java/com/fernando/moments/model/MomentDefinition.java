package com.fernando.moments.model;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * moments.yml icindeki bir moment tanimi. Kutlama efektlerini,
 * esik degerlerini ve odulleri icerir.
 */
public class MomentDefinition {

    private final String key;
    private final MomentType type;
    private boolean enabled = true;
    private String display = "&dAn";
    private String description = "";
    private String broadcast = "";
    private String title = "";
    private String subtitle = "";
    private Sound sound;
    private boolean firework = false;
    private Material icon = Material.BOOK;
    private List<String> rewardCommands = new ArrayList<>();
    private List<ItemStack> rewardItems = new ArrayList<>();
    private List<Long> thresholds = new ArrayList<>();
    private Map<Material, List<Long>> itemThresholds = new EnumMap<>(Material.class);
    private List<String> advancementOnly = new ArrayList<>();

    public MomentDefinition(String key, MomentType type) {
        this.key = key;
        this.type = type;
    }

    public static MomentDefinition load(String key, MomentType type, ConfigurationSection section) {
        MomentDefinition def = new MomentDefinition(key, type);
        if (section == null) {
            return def;
        }
        def.enabled = section.getBoolean("enabled", true);
        def.display = section.getString("display", def.display);
        def.description = section.getString("description", "");
        def.broadcast = section.getString("broadcast", "");
        def.title = section.getString("title", "");
        def.subtitle = section.getString("subtitle", "");
        def.sound = parseSound(section.getString("sound"));
        def.firework = section.getBoolean("firework", false);
        Material icon = Material.matchMaterial(section.getString("icon", "BOOK"));
        def.icon = icon == null ? Material.BOOK : icon;
        def.rewardCommands = section.getStringList("rewards.commands");
        for (String itemLine : section.getStringList("rewards.items")) {
            ItemStack item = parseItem(itemLine);
            if (item != null) {
                def.rewardItems.add(item);
            }
        }
        for (String threshold : section.getStringList("thresholds")) {
            try {
                def.thresholds.add(Long.parseLong(threshold.trim()));
            } catch (NumberFormatException ignored) {
            }
        }
        ConfigurationSection items = section.getConfigurationSection("items");
        if (items != null) {
            for (String materialKey : items.getKeys(false)) {
                Material material = Material.matchMaterial(materialKey);
                if (material == null) {
                    continue;
                }
                List<Long> list = new ArrayList<>();
                for (String value : items.getStringList(materialKey)) {
                    try {
                        list.add(Long.parseLong(value.trim()));
                    } catch (NumberFormatException ignored) {
                    }
                }
                if (!list.isEmpty()) {
                    def.itemThresholds.put(material, list);
                }
            }
        }
        def.advancementOnly = section.getStringList("only");
        return def;
    }

    private static Sound parseSound(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        try {
            return Sound.valueOf(name.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    /** "DIAMOND 3" formatindaki satiri ItemStack'e cevirir. */
    private static ItemStack parseItem(String line) {
        if (line == null || line.isBlank()) {
            return null;
        }
        String[] parts = line.trim().split("\\s+");
        Material material = Material.matchMaterial(parts[0]);
        if (material == null || material.isAir()) {
            return null;
        }
        int amount = 1;
        if (parts.length > 1) {
            try {
                amount = Math.max(1, Math.min(64, Integer.parseInt(parts[1])));
            } catch (NumberFormatException ignored) {
            }
        }
        return new ItemStack(material, amount);
    }

    public String getKey() {
        return key;
    }

    public MomentType getType() {
        return type;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public String getDisplay() {
        return display;
    }

    public String getDescription() {
        return description;
    }

    public String getBroadcast() {
        return broadcast;
    }

    public String getTitle() {
        return title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public Sound getSound() {
        return sound;
    }

    public boolean isFirework() {
        return firework;
    }

    public Material getIcon() {
        return icon;
    }

    public List<String> getRewardCommands() {
        return rewardCommands;
    }

    public List<ItemStack> getRewardItems() {
        return rewardItems;
    }

    public List<Long> getThresholds() {
        return thresholds;
    }

    public Map<Material, List<Long>> getItemThresholds() {
        return itemThresholds;
    }

    /** Belirli bir esya icin esik degerleri dondurur; tanimli degilse bos liste. */
    public List<Long> getItemThresholds(Material material) {
        List<Long> list = itemThresholds.get(material);
        return list == null ? Collections.emptyList() : list;
    }

    /**
     * Advancement anahtarinin bu moment tanimina uyup uymadigini soyler.
     * 'only' listesi bossa her advancement uyar; doluysa yalnizca
     * listedeki anahtarlar eslesir. 'bolum/*' bicimindeki girdiler
     * ayni kategorideki tum advancement'lari kapsar.
     */
    public boolean matchesAdvancement(String advancementKey) {
        if (advancementOnly.isEmpty()) {
            return true;
        }
        if (advancementKey == null || advancementKey.isBlank()) {
            return false;
        }
        String key = advancementKey.trim().toLowerCase(Locale.ROOT);
        for (String entry : advancementOnly) {
            if (entry == null || entry.isBlank()) {
                continue;
            }
            String pattern = entry.trim().toLowerCase(Locale.ROOT);
            if (pattern.endsWith("/*")) {
                if (key.startsWith(pattern.substring(0, pattern.length() - 1))) {
                    return true;
                }
            } else if (pattern.equals(key)) {
                return true;
            }
        }
        return false;
    }

    public List<String> getAdvancementOnly() {
        return advancementOnly;
    }
}
