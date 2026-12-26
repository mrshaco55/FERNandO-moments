package com.fernando.moments.command;

import com.fernando.moments.FernandOMoments;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;

/** /timeline komutu: kendi zaman cizelgeni acar. */
public class TimelineCommand implements TabExecutor {

    private final FernandOMoments plugin;

    public TimelineCommand(FernandOMoments plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            plugin.getMessages().send(sender, "general.player-only");
            return true;
        }
        if (!player.hasPermission("moments.timeline")) {
            plugin.getMessages().send(sender, "general.no-permission");
            return true;
        }
        plugin.getTimelineGui().open(player, 0);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        // /timeline arguman almaz; tamamlama onerisi yok.
        return Collections.emptyList();
    }
}
