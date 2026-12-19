package dev.premium.client.gui;

import net.minecraft.client.gui.GuiGraphics;

public class PremiumLogo {

    public static void draw(
            GuiGraphics graphics,
            int centerX,
            int y
    ) {

        String[] crown = {
                "00000100000",
                "10001110001",
                "11001110011",
                "11111111111",
                "01111111110",
                "01112121110",
                "01111111110",
                "03333333330"
        };

        int size = 2;
        int x = centerX - 11;

        for (int row = 0; row < crown.length; row++) {

            for (int col = 0; col < crown[row].length(); col++) {

                char pixel = crown[row].charAt(col);

                int color = switch (pixel) {

                    case '1' -> 0xFFFFD700;
                    case '2' -> 0xFFA855F7;
                    case '3' -> 0xFFFFA500;

                    default -> 0;
                };

                if (color == 0) continue;

                graphics.fill(
                        x + col * size,
                        y + row * size,
                        x + col * size + size,
                        y + row * size + size,
                        color
                );
            }
        }
    }
}
