package dev.axrevive.listeners;

import dev.axrevive.AxRevive;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerJoinListener implements Listener {

    private final AxRevive plugin;

    public PlayerJoinListener(AxRevive plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        plugin.getScoreboardManager().addPlayer(event.getPlayer());
        plugin.getScoreboardManager().refresh();
    }
}
