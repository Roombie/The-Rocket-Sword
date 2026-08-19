package net.roombie.rocketsword.gameplay;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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

/**
 * Contains loader-independent Rocket Sword gameplay state and event handling.
 *
 * <p>Loader modules forward their platform-specific events here so Fabric, Forge,
 * and NeoForge share the same behavior.</p>
 */
public final class RocketSwordGameplay {

    // Weak keys allow player state to disappear when the player instance is no longer referenced.

    public static final byte THANOS_GG_EVENT = 127;

    private static final Map<Player, DashState> DASH_STATES =
            new WeakHashMap<>();


    private static final class DashState {

        private int trailTicks;
        private boolean fallProtection;

        // A Rocket Strike is available only once during the configured post-dash window.
        private int rocketStrikeTicks;
        private boolean rocketStrikeAvailable;

        // Lets the one intentional Rocket Strike keep normal melee damage during cooldown.
        private boolean rocketStrikeDamagePending;

        private DashState(
                int trailTicks,
                boolean fallProtection,
                int rocketStrikeTicks,
                boolean rocketStrikeAvailable
        ) {
            this.trailTicks = trailTicks;
            this.fallProtection = fallProtection;
            this.rocketStrikeTicks = rocketStrikeTicks;
            this.rocketStrikeAvailable = rocketStrikeAvailable;
            this.rocketStrikeDamagePending = false;
        }
    }


    /**
     * Starts the server-side state for a newly performed Rocket Dash.
     *
     * @param player the player performing the dash
     */
    public static void startDash(
            Player player
    ) {

        // Gameplay state is authoritative on the server.
        if (player.level().isClientSide) {
            return;
        }


        // A new dash replaces previous trail, fall-protection, and Rocket Strike state.
        RocketSwordConfig.Values config =
                RocketSwordConfig.values();

        DASH_STATES.put(
                player,
                new DashState(
                        config.dashTrailTicks(),
                        config.preventDashFallDamage(),
                        config.meleeStrikeWindowTicks(),
                        config.meleeBoostEnabled()
                )
        );
    }


    /**
     * Advances server-side dash state and emits the configured firework trail.
     *
     * @param player the player whose dash state should be updated
     */
    public static void tickPlayer(
            Player player
    ) {

        // Particles and gameplay state are handled only by the server.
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


        // Expire the intentional Rocket Strike window if the player does not use it.
        if (
                state.rocketStrikeAvailable
                        && state.rocketStrikeTicks > 0
        ) {
            state.rocketStrikeTicks--;

            if (state.rocketStrikeTicks <= 0) {
                state.rocketStrikeAvailable = false;
            }
        }


        // Vanilla melee damage is applied synchronously after the attack callback.
        // If another mod cancels that attack, discard the unused damage bypass here
        // so it cannot leak into a later melee hit.
        if (state.rocketStrikeDamagePending) {
            state.rocketStrikeDamagePending = false;
        }

        cleanupState(
                player,
                state
        );
    }


    /**
     * Consumes the pending post-dash fall check and reports whether Zero-G cancels
     * the fall damage. The entire inventory is searched so the player may switch
     * away from the sword while airborne.
     *
     * @param player the player receiving fall damage
     * @return {@code true} when Zero-G should cancel the fall damage
     */
    public static boolean consumeFallProtection(
            Player player
    ) {

        DashState state =
                DASH_STATES.get(
                        player
                );


        // No dash is armed, or its fall check was already consumed.
        if (
                state == null
                        || !state.fallProtection
        ) {
            return false;
        }


        // Consume the state even without Zero-G so a dash cannot stay armed indefinitely.
        state.fallProtection = false;


        // Other dash features may keep the state alive after the fall check is consumed.
        cleanupState(
                player,
                state
        );


        // Zero-G may be on any Rocket Sword in the player's inventory.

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


            // Ignore non-Rocket Sword items.
            if (
                    !(stack.getItem()
                            instanceof RocketSwordItem)
            ) {
                continue;
            }


            // Read Zero-G from this Rocket Sword.
            int zeroGLevel =
                    ModEnchantments.getLevel(
                            stack,
                            player.level(),
                            ModEnchantments.ZERO_G
                    );


            // Treat any positive level as active in case the enchantment changes later.
            if (zeroGLevel > 0) {

                // Loader-specific hooks interpret true as "cancel this fall damage".
                return true;
            }
        }


        // No eligible Zero-G sword was found; allow normal fall damage.
        return false;
    }


    /**
     * Attempts to convert a melee attack into a Rocket Strike. A normal attack is
     * left untouched unless the player attacks during the configured post-dash window.
     *
     * @param player the attacking player
     */
    public static void onMeleeAttack(
            Player player
    ) {

        if (player.level().isClientSide) {
            return;
        }

        if (player.isSpectator()) {
            return;
        }

        ItemStack held =
                player.getMainHandItem();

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

        DashState state =
                DASH_STATES.get(player);

        // Without an active strike window, leave normal melee movement untouched.
        if (
                state == null
                        || !state.rocketStrikeAvailable
                        || state.rocketStrikeTicks <= 0
        ) {
            return;
        }

        // Consume the opportunity first so each dash can trigger at most one strike.
        state.rocketStrikeAvailable = false;
        state.rocketStrikeTicks = 0;
        state.rocketStrikeDamagePending = true;

        Vec3 look =
                player.getLookAngle();

        // Horizontal-only direction keeps camera pitch from adding unintended vertical force.
        Vec3 horizontalLook =
                new Vec3(
                        look.x,
                        0.0D,
                        look.z
                );

        if (horizontalLook.lengthSqr() > 1.0E-6D) {
            horizontalLook =
                    horizontalLook.normalize();

            player.push(
                    horizontalLook.x
                            * config.meleeBoostPower(),
                    config.meleeVerticalBoost(),
                    horizontalLook.z
                            * config.meleeBoostPower()
            );

            player.hurtMarked = true;
        }

        // A lighter, higher-pitched launch sound gives the combo distinct feedback.
        player.level().playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.FIREWORK_ROCKET_LAUNCH,
                SoundSource.PLAYERS,
                0.7f,
                1.35f
        );
    }


    /**
     * Consumes the one-shot damage bypass created by a Rocket Strike. The bypass
     * allows that attack to keep normal sword damage even though the dash has already
     * started the weapon cooldown.
     *
     * @param player the attacking player
     * @return {@code true} when the current hit should keep normal melee damage
     */
    public static boolean consumeRocketStrikeDamageBypass(
            Player player
    ) {

        if (player.level().isClientSide) {
            return false;
        }

        DashState state =
                DASH_STATES.get(player);

        if (
                state == null
                        || !state.rocketStrikeDamagePending
        ) {
            return false;
        }

        state.rocketStrikeDamagePending = false;

        cleanupState(
                player,
                state
        );

        return true;
    }


    /**
     * Handles Rocket Sword kill effects and the Ender Dragon "Thanos GG" event.
     * Fabric, Forge, and NeoForge death hooks delegate to this method.
     *
     * @param deadEntity the entity that died
     * @param damageSource the source of the killing damage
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


        // Resolve a RocketProjectileEntity from either the direct or causing entity.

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


        // Preserve the special Jojo and Dex projectile kill effects.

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


        // The Thanos GG client event is only relevant when the Ender Dragon dies.

        if (
                !(deadEntity instanceof EnderDragon)
        ) {
            return;
        }


        ServerPlayer killer =
                null;


        // Case 1: the Ender Dragon was killed by a Rocket Sword projectile.

        if (
                rocket != null
                        && rocket.getOwner()
                        instanceof ServerPlayer serverPlayer
        ) {

            killer =
                    serverPlayer;
        }


        // Case 2: the Ender Dragon was killed by a direct Rocket Sword melee hit.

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


        // Ignore deaths that were not caused by the Rocket Sword.

        if (killer == null) {
            return;
        }


        // Broadcast a vanilla entity event; LocalPlayerMixin handles it on the client.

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


    private static void cleanupState(
            Player player,
            DashState state
    ) {

        // Keep the state until every dash-related feature has finished or been consumed.
        if (
                state.trailTicks > 0
                        || state.fallProtection
                        || state.rocketStrikeAvailable
                        || state.rocketStrikeDamagePending
        ) {
            return;
        }


        DASH_STATES.remove(
                player
        );
    }


    private RocketSwordGameplay() {
    }
}