package dev.premium.client.modules;

import dev.premium.client.PremiumClient;
import dev.premium.client.render.GhostBlockRenderer;

import net.minecraft.client.Minecraft;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;

import net.minecraft.world.entity.boss.enderdragon.EndCrystal;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RespawnAnchorBlock;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class CrystalPvP {

    private enum Stage {
        IDLE,
        WAIT_BASE,
        WAIT_CRYSTAL,
        WAIT_ANCHOR,
        WAIT_CHARGE
    }

    private static Stage stage = Stage.IDLE;

    private static SmartMode.Placement preview;
    private static SmartMode.Placement active;

    private static LivingEntity target;

    private static int oldSlot = -1;
    private static int cooldown = 0;
    private static int timeout = 0;

    public static void tick(Minecraft mc) {

        var config = PremiumClient.CONFIG;

        if (mc.player == null
                || mc.level == null
                || mc.gameMode == null
                || mc.screen != null
                || !config.crystalEnabled
                || !mc.player.isAlive()
                || mc.player.isSpectator()) {

            reset(mc);
            return;
        }

        if (cooldown > 0) {
            cooldown--;
            return;
        }

        if (stage != Stage.IDLE) {

            timeout++;

            if (timeout > 20
                    || target == null
                    || !target.isAlive()
                    || target.level() != mc.level
                    || mc.player.distanceTo(target)
                       > config.targetRange
                    || active == null
                    || !aimingAt(mc, active.pos())) {

                finish(mc);
                return;
            }

            continueCombo(mc);
            return;
        }

        target = TargetManager.findTarget(mc);

        if (target == null) {
            preview = null;
            return;
        }

        if (mc.player.tickCount % 3 == 0
                || preview == null) {

            preview = SmartMode.findBest(mc, target);
        }

        if (preview == null) return;

        if (config.ghostBlocks
                && mc.player.tickCount % 3 == 0) {

            GhostBlockRenderer.draw(
                    mc,
                    preview.pos(),
                    preview.anchor()
            );
        }

        if (!aimingAt(mc, preview.pos())) return;

        SmartMode.Placement checked =
                SmartMode.findBest(mc, target);

        if (checked == null
                || !checked.pos().equals(preview.pos())
                || checked.anchor() != preview.anchor()) {

            preview = checked;
            return;
        }

        active = checked;
        oldSlot = HotbarManager.current(mc);
        timeout = 0;

        if (active.anchor()) {

            if (useItem(
                    mc,
                    Items.RESPAWN_ANCHOR,
                    active.pos().below()
            )) {

                stage = Stage.WAIT_ANCHOR;

            } else {
                finish(mc);
            }

        } else {

            var state =
                    mc.level.getBlockState(active.pos());

            if (state.is(Blocks.OBSIDIAN)
                    || state.is(Blocks.BEDROCK)) {

                stage = Stage.WAIT_BASE;
                continueCombo(mc);

            } else if (useItem(
                    mc,
                    Items.OBSIDIAN,
                    active.pos().below()
            )) {

                stage = Stage.WAIT_BASE;

            } else {
                finish(mc);
            }
        }
    }

    private static void continueCombo(Minecraft mc) {

        BlockPos pos = active.pos();

        var state = mc.level.getBlockState(pos);

        switch (stage) {

            case WAIT_BASE -> {

                if (!state.is(Blocks.OBSIDIAN)
                        && !state.is(Blocks.BEDROCK)) {
                    return;
                }

                if (!safeToExplode(mc)) {
                    finish(mc);
                    return;
                }

                if (useItem(mc, Items.END_CRYSTAL, pos)) {

                    stage = Stage.WAIT_CRYSTAL;
                    timeout = 0;

                } else {
                    finish(mc);
                }
            }

            case WAIT_CRYSTAL -> {

                Vec3 expected = new Vec3(
                        pos.getX() + 0.5,
                        pos.getY() + 1.0,
                        pos.getZ() + 0.5
                );

                var crystals = mc.level.getEntitiesOfClass(
                        EndCrystal.class,
                        new AABB(pos.above()).inflate(0.5)
                );

                for (EndCrystal crystal : crystals) {

                    if (!crystal.isAlive()) continue;

                    if (crystal.position()
                            .distanceTo(expected) > 0.3) {
                        continue;
                    }

                    if (!safeToExplode(mc)) {
                        finish(mc);
                        return;
                    }

                    double reach =
                            mc.player.entityInteractionRange();

                    if (mc.player.getEyePosition()
                            .distanceTo(crystal.position())
                            > reach) {
                        continue;
                    }

                    if (!mc.player.hasLineOfSight(crystal)) {
                        continue;
                    }

                    mc.gameMode.attack(mc.player, crystal);

                    mc.player.swing(
                            InteractionHand.MAIN_HAND
                    );

                    finish(mc);
                    return;
                }
            }

            case WAIT_ANCHOR -> {

                if (!state.is(Blocks.RESPAWN_ANCHOR)) {
                    return;
                }

                if (mc.level.dimension() == Level.NETHER) {
                    finish(mc);
                    return;
                }

                if (useItem(mc, Items.GLOWSTONE, pos)) {

                    stage = Stage.WAIT_CHARGE;
                    timeout = 0;

                } else {
                    finish(mc);
                }
            }

            case WAIT_CHARGE -> {

                if (!state.is(Blocks.RESPAWN_ANCHOR)) {
                    finish(mc);
                    return;
                }

                int charges = state.getValue(
                        RespawnAnchorBlock.CHARGE
                );

                if (charges < 1) return;

                if (mc.level.dimension() == Level.NETHER
                        || !safeToExplode(mc)) {

                    finish(mc);
                    return;
                }

                if (mc.player.getOffhandItem()
                        .is(Items.GLOWSTONE)) {

                    finish(mc);
                    return;
                }

                int slot = nonGlowstoneSlot(mc);

                if (slot == -1) {
                    finish(mc);
                    return;
                }

                if (PremiumClient.CONFIG.autoSwap) {

                    HotbarManager.restore(mc, slot);

                } else if (mc.player.getMainHandItem()
                        .is(Items.GLOWSTONE)) {

                    finish(mc);
                    return;
                }

                interact(mc, pos);
                finish(mc);
            }

            default -> {}
        }
    }

    private static boolean safeToExplode(Minecraft mc) {

        if (active == null || target == null) {
            return false;
        }

        BlockPos pos = active.pos();

        Vec3 explosion = active.anchor()

                ? Vec3.atCenterOf(pos)

                : new Vec3(
                        pos.getX() + 0.5,
                        pos.getY() + 1.0,
                        pos.getZ() + 0.5
                );

        double enemy =
                DamageCalculator.estimate(
                        mc,
                        target,
                        explosion,
                        active.anchor()
                );

        double self =
                DamageCalculator.estimate(
                        mc,
                        mc.player,
                        explosion,
                        active.anchor()
                );

        var config = PremiumClient.CONFIG;

        if (config.smartDamage
                && (enemy < config.minDamage
                || self > config.maxSelfDamage)) {

            return false;
        }

        double health =
                mc.player.getHealth()
                + mc.player.getAbsorptionAmount();

        return !config.antiSuicide
                || self < health - 2.0;
    }

    private static boolean useItem(
            Minecraft mc,
            Item item,
            BlockPos pos
    ) {

        if (PremiumClient.CONFIG.autoSwap) {

            if (!HotbarManager.select(mc, item)) {
                return false;
            }

        } else if (!mc.player.getMainHandItem().is(item)) {

            return false;
        }

        return interact(mc, pos);
    }

    private static boolean interact(
            Minecraft mc,
            BlockPos pos
    ) {

        Vec3 hit = new Vec3(
                pos.getX() + 0.5,
                pos.getY() + 1.0,
                pos.getZ() + 0.5
        );

        if (mc.player.getEyePosition().distanceTo(hit)
                > mc.player.blockInteractionRange()) {

            return false;
        }

        BlockHitResult result =
                new BlockHitResult(
                        hit,
                        Direction.UP,
                        pos,
                        false
                );

        var action = mc.gameMode.useItemOn(
                mc.player,
                InteractionHand.MAIN_HAND,
                result
        );

        if (action.consumesAction()) {

            mc.player.swing(InteractionHand.MAIN_HAND);

            return true;
        }

        return false;
    }

    private static boolean aimingAt(
            Minecraft mc,
            BlockPos pos
    ) {

        Vec3 start = mc.player.getEyePosition();

        Vec3 end = start.add(
                mc.player.getViewVector(1.0F)
                        .scale(mc.player.blockInteractionRange())
        );

        var intersection =
                new AABB(pos)
                        .inflate(0.025)
                        .clip(start, end);

        if (intersection.isEmpty()) return false;

        BlockHitResult obstruction = mc.level.clip(
                new ClipContext(
                        start,
                        intersection.get(),
                        ClipContext.Block.COLLIDER,
                        ClipContext.Fluid.NONE,
                        mc.player
                )
        );

        return obstruction.getType() == HitResult.Type.MISS
                || obstruction.getBlockPos().equals(pos);
    }

    private static int nonGlowstoneSlot(Minecraft mc) {

        for (int slot = 0; slot < 9; slot++) {

            if (!mc.player.getInventory()
                    .getItem(slot)
                    .is(Items.GLOWSTONE)) {

                return slot;
            }
        }

        return -1;
    }

    private static void finish(Minecraft mc) {

        reset(mc);
        cooldown = 6;
    }

    private static void reset(Minecraft mc) {

        if (mc.player != null
                && PremiumClient.CONFIG.swapBack
                && oldSlot >= 0) {

            HotbarManager.restore(mc, oldSlot);
        }

        stage = Stage.IDLE;

        active = null;
        preview = null;
        target = null;

        oldSlot = -1;
        timeout = 0;
        cooldown = 0;
    }
}
