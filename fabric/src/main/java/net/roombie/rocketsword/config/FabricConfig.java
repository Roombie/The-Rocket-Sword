package net.roombie.rocketsword.config;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Loads and persists Fabric-specific Rocket Sword configuration values.
 */
public final class FabricConfig {

    private static final Path CONFIG_PATH =
            FabricLoader.getInstance()
                    .getConfigDir()
                    .resolve("rocketswordmod.properties");

    private FabricConfig() {
    }

    /**
     * Loads the Fabric configuration and publishes the validated values to common code.
     * Missing configuration files are created with the built-in defaults.
     */
    public static void load() {

        Properties properties = new Properties();

        if (Files.exists(CONFIG_PATH)) {
            try (InputStream input = Files.newInputStream(CONFIG_PATH)) {
                properties.load(input);
            } catch (IOException e) {
                System.err.println(
                        "[Rocket Sword] Failed to load Fabric config: "
                                + e.getMessage()
                );
            }
        }

        RocketSwordConfig.Values defaults =
                RocketSwordConfig.Values.defaults();


        // ---------------------------------------------------------
        // Special players
        // ---------------------------------------------------------

        String jojoPlayerName = getString(
                properties,
                "specialPlayers.jojoPlayerName",
                defaults.jojoPlayerName()
        );

        String dexPlayerName = getString(
                properties,
                "specialPlayers.dexPlayerName",
                defaults.dexPlayerName()
        );


        // ---------------------------------------------------------
        // Controls
        // ---------------------------------------------------------

        int holdThresholdTicks = getInt(
                properties,
                "controls.holdThresholdTicks",
                defaults.holdThresholdTicks()
        );

        int projectileFullChargeTicks = getInt(
                properties,
                "controls.projectileFullChargeTicks",
                defaults.projectileFullChargeTicks()
        );

        int firedCooldownTicks = getInt(
                properties,
                "controls.firedCooldownTicks",
                defaults.firedCooldownTicks()
        );


        // ---------------------------------------------------------
        // Dash
        // ---------------------------------------------------------

        double dashPower = getDouble(
                properties,
                "dash.power",
                defaults.dashPower()
        );

        double dashVerticalBoost = getDouble(
                properties,
                "dash.verticalBoost",
                defaults.dashVerticalBoost()
        );

        int dashTrailTicks = getInt(
                properties,
                "dash.trailTicks",
                defaults.dashTrailTicks()
        );

        boolean preventDashFallDamage = getBoolean(
                properties,
                "dash.preventFallDamage",
                defaults.preventDashFallDamage()
        );


        // ---------------------------------------------------------
        // Projectile
        // ---------------------------------------------------------

        double projectileBaseSpeed = getDouble(
                properties,
                "projectile.baseSpeed",
                defaults.projectileBaseSpeed()
        );

        double projectileChargeSpeedBonus = getDouble(
                properties,
                "projectile.chargeSpeedBonus",
                defaults.projectileChargeSpeedBonus()
        );

        double projectileInaccuracy = getDouble(
                properties,
                "projectile.inaccuracy",
                defaults.projectileInaccuracy()
        );

        double explosionRadius = getDouble(
                properties,
                "projectile.explosionRadius",
                defaults.explosionRadius()
        );

        double directHitKnockback = getDouble(
                properties,
                "projectile.directHitKnockback",
                defaults.directHitKnockback()
        );

        double cakeChance = getDouble(
                properties,
                "projectile.cakeChance",
                defaults.cakeChance()
        );


        // ---------------------------------------------------------
        // Recoil
        // ---------------------------------------------------------

        double recoilPower = getDouble(
                properties,
                "recoil.power",
                defaults.recoilPower()
        );

        double recoilVerticalBoost = getDouble(
                properties,
                "recoil.verticalBoost",
                defaults.recoilVerticalBoost()
        );


        // ---------------------------------------------------------
        // Rocket Strike
        // ---------------------------------------------------------

        boolean meleeBoostEnabled = getBoolean(
                properties,
                "melee.boostEnabled",
                defaults.meleeBoostEnabled()
        );

        int meleeStrikeWindowTicks = getInt(
                properties,
                "melee.strikeWindowTicks",
                defaults.meleeStrikeWindowTicks()
        );

        double meleeBoostPower = getDouble(
                properties,
                "melee.boostPower",
                defaults.meleeBoostPower()
        );

        double meleeVerticalBoost = getDouble(
                properties,
                "melee.verticalBoost",
                defaults.meleeVerticalBoost()
        );

        double firedMeleeDamage = getDouble(
                properties,
                "melee.firedDamage",
                defaults.firedMeleeDamage()
        );


        // ---------------------------------------------------------
        // Apply the validated Fabric values to the shared configuration.
        // ---------------------------------------------------------

        RocketSwordConfig.Values loadedValues =
                new RocketSwordConfig.Values(

                        jojoPlayerName,
                        dexPlayerName,

                        holdThresholdTicks,
                        projectileFullChargeTicks,
                        firedCooldownTicks,

                        dashPower,
                        dashVerticalBoost,
                        dashTrailTicks,
                        preventDashFallDamage,

                        projectileBaseSpeed,
                        projectileChargeSpeedBonus,
                        projectileInaccuracy,
                        explosionRadius,
                        directHitKnockback,
                        cakeChance,

                        recoilPower,
                        recoilVerticalBoost,

                        meleeBoostEnabled,
                        meleeStrikeWindowTicks,
                        meleeBoostPower,
                        meleeVerticalBoost,
                        firedMeleeDamage
                );

        RocketSwordConfig.apply(loadedValues);

        // Write the validated values back to disk.
        save(RocketSwordConfig.values());
    }


    /**
     * Reloads the configuration from disk and republishes it to common code.
     */
    public static void reload() {
        load();
    }


    /**
     * Writes the current validated values to the Fabric configuration file.
     *
     * @param config the values to persist
     */
    private static void save(RocketSwordConfig.Values config) {

        Properties properties = new Properties();


        // Special players
        properties.setProperty(
                "specialPlayers.jojoPlayerName",
                config.jojoPlayerName()
        );

        properties.setProperty(
                "specialPlayers.dexPlayerName",
                config.dexPlayerName()
        );


        // Controls
        properties.setProperty(
                "controls.holdThresholdTicks",
                Integer.toString(config.holdThresholdTicks())
        );

        properties.setProperty(
                "controls.projectileFullChargeTicks",
                Integer.toString(config.projectileFullChargeTicks())
        );

        properties.setProperty(
                "controls.firedCooldownTicks",
                Integer.toString(config.firedCooldownTicks())
        );


        // Dash
        properties.setProperty(
                "dash.power",
                Double.toString(config.dashPower())
        );

        properties.setProperty(
                "dash.verticalBoost",
                Double.toString(config.dashVerticalBoost())
        );

        properties.setProperty(
                "dash.trailTicks",
                Integer.toString(config.dashTrailTicks())
        );

        properties.setProperty(
                "dash.preventFallDamage",
                Boolean.toString(config.preventDashFallDamage())
        );


        // Projectile
        properties.setProperty(
                "projectile.baseSpeed",
                Double.toString(config.projectileBaseSpeed())
        );

        properties.setProperty(
                "projectile.chargeSpeedBonus",
                Double.toString(config.projectileChargeSpeedBonus())
        );

        properties.setProperty(
                "projectile.inaccuracy",
                Double.toString(config.projectileInaccuracy())
        );

        properties.setProperty(
                "projectile.explosionRadius",
                Double.toString(config.explosionRadius())
        );

        properties.setProperty(
                "projectile.directHitKnockback",
                Double.toString(config.directHitKnockback())
        );

        properties.setProperty(
                "projectile.cakeChance",
                Double.toString(config.cakeChance())
        );


        // Recoil
        properties.setProperty(
                "recoil.power",
                Double.toString(config.recoilPower())
        );

        properties.setProperty(
                "recoil.verticalBoost",
                Double.toString(config.recoilVerticalBoost())
        );


        // Rocket Strike
        properties.setProperty(
                "melee.boostEnabled",
                Boolean.toString(config.meleeBoostEnabled())
        );

        properties.setProperty(
                "melee.strikeWindowTicks",
                Integer.toString(config.meleeStrikeWindowTicks())
        );

        properties.setProperty(
                "melee.boostPower",
                Double.toString(config.meleeBoostPower())
        );

        properties.setProperty(
                "melee.verticalBoost",
                Double.toString(config.meleeVerticalBoost())
        );

        properties.setProperty(
                "melee.firedDamage",
                Double.toString(config.firedMeleeDamage())
        );


        try {

            Files.createDirectories(CONFIG_PATH.getParent());

            try (OutputStream output = Files.newOutputStream(CONFIG_PATH)) {
                properties.store(
                        output,
                        "Rocket Sword Fabric Configuration"
                );
            }

        } catch (IOException e) {

            System.err.println(
                    "[Rocket Sword] Failed to save Fabric config: "
                            + e.getMessage()
            );
        }
    }


    // ============================================================
    // Parsing helpers
    // ============================================================

    private static String getString(
            Properties properties,
            String key,
            String defaultValue
    ) {

        String value = properties.getProperty(key);

        if (value == null || value.isBlank()) {
            return defaultValue;
        }

        return value.trim();
    }


    private static int getInt(
            Properties properties,
            String key,
            int defaultValue
    ) {

        String value = properties.getProperty(key);

        if (value == null) {
            return defaultValue;
        }

        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {

            System.err.println(
                    "[Rocket Sword] Invalid integer for "
                            + key
                            + ": "
                            + value
                            + ". Using "
                            + defaultValue
            );

            return defaultValue;
        }
    }


    private static double getDouble(
            Properties properties,
            String key,
            double defaultValue
    ) {

        String value = properties.getProperty(key);

        if (value == null) {
            return defaultValue;
        }

        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {

            System.err.println(
                    "[Rocket Sword] Invalid number for "
                            + key
                            + ": "
                            + value
                            + ". Using "
                            + defaultValue
            );

            return defaultValue;
        }
    }


    private static boolean getBoolean(
            Properties properties,
            String key,
            boolean defaultValue
    ) {

        String value = properties.getProperty(key);

        if (value == null) {
            return defaultValue;
        }

        if (value.equalsIgnoreCase("true")) {
            return true;
        }

        if (value.equalsIgnoreCase("false")) {
            return false;
        }

        System.err.println(
                "[Rocket Sword] Invalid boolean for "
                        + key
                        + ": "
                        + value
                        + ". Using "
                        + defaultValue
        );

        return defaultValue;
    }
}