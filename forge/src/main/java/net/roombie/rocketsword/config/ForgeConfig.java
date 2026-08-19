package net.roombie.rocketsword.config;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;

/**
 * Defines the Forge configuration and adapts it to the shared Rocket Sword config.
 */
public final class ForgeConfig {

    private static final ForgeConfigSpec.Builder BUILDER =
            new ForgeConfigSpec.Builder();


    // ============================================================
    // Special players
    // ============================================================

    private static final ForgeConfigSpec.ConfigValue<String> JOJO_PLAYER_NAME;
    private static final ForgeConfigSpec.ConfigValue<String> DEX_PLAYER_NAME;


    // ============================================================
    // Controls
    // ============================================================

    private static final ForgeConfigSpec.IntValue HOLD_THRESHOLD_TICKS;
    private static final ForgeConfigSpec.IntValue PROJECTILE_FULL_CHARGE_TICKS;
    private static final ForgeConfigSpec.IntValue FIRED_COOLDOWN_TICKS;


    // ============================================================
    // Dash
    // ============================================================

    private static final ForgeConfigSpec.DoubleValue DASH_POWER;
    private static final ForgeConfigSpec.DoubleValue DASH_VERTICAL_BOOST;
    private static final ForgeConfigSpec.IntValue DASH_TRAIL_TICKS;
    private static final ForgeConfigSpec.BooleanValue PREVENT_DASH_FALL_DAMAGE;


    // ============================================================
    // Projectile
    // ============================================================

    private static final ForgeConfigSpec.DoubleValue PROJECTILE_BASE_SPEED;
    private static final ForgeConfigSpec.DoubleValue PROJECTILE_CHARGE_SPEED_BONUS;
    private static final ForgeConfigSpec.DoubleValue PROJECTILE_INACCURACY;
    private static final ForgeConfigSpec.DoubleValue EXPLOSION_RADIUS;
    private static final ForgeConfigSpec.DoubleValue DIRECT_HIT_KNOCKBACK;
    private static final ForgeConfigSpec.DoubleValue CAKE_CHANCE;


    // ============================================================
    // Recoil
    // ============================================================

    private static final ForgeConfigSpec.DoubleValue RECOIL_POWER;
    private static final ForgeConfigSpec.DoubleValue RECOIL_VERTICAL_BOOST;


    // ============================================================
    // Rocket Strike
    // ============================================================

    private static final ForgeConfigSpec.BooleanValue MELEE_BOOST_ENABLED;
    private static final ForgeConfigSpec.IntValue MELEE_STRIKE_WINDOW_TICKS;
    private static final ForgeConfigSpec.DoubleValue MELEE_BOOST_POWER;
    private static final ForgeConfigSpec.DoubleValue MELEE_VERTICAL_BOOST;
    private static final ForgeConfigSpec.DoubleValue FIRED_MELEE_DAMAGE;


    public static final ForgeConfigSpec SPEC;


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
                        "Right-click duration required for a fully charged projectile."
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
                        "20 ticks = 1 second."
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
                .comment("Forward power of the quick right-click dash.")
                .defineInRange(
                        "power",
                        2.0,
                        0.0,
                        10.0
                );

        DASH_VERTICAL_BOOST = BUILDER
                .comment("Extra vertical velocity added to the dash.")
                .defineInRange(
                        "verticalBoost",
                        0.2,
                        -5.0,
                        5.0
                );

        DASH_TRAIL_TICKS = BUILDER
                .comment("Duration of the firework trail after a dash.")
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
                .comment("Projectile speed at minimum charge.")
                .defineInRange(
                        "baseSpeed",
                        2.0,
                        0.1,
                        20.0
                );

        PROJECTILE_CHARGE_SPEED_BONUS = BUILDER
                .comment("Additional projectile speed at full charge.")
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
                .comment("Explosion strength of the rocket projectile.")
                .defineInRange(
                        "explosionRadius",
                        2.0,
                        0.1,
                        20.0
                );

        DIRECT_HIT_KNOCKBACK = BUILDER
                .comment(
                        "Knockback when the projectile directly hits an entity."
                )
                .defineInRange(
                        "directHitKnockback",
                        5.0,
                        0.0,
                        20.0
                );

        CAKE_CHANCE = BUILDER
                .comment(
                        "Chance to place a cake after a block impact.",
                        "0 = never, 1 = always."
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
                .comment("Backward recoil when firing a projectile.")
                .defineInRange(
                        "power",
                        0.6,
                        0.0,
                        10.0
                );

        RECOIL_VERTICAL_BOOST = BUILDER
                .comment("Extra vertical velocity from projectile recoil.")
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
                        "Damage while the sword is in its fired/broken state."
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


    private ForgeConfig() {
    }


    /**
     * Registers the Forge configuration and its load/reload listeners.
     *
     * @param context the Forge mod loading context
     */
    public static void register(
            FMLJavaModLoadingContext context
    ) {
        context.registerConfig(
                ModConfig.Type.COMMON,
                SPEC
        );

        IEventBus modEventBus =
                context.getModEventBus();

        modEventBus.addListener(ForgeConfig::onConfigLoading);
        modEventBus.addListener(ForgeConfig::onConfigReloading);
    }


    // ============================================================
    // Forge config events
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


    // ============================================================
    // Forge to common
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