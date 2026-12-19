package dev.premium.client.modules;

import dev.premium.client.PremiumClient;

import net.minecraft.client.Minecraft;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import net.minecraft.world.entity.LivingEntity;

import net.minecraft.world.item.Items;

import net.minecraft.world.level.Level;

import net.minecraft.world.level.block.Blocks;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class SmartMode {

    private static String lastReason =
            "Waiting for target";

    public record Placement(
            BlockPos pos,
            boolean anchor,
            double damage
    ) {}

    public static String getLastReason() {

        return lastReason;
    }

    public static Placement findBest(
            Minecraft mc,
            LivingEntity target
    ) {

        if (mc.player == null
                || mc.level == null) {

            lastReason = "World not loaded";

            return null;
        }

        if (target == null || !target.isAlive()) {

            lastReason = "No valid target";

            return null;
        }

        var config = PremiumClient.CONFIG;

        boolean hasCrystal =
                HotbarManager.has(
                        mc,
                        Items.END_CRYSTAL
                );

        boolean hasObsidian =
                HotbarManager.has(
                        mc,
                        Items.OBSIDIAN
                );

        boolean hasAnchor =
                HotbarManager.has(
                        mc,
                        Items.RESPAWN_ANCHOR
                );

        boolean hasGlowstone =
                HotbarManager.has(
                        mc,
                        Items.GLOWSTONE
                );

        if (!config.autoCrystal
                && !config.autoAnchor) {

            lastReason = "Both macros disabled";

            return null;
        }

        boolean canCrystal =
                config.autoCrystal
                        && hasCrystal;

        boolean canAnchor =
                config.autoAnchor
                        && hasAnchor
                        && hasGlowstone
                        && mc.level.dimension()
                        != Level.NETHER;

        if (!canCrystal && !canAnchor) {

            if (config.autoCrystal && !hasCrystal) {

                lastReason = "Missing End Crystal";

            } else if (config.autoAnchor && !hasAnchor) {

                lastReason = "Missing Respawn Anchor";

            } else if (config.autoAnchor
                    && !hasGlowstone) {

                lastReason = "Missing Glowstone";

            } else if (mc.level.dimension()
                    == Level.NETHER) {

                lastReason = "Anchor unavailable here";

            } else {

                lastReason = "Missing hotbar items";
            }

            return null;
        }

        BlockPos center =
                target.blockPosition();

        Placement best = null;

        double bestScore =
                -Double.MAX_VALUE;

        int inReachCount = 0;

        int validPositionCount = 0;

        int lowDamageCount = 0;

        int highSelfDamageCount = 0;

        int lethalCount = 0;

        int missingBaseCount = 0;

        double reach =
                mc.player.blockInteractionRange();

        Vec3 eyes =
                mc.player.getEyePosition();

        for (int y = -1; y <= 1; y++) {

            for (int x = -2; x <= 2; x++) {

                for (int z = -2; z <= 2; z++) {

                    BlockPos pos =
                            center.offset(x, y, z);

                    Vec3 blockCenter =
                            Vec3.atCenterOf(pos);

                    if (eyes.distanceTo(blockCenter)
                            > reach) {

                        continue;
                    }

                    inReachCount++;

                    var state =
                            mc.level.getBlockState(pos);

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

                    boolean supported =
                            mc.level.getBlockState(
                                    pos.below()
                            ).isFaceSturdy(
                                    mc.level,
                                    pos.below(),
                                    Direction.UP
                            );

                    if (!existingBase && !supported) {
                        continue;
                    }

                    for (int mode = 0;
                         mode < 2;
                         mode++) {

                        boolean anchor = mode == 1;

                        if (anchor) {

                            if (!canAnchor) continue;

                            if (!clear) continue;

                            if (!supported) continue;

                        } else {

                            if (!canCrystal) continue;

                            if (!existingBase
                                    && !hasObsidian) {

                                missingBaseCount++;

                                continue;
                            }

                            if (!mc.level.getBlockState(
                                    pos.above()
                            ).isAir()) {

                                continue;
                            }

                            AABB space =
                                    new AABB(pos.above())
                                            .expandTowards(
                                                    0,
                                                    1,
                                                    0
                                            );

                            if (!mc.level.getEntities(
                                    null,
                                    space
                            ).isEmpty()) {

                                continue;
                            }
                        }

                        Vec3 interactionPoint;

                        if (existingBase && !anchor) {

                            interactionPoint =
                                    new Vec3(
                                            pos.getX() + 0.5,
                                            pos.getY() + 1.0,
                                            pos.getZ() + 0.5
                                    );

                        } else {

                            interactionPoint =
                                    new Vec3(
                                            pos.getX() + 0.5,
                                            pos.getY(),
                                            pos.getZ() + 0.5
                                    );
                        }

                        if (eyes.distanceTo(
                                interactionPoint
                        ) > reach) {

                            continue;
                        }

                        validPositionCount++;

                        Vec3 explosion;

                        if (anchor) {

                            explosion =
                                    Vec3.atCenterOf(pos);

                        } else {

                            explosion =
                                    new Vec3(
                                            pos.getX() + 0.5,
                                            pos.getY() + 1.0,
                                            pos.getZ() + 0.5
                                    );
                        }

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

                        double health =
                                mc.player.getHealth()
                                + mc.player
                                .getAbsorptionAmount();

                        if (config.antiSuicide
                                && selfDamage
                                >= health - 2.0) {

                            lethalCount++;

                            continue;
                        }

                        if (config.smartDamage) {

                            if (enemyDamage
                                    < config.minDamage) {

                                lowDamageCount++;

                                continue;
                            }

                            if (selfDamage
                                    > config.maxSelfDamage) {

                                highSelfDamageCount++;

                                continue;
                            }
                        }

                        double score;

                        if (config.smartMode) {

                            score = enemyDamage
                                    - selfDamage * 0.65;

                        } else {

                            score = -eyes.distanceTo(
                                    blockCenter
                            );
                        }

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
        }

        if (best != null) {

            lastReason = best.anchor()
                    ? "Anchor position found"
                    : "Crystal position found";

            return best;
        }

        if (inReachCount == 0) {

            lastReason = "Target outside placement reach";

        } else if (validPositionCount == 0
                && missingBaseCount > 0) {

            lastReason = "Missing Obsidian";

        } else if (validPositionCount == 0) {

            lastReason = "No valid placement space";

        } else if (highSelfDamageCount > 0) {

            lastReason = "Self damage too high";

        } else if (lethalCount > 0) {

            lastReason = "Anti-suicide protection";

        } else if (lowDamageCount > 0) {

            lastReason = "Enemy damage too low";

        } else {

            lastReason = "No suitable position";
        }

        return null;
    }
}
