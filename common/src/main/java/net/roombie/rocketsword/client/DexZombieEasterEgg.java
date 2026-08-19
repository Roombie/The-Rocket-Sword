package net.roombie.rocketsword.client;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;

import net.roombie.rocketsword.Constants;

import java.util.UUID;

public final class DexZombieEasterEgg {

    // SETTINGS

    /*
     * 2% = aproximadamente 1 de cada 50 zombies.
     */
    private static final int CHANCE_PERCENT = 2;


    /*
     * Déjalo true mientras probamos.
     *
     * true  = todos los zombies normales tendrán Dex
     * false = solamente 2%
     */
    private static final boolean FORCE_FOR_TESTING = false;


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

        /*
         * ========================================================
         * ONLY NORMAL ZOMBIES
         * ========================================================
         *
         * AbstractZombieRenderer también es utilizado por otras
         * variantes de Zombie.
         *
         * No queremos modificar:
         *
         * - Husks
         * - Drowned
         * - otras variantes
         *
         * Solamente:
         *
         * minecraft:zombie
         */

        if (
                zombie.getType()
                        != EntityType.ZOMBIE
        ) {

            return false;
        }


        /*
         * Testing override.
         */
        if (FORCE_FOR_TESTING) {

            return true;
        }


        /*
         * ========================================================
         * STABLE PER-ENTITY CHANCE
         * ========================================================
         *
         * Utilizamos el UUID del zombie.
         *
         * NO utilizamos Random cada frame.
         *
         * Por eso un zombie que fue seleccionado como Dex seguirá
         * siendo Dex durante toda su existencia.
         */

        UUID uuid =
                zombie.getUUID();


        long value =
                uuid.getMostSignificantBits()
                        ^ Long.rotateLeft(
                        uuid.getLeastSignificantBits(),
                        32
                )

                        /*
                         * Salt específico para este Easter egg.
                         */
                        ^ 0xD3E5A0B1E5L;


        value =
                mix64(value);


        /*
         * Resultado:
         *
         * 0 ... 99
         */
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


    /*
     * ============================================================
     * HASH
     * ============================================================
     *
     * Distribuye mejor los bits del UUID.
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


    private DexZombieEasterEgg() {
    }
}