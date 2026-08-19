package net.roombie.rocketsword.gameplay;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import net.roombie.rocketsword.config.RocketSwordConfig;
import net.roombie.rocketsword.enchantment.ModEnchantments;
import net.roombie.rocketsword.entity.RocketProjectileEntity;
import net.roombie.rocketsword.item.RocketSwordItem;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;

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

    public static final byte THANOS_GG_EVENT = 127;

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
        private int trailTicks;


        /*
         * Marks that the next relevant fall should perform
         * the Zero-G enchantment check.
         */
        private boolean fallProtection;

        private DashState(
                int trailTicks,
                boolean fallProtection
        ) {
            this.trailTicks = trailTicks;
            this.fallProtection = fallProtection;
        }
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
        RocketSwordConfig.Values config =
                RocketSwordConfig.values();

        DASH_STATES.put(
                player,
                new DashState(
                        config.dashTrailTicks(),
                        config.preventDashFallDamage()
                )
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


        RocketSwordConfig.Values config =
                RocketSwordConfig.values();

        if (!config.meleeBoostEnabled()) {
            return;
        }

        Vec3 look =
                player.getLookAngle();

        double power =
                config.meleeBoostPower();

        player.push(
                look.x * power,
                look.y * power
                        + config.meleeVerticalBoost(),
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
            LivingEntity deadEntity,
            DamageSource damageSource
    ) {

        RocketProjectileEntity rocket =
                null;


        Entity directEntity =
                damageSource.getDirectEntity();


        Entity causingEntity =
                damageSource.getEntity();


        /*
         * ============================================================
         * DETECT ROCKET
         * ============================================================
         */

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
         * ============================================================
         * EXISTING JOJO / DEX KILL EFFECTS
         * ============================================================
         */

        if (rocket != null) {

            String ownerName =
                    rocket.getEntityData()
                            .get(
                                    RocketProjectileEntity.OWNER_NAME
                            );

            RocketSwordConfig.Values config =
                    RocketSwordConfig.values();

            boolean isJojo =
                    ownerName.equals(
                            config.jojoPlayerName()
                    );

            boolean isDex =
                    ownerName.equals(
                            config.dexPlayerName()
                    );


            if (
                    (isJojo || isDex)
                            && rocket.level()
                            instanceof ServerLevel serverLevel
            ) {

                rocket.triggerKillEffects(
                        serverLevel
                );
            }
        }


        /*
         * ============================================================
         * THANOS GG
         * ============================================================
         *
         * Solo queremos hacerlo si murió la Ender Dragon.
         */

        if (
                !(deadEntity instanceof EnderDragon)
        ) {
            return;
        }


        ServerPlayer killer =
                null;


        /*
         * Caso 1:
         *
         * Ender Dragon muere por un rocket disparado
         * desde la Rocket Sword.
         */

        if (
                rocket != null
                        && rocket.getOwner()
                        instanceof ServerPlayer serverPlayer
        ) {

            killer =
                    serverPlayer;
        }


        /*
         * Caso 2:
         *
         * Ender Dragon muere directamente por un golpe
         * de la Rocket Sword.
         */

        else if (
                directEntity
                        instanceof ServerPlayer serverPlayer

                        && serverPlayer
                        .getMainHandItem()
                        .getItem()

                        instanceof RocketSwordItem
        ) {

            killer =
                    serverPlayer;
        }


        /*
         * Ninguna Rocket Sword participó en el golpe mortal.
         */

        if (killer == null) {
            return;
        }


        /*
         * Mandamos el evento vanilla al jugador.
         *
         * El LocalPlayerMixin lo detectará en su cliente.
         */

        if (
                killer.level()
                        instanceof ServerLevel serverLevel
        ) {

            serverLevel.broadcastEntityEvent(
                    killer,
                    THANOS_GG_EVENT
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