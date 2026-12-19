package dev.premium.client.modules;

import dev.premium.client.PremiumClient;

import net.minecraft.client.Minecraft;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

import java.util.Comparator;

public class TargetManager {

    public static LivingEntity findTarget(Minecraft mc) {

        if (mc.player == null || mc.level == null) {
            return null;
        }

        double range = PremiumClient.CONFIG.targetRange;

        return mc.level.getEntitiesOfClass(
                LivingEntity.class,

                mc.player.getBoundingBox().inflate(range),

                entity -> {

                    if (entity == mc.player) return false;

                    if (!entity.isAlive()) return false;

                    if (entity.isSpectator()) return false;

                    if (entity.isInvulnerable()) return false;

                    if (mc.player.distanceToSqr(entity)
                            > range * range) {
                        return false;
                    }

                    if (PremiumClient.CONFIG.playerOnly) {

                        return entity instanceof Player player
                                && !player.isCreative();
                    }

                    return entity instanceof Mob;
                }

        ).stream()

        .min(Comparator.comparingDouble(
                entity -> mc.player.distanceToSqr(entity)
        ))

        .orElse(null);
    }
}
