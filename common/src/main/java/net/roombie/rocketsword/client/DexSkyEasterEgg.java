package net.roombie.rocketsword.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

import net.roombie.rocketsword.Constants;

public final class DexSkyEasterEgg {

    /*
     * ============================================================
     * SETTINGS
     * ============================================================
     */

    private static final int CHANCE_PERCENT = 5;


    /*
     * Durante las pruebas puedes ponerlo en true.
     *
     * Cuando terminemos:
     *
     * false = 5% de los días
     * true  = siempre Dex
     */
    private static final boolean FORCE_FOR_TESTING = false;


    /*
     * ============================================================
     * TEXTURES
     * ============================================================
     */

    private static final ResourceLocation DEX_SUN =
            ResourceLocation.fromNamespaceAndPath(
                    Constants.MOD_ID,
                    "textures/environment/dex_sun.png"
            );


    private static final ResourceLocation DEX_MOON =
            ResourceLocation.fromNamespaceAndPath(
                    Constants.MOD_ID,
                    "textures/environment/dex_moon_phases.png"
            );


    /*
     * ============================================================
     * CACHE
     * ============================================================
     *
     * No queremos recalcular la probabilidad cada frame.
     *
     * Solo cambia cuando:
     *
     * - cambiamos de mundo
     * - cambia el día de Minecraft
     */

    private static ClientLevel cachedLevel = null;

    private static long cachedDay =
            Long.MIN_VALUE;

    private static boolean cachedResult =
            false;


    /*
     * ============================================================
     * SHOULD USE DEX SKY
     * ============================================================
     */

    public static boolean shouldUseDexSky(
            ClientLevel level
    ) {

        /*
         * Testing override.
         */
        if (FORCE_FOR_TESTING) {
            return true;
        }


        /*
         * Sin mundo cargado.
         */
        if (level == null) {
            return false;
        }


        /*
         * Solo Overworld.
         */
        if (
                !level.dimension()
                        .equals(Level.OVERWORLD)
        ) {

            return false;
        }


        /*
         * 24000 ticks = 1 Minecraft day.
         */
        long day =
                Math.floorDiv(
                        level.getDayTime(),
                        24000L
                );


        /*
         * ========================================================
         * RECALCULATE ONLY WHEN NECESSARY
         * ========================================================
         */

        if (
                level != cachedLevel
                        || day != cachedDay
        ) {

            cachedLevel =
                    level;

            cachedDay =
                    day;


            /*
             * Fixed salt + current day.
             *
             * This means the result is deterministic for that
             * Minecraft day instead of changing randomly every
             * frame.
             */
            long value =
                    mix64(
                            day
                                    ^ 0x6A09E667F3BCC909L
                    );


            int roll =
                    (int) Math.floorMod(
                            value,
                            100L
                    );


            cachedResult =
                    roll < CHANCE_PERCENT;
        }


        return cachedResult;
    }


    /*
     * ============================================================
     * TEXTURE GETTERS
     * ============================================================
     */

    public static ResourceLocation getSunTexture() {

        return DEX_SUN;
    }


    public static ResourceLocation getMoonTexture() {

        return DEX_MOON;
    }


    /*
     * ============================================================
     * HASH MIXER
     * ============================================================
     */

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


    private DexSkyEasterEgg() {
    }
}