package dev.premium.client.render;

import net.minecraft.client.Minecraft;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;

public class GhostBlockRenderer {

    public static final int GREEN = 0x32FF66;

    public static final int VIOLET = 0xAA44FF;

    public static void draw(
            Minecraft mc,
            BlockPos pos,
            boolean anchor
    ) {

        if (mc.level == null || pos == null) {
            return;
        }

        int color = anchor ? VIOLET : GREEN;

        DustParticleOptions dust =
                new DustParticleOptions(color, 0.6F);

        double x = pos.getX();
        double y = pos.getY();
        double z = pos.getZ();

        for (int i = 0; i <= 5; i++) {

            double t = i / 5.0;

            for (int a = 0; a <= 1; a++) {

                for (int b = 0; b <= 1; b++) {

                    particle(mc, dust,
                            x + t, y + a, z + b);

                    particle(mc, dust,
                            x + a, y + t, z + b);

                    particle(mc, dust,
                            x + a, y + b, z + t);
                }
            }
        }
    }

    private static void particle(
            Minecraft mc,
            DustParticleOptions dust,
            double x,
            double y,
            double z
    ) {

        if (mc.level == null) return;

        mc.level.addParticle(
                dust,
                x,
                y,
                z,
                0,
                0,
                0
        );
    }
}
