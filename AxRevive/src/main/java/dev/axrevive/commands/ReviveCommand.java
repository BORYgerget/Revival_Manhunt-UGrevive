package dev.axrevive.commands;

import dev.axrevive.AxRevive;
import org.bukkit.OfflinePlayer;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * /revive cost [player]   - show the next revive cost
 * /revive reset [player]  - reset a player's revive cost back to base
 */
public class ReviveCommand implements CommandExecutor, TabCompleter {

    private final AxRevive plugin;

    public ReviveCommand(AxRevive plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            plugin.getMessages().send(sender, "unknown-subcommand");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "cost" -> handleCost(sender, args);
            case "reset" -> handleReset(sender, args);
            default -> plugin.getMessages().send(sender, "unknown-subcommand");
        }
        return true;
    }

    private void handleCost(CommandSender sender, String[] args) {
        OfflinePlayer target;
        boolean self = args.length < 2;

        if (self) {
            if (!(sender instanceof Player player)) {
                plugin.getMessages().send(sender, "player-only");
                return;
            }
            target = player;
        } else {
            target = Bukkit.getOfflinePlayer(args[1]);
            if (!target.hasPlayedBefore() && !target.isOnline()) {
                plugin.getMessages().send(sender, "invalid-player", "%player%", args[1]);
                return;
            }
        }

        int cost = plugin.getDataManager().getCurrentCost(target.getUniqueId(), plugin.getBaseCost());
        String path = self ? "cost-self" : "cost-other";
        plugin.getMessages().send(sender, path,
                "%player%", String.valueOf(target.getName()),
                "%cost%", String.valueOf(cost),
                "%currency%", plugin.getCurrencyMaterial().name());
    }

    private void handleReset(CommandSender sender, String[] args) {
        boolean self = args.length < 2;

        if (self) {
            if (!sender.hasPermission("axrevive.reset.self")) {
                plugin.getMessages().send(sender, "no-permission");
                return;
            }
            if (!(sender instanceof Player player)) {
                plugin.getMessages().send(sender, "player-only");
                return;
            }
            plugin.getDataManager().reset(player.getUniqueId());
            plugin.getScoreboardManager().refresh();
            plugin.getMessages().send(sender, "reset-self", "%cost%", String.valueOf(plugin.getBaseCost()));
            return;
        }

        if (!sender.hasPermission("axrevive.reset.others")) {
            plugin.getMessages().send(sender, "no-permission");
            return;
        }

        OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
        if (!target.hasPlayedBefore() && !target.isOnline()) {
            plugin.getMessages().send(sender, "invalid-player", "%player%", args[1]);
            return;
        }

        UUID uuid = target.getUniqueId();
        plugin.getDataManager().reset(uuid);
        plugin.getScoreboardManager().refresh();

        plugin.getMessages().send(sender, "reset-other",
                "%player%", String.valueOf(target.getName()),
                "%cost%", String.valueOf(plugin.getBaseCost()));

        if (target.isOnline()) {
            Player online = target.getPlayer();
            if (online != null) {
                plugin.getMessages().send(online, "reset-notice", "%cost%", String.valueOf(plugin.getBaseCost()));
            }
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        List<String> options = new ArrayList<>();
        if (args.length == 1) {
            options.add("cost");
            options.add("reset");
        } else if (args.length == 2) {
            for (Player p : Bukkit.getOnlinePlayers()) {
                options.add(p.getName());
            }
        }
        return options;
    }
}
