package com.fernando.moments.model;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Zaman kapsulu: oyuncunun gelecekteki kendisine biraktigi
 * mesaj ve esyalar.
 */
public class TimeCapsule {

    private final String id;
    private final UUID owner;
    private String ownerName;
    private final long createdAt;
    private final long openAt;
    private String message;
    private boolean opened;
    private List<ItemStack> items = new ArrayList<>();

    public TimeCapsule(String id, UUID owner, String ownerName, long openAt, String message) {
        this.id = id;
        this.owner = owner;
        this.ownerName = ownerName;
        this.createdAt = System.currentTimeMillis();
        this.openAt = openAt;
        this.message = message == null ? "" : message;
    }

    /** Yeni kapsul icin kisa yol (id otomatik uretilir). */
    public TimeCapsule(UUID owner, String ownerName, String message, long openAt) {
        this(UUID.randomUUID().toString(), owner, ownerName, openAt, message);
    }

    private TimeCapsule(String id, UUID owner, String ownerName, long createdAt,
                        long openAt, String message, boolean opened, List<ItemStack> items) {
        this.id = id;
        this.owner = owner;
        this.ownerName = ownerName;
        this.createdAt = createdAt;
        this.openAt = openAt;
        this.message = message;
        this.opened = opened;
        this.items = items;
    }

    public String getId() {
        return id;
    }

    public UUID getOwner() {
        return owner;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public long getOpenAt() {
        return openAt;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message == null ? "" : message;
    }

    public boolean isOpened() {
        return opened;
    }

    public void setOpened(boolean opened) {
        this.opened = opened;
    }

    public List<ItemStack> getItems() {
        return items;
    }

    public void setItems(List<ItemStack> items) {
        this.items = items == null ? new ArrayList<>() : items;
    }

    /** Kapsule esya ekler. Sinir kontrolu CapsuleManager tarafindan yapilir. */
    public void addItem(ItemStack item) {
        if (item == null || item.getType().isAir()) {
            return;
        }
        items.add(item.clone());
    }

    public boolean isDue(long now) {
        return now >= openAt;
    }

    public void serialize(ConfigurationSection parent) {
        ConfigurationSection section = parent.createSection(id);
        section.set("owner", owner.toString());
        section.set("owner-name", ownerName);
        section.set("created-at", createdAt);
        section.set("open-at", openAt);
        section.set("message", message);
        section.set("opened", opened);
        if (!items.isEmpty()) {
            section.set("items", items);
        }
    }

    public static TimeCapsule deserialize(String id, ConfigurationSection section) {
        if (section == null) {
            return null;
        }
        UUID owner;
        try {
            owner = UUID.fromString(section.getString("owner", ""));
        } catch (IllegalArgumentException ex) {
            return null;
        }
        List<ItemStack> items = new ArrayList<>();
        List<?> rawItems = section.getList("items");
        if (rawItems != null) {
            for (Object object : rawItems) {
                if (object instanceof ItemStack item) {
                    items.add(item);
                }
            }
        }
        return new TimeCapsule(
                id,
                owner,
                section.getString("owner-name", "Bilinmiyor"),
                section.getLong("created-at", System.currentTimeMillis()),
                section.getLong("open-at", System.currentTimeMillis()),
                section.getString("message", ""),
                section.getBoolean("opened", false),
                items
        );
    }
}
