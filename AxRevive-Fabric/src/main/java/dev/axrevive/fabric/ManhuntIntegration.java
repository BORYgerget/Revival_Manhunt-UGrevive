package dev.axrevive.fabric;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public final class ManhuntIntegration {
    private static final ManhuntIntegration INSTANCE = new ManhuntIntegration();

    private final Method isRunnerMethod;
    private final Method isLocatorModeMethod;

    private ManhuntIntegration() {
        if (!FabricLoader.getInstance().isModLoaded("manhunt")) {
            isRunnerMethod = null;
            isLocatorModeMethod = null;
            return;
        }

        try {
            Class<?> runnersClass = Class.forName("com.alphaduck.manhunt.Runners");
            Class<?> manhuntClass = Class.forName("com.alphaduck.manhunt.ManHunt");
            isRunnerMethod = runnersClass.getMethod("isRunner", String.class);
            isLocatorModeMethod = manhuntClass.getMethod("isLocatorMode");
        } catch (ClassNotFoundException | NoSuchMethodException e) {
            throw new IllegalStateException("Unsupported ManHunt integration API", e);
        }
    }

    public static boolean isAvailable() {
        return INSTANCE.isRunnerMethod != null;
    }

    public static boolean isRunner(ServerPlayer player) {
        if (!isAvailable()) {
            return false;
        }
        return invokeBoolean(INSTANCE.isRunnerMethod, player.getUUID().toString());
    }

    public static boolean isLocatorMode() {
        return !isAvailable() || invokeBoolean(INSTANCE.isLocatorModeMethod);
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

    private static boolean invokeBoolean(Method method, Object... arguments) {
        try {
            return (Boolean) method.invoke(null, arguments);
        } catch (IllegalAccessException | InvocationTargetException e) {
            throw new IllegalStateException("Unable to query ManHunt state", e);
        }
    }
}
