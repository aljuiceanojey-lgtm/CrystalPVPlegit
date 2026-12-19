package dev.premium.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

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

    // Combat modules

    public boolean crystalEnabled = false;

    public boolean autoCrystal = true;

    public boolean autoAnchor = true;

    public boolean autoTotem = true;

    public boolean autoSword = true;

    // Inventory settings

    public boolean autoInventory = true;

    public boolean autoSwap = true;

    public boolean swapBack = true;

    public boolean swordSwapBack = true;

    // Smart settings

    public boolean smartMode = true;

    public boolean smartDamage = true;

    public boolean antiSuicide = true;

    public boolean playerOnly = true;

    // Visual settings

    public boolean ghostBlocks = true;

    public int ghostOpacity = 35;

    // Damage settings

    public double targetRange = 5.0;

    public double minDamage = 8.0;

    public double maxSelfDamage = 4.0;

    public static ClientConfig load() {

        if (Files.exists(FILE)) {

            try {

                String json =
                        Files.readString(FILE);

                ClientConfig config =
                        GSON.fromJson(
                                json,
                                ClientConfig.class
                        );

                if (config != null) {

                    return config;
                }

            } catch (Exception exception) {

                System.err.println(
                        "[Premium] Configuration load failed"
                );

                exception.printStackTrace();
            }
        }

        ClientConfig config =
                new ClientConfig();

        config.save();

        return config;
    }

    public void save() {

        try {

            Files.createDirectories(
                    FILE.getParent()
            );

            Files.writeString(
                    FILE,
                    GSON.toJson(this)
            );

        } catch (IOException exception) {

            System.err.println(
                    "[Premium] Configuration save failed"
            );

            exception.printStackTrace();
        }
    }
}
