package dev.premium.client.gui;

import dev.premium.client.PremiumClient;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class PremiumMenu extends Screen {

    private static final int PANEL = 0xF0101018;
    private static final int CARD = 0xFF1C1C29;
    private static final int PURPLE = 0xFFA855F7;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int GRAY = 0xFF9999AA;

    private int left;
    private int top;

    public PremiumMenu() {
        super(Component.literal("Premium Client"));
    }

    @Override
    protected void init() {

        left = width / 2 - 145;
        top = height / 2 - 85;

        addRenderableWidget(
                Button.builder(
                        toggleText(),
                        button -> {

                            PremiumClient.CONFIG.crystalEnabled =
                                    !PremiumClient.CONFIG.crystalEnabled;

                            button.setMessage(toggleText());

                            PremiumClient.CONFIG.save();
                        }
                ).bounds(
                        left + 181,
                        top + 72,
                        48,
                        20
                ).build()
        );

        addRenderableWidget(
                Button.builder(
                        Component.literal("\u2699"),
                        button -> {

                            if (minecraft != null) {
                                minecraft.setScreen(
                                        new SettingsMenu(this)
                                );
                            }
                        }
                ).bounds(
                        left + 235,
                        top + 72,
                        26,
                        20
                ).build()
        );

        addRenderableWidget(
                Button.builder(
                        Component.literal("Close"),
                        button -> onClose()
                ).bounds(
                        left + 105,
                        top + 126,
                        80,
                        20
                ).build()
        );
    }

    private Component toggleText() {

        return Component.literal(
                PremiumClient.CONFIG.crystalEnabled
                        ? "\u00a7aON"
                        : "\u00a7cOFF"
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

        roundedPanel(
                graphics,
                left,
                top,
                290,
                170,
                PANEL
        );

        graphics.fill(
                left + 5,
                top,
                left + 285,
                top + 2,
                PURPLE
        );

        PremiumLogo.draw(
        graphics,
        width / 2,
        top + 5
);

graphics.drawCenteredString(
        font,
        "P R E M I U M",
        width / 2,
        top + 25,
        PURPLE
);

        graphics.drawCenteredString(
                font,
                "C L I E N T",
                width / 2,
                top + 38,
                WHITE
        );

        roundedPanel(
                graphics,
                left + 15,
                top + 56,
                260,
                53,
                CARD
        );

        graphics.fill(
                left + 16,
                top + 63,
                left + 19,
                top + 102,
                PURPLE
        );

        graphics.drawString(
                font,
                "CrystalPVP Legit",
                left + 28,
                top + 72,
                WHITE
        );

        graphics.drawString(
                font,
                "Smart Mode",
                left + 28,
                top + 86,
                GRAY
        );

        graphics.fill(
                left + 15,
                top + 117,
                left + 275,
                top + 118,
                0xFF333344
        );

        graphics.drawString(
                font,
                "Right Shift",
                left + 12,
                top + 153,
                GRAY
        );

        graphics.drawString(
                font,
                "v1.0.0",
                left + 244,
                top + 153,
                PURPLE
        );

        super.render(
                graphics,
                mouseX,
                mouseY,
                delta
        );
    }

    public static void roundedPanel(
            GuiGraphics graphics,
            int x,
            int y,
            int w,
            int h,
            int color
    ) {

        graphics.fill(
                x + 3, y,
                x + w - 3, y + h,
                color
        );

        graphics.fill(
                x + 1, y + 1,
                x + 3, y + h - 1,
                color
        );

        graphics.fill(
                x + w - 3, y + 1,
                x + w - 1, y + h - 1,
                color
        );

        graphics.fill(
                x, y + 3,
                x + 1, y + h - 3,
                color
        );

        graphics.fill(
                x + w - 1, y + 3,
                x + w, y + h - 3,
                color
        );
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
