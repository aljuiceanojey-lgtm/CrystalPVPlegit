package dev.premium.client.modules;

import dev.premium.client.PremiumClient;

import net.minecraft.client.Minecraft;

import net.minecraft.core.BlockPos;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class SmartMode {

    public record Placement(
            BlockPos pos,
            boolean anchor,
            double damage
    ) {}

    public static Placement findBest(
            Minecraft mc,
            LivingEntity target
    ) {

        if (mc.player == null
                || mc.level == null
                || target == null) {
            return null;
        }

        var config = PremiumClient.CONFIG;

        Placement best = null;

        double bestScore = -Double.MAX_VALUE;

        BlockPos center = target.blockPosition();

        boolean hasCrystal =
                HotbarManager.has(mc, Items.END_CRYSTAL);

        boolean hasObsidian =
                HotbarManager.has(mc, Items.OBSIDIAN);

        boolean hasAnchor =
                HotbarManager.has(mc, Items.RESPAWN_ANCHOR);

        boolean hasGlowstone =
                HotbarManager.has(mc, Items.GLOWSTONE);

        for (int x = -2; x <= 2; x++) {

            for (int z = -2; z <= 2; z++) {

                if (x == 0 && z == 0) continue;

                BlockPos pos = center.offset(x, 0, z);

                double reach =
                        mc.player.blockInteractionRange();

                if (mc.player.getEyePosition()
                        .distanceTo(Vec3.atCenterOf(pos))
                        > reach) {

                    continue;
                }

                var state = mc.level.getBlockState(pos);

                boolean existingBase =
                        state.is(Blocks.OBSIDIAN)
                        || state.is(Blocks.BEDROCK);

                boolean clear =
                        state.isAir()
                        && mc.level.getEntities(
                                null,
                                new AABB(pos)
                        ).isEmpty();

                if (!existingBase && !clear) {
                    continue;
                }

                if (!existingBase
                        && !mc.level.getBlockState(pos.below())
                        .isFaceSturdy(
                                mc.level,
                                pos.below(),
                                net.minecraft.core.Direction.UP
                        )) {

                    continue;
                }

                for (boolean anchor :
                        new boolean[]{false, true}) {

                    if (anchor) {

                        if (!config.autoAnchor) continue;

                        if (!hasAnchor || !hasGlowstone) {
                            continue;
                        }

                        if (mc.level.dimension()
                                == Level.NETHER) {
                            continue;
                        }

                        if (!clear) continue;

                    } else {

                        if (!config.autoCrystal) continue;

                        if (!hasCrystal) continue;

                        if (!existingBase && !hasObsidian) {
                            continue;
                        }

                        if (!mc.level.getBlockState(
                                pos.above()).isAir()) {
                            continue;
                        }

                        AABB crystalSpace =
                                new AABB(pos.above())
                                        .expandTowards(0, 1, 0);

                        if (!mc.level.getEntities(
                                null,
                                crystalSpace
                        ).isEmpty()) {

                            continue;
                        }
                    }

                    Vec3 explosion = anchor

                            ? Vec3.atCenterOf(pos)

                            : new Vec3(
                                    pos.getX() + 0.5,
                                    pos.getY() + 1.0,
                                    pos.getZ() + 0.5
                            );

                    double enemyDamage =
                            DamageCalculator.estimate(
                                    mc,
                                    target,
                                    explosion,
                                    anchor
                            );

                    double selfDamage =
                            DamageCalculator.estimate(
                                    mc,
                                    mc.player,
                                    explosion,
                                    anchor
                            );

                    if (config.smartDamage) {

                        if (enemyDamage < config.minDamage) {
                            continue;
                        }

                        if (selfDamage > config.maxSelfDamage) {
                            continue;
                        }
                    }

                    if (config.antiSuicide) {

                        double health =
                                mc.player.getHealth()
                                + mc.player.getAbsorptionAmount();

                        if (selfDamage >= health - 2.0) {
                            continue;
                        }
                    }

                    double score = config.smartMode

                            ? enemyDamage - selfDamage * 0.65

                            : -mc.player.getEyePosition()
                                    .distanceTo(
                                            Vec3.atCenterOf(pos)
                                    );

                    if (score > bestScore) {

                        bestScore = score;

                        best = new Placement(
                                pos,
                                anchor,
                                enemyDamage
                        );
                    }
                }
            }
        }

        return best;
    }
}
