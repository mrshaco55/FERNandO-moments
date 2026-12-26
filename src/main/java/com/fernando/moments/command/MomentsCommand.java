package com.fernando.moments.command;

import com.fernando.moments.FernandOMoments;
import com.fernando.moments.manager.LeaderboardManager;
import com.fernando.moments.model.PlayerProfile;
import com.fernando.moments.util.TextUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** /moments ana komutu. */
public class MomentsCommand implements TabExecutor {

    private final FernandOMoments plugin;

    public MomentsCommand(FernandOMoments plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            if (!(sender instanceof Player player)) {
                plugin.getMessages().send(sender, "general.player-only");
                return true;
            }
            if (!player.hasPermission("moments.use")) {
                plugin.getMessages().send(sender, "general.no-permission");
                return true;
            }
            plugin.getMainMenu().open(player);
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "help" -> sendHelp(sender);
            case "timeline" -> handleTimeline(sender, args);
            case "settings" -> handleSettings(sender);
            case "leaderboard", "top" -> handleLeaderboard(sender);
            case "stats" -> handleStats(sender, args);
            case "reload" -> handleReload(sender);
            default -> plugin.getMessages().send(sender, "general.unknown-command");
        }
        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(TextUtil.color("&8&m----------------&d&l FernandO Moments &8&m----------------"));
        sender.sendMessage(TextUtil.color("&d/moments &8- &7Ana menuyu acar"));
        sender.sendMessage(TextUtil.color("&d/moments timeline [oyuncu] &8- &7Zaman cizelgesi"));
        sender.sendMessage(TextUtil.color("&d/moments stats [oyuncu] &8- &7Istatistikler"));
        sender.sendMessage(TextUtil.color("&d/moments leaderboard &8- &7Liderlik tablosu"));
        sender.sendMessage(TextUtil.color("&d/moments settings &8- &7Ayarlar"));
        sender.sendMessage(TextUtil.color("&d/timeline &8- &7Kendi cizelgen"));
        sender.sendMessage(TextUtil.color("&d/capsule &8- &7Zaman kapsulleri"));
        if (sender.hasPermission("moments.admin")) {
            sender.sendMessage(TextUtil.color("&d/moments reload &8- &7Yeniden yukle &c(admin)"));
        }
        sender.sendMessage(TextUtil.color("&8&m----------------------------------------------"));
    }

    private void handleTimeline(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            plugin.getMessages().send(sender, "general.player-only");
            return;
        }
        if (!player.hasPermission("moments.timeline")) {
            plugin.getMessages().send(sender, "general.no-permission");
            return;
        }
        if (args.length >= 2) {
            if (!player.hasPermission("moments.admin")) {
                plugin.getMessages().send(sender, "general.no-permission");
                return;
            }
            PlayerProfile target = plugin.getProfiles().findByName(args[1]);
            if (target == null) {
                plugin.getMessages().send(sender, "general.target-not-found",
                        Map.of("target", args[1]));
                return;
            }
            plugin.getTimelineGui().openFor(player, target);
            return;
        }
        plugin.getTimelineGui().open(player, 0);
    }

    private void handleSettings(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            plugin.getMessages().send(sender, "general.player-only");
            return;
        }
        if (!player.hasPermission("moments.settings")) {
            plugin.getMessages().send(sender, "general.no-permission");
            return;
        }
        plugin.getSettingsGui().open(player);
    }

    private void handleLeaderboard(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            plugin.getMessages().send(sender, "general.player-only");
            return;
        }
        if (!player.hasPermission("moments.use")) {
            plugin.getMessages().send(sender, "general.no-permission");
            return;
        }
        plugin.getLeaderboardGui().open(player, LeaderboardManager.Category.MOMENTS);
    }

    private void handleStats(CommandSender sender, String[] args) {
        PlayerProfile profile;
        if (args.length >= 2) {
            if (!sender.hasPermission("moments.admin")) {
                plugin.getMessages().send(sender, "general.no-permission");
                return;
            }
            profile = plugin.getProfiles().findByName(args[1]);
            if (profile == null) {
                plugin.getMessages().send(sender, "general.target-not-found",
                        Map.of("target", args[1]));
                return;
            }
        } else {
            if (!(sender instanceof Player player)) {
                plugin.getMessages().send(sender, "general.player-only");
                return;
            }
            profile = plugin.getProfiles().get(player.getUniqueId());
        }

        sender.sendMessage(TextUtil.color("&8&m--------------&d&l " + profile.getName() + " &8&m--------------"));
        sender.sendMessage(TextUtil.color("&dIlk Giris: &7"
                + TextUtil.formatDateTime(profile.getFirstJoin(), plugin.getConfigs().getZone())));
        sender.sendMessage(TextUtil.color("&dGiris Sayisi: &7" + profile.getJoins()));
        sender.sendMessage(TextUtil.color("&dOyun Suresi: &7"
                + TextUtil.formatDuration(profile.getPlaytimeSeconds())));
        sender.sendMessage(TextUtil.color("&dToplam An: &7" + profile.getMoments().size()));
        sender.sendMessage(TextUtil.color("&dKapsul: &7" + profile.getCapsuleIds().size()));
        sender.sendMessage(TextUtil.color("&8&m----------------------------------------------"));
    }

    private void handleReload(CommandSender sender) {
        if (!sender.hasPermission("moments.admin")) {
            plugin.getMessages().send(sender, "general.no-permission");
            return;
        }
        plugin.reloadAll();
        plugin.getMessages().send(sender, "general.reloaded");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> out = new ArrayList<>();
        if (args.length == 1) {
            for (String option : new String[]{"help", "timeline", "stats", "leaderboard", "settings", "reload"}) {
                if (option.startsWith(args[0].toLowerCase(Locale.ROOT))) {
                    if (option.equals("reload") && !sender.hasPermission("moments.admin")) {
                        continue;
                    }
                    out.add(option);
                }
            }
        } else if (args.length == 2 && (args[0].equalsIgnoreCase("timeline") || args[0].equalsIgnoreCase("stats"))
                && sender.hasPermission("moments.admin")) {
            for (Player player : plugin.getServer().getOnlinePlayers()) {
                if (player.getName().toLowerCase(Locale.ROOT).startsWith(args[1].toLowerCase(Locale.ROOT))) {
                    out.add(player.getName());
                }
            }
        }
        return out;
    }
}

