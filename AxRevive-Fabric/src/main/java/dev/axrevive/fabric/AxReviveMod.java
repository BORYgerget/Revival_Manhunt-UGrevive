package dev.axrevive.fabric;

import dev.axrevive.fabric.command.ReviveCommand;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AxReviveMod implements ModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("AxRevive");
    public static final AxReviveConfig CONFIG = AxReviveConfig.load();
    public static final ReviveDataManager DATA_MANAGER = new ReviveDataManager();
    public static final GraveDepositTracker DEPOSIT_TRACKER = new GraveDepositTracker();
    public static final ReviveScoreboardManager SCOREBOARD_MANAGER = new ReviveScoreboardManager();
    public static final RunnerSpectatorManager RUNNER_SPECTATOR_MANAGER = new RunnerSpectatorManager();
    public static final ManhuntCompassManager MANHUNT_COMPASS_MANAGER = new ManhuntCompassManager();
    private static MinecraftServer server;

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            ReviveCommand.register(dispatcher);
            dispatcher.register(Commands.literal("revive")
                .then(Commands.literal("help")
                    .executes(context -> {
                        context.getSource().sendSuccess(
                            () -> Component.literal("/revive cost [player] | /revive reset [player] | /revive status"),
                            false
                        );
                        return 1;
                    })));
        });

        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, damageSource, damageAmount) -> {
            if (entity instanceof ServerPlayer player) {
                DeathTracker.recordDeath(player);
                RUNNER_SPECTATOR_MANAGER.recordDeath(player);
            }
            return true;
        });

        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) ->
            RUNNER_SPECTATOR_MANAGER.afterRespawn(newPlayer)
        );
        ServerPlayerEvents.JOIN.register(RUNNER_SPECTATOR_MANAGER::onPlayerJoin);
        UseItemCallback.EVENT.register((player, world, hand) -> {
            MANHUNT_COMPASS_MANAGER.onCompassUse(player, world, hand);
            return InteractionResult.PASS;
        });

        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            setServer(server);
            SCOREBOARD_MANAGER.refreshCurrent();
        });
        ServerTickEvents.END_SERVER_TICK.register(DEPOSIT_TRACKER::tick);
        ServerTickEvents.END_SERVER_TICK.register(SCOREBOARD_MANAGER::tick);
        LOGGER.info("AxRevive Fabric mod initialized.");
    }

    public static MinecraftServer getServer() {
        return server;
    }

    public static void setServer(MinecraftServer serverInstance) {
        server = serverInstance;
    }

    public static void onWorldReset() {
        if (server == null) {
            throw new IllegalStateException("World reset completed before the server started");
        }

        DATA_MANAGER.resetAll();
        SCOREBOARD_MANAGER.refreshCurrent();
        RUNNER_SPECTATOR_MANAGER.onWorldReset(server);
        MANHUNT_COMPASS_MANAGER.clear();
        DeathTracker.clearAll();
    }

    public static void sendMessage(ServerPlayer player, String text) {
        if (player != null) {
            player.sendSystemMessage(Component.literal(text));
        }
    }
}
