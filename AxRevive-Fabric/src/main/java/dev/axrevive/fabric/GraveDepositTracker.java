package dev.axrevive.fabric;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class GraveDepositTracker {
    private static final String GRAVE_MENU_CLASS = "dev.fagraves.gui.GraveMenu";

    private final Field containerGraveField;
    private final Field menuContainerField;
    private final Method graveOwnerIdMethod;
    private final Method graveLocationMethod;
    private final Method graveSelectedHotbarSlotMethod;
    private final Method locationResolveLevelMethod;
    private final Method locationXMethod;
    private final Method locationYMethod;
    private final Method locationZMethod;
    private final Method locationYawMethod;
    private final Method locationPitchMethod;
    private final Map<Object, GraveSession> sessions = new IdentityHashMap<>();
    private final String currencyId;

    public GraveDepositTracker() {
        try {
            Class<?> graveContainerClass = Class.forName("dev.fagraves.gui.GraveContainer");
            Class<?> graveMenuClass = Class.forName(GRAVE_MENU_CLASS);
            Class<?> graveClass = Class.forName("dev.fagraves.grave.FaGrave");
            Class<?> locationClass = Class.forName("dev.fagraves.grave.GraveLocation");

            containerGraveField = accessibleField(graveContainerClass, "grave");
            menuContainerField = accessibleField(graveMenuClass, "graveContainer");
            graveOwnerIdMethod = graveClass.getMethod("ownerId");
            graveLocationMethod = graveClass.getMethod("location");
            graveSelectedHotbarSlotMethod = graveClass.getMethod("selectedHotbarSlot");
            locationResolveLevelMethod = locationClass.getMethod("resolveLevel", MinecraftServer.class);
            locationXMethod = locationClass.getMethod("x");
            locationYMethod = locationClass.getMethod("y");
            locationZMethod = locationClass.getMethod("z");
            locationYawMethod = locationClass.getMethod("yaw");
            locationPitchMethod = locationClass.getMethod("pitch");
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Unsupported FaGraves grave inventory API", e);
        }

        String configuredCurrency = AxReviveMod.CONFIG.getCurrencyMaterial().toLowerCase(Locale.ROOT);
        currencyId = configuredCurrency.contains(":") ? configuredCurrency : "minecraft:" + configuredCurrency;
    }

    public void registerContainer(Object container) {
        sessions.put(container, createSession(container));
    }

    public void onContainerChanged(Object container) {
        GraveSession session = sessions.get(container);
        if (session == null) {
            registerContainer(container);
            return;
        }
        processDeposit(container, session, findViewer(container));
    }

    public void tick(MinecraftServer server) {
        Map<Object, ServerPlayer> activeContainers = new IdentityHashMap<>();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            AbstractContainerMenu menu = player.containerMenu;
            if (!menu.getClass().getName().equals(GRAVE_MENU_CLASS)) {
                continue;
            }

            Object container = readField(menuContainerField, menu);
            activeContainers.put(container, player);
            GraveSession session = sessions.computeIfAbsent(container, this::createSession);
            processDeposit(container, session, player);
        }

        Set<Object> openContainers = Collections.newSetFromMap(new IdentityHashMap<>());
        openContainers.addAll(activeContainers.keySet());
        sessions.keySet().removeIf(container -> !openContainers.contains(container));
    }

    private GraveSession createSession(Object container) {
        Object grave = readField(containerGraveField, container);
        UUID ownerId = (UUID) invoke(graveOwnerIdMethod, grave);
        return new GraveSession(grave, ownerId, countCurrency(container));
    }

    private void processDeposit(Object container, GraveSession session, ServerPlayer depositor) {
        int currentCount = countCurrency(container);
        if (session.processing) {
            session.lastKnownCount = currentCount;
            return;
        }

        int amountAdded = currentCount - session.lastKnownCount;
        if (amountAdded <= 0) {
            session.lastKnownCount = currentCount;
            return;
        }
        if (depositor == null) {
            return;
        }

        session.lastKnownCount = currentCount;
        session.processing = true;
        try {
            handleDeposit(container, session, depositor, amountAdded);
        } finally {
            session.processing = false;
        }
    }

    private void handleDeposit(Object container, GraveSession session, ServerPlayer depositor, int amountAdded) {
        int requiredCost = AxReviveMod.DATA_MANAGER.getCurrentCost(session.ownerId);
        int pending = AxReviveMod.DATA_MANAGER.getPendingDeposit(session.ownerId) + amountAdded;

        if (pending < requiredCost) {
            AxReviveMod.DATA_MANAGER.setPendingDeposit(session.ownerId, pending);
            sendToParties(depositor, onlineOwner(session.ownerId),
                "Revive deposit: " + pending + "/" + requiredCost + " " + currencyName() + ".");
            return;
        }

        if (!removeCurrency((Container) container, requiredCost)) {
            AxReviveMod.LOGGER.warn("Could not remove {} {} from grave for owner {}.",
                requiredCost, currencyName(), session.ownerId);
            return;
        }

        int overpaid = pending - requiredCost;
        int carryOver = AxReviveMod.CONFIG.isCarryOverExcessDeposit() ? overpaid : 0;
        AxReviveMod.DATA_MANAGER.setPendingDeposit(session.ownerId, carryOver);

        ServerPlayer owner = onlineOwner(session.ownerId);
        AxReviveMod.RUNNER_SPECTATOR_MANAGER.onRevived(session.ownerId, owner);
        DeathTracker.clear(session.ownerId);
        boolean teleported = true;
        if (owner != null && AxReviveMod.CONFIG.isTeleportOnRevive()) {
            teleported = teleportToGrave(owner, session.grave);
        }

        ServerPlayer recipient = owner != null ? owner : depositor;
        if (AxReviveMod.CONFIG.isAutoCollectRemainingItems()) {
            collectRemainingItems(recipient, (Container) container, session.grave);
        }

        depositor.closeContainer();
        if (owner != null && owner != depositor && isViewingContainer(owner, container)) {
            owner.closeContainer();
        }

        AxReviveMod.DATA_MANAGER.recordRevive(session.ownerId);
        AxReviveMod.SCOREBOARD_MANAGER.refreshCurrent();
        int nextCost = AxReviveMod.DATA_MANAGER.getCurrentCost(session.ownerId);
        String message = "Revived the grave owner for " + requiredCost + " " + currencyName()
            + ". Next revive cost: " + nextCost + ".";
        sendToParties(depositor, owner, message);
        if (!teleported) {
            AxReviveMod.sendMessage(depositor, "The payment succeeded, but the grave owner could not be teleported.");
        }
    }

    private int countCurrency(Object container) {
        if (!(container instanceof Container inventory)) {
            throw new IllegalStateException("FaGraves grave container is not a Minecraft Container");
        }

        int total = 0;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (!stack.isEmpty()
                && BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals(currencyId)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    private boolean removeCurrency(Container inventory, int amount) {
        int remaining = amount;
        for (int slot = 0; slot < inventory.getContainerSize() && remaining > 0; slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.isEmpty()
                || !BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals(currencyId)) {
                continue;
            }

            int removed = Math.min(remaining, stack.getCount());
            if (removed == stack.getCount()) {
                inventory.setItem(slot, ItemStack.EMPTY);
            } else {
                stack.shrink(removed);
                inventory.setItem(slot, stack);
            }
            remaining -= removed;
        }
        return remaining == 0;
    }

    private void collectRemainingItems(ServerPlayer recipient, Container inventory, Object grave) {
        int selectedHotbarSlot = ((Number) invoke(graveSelectedHotbarSlotMethod, grave)).intValue();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }

            ItemStack remainder = stack.copy();
            inventory.setItem(slot, ItemStack.EMPTY);
            int inventorySlot = inventorySlotForDisplaySlot(slot, selectedHotbarSlot);
            EquipmentSlot equipmentSlot = inventorySlot < 0
                ? null
                : Inventory.EQUIPMENT_SLOT_MAPPING.get(inventorySlot);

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

    private static int inventorySlotForDisplaySlot(int displaySlot, int selectedHotbarSlot) {
        if (displaySlot <= 0 || displaySlot > 40) {
            return -1;
        }
        return displaySlot <= selectedHotbarSlot ? displaySlot - 1 : displaySlot;
    }

    private boolean teleportToGrave(ServerPlayer owner, Object grave) {
        Object location = invoke(graveLocationMethod, grave);
        MinecraftServer server = AxReviveMod.getServer();
        ServerLevel level = (ServerLevel) invoke(locationResolveLevelMethod, location, server);
        if (level == null) {
            AxReviveMod.LOGGER.warn("Could not resolve grave world for owner {}.", owner.getUUID());
            return false;
        }

        double x = ((Number) invoke(locationXMethod, location)).doubleValue() + 0.5;
        double y = ((Number) invoke(locationYMethod, location)).doubleValue() + 1.0;
        double z = ((Number) invoke(locationZMethod, location)).doubleValue() + 0.5;
        float yaw = ((Number) invoke(locationYawMethod, location)).floatValue();
        float pitch = ((Number) invoke(locationPitchMethod, location)).floatValue();
        return owner.teleportTo(level, x, y, z, Set.of(), yaw, pitch, true);
    }

    private ServerPlayer onlineOwner(UUID ownerId) {
        MinecraftServer server = AxReviveMod.getServer();
        return server == null ? null : server.getPlayerList().getPlayer(ownerId);
    }

    private ServerPlayer findViewer(Object container) {
        MinecraftServer server = AxReviveMod.getServer();
        if (server == null) {
            return null;
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            AbstractContainerMenu menu = player.containerMenu;
            if (menu.getClass().getName().equals(GRAVE_MENU_CLASS)
                && readField(menuContainerField, menu) == container) {
                return player;
            }
        }
        return null;
    }

    private boolean isViewingContainer(ServerPlayer player, Object container) {
        AbstractContainerMenu menu = player.containerMenu;
        return menu.getClass().getName().equals(GRAVE_MENU_CLASS)
            && readField(menuContainerField, menu) == container;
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

    private static Field accessibleField(Class<?> owner, String name) throws NoSuchFieldException {
        Field field = owner.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    private static Object readField(Field field, Object target) {
        try {
            return field.get(target);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Unable to read FaGraves field " + field.getName(), e);
        }
    }

    private static Object invoke(Method method, Object target, Object... args) {
        try {
            return method.invoke(target, args);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Unable to call FaGraves method " + method.getName(), e);
        } catch (InvocationTargetException e) {
            throw new IllegalStateException("FaGraves method failed: " + method.getName(), e.getCause());
        }
    }

    private static final class GraveSession {
        private final Object grave;
        private final UUID ownerId;
        private int lastKnownCount;
        private boolean processing;

        private GraveSession(Object grave, UUID ownerId, int lastKnownCount) {
            this.grave = grave;
            this.ownerId = ownerId;
            this.lastKnownCount = lastKnownCount;
        }
    }
}
