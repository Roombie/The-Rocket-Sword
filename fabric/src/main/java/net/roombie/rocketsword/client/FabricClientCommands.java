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
                                            "Usage: /rocketswordclient <dexmoon|dexzombie> <on|off|random>"
                                    ));
                                    return 1;
                                })
                                .then(createDexMoonCommand())
                                .then(createDexZombieCommand())
                )
        );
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
