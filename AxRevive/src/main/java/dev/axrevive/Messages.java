package dev.axrevive;

import net.md_5.bungee.api.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;

public class Messages {

    private final AxRevive plugin;

    public Messages(AxRevive plugin) {
        this.plugin = plugin;
    }

    public void send(CommandSender target, String path, String... placeholders) {
        FileConfiguration cfg = plugin.getConfig();
        String raw = cfg.getString("messages." + path, "");
        if (raw.isEmpty()) return;

        String prefix = cfg.getString("messages.prefix", "");
        String message = prefix + raw;

        for (int i = 0; i + 1 < placeholders.length; i += 2) {
            message = message.replace(placeholders[i], placeholders[i + 1]);
        }

        target.sendMessage(colorize(message));
    }

    public static String colorize(String input) {
        return ChatColor.translateAlternateColorCodes('&', input);
    }
}
