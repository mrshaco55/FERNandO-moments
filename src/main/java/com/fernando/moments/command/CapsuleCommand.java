package com.fernando.moments.command;

import com.fernando.moments.FernandOMoments;
import com.fernando.moments.model.TimeCapsule;
import com.fernando.moments.util.TextUtil;
import com.fernando.moments.util.TimeUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** /capsule komutu. */
public class CapsuleCommand implements TabExecutor {

    private final FernandOMoments plugin;

    public CapsuleCommand(FernandOMoments plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            plugin.getMessages().send(sender, "general.player-only");
            return true;
        }
        if (!player.hasPermission("moments.capsule")) {
            plugin.getMessages().send(sender, "general.no-permission");
            return true;
        }
        if (!plugin.getConfigs().isCapsuleEnabled()) {
            plugin.getMessages().send(sender, "general.unknown-command");
            return true;
        }

        if (args.length == 0) {
            plugin.getCapsuleGui().open(player);
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "create" -> handleCreate(player, args);
            case "list" -> handleList(player);
            case "open" -> handleOpen(player, args);
            default -> plugin.getMessages().send(player, "capsule.usage-create");
        }
        return true;
    }

    private void handleCreate(Player player, String[] args) {
        if (args.length < 2) {
            plugin.getMessages().send(player, "capsule.usage-create");
            return;
        }
        int max = plugin.getConfigs().getCapsuleMaxPerPlayer();
        if (plugin.getCapsules().countByOwner(player.getUniqueId()) >= max) {
            plugin.getMessages().send(player, "capsule.too-many", Map.of("max", String.valueOf(max)));
            return;
        }

        long duration = TimeUtil.parseToMillis(args[1]);
        if (duration <= 0) {
            plugin.getMessages().send(player, "capsule.invalid-time");
            return;
        }
        long minMs = plugin.getConfigs().getCapsuleMinHours() * 3600_000L;
        long maxMs = plugin.getConfigs().getCapsuleMaxDays() * 86_400_000L;
        if (duration < minMs || duration > maxMs) {
            plugin.getMessages().send(player, "capsule.invalid-time");
            return;
        }

        StringBuilder message = new StringBuilder();
        for (int i = 2; i < args.length; i++) {
            if (message.length() > 0) {
                message.append(' ');
            }
            message.append(args[i]);
        }

        long openAt = System.currentTimeMillis() + duration;
        TimeCapsule capsule = plugin.getCapsules().create(player, message.toString(), openAt, null);
        plugin.getMessages().send(player, "capsule.created", Map.of(
                "date", TextUtil.formatDateTime(openAt, plugin.getConfigs().getZone()),
                "id", capsule.getId().substring(0, Math.min(4, capsule.getId().length()))));
        if (plugin.getConfigs().isCapsuleFirework()) {
            plugin.getCelebrations().launchFirework(player);
        }
    }

    private void handleList(Player player) {
        List<TimeCapsule> capsules = plugin.getCapsules().getByOwner(player.getUniqueId());
        if (capsules.isEmpty()) {
            plugin.getMessages().send(player, "capsule.none");
            return;
        }
        plugin.getMessages().send(player, "capsule.list-header");
        for (TimeCapsule capsule : capsules) {
            long remaining = capsule.getOpenAt() - System.currentTimeMillis();
            plugin.getMessages().send(player, "capsule.list-entry", Map.of(
                    "id", capsule.getId().substring(0, Math.min(4, capsule.getId().length())),
                    "date", TextUtil.formatDateTime(capsule.getOpenAt(), plugin.getConfigs().getZone()),
                    "remaining", remaining > 0 ? TimeUtil.formatRemaining(remaining) : "Hazir!"));
        }
    }

    private void handleOpen(Player player, String[] args) {
        if (args.length < 2) {
            plugin.getMessages().send(player, "capsule.usage-create");
            return;
        }
        TimeCapsule capsule = findCapsule(player, args[1]);
        if (capsule == null) {
            return;
        }
        long remaining = capsule.getOpenAt() - System.currentTimeMillis();
        if (remaining > 0) {
            plugin.getMessages().send(player, "capsule.locked",
                    Map.of("remaining", TimeUtil.formatRemaining(remaining)));
            return;
        }
        List<org.bukkit.inventory.ItemStack> items = plugin.getCapsules().open(capsule);
        for (org.bukkit.inventory.ItemStack item : items) {
            Map<Integer, org.bukkit.inventory.ItemStack> leftover = player.getInventory().addItem(item);
            for (org.bukkit.inventory.ItemStack rest : leftover.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), rest);
            }
        }
        plugin.getMoments().handleCapsuleOpened(player, capsule);
        plugin.getMessages().send(player, "capsule.opened",
                Map.of("message", capsule.getMessage() == null ? "" : capsule.getMessage()));
    }

    private TimeCapsule findCapsule(Player player, String idArg) {
        String lower = idArg.toLowerCase(Locale.ROOT);
        for (TimeCapsule capsule : plugin.getCapsules().getByOwner(player.getUniqueId())) {
            if (capsule.getId().toLowerCase(Locale.ROOT).startsWith(lower)) {
                return capsule;
            }
        }
        plugin.getMessages().send(player, "capsule.none");
        return null;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> out = new ArrayList<>();
        if (args.length == 1) {
            for (String option : new String[]{"create", "list", "open"}) {
                if (option.startsWith(args[0].toLowerCase(Locale.ROOT))) {
                    out.add(option);
                }
            }
        } else if (args.length == 2 && args[0].equalsIgnoreCase("create")) {
            for (String option : new String[]{"1h", "12h", "24h", "3d", "7d", "30d"}) {
                if (option.startsWith(args[1].toLowerCase(Locale.ROOT))) {
                    out.add(option);
                }
            }
        }
        return out;
    }
}

