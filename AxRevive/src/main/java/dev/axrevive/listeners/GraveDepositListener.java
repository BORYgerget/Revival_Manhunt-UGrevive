package dev.axrevive.listeners;

import com.artillexstudios.axgraves.api.events.GraveOpenEvent;
import com.artillexstudios.axgraves.grave.Grave;
import dev.axrevive.AxRevive;
import dev.axrevive.ReviveService;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;

/**
 * Watches inventories AxGraves opens for players and figures out when the
 * grave receives currency deposits, so {@link ReviveService} can act on it.
 * <p>
 * We deliberately don't cancel or interfere with any clicks/drags here -
 * players can still move items in and out of the grave completely normally.
 * We just look at the resulting inventory contents a tick later and react
 * if the currency count went up.
 */
public class GraveDepositListener implements Listener {

    private final AxRevive plugin;
    private final ReviveService reviveService;

    /** Grave inventory -> currently tracked grave session */
    private final Map<Inventory, Session> openSessions = new HashMap<>();
    /** Grave inventory -> pending deposit check task */
    private final Map<Inventory, BukkitTask> pendingChecks = new HashMap<>();

    public GraveDepositListener(AxRevive plugin, ReviveService reviveService) {
        this.plugin = plugin;
        this.reviveService = reviveService;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onGraveOpen(GraveOpenEvent event) {
        Grave grave = event.getGrave();
        Inventory gui = grave.getGui();
        Session session = new Session(grave, gui, countCurrency(gui));
        openSessions.put(gui, session);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        Session session = openSessions.get(event.getView().getTopInventory());
        if (session == null) return;

        // Coalesce rapid clicks so one-by-one deposits aren't lost when several
        // checks are queued in the same tick.
        scheduleDepositCheck(player, session);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onInventoryDrag(InventoryDragEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        Session session = openSessions.get(event.getView().getTopInventory());
        if (session == null) return;

        scheduleDepositCheck(player, session);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onInventoryClose(InventoryCloseEvent event) {
        Inventory top = event.getView().getTopInventory();
        if (top == null) return;

        Session session = openSessions.remove(top);
        if (session != null) {
            BukkitTask pending = pendingChecks.remove(top);
            if (pending != null) pending.cancel();
        }
    }

    private void scheduleDepositCheck(Player player, Session session) {
        BukkitTask existing = pendingChecks.remove(session.inventory);
        if (existing != null) {
            existing.cancel();
        }

        BukkitTask task = plugin.getServer().getScheduler().runTask(plugin, () -> {
            pendingChecks.remove(session.inventory);
            checkDeposit(player, session);
        });
        pendingChecks.put(session.inventory, task);
    }

    private void checkDeposit(Player player, Session session) {
        // the grave may have despawned/been looted empty and removed mid-session
        int newCount = countCurrency(session.inventory);
        int delta = newCount - session.lastKnownCount;
        session.lastKnownCount = newCount;

        if (delta > 0) {
            reviveService.onCurrencyDeposited(player, session.grave, delta);
        }
        // delta <= 0 (player withdrew diamonds again) - nothing to do, we simply
        // remember the new lower count as the new baseline.
    }

    private int countCurrency(Inventory inventory) {
        Material currency = plugin.getCurrencyMaterial();
        int total = 0;
        for (ItemStack item : inventory.getContents()) {
            if (item == null) continue;
            if (item.getType() == currency) total += item.getAmount();
        }
        return total;
    }

    /** Called by ReviveService right after it removes payment, so our baseline stays accurate. */
    public void notifyCurrencyRemoved(Inventory graveInventory, int amountRemoved) {
        Session session = openSessions.get(graveInventory);
        if (session == null) return;
        session.lastKnownCount = Math.max(0, session.lastKnownCount - amountRemoved);
    }

    private static final class Session {
        final Grave grave;
        final Inventory inventory;
        int lastKnownCount;

        Session(Grave grave, Inventory inventory, int lastKnownCount) {
            this.grave = grave;
            this.inventory = inventory;
            this.lastKnownCount = lastKnownCount;
        }
    }
}
