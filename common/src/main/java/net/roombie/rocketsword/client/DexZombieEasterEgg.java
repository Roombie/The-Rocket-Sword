package net.roombie.rocketsword.client;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;

import net.roombie.rocketsword.Constants;

import java.util.UUID;

/**
 * Selects a deterministic subset of normal zombies for the Dex Zombie
 * texture Easter egg.
 */
public final class DexZombieEasterEgg {

    // SETTINGS

    // 2% is approximately one out of every 50 zombies.
    private static final int CHANCE_PERCENT = 2;


    private static OverrideMode localOverrideMode = OverrideMode.RANDOM;
    private static OverrideMode serverMode = OverrideMode.RANDOM;
    private static ClientLevel serverModeLevel = null;


    // Texture
    private static final ResourceLocation DEX_ZOMBIE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(
                    Constants.MOD_ID,
                    "textures/entity/dex_zombie.png"
            );


    /*
     * ============================================================
     * SHOULD USE DEX TEXTURE
     * ============================================================
     */

    public static boolean shouldUseDexTexture(
            Zombie zombie
    ) {

        if (zombie.level() != serverModeLevel) {
            serverMode = OverrideMode.RANDOM;
        }

        /*
         * AbstractZombieRenderer also renders zombie variants. Limit this
         * Easter egg to the base minecraft:zombie entity type so husks,
         * drowned, and other variants keep their normal textures.
         */

        if (
                zombie.getType()
                        != EntityType.ZOMBIE
        ) {

            return false;
        }


        OverrideMode effectiveMode = localOverrideMode != OverrideMode.RANDOM
                ? localOverrideMode
                : serverMode;

        if (effectiveMode == OverrideMode.ON) {
            return true;
        }

        if (effectiveMode == OverrideMode.OFF) {
            return false;
        }


        /*
         * Derive the roll from the zombie UUID instead of using Random every
         * frame. A zombie selected as Dex therefore stays Dex for its lifetime.
         */

        UUID uuid =
                zombie.getUUID();


        long value =
                uuid.getMostSignificantBits()
                        ^ Long.rotateLeft(
                        uuid.getLeastSignificantBits(),
                        32
                )

                        // Easter-egg-specific salt.
                        ^ 0xD3E5A0B1E5L;


        value =
                mix64(value);


        // Map the mixed value to a stable roll from 0 through 99.
        int roll =
                (int) Math.floorMod(
                        value,
                        100L
                );


        return roll < CHANCE_PERCENT;
    }


    /*
     * ============================================================
     * TEXTURE GETTER
     * ============================================================
     */

    public static ResourceLocation getTexture() {

        return DEX_ZOMBIE_TEXTURE;
    }

    public static void setLocalOverrideMode(OverrideMode mode) {
        localOverrideMode = mode;
    }

    public static OverrideMode getLocalOverrideMode() {
        return localOverrideMode;
    }

    public static void setServerMode(OverrideMode mode) {
        serverMode = mode;
        serverModeLevel = Minecraft.getInstance().level;
    }

    public static OverrideMode getServerMode() {
        return serverMode;
    }


    // Mix the UUID-derived bits to improve the distribution of the roll.

    private static long mix64(
            long value
    ) {

        value =
                (value ^ (value >>> 33))
                        * 0xff51afd7ed558ccdl;


        value =
                (value ^ (value >>> 33))
                        * 0xc4ceb9fe1a85ec53l;


        return value
                ^ (value >>> 33);
    }


    private DexZombieEasterEgg() {
    }
}
