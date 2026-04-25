package net.roombie.rocketsword;

import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    // The username that gets rainbow particles, face explosions, and kill sounds
    public static final ModConfigSpec.ConfigValue<String> JOJO_PLAYER_NAME = BUILDER
            .comment("Username that gets the rainbow/face/kill-sound effects")
            .define("jojoPlayerName", "XxJojolover69xX");

    // The username that gets brown particles and the custom impact sound
    public static final ModConfigSpec.ConfigValue<String> DEX_PLAYER_NAME = BUILDER
            .comment("Username that gets the brown particle and custom impact sound effects")
            .define("dexPlayerName", "Dexnauter");

    // Explosion radius (default 2.0, matches the hardcoded value)
    public static final ModConfigSpec.DoubleValue EXPLOSION_RADIUS = BUILDER
            .comment("Radius of the rocket projectile explosion")
            .defineInRange("explosionRadius", 4.0, 0.1, 10.0);

    // Cooldown in ticks after firing (default 60 = 3 seconds)
    public static final ModConfigSpec.IntValue FIRED_COOLDOWN_TICKS = BUILDER
            .comment("Cooldown in ticks after firing the rocket sword (20 ticks = 1 second)")
            .defineInRange("firedCooldownTicks", 60, 1, 200);

    static final ModConfigSpec SPEC = BUILDER.build();
}