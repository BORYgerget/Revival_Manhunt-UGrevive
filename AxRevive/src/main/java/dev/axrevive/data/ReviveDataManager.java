package dev.axrevive.data;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

/**
 * Tracks, per player, how many diamonds their NEXT revive will cost.
 * <p>
 * A player only gets an entry in {@link #nextCost} once they have revived at
 * least once - that's also what the scoreboard uses to decide who to show.
 * Everyone else implicitly costs {@code base-cost}.
 */
public class ReviveDataManager {

    private final JavaPlugin plugin;
    private final File file;
    private final Map<UUID, Integer> nextCost = new HashMap<>();
    private final Map<UUID, Integer> pendingDeposit = new HashMap<>();

    public ReviveDataManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "revive-data.yml");
    }

    public void load() {
        nextCost.clear();
        if (!file.exists()) return;

        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        for (String key : yaml.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                int cost = yaml.getInt(key);
                nextCost.put(uuid, cost);
            } catch (IllegalArgumentException ex) {
                plugin.getLogger().warning("Skipping invalid UUID in revive-data.yml: " + key);
            }
        }
    }

    public void save() {
        YamlConfiguration yaml = new YamlConfiguration();
        for (Map.Entry<UUID, Integer> entry : nextCost.entrySet()) {
            yaml.set(entry.getKey().toString(), entry.getValue());
        }

        try {
            if (!plugin.getDataFolder().exists()) plugin.getDataFolder().mkdirs();
            yaml.save(file);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Could not save revive-data.yml", e);
        }
    }

    /** Whether this player has ever completed a revive (used to gate the scoreboard). */
    public boolean hasRevived(UUID uuid) {
        return nextCost.containsKey(uuid);
    }

    /** The cost of this player's NEXT revive. */
    public int getCurrentCost(UUID uuid, int baseCost) {
        return nextCost.getOrDefault(uuid, baseCost);
    }

    /** Call after a successful revive: doubles (or whatever the multiplier is) the cost. */
    public void recordRevive(UUID uuid, int baseCost, int multiplier, int maxCost) {
        int current = getCurrentCost(uuid, baseCost);
        long next = (long) current * multiplier;
        if (maxCost > 0 && next > maxCost) next = maxCost;
        nextCost.put(uuid, (int) next);
        save();
    }

    /** Resets a player back to never-revived state (base cost, off the scoreboard). */
    public void reset(UUID uuid) {
        nextCost.remove(uuid);
        pendingDeposit.remove(uuid);
        save();
    }

    /** How many currency items this player has already deposited toward their current cost. */
    public int getPendingDeposit(UUID uuid) {
        return pendingDeposit.getOrDefault(uuid, 0);
    }

    public void setPendingDeposit(UUID uuid, int amount) {
        if (amount <= 0) {
            pendingDeposit.remove(uuid);
        } else {
            pendingDeposit.put(uuid, amount);
        }
    }

    public void clearPendingDeposit(UUID uuid) {
        pendingDeposit.remove(uuid);
    }
}
