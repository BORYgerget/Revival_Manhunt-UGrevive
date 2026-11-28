package dev.axrevive.fabric;

import eu.pb4.graves.grave.Grave;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public final class GraveDepositTracker {
    private final String currencyId;

    public GraveDepositTracker() {
        String configuredCurrency = AxReviveMod.CONFIG.getCurrencyMaterial().toLowerCase(Locale.ROOT);
        currencyId = configuredCurrency.contains(":") ? configuredCurrency : "minecraft:" + configuredCurrency;
    }

    public boolean isCurrency(ItemStack stack) {
        return !stack.isEmpty()
            && BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals(currencyId);
    }

    public void deposit(Grave grave, ServerPlayer depositor, InteractionHand hand) {
        ItemStack payment = depositor.getItemInHand(hand);
        if (!isCurrency(payment)) {
            return;
        }

        UUID ownerId = grave.getProfile().id();
        int requiredCost = AxReviveMod.DATA_MANAGER.getCurrentCost(ownerId);
        int alreadyDeposited = AxReviveMod.DATA_MANAGER.getPendingDeposit(ownerId);
        int offered = payment.getCount();
        int accepted = AxReviveMod.CONFIG.isCarryOverExcessDeposit()
            ? offered
            : Math.min(offered, Math.max(0, requiredCost - alreadyDeposited));

        if (accepted > 0) {
            payment.shrink(accepted);
            depositor.setItemInHand(hand, payment.isEmpty() ? ItemStack.EMPTY : payment);
            depositor.containerMenu.broadcastChanges();
        } else if (alreadyDeposited < requiredCost) {
            return;
        }

        processDeposit(grave, ownerId, depositor, accepted);
    }

    private void processDeposit(Grave grave, UUID ownerId, ServerPlayer depositor, int amountAdded) {
        int requiredCost = AxReviveMod.DATA_MANAGER.getCurrentCost(ownerId);
        long pending = (long) AxReviveMod.DATA_MANAGER.getPendingDeposit(ownerId) + amountAdded;

        if (pending < requiredCost) {
            AxReviveMod.DATA_MANAGER.setPendingDeposit(ownerId, (int) pending);
            sendToParties(depositor, onlineOwner(ownerId),
                "Revive deposit: " + pending + "/" + requiredCost + " " + currencyName() + ".");
            return;
        }

        int overpaid = (int) Math.min(pending - requiredCost, Integer.MAX_VALUE);
        int carryOver = AxReviveMod.CONFIG.isCarryOverExcessDeposit() ? overpaid : 0;
        AxReviveMod.DATA_MANAGER.setPendingDeposit(ownerId, carryOver);

        ServerPlayer owner = onlineOwner(ownerId);
        AxReviveMod.RUNNER_SPECTATOR_MANAGER.onRevived(ownerId, owner);
        DeathTracker.clear(ownerId);
        boolean teleported = owner == null || !AxReviveMod.CONFIG.isTeleportOnRevive()
            || teleportToGrave(owner, grave);

        ServerPlayer recipient = owner != null ? owner : depositor;
        if (AxReviveMod.CONFIG.isAutoCollectRemainingItems()) {
            collectRemainingItems(recipient, grave);
        }

        AxReviveMod.DATA_MANAGER.recordRevive(ownerId);
        AxReviveMod.SCOREBOARD_MANAGER.refreshCurrent();
        int nextCost = AxReviveMod.DATA_MANAGER.getCurrentCost(ownerId);
        String message = "Revived the grave owner for " + requiredCost + " " + currencyName()
            + ". Next revive cost: " + nextCost + ".";
        sendToParties(depositor, owner, message);
        if (!teleported) {
            AxReviveMod.sendMessage(depositor, "The payment succeeded, but the grave owner could not be teleported.");
        }
    }

    private void collectRemainingItems(ServerPlayer recipient, Grave grave) {
        Container inventory = grave.asInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }

            int originalSlot = grave.getItems().get(slot).slot();
            ItemStack remainder = stack.copy();
            inventory.setItem(slot, ItemStack.EMPTY);
            EquipmentSlot equipmentSlot = originalSlot < 0
                ? null
                : Inventory.EQUIPMENT_SLOT_MAPPING.get(originalSlot);

            if (equipmentSlot != null && (equipmentSlot.isArmor() || equipmentSlot == EquipmentSlot.OFFHAND)) {
                ItemStack displaced = recipient.getItemBySlot(equipmentSlot);
                recipient.setItemSlot(equipmentSlot, remainder);
                if (!displaced.isEmpty()) {
                    storeOrDrop(recipient, displaced);
                }
            } else {
                storeOrDrop(recipient, remainder);
            }
        }
    }

    private void storeOrDrop(ServerPlayer recipient, ItemStack stack) {
        recipient.getInventory().add(stack);
        if (!stack.isEmpty()) {
            ServerLevel level = (ServerLevel) recipient.level();
            level.addFreshEntity(new ItemEntity(
                level, recipient.getX(), recipient.getY(), recipient.getZ(), stack
            ));
        }
    }

    private boolean teleportToGrave(ServerPlayer owner, Grave grave) {
        var location = grave.getLocation();
        MinecraftServer server = AxReviveMod.getServer();
        ServerLevel level = server.getLevel(ResourceKey.create(Registries.DIMENSION, location.world()));
        if (level == null) {
            AxReviveMod.LOGGER.warn("Could not resolve grave world for owner {}.", owner.getUUID());
            return false;
        }

        return owner.teleportTo(
            level,
            location.x() + 0.5,
            location.y() + 1.0,
            location.z() + 0.5,
            Set.of(),
            owner.getYRot(),
            owner.getXRot(),
            true
        );
    }

    private ServerPlayer onlineOwner(UUID ownerId) {
        MinecraftServer server = AxReviveMod.getServer();
        return server == null ? null : server.getPlayerList().getPlayer(ownerId);
    }

    private String currencyName() {
        return currencyId.substring(currencyId.indexOf(':') + 1);
    }

    private void sendToParties(ServerPlayer depositor, ServerPlayer owner, String message) {
        AxReviveMod.sendMessage(depositor, message);
        if (owner != null && owner != depositor) {
            AxReviveMod.sendMessage(owner, message);
        }
    }
}
