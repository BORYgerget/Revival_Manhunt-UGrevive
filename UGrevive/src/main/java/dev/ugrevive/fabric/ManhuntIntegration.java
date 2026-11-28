package dev.ugrevive.fabric;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.PlayerTeam;

import java.util.ArrayList;
import java.util.List;

public final class ManhuntIntegration {
    private static final String RUNNER_TEAM = "runners";

    private ManhuntIntegration() {
    }

    public static boolean isRunner(ServerPlayer player) {
        MinecraftServer server = UGreviveMod.getServer();
        if (server == null) {
            return false;
        }

        PlayerTeam team = server.getScoreboard().getPlayersTeam(player.getScoreboardName());
        return team != null && RUNNER_TEAM.equals(team.getName());
    }

    public static boolean isLocatorMode() {
        return false;
    }

    public static List<ServerPlayer> onlineRunners(MinecraftServer server) {
        List<ServerPlayer> runners = new ArrayList<>();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (isRunner(player)) {
                runners.add(player);
            }
        }
        return runners;
    }
}
