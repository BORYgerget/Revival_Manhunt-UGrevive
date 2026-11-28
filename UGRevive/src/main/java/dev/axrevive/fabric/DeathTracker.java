package dev.axrevive.fabric;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class DeathTracker {
    private static final Map<UUID, BlockPos> LAST_DEATH_LOCATIONS = new HashMap<>();

    private DeathTracker() {
    }

    public static void recordDeath(ServerPlayer player) {
        LAST_DEATH_LOCATIONS.put(player.getUUID(), player.blockPosition());
    }

    public static BlockPos getLastDeathLocation(UUID uuid) {
        return LAST_DEATH_LOCATIONS.get(uuid);
    }

    public static void clear(UUID uuid) {
        LAST_DEATH_LOCATIONS.remove(uuid);
    }

    public static void clearAll() {
        LAST_DEATH_LOCATIONS.clear();
    }
}
