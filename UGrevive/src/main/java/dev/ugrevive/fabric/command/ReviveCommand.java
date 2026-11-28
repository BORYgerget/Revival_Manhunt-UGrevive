package dev.ugrevive.fabric.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import dev.ugrevive.fabric.UGreviveMod;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

public final class ReviveCommand {
    private ReviveCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("revive")
            .executes(context -> {
                ServerPlayer player = context.getSource().getPlayer();
                return costFor(context, player.getUUID(), player.getName().getString());
            })
            .then(Commands.literal("cost")
                .executes(context -> {
                    ServerPlayer player = context.getSource().getPlayer();
                    return costFor(context, player.getUUID(), player.getName().getString());
                })
                .then(Commands.argument("player", StringArgumentType.word())
                    .executes(context -> costFor(context,
                        resolvePlayerUuid(context.getArgument("player", String.class)),
                        context.getArgument("player", String.class)))))
            .then(Commands.literal("reset")
                .executes(context -> {
                    ServerPlayer player = context.getSource().getPlayer();
                    return resetFor(context, player.getUUID(), player.getName().getString());
                })
                .then(Commands.literal("all")
                    .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                    .executes(context -> resetAll(context)))
                .then(Commands.argument("player", StringArgumentType.word())
                    .executes(context -> resetFor(context,
                        resolvePlayerUuid(context.getArgument("player", String.class)),
                        context.getArgument("player", String.class)))))
            .then(Commands.literal("status")
                .executes(context -> {
                    ServerPlayer player = context.getSource().getPlayer();
                    return statusFor(context, player.getUUID(), player.getName().getString());
                })));
    }

    private static int costFor(CommandContext<CommandSourceStack> context, UUID targetUuid, String targetName) {
        int cost = UGreviveMod.DATA_MANAGER.getCurrentCost(targetUuid);
        context.getSource().sendSuccess(
            () -> Component.literal("Current revive cost for " + targetName + ": " + cost),
            false
        );
        return Command.SINGLE_SUCCESS;
    }

    private static int resetFor(CommandContext<CommandSourceStack> context, UUID targetUuid, String targetName) {
        UGreviveMod.DATA_MANAGER.reset(targetUuid);
        UGreviveMod.SCOREBOARD_MANAGER.refreshCurrent();
        context.getSource().sendSuccess(
            () -> Component.literal("Revive cost reset for " + targetName + "."),
            false
        );
        return Command.SINGLE_SUCCESS;
    }

    private static int resetAll(CommandContext<CommandSourceStack> context) {
        UGreviveMod.DATA_MANAGER.resetAll();
        UGreviveMod.SCOREBOARD_MANAGER.refreshCurrent();
        context.getSource().sendSuccess(
            () -> Component.literal("Revive costs reset for all players."),
            true
        );
        return Command.SINGLE_SUCCESS;
    }

    private static int statusFor(CommandContext<CommandSourceStack> context, UUID targetUuid, String targetName) {
        int cost = UGreviveMod.DATA_MANAGER.getCurrentCost(targetUuid);
        context.getSource().sendSuccess(
            () -> Component.literal(targetName + " has current revive cost " + cost + "."),
            false
        );
        return Command.SINGLE_SUCCESS;
    }

    private static UUID resolvePlayerUuid(String playerName) {
        ServerPlayer player = UGreviveMod.getServer() != null
            ? UGreviveMod.getServer().getPlayerList().getPlayerByName(playerName)
            : null;
        if (player == null) {
            return UUID.nameUUIDFromBytes(("OfflinePlayer:" + playerName).getBytes());
        }
        return player.getUUID();
    }
}
