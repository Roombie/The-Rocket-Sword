package net.roombie.rocketsword.gameplay;

import net.roombie.rocketsword.client.OverrideMode;

import java.util.UUID;

public final class DexEntitySelector {

    public static boolean isSelected(UUID uuid, long salt, OverrideMode mode, int chancePercent) {
        if (mode == OverrideMode.ON) {
            return true;
        }
        if (mode == OverrideMode.OFF) {
            return false;
        }

        long value = uuid.getMostSignificantBits()
                ^ Long.rotateLeft(uuid.getLeastSignificantBits(), 32)
                ^ salt;
        value = (value ^ (value >>> 33)) * 0xff51afd7ed558ccdl;
        value = (value ^ (value >>> 33)) * 0xc4ceb9fe1a85ec53l;
        value ^= value >>> 33;
        return Math.floorMod(value, 100L) < chancePercent;
    }

    private DexEntitySelector() {
    }
}
