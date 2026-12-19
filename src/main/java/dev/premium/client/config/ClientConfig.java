package dev.premium.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import dev.premium.client.PremiumClient;

import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

import java.io.IOException;

public class ClientConfig {

    private static final Gson GSON =
            new GsonBuilder()
                    .setPrettyPrinting()
                    .create();

    private static final Path FILE =
            FabricLoader.getInstance()
                    .getConfigDir()
                    .resolve("premiumclient.json");

    // Crystal and Anchor

    public boolean crystalEnabled = false;

    public boolean autoCrystal = true;

    public boolean autoAnchor = true;

    public boolean autoSwap = true;

    public boolean swapBack = true;

    // Totem

    public boolean autoTotem = true;

    public boolean autoInventory = true;

    // Sword

    public boolean autoSword = true;

    public boolean swordSwapBack = true;

    // Smart Mode

    public boolean smartMode = true;

    public boolean smartDamage = true;

    public boolean antiSuicide = true;

    public boolean playerOnly = true;

    // Visuals

    public boolean ghostBlocks = true;

    public int ghostOpacity = 35;

    // Damage settings

    public double targetRange = 5.0;

    public double minDamage = 8.0;

    public double maxSelfDamage = 4.0;

    public static ClientConfig load() {

        try {

            if (Files.exists(FILE)) {

                ClientConfig config =
                        GSON.fromJson(
                                Files.readString(FILE),
                                ClientConfig.class
                        );

                if (config != null) {

                    config.validate();

                    return config;
                }
            }

        } catch (Exception e) {

            PremiumClient.LOGGER.error(
                    "Unable to load configuration",
                    e
            );
        }

        ClientConfig config =
                new ClientConfig();

        config.save();

        return config;
    }

    private void validate() {

        ghostOpacity = Math.max(
                5,
                Math.min(80, ghostOpacity)
        );

        targetRange = Math.max(
                1.0,
                Math.min(10.0, targetRange)
        );

        minDamage = Math.max(
                0.0,
                Math.min(100.0, minDamage)
        );

        maxSelfDamage = Math.max(
                0.0,
                Math.min(100.0, maxSelfDamage)
        );
    }

    public void save() {

        try {

            validate();

            Files.createDirectories(
                    FILE.getParent()
            );

            Files.writeString(
                    FILE,
                    GSON.toJson(this)
            );

        } catch (IOException e) {

            PremiumClient.LOGGER.error(
                    "Unable to save configuration",
                    e
            );
        }
    }
}
