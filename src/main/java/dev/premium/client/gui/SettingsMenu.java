package dev.premium.client.gui;

import dev.premium.client.PremiumClient;
import dev.premium.client.config.ClientConfig;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;

public class SettingsMenu extends Screen {

    private final Screen parent;

    private final ClientConfig config =
            PremiumClient.CONFIG;

    private int left;
    private int top;

    private static final int PURPLE = 0xFFA855F7;

    private static final String[] LABELS = {
            "Target",
            "Smart Mode",
            "Smart Damage",
            "Auto Crystal",
            "Auto Anchor",
            "Auto Swap",
            "Swap Back",
            "Ghost Blocks",
            "Anti Suicide"
    };

    public SettingsMenu(Screen parent) {

        super(Component.literal("CrystalPVP Settings"));

        this.parent = parent;
    }

    @Override
    protected void init() {

        left = width / 2 - 140;
        top = height / 2 - 117;

        addRenderableWidget(
                Button.builder(
                        targetText(),
                        button -> {

                            config.playerOnly =
                                    !config.playerOnly;

                            button.setMessage(targetText());

                            config.save();
                        }
                ).bounds(
                        left + 161,
                        top + 29,
                        100,
                        18
                ).build()
        );

        addToggle(
                1,
                () -> config.smartMode,
                () -> config.smartMode = !config.smartMode
        );

        addToggle(
                2,
                () -> config.smartDamage,
                () -> config.smartDamage = !config.smartDamage
        );

        addToggle(
                3,
                () -> config.autoCrystal,
                () -> config.autoCrystal = !config.autoCrystal
        );

        addToggle(
                4,
                () -> config.autoAnchor,
                () -> config.autoAnchor = !config.autoAnchor
        );

        addToggle(
                5,
                () -> config.autoSwap,
                () -> config.autoSwap = !config.autoSwap
        );

        addToggle(
                6,
                () -> config.swapBack,
                () -> config.swapBack = !config.swapBack
        );

        addToggle(
                7,
                () -> config.ghostBlocks,
                () -> config.ghostBlocks = !config.ghostBlocks
        );

        addToggle(
                8,
                () -> config.antiSuicide,
                () -> config.antiSuicide = !config.antiSuicide
        );

        addRenderableWidget(
                Button.builder(
                        Component.literal("Back"),
                        button -> onClose()
                ).bounds(
                        left + 100,
                        top + 211,
                        80,
                        18
                ).build()
        );
    }

    private Component targetText() {

        return Component.literal(
                config.playerOnly
                        ? "Player Only"
                        : "Mob Only"
        );
    }

    private Component toggleText(boolean value) {

        return Component.literal(
                value
                        ? "\u00a7aON"
                        : "\u00a7cOFF"
        );
    }

    private void addToggle(
            int row,
            BooleanSupplier getter,
            Runnable toggle
    ) {

        addRenderableWidget(
                Button.builder(
                        toggleText(getter.getAsBoolean()),
                        button -> {

                            toggle.run();

                            button.setMessage(
                                    toggleText(
                                            getter.getAsBoolean()
                                    )
                            );

                            config.save();
                        }
                ).bounds(
                        left + 201,
                        top + 29 + row * 20,
                        60,
                        18
                ).build()
        );
    }

    @Override
    public void renderBackground(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float delta
    ) {
        // Background is drawn at the start of render.
    }

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float delta
    ) {

        super.renderBackground(
                graphics,
                mouseX,
                mouseY,
                delta
        );

        graphics.fill(
                0, 0,
                width, height,
                0x55000000
        );

        PremiumMenu.roundedPanel(
                graphics,
                left,
                top,
                280,
                234,
                0xF0101018
        );

        graphics.fill(
                left + 4,
                top,
                left + 276,
                top + 2,
                PURPLE
        );

        graphics.drawCenteredString(
                font,
                "CRYSTALPVP SETTINGS",
                width / 2,
                top + 11,
                PURPLE
        );

        for (int i = 0; i < LABELS.length; i++) {

            int y = top + 29 + i * 20;

            graphics.fill(
                    left + 12,
                    y,
                    left + 268,
                    y + 18,
                    0xFF1C1C29
            );

            graphics.drawString(
                    font,
                    LABELS[i],
                    left + 20,
                    y + 5,
                    0xFFFFFFFF
            );
        }

        super.render(
                graphics,
                mouseX,
                mouseY,
                delta
        );
    }

    @Override
    public void onClose() {

        config.save();

        if (minecraft != null) {
            minecraft.setScreen(parent);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
