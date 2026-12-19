package dev.premium.client.modules;

import net.minecraft.client.Minecraft;

import net.minecraft.core.BlockPos;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;

import net.minecraft.world.level.ClipContext;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class DamageCalculator {

    public static double estimate(
            Minecraft mc,
            LivingEntity entity,
            Vec3 explosion,
            boolean anchor
    ) {

        if (mc.level == null) return 0;

        double radius = anchor ? 10.0 : 12.0;

        double distance =
                entity.position().distanceTo(explosion);

        if (distance >= radius) return 0;

        double exposure =
                exposure(mc, entity, explosion);

        double impact =
                (1.0 - distance / radius) * exposure;

        double damage = Math.floor(
                (impact * impact + impact)
                        * 0.5 * 7.0 * radius + 1.0
        );

        double armor = entity.getArmorValue();

        double toughness = entity.getAttributeValue(
                Attributes.ARMOR_TOUGHNESS
        );

        double effectiveArmor = Math.min(
                20.0,
                Math.max(
                        armor * 0.2,
                        armor - damage / (2.0 + toughness / 4.0)
                )
        );

        return damage * (1.0 - effectiveArmor / 25.0);
    }

    private static double exposure(
            Minecraft mc,
            LivingEntity entity,
            Vec3 explosion
    ) {

        if (mc.level == null) return 0;

        AABB box = entity.getBoundingBox();

        int visible = 0;
        int total = 0;

        BlockPos source = BlockPos.containing(explosion);

        for (int x = 0; x <= 2; x++) {

            for (int y = 0; y <= 2; y++) {

                for (int z = 0; z <= 2; z++) {

                    double px = box.minX
                            + (box.maxX - box.minX) * x / 2.0;

                    double py = box.minY
                            + (box.maxY - box.minY) * y / 2.0;

                    double pz = box.minZ
                            + (box.maxZ - box.minZ) * z / 2.0;

                    Vec3 point = new Vec3(px, py, pz);

                    BlockHitResult hit = mc.level.clip(
                            new ClipContext(
                                    point,
                                    explosion,
                                    ClipContext.Block.COLLIDER,
                                    ClipContext.Fluid.NONE,
                                    entity
                            )
                    );

                    if (hit.getType() == HitResult.Type.MISS
                            || hit.getBlockPos().equals(source)) {

                        visible++;
                    }

                    total++;
                }
            }
        }

        return total == 0
                ? 0
                : (double) visible / total;
    }
}
