package net.roombie.rocketsword.gameplay;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.roombie.rocketsword.client.OverrideMode;

import static net.minecraft.commands.Commands.literal;

public final class DexEasterEggCommands {

    public static LiteralArgumentBuilder<CommandSourceStack> createGlobalCommand() {
        return literal("rocketsword")
                .requires(source -> source.hasPermission(2))
                .executes(context -> {
                    context.getSource().sendSuccess(
                            () -> Component.literal(
                                    "Usage: /rocketsword global <dexmoon|dexzombie|dexenderman|dexcreeper> <on|off|random>"
                            ),
                            false
                    );
                    return 1;
                })
                .then(literal("global")
                        .then(literal("dexmoon")
                                .then(mode("on", OverrideMode.ON, true))
                                .then(mode("off", OverrideMode.OFF, true))
                                .then(mode("random", OverrideMode.RANDOM, true)))
                        .then(literal("dexzombie")
                                .then(mode("on", OverrideMode.ON, false))
                                .then(mode("off", OverrideMode.OFF, false))
                                .then(mobMode("random", OverrideMode.RANDOM, "zombie")))
                        .then(literal("dexenderman")
                                .then(mobMode("on", OverrideMode.ON, "enderman"))
                                .then(mobMode("off", OverrideMode.OFF, "enderman"))
                                .then(mobMode("random", OverrideMode.RANDOM, "enderman")))
                        .then(literal("dexcreeper")
                                .then(mobMode("on", OverrideMode.ON, "creeper"))
                                .then(mobMode("off", OverrideMode.OFF, "creeper"))
                                .then(mobMode("random", OverrideMode.RANDOM, "creeper"))));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> mobMode(
            String name,
            OverrideMode mode,
            String mob
    ) {
        return literal(name).executes(context -> {
            CommandSourceStack source = context.getSource();
            switch (mob) {
                case "enderman" -> DexEasterEggServerState.setEndermanMode(source.getServer(), mode);
                case "creeper" -> DexEasterEggServerState.setCreeperMode(source.getServer(), mode);
                default -> DexEasterEggServerState.setZombieMode(source.getServer(), mode);
            }
            source.sendSuccess(() -> Component.literal("Global Dex " + mob + " mode: " + name), true);
            return 1;
        });
    }

    private static LiteralArgumentBuilder<CommandSourceStack> mode(
            String name,
            OverrideMode mode,
            boolean moon
    ) {
        return literal(name).executes(context -> {
            CommandSourceStack source = context.getSource();

            if (moon) {
                DexEasterEggServerState.setMoonMode(source.getServer(), mode);
                source.sendSuccess(
                        () -> Component.literal("Global Dex Moon mode: " + name),
                        true
                );
            } else {
                DexEasterEggServerState.setZombieMode(source.getServer(), mode);
                source.sendSuccess(
                        () -> Component.literal("Global Dex Zombie mode: " + name),
                        true
                );
            }

            return 1;
        });
    }

    private DexEasterEggCommands() {
    }
}
