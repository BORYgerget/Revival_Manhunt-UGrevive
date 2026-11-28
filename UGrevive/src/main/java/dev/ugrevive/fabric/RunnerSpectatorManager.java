package dev.ugrevive.fabric;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class RunnerSpectatorManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type MAP_TYPE = new TypeToken<Map<String, RunnerState>>() {}.getType();
    private static final Path DATA_PATH = FabricLoader.getInstance().getConfigDir()
        .resolve("ugrevive-runner-states.json");
    private static final Path LEGACY_DATA_PATH = FabricLoader.getInstance().getConfigDir()
        .resolve("axrevive-runner-states.json");

    private final Map<UUID, RunnerState> runnerStates = new HashMap<>();

    public RunnerSpectatorManager() {
        load();
    }

    public void recordDeath(ServerPlayer player) {
        if (!ManhuntIntegration.isRunner(player)) {
            return;
        }

        RunnerState current = runnerStates.get(player.getUUID());
        if (current == null || !current.awaitingRevive) {
            runnerStates.put(player.getUUID(), new RunnerState(player.gameMode().getId(), true));
            save();
        }
    }

    public void afterRespawn(ServerPlayer player) {
        RunnerState state = runnerStates.get(player.getUUID());
        if (state != null && state.awaitingRevive) {
            player.setGameMode(GameType.SPECTATOR);
        }
    }

    public void onPlayerJoin(ServerPlayer player) {
        RunnerState state = runnerStates.get(player.getUUID());
        if (state == null) {
            return;
        }

        if (state.awaitingRevive) {
            player.setGameMode(GameType.SPECTATOR);
            return;
        }

        restoreGameMode(player, state);
        runnerStates.remove(player.getUUID());
        save();
    }

    public void onRevived(UUID playerId, ServerPlayer onlinePlayer) {
        RunnerState state = runnerStates.get(playerId);
        if (state == null) {
            return;
        }

        if (onlinePlayer == null) {
            state.awaitingRevive = false;
        } else {
            restoreGameMode(onlinePlayer, state);
            runnerStates.remove(playerId);
        }
        save();
    }

    public void onWorldReset(MinecraftServer server) {
        if (server == null) {
            throw new IllegalStateException("Cannot restore runner game modes before the server starts");
        }

        for (Map.Entry<UUID, RunnerState> entry : runnerStates.entrySet()) {
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            if (player == null) {
                entry.getValue().awaitingRevive = false;
            } else {
                restoreGameMode(player, entry.getValue());
            }
        }
        runnerStates.entrySet().removeIf(entry ->
            server.getPlayerList().getPlayer(entry.getKey()) != null
        );
        save();
    }

    private void load() {
        if (!Files.exists(DATA_PATH)) {
            if (Files.exists(LEGACY_DATA_PATH)) {
                try {
                    Map<String, RunnerState> loaded = GSON.fromJson(
                        Files.readString(LEGACY_DATA_PATH, StandardCharsets.UTF_8),
                        MAP_TYPE
                    );
                    if (loaded != null) {
                        runnerStates.clear();
                        for (Map.Entry<String, RunnerState> entry : loaded.entrySet()) {
                            try {
                                RunnerState state = entry.getValue();
                                if (state != null && GameType.isValidId(state.gameModeId)) {
                                    runnerStates.put(UUID.fromString(entry.getKey()), state);
                                }
                            } catch (IllegalArgumentException ignored) {
                            }
                        }
                        save();
                    }
                } catch (IOException e) {
                    throw new IllegalStateException("Unable to migrate legacy UGrevive runner data", e);
                }
            }
            return;
        }

        try {
            Map<String, RunnerState> loaded = GSON.fromJson(
                Files.readString(DATA_PATH, StandardCharsets.UTF_8),
                MAP_TYPE
            );
            if (loaded == null) {
                return;
            }

            for (Map.Entry<String, RunnerState> entry : loaded.entrySet()) {
                try {
                    RunnerState state = entry.getValue();
                    if (state == null || !GameType.isValidId(state.gameModeId)) {
                        UGreviveMod.LOGGER.warn("Skipping invalid UGrevive runner state for {}.", entry.getKey());
                        continue;
                    }
                    runnerStates.put(UUID.fromString(entry.getKey()), state);
                } catch (IllegalArgumentException e) {
                    UGreviveMod.LOGGER.warn("Skipping invalid UGrevive runner UUID {}.", entry.getKey());
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read UGrevive runner data", e);
        }
    }

    private void save() {
        try {
            Files.createDirectories(DATA_PATH.getParent());
            Map<String, RunnerState> serializable = new HashMap<>();
            for (Map.Entry<UUID, RunnerState> entry : runnerStates.entrySet()) {
                serializable.put(entry.getKey().toString(), entry.getValue());
            }
            Files.writeString(DATA_PATH, GSON.toJson(serializable, MAP_TYPE), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to save UGrevive runner data", e);
        }
    }

    private void restoreGameMode(ServerPlayer player, RunnerState state) {
        player.setGameMode(GameType.byId(state.gameModeId));
    }

    private static final class RunnerState {
        private int gameModeId;
        private boolean awaitingRevive;

        private RunnerState() {
        }

        private RunnerState(int gameModeId, boolean awaitingRevive) {
            this.gameModeId = gameModeId;
            this.awaitingRevive = awaitingRevive;
        }
    }
}
