package dev.ugrevive.fabric;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ReviveDataManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type MAP_TYPE = new TypeToken<Map<String, Integer>>() {}.getType();
    private static final Path DATA_PATH = FabricLoader.getInstance().getConfigDir().resolve("ugrevive-data.json");
    private static final Path LEGACY_DATA_PATH = FabricLoader.getInstance().getConfigDir().resolve("axrevive-data.json");

    private final Map<UUID, Integer> currentCosts = new HashMap<>();
    private final Map<UUID, Integer> pendingDeposits = new HashMap<>();

    public ReviveDataManager() {
        load();
    }

    public void load() {
        if (!Files.exists(DATA_PATH)) {
            if (Files.exists(LEGACY_DATA_PATH)) {
                try {
                    String json = Files.readString(LEGACY_DATA_PATH, StandardCharsets.UTF_8);
                    Map<String, Integer> loaded = GSON.fromJson(json, MAP_TYPE);
                    if (loaded != null) {
                        for (Map.Entry<String, Integer> entry : loaded.entrySet()) {
                            try {
                                currentCosts.put(UUID.fromString(entry.getKey()), Math.max(1, entry.getValue()));
                            } catch (IllegalArgumentException ignored) {
                            }
                        }
                    }
                    save();
                    return;
                } catch (IOException e) {
                    throw new IllegalStateException("Unable to migrate legacy UGrevive data", e);
                }
            } else {
                save();
                return;
            }
        }

        try {
            String json = Files.readString(DATA_PATH, StandardCharsets.UTF_8);
            Map<String, Integer> loaded = GSON.fromJson(json, MAP_TYPE);
            if (loaded == null) {
                loaded = new HashMap<>();
            }

            currentCosts.clear();
            for (Map.Entry<String, Integer> entry : loaded.entrySet()) {
                try {
                    currentCosts.put(UUID.fromString(entry.getKey()), Math.max(1, entry.getValue()));
                } catch (IllegalArgumentException ignored) {
                    // Skip malformed UUIDs in persisted player data.
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read UGrevive data", e);
        }
    }

    public void save() {
        try {
            Files.createDirectories(DATA_PATH.getParent());
            Map<String, Integer> serializable = new HashMap<>();
            for (Map.Entry<UUID, Integer> entry : currentCosts.entrySet()) {
                serializable.put(entry.getKey().toString(), entry.getValue());
            }
            Files.writeString(DATA_PATH, GSON.toJson(serializable, MAP_TYPE), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to save UGrevive data", e);
        }
    }

    public int getCurrentCost(UUID uuid) {
        return currentCosts.getOrDefault(uuid, UGreviveMod.CONFIG.getBaseCost());
    }

    public boolean hasRecordedCost(UUID uuid) {
        return currentCosts.containsKey(uuid);
    }

    public void setCurrentCost(UUID uuid, int cost) {
        currentCosts.put(uuid, Math.max(1, cost));
        save();
    }

    public void recordRevive(UUID uuid) {
        int current = getCurrentCost(uuid);
        int multiplier = UGreviveMod.CONFIG.getMultiplier();
        int maxCost = UGreviveMod.CONFIG.getMaxCost();
        long nextCost = (long) current * multiplier;
        if (maxCost > 0) {
            nextCost = Math.min(nextCost, maxCost);
        }
        currentCosts.put(uuid, (int) Math.max(1, Math.min(nextCost, Integer.MAX_VALUE)));
        save();
    }

    public void reset(UUID uuid) {
        currentCosts.remove(uuid);
        pendingDeposits.remove(uuid);
        save();
    }

    public void resetAll() {
        currentCosts.clear();
        pendingDeposits.clear();
        save();
    }

    public int getPendingDeposit(UUID uuid) {
        return pendingDeposits.getOrDefault(uuid, 0);
    }

    public void setPendingDeposit(UUID uuid, int amount) {
        if (amount <= 0) {
            pendingDeposits.remove(uuid);
        } else {
            pendingDeposits.put(uuid, amount);
        }
    }
}
