package dev.axrevive.fabric;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class AxReviveConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("axrevive.json");

    private int baseCost = 1;
    private int multiplier = 2;
    private int maxCost = -1;
    private String currencyMaterial = "minecraft:diamond";
    private boolean autoCollectRemainingItems = true;
    private boolean teleportOnRevive = true;
    private boolean carryOverExcessDeposit = true;

    public static AxReviveConfig load() {
        AxReviveConfig config = new AxReviveConfig();
        if (Files.exists(CONFIG_PATH)) {
            try {
                String json = Files.readString(CONFIG_PATH, StandardCharsets.UTF_8);
                AxReviveConfig loaded = GSON.fromJson(json, AxReviveConfig.class);
                if (loaded != null) {
                    config = loaded;
                }
            } catch (IOException e) {
                throw new IllegalStateException("Unable to read AxRevive config", e);
            }
        } else {
            save(config);
        }
        return config;
    }

    public static void save(AxReviveConfig config) {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(config, AxReviveConfig.class), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to save AxRevive config", e);
        }
    }

    public int getBaseCost() {
        return Math.max(1, baseCost);
    }

    public void setBaseCost(int baseCost) {
        this.baseCost = baseCost;
    }

    public int getMultiplier() {
        return Math.max(2, multiplier);
    }

    public void setMultiplier(int multiplier) {
        this.multiplier = multiplier;
    }

    public int getMaxCost() {
        return maxCost;
    }

    public void setMaxCost(int maxCost) {
        this.maxCost = maxCost;
    }

    public String getCurrencyMaterial() {
        return currencyMaterial == null || currencyMaterial.isBlank()
            ? "minecraft:diamond"
            : currencyMaterial.trim();
    }

    public void setCurrencyMaterial(String currencyMaterial) {
        this.currencyMaterial = currencyMaterial;
    }

    public boolean isAutoCollectRemainingItems() {
        return autoCollectRemainingItems;
    }

    public void setAutoCollectRemainingItems(boolean autoCollectRemainingItems) {
        this.autoCollectRemainingItems = autoCollectRemainingItems;
    }

    public boolean isTeleportOnRevive() {
        return teleportOnRevive;
    }

    public void setTeleportOnRevive(boolean teleportOnRevive) {
        this.teleportOnRevive = teleportOnRevive;
    }

    public boolean isCarryOverExcessDeposit() {
        return carryOverExcessDeposit;
    }

    public void setCarryOverExcessDeposit(boolean carryOverExcessDeposit) {
        this.carryOverExcessDeposit = carryOverExcessDeposit;
    }
}
