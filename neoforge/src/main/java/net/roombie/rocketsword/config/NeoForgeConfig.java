package net.roombie.rocketsword.config;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Defines the NeoForge configuration and adapts it to the shared Rocket Sword config.
 */
public final class NeoForgeConfig {

    private static final ModConfigSpec.Builder BUILDER =
            new ModConfigSpec.Builder();


    // ============================================================
    // Special players
    // ============================================================

    private static final ModConfigSpec.ConfigValue<String> JOJO_PLAYER_NAME;
    private static final ModConfigSpec.ConfigValue<String> DEX_PLAYER_NAME;


    // ============================================================
    // Controls
    // ============================================================

    private static final ModConfigSpec.IntValue HOLD_THRESHOLD_TICKS;
    private static final ModConfigSpec.IntValue PROJECTILE_FULL_CHARGE_TICKS;
    private static final ModConfigSpec.IntValue FIRED_COOLDOWN_TICKS;


    // ============================================================
    // Right-click dash
    // ============================================================

    private static final ModConfigSpec.DoubleValue DASH_POWER;
    private static final ModConfigSpec.DoubleValue DASH_VERTICAL_BOOST;
    private static final ModConfigSpec.IntValue DASH_TRAIL_TICKS;
    private static final ModConfigSpec.BooleanValue PREVENT_DASH_FALL_DAMAGE;


    // ============================================================
    // Projectile
    // ============================================================

    private static final ModConfigSpec.DoubleValue PROJECTILE_BASE_SPEED;
    private static final ModConfigSpec.DoubleValue PROJECTILE_CHARGE_SPEED_BONUS;
    private static final ModConfigSpec.DoubleValue PROJECTILE_INACCURACY;
    private static final ModConfigSpec.DoubleValue EXPLOSION_RADIUS;
    private static final ModConfigSpec.DoubleValue DIRECT_HIT_KNOCKBACK;
    private static final ModConfigSpec.DoubleValue CAKE_CHANCE;


    // ============================================================
    // Recoil
    // ============================================================

    private static final ModConfigSpec.DoubleValue RECOIL_POWER;
    private static final ModConfigSpec.DoubleValue RECOIL_VERTICAL_BOOST;


    // ============================================================
    // Rocket Strike
    // ============================================================

    private static final ModConfigSpec.BooleanValue MELEE_BOOST_ENABLED;
    private static final ModConfigSpec.IntValue MELEE_STRIKE_WINDOW_TICKS;
    private static final ModConfigSpec.DoubleValue MELEE_BOOST_POWER;
    private static final ModConfigSpec.DoubleValue MELEE_VERTICAL_BOOST;
    private static final ModConfigSpec.DoubleValue FIRED_MELEE_DAMAGE;


    public static final ModConfigSpec SPEC;


    static {

        // ========================================================
        // Special players
        // ========================================================

        BUILDER.push("specialPlayers");

        JOJO_PLAYER_NAME = BUILDER
                .comment(
                        "Username that gets the rainbow particles,",
                        "face explosions and special kill sounds."
                )
                .define(
                        "jojoPlayerName",
                        "XxJojolover69xX"
                );

        DEX_PLAYER_NAME = BUILDER
                .comment(
                        "Username that gets the brown particles",
                        "and custom impact sound."
                )
                .define(
                        "dexPlayerName",
                        "Dexnauter"
                );

        BUILDER.pop();


        // ========================================================
        // Controls
        // ========================================================

        BUILDER.push("controls");

        HOLD_THRESHOLD_TICKS = BUILDER
                .comment(
                        "Maximum right-click duration that counts as a quick tap.",
                        "20 ticks = 1 second.",
                        "Default: 8 ticks = 0.4 seconds."
                )
                .defineInRange(
                        "holdThresholdTicks",
                        8,
                        1,
                        40
                );

        PROJECTILE_FULL_CHARGE_TICKS = BUILDER
                .comment(
                        "Right-click duration required for a fully charged rocket.",
                        "20 ticks = 1 second."
                )
                .defineInRange(
                        "projectileFullChargeTicks",
                        20,
                        2,
                        200
                );

        FIRED_COOLDOWN_TICKS = BUILDER
                .comment(
                        "Cooldown after using the Rocket Sword.",
                        "20 ticks = 1 second.",
                        "Default: 60 ticks = 3 seconds."
                )
                .defineInRange(
                        "firedCooldownTicks",
                        60,
                        1,
                        1200
                );

        BUILDER.pop();


        // ========================================================
        // Dash
        // ========================================================

        BUILDER.push("dash");

        DASH_POWER = BUILDER
                .comment(
                        "Forward power of the quick right-click rocket dash."
                )
                .defineInRange(
                        "power",
                        2.0,
                        0.0,
                        10.0
                );

        DASH_VERTICAL_BOOST = BUILDER
                .comment(
                        "Extra vertical velocity added to the rocket dash."
                )
                .defineInRange(
                        "verticalBoost",
                        0.2,
                        -5.0,
                        5.0
                );

        DASH_TRAIL_TICKS = BUILDER
                .comment(
                        "How long the firework trail remains after a dash."
                )
                .defineInRange(
                        "trailTicks",
                        20,
                        0,
                        400
                );

        PREVENT_DASH_FALL_DAMAGE = BUILDER
                .comment(
                        "Allows Zero-G to prevent fall damage on the first landing after a dash."
                )
                .define(
                        "preventFallDamage",
                        true
                );

        BUILDER.pop();


        // ========================================================
        // Projectile
        // ========================================================

        BUILDER.push("projectile");

        PROJECTILE_BASE_SPEED = BUILDER
                .comment(
                        "Rocket projectile speed at minimum charge."
                )
                .defineInRange(
                        "baseSpeed",
                        2.0,
                        0.1,
                        20.0
                );

        PROJECTILE_CHARGE_SPEED_BONUS = BUILDER
                .comment(
                        "Additional projectile speed gained at full charge."
                )
                .defineInRange(
                        "chargeSpeedBonus",
                        1.5,
                        0.0,
                        20.0
                );

        PROJECTILE_INACCURACY = BUILDER
                .comment(
                        "Projectile inaccuracy.",
                        "0 = perfectly accurate."
                )
                .defineInRange(
                        "inaccuracy",
                        0.5,
                        0.0,
                        20.0
                );

        EXPLOSION_RADIUS = BUILDER
                .comment(
                        "Explosion strength/radius of the rocket projectile."
                )
                .defineInRange(
                        "explosionRadius",
                        2.0,
                        0.1,
                        20.0
                );

        DIRECT_HIT_KNOCKBACK = BUILDER
                .comment(
                        "Knockback applied when a rocket directly hits an entity."
                )
                .defineInRange(
                        "directHitKnockback",
                        5.0,
                        0.0,
                        20.0
                );

        CAKE_CHANCE = BUILDER
                .comment(
                        "Chance to place a cake after hitting a block.",
                        "0.0 = never.",
                        "1.0 = always."
                )
                .defineInRange(
                        "cakeChance",
                        0.67,
                        0.0,
                        1.0
                );

        BUILDER.pop();


        // ========================================================
        // Recoil
        // ========================================================

        BUILDER.push("recoil");

        RECOIL_POWER = BUILDER
                .comment(
                        "Backward recoil power when firing a projectile."
                )
                .defineInRange(
                        "power",
                        0.6,
                        0.0,
                        10.0
                );

        RECOIL_VERTICAL_BOOST = BUILDER
                .comment(
                        "Extra vertical velocity added by projectile recoil."
                )
                .defineInRange(
                        "verticalBoost",
                        0.1,
                        -5.0,
                        5.0
                );

        BUILDER.pop();


        // ========================================================
        // Rocket Strike
        // ========================================================

        BUILDER.push("melee");

        MELEE_BOOST_ENABLED = BUILDER
                .comment(
                        "Enables Rocket Strike: attack shortly after a right-click dash."
                )
                .define(
                        "boostEnabled",
                        true
                );

        MELEE_STRIKE_WINDOW_TICKS = BUILDER
                .comment(
                        "How long after starting a dash Rocket Strike can be triggered.",
                        "20 ticks = 1 second.",
                        "Default: 12 ticks = 0.6 seconds."
                )
                .defineInRange(
                        "strikeWindowTicks",
                        12,
                        1,
                        40
                );

        MELEE_BOOST_POWER = BUILDER
                .comment(
                        "Additional horizontal impulse applied when Rocket Strike triggers."
                )
                .defineInRange(
                        "boostPower",
                        0.45,
                        0.0,
                        10.0
                );

        MELEE_VERTICAL_BOOST = BUILDER
                .comment(
                        "Small fixed vertical impulse applied by Rocket Strike."
                )
                .defineInRange(
                        "verticalBoost",
                        0.05,
                        -5.0,
                        5.0
                );

        FIRED_MELEE_DAMAGE = BUILDER
                .comment(
                        "Damage dealt while the sword is in its fired/broken state."
                )
                .defineInRange(
                        "firedDamage",
                        1.0,
                        0.0,
                        100.0
                );

        BUILDER.pop();


        SPEC = BUILDER.build();
    }


    private NeoForgeConfig() {
    }


    /**
     * Registers the NeoForge configuration and its load/reload lifecycle listeners.
     *
     * @param modContainer the active mod container used to register the config spec
     * @param modEventBus the mod event bus used for config lifecycle events
     */
    public static void register(
            ModContainer modContainer,
            IEventBus modEventBus
    ) {

        // Register NeoForge's TOML config.
        modContainer.registerConfig(
                ModConfig.Type.COMMON,
                SPEC
        );

        // Update the common configuration when NeoForge loads
        // or reloads the TOML file.
        modEventBus.addListener(NeoForgeConfig::onConfigLoading);
        modEventBus.addListener(NeoForgeConfig::onConfigReloading);
        modEventBus.addListener(NeoForgeConfig::onConfigUnloading);
    }


    // ============================================================
    // NeoForge config events
    // ============================================================

    private static void onConfigLoading(
            ModConfigEvent.Loading event
    ) {

        if (event.getConfig().getSpec() != SPEC) {
            return;
        }

        applyToCommon();
    }


    private static void onConfigReloading(
            ModConfigEvent.Reloading event
    ) {

        if (event.getConfig().getSpec() != SPEC) {
            return;
        }

        applyToCommon();
    }


    private static void onConfigUnloading(
            ModConfigEvent.Unloading event
    ) {

        if (event.getConfig().getSpec() != SPEC) {
            return;
        }

        RocketSwordConfig.resetToDefaults();
    }


    // ============================================================
    // NeoForge to common
    // ============================================================

    private static void applyToCommon() {

        RocketSwordConfig.apply(
                new RocketSwordConfig.Values(

                        // Special players
                        JOJO_PLAYER_NAME.get(),
                        DEX_PLAYER_NAME.get(),

                        // Controls
                        HOLD_THRESHOLD_TICKS.get(),
                        PROJECTILE_FULL_CHARGE_TICKS.get(),
                        FIRED_COOLDOWN_TICKS.get(),

                        // Dash
                        DASH_POWER.get(),
                        DASH_VERTICAL_BOOST.get(),
                        DASH_TRAIL_TICKS.get(),
                        PREVENT_DASH_FALL_DAMAGE.get(),

                        // Projectile
                        PROJECTILE_BASE_SPEED.get(),
                        PROJECTILE_CHARGE_SPEED_BONUS.get(),
                        PROJECTILE_INACCURACY.get(),
                        EXPLOSION_RADIUS.get(),
                        DIRECT_HIT_KNOCKBACK.get(),
                        CAKE_CHANCE.get(),

                        // Recoil
                        RECOIL_POWER.get(),
                        RECOIL_VERTICAL_BOOST.get(),

                        // Rocket Strike
                        MELEE_BOOST_ENABLED.get(),
                        MELEE_STRIKE_WINDOW_TICKS.get(),
                        MELEE_BOOST_POWER.get(),
                        MELEE_VERTICAL_BOOST.get(),
                        FIRED_MELEE_DAMAGE.get()
                )
        );
    }
}