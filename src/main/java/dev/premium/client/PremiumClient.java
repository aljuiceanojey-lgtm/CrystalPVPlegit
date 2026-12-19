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

    public static KeyMapping TOTEM_KEY;

    public static KeyMapping SWORD_KEY;

    public static KeyMapping DEBUG_KEY;

    public static boolean debugMode = false;

    @Override
    public void onInitializeClient() {

        LOGGER.info("Starting Premium Client V3");

        CONFIG = ClientConfig.load();

        CombatAssist.autoTotem =
                CONFIG.autoTotem;

        CombatAssist.autoSword =
                CONFIG.autoSword;

        CombatAssist.autoInventory =
                CONFIG.autoInventory;

        CombatAssist.swordSwapBack =
                CONFIG.swordSwapBack;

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

        CombatAssist.register();

        GhostBlockRenderer.register();

        ClientTickEvents.END_CLIENT_TICK.register(
                PremiumClient::tick
        );

        LOGGER.info("Premium Client V3 initialized");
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

    private static void tick(
            Minecraft mc
    ) {

        handleKeys(mc);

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

            boolean previous =
                    CONFIG.crystalEnabled;

            try {

                CONFIG.crystalEnabled = false;

                CrystalPvP.tick(mc);

            } finally {

                CONFIG.crystalEnabled = previous;
            }

            ContinuousPlanner.tick(mc);

            diagnostics(mc);

            return;
        }

        if (CombatAssist.isBusy()) {

            return;
        }

        ContinuousPlanner.tick(mc);

        CrystalPvP.tick(mc);
    }

    private static void handleKeys(
            Minecraft mc
    ) {

        while (OPEN_MENU.consumeClick()) {

            if (mc.player != null
                    && mc.screen == null) {

                mc.setScreen(

                        new PremiumMenu()
                );
            }
        }

        while (TOTEM_KEY.consumeClick()) {

            CombatAssist.autoTotem =
                    !CombatAssist.autoTotem;

            CONFIG.autoTotem =
                    CombatAssist.autoTotem;

            CONFIG.save();

            message(

                    mc,

                    "Auto Totem",

                    CombatAssist.autoTotem
            );
        }

        while (SWORD_KEY.consumeClick()) {

            CombatAssist.autoSword =
                    !CombatAssist.autoSword;

            CONFIG.autoSword =
                    CombatAssist.autoSword;

            CONFIG.save();

            message(

                    mc,

                    "Auto Sword",

                    CombatAssist.autoSword
            );
        }

        while (DEBUG_KEY.consumeClick()) {

            debugMode = !debugMode;

            message(

                    mc,

                    "Diagnostics",

                    debugMode
            );
        }
    }

    private static void message(
            Minecraft mc,
            String name,
            boolean enabled
    ) {

        if (mc.player == null) {

            return;
        }

        mc.player.displayClientMessage(

                Component.literal(

                        "§dPremium §8» §f"

                                + name

                                + " §8| "

                                + (enabled
                                ? "§aON"
                                : "§cOFF")
                ),

                true
        );
    }

    private static void diagnostics(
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

            mc.player.displayClientMessage(

                    Component.literal(
                            "§dPremium §8» §cNo target"
                    ),

                    true
            );

            return;
        }

        SmartMode.Placement placement =
                SmartMode.findBest(mc, target);

        String status;

        if (placement != null) {

            GhostBlockRenderer.draw(

                    mc,

                    placement.pos(),

                    placement.anchor()
            );

            status = placement.anchor()

                    ? "§dAnchor ready"

                    : "§aCrystal ready";

        } else {

            status = "§e"
                    + SmartMode.getLastReason();
        }

        mc.player.displayClientMessage(

                Component.literal(

                        "§dPremium §8» §f"

                                + target.getName()
                                .getString()

                                + " §8| "

                                + status
                ),

                true
        );
    }
}
