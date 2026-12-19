package dev.premium.client.modules;

import net.minecraft.client.Minecraft;

import net.minecraft.world.item.Item;

public class HotbarManager {

    public static int find(
            Minecraft mc,
            Item item
    ) {

        if (mc.player == null) return -1;

        for (int slot = 0; slot < 9; slot++) {

            if (mc.player.getInventory()
                    .getItem(slot)
                    .is(item)) {

                return slot;
            }
        }

        return -1;
    }

    public static boolean has(
            Minecraft mc,
            Item item
    ) {

        return find(mc, item) != -1;
    }

    public static boolean select(
            Minecraft mc,
            Item item
    ) {

        if (mc.player == null) return false;

        int slot = find(mc, item);

        if (slot == -1) return false;

        mc.player.getInventory().setSelectedSlot(slot);

        return true;
    }

    public static int current(Minecraft mc) {

        if (mc.player == null) return -1;

        return mc.player.getInventory()
                .getSelectedSlot();
    }

    public static void restore(
            Minecraft mc,
            int slot
    ) {

        if (mc.player == null) return;

        if (slot < 0 || slot > 8) return;

        mc.player.getInventory().setSelectedSlot(slot);
    }
}
