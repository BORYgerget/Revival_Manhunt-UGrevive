package dev.ugrevive.fabric;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

import java.util.HashSet;
import java.util.Set;

public final class ReviveScoreboardManager {
    private static final String OBJECTIVE_NAME = "ugrevive_cost";
    private static final int UPDATE_INTERVAL_TICKS = 40;

    private int ticksUntilUpdate;

    public void tick(MinecraftServer server) {
        if (++ticksUntilUpdate >= UPDATE_INTERVAL_TICKS) {
            ticksUntilUpdate = 0;
            refresh(server);
        }
    }

    public void refreshCurrent() {
        MinecraftServer server = UGreviveMod.getServer();
        if (server != null) {
            refresh(server);
        }
    }

    private void refresh(MinecraftServer server) {
        Scoreboard scoreboard = server.getScoreboard();
        Objective objective = scoreboard.getObjective(OBJECTIVE_NAME);
        Component title = Component.literal("Revive Cost").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD);
        if (objective == null) {
            objective = scoreboard.addObjective(
                OBJECTIVE_NAME,
                ObjectiveCriteria.DUMMY,
                title,
                ObjectiveCriteria.RenderType.INTEGER,
                true,
                null
            );
        }
        objective.setDisplayName(title);
        objective.setDisplayAutoUpdate(true);
        scoreboard.setDisplayObjective(DisplaySlot.SIDEBAR, objective);

        Set<String> visiblePlayers = new HashSet<>();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (!UGreviveMod.DATA_MANAGER.hasRecordedCost(player.getUUID())) {
                continue;
            }

            int cost = UGreviveMod.DATA_MANAGER.getCurrentCost(player.getUUID());
            if (cost <= 0) {
                continue;
            }

            String name = player.getScoreboardName();
            visiblePlayers.add(name);
            scoreboard.getOrCreatePlayerScore(ScoreHolder.forNameOnly(name), objective).set(cost);
        }

        for (PlayerScoreEntry entry : scoreboard.listPlayerScores(objective)) {
            if (!visiblePlayers.contains(entry.owner())) {
                scoreboard.resetSinglePlayerScore(ScoreHolder.forNameOnly(entry.owner()), objective);
            }
        }
    }
}
