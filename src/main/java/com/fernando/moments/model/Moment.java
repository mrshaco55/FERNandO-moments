package com.fernando.moments.model;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;

import java.util.UUID;

/**
 * Yakalanmis tek bir ani temsil eder. Oyuncu profilinde saklanir ve
 * zaman cizelgesinde (timeline) gosterilir.
 */
public class Moment {

    private final String id;
    private final MomentType type;
    private final String display;
    private final String description;
    private final String value;
    private final long timestamp;
    private final Material icon;

    public Moment(MomentType type, String display, String description, String value, Material icon) {
        this.id = Long.toString(System.currentTimeMillis(), 36)
                + UUID.randomUUID().toString().replace("-", "").substring(0, 4);
        this.type = type;
        this.display = display == null ? "An" : display;
        this.description = description == null ? "" : description;
        this.value = value == null ? "" : value;
        this.timestamp = System.currentTimeMillis();
        this.icon = icon == null ? Material.BOOK : icon;
    }

    private Moment(String id, MomentType type, String display, String description,
                   String value, long timestamp, Material icon) {
        this.id = id;
        this.type = type;
        this.display = display;
        this.description = description;
        this.value = value;
        this.timestamp = timestamp;
        this.icon = icon;
    }

    public String getId() {
        return id;
    }

    public MomentType getType() {
        return type;
    }

    public String getDisplay() {
        return display;
    }

    public String getDescription() {
        return description;
    }

    public String getValue() {
        return value;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public Material getIcon() {
        return icon;
    }

    public ConfigurationSection serialize(ConfigurationSection parent) {
        ConfigurationSection section = parent.createSection(id);
        section.set("type", type.name());
        section.set("display", display);
        section.set("description", description);
        section.set("value", value);
        section.set("timestamp", timestamp);
        section.set("icon", icon.name());
        return section;
    }

    public static Moment deserialize(String id, ConfigurationSection section) {
        if (section == null) {
            return null;
        }
        MomentType type;
        try {
            type = MomentType.valueOf(section.getString("type", "CUSTOM"));
        } catch (IllegalArgumentException ex) {
            type = MomentType.CUSTOM;
        }
        Material icon = Material.matchMaterial(section.getString("icon", "BOOK"));
        if (icon == null) {
            icon = Material.BOOK;
        }
        return new Moment(
                id,
                type,
                section.getString("display", "An"),
                section.getString("description", ""),
                section.getString("value", ""),
                section.getLong("timestamp", System.currentTimeMillis()),
                icon
        );
    }
}
