package dev.premium.client;

import net.fabricmc.api.ClientModInitializer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PremiumClient implements ClientModInitializer {

    public static final String MOD_ID = "premiumclient";

    public static final Logger LOGGER =
            LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {

        LOGGER.info("==============================");
        LOGGER.info("       PREMIUM CLIENT");
        LOGGER.info("       Version 1.0.0");
        LOGGER.info("       Minecraft 1.21.11");
        LOGGER.info("==============================");

        LOGGER.info("Premium Client initialized!");
    }
}
