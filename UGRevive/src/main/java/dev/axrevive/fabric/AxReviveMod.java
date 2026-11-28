package dev.axrevive.fabric;

import dev.axrevive.fabric.command.ReviveCommand;
import dev.axrevive.fabric.mixin.FoodDataAccessor;
import eu.pb4.graves.GravesApi;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.level.border.WorldBorder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collection;

public class AxReviveMod implements ModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("UGRevive");
    public static final AxReviveConfig CONFIG = AxReviveConfig.load();
    public static final ReviveDataManager DATA_MANAGER = new ReviveDataManager();
    public static final GraveDepositTracker DEPOSIT_TRACKER = new GraveDepositTracker();
    public static final ReviveScoreboardManager SCOREBOARD_MANAGER = new ReviveScoreboardManager();
    public static final RunnerSpectatorManager RUNNER_SPECTATOR_MANAGER = new RunnerSpectatorManager();
    public static final ManhuntCompassManager MANHUNT_COMPASS_MANAGER = new ManhuntCompassManager();
    private static MinecraftServer server;
    private static BorderSnapshot borderSnapshot;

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
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (world.isClientSide() || !(player instanceof ServerPlayer serverPlayer)) {
                return InteractionResult.PASS;
            }

            var heldItem = player.getItemInHand(hand);
            if (!DEPOSIT_TRACKER.isCurrency(heldItem)) {
                return InteractionResult.PASS;
            }

            var grave = GravesApi.getGraveAt(world.dimension().identifier(), hitResult.getBlockPos());
            if (grave.isEmpty()) {
                return InteractionResult.PASS;
            }

            DEPOSIT_TRACKER.deposit(grave.get(), serverPlayer, hand);
            return InteractionResult.SUCCESS;
        });

        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            setServer(server);
            SCOREBOARD_MANAGER.refreshCurrent();
        });
        ServerTickEvents.END_SERVER_TICK.register(SCOREBOARD_MANAGER::tick);
        LOGGER.info("UGRevive Fabric mod initialized.");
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

        restoreWorldBorder();
        DATA_MANAGER.resetAll();
        SCOREBOARD_MANAGER.refreshCurrent();
        RUNNER_SPECTATOR_MANAGER.onWorldReset(server);
        MANHUNT_COMPASS_MANAGER.clear();
        DeathTracker.clearAll();
        resetOnlinePlayers();
    }

    public static void beforeWorldReset() {
        if (server == null) {
            throw new IllegalStateException("World reset started before the server started");
        }

        WorldBorder border = server.overworld().getWorldBorder();
        borderSnapshot = new BorderSnapshot(new WorldBorder.Settings(border), border.getAbsoluteMaxSize());
    }

    private static void restoreWorldBorder() {
        if (borderSnapshot == null) {
            LOGGER.warn("No world border snapshot was captured before WorldReset completed.");
            return;
        }

        borderSnapshot.restore(server.overworld().getWorldBorder(), server.overworld().getGameTime());
        borderSnapshot = null;
    }

    private static void resetOnlinePlayers() {
        Collection<AdvancementHolder> allAdvancements = server.getAdvancements().getAllAdvancements();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            player.setHealth(player.getMaxHealth());

            FoodData food = player.getFoodData();
            food.setFoodLevel(20);
            food.setSaturation(5.0F);
            ((FoodDataAccessor) (Object) food).axrevive$setExhaustionLevel(0.0F);

            PlayerAdvancements advancements = player.getAdvancements();
            for (AdvancementHolder advancement : allAdvancements) {
                AdvancementProgress progress = advancements.getOrStartProgress(advancement);
                ArrayList<String> completedCriteria = new ArrayList<>();
                progress.getCompletedCriteria().forEach(completedCriteria::add);
                for (String criterion : completedCriteria) {
                    advancements.revoke(advancement, criterion);
                }
            }
            advancements.flushDirty(player, true);
        }
    }

    private record BorderSnapshot(WorldBorder.Settings settings, int absoluteMaxSize) {
        private void restore(WorldBorder border, long gameTime) {
            border.setAbsoluteMaxSize(absoluteMaxSize);
            border.setCenter(settings.centerX(), settings.centerZ());
            border.setDamagePerBlock(settings.damagePerBlock());
            border.setSafeZone(settings.safeZone());
            border.setWarningBlocks(settings.warningBlocks());
            border.setWarningTime(settings.warningTime());
            if (settings.lerpTime() > 0) {
                border.lerpSizeBetween(
                    settings.size(),
                    settings.lerpTarget(),
                    settings.lerpTime(),
                    gameTime
                );
            } else {
                border.setSize(settings.size());
            }
        }
    }

    public static void sendMessage(ServerPlayer player, String text) {
        if (player != null) {
            player.sendSystemMessage(Component.literal(text));
        }
    }
}
