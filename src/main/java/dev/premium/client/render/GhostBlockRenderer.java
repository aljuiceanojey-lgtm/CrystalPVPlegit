package dev.premium.client.render;

import dev.premium.client.PremiumClient;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import net.minecraft.core.BlockPos;

import net.minecraft.resources.Identifier;

import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GhostBlockRenderer {

    public static final int GREEN = 0x32FF66;
    public static final int VIOLET = 0xBA55FF;
    public static final int WAITING = 0xBBBBCC;

    private static BlockPos currentPos;

    private static int currentColor = GREEN;

    private static int lifetime = 0;

    private static boolean registered = false;

    private static final int[][] EDGES = {

            {0, 1},
            {1, 3},
            {3, 2},
            {2, 0},

            {4, 5},
            {5, 7},
            {7, 6},
            {6, 4},

            {0, 4},
            {1, 5},
            {2, 6},
            {3, 7}
    };

    public static void register() {

        if (registered) return;

        registered = true;

        HudElementRegistry.addLast(

                Identifier.fromNamespaceAndPath(
                        "premiumclient",
                        "ghost_block_esp"
                ),

                (graphics, tickCounter) -> {

                    Minecraft mc = Minecraft.getInstance();

                    render(
                            graphics,
                            mc,
                            tickCounter.getGameTimeDeltaPartialTick(false)
                    );
                }
        );
    }

    public static void draw(
            Minecraft mc,
            BlockPos pos,
            boolean anchor
    ) {

        if (mc.level == null || pos == null) {
            return;
        }

        currentPos = pos.immutable();

        currentColor = anchor
                ? VIOLET
                : GREEN;

        lifetime = 8;
    }

    public static void waiting(BlockPos pos) {

        if (pos == null) {
            return;
        }

        currentPos = pos.immutable();

        currentColor = WAITING;

        lifetime = 8;
    }

    public static boolean hasReadyPreview() {

        return currentPos != null
                && lifetime > 0
                && currentColor != WAITING;
    }

    public static void clear() {

        currentPos = null;
        lifetime = 0;
    }

    public static void tick() {

        if (lifetime > 0) {

            lifetime--;

        } else {

            clear();
        }
    }

    private static void render(
            GuiGraphics graphics,
            Minecraft mc,
            float partialTick
    ) {

        if (mc.player == null
                || mc.level == null
                || mc.screen != null
                || currentPos == null
                || lifetime <= 0) {

            return;
        }

        if (PremiumClient.CONFIG == null) {
            return;
        }

        if (!PremiumClient.CONFIG.crystalEnabled) {
            return;
        }

        if (!PremiumClient.CONFIG.ghostBlocks) {
            return;
        }

        if (!mc.options.getCameraType().isFirstPerson()) {
            return;
        }

        int screenWidth = graphics.guiWidth();

        int screenHeight = graphics.guiHeight();

        Vec3 eye = mc.player.getEyePosition(partialTick);

        Vec3 forward = mc.player
                .getViewVector(partialTick)
                .normalize();

        Vec3 up = mc.player
                .getUpVector(partialTick)
                .normalize();

        Vec3 right = forward.cross(up).normalize();

        double fov = mc.options.fov().get();

        double focalLength =
                (screenHeight / 2.0)
                / Math.tan(Math.toRadians(fov / 2.0));

        double[][] points = new double[8][2];

        for (int i = 0; i < 8; i++) {

            double x = currentPos.getX() + (i & 1);

            double y = currentPos.getY()
                    + ((i >> 1) & 1);

            double z = currentPos.getZ()
                    + ((i >> 2) & 1);

            Vec3 relative =
                    new Vec3(x, y, z).subtract(eye);

            double depth = relative.dot(forward);

            if (depth <= 0.05) {
                return;
            }

            points[i][0] =
                    screenWidth / 2.0
                    + relative.dot(right)
                    * focalLength / depth;

            points[i][1] =
                    screenHeight / 2.0
                    - relative.dot(up)
                    * focalLength / depth;
        }

        int opacity = Math.max(
                5,
                Math.min(
                        80,
                        PremiumClient.CONFIG.ghostOpacity
                )
        );

        int alpha = opacity * 255 / 100;

        if (currentColor == WAITING) {
            alpha = 30;
        }

        int fillColor =
                (alpha << 24) | currentColor;

        int outlineColor =
                0xFF000000 | currentColor;

        fillCube(
                graphics,
                points,
                fillColor,
                screenWidth,
                screenHeight
        );

        for (int[] edge : EDGES) {

            double[] a = points[edge[0]];
            double[] b = points[edge[1]];

            drawLine(
                    graphics,
                    a[0],
                    a[1],
                    b[0],
                    b[1],
                    outlineColor,
                    screenWidth,
                    screenHeight
            );
        }
    }

    private static void fillCube(
            GuiGraphics graphics,
            double[][] points,
            int color,
            int width,
            int height
    ) {

        int minY = height;

        int maxY = 0;

        for (double[] point : points) {

            minY = Math.min(
                    minY,
                    (int) Math.floor(point[1])
            );

            maxY = Math.max(
                    maxY,
                    (int) Math.ceil(point[1])
            );
        }

        minY = Math.max(0, minY);
        maxY = Math.min(height - 1, maxY);

        List<Double> intersections =
                new ArrayList<>();

        for (int y = minY; y <= maxY; y++) {

            intersections.clear();

            double scanY = y + 0.5;

            for (int[] edge : EDGES) {

                double[] a = points[edge[0]];

                double[] b = points[edge[1]];

                if ((a[1] <= scanY && b[1] > scanY)
                        || (b[1] <= scanY && a[1] > scanY)) {

                    double t =
                            (scanY - a[1])
                            / (b[1] - a[1]);

                    double x =
                            a[0] + t * (b[0] - a[0]);

                    intersections.add(x);
                }
            }

            if (intersections.size() < 2) {
                continue;
            }

            double smallest =
                    Collections.min(intersections);

            double largest =
                    Collections.max(intersections);

            int left = Math.max(
                    0,
                    (int) Math.floor(smallest)
            );

            int right = Math.min(
                    width,
                    (int) Math.ceil(largest)
            );

            if (right > left) {

                graphics.fill(
                        left,
                        y,
                        right,
                        y + 1,
                        color
                );
            }
        }
    }

    private static void drawLine(
            GuiGraphics graphics,
            double x1,
            double y1,
            double x2,
            double y2,
            int color,
            int width,
            int height
    ) {

        double dx = x2 - x1;

        double dy = y2 - y1;

        int steps = (int) Math.ceil(
                Math.max(
                        Math.abs(dx),
                        Math.abs(dy)
                )
        );

        steps = Math.max(1, Math.min(steps, 4096));

        for (int i = 0; i <= steps; i++) {

            double t = (double) i / steps;

            int x = (int) Math.round(x1 + dx * t);

            int y = (int) Math.round(y1 + dy * t);

            if (x < 0
                    || y < 0
                    || x >= width
                    || y >= height) {

                continue;
            }

            graphics.fill(
                    x,
                    y,
                    x + 1,
                    y + 1,
                    color
            );
        }
    }
}
