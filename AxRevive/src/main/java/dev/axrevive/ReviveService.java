package dev.axrevive;

import com.artillexstudios.axgraves.grave.Grave;
import dev.axrevive.data.ReviveDataManager;
import dev.axrevive.listeners.GraveDepositListener;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

/**
 * The actual "pay diamonds, get revived" logic, kept separate from the
 * listener so it can also be triggered from a command/GUI later if wanted.
 */
public class ReviveService {

    private final AxRevive plugin;
    private final ReviveDataManager data;
    private GraveDepositListener depositListener; // set after construction, see AxRevive#onEnable

    public ReviveService(AxRevive plugin, ReviveDataManager data) {
        this.plugin = plugin;
        this.data = data;
    }

    public void setDepositListener(GraveDepositListener depositListener) {
        this.depositListener = depositListener;
    }

    /**
     * Called whenever the deposit listener notices a grave received more
     * currency items since it last checked.
     */
    public void onCurrencyDeposited(Player depositor, Grave grave, int amountAdded) {
        OfflinePlayer graveOwner = grave.getPlayer();
        UUID uuid = graveOwner.getUniqueId();
        Player onlineOwner = graveOwner.getPlayer();

        int baseCost = plugin.getBaseCost();
        int multiplier = plugin.getCostMultiplier();
        int maxCost = plugin.getMaxCost();
        int requiredCost = data.getCurrentCost(uuid, baseCost);

        int pending = data.getPendingDeposit(uuid) + amountAdded;

        if (pending < requiredCost) {
            data.setPendingDeposit(uuid, pending);
            sendProgress(depositor, onlineOwner, pending, requiredCost);
            return;
        }

        // enough has been deposited - take the payment and revive them.
        int overpaid = pending - requiredCost;
        boolean removed = removeCurrency(grave.getGui(), requiredCost);
        if (!removed) {
            // shouldn't normally happen since we just counted them, but bail safely
            return;
        }
        if (depositListener != null) {
            depositListener.notifyCurrencyRemoved(grave.getGui(), requiredCost);
        }

        int carryOver = plugin.isCarryOverExcessDeposit() ? overpaid : 0;
        data.setPendingDeposit(uuid, carryOver);

        performRevive(depositor, onlineOwner, grave);

        data.recordRevive(uuid, baseCost, multiplier, maxCost);
        int nextCost = data.getCurrentCost(uuid, baseCost);

        sendRevived(depositor, onlineOwner, requiredCost, nextCost);

        plugin.getScoreboardManager().refresh();
    }

    private void sendProgress(Player depositor, Player onlineOwner, int pending, int requiredCost) {
        plugin.getMessages().send(depositor, "deposit-progress",
                "%deposited%", String.valueOf(pending),
                "%needed%", String.valueOf(requiredCost));
        if (onlineOwner != null && !onlineOwner.getUniqueId().equals(depositor.getUniqueId())) {
            plugin.getMessages().send(onlineOwner, "deposit-progress",
                    "%deposited%", String.valueOf(pending),
                    "%needed%", String.valueOf(requiredCost));
        }
    }

    private void sendRevived(Player depositor, Player onlineOwner, int requiredCost, int nextCost) {
        plugin.getMessages().send(depositor, "revived",
                "%cost%", String.valueOf(requiredCost),
                "%next-cost%", String.valueOf(nextCost));
        if (onlineOwner != null && !onlineOwner.getUniqueId().equals(depositor.getUniqueId())) {
            plugin.getMessages().send(onlineOwner, "revived",
                    "%cost%", String.valueOf(requiredCost),
                    "%next-cost%", String.valueOf(nextCost));
        }
    }

    private void performRevive(Player depositor, Player reviveTarget, Grave grave) {
        Player target = reviveTarget != null ? reviveTarget : depositor;

        if (plugin.isAutoCollectRemainingItems()) {
            collectRemainingItems(target, grave.getGui());
        }

        if (plugin.isTeleportOnRevive() && reviveTarget != null) {
            reviveTarget.teleport(grave.getLocation().clone().add(0.5, 0, 0.5));
        }

        depositor.closeInventory();
        if (reviveTarget != null && !reviveTarget.getUniqueId().equals(depositor.getUniqueId())) {
            reviveTarget.closeInventory();
        }
    }

    private void collectRemainingItems(Player player, Inventory gui) {
        ItemStack[] contents = gui.getContents();
        for (int i = 0; i < contents.length; i++) {
            ItemStack item = contents[i];
            if (item == null || item.getType() == Material.AIR) continue;

            java.util.Map<Integer, ItemStack> leftover = player.getInventory().addItem(item);
            if (leftover.isEmpty()) {
                gui.setItem(i, null);
            } else {
                // inventory was full - drop what didn't fit at the player's feet
                ItemStack remaining = leftover.values().iterator().next();
                player.getWorld().dropItemNaturally(player.getLocation(), remaining);
                gui.setItem(i, null);
            }
        }
    }

    /** Removes exactly {@code amount} of the currency material from the inventory. */
    private boolean removeCurrency(Inventory inventory, int amount) {
        Material currency = plugin.getCurrencyMaterial();
        int remaining = amount;

        ItemStack[] contents = inventory.getContents();
        for (int i = 0; i < contents.length && remaining > 0; i++) {
            ItemStack item = contents[i];
            if (item == null || item.getType() != currency) continue;

            int take = Math.min(remaining, item.getAmount());
            item.setAmount(item.getAmount() - take);
            if (item.getAmount() <= 0) {
                inventory.setItem(i, null);
            } else {
                inventory.setItem(i, item);
            }
            remaining -= take;
        }

        return remaining == 0;
    }
}
