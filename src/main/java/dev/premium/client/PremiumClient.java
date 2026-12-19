package dev.premium.client;

import com.mojang.blaze3d.platform.InputConstants;

import dev.premium.client.config.ClientConfig;
import dev.premium.client.gui.PremiumMenu;
import dev.premium.client.modules.CrystalPvP;

import net.fabricmc.api.ClientModInitializer;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;

import net.minecraft.client.KeyMapping;

import org.lwjgl.glfw.GLFW;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PremiumClient implements ClientModInitializer {

    public static final String MOD_ID = "premiumclient";

    public static final Logger LOGGER =
            LoggerFactory.getLogger(MOD_ID);

    public static ClientConfig CONFIG;

    public static KeyMapping OPEN_MENU;

    @Override
    public void onInitializeClient() {

        LOGGER.info("Loading Premium Client v1.1.0");

        CONFIG = ClientConfig.load();

        OPEN_MENU = KeyBindingHelper.registerKeyBinding(
                new KeyMapping(
                        "key.premiumclient.open_menu",
                        InputConstants.Type.KEYSYM,
                        GLFW.GLFW_KEY_RIGHT_SHIFT,
                        KeyMapping.Category.MISC
                )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {

            while (OPEN_MENU.consumeClick()) {

                if (client.screen == null
                        && client.player != null) {

                    client.setScreen(
                            new PremiumMenu()
                    );
                }
            }

            CrystalPvP.tick(client);

        });

        LOGGER.info("Premium Menu loaded");
        LOGGER.info("Target Manager loaded");
        LOGGER.info("Smart Mode loaded");
        LOGGER.info("Ghost Block Renderer loaded");
        LOGGER.info("CrystalPvP loaded");
        LOGGER.info("Premium Client initialized!");
    }
}
