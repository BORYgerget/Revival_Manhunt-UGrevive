package dev.ugrevive.fabric;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public final class ManhuntCompassManager {
    private final Map<UUID, Map<ResourceKey<Level>, BlockPos>> lastPortals = new HashMap<>();

    public void recordPortalEntry(ServerPlayer player, ServerLevel source, BlockPos portalPosition) {
        if (!ManhuntIntegration.isRunner(player)) {
            return;
        }

        lastPortals.computeIfAbsent(player.getUUID(), ignored -> new HashMap<>())
            .put(source.dimension(), portalPosition.immutable());
    }

    public void onCompassUse(Player user, Level world, InteractionHand hand) {
        if (world.isClientSide() || !(user instanceof ServerPlayer player)
            || ManhuntIntegration.isLocatorMode()) {
            return;
        }

        ItemStack compass = player.getItemInHand(hand);
        if (!isHunterCompass(compass)) {
            return;
        }

        MinecraftServer server = UGreviveMod.getServer();
        if (server == null) {
            return;
        }

        List<ServerPlayer> runners = ManhuntIntegration.onlineRunners(server);
        for (ServerPlayer runner : runners) {
            if (runner.level().dimension().equals(player.level().dimension())) {
                return;
            }
        }

        PortalTarget target = closestPortal(player, runners);
        if (target == null) {
            return;
        }

        compass.set(DataComponents.LODESTONE_TRACKER, new LodestoneTracker(
            Optional.of(GlobalPos.of(player.level().dimension(), target.position)),
            true
        ));
        compass.set(DataComponents.CUSTOM_NAME,
            Component.literal("Tracking " + target.runner.getName().getString() + "'s portal"));
        player.getInventory().setChanged();
        player.containerMenu.broadcastChanges();
    }

    public void clear() {
        lastPortals.clear();
    }

    private PortalTarget closestPortal(ServerPlayer player, List<ServerPlayer> runners) {
        Map<ResourceKey<Level>, BlockPos> portalsInDimension;
        PortalTarget closest = null;
        double closestDistance = Double.POSITIVE_INFINITY;

        for (ServerPlayer runner : runners) {
            portalsInDimension = lastPortals.get(runner.getUUID());
            if (portalsInDimension == null) {
                continue;
            }

            BlockPos position = portalsInDimension.get(player.level().dimension());
            if (position == null) {
                continue;
            }

            double distance = player.distanceToSqr(
                position.getX() + 0.5,
                position.getY() + 0.5,
                position.getZ() + 0.5
            );
            if (distance < closestDistance) {
                closestDistance = distance;
                closest = new PortalTarget(runner, position);
            }
        }
        return closest;
    }

    private boolean isHunterCompass(ItemStack stack) {
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData == null) {
            return false;
        }

        var tags = customData.copyTag();
        return tags.contains("huntercompass") || tags.contains("Manhunt_tracker");
    }

    private record PortalTarget(ServerPlayer runner, BlockPos position) {
    }
}
