package dev.axrevive.scoreboard;

import dev.axrevive.AxRevive;
import dev.axrevive.Messages;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Score;
import org.bukkit.scoreboard.Scoreboard;

/**
 * A single shared sidebar scoreboard shown to every online player, listing
 * the next revive cost for anyone who has revived at least once. Players
 * who have never revived simply don't appear.
 * <p>
 * Note: this claims the sidebar slot on the shared scoreboard for all
 * players. If another plugin on the server also manages player sidebars,
 * the two will fight over it - disable "scoreboard.enabled" in config.yml
 * if that happens and this add-on's board isn't wanted.
 */
public class ReviveScoreboardManager {

    private static final String OBJECTIVE_NAME = "axrevive_cost";

    private final AxRevive plugin;
    private Scoreboard board;
    private Objective objective;
    private BukkitTask task;

    public ReviveScoreboardManager(AxRevive plugin) {
        this.plugin = plugin;
    }

    public void start() {
        if (!plugin.getConfig().getBoolean("scoreboard.enabled", true)) return;

        board = plugin.getServer().getScoreboardManager().getNewScoreboard();
        objective = board.registerNewObjective(OBJECTIVE_NAME, "dummy",
                Messages.colorize(plugin.getConfig().getString("scoreboard.title", "&d&lRevive Cost")));
        objective.setDisplaySlot(DisplaySlot.SIDEBAR);

        for (Player player : plugin.getServer().getOnlinePlayers()) {
            player.setScoreboard(board);
        }

        long interval = plugin.getConfig().getLong("scoreboard.update-interval-ticks", 40L);
        task = plugin.getServer().getScheduler().runTaskTimer(plugin, this::refresh, 20L, interval);
    }

    public void stop() {
        if (task != null) task.cancel();
    }

    public void addPlayer(Player player) {
        if (board != null) player.setScoreboard(board);
    }

    /** Rebuilds every score entry from scratch so removed/reset players disappear too. */
    public void refresh() {
        if (board == null || objective == null) return;

        for (String entry : board.getEntries()) {
            board.resetScores(entry);
        }

        int baseCost = plugin.getBaseCost();
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            if (!plugin.getDataManager().hasRevived(player.getUniqueId())) continue;

            int cost = plugin.getDataManager().getCurrentCost(player.getUniqueId(), baseCost);
            Score score = objective.getScore(player.getName());
            score.setScore(cost);
        }
    }
}
