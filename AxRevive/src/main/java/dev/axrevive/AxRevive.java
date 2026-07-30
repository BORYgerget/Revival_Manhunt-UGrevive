package dev.axrevive;

import dev.axrevive.commands.ReviveCommand;
import dev.axrevive.data.ReviveDataManager;
import dev.axrevive.listeners.GraveDepositListener;
import dev.axrevive.listeners.PlayerJoinListener;
import dev.axrevive.scoreboard.ReviveScoreboardManager;
import org.bukkit.Material;
import org.bukkit.plugin.java.JavaPlugin;

public class AxRevive extends JavaPlugin {

    private ReviveDataManager dataManager;
    private ReviveService reviveService;
    private ReviveScoreboardManager scoreboardManager;
    private Messages messages;

    @Override
    public void onEnable() {
        if (getServer().getPluginManager().getPlugin("AxGraves") == null) {
            getLogger().severe("AxGraves was not found! AxRevive requires AxGraves to function. Disabling.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        saveDefaultConfig();
        messages = new Messages(this);

        dataManager = new ReviveDataManager(this);
        dataManager.load();

        reviveService = new ReviveService(this, dataManager);

        GraveDepositListener depositListener = new GraveDepositListener(this, reviveService);
        reviveService.setDepositListener(depositListener);
        getServer().getPluginManager().registerEvents(depositListener, this);
        getServer().getPluginManager().registerEvents(new PlayerJoinListener(this), this);

        scoreboardManager = new ReviveScoreboardManager(this);
        scoreboardManager.start();

        ReviveCommand command = new ReviveCommand(this);
        getCommand("revive").setExecutor(command);
        getCommand("revive").setTabCompleter(command);

        getLogger().info("AxRevive enabled - hooked into AxGraves.");
    }

    @Override
    public void onDisable() {
        if (dataManager != null) dataManager.save();
        if (scoreboardManager != null) scoreboardManager.stop();
    }

    public ReviveDataManager getDataManager() {
        return dataManager;
    }

    public ReviveScoreboardManager getScoreboardManager() {
        return scoreboardManager;
    }

    public Messages getMessages() {
        return messages;
    }

    public Material getCurrencyMaterial() {
        String name = getConfig().getString("currency-material", "DIAMOND");
        Material material = Material.matchMaterial(name);
        return material != null ? material : Material.DIAMOND;
    }

    public int getBaseCost() {
        return Math.max(1, getConfig().getInt("base-cost", 1));
    }

    public int getCostMultiplier() {
        return Math.max(2, getConfig().getInt("cost-multiplier", 2));
    }

    public int getMaxCost() {
        return getConfig().getInt("max-cost", -1);
    }

    public boolean isAutoCollectRemainingItems() {
        return getConfig().getBoolean("auto-collect-remaining-items", true);
    }

    public boolean isTeleportOnRevive() {
        return getConfig().getBoolean("teleport-on-revive", true);
    }

    public boolean isCarryOverExcessDeposit() {
        return getConfig().getBoolean("carry-over-excess-deposit", true);
    }
}
