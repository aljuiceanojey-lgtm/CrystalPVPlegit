package dev.premium.client.gui;

import dev.premium.client.PremiumClient;

import dev.premium.client.config.ClientConfig;

import dev.premium.client.modules.CombatAssist;

import net.minecraft.client.gui.GuiGraphics;

import net.minecraft.client.gui.components.Button;

import net.minecraft.client.gui.screens.Screen;

import net.minecraft.network.chat.Component;

public class PremiumMenu extends Screen {

    private static final int PANEL =
            0xFA101019;

    private static final int SIDEBAR =
            0xFF151522;

    private static final int CARD =
            0xFF1D1D2D;

    private static final int HOVER =
            0xFF29233D;

    private static final int PURPLE =
            0xFFB36BFF;

    private static final int DARK_PURPLE =
            0xFF783AC5;

    private static final int WHITE =
            0xFFFFFFFF;

    private static final int GRAY =
            0xFF9999AD;

    private static final int GREEN =
            0xFF55FF99;

    private static final int GOLD =
            0xFFFFD700;

    private static final int BORDER =
            0xFF353049;

    private static final int MENU_WIDTH = 310;

    private static final int MENU_HEIGHT = 218;

    private final ClientConfig config =
            PremiumClient.CONFIG;

    private int left;

    private int top;

    private int page;

    private static final String[] MODULES = {

            "Auto Totem",

            "Crystal Macro",

            "Anchor Macro",

            "Auto Sword"
    };

    private static final String[] DESCRIPTIONS = {

            "Automatic inventory",

            "Place and break",

            "Charge and detonate",

            "Attack and restore"
    };

    private static final int[] COLORS = {

            0xFFFFD700,

            0xFF48E9FF,

            0xFFBD67FF,

            0xFFFF647C
    };

    public PremiumMenu() {

        this(0);
    }

    public PremiumMenu(int page) {

        super(Component.literal("Premium Client"));

        this.page = page;
    }

    @Override
    protected void init() {

        left = width / 2 - MENU_WIDTH / 2;

        top = height / 2 - MENU_HEIGHT / 2;

        createSidebar();

        createCloseButton();

        if (page == 0) {

            createDashboard();

        } else {

            createSettings();
        }
    }

    private void createSidebar() {

        addRenderableWidget(

                Button.builder(

                        Component.literal(
                                page == 0
                                        ? "§dCombat"
                                        : "Combat"
                        ),

                        button -> openPage(0)

                ).bounds(

                        left + 7,

                        top + 71,

                        73,

                        20

                ).build()
        );

        addRenderableWidget(

                Button.builder(

                        Component.literal(
                                page == 5
                                        ? "§dSettings"
                                        : "Settings"
                        ),

                        button -> openPage(5)

                ).bounds(

                        left + 7,

                        top + 96,

                        73,

                        20

                ).build()
        );
    }

    private void createCloseButton() {

        addRenderableWidget(

                Button.builder(

                        Component.literal("§cX"),

                        button -> closeMenu()

                ).bounds(

                        left + 282,

                        top + 8,

                        19,

                        18

                ).build()
        );
    }

    private void createDashboard() {

        for (int i = 0; i < 4; i++) {

            final int module = i;

            int y = top + 36 + i * 43;

            addRenderableWidget(

                    Button.builder(

                            toggleText(
                                    moduleEnabled(module)
                            ),

                            button -> {

                                toggleModule(module);

                                button.setMessage(

                                        toggleText(

                                                moduleEnabled(
                                                        module
                                                )
                                        )
                                );
                            }

                    ).bounds(

                            left + 232,

                            y + 9,

                            40,

                            18

                    ).build()
            );

            addRenderableWidget(

                    Button.builder(

                            Component.literal("§d>"),

                            button -> openPage(
                                    module + 1
                            )

                    ).bounds(

                            left + 276,

                            y + 9,

                            20,

                            18

                    ).build()
            );
        }
    }

    private void createSettings() {

        String[] labels = settingLabels();

        for (int i = 0; i < labels.length; i++) {

            final int index = i;

            int y = top + 36 + i * 25;

            addRenderableWidget(

                    Button.builder(

                            settingText(index),

                            button -> {

                                toggleSetting(index);

                                button.setMessage(
                                        settingText(index)
                                );
                            }

                    ).bounds(

                            left + 229,

                            y + 2,

                            66,

                            18

                    ).build()
            );
        }

        addRenderableWidget(

                Button.builder(

                        Component.literal("Back"),

                        button -> openPage(0)

                ).bounds(

                        left + 161,

                        top + 188,

                        78,

                        19

                ).build()
        );
    }

    private String[] settingLabels() {

        return switch (page) {

            case 1 -> new String[] {

                    "Auto Totem",

                    "Auto Inventory"
            };

            case 2 -> new String[] {

                    "Crystal Macro",

                    "Auto Swap",

                    "Swap Back",

                    "Ghost Blocks",

                    "Smart Mode",

                    "Smart Damage"
            };

            case 3 -> new String[] {

                    "Anchor Macro",

                    "Auto Swap",

                    "Swap Back",

                    "Ghost Blocks",

                    "Smart Mode",

                    "Smart Damage"
            };

            case 4 -> new String[] {

                    "Auto Sword",

                    "Swap Back"
            };

            case 5 -> new String[] {

                    "Target",

                    "Smart Mode",

                    "Smart Damage",

                    "Anti Suicide",

                    "Ghost Blocks",

                    "Auto Swap"
            };

            default -> new String[0];
        };
    }

    private boolean moduleEnabled(
            int module
    ) {

        return switch (module) {

            case 0 ->
                    CombatAssist.autoTotem;

            case 1 ->
                    config.crystalEnabled
                            && config.autoCrystal;

            case 2 ->
                    config.crystalEnabled
                            && config.autoAnchor;

            case 3 ->
                    CombatAssist.autoSword;

            default -> false;
        };
    }

    private void toggleModule(
            int module
    ) {

        switch (module) {

            case 0 -> {

                CombatAssist.autoTotem =
                        !CombatAssist.autoTotem;
            }

            case 1 -> {

                if (!config.crystalEnabled) {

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

            case 3 -> {

                CombatAssist.autoSword =
                        !CombatAssist.autoSword;
            }
        }

        saveSettings();
    }

    private Component toggleText(
            boolean enabled
    ) {

        return Component.literal(

                enabled
                        ? "§aON"
                        : "§cOFF"
        );
    }

    private Component settingText(
            int index
    ) {

        if (page == 5 && index == 0) {

            return Component.literal(

                    config.playerOnly
                            ? "§bPlayer"
                            : "§eMob"
            );
        }

        return toggleText(
                settingEnabled(index)
        );
    }

    private boolean settingEnabled(
            int index
    ) {

        if (page >= 1
                && page <= 4
                && index == 0) {

            return moduleEnabled(page - 1);
        }

        return switch (page) {

            case 1 ->
                    CombatAssist.autoInventory;

            case 2, 3 -> switch (index) {

                case 1 -> config.autoSwap;

                case 2 -> config.swapBack;

                case 3 -> config.ghostBlocks;

                case 4 -> config.smartMode;

                case 5 -> config.smartDamage;

                default -> false;
            };

            case 4 ->
                    CombatAssist.swordSwapBack;

            case 5 -> switch (index) {

                case 0 -> config.playerOnly;

                case 1 -> config.smartMode;

                case 2 -> config.smartDamage;

                case 3 -> config.antiSuicide;

                case 4 -> config.ghostBlocks;

                case 5 -> config.autoSwap;

                default -> false;
            };

            default -> false;
        };
    }

    private void toggleSetting(
            int index
    ) {

        if (page >= 1
                && page <= 4
                && index == 0) {

            toggleModule(page - 1);

            return;
        }

        switch (page) {

            case 1 -> {

                CombatAssist.autoInventory =
                        !CombatAssist.autoInventory;
            }

            case 2, 3 -> {

                switch (index) {

                    case 1 ->
                            config.autoSwap =
                                    !config.autoSwap;

                    case 2 ->
                            config.swapBack =
                                    !config.swapBack;

                    case 3 ->
                            config.ghostBlocks =
                                    !config.ghostBlocks;

                    case 4 ->
                            config.smartMode =
                                    !config.smartMode;

                    case 5 ->
                            config.smartDamage =
                                    !config.smartDamage;
                }
            }

            case 4 -> {

                CombatAssist.swordSwapBack =
                        !CombatAssist.swordSwapBack;
            }

            case 5 -> {

                switch (index) {

                    case 0 ->
                            config.playerOnly =
                                    !config.playerOnly;

                    case 1 ->
                            config.smartMode =
                                    !config.smartMode;

                    case 2 ->
                            config.smartDamage =
                                    !config.smartDamage;

                    case 3 ->
                            config.antiSuicide =
                                    !config.antiSuicide;

                    case 4 ->
                            config.ghostBlocks =
                                    !config.ghostBlocks;

                    case 5 ->
                            config.autoSwap =
                                    !config.autoSwap;
                }
            }
        }

        saveSettings();
    }

    private void saveSettings() {

        config.autoTotem =
                CombatAssist.autoTotem;

        config.autoSword =
                CombatAssist.autoSword;

        config.autoInventory =
                CombatAssist.autoInventory;

        config.swordSwapBack =
                CombatAssist.swordSwapBack;

        config.save();
    }

    private void openPage(
            int newPage
    ) {

        saveSettings();

        if (minecraft != null) {

            minecraft.setScreen(
                    new PremiumMenu(newPage)
            );
        }
    }

    private void closeMenu() {

        saveSettings();

        if (minecraft != null) {

            minecraft.setScreen(null);
        }
    }

    @Override
    public void renderBackground(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float delta
    ) {

        // Drawn once in render.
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

                0x55000000
        );

        drawBackgroundPanel(graphics);

        drawSidebar(graphics);

        drawHeader(graphics);

        if (page == 0) {

            drawDashboard(
                    graphics,
                    mouseX,
                    mouseY
            );

        } else {

            drawSettingsPage(
                    graphics,
                    mouseX,
                    mouseY
            );
        }

        super.render(
                graphics,
                mouseX,
                mouseY,
                delta
        );
    }

    private void drawBackgroundPanel(
            GuiGraphics graphics
    ) {

        roundedPanel(

                graphics,

                left - 5,

                top - 5,

                MENU_WIDTH + 10,

                MENU_HEIGHT + 10,

                0x33000000
        );

        roundedPanel(

                graphics,

                left - 1,

                top - 1,

                MENU_WIDTH + 2,

                MENU_HEIGHT + 2,

                DARK_PURPLE
        );

        roundedPanel(

                graphics,

                left,

                top,

                MENU_WIDTH,

                MENU_HEIGHT,

                PANEL
        );

        graphics.fill(

                left + 6,

                top,

                left + MENU_WIDTH - 6,

                top + 2,

                PURPLE
        );
    }

    private void drawSidebar(
            GuiGraphics graphics
    ) {

        roundedPanel(

                graphics,

                left + 3,

                top + 3,

                81,

                MENU_HEIGHT - 6,

                SIDEBAR
        );

        graphics.fill(

                left + 86,

                top + 7,

                left + 87,

                top + MENU_HEIGHT - 7,

                BORDER
        );

        drawCrown(

                graphics,

                left + 43,

                top + 11
        );

        graphics.drawCenteredString(

                font,

                "PREMIUM",

                left + 43,

                top + 33,

                WHITE
        );

        graphics.drawCenteredString(

                font,

                "C L I E N T",

                left + 43,

                top + 45,

                PURPLE
        );

        graphics.fill(

                left + 10,

                top + 60,

                left + 76,

                top + 61,

                BORDER
        );

        graphics.fill(

                left + 10,

                top + 174,

                left + 76,

                top + 175,

                BORDER
        );

        int enabled = 0;

        for (int i = 0; i < 4; i++) {

            if (moduleEnabled(i)) {

                enabled++;
            }
        }

        graphics.drawCenteredString(

                font,

                enabled + " Active",

                left + 43,

                top + 183,

                GREEN
        );

        graphics.drawCenteredString(

                font,

                "V3.0 UI",

                left + 43,

                top + 199,

                GRAY
        );
    }

    private void drawHeader(
            GuiGraphics graphics
    ) {

        String title = switch (page) {

            case 1 -> "AUTO TOTEM";

            case 2 -> "CRYSTAL MACRO";

            case 3 -> "ANCHOR MACRO";

            case 4 -> "AUTO SWORD";

            case 5 -> "GENERAL SETTINGS";

            default -> "COMBAT MODULES";
        };

        graphics.drawString(

                font,

                title,

                left + 98,

                top + 13,

                WHITE
        );

        graphics.fill(

                left + 97,

                top + 28,

                left + 298,

                top + 29,

                BORDER
        );

        graphics.fill(

                left + 97,

                top + 28,

                left + 141,

                top + 29,

                PURPLE
        );
    }

    private void drawDashboard(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {

        for (int i = 0; i < 4; i++) {

            int x = left + 95;

            int y = top + 36 + i * 43;

            boolean hovered =

                    mouseX >= x

                    && mouseX < x + 205

                    && mouseY >= y

                    && mouseY < y + 37;

            roundedPanel(

                    graphics,

                    x,

                    y,

                    205,

                    37,

                    hovered ? HOVER : CARD
            );

            graphics.fill(

                    x + 2,

                    y + 6,

                    x + 4,

                    y + 31,

                    COLORS[i]
            );

            graphics.drawString(

                    font,

                    MODULES[i],

                    x + 11,

                    y + 7,

                    WHITE
            );

            graphics.drawString(

                    font,

                    DESCRIPTIONS[i],

                    x + 11,

                    y + 21,

                    GRAY
            );

            if (moduleEnabled(i)) {

                graphics.fill(

                        x + 124,

                        y + 8,

                        x + 128,

                        y + 12,

                        GREEN
                );
            }
        }
    }

    private void drawSettingsPage(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {

        String[] labels =
                settingLabels();

        for (int i = 0;
             i < labels.length;
             i++) {

            int x = left + 95;

            int y = top + 36 + i * 25;

            boolean hovered =

                    mouseX >= x

                    && mouseX < x + 205

                    && mouseY >= y

                    && mouseY < y + 22;

            roundedPanel(

                    graphics,

                    x,

                    y,

                    205,

                    22,

                    hovered ? HOVER : CARD
            );

            graphics.drawString(

                    font,

                    labels[i],

                    x + 9,

                    y + 7,

                    WHITE
            );
        }
    }

    private void drawCrown(
            GuiGraphics graphics,
            int centerX,
            int y
    ) {

        String[] crown = {

                "0000001000000",

                "1000011100001",

                "1100011100011",

                "1110111110111",

                "0111111111110",

                "0112112112110",

                "0111111111110",

                "0333333333330"
        };

        int size = 2;

        int startX = centerX - 13;

        for (int row = 0;
             row < crown.length;
             row++) {

            for (int col = 0;
                 col < crown[row].length();
                 col++) {

                char pixel =
                        crown[row].charAt(col);

                int color = switch (pixel) {

                    case '1' -> GOLD;

                    case '2' -> PURPLE;

                    case '3' -> 0xFFFFA500;

                    default -> 0;
                };

                if (color == 0) {

                    continue;
                }

                int px = startX + col * size;

                int py = y + row * size;

                graphics.fill(

                        px,

                        py,

                        px + size,

                        py + size,

                        color
                );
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

        if (w < 7 || h < 7) {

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

                x + 3,

                y,

                x + w - 3,

                y + h,

                color
        );

        graphics.fill(

                x + 1,

                y + 1,

                x + 3,

                y + h - 1,

                color
        );

        graphics.fill(

                x + w - 3,

                y + 1,

                x + w - 1,

                y + h - 1,

                color
        );

        graphics.fill(

                x,

                y + 3,

                x + 1,

                y + h - 3,

                color
        );

        graphics.fill(

                x + w - 1,

                y + 3,

                x + w,

                y + h - 3,

                color
        );
    }

    @Override
    public void onClose() {

        saveSettings();

        if (page != 0) {

            openPage(0);

        } else {

            closeMenu();
        }
    }

    @Override
    public boolean isPauseScreen() {

        return false;
    }
}
