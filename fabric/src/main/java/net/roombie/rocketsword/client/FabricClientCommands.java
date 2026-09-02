package net.roombie.rocketsword.client;

import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.network.chat.Component;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public final class FabricClientCommands {

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess) -> dispatcher.register(
                        literal("rocketswordclient")
                                .executes(context -> {
                                    context.getSource().sendFeedback(Component.literal(
                                            "Usage: /rocketswordclient <dexmoon|dexzombie|dexenderman|dexcreeper> <on|off|random>"
                                    ));
                                    return 1;
                                })
                                .then(createDexMoonCommand())
                                .then(createDexZombieCommand())
                                .then(createMobCommand("dexenderman", true))
                                .then(createMobCommand("dexcreeper", false))
                )
        );
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<FabricClientCommandSource> createMobCommand(String name, boolean enderman) {
        return literal(name)
                .then(literal("on").executes(context -> setMob(context.getSource(), OverrideMode.ON, enderman)))
                .then(literal("off").executes(context -> setMob(context.getSource(), OverrideMode.OFF, enderman)))
                .then(literal("random").executes(context -> setMob(context.getSource(), OverrideMode.RANDOM, enderman)));
    }

    private static int setMob(FabricClientCommandSource source, OverrideMode mode, boolean enderman) {
        if (enderman) DexEndermanEasterEgg.setLocalOverrideMode(mode);
        else DexCreeperEasterEgg.setLocalOverrideMode(mode);
        source.sendFeedback(Component.literal("Client Dex " + (enderman ? "Enderman" : "Creeper") + " override: " + mode.name().toLowerCase()));
        return 1;
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<FabricClientCommandSource> createDexMoonCommand() {
        return literal("dexmoon")
                .then(literal("on").executes(context -> setMoon(context.getSource(), OverrideMode.ON)))
                .then(literal("off").executes(context -> setMoon(context.getSource(), OverrideMode.OFF)))
                .then(literal("random").executes(context -> setMoon(context.getSource(), OverrideMode.RANDOM)));
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<FabricClientCommandSource> createDexZombieCommand() {
        return literal("dexzombie")
                .then(literal("on").executes(context -> setZombie(context.getSource(), OverrideMode.ON)))
                .then(literal("off").executes(context -> setZombie(context.getSource(), OverrideMode.OFF)))
                .then(literal("random").executes(context -> setZombie(context.getSource(), OverrideMode.RANDOM)));
    }

    private static int setMoon(FabricClientCommandSource source, OverrideMode mode) {
        DexSkyEasterEgg.setLocalOverrideMode(mode);
        source.sendFeedback(Component.literal("Client Dex Moon override: " + mode.name().toLowerCase()));
        return 1;
    }

    private static int setZombie(FabricClientCommandSource source, OverrideMode mode) {
        DexZombieEasterEgg.setLocalOverrideMode(mode);
        source.sendFeedback(Component.literal("Client Dex Zombie override: " + mode.name().toLowerCase()));
        return 1;
    }

    private FabricClientCommands() {
    }
}
