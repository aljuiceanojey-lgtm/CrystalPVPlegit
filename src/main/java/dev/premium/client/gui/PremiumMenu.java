package dev.premium.client.gui;

import dev.premium.client.PremiumClient;

import dev.premium.client.modules.CombatAssist;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;

import net.minecraft.client.input.MouseButtonEvent;

import net.minecraft.network.chat.Component;

public class PremiumMenu extends Screen {

    private static final int BACKGROUND = 0xFA0D0D16;
    private static final int CARD = 0xFF181824;
    private static final int HOVER = 0xFF252038;
    private static final int BORDER = 0xFF302B42;

    private static final int PURPLE = 0xFFA855F7;
    private static final int PURPLE_DARK = 0xFF7C3AED;

    private static final int WHITE = 0xFFF5F5FF;
    private static final int GRAY = 0xFF9999AD;

    private static final int GREEN = 0xFF50FA9B;
    private static final int RED = 0xFFFF647C;

    private static final int GOLD = 0xFFFFD700;

    private static final int PANEL_WIDTH = 308;
    private static final int PANEL_HEIGHT = 222;

    private static final int CARD_WIDTH = 138;
    private static final int CARD_HEIGHT = 60;

    private final float[] toggleAnimation =
            new float[4];

    private int left;
    private int top;

    private int selectedModule = -1;

    private final String[] moduleNames = {

            "Auto Totem",
            "Crystal Macro",
            "Anchor Macro",
            "Auto Sword"
    };

    private final String[] descriptions = {

            "Automatic inventory",
            "Place and break",
            "Charge and detonate",
            "Attack and restore"
    };

    private final int[] iconColors = {

            0xFFFFD700,
            0xFF55EAFF,
            0xFFC66BFF,
            0xFFFF7487
    };

    public PremiumMenu() {

        super(Component.literal("Premium Client"));
    }

    @Override
    protected void init() {

        left = width / 2 - PANEL_WIDTH / 2;

        top = height / 2 - PANEL_HEIGHT / 2;

        for (int i = 0; i < 4; i++) {

            toggleAnimation[i] =
                    isEnabled(i) ? 1.0F : 0.0F;
        }
    }

    @Override
    public void renderBackground(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float delta
    ) {

        // The background is drawn once in render.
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
                0,
                0,
                width,
                height,
                0x66000000
        );

        drawShadow(graphics);

        roundedPanel(
                graphics,
                left,
                top,
                PANEL_WIDTH,
                PANEL_HEIGHT,
                BACKGROUND
        );

        drawAccent(graphics);

        drawHeader(
                graphics,
                mouseX,
                mouseY
        );

        if (selectedModule == -1) {

            drawDashboard(
                    graphics,
                    mouseX,
                    mouseY
            );

        } else {

            drawSettings(
                    graphics,
                    mouseX,
                    mouseY
            );
        }

        drawFooter(graphics);
    }

    private void drawShadow(
            GuiGraphics graphics
    ) {

        roundedPanel(
                graphics,
                left - 5,
                top - 5,
                PANEL_WIDTH + 10,
                PANEL_HEIGHT + 10,
                0x20000000
        );

        roundedPanel(
                graphics,
                left - 3,
                top - 3,
                PANEL_WIDTH + 6,
                PANEL_HEIGHT + 6,
                0x25000000
        );

        roundedPanel(
                graphics,
                left - 1,
                top - 1,
                PANEL_WIDTH + 2,
                PANEL_HEIGHT + 2,
                0xFF38284D
        );
    }

    private void drawAccent(
            GuiGraphics graphics
    ) {

        graphics.fill(
                left + 6,
                top,
                left + PANEL_WIDTH - 6,
                top + 1,
                PURPLE_DARK
        );

        graphics.fill(
                left + 75,
                top,
                left + PANEL_WIDTH - 75,
                top + 2,
                PURPLE
        );
    }

    private void drawHeader(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {

        roundedPanel(
                graphics,
                left + 10,
                top + 9,
                30,
                27,
                0xFF292037
        );

        PremiumLogo.draw(
                graphics,
                left + 25,
                top + 14
        );

        graphics.drawString(
                font,
                "PREMIUM",
                left + 48,
                top + 11,
                WHITE
        );

        graphics.drawString(
                font,
                "C L I E N T",
                left + 48,
                top + 23,
                PURPLE
        );

        int activeCount = 0;

        for (int i = 0; i < 4; i++) {

            if (isEnabled(i)) {

                activeCount++;
            }
        }

        roundedPanel(
                graphics,
                left + 204,
                top + 13,
                65,
                17,
                0xFF172B25
        );

        roundedPanel(
                graphics,
                left + 210,
                top + 19,
                5,
                5,
                GREEN
        );

        graphics.drawString(
                font,
                activeCount + " Active",
                left + 220,
                top + 18,
                GREEN
        );

        boolean closeHover = inside(
                mouseX,
                mouseY,
                left + 278,
                top + 12,
                19,
                19
        );

        roundedPanel(
                graphics,
                left + 278,
                top + 12,
                19,
                19,
                closeHover
                        ? 0xFF522337
                        : CARD
        );

        graphics.drawCenteredString(
                font,
                "x",
                left + 287,
                top + 17,
                closeHover ? RED : GRAY
        );

        graphics.fill(
                left + 12,
                top + 43,
                left + 296,
                top + 44,
                BORDER
        );
    }

    private void drawDashboard(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {

        graphics.drawString(
                font,
                "COMBAT",
                left + 12,
                top + 50,
                PURPLE
        );

        graphics.drawString(
                font,
                "4 MODULES",
                left + 240,
                top + 50,
                GRAY
        );

        for (int i = 0; i < 4; i++) {

            int x = left + 12
                    + (i % 2) * 146;

            int y = top + 64
                    + (i / 2) * 66;

            drawModuleCard(
                    graphics,
                    i,
                    x,
                    y,
                    mouseX,
                    mouseY
            );
        }
    }

    private void drawModuleCard(
            GuiGraphics graphics,
            int module,
            int x,
            int y,
            int mouseX,
            int mouseY
    ) {

        boolean enabled =
                isEnabled(module);

        boolean hovered = inside(
                mouseX,
                mouseY,
                x,
                y,
                CARD_WIDTH,
                CARD_HEIGHT
        );

        boolean gearHovered = inside(
                mouseX,
                mouseY,
                x + 117,
                y + 5,
                16,
                16
        );

        roundedPanel(
                graphics,
                x,
                y,
                CARD_WIDTH,
                CARD_HEIGHT,
                hovered
                        ? 0xFF704099
                        : BORDER
        );

        roundedPanel(
                graphics,
                x + 1,
                y + 1,
                CARD_WIDTH - 2,
                CARD_HEIGHT - 2,
                hovered ? HOVER : CARD
        );

        if (enabled) {

            graphics.fill(
                    x + 1,
                    y + 8,
                    x + 3,
                    y + CARD_HEIGHT - 8,
                    iconColors[module]
            );
        }

        roundedPanel(
                graphics,
                x + 7,
                y + 6,
                17,
                17,
                0xFF302A42
        );

        drawModuleIcon(
                graphics,
                module,
                x + 10,
                y + 9
        );

        graphics.drawString(
                font,
                moduleNames[module],
                x + 28,
                y + 10,
                WHITE
        );

        roundedPanel(
                graphics,
                x + 117,
                y + 5,
                16,
                16,
                gearHovered
                        ? PURPLE_DARK
                        : 0xFF302A42
        );

        drawGear(
                graphics,
                x + 120,
                y + 8,
                gearHovered ? WHITE : GRAY
        );

        graphics.drawString(
                font,
                descriptions[module],
                x + 9,
                y + 27,
                GRAY
        );

        roundedPanel(
                graphics,
                x + 9,
                y + 45,
                5,
                5,
                enabled
                        ? GREEN
                        : 0xFF707084
        );

        graphics.drawString(
                font,
                enabled
                        ? "Enabled"
                        : "Disabled",
                x + 18,
                y + 43,
                enabled ? GREEN : GRAY
        );

        float target =
                enabled ? 1.0F : 0.0F;

        toggleAnimation[module] +=
                (target - toggleAnimation[module])
                        * 0.24F;

        drawSwitch(
                graphics,
                x + 103,
                y + 41,
                toggleAnimation[module],
                enabled
        );
    }

    private void drawSwitch(
            GuiGraphics graphics,
            int x,
            int y,
            float progress,
            boolean enabled
    ) {

        roundedPanel(
                graphics,
                x,
                y,
                26,
                12,
                enabled
                        ? PURPLE_DARK
                        : 0xFF3C3C4D
        );

        int offset =
                Math.round(progress * 14.0F);

        roundedPanel(
                graphics,
                x + 2 + offset,
                y + 2,
                8,
                8,
                enabled
                        ? WHITE
                        : 0xFFB0B0C0
        );
    }

    private void drawSettings(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {

        boolean backHover = inside(
                mouseX,
                mouseY,
                left + 12,
                top + 49,
                24,
                17
        );

        roundedPanel(
                graphics,
                left + 12,
                top + 49,
                24,
                17,
                backHover ? PURPLE_DARK : CARD
        );

        graphics.drawCenteredString(
                font,
                "<",
                left + 24,
                top + 54,
                WHITE
        );

        graphics.drawString(
                font,
                moduleNames[selectedModule]
                        + " Settings",
                left + 44,
                top + 54,
                WHITE
        );

        String[] labels =
                getSettingLabels(selectedModule);

        for (int i = 0; i < labels.length; i++) {

            int x = left + 12;

            int y = top + 73 + i * 24;

            boolean hovered = inside(
                    mouseX,
                    mouseY,
                    x,
                    y,
                    284,
                    21
            );

            boolean enabled =
                    getSettingValue(
                            selectedModule,
                            i
                    );

            roundedPanel(
                    graphics,
                    x,
                    y,
                    284,
                    21,
                    hovered ? HOVER : CARD
            );

            graphics.drawString(
                    font,
                    labels[i],
                    x + 9,
                    y + 7,
                    WHITE
            );

            drawSwitch(
                    graphics,
                    x + 248,
                    y + 5,
                    enabled ? 1.0F : 0.0F,
                    enabled
            );
        }

        if (selectedModule == 1
                || selectedModule == 2) {

            boolean hovered = inside(
                    mouseX,
                    mouseY,
                    left + 12,
                    top + 171,
                    284,
                    20
            );

            roundedPanel(
                    graphics,
                    left + 12,
                    top + 171,
                    284,
                    20,
                    hovered
                            ? PURPLE_DARK
                            : 0xFF302043
            );

            graphics.drawCenteredString(
                    font,
                    "Advanced Settings >",
                    left + 154,
                    top + 177,
                    WHITE
            );
        }
    }

    private String[] getSettingLabels(
            int module
    ) {

        return switch (module) {

            case 0 -> new String[] {

                    "Auto Totem",
                    "Auto Open Inventory"
            };

            case 1 -> new String[] {

                    "Crystal Macro",
                    "Auto Swap",
                    "Swap Back",
                    "Ghost Blocks"
            };

            case 2 -> new String[] {

                    "Anchor Macro",
                    "Auto Swap",
                    "Swap Back",
                    "Ghost Blocks"
            };

            case 3 -> new String[] {

                    "Auto Sword",
                    "Swap Back After Attack"
            };

            default -> new String[0];
        };
    }

    private boolean getSettingValue(
            int module,
            int setting
    ) {

        if (setting == 0) {

            return isEnabled(module);
        }

        return switch (module) {

            case 0 ->
                    CombatAssist.autoInventory;

            case 1, 2 -> switch (setting) {

                case 1 ->
                        PremiumClient.CONFIG.autoSwap;

                case 2 ->
                        PremiumClient.CONFIG.swapBack;

                case 3 ->
                        PremiumClient.CONFIG.ghostBlocks;

                default -> false;
            };

            case 3 ->
                    CombatAssist.swordSwapBack;

            default -> false;
        };
    }

    private void toggleSetting(
            int module,
            int setting
    ) {

        if (setting == 0) {

            toggleModule(module);

            return;
        }

        switch (module) {

            case 0 -> {

                CombatAssist.autoInventory =
                        !CombatAssist.autoInventory;
            }

            case 1, 2 -> {

                switch (setting) {

                    case 1 -> {

                        PremiumClient.CONFIG.autoSwap =
                                !PremiumClient.CONFIG.autoSwap;
                    }

                    case 2 -> {

                        PremiumClient.CONFIG.swapBack =
                                !PremiumClient.CONFIG.swapBack;
                    }

                    case 3 -> {

                        PremiumClient.CONFIG.ghostBlocks =
                                !PremiumClient.CONFIG.ghostBlocks;
                    }
                }
            }

            case 3 -> {

                CombatAssist.swordSwapBack =
                        !CombatAssist.swordSwapBack;
            }
        }

        saveSettings();
    }

    private boolean isEnabled(
            int module
    ) {

        return switch (module) {

            case 0 ->
                    CombatAssist.autoTotem;

            case 1 ->
                    PremiumClient.CONFIG.crystalEnabled
                    && PremiumClient.CONFIG.autoCrystal;

            case 2 ->
                    PremiumClient.CONFIG.crystalEnabled
                    && PremiumClient.CONFIG.autoAnchor;

            case 3 ->
                    CombatAssist.autoSword;

            default -> false;
        };
    }

    private void toggleModule(
            int module
    ) {

        var config = PremiumClient.CONFIG;

        switch (module) {

            case 0 -> CombatAssist.toggleTotem();

            case 1 -> {

                if (!config.crystalEnabled) {

                    config.crystalEnabled = true;

                    config.autoCrystal = true;

                    config.autoAnchor = false;

                } else {

                    config.autoCrystal =
                            !config.autoCrystal;
                }

                config.crystalEnabled =
                        config.autoCrystal
                        || config.autoAnchor;
            }

            case 2 -> {

                if (!config.crystalEnabled) {

                    config.crystalEnabled = true;

                    config.autoAnchor = true;

                    config.autoCrystal = false;

                } else {

                    config.autoAnchor =
                            !config.autoAnchor;
                }

                config.crystalEnabled =
                        config.autoCrystal
                        || config.autoAnchor;
            }

            case 3 -> CombatAssist.toggleSword();
        }

        saveSettings();
    }

    private void saveSettings() {

        PremiumClient.CONFIG.autoTotem =
                CombatAssist.autoTotem;

        PremiumClient.CONFIG.autoSword =
                CombatAssist.autoSword;

        PremiumClient.CONFIG.autoInventory =
                CombatAssist.autoInventory;

        PremiumClient.CONFIG.swordSwapBack =
                CombatAssist.swordSwapBack;

        PremiumClient.CONFIG.save();
    }

    private void drawFooter(
            GuiGraphics graphics
    ) {

        graphics.fill(
                left + 12,
                top + 197,
                left + 296,
                top + 198,
                BORDER
        );

        graphics.drawString(
                font,
                "RIGHT SHIFT",
                left + 13,
                top + 205,
                GRAY
        );

        graphics.drawString(
                font,
                "PREMIUM",
                left + 130,
                top + 205,
                PURPLE
        );

        graphics.drawString(
                font,
                "v2.0 UI",
                left + 250,
                top + 205,
                GRAY
        );
    }

    private void drawGear(
            GuiGraphics graphics,
            int x,
            int y,
            int color
    ) {

        String[] pixels = {

                "00011000",
                "01011010",
                "11111111",
                "01100110",
                "01100110",
                "11111111",
                "01011010",
                "00011000"
        };

        drawPixels(
                graphics,
                pixels,
                x + 1,
                y + 1,
                color
        );
    }

    private void drawModuleIcon(
            GuiGraphics graphics,
            int module,
            int x,
            int y
    ) {

        String[] pixels = switch (module) {

            case 0 -> new String[] {

                    "000111000",
                    "001111100",
                    "001010100",
                    "001111100",
                    "111111111",
                    "111111111",
                    "000111000",
                    "001111100",
                    "000101000"
            };

            case 1 -> new String[] {

                    "000010000",
                    "000111000",
                    "001111100",
                    "011010110",
                    "110010011",
                    "011010110",
                    "001111100",
                    "000111000",
                    "000010000"
            };

            case 2 -> new String[] {

                    "011111110",
                    "110000011",
                    "101111101",
                    "101000101",
                    "101010101",
                    "101000101",
                    "101111101",
                    "110000011",
                    "011111110"
            };

            case 3 -> new String[] {

                    "000000011",
                    "000000111",
                    "000001110",
                    "000011100",
                    "010111000",
                    "001110000",
                    "001100000",
                    "010010000",
                    "100000000"
            };

            default -> new String[0];
        };

        drawPixels(
                graphics,
                pixels,
                x,
                y,
                iconColors[module]
        );
    }

    private void drawPixels(
            GuiGraphics graphics,
            String[] pixels,
            int x,
            int y,
            int color
    ) {

        for (int row = 0;
             row < pixels.length;
             row++) {

            for (int col = 0;
                 col < pixels[row].length();
                 col++) {

                if (pixels[row].charAt(col)
                        == '1') {

                    graphics.fill(
                            x + col,
                            y + row,
                            x + col + 1,
                            y + row + 1,
                            color
                    );
                }
            }
        }
    }

    public static void roundedPanel(
            GuiGraphics graphics,
            int x,
            int y,
            int w,
            int h,
            int color
    ) {

        if (w <= 0 || h <= 0) {
            return;
        }

        int radius = Math.min(
                5,
                Math.min(w, h) / 2
        );

        if (radius < 2) {

            graphics.fill(
                    x,
                    y,
                    x + w,
                    y + h,
                    color
            );

            return;
        }

        graphics.fill(
                x,
                y + radius,
                x + w,
                y + h - radius,
                color
        );

        for (int i = 0; i < radius; i++) {

            double dy =
                    radius - i - 0.5;

            int inset = (int) Math.ceil(
                    radius - Math.sqrt(
                            radius * radius
                                    - dy * dy
                    )
            );

            graphics.fill(
                    x + inset,
                    y + i,
                    x + w - inset,
                    y + i + 1,
                    color
            );

            graphics.fill(
                    x + inset,
                    y + h - i - 1,
                    x + w - inset,
                    y + h - i,
                    color
            );
        }
    }

    private boolean inside(
            double mouseX,
            double mouseY,
            int x,
            int y,
            int w,
            int h
    ) {

        return mouseX >= x
                && mouseX < x + w
                && mouseY >= y
                && mouseY < y + h;
    }

    @Override
    public boolean mouseClicked(
            MouseButtonEvent event,
            boolean doubleClick
    ) {

        if (event.button() != 0) {

            return super.mouseClicked(
                    event,
                    doubleClick
            );
        }

        double mx = event.x();

        double my = event.y();

        if (inside(
                mx,
                my,
                left + 278,
                top + 12,
                19,
                19
        )) {

            saveSettings();

            super.onClose();

            return true;
        }

        if (selectedModule == -1) {

            for (int i = 0; i < 4; i++) {

                int x = left + 12
                        + (i % 2) * 146;

                int y = top + 64
                        + (i / 2) * 66;

                if (inside(
                        mx,
                        my,
                        x + 117,
                        y + 5,
                        16,
                        16
                )) {

                    selectedModule = i;

                    return true;
                }

                if (inside(
                        mx,
                        my,
                        x,
                        y,
                        CARD_WIDTH,
                        CARD_HEIGHT
                )) {

                    toggleModule(i);

                    return true;
                }
            }

        } else {

            if (inside(
                    mx,
                    my,
                    left + 12,
                    top + 49,
                    24,
                    17
            )) {

                selectedModule = -1;

                return true;
            }

            String[] settings =
                    getSettingLabels(
                            selectedModule
                    );

            for (int i = 0;
                 i < settings.length;
                 i++) {

                int y = top + 73 + i * 24;

                if (inside(
                        mx,
                        my,
                        left + 12,
                        y,
                        284,
                        21
                )) {

                    toggleSetting(
                            selectedModule,
                            i
                    );

                    return true;
                }
            }

            if ((selectedModule == 1
                    || selectedModule == 2)
                    && inside(
                            mx,
                            my,
                            left + 12,
                            top + 171,
                            284,
                            20
                    )) {

                if (minecraft != null) {

                    minecraft.setScreen(
                            new SettingsMenu(this)
                    );
                }

                return true;
            }
        }

        return super.mouseClicked(
                event,
                doubleClick
        );
    }

    @Override
    public void onClose() {

        saveSettings();

        if (selectedModule != -1) {

            selectedModule = -1;

            return;
        }

        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {

        return false;
    }
}
