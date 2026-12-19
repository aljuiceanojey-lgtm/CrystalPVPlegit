package dev.premium.client;

import com.mojang.blaze3d.platform.InputConstants;

import dev.premium.client.config.ClientConfig;
import dev.premium.client.gui.PremiumMenu;
import dev.premium.client.modules.CrystalPvP;
import dev.premium.client.modules.SmartMode;
import dev.premium.client.modules.TargetManager;
import dev.premium.client.render.GhostBlockRenderer;

import net.fabricmc.api.ClientModInitializer;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

import net.minecraft.network.chat.Component;

import net.minecraft.world.entity.LivingEntity;

import org.lwjgl.glfw.GLFW;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PremiumClient implements ClientModInitializer {

    public static final String MOD_ID = "premiumclient";

    public static final Logger LOGGER =
            LoggerFactory.getLogger(MOD_ID);

    public static ClientConfig CONFIG;

    public static KeyMapping OPEN_MENU;
    public static KeyMapping DEBUG_KEY;

    public static boolean debugMode = false;

    @Override
    public void onInitializeClient() {

        LOGGER.info("================================");

        LOGGER.info("    PREMIUM CLIENT v1.1.1");

        LOGGER.info("================================");

        CONFIG = ClientConfig.load();

        OPEN_MENU = KeyBindingHelper.registerKeyBinding(
                new KeyMapping(
                        "key.premiumclient.open_menu",
                        InputConstants.Type.KEYSYM,
                        GLFW.GLFW_KEY_RIGHT_SHIFT,
                        KeyMapping.Category.MISC
                )
        );

        DEBUG_KEY = KeyBindingHelper.registerKeyBinding(
                new KeyMapping(
                        "key.premiumclient.debug",
                        InputConstants.Type.KEYSYM,
                        GLFW.GLFW_KEY_F8,
                        KeyMapping.Category.MISC
                )
        );

        ClientTickEvents.END_CLIENT_TICK.register(
                PremiumClient::onClientTick
        );

        LOGGER.info("Premium Menu registered");

        LOGGER.info("CrystalPvP tick registered");

        LOGGER.info("Diagnostic mode registered");

        LOGGER.info("Premium Client ready");
    }

    private static void onClientTick(Minecraft mc) {

        while (OPEN_MENU.consumeClick()) {

            if (mc.screen == null
                    && mc.player != null) {

                mc.setScreen(new PremiumMenu());
            }
        }

        while (DEBUG_KEY.consumeClick()) {

            debugMode = !debugMode;

            if (mc.player != null) {

                mc.player.displayClientMessage(
                        Component.literal(
                                debugMode
                                        ? "§dPremium §8| §aDiagnostics ON"
                                        : "§dPremium §8| §cDiagnostics OFF"
                        ),
                        true
                );
            }

            LOGGER.info(
                    "Diagnostic mode: {}",
                    debugMode
            );
        }

        if (debugMode) {

            // Reset any running combo without changing
            // the user's saved configuration.

            boolean enabled = CONFIG.crystalEnabled;

            try {

                CONFIG.crystalEnabled = false;

                CrystalPvP.tick(mc);

            } finally {

                CONFIG.crystalEnabled = enabled;
            }

            diagnosticTick(mc);

            return;
        }

        // Normal combat module.

        CrystalPvP.tick(mc);
    }

    private static void diagnosticTick(Minecraft mc) {

        if (mc.player == null
                || mc.level == null
                || mc.screen != null) {

            return;
        }

        if (mc.player.tickCount % 5 != 0) {
            return;
        }

        if (!CONFIG.crystalEnabled) {

            showStatus(
                    mc,
                    "§cCrystalPVP Legit is disabled"
            );

            return;
        }

        LivingEntity target =
                TargetManager.findTarget(mc);

        if (target == null) {

            showStatus(
                    mc,
                    "§cNo target | "
                            + (CONFIG.playerOnly
                            ? "Player Only"
                            : "Mob Only")
                            + " | Range: "
                            + CONFIG.targetRange
            );

            return;
        }

        SmartMode.Placement placement =
                SmartMode.findBest(mc, target);

        String targetName =
                target.getName().getString();

        if (placement == null) {

            showStatus(
                    mc,
                    "§a" + targetName
                            + " §8| §e"
                            + SmartMode.getLastReason()
            );

            return;
        }

        GhostBlockRenderer.draw(
                mc,
                placement.pos(),
                placement.anchor()
        );

        String type = placement.anchor()
                ? "§dANCHOR"
                : "§aCRYSTAL";

        showStatus(
                mc,
                "§aTarget: "
                        + targetName
                        + " §8| "
                        + type
                        + " §8| §fPreview ready"
        );
    }

    private static void showStatus(
            Minecraft mc,
            String message
    ) {

        if (mc.player == null) return;

        mc.player.displayClientMessage(
                Component.literal(
                        "§dPremium §8» " + message
                ),
                true
        );
    }
}
