package com.fernando.moments.config;

import com.fernando.moments.FernandOMoments;
import com.fernando.moments.util.TextUtil;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** messages.yml erisim sinifi. Tum mesajlar buradan gonderilir. */
public class MessagesManager {

    private final FernandOMoments plugin;
    private FileConfiguration messages;

    public MessagesManager(FernandOMoments plugin) {
        this.plugin = plugin;
    }

    public void load() {
        File file = new File(plugin.getDataFolder(), "messages.yml");
        messages = YamlConfiguration.loadConfiguration(file);
    }

    /** Renklendirilmemis ham deger. */
    public String raw(String key) {
        String value = messages.getString(key);
        return value == null ? key : value;
    }

    public String prefix() {
        return messages.getString("prefix", "");
    }

    /** Mesaji placeholder degisimleriyle birlikte renklendirip dondurur. */
    public String get(String key, Map<String, String> placeholders) {
        String value = messages.getString(key);
        if (value == null) {
            return TextUtil.color("&c" + key);
        }
        value = value.replace("{prefix}", prefix());
        value = TextUtil.apply(value, placeholders);
        return TextUtil.color(value);
    }

    public String get(String key) {
        return get(key, null);
    }

    public List<String> getList(String key, Map<String, String> placeholders) {
        List<String> out = new ArrayList<>();
        for (String line : messages.getStringList(key)) {
            String value = line.replace("{prefix}", prefix());
            value = TextUtil.apply(value, placeholders);
            out.add(TextUtil.color(value));
        }
        return out;
    }

    public List<String> getList(String key) {
        return getList(key, null);
    }

    public void send(CommandSender to, String key, Map<String, String> placeholders) {
        to.sendMessage(get(key, placeholders));
    }

    public void send(CommandSender to, String key) {
        send(to, key, null);
    }
}
