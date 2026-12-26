package com.fernando.moments.manager;

import com.fernando.moments.FernandOMoments;
import com.fernando.moments.model.PlayerProfile;
import com.fernando.moments.model.TimeCapsule;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Zaman kapsulu yonetimi. */
public class CapsuleManager {

    private final FernandOMoments plugin;
    private final Map<String, TimeCapsule> capsules = new LinkedHashMap<>();

    public CapsuleManager(FernandOMoments plugin) {
        this.plugin = plugin;
    }

    public void load() {
        capsules.clear();
        capsules.putAll(plugin.getStorage().loadCapsules());
    }

    public void save() {
        plugin.getStorage().saveCapsulesSync(capsules);
    }

    public void saveAsync() {
        plugin.getStorage().saveCapsulesAsync(capsules);
    }

    public Map<String, TimeCapsule> getAll() {
        return capsules;
    }

    public TimeCapsule get(String id) {
        return capsules.get(id);
    }

    public List<TimeCapsule> getByOwner(UUID owner) {
        List<TimeCapsule> out = new ArrayList<>();
        for (TimeCapsule capsule : capsules.values()) {
            if (capsule.getOwner().equals(owner)) {
                out.add(capsule);
            }
        }
        return out;
    }

    public int countByOwner(UUID owner) {
        return getByOwner(owner).size();
    }

    /** Yeni kapsul olusturur. */
    public TimeCapsule create(Player player, String message, long openAt, List<ItemStack> items) {
        PlayerProfile profile = plugin.getProfiles().get(player.getUniqueId());
        TimeCapsule capsule = new TimeCapsule(player.getUniqueId(), player.getName(), message, openAt);
        if (items != null) {
            for (ItemStack item : items) {
                if (item != null) {
                    capsule.addItem(item.clone());
                }
            }
        }
        capsules.put(capsule.getId(), capsule);
        if (profile != null) {
            profile.addCapsuleId(capsule.getId());
        }
        saveAsync();
        return capsule;
    }

    /** Kapsulu acar, esyalarini dondurur ve siler. */
    public List<ItemStack> open(TimeCapsule capsule) {
        capsule.setOpened(true);
        List<ItemStack> items = new ArrayList<>(capsule.getItems());
        capsules.remove(capsule.getId());
        PlayerProfile profile = plugin.getProfiles().getIfCached(capsule.getOwner());
        if (profile != null) {
            profile.removeCapsuleId(capsule.getId());
        }
        saveAsync();
        return items;
    }

    /** Silinme (iptal) durumunda esyalarini dondurur. */
    public List<ItemStack> delete(TimeCapsule capsule) {
        return open(capsule);
    }

    /** Suresi dolmus ve sahibi cevrimici olan kapsulleri acar. */
    public void checkExpired() {
        long now = System.currentTimeMillis();
        for (TimeCapsule capsule : new ArrayList<>(capsules.values())) {
            if (capsule.isOpened() || now < capsule.getOpenAt()) {
                continue;
            }
            Player owner = plugin.getServer().getPlayer(capsule.getOwner());
            if (owner == null || !owner.isOnline()) {
                continue;
            }
            List<ItemStack> items = open(capsule);
            for (ItemStack item : items) {
                Map<Integer, ItemStack> leftover = owner.getInventory().addItem(item);
                for (ItemStack rest : leftover.values()) {
                    owner.getWorld().dropItemNaturally(owner.getLocation(), rest);
                }
            }
            plugin.getMoments().handleCapsuleOpened(owner, capsule);
            plugin.getMessages().send(owner, "capsule.opened",
                    Map.of("message", capsule.getMessage()));
        }
    }
}
