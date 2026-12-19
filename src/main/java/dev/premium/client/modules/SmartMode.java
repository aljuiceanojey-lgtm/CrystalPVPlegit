package dev.premium.client.modules;

import dev.premium.client.PremiumClient;

import net.minecraft.client.Minecraft;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import net.minecraft.world.entity.LivingEntity;

import net.minecraft.world.item.Items;

import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;

import net.minecraft.world.level.block.Blocks;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class SmartMode {

    private static final int SEARCH_RADIUS = 3;

    private static final int SEARCH_DEPTH = 4;

    private static final int SEARCH_HEIGHT = 1;

    private static String lastReason =
            "Waiting for target";

    private static BlockPos lastPosition;

    private static boolean lastAnchor = false;

    private static int lastTargetId = -1;

    public record Placement(
            BlockPos pos,
            boolean anchor,
            double damage
    ) {}

    public static String getLastReason() {

        return lastReason;
    }

    public static void reset() {

        lastPosition = null;

        lastTargetId = -1;

        lastAnchor = false;

        lastReason = "Waiting for target";
    }

    public static Placement findBest(
            Minecraft mc,
            LivingEntity target
    ) {

        if (mc.player == null
                || mc.level == null
                || target == null
                || !target.isAlive()) {

            reset();

            return null;
        }

        if (lastTargetId != target.getId()) {

            lastPosition = null;

            lastTargetId = target.getId();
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

        boolean canCrystal =
                config.autoCrystal && hasCrystal;

        boolean canAnchor =
                config.autoAnchor
                        && hasAnchor
                        && hasGlowstone
                        && mc.level.dimension()
                        != Level.NETHER;

        if (!canCrystal && !canAnchor) {

            lastReason =
                    "Check macros and hotbar items";

            lastPosition = null;

            return null;
        }

        BlockPos center =
                target.blockPosition();

        Vec3 eyes =
                mc.player.getEyePosition();

        Vec3 look =
                mc.player.getViewVector(1.0F)
                        .normalize();

        double reach =
                mc.player.blockInteractionRange();

        double health =
                mc.player.getHealth()
                + mc.player.getAbsorptionAmount();

        Placement best = null;

        double bestScore =
                -Double.MAX_VALUE;

        int suitablePositions = 0;

        int blockedPositions = 0;

        int unsafePositions = 0;

        int lowDamagePositions = 0;

        int missingBasePositions = 0;

        for (int y = -SEARCH_DEPTH;
             y <= SEARCH_HEIGHT;
             y++) {

            for (int x = -SEARCH_RADIUS;
                 x <= SEARCH_RADIUS;
                 x++) {

                for (int z = -SEARCH_RADIUS;
                     z <= SEARCH_RADIUS;
                     z++) {

                    BlockPos pos =
                            center.offset(x, y, z);

                    Vec3 middle =
                            Vec3.atCenterOf(pos);

                    double distance =
                            eyes.distanceTo(middle);

                    if (distance > reach + 0.5) {
                        continue;
                    }

                    var state =
                            mc.level.getBlockState(pos);

                    boolean existingBase =
                            state.is(Blocks.OBSIDIAN)
                            || state.is(Blocks.BEDROCK);

                    boolean empty =
                            state.isAir();

                    if (!existingBase && !empty) {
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

                    if (!existingBase) {

                        if (!mc.level.getEntities(
                                null,
                                new AABB(pos)
                        ).isEmpty()) {

                            continue;
                        }
                    }

                    Vec3 topPoint =
                            new Vec3(
                                    pos.getX() + 0.5,
                                    pos.getY() + 1.0,
                                    pos.getZ() + 0.5
                            );

                    Vec3 placementPoint =
                            new Vec3(
                                    pos.getX() + 0.5,
                                    pos.getY(),
                                    pos.getZ() + 0.5
                            );

                    if (eyes.distanceTo(topPoint)
                            > reach) {

                        continue;
                    }

                    if (!existingBase
                            && eyes.distanceTo(
                            placementPoint
                    ) > reach) {

                        continue;
                    }

                    BlockPos clickedBlock =
                            existingBase
                                    ? pos
                                    : pos.below();

                    Vec3 clickedPoint =
                            existingBase
                                    ? topPoint
                                    : placementPoint;

                    if (!canSee(
                            mc,
                            clickedPoint,
                            clickedBlock
                    )) {

                        blockedPositions++;

                        continue;
                    }

                    boolean hole =
                            isHole(mc, pos, center);

                    boolean lowerPosition =
                            pos.getY() < center.getY();

                    Vec3 direction =
                            middle.subtract(eyes)
                                    .normalize();

                    double alignment =
                            look.dot(direction);

                    alignment = Math.max(
                            -1.0,
                            Math.min(1.0, alignment)
                    );

                    boolean alreadyAiming =
                            aimingNear(mc, pos);

                    for (int type = 0;
                         type < 2;
                         type++) {

                        boolean anchor =
                                type == 1;

                        if (anchor) {

                            if (!canAnchor) {
                                continue;
                            }

                            if (!empty || !supported) {
                                continue;
                            }

                        } else {

                            if (!canCrystal) {
                                continue;
                            }

                            if (!existingBase
                                    && !hasObsidian) {

                                missingBasePositions++;

                                continue;
                            }

                            if (!mc.level.getBlockState(
                                    pos.above()
                            ).isAir()) {

                                continue;
                            }

                            AABB crystalSpace =
                                    new AABB(pos.above())
                                            .expandTowards(
                                                    0,
                                                    1,
                                                    0
                                            );

                            if (!mc.level.getEntities(
                                    null,
                                    crystalSpace
                            ).isEmpty()) {

                                continue;
                            }
                        }

                        suitablePositions++;

                        Vec3 explosion =
                                anchor
                                        ? middle
                                        : topPoint;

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

                        if (config.antiSuicide
                                && selfDamage
                                >= health - 2.0) {

                            unsafePositions++;

                            continue;
                        }

                        if (config.smartDamage) {

                            if (enemyDamage
                                    < config.minDamage) {

                                lowDamagePositions++;

                                continue;
                            }

                            if (selfDamage
                                    > config.maxSelfDamage) {

                                unsafePositions++;

                                continue;
                            }
                        }

                        double score;

                        if (config.smartMode) {

                            score =
                                    enemyDamage
                                    - selfDamage * 0.70;

                            // Prefer positions close
                            // to the crosshair.

                            score +=
                                    (alignment + 1.0)
                                            * 1.5;

                            if (alreadyAiming) {

                                score += 3.5;
                            }

                            // Prefer an existing base.

                            if (existingBase
                                    && !anchor) {

                                score += 2.0;
                            }

                            // Prefer suitable holes.

                            if (hole && !anchor) {

                                score += 1.5;
                            }

                            if (lowerPosition) {

                                score += 0.5;
                            }

                            // Avoid unnecessarily
                            // distant placements.

                            score -= distance * 0.20;

                            // Reduce position flicker.

                            if (lastPosition != null
                                    && lastPosition.equals(pos)
                                    && lastAnchor == anchor) {

                                score += 2.0;
                            }

                        } else {

                            score =
                                    alignment * 4.0
                                    - distance;
                        }

                        if (score > bestScore) {

                            bestScore = score;

                            best = new Placement(
                                    pos.immutable(),
                                    anchor,
                                    enemyDamage
                            );
                        }
                    }
                }
            }
        }

        if (best != null) {

            lastPosition = best.pos();

            lastAnchor = best.anchor();

            if (best.anchor()) {

                lastReason = "Anchor ready";

            } else if (isHole(
                    mc,
                    best.pos(),
                    center
            )) {

                lastReason = "Hole crystal ready";

            } else {

                lastReason = "Crystal ready";
            }

            return best;
        }

        lastPosition = null;

        if (unsafePositions > 0) {

            lastReason = "Self damage protection";

        } else if (lowDamagePositions > 0) {

            lastReason = "Enemy damage too low";

        } else if (missingBasePositions > 0
                && suitablePositions == 0) {

            lastReason = "Missing obsidian";

        } else if (blockedPositions > 0
                && suitablePositions == 0) {

            lastReason = "Placement obstructed";

        } else {

            lastReason = "Searching for suitable position";
        }

        return null;
    }

    private static boolean canSee(
            Minecraft mc,
            Vec3 point,
            BlockPos expectedBlock
    ) {

        if (mc.player == null
                || mc.level == null) {

            return false;
        }

        Vec3 eyes =
                mc.player.getEyePosition();

        BlockHitResult hit =
                mc.level.clip(
                        new ClipContext(
                                eyes,
                                point,
                                ClipContext.Block.COLLIDER,
                                ClipContext.Fluid.NONE,
                                mc.player
                        )
                );

        return hit.getType() == HitResult.Type.MISS
                || hit.getBlockPos().equals(
                expectedBlock
        );
    }

    private static boolean aimingNear(
            Minecraft mc,
            BlockPos pos
    ) {

        if (mc.player == null) {
            return false;
        }

        Vec3 start =
                mc.player.getEyePosition();

        Vec3 end =
                start.add(
                        mc.player
                                .getViewVector(1.0F)
                                .scale(
                                        mc.player
                                                .blockInteractionRange()
                                )
                );

        return new AABB(pos)
                .inflate(0.18)
                .clip(start, end)
                .isPresent();
    }

    private static boolean isHole(
            Minecraft mc,
            BlockPos pos,
            BlockPos targetPos
    ) {

        if (mc.level == null) {
            return false;
        }

        if (pos.getY() >= targetPos.getY()) {
            return false;
        }

        int walls = 0;

        Direction[] directions = {

                Direction.NORTH,
                Direction.SOUTH,
                Direction.EAST,
                Direction.WEST
        };

        for (Direction direction : directions) {

            BlockPos neighbor =
                    pos.relative(direction);

            var state =
                    mc.level.getBlockState(neighbor);

            if (state.isFaceSturdy(
                    mc.level,
                    neighbor,
                    direction.getOpposite()
            )) {

                walls++;
            }
        }

        return walls >= 2;
    }
}
