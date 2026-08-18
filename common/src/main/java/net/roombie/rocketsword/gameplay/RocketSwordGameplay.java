package net.roombie.rocketsword.gameplay;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import net.roombie.rocketsword.Constants;
import net.roombie.rocketsword.enchantment.ModEnchantments;
import net.roombie.rocketsword.entity.RocketProjectileEntity;
import net.roombie.rocketsword.item.RocketSwordItem;

import java.util.Map;
import java.util.WeakHashMap;

public final class RocketSwordGameplay {

    /*
     * ============================================================
     * DASH STATE STORAGE
     * ============================================================
     *
     * Replaces the NeoForge-only player persistent data that the
     * original mod used:
     *
     *     rocketDash
     *     dashTrailTicks
     *
     * This version works from common code on both Fabric and
     * NeoForge.
     */

    private static final Map<Player, DashState> DASH_STATES =
            new WeakHashMap<>();


    /*
     * ============================================================
     * DASH STATE
     * ============================================================
     */

    private static final class DashState {

        /*
         * Firework particles remain behind the player
         * for 20 ticks after the dash.
         */
        private int trailTicks = 20;


        /*
         * Marks that the next relevant fall should perform
         * the Zero-G enchantment check.
         */
        private boolean fallProtection = true;
    }


    /*
     * ============================================================
     * START DASH
     * ============================================================
     *
     * Called by RocketSwordItem.applyRocketDash().
     */

    public static void startDash(
            Player player
    ) {

        /*
         * Gameplay state is maintained server-side.
         */
        if (player.level().isClientSide) {
            return;
        }


        /*
         * A new dash replaces the previous dash state.
         *
         * This resets:
         *
         * - particle trail to 20 ticks
         * - Zero-G fall check
         */
        DASH_STATES.put(
                player,
                new DashState()
        );
    }


    /*
     * ============================================================
     * PLAYER TICK
     * ============================================================
     *
     * Restores the original firework particle trail that appears
     * behind the player after performing a Rocket Sword dash.
     */

    public static void tickPlayer(
            Player player
    ) {

        /*
         * Particles should only be spawned by the server.
         */
        if (
                !(player.level()
                        instanceof ServerLevel serverLevel)
        ) {
            return;
        }


        DashState state =
                DASH_STATES.get(
                        player
                );


        if (state == null) {
            return;
        }


        /*
         * ========================================================
         * DASH PARTICLE TRAIL
         * ========================================================
         */

        if (state.trailTicks > 0) {

            serverLevel.sendParticles(
                    ParticleTypes.FIREWORK,

                    player.getX(),
                    player.getY() + 0.5,
                    player.getZ(),

                    3,

                    0.2,
                    0.2,
                    0.2,

                    0.05
            );


            state.trailTicks--;
        }


        /*
         * Remove state only when:
         *
         * - particle trail is finished
         * - fall protection has already been consumed
         */
        cleanupState(
                player,
                state
        );
    }


    /*
     * ============================================================
     * ZERO-G FALL PROTECTION
     * ============================================================
     *
     * Called when the player receives a fall event/damage event.
     *
     * The important behavior from the latest NeoForge version:
     *
     * - A normal Rocket Sword dash does NOT protect against fall.
     * - Zero-G must be present.
     * - The entire inventory is checked.
     * - The player can therefore switch away from the sword
     *   while airborne.
     * - The dash flag is consumed after the first fall check.
     */

    public static boolean consumeFallProtection(
            Player player
    ) {

        DashState state =
                DASH_STATES.get(
                        player
                );


        /*
         * Player has not recently performed a dash,
         * or the fall check was already consumed.
         */
        if (
                state == null
                        || !state.fallProtection
        ) {
            return false;
        }


        /*
         * IMPORTANT:
         *
         * Always consume the fall state here.
         *
         * Even if the player does NOT have Zero-G,
         * the dash does not remain armed forever.
         */
        state.fallProtection = false;


        /*
         * We can already attempt cleanup.
         *
         * If trailTicks > 0 the state remains until the
         * particle trail finishes.
         */
        cleanupState(
                player,
                state
        );


        /*
         * ========================================================
         * SEARCH INVENTORY FOR ZERO-G
         * ========================================================
         *
         * This deliberately checks every inventory slot instead
         * of only the main hand.
         */

        for (
                int slot = 0;
                slot
                        < player.getInventory()
                        .getContainerSize();
                slot++
        ) {

            ItemStack stack =
                    player.getInventory()
                            .getItem(slot);


            /*
             * Ignore everything that isn't a Rocket Sword.
             */
            if (
                    !(stack.getItem()
                            instanceof RocketSwordItem)
            ) {
                continue;
            }


            /*
             * Read Zero-G from this particular Rocket Sword.
             */
            int zeroGLevel =
                    ModEnchantments.getLevel(
                            stack,
                            player.level(),
                            ModEnchantments.ZERO_G
                    );


            /*
             * Zero-G only has one level, but > 0 keeps
             * this robust if its definition changes later.
             */
            if (zeroGLevel > 0) {

                /*
                 * true tells the loader-specific event:
                 *
                 * "cancel this fall damage"
                 */
                return true;
            }
        }


        /*
         * Player dashed but does not possess a
         * Rocket Sword with Zero-G.
         *
         * Allow normal fall damage.
         */
        return false;
    }


    /*
     * ============================================================
     * LEFT-CLICK ROCKET BOOST
     * ============================================================
     *
     * Restores the latest behavior from neoforge-original.
     *
     * Whenever the player attacks while holding the Rocket Sword,
     * they receive a smaller forward rocket boost.
     */

    public static void onMeleeAttack(
            Player player
    ) {

        /*
         * Fabric may invoke its attack callback on both logical
         * sides, so actual velocity modification happens only
         * on the server.
         */
        if (player.level().isClientSide) {
            return;
        }


        /*
         * Spectators should never receive gameplay movement.
         */
        if (player.isSpectator()) {
            return;
        }


        ItemStack held =
                player.getMainHandItem();


        /*
         * Only the Rocket Sword receives this ability.
         */
        if (
                !(held.getItem()
                        instanceof RocketSwordItem)
        ) {
            return;
        }


        Vec3 look =
                player.getLookAngle();


        /*
         * Latest original values:
         *
         * Previous migration:
         *
         *     1.5 power
         *     +0.3 Y
         *
         * Latest original mod:
         *
         *     0.9 power
         *     +0.2 Y
         */
        double power = 0.9D;


        player.push(
                look.x * power,

                look.y * power
                        + 0.2D,

                look.z * power
        );


        /*
         * Force velocity synchronization to the client.
         */
        player.hurtMarked = true;
    }


    /*
     * ============================================================
     * PROJECTILE KILL DETECTION
     * ============================================================
     *
     * Called by:
     *
     * FabricRocketSwordEvents
     * NeoForgeRocketSwordEvents
     *
     * whenever a LivingEntity dies.
     */

    public static void onLivingDeath(
            DamageSource damageSource
    ) {

        RocketProjectileEntity rocket =
                null;


        /*
         * DamageSource can identify the rocket through
         * either the direct entity or the causing entity.
         */
        Entity directEntity =
                damageSource.getDirectEntity();


        Entity causingEntity =
                damageSource.getEntity();


        if (
                directEntity
                        instanceof RocketProjectileEntity projectile
        ) {

            rocket =
                    projectile;

        } else if (
                causingEntity
                        instanceof RocketProjectileEntity projectile
        ) {

            rocket =
                    projectile;
        }


        /*
         * Death was unrelated to our rocket.
         */
        if (rocket == null) {
            return;
        }


        /*
         * Determine which player originally launched it.
         */
        String ownerName =
                rocket.getEntityData()
                        .get(
                                RocketProjectileEntity.OWNER_NAME
                        );


        /*
         * ========================================================
         * SPECIAL PLAYER KILL EFFECTS
         * ========================================================
         *
         * Latest neoforge-original supports BOTH:
         *
         * - XxJojolover69xX
         * - Dexnauter
         *
         * Earlier migration code only checked Jojo,
         * which prevented Dex's kill effects from running.
         */

        boolean isJojo =
                ownerName.equals(
                        Constants.JOJO_PLAYER
                );


        boolean isDex =
                ownerName.equals(
                        Constants.DEX_PLAYER
                );


        if (!isJojo && !isDex) {
            return;
        }


        /*
         * triggerKillEffects() performs the actual:
         *
         * - random kill sound
         * - Jojo face
         * - Dex sound/effects
         */
        if (
                rocket.level()
                        instanceof ServerLevel serverLevel
        ) {

            rocket.triggerKillEffects(
                    serverLevel
            );
        }
    }


    /*
     * ============================================================
     * CLEANUP
     * ============================================================
     */

    private static void cleanupState(
            Player player,
            DashState state
    ) {

        /*
         * Don't remove the state while either feature
         * still needs it.
         */
        if (
                state.trailTicks > 0
                        || state.fallProtection
        ) {
            return;
        }


        DASH_STATES.remove(
                player
        );
    }


    /*
     * Utility-only class.
     */
    private RocketSwordGameplay() {
    }
}