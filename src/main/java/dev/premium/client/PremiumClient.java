package dev.premium.client;

import com.mojang.blaze3d.platform.InputConstants;

import dev.premium.client.config.ClientConfig;

import dev.premium.client.gui.PremiumMenu;

import dev.premium.client.modules.CombatAssist;
import dev.premium.client.modules.ContinuousPlanner;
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

    public static final String MOD_ID =
            "premiumclient";

    public static final Logger LOGGER =
            LoggerFactory.getLogger(MOD_ID);

    public static ClientConfig CONFIG;

    public static KeyMapping OPEN_MENU;

    public static KeyMapping DEBUG_KEY;

    public static KeyMapping TOTEM_KEY;

    public static KeyMapping SWORD_KEY;

    public static boolean debugMode = false;

    @Override
    public void onInitializeClient() {

        LOGGER.info("================================");

        LOGGER.info("       PREMIUM CLIENT");

        LOGGER.info("          UI v2.0");

        LOGGER.info("================================");

        CONFIG = ClientConfig.load();

        loadCombatSettings();

        OPEN_MENU = registerKey(
                "key.premiumclient.open_menu",
                GLFW.GLFW_KEY_RIGHT_SHIFT
        );

        TOTEM_KEY = registerKey(
                "key.premiumclient.auto_totem",
                GLFW.GLFW_KEY_F6
        );

        SWORD_KEY = registerKey(
                "key.premiumclient.auto_sword",
                GLFW.GLFW_KEY_F7
        );

        DEBUG_KEY = registerKey(
                "key.premiumclient.debug",
                GLFW.GLFW_KEY_F8
        );

        GhostBlockRenderer.register();

        CombatAssist.register();

        ClientTickEvents.END_CLIENT_TICK.register(
                PremiumClient::onClientTick
        );

        LOGGER.info("Premium Dashboard registered");

        LOGGER.info("Module configuration loaded");

        LOGGER.info("Auto Totem registered");

        LOGGER.info("Auto Sword registered");

        LOGGER.info("Crystal Macro registered");

        LOGGER.info("Anchor Macro registered");

        LOGGER.info("Premium Client ready");
    }

    private static void loadCombatSettings() {

        CombatAssist.autoTotem =
                CONFIG.autoTotem;

        CombatAssist.autoSword =
                CONFIG.autoSword;

        CombatAssist.autoInventory =
                CONFIG.autoInventory;

        CombatAssist.swordSwapBack =
                CONFIG.swordSwapBack;
    }

    private static void saveCombatSettings() {

        CONFIG.autoTotem =
                CombatAssist.autoTotem;

        CONFIG.autoSword =
                CombatAssist.autoSword;

        CONFIG.autoInventory =
                CombatAssist.autoInventory;

        CONFIG.swordSwapBack =
                CombatAssist.swordSwapBack;

        CONFIG.save();
    }

    private static KeyMapping registerKey(
            String name,
            int key
    ) {

        return KeyBindingHelper.registerKeyBinding(
                new KeyMapping(
                        name,
                        InputConstants.Type.KEYSYM,
                        key,
                        KeyMapping.Category.MISC
                )
        );
    }

    private static void onClientTick(
            Minecraft mc
    ) {

        handleKeybinds(mc);

        CombatAssist.tick(mc);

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

            boolean enabled =
                    CONFIG.crystalEnabled;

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

        if (CombatAssist.isBusy()) {

            return;
        }

        ContinuousPlanner.tick(mc);

        CrystalPvP.tick(mc);
    }

    private static void handleKeybinds(
            Minecraft mc
    ) {

        while (OPEN_MENU.consumeClick()) {

            if (mc.screen == null
                    && mc.player != null) {

                mc.setScreen(
                        new PremiumMenu()
                );
            }
        }

        while (TOTEM_KEY.consumeClick()) {

            CombatAssist.toggleTotem();

            saveCombatSettings();

            showToggle(
                    mc,
                    "Auto Totem",
                    CombatAssist.autoTotem
            );
        }

        while (SWORD_KEY.consumeClick()) {

            CombatAssist.toggleSword();

            saveCombatSettings();

            showToggle(
                    mc,
                    "Auto Sword",
                    CombatAssist.autoSword
            );
        }

        while (DEBUG_KEY.consumeClick()) {

            debugMode = !debugMode;

            showToggle(
                    mc,
                    "Diagnostics",
                    debugMode
            );
        }
    }

    private static void showToggle(
            Minecraft mc,
            String name,
            boolean enabled
    ) {

        if (mc.player == null) {

            return;
        }

        String state = enabled
                ? "§aON"
                : "§cOFF";

        mc.player.displayClientMessage(
                Component.literal(
                        "§dPremium §8» §f"
                                + name
                                + " §8| "
                                + state
                ),
                true
        );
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

        if (mc.player == null) {

            return;
        }

        mc.player.displayClientMessage(
                Component.literal(
                        "§dPremium §8» " + message
                ),
                true
        );
    }
}
