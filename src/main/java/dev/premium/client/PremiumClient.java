package dev.premium.client;

import com.mojang.blaze3d.platform.InputConstants;

import dev.premium.client.config.ClientConfig;

import dev.premium.client.gui.PremiumMenu;

import dev.premium.client.modules.CrystalPvP;
import dev.premium.client.modules.ContinuousPlanner;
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

        LOGGER.info("       PREMIUM CLIENT");

        LOGGER.info("          v1.2.0");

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

        GhostBlockRenderer.register();

        ClientTickEvents.END_CLIENT_TICK.register(
                PremiumClient::onClientTick
        );

        LOGGER.info("Premium Menu loaded");

        LOGGER.info("Ghost ESP loaded");

        LOGGER.info("Continuous Planner loaded");

        LOGGER.info("Smart Mode loaded");

        LOGGER.info("CrystalPvP loaded");

        LOGGER.info("Premium Client ready");
    }

    private static void onClientTick(Minecraft mc) {

        while (OPEN_MENU.consumeClick()) {

            if (mc.screen == null
                    && mc.player != null) {

                mc.setScreen(
                        new PremiumMenu()
                );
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
        }

        GhostBlockRenderer.tick();

        if (mc.player == null
                || mc.level == null
                || mc.screen != null
                || !CONFIG.crystalEnabled) {

            ContinuousPlanner.reset();

            CrystalPvP.tick(mc);

            return;
        }

        if (debugMode) {

            boolean enabled = CONFIG.crystalEnabled;

            try {

                CONFIG.crystalEnabled = false;

                CrystalPvP.tick(mc);

            } finally {

                CONFIG.crystalEnabled = enabled;
            }

            ContinuousPlanner.tick(mc);

            diagnosticTick(mc);

            return;
        }

        ContinuousPlanner.tick(mc);

        CrystalPvP.tick(mc);
    }

    private static void diagnosticTick(
            Minecraft mc
    ) {

        if (mc.player == null
                || mc.level == null) {

            return;
        }

        if (mc.player.tickCount % 5 != 0) {
            return;
        }

        LivingEntity target =
                TargetManager.findTarget(mc);

        if (target == null) {

            showStatus(
                    mc,
                    "§cNo target §8| §f"
                            + (CONFIG.playerOnly
                            ? "Player Only"
                            : "Mob Only")
            );

            return;
        }

        SmartMode.Placement placement =
                SmartMode.findBest(mc, target);

        String targetName =
                target.getName().getString();

        if (placement != null) {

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
                    "§f"
                            + targetName
                            + " §8| "
                            + type
                            + " §8| §aREADY"
            );

        } else {

            showStatus(
                    mc,
                    "§f"
                            + targetName
                            + " §8| §e"
                            + SmartMode.getLastReason()
            );
        }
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
