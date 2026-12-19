package dev.premium.client.modules;

import dev.premium.client.PremiumClient;

import dev.premium.client.render.GhostBlockRenderer;

import net.minecraft.client.Minecraft;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import net.minecraft.world.entity.LivingEntity;

import net.minecraft.world.level.ClipContext;

import net.minecraft.world.level.block.Blocks;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class ContinuousPlanner {

    private static BlockPos waitingPosition;

    private static int previousTargetId = -1;

    private static int searchDelay = 0;

    private static String status = "Idle";

    public static void tick(Minecraft mc) {

        if (mc.player == null
                || mc.level == null
                || mc.screen != null) {

            reset();

            return;
        }

        var config = PremiumClient.CONFIG;

        if (!config.crystalEnabled
                || !config.ghostBlocks) {

            reset();

            return;
        }

        LivingEntity target =
                TargetManager.findTarget(mc);

        if (target == null) {

            reset();

            status = "Looking for target";

            return;
        }

        if (target.getId() != previousTargetId) {

            waitingPosition = null;

            previousTargetId = target.getId();

            searchDelay = 0;

            GhostBlockRenderer.clear();

            SmartMode.reset();
        }

        if (GhostBlockRenderer.hasReadyPreview()) {

            status = "Ready";

            return;
        }

        if (searchDelay > 0) {

            searchDelay--;

            if (waitingPosition != null) {

                GhostBlockRenderer.waiting(
                        waitingPosition
                );
            }

            return;
        }

        searchDelay = 5;

        waitingPosition =
                findWaitingPosition(mc, target);

        if (waitingPosition != null) {

            GhostBlockRenderer.waiting(
                    waitingPosition
            );

            status = "Planning";

        } else {

            status = "Searching";
        }
    }

    private static BlockPos findWaitingPosition(
            Minecraft mc,
            LivingEntity target
    ) {

        if (mc.player == null
                || mc.level == null) {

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

        BlockPos best = null;

        double bestScore =
                -Double.MAX_VALUE;

        for (int y = -4; y <= 1; y++) {

            for (int x = -3; x <= 3; x++) {

                for (int z = -3; z <= 3; z++) {

                    BlockPos pos =
                            center.offset(x, y, z);

                    Vec3 middle =
                            Vec3.atCenterOf(pos);

                    double distance =
                            eyes.distanceTo(middle);

                    if (distance > reach) {
                        continue;
                    }

                    var state =
                            mc.level.getBlockState(pos);

                    boolean existingBase =
                            state.is(Blocks.OBSIDIAN)
                            || state.is(Blocks.BEDROCK);

                    if (!existingBase) {

                        if (!state.isAir()) {
                            continue;
                        }

                        if (!mc.level.getEntities(
                                null,
                                new AABB(pos)
                        ).isEmpty()) {

                            continue;
                        }

                        BlockPos below =
                                pos.below();

                        if (!mc.level.getBlockState(
                                below
                        ).isFaceSturdy(
                                mc.level,
                                below,
                                Direction.UP
                        )) {

                            continue;
                        }
                    }

                    if (!mc.level.getBlockState(
                            pos.above()
                    ).isAir()) {

                        continue;
                    }

                    var hit = mc.level.clip(
                            new ClipContext(
                                    eyes,
                                    middle,
                                    ClipContext.Block.COLLIDER,
                                    ClipContext.Fluid.NONE,
                                    mc.player
                            )
                    );

                    if (hit.getType()
                            != HitResult.Type.MISS
                            && !hit.getBlockPos()
                            .equals(pos)) {

                        continue;
                    }

                    Vec3 direction =
                            middle.subtract(eyes)
                                    .normalize();

                    double alignment =
                            look.dot(direction);

                    double enemyDistance =
                            middle.distanceTo(
                                    target.position()
                            );

                    double score =
                            -enemyDistance
                            + alignment * 2.0
                            - distance * 0.15;

                    if (existingBase) {

                        score += 1.0;
                    }

                    if (y < 0) {

                        score += 0.5;
                    }

                    if (waitingPosition != null
                            && waitingPosition.equals(pos)) {

                        score += 1.0;
                    }

                    if (score > bestScore) {

                        bestScore = score;

                        best = pos.immutable();
                    }
                }
            }
        }

        return best;
    }

    public static String getStatus() {

        return status;
    }

    public static void reset() {

        waitingPosition = null;

        previousTargetId = -1;

        searchDelay = 0;

        status = "Idle";

        GhostBlockRenderer.clear();

        SmartMode.reset();
    }
}
