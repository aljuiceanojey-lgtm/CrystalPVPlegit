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

    public boolean crystalEnabled = false;

    public boolean smartMode = true;
    public boolean smartDamage = true;

    public boolean autoCrystal = true;
    public boolean autoAnchor = true;

    public boolean autoSwap = true;
    public boolean swapBack = true;

    public boolean ghostBlocks = true;
    public boolean antiSuicide = true;

    public boolean playerOnly = true;

    public double targetRange = 5.0;
    public double minDamage = 8.0;
    public double maxSelfDamage = 4.0;

    public int ghostOpacity = 35;

    public static ClientConfig load() {

        try {
            if (Files.exists(FILE)) {

                ClientConfig config = GSON.fromJson(
                        Files.readString(FILE),
                        ClientConfig.class
                );

                if (config != null) {
                    return config;
                }
            }
        } catch (Exception e) {
            PremiumClient.LOGGER.error(
                    "Failed to load configuration", e
            );
        }

        ClientConfig config = new ClientConfig();
        config.save();

        return config;
    }

    public void save() {

        try {

            Files.createDirectories(FILE.getParent());

            Files.writeString(
                    FILE,
                    GSON.toJson(this)
            );

        } catch (IOException e) {

            PremiumClient.LOGGER.error(
                    "Failed to save configuration", e
            );
        }
    }
}
