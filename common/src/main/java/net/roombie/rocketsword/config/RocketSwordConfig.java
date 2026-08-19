package net.roombie.rocketsword.config;

import java.util.Objects;

/**
 * Stores the loader-neutral Rocket Sword configuration used by common gameplay code.
 *
 * <p>Fabric, Forge, and NeoForge load their own configuration files and publish a
 * validated {@link Values} snapshot through {@link #apply(Values)}.</p>
 */
public final class RocketSwordConfig {

    private static volatile Values values = Values.defaults();

    private RocketSwordConfig() {
    }

    /**
     * Returns the current immutable configuration snapshot.
     *
     * @return the active Rocket Sword configuration
     */
    public static Values values() {
        return values;
    }

    /**
     * Replaces the active configuration with values loaded by a platform module.
     *
     * @param newValues the validated configuration to publish
     */
    public static void apply(Values newValues) {
        values = Objects.requireNonNull(newValues);
    }

    /**
     * Restores all settings to their built-in defaults.
     */
    public static void resetToDefaults() {
        values = Values.defaults();
    }


    /**
     * Immutable, validated configuration values shared by all loaders.
     */
    public record Values(

            // ---------------------------------------------------------
            // Special players
            // ---------------------------------------------------------

            String jojoPlayerName,
            String dexPlayerName,

            // ---------------------------------------------------------
            // Controls
            // ---------------------------------------------------------

            int holdThresholdTicks,
            int projectileFullChargeTicks,
            int firedCooldownTicks,

            // ---------------------------------------------------------
            // Right-click dash
            // ---------------------------------------------------------

            double dashPower,
            double dashVerticalBoost,
            int dashTrailTicks,
            boolean preventDashFallDamage,

            // ---------------------------------------------------------
            // Rocket projectile
            // ---------------------------------------------------------

            double projectileBaseSpeed,
            double projectileChargeSpeedBonus,
            double projectileInaccuracy,
            double explosionRadius,
            double directHitKnockback,
            double cakeChance,

            // ---------------------------------------------------------
            // Projectile recoil
            // ---------------------------------------------------------

            double recoilPower,
            double recoilVerticalBoost,

            // ---------------------------------------------------------
            // Rocket Strike
            // ---------------------------------------------------------

            boolean meleeBoostEnabled,
            int meleeStrikeWindowTicks,
            double meleeBoostPower,
            double meleeVerticalBoost,
            double firedMeleeDamage
    ) {

        /**
         * Validates and normalizes values supplied by all loader-specific
         * configuration implementations.
         */
        public Values {

            if (jojoPlayerName == null || jojoPlayerName.isBlank()) {
                jojoPlayerName = "XxJojolover69xX";
            }

            if (dexPlayerName == null || dexPlayerName.isBlank()) {
                dexPlayerName = "Dexnauter";
            }

            holdThresholdTicks =
                    clamp(holdThresholdTicks, 1, 40);

            projectileFullChargeTicks =
                    clamp(projectileFullChargeTicks, 2, 200);

            // Full charge must occur after the tap threshold to keep the actions distinct.
            projectileFullChargeTicks =
                    Math.max(
                            projectileFullChargeTicks,
                            holdThresholdTicks + 1
                    );

            firedCooldownTicks =
                    clamp(firedCooldownTicks, 1, 1200);

            dashPower =
                    clamp(dashPower, 0.0, 10.0);

            dashVerticalBoost =
                    clamp(dashVerticalBoost, -5.0, 5.0);

            dashTrailTicks =
                    clamp(dashTrailTicks, 0, 400);

            projectileBaseSpeed =
                    clamp(projectileBaseSpeed, 0.1, 20.0);

            projectileChargeSpeedBonus =
                    clamp(projectileChargeSpeedBonus, 0.0, 20.0);

            projectileInaccuracy =
                    clamp(projectileInaccuracy, 0.0, 20.0);

            explosionRadius =
                    clamp(explosionRadius, 0.1, 20.0);

            directHitKnockback =
                    clamp(directHitKnockback, 0.0, 20.0);

            cakeChance =
                    clamp(cakeChance, 0.0, 1.0);

            recoilPower =
                    clamp(recoilPower, 0.0, 10.0);

            recoilVerticalBoost =
                    clamp(recoilVerticalBoost, -5.0, 5.0);

            meleeStrikeWindowTicks =
                    clamp(meleeStrikeWindowTicks, 1, 40);

            meleeBoostPower =
                    clamp(meleeBoostPower, 0.0, 10.0);

            meleeVerticalBoost =
                    clamp(meleeVerticalBoost, -5.0, 5.0);

            firedMeleeDamage =
                    clamp(firedMeleeDamage, 0.0, 100.0);
        }


        public static Values defaults() {
            return new Values(

                    // Special players
                    "XxJojolover69xX",
                    "Dexnauter",

                    // Controls
                    8,      // Tap/hold threshold = 0.4 seconds
                    20,     // Full projectile charge = 1 second
                    60,     // Cooldown = 3 seconds

                    // Dash
                    2.0,
                    0.2,
                    20,
                    true,

                    // Projectile
                    2.0,
                    1.5,
                    0.5,
                    2.0,
                    5.0,
                    0.67,

                    // Recoil
                    0.6,
                    0.1,

                    // Rocket Strike
                    true,
                    12,     // 0.6 second window after a dash
                    0.45,
                    0.05,
                    1.0
            );
        }


        private static int clamp(int value, int min, int max) {
            return Math.max(min, Math.min(max, value));
        }

        private static double clamp(double value, double min, double max) {
            return Math.max(min, Math.min(max, value));
        }
    }
}